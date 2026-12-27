1.2.64 (wave44/integ 5bfa4c72: Sofia Sans +1 sp, 10 icons, three micro motions, the Canvas „living book“) against the released
1.2.63 (7219eb2b), on emulators with 2 cores (API 26 / 28 with 1.5–2 GB, API 36 with 2 GB), software GPU. Both builds devRelease
org.chyavorec.app.dev (R8, the baseline profile, speed-profile after the first start), x86_64, throwaway key, with
w38-devstamp.py --member: the demo reader (DemoInvLibServices — holds and renewals never leave the app) and the demo member
(TestMemberDemo inside the app). Each build is installed and measured alone; the demo reader and member are asserted before
any measurement (SIGNED-IN lines). The catalogue's slow network is the emulator's own (`adb emu network speed edge` + `delay gprs`);
katalog.json is a public read-only GET. „Only the catalogue cache“ = databases/catalog-index.db* and the four catalog:* files of
no_backup/cache/public. Motion and idle verdicts come from screenshots and gfxinfo (no uiautomator in the 5 s before an idle
count). The book in the catalogue is found in screenshots by its burgundy cover in the middle of the screen (w44p.py book; the
large book ≈ 5–9 % of the middle, the small one ≈ 1–3 %); 1.2.63 shows the Lottie page_flip instead (its frames are the baseline).
Performance tables: valid rows of rounds 1–3 (P50/P90/P99, main-thread work, RenderThread), as in v162perf.
