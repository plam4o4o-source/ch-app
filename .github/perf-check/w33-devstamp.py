"""TEMPORARY (debug/w30-check, v153check): the devstamp build — devDebug of the 1.2.53 candidate where the demo
reader can return a book, so the „Върната“ stamp and the empty states can be reached on the emulator. Not app code:
applied only in the workflow's devstamp build, never committed to the app branches.

  - celebrateReturns() also for the demo reader (the release code skips demo data on purpose);
  - DemoInvLibServices reads flag files in the app's files/ (created by the harness with run-as):
      demo-return  — the loan demo-1 („Под игото“) is gone from the loans and in the history, returned today;
      demo-noloans — no loans (the owl of „Нямаш заети книги“);
      demo-nomsgs  — no personal messages (the owl of „Няма съобщения“, if the site has none either);
  - no FLAG_SECURE (run 1: the emulator's recorder draws the reader's secure screens — sign-in, Моето, „Моите книги“,
    History — black, so the card, the hourglass and the confetti there could not be seen).

  w33-devstamp.py               all of the above (devstamp: the reader's animations)
  w33-devstamp.py --nosecure    only the FLAG_SECURE change (devbase: 1.2.52 for the upgrade with the reader)

Run from the root of the app checkout; every replacement must match exactly once (else exit 1).
"""
import pathlib
import sys


def rep(path, old, new):
    p = pathlib.Path(path)
    s = p.read_text(encoding='utf-8')
    n = s.count(old)
    if n != 1:
        print(f"devstamp patch: {path}: expected 1 match, found {n}: {old[:80]!r}")
        sys.exit(1)
    p.write_text(s.replace(old, new), encoding='utf-8')
    print(f"devstamp patch: {path}: ok ({old.strip()[:60]!r})")


VM = 'app/src/main/kotlin/org/chyavorec/app/ui/screens/my/MyViewModels.kt'
DEMO = 'app/src/dev/kotlin/org/chyavorec/app/di/DemoInvLibServices.kt'
SEC = 'app/src/main/kotlin/org/chyavorec/app/ui/components/SecureScreen.kt'

rep(SEC, '        val window = activity.window ?: return\n',
    '        if (secure) return // TEMPORARY test build: no FLAG_SECURE (the emulator recorder blacks out secure windows)\n'
    '        val window = activity.window ?: return\n')
if '--nosecure' in sys.argv[1:]:
    print("devstamp patch: only FLAG_SECURE — done")
    sys.exit(0)

rep(VM, 'if (isDemo || c.authRepository.state.value !is AuthState.SignedIn) return',
    'if (c.authRepository.state.value !is AuthState.SignedIn) return // TEMPORARY devstamp: the demo reader too')
rep(DEMO, '    private fun today() = clock.today()\n',
    '    private fun today() = clock.today()\n\n'
    '    // TEMPORARY devstamp (emulator check only): flag files created by the harness\n'
    '    private fun flag(name: String): Boolean = java.io.File("/data/user/0/org.chyavorec.app.dev/files/" + name).exists()\n')
rep(DEMO, '    override suspend fun loans(session: AuthSession): Outcome<List<Loan>> {\n        val t = today()\n',
    '    override suspend fun loans(session: AuthSession): Outcome<List<Loan>> {\n        val t = today()\n'
    '        if (flag("demo-noloans")) return Outcome.Success(emptyList<Loan>())\n')
rep(DEMO, '            ),\n        )\n    }\n\n    /** Заявените удължавания',
    '            ).filter { !(flag("demo-return") && it.loanId == "demo-1") },\n        )\n    }\n\n    /** Заявените удължавания')
rep(DEMO, '            ) + yearOfReading(t),\n',
    '            ) + yearOfReading(t) + (\n'
    '                if (flag("demo-return")) listOf(HistoryItem("demo-1", null, "Под игото", "Иван Вазов", t.minusDays(14).toString(), t.toString()))\n'
    '                else emptyList<HistoryItem>()\n'
    '            ),\n')
rep(DEMO, '    override suspend fun messages(session: AuthSession): Outcome<List<ReaderMessage>> {\n        val now = clock.now()\n',
    '    override suspend fun messages(session: AuthSession): Outcome<List<ReaderMessage>> {\n        val now = clock.now()\n'
    '        if (flag("demo-nomsgs")) return Outcome.Success(emptyList<ReaderMessage>())\n')
print("devstamp patch: done")
