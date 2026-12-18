"""TEMPORARY (debug/w30-check, v154check): the test patches of the devDebug builds of the 1.2.54 check. Not app code:
applied only in the workflow's dev builds, never committed to the app branches. Every build that gets it is a devDebug
(org.chyavorec.app.dev) whose reader services are the local demo (DemoInvLibServices, FlavorServices.isDemo) — no
request of the reader parts reaches the library: holds and renewals here are demo calls only.

  w34-devstamp.py --nosecure   (devbase = 1.2.53, devns = 1.2.54: the upgrade with the reader signed in)
      - no FLAG_SECURE (the emulator recorder draws secure windows black);
      - the demo reader is „Тихомир Демо Читател“ (the demo „Демо Читател“ has no name day; Тихомир — 4 January,
        „Събор на 70-те апостоли“), so the name day in „Моето“ can be reached by moving the device date.
  w34-devstamp.py              (devstamp = 1.2.54, the reader's animations) all of the above, and
      - celebrateReturns() also for the demo reader, the flag files of w33-devstamp (demo-return, demo-noloans,
        demo-nomsgs) and demo-nostreak (no book returned in the last 21 days → no reading streak);
      - a demo renewal is confirmed at once (a new due date 14 days later, not „pending“), so the renewal snackbar
        shows the clock / calendar animation (with „pending“ it is the plain check mark).

Run from the root of the app checkout; every replacement must match exactly once (else exit 1).
"""
import pathlib
import sys


def rep(path, old, new):
    p = pathlib.Path(path)
    s = p.read_text(encoding='utf-8')
    n = s.count(old)
    if n != 1:
        print(f"w34 devstamp: {path}: expected 1 match, found {n}: {old[:80]!r}")
        sys.exit(1)
    p.write_text(s.replace(old, new), encoding='utf-8')
    print(f"w34 devstamp: {path}: ok ({old.strip()[:60]!r})")


VM = 'app/src/main/kotlin/org/chyavorec/app/ui/screens/my/MyViewModels.kt'
DEMO = 'app/src/dev/kotlin/org/chyavorec/app/di/DemoInvLibServices.kt'
SEC = 'app/src/main/kotlin/org/chyavorec/app/ui/components/SecureScreen.kt'

rep(SEC, '        val window = activity.window ?: return\n',
    '        if (secure) return // TEMPORARY test build: no FLAG_SECURE (the emulator recorder blacks out secure windows)\n'
    '        val window = activity.window ?: return\n')
rep(DEMO, '            fullName = "Демо Читател",\n',
    '            fullName = "Тихомир Демо Читател", // TEMPORARY test build: a first name with a name day (4 January)\n')
if '--nosecure' in sys.argv[1:]:
    print("w34 devstamp: FLAG_SECURE + the demo name — done")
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
rep(DEMO, '        pendingRenew += loanId\n        return Outcome.Success(loan.copy(renewPending = true))\n',
    '        // TEMPORARY devstamp: the demo renewal is confirmed at once (the clock / calendar snackbar)\n'
    '        return Outcome.Success(loan.copy(dueOn = java.time.LocalDate.parse(loan.dueOn ?: today().toString()).plusDays(14).toString(), renewals = loan.renewals + 1, renewPending = false))\n')
rep(DEMO, '            ) + yearOfReading(t),\n        )\n',
    '            ) + yearOfReading(t) + (\n'
    '                if (flag("demo-return")) listOf(HistoryItem("demo-1", null, "Под игото", "Иван Вазов", t.minusDays(14).toString(), t.toString()))\n'
    '                else emptyList<HistoryItem>()\n'
    '            ),\n'
    '        ).let { all -> Outcome.Success(all.value.filter { !(flag("demo-nostreak") && (it.dateIn ?: "") >= t.minusDays(21).toString()) }) }\n')
rep(DEMO, '    override suspend fun messages(session: AuthSession): Outcome<List<ReaderMessage>> {\n        val now = clock.now()\n',
    '    override suspend fun messages(session: AuthSession): Outcome<List<ReaderMessage>> {\n        val now = clock.now()\n'
    '        if (flag("demo-nomsgs")) return Outcome.Success(emptyList<ReaderMessage>())\n')
print("w34 devstamp: done")
