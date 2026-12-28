"""TEMPORARY (debug/w30-check, v165): the test patches of the devRelease builds of the 1.2.65 gate (6c050a485) and of
the 1.2.64 base (v1.2.64) — not app code. = w38-devstamp.py --member (no FLAG_SECURE, the demo reader Тихомир of the dev
flavour's DemoInvLibServices, the demo member answered inside the app by TestMemberDemo, marker „ТЕСТОВО ДЕМО“)
+ the ЯВОРА part of w39-devstamp.py (TestYavoraDemo answers /api/javora inside the app; TestYavoraGuard blocks any
/api/javora… request that reaches the network). w34 (--nosecure) is applied once (by w38), w39's own call of it is skipped.
"""
import os
import runpy
import sys

here = os.path.dirname(os.path.abspath(__file__))
argv = sys.argv
sys.argv = [argv[0], '--member']
runpy.run_path(os.path.join(here, 'w38-devstamp.py'), run_name='__main__')
sys.argv = argv
real = runpy.run_path


def skip_w34(path, *a, **k):
    if os.path.basename(path) == 'w34-devstamp.py':
        print('w45 devstamp: w34 already applied by w38 — skipped in w39')
        return {}
    return real(path, *a, **k)


runpy.run_path = skip_w34
try:
    runpy.run_path(os.path.join(here, 'w39-devstamp.py'), run_name='__main__')
finally:
    runpy.run_path = real
print('w45 devstamp: member demo + yavora demo — done')
