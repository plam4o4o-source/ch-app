"""TEMPORARY (debug/w30-check, v155check): the test patches of the devDebug builds of the 1.2.55 check — w34-devstamp.py
(no FLAG_SECURE, the demo reader „Тихомир Демо Читател“; full: renewal confirmed at once, flag files) and, for the full
devstamp build, flag files that shape the demo loans for the states of the new „Днес“ card:
  demo-calm   — only „Под игото“ (due in 7 days)                          → „Всичко е наред“
  demo-soon   — no overdue book (due in 7 and 2 days)                     → „Срокът наближава“
  demo-today  — with demo-soon: the second book is due today              → due today
  demo-noloans (w34) — no loans
Not app code; applied only in the workflow's dev builds (the reader services there are the local demo).
"""
import os
import runpy
import sys

here = os.path.dirname(os.path.abspath(__file__))
try:
    runpy.run_path(os.path.join(here, 'w34-devstamp.py'), run_name='__main__')
except SystemExit as e:
    if e.code not in (0, None):
        raise
if '--nosecure' in sys.argv[1:]:
    sys.exit(0)

import pathlib  # noqa: E402

DEMO = pathlib.Path('app/src/dev/kotlin/org/chyavorec/app/di/DemoInvLibServices.kt')
s = DEMO.read_text(encoding='utf-8')
old = '            ).filter { !(flag("demo-return") && it.loanId == "demo-1") },\n'
new = ('            ).filter { !(flag("demo-return") && it.loanId == "demo-1") }\n'
       '                .filter { !(flag("demo-calm") && it.loanId != "demo-1") }\n'
       '                .filter { !(flag("demo-soon") && it.loanId == "demo-3") }\n'
       '                .map { if (flag("demo-today") && it.loanId == "demo-2") it.copy(dueOn = t.toString()) else it },\n')
if s.count(old) != 1:
    print("w35 devstamp: the loans anchor not found once")
    sys.exit(1)
DEMO.write_text(s.replace(old, new), encoding='utf-8')
print("w35 devstamp: loan-state flags — done")
