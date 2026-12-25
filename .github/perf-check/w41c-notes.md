Emulator check of 1.2.61 (wave41/integ 2d576661): new-article notifications are checked about every 2 hours by day
inside MessagePollWorker, quiet 21:00–8:00 device time. devDebug only. `/data/news.json` and `/data/app-messages.json`
are answered INSIDE the app (w41-devstamp.py: TestSiteFake — an application interceptor with an ETag and 304 for a
matching If-None-Match; TestSiteGuard — a network interceptor that blocks and counts any request to them); the files
are written into the app's files/ with run-as before the first start. Everything else is the public site, read-only.
The clock is moved as root; the one-time MessagePollWorker job is run with `cmd jobscheduler run -f` (its delay is
elapsed time). Device time zone GMT.

- `w41n_36x` — first check only remembers; +2 h 05 min → one „Нова публикация“ and the tap; 22:30 nothing, 08:05 once;
  a new site message still notifies; the fake-site log, the guard count, the next-run delay as JobScheduler holds it.
