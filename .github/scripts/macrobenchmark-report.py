#!/usr/bin/env python3
"""
Резултатите от Macrobenchmark (*-benchmarkData.json под пътя $1) — таблица в лога и в обобщението
на пускането ($GITHUB_STEP_SUMMARY): за всеки тест медиана, минимум и максимум на метриките
(timeToInitialDisplayMs, timeToFullDisplayMs) и процентилите на времето на кадрите
(frameDurationCpuMs, frameOverrunMs). Само отчет: винаги exit 0.
"""
import glob
import json
import os
import sys


def fmt(v):
    return "—" if v is None else f"{v:.1f}"


def main() -> int:
    root = sys.argv[1] if len(sys.argv) > 1 else "."
    files = sorted(glob.glob(os.path.join(root, "**", "*benchmarkData.json"), recursive=True))
    rows = []
    for path in files:
        try:
            data = json.load(open(path, encoding="utf-8"))
        except (OSError, ValueError) as e:
            print(f"::warning::{path}: {e}")
            continue
        device = data.get("context", {}).get("build", {}).get("model", "?")
        for b in data.get("benchmarks", []):
            name = b.get("name", "?")
            for metric, m in sorted(b.get("metrics", {}).items()):
                rows.append((name, metric, f"median {fmt(m.get('median'))}, min {fmt(m.get('minimum'))}, max {fmt(m.get('maximum'))}", device))
            for metric, m in sorted(b.get("sampledMetrics", {}).items()):
                rows.append((name, metric, f"P50 {fmt(m.get('P50'))}, P90 {fmt(m.get('P90'))}, P95 {fmt(m.get('P95'))}, P99 {fmt(m.get('P99'))}", device))
    summary = open(os.environ.get("GITHUB_STEP_SUMMARY", os.devnull), "a", encoding="utf-8")
    summary.write("### Macrobenchmark (emulator — indicative only)\n\n")
    if not rows:
        print("No Macrobenchmark results found under", root)
        summary.write("No results (see the log).\n")
        return 0
    summary.write("| Test | Metric | Value (ms) | Device |\n|---|---|---|---|\n")
    for name, metric, value, device in rows:
        print(f"{name:40} {metric:28} {value}  [{device}]")
        summary.write(f"| {name} | {metric} | {value} | {device} |\n")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except Exception as e:  # отчетът никога не проваля пускането
        print(f"::warning::macrobenchmark report: {e}")
        sys.exit(0)
