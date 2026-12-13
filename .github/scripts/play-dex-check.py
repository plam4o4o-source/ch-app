#!/usr/bin/env python3
"""
AAB за Google Play (вход: пътят до .aab): изискването на Play за DEX (от 15.02.2027) — приложение с
над 10 MB DEX трябва да е поне 25 % оптимизирано/смалено/обфускирано. Проверява:
  - R8 е включен с shrinking, optimization и obfuscation (BUNDLE-METADATA/com.android.tools/r8.json);
  - mapping файлът е в AAB-а (BUNDLE-METADATA/.../proguard.map — Play деобфускира сривовете с него);
  - покритието (100 − noObfuscation/noOptimization/noShrinking % на R8) е поне 25 %;
  - делът на класовете с кратки (обфускирани) имена в dex-а — за сведение;
  - общият размер на DEX: над 9 MB — предупреждение в обобщението (границата на Play е 10 MB).
Грешка (exit 1) само при липсващ R8/mapping или покритие под 25 %; размерът — само предупреждение.
"""
import json
import os
import struct
import sys
import zipfile

WARN_BYTES = 9_000_000
LIMIT_BYTES = 10_000_000
MIN_COVERAGE = 25.0


def short_name_ratio(data: bytes) -> tuple[int, int]:
    """(класове, класове с име до 3 знака) от class_defs на един dex файл."""
    u32 = lambda o: struct.unpack_from("<I", data, o)[0]
    string_ids_off, type_ids_off = u32(0x3C), u32(0x44)
    class_defs_size, class_defs_off = u32(0x60), u32(0x64)

    def string(i: int) -> str:
        off = u32(string_ids_off + 4 * i)
        while data[off] & 0x80:  # uleb128 дължина
            off += 1
        off += 1
        return data[off:data.index(b"\0", off)].decode("utf-8", "replace")

    short = 0
    for c in range(class_defs_size):
        desc = string(u32(type_ids_off + 4 * u32(class_defs_off + 32 * c)))
        short += len(desc[1:-1].rsplit("/", 1)[-1]) <= 3
    return class_defs_size, short


def main() -> int:
    aab = sys.argv[1]
    summary = open(os.environ.get("GITHUB_STEP_SUMMARY", os.devnull), "a", encoding="utf-8")
    errors = []
    with zipfile.ZipFile(aab) as z:
        names = z.namelist()
        dex = [n for n in names if n.startswith("base/dex/") and n.endswith(".dex")]
        total = sum(z.getinfo(n).file_size for n in dex)
        classes = short = 0
        for n in dex:
            c, s = short_name_ratio(z.read(n))
            classes += c
            short += s
        if not any(n.endswith("com.android.tools.build.obfuscation/proguard.map") for n in names):
            errors.append("no R8 mapping file (proguard.map) in the AAB")
        r8 = None
        if "BUNDLE-METADATA/com.android.tools/r8.json" in names:
            r8 = json.loads(z.read("BUNDLE-METADATA/com.android.tools/r8.json"))
        else:
            errors.append("no R8 metadata (r8.json) in the AAB — not built with R8?")
    lines = [f"Play AAB DEX: {len(dex)} files, {total:,} bytes ({total / 1e6:.2f} MB); "
             f"{short}/{classes} classes with obfuscated names ({100 * short / max(classes, 1):.1f} %)"]
    if r8 is not None:
        opts = r8.get("options", {})
        for flag in ("isShrinkingEnabled", "isOptimizationsEnabled", "isObfuscationEnabled"):
            if opts.get(flag) is not True:
                errors.append(f"R8 {flag} is not true")
        stats = r8.get("stats", {})
        for key in ("noObfuscationPercentage", "noOptimizationPercentage", "noShrinkingPercentage"):
            if key in stats:
                coverage = 100.0 - float(stats[key])
                lines.append(f"R8 {key}: {stats[key]} % (coverage {coverage:.1f} %)")
                if coverage < MIN_COVERAGE:
                    errors.append(f"R8 coverage {coverage:.1f} % < {MIN_COVERAGE} % ({key})")
    for line in lines:
        print(line)
    summary.write("### Play AAB DEX\n\n" + "\n".join(f"- {l}" for l in lines) + "\n\n")
    if total > WARN_BYTES:
        msg = (f"Play AAB DEX is {total / 1e6:.2f} MB — close to Google Play's {LIMIT_BYTES / 1e6:.0f} MB threshold "
               f"(above it at least {MIN_COVERAGE:.0f} % optimisation/obfuscation coverage is required)")
        print(f"::warning::{msg}")
        summary.write(f"> **Warning:** {msg}\n\n")
    for e in errors:
        print(f"::error::{e}")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
