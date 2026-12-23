# Check of ЯВОРА a5e22732 (wave39/integ) against release 1.2.58 (7cad1cec)

## Results (all runs, 23 Dec 2026)

Runs (runs.txt; 6 = c54f6d86 keyboard re-check, 7–8 = bea13790 Claude): 1 = 51344813341, 2 = 51353304900, 3 = 51362489603, 4 = 51371470483 (all ЯВОРА a5e22732), 5 = 51379965023
(the devstamp from 93a15e5b, only `w39n_36x`). For every part, the summary below is from that part's latest run. Earlier runs had harness faults; each was fixed and only the affected part was run again.

**Safety:** every part ends with „YAVORA SAFETY … BLOCKED at the network guard: 0 … YAVORA-LEAK lines in logcat: 0“.
All ЯВОРА requests were answered inside the app; nothing reached `/api/javora` or `/api/javora/report`. Release builds were only cold-started (ЯВОРА never opened, no consent).

| # | item | result |
|---|---|---|
| 1 | Phone 36, light and dark: entries (Начало leaf, search empty and with a query, Още); fresh install with an empty cache, question at once | PASS. ЯВОРА waited 5–6 s for the data and then answered with the working hours; „не открих нищо“ was not shown. The search row „Попитай ЯВОРА: „кога е Коледа““ opens ЯВОРА and gets an answer. |
| 2 | 11 real questions, local answers | All answered. Odd: q4 „какво предстои“ (only a pointer to „Събития“, no list); q7 „а само наличните?“ (wording, see below); q11 (Levski's birth: related items are only matches on the chitalishte's name) |
| 3 | Consent, auto, switch, withdrawal, terms | PASS (run 3). Empty box → „Отбележете, че приемате условията.“, POST 0. „Не, благодаря“ closes the panel, and the offer for that question goes away. Asking again → offer → tick → accept: POST +1. Auto-ask +1. Switch off → +0 and the offer is shown. Settings shows both rows; „Оттегли…“ → snackbar „Съгласието за BgGPT е оттеглено“ and the rows are gone; the next offer opens consent again with POST +0; re-accept +1. Terms: consent shown again; after re-accept with the server still on old terms → „BgGPT вече е с нови условия…“. POSTs stay at 13 for another 15 s, so there is no loop. |
| 4 | Question with the phone number 0888 000 000 | PASS. Local answer = the centre's contacts; POST unchanged. Via „Попитай BgGPT“: „Във въпроса има лични данни (телефон, имейл или номер). Не е изпратено нищо — напишете го без тях.“, POST unchanged. |
| 5 | Steps, diamonds, words; animator 0 | PASS (run 4). Търся… → BgGPT чете сайта… (glowing diamonds) → Пиша отговора… → answer at ~6.8 s. With animator 0 (after the app resumed), the diamonds are still and fully lit and the text appears at once. |
| 6 | Rotation / leave / draft / „Нов разговор“ / Home / keyboard | PASS with one minor observation. After rotation, leave+return and Home+return, the answer is there and POST went up by exactly +1. The unfinished question survives rotation and leaving. „Нов разговор“ during a request clears the conversation (greeting, no question, no late answer). Keyboard: the field stays above the keyboard. However, the conversation is not kept scrolled to the end, so only the top of the last answer card shows above the field (w39m_36x/shots/y39/motion/keyboard-open.jpg). Rotation exactly mid-stream was not caught: the first landscape dump already had the answer. |
| 7 | Report | PASS. ok → thanks; 404 → unavailable + „Изпрати с имейл“; offline → offline notice |
| 8 | Airplane mode; API 26, tablet, font 2.0 | PASS. Offline (36 and 26): local answers work, no BgGPT offer, banner „Няма интернет връзка“. API 26: entries, answers and BgGPT once OK. Tablet: both orientations OK. Font 2.0 OK (the icon replaces the „Нов разговор“ label). |
| 9 | Crashes / ANR / start / size | PASS. The app had 0 FATAL and 0 ANR in all parts of all runs; the one ANR, in w39n, is com.google.android.gms.persistent. Cold start (median of 10): installed 3138 → 2955 ms, speed-profile 2741 → 2677 ms, so no slowdown. APK 5,456,252 → 5,567,540 B (+108.7 KiB, +2.04 %; dex +81.8 KB, resources.arsc +29.4 KB) |
| 10 | 93a15e5b: found:false + near (+ article) | PASS (run 5). The card shows „Не съм сигурен в отговора. Най-вероятно той е тук:“, the link „С хоро и песен във Водица · новина, 26 септември 2026 г. →“ and „Потърсете и в Уикипедия: Водица ↗“; there is no contacts link. Tapping the page link opens the app's own news article (MainActivity, real site page). Back returns to the conversation with the card kept. Light, dark and font 2.0 all look OK. |

### Re-check c54f6d86 (run 6 = 51386373670, `w39k_36x`, Gboard, light)

The keyboard finding is fixed:
1. After a BgGPT answer, opening Gboard leaves „Докладвай отговора“ visible just above the field (1215–1268 px, field top 1346).
2. Hiding the keyboard keeps the end in view.
3. When scrolled up to the greeting, opening the keyboard does not move the greeting (top 515 → 515).
4. A second question sent with Gboard open appears normally with its answer. The app closes the keyboard on send, as designed.
5. „а само наличните?“ now reads „Детски книги, само наличните в каталога: 95 заглавия, 400 екземпляра.“ without „от тях“.

Safety: POST ask 1, BLOCKED 0, YAVORA-LEAK 0. The app had 0 FATAL and 0 ANR. Full-size screenshots: w39k_36x/shots/owner/kbd/k1-keyboard-end, k5-only-available.

### ЯВОРА with Claude, bea13790 (run 7 = 51397445712: `w39y_36x` light, `w39z_36x` dark, `w39w_36x` font 2.0 + tablet; run 8 = 51412621054: `w39y_26`)

Demo: y-claude (GET `claude:true`; POST with terms 2026-12-c → engine claude, steps site→deep→wiki→web→write, long 3-paragraph answer), y-web, y-reserve. The terms of every POST are logged by the demo.

| # | check | result |
|---|---|---|
| 1 | offer, Claude consent (top / bottom / empty box), accept, long answer, reveal, web, reserve — light and dark | PASS. „Попитай Claude“ + „Claude ще прочете…“. The consent shows the 18+ box, „Политика за поверителност“, „Приемам и питам“, the outlined „Само BgGPT (от 14 години)“ and „Не, благодаря“. Empty box → „Отбележете, че приемате условията.“ with POST 0. Accept → POST +1 with terms 2026-12-c. Steps: Обмислям по-задълбочено… → Търся в Уикипедия… → Търся в интернет… → Пиша отговора… The long answer card starts at its top (tag at y 368, under the bar). In the recording the card appears at +3.70 s and the visible text is complete by ~+6.2 s (≈2.5 s; by the app's formula ≈3.2 s for the whole text), so under 4 s. Web: „На нашия сайт няма отговор. Това е намерено в интернет — проверете източника:“ + „Създадено от Claude на Anthropic по текстове от посочените страници“; the link opens Chrome (first-run screen), and Back returns with the answer kept. Reserve: tag „Изкуствен интелект · BgGPT 4“, note „Създадено от BgGPT на INSAIT…“. |
| 2 | „Само BgGPT“ | PASS. It shows the BgGPT consent (14+ box, no privacy link, no „Само BgGPT“). If declined, nothing is remembered: asking again gets the Claude offer and consent. Accepted → POST terms 2026-12-a. After an app restart the auto request still uses 2026-12-a. Settings then shows „BgGPT се включва сам“ / „Оттегли съгласието за BgGPT“; withdrawal → next time the Claude offer and consent again. |
| 3 | BgGPT consent while Claude is off, then Claude on | PASS (dark). With Claude off: offer „Попитай BgGPT“, BgGPT consent, POST terms 2026-12-a. After Claude is switched on: POST unchanged (no automatic request); „Попитай Claude“ opens the Claude consent with „Само BgGPT“. |
| 4 | phone number | PASS. POST unchanged; notice „Във въпроса има лични данни…“ (36 light and dark, 26). |
| 5 | font 2.0, tablet | PASS. The consent and its buttons fit at font 2.0. The long answer starts at its top (font 2.0 tag y 365; tablet portrait y 961 with the whole answer and note visible; landscape y 230). |
| 6 | privacy link inside the consent | PASS. The in-app „Политика за поверителност“ page opens; Back returns to the same consent card with the tick state and the error kept. |
| 7 | API 26 short pass | PASS for the offer, consent, empty-box error, accept (2026-12-c), steps, long answer from the top and the phone number. Web and reserve did not run on 26: by run 8 the live site answered „Кога е роден Васил Левски?“ itself („Васил Левски – рождена дата … 18 юли 1837 г.“), so no AI request was made. That is test data, not an app fault; both were checked on 36 light and dark. |
| 8 | crashes / ANR | PASS. The app had 0 FATAL and 0 ANR in all four parts; the ANRs in w39z were in com.google.android.gms.persistent. |

Safety: BLOCKED 0 and YAVORA-LEAK 0 in every part; all requests were answered inside the app.

Harness faults: run 7 API 26 did not switch to the Bulgarian locale (Още had no „Попитай ЯВОРА“), so it was re-run as run 8. In the logs the step sampler catches only some steps; the recording shows all of them.

Owner screenshots (full size): w39y_36x/shots/owner/yavora-claude-light/c01-offer … c10-settings-bggpt and w39z_36x/shots/owner/yavora-claude-dark/c01 … c09-settings. The steps and reveal recording is in w39y_36x/sheets/an-claude-long and shots/owner/anim/claude-long-*.

Local answers (run 1, the same in light and dark):
- q1 Председател: Пламен Христов (Контакти) + „Питахте за друго? Попитай BgGPT“
- q2 Клуб за народни танци: Ради Мирчев
- q3 „този уикенд“: „…няма обявени прояви. Най-близките предстоящи:“ Коледа 18–23 ДЕК (днес), Нова година 21–23, … This is correct for 26–27 Dec.
- q4 „какво предстои“: only „Културният календар … е на страницата „Събития““, with no list (ODD — q3 gives a list)
- q5 Коледа 18–23 декември 2026 (днес)
- q6 Детски книги: 104 заглавия, 462 екземпляра, 400 налични
- q7 само наличните: „95 заглавия, 400 екземпляра, от тях 400 налични“ (the last part is redundant when only available copies are counted)
- q8 news „С хоро и песен във Водица“, 26.09.2026 (right; given as „Най-близкото до въпроса…“)
- q9 Работно време (Контакти)
- q10 „Моля! Ако потрябва още нещо — питайте.“ + chips
- q11 „Най-близкото…“: Името на читалището + the news „Дигитален клуб…“ and „Еньовден…“. These match only on the name „Васил Левски“ — noise. The BgGPT offer follows.

Harness faults (fixed, not app problems):
- run 1: „Попитай BgGPT“ was below the fold, so the consent / motion / short-pass AI steps were skipped.
- run 1: the Settings withdrawal was tried after terms had already withdrawn consent.
- run 2: „Нов разговор“ was tapped by content-desc, but at normal font it is a text button. The conversation was never cleared, so run 2's ready=false, new-conversation and motion results are invalid.
- run 2: after decline the panel is gone (by design). The harness waited for an offer that only the greeting text mentioned.
- run 3: animator 0 was set while ЯВОРА was in front; the app reads it on resume.
- run 3: rot() waited past the answer.
- Throughout: the answer extractor lists texts from the top when the question bubble has scrolled off (e.g. „Дигитален клуб…“ in the logs).

Owner screenshots (full size, animation at rest):
- light: w39l_36x/shots/owner/yavora-light/y01–y08 · w39a_36x/shots/owner/yavora-light/y08–y17 (run 3) · w39n_36x/shots/owner/yavora-light/y18-near
- dark: w39d_36x/shots/owner/yavora-dark/y01–y08 · w39a_36x/shots/owner/yavora-dark/y08, y09, y11, y12, y13, y16 · w39n_36x/shots/owner/yavora-dark/y18-near
- motion frames: w39m_36x/shots/owner/anim/ai-steps-{25,mid,75,end} and ai-steps-anim0-* (run 4)


Emulator check of ЯВОРА (wave39/integ a5e22732 — the assistant, local answers + BgGPT through the site's
`/api/javora`). Not a release candidate: the owner approves the screenshots first. Release builds (prodRelease, minified,
throwaway key) are only used for the cold start against 1.2.58 and the APK size — ЯВОРА is never opened in them.

SAFETY: ЯВОРА runs only in the devDebug build with `w39-devstamp.py`: an OkHttp interceptor on the two ЯВОРА clients
answers `/api/javora` (GET ready; POST ask — NDJSON with ~1.5 s between the steps) and `/api/javora/report` inside the
app and never calls proceed; a network interceptor on the app's base client blocks any `/api/javora…` request that got as
far as the network (files/yavora-leak-log, „YAVORA-LEAK“ in logcat). Each part ends with „YAVORA SAFETY“: answered in
the app N, BLOCKED 0. Flag files choose the demo reply (site answer, wiki, not found ± article, 429, cut stream,
terms:true, ready=false, report ok / 404 / offline). All other site data (index, quick answers, news, events,
catalogue) is the real public site.

- `w39l_36x` / `w39d_36x` — light / dark: fresh install with an empty cache and a question at once; entries (Начало leaf,
  search empty and with a query, Още); the 11 questions answered locally (each answer logged as `ANSWER qN`).
- `w39a_36x` — consent (empty box → error, decline, accept), auto-ask, the switch, a phone number (nothing sent), the
  reply kinds, the report (sent / 404 → e-mail offer / offline), terms:true (no loop), withdrawal in Settings.
- `w39m_36x` — the motion (recordings, animations on / animator 0), rotation, leaving, unfinished question, „Нов
  разговор“ and Home during a request, the keyboard.
- `w39o_36x` / `w39o_26` — short pass + airplane mode (local answers, no BgGPT offer), font 2.0 (36).
- `w39t_36x` — tablet 1600x2560 in portrait and landscape. `w39c_36x` — cold start against 1.2.58.
- `w39n_36x` (run 5, devDebug of 93a15e5b — wave39/integ with the new BgGPT reply state): demo flag y-near →
  `found:false` + `near` (С хоро и песен във Водица) + `article` (Водица); the card light / dark (owner y18-near), the page
  link → the app's own news screen → back to the conversation, font 2.0 light. The release builds of the cold start and
  the APK size stay a5e22732.
- `w39k_36x` (run 6, devDebug of c54f6d86): Gboard, light — after a BgGPT answer the field is tapped (the end of the last
  card, „Докладвай отговора“, must stay above the keyboard), hidden again, scrolled to the greeting + keyboard (no jump),
  a second question sent with the keyboard open, „детски книги“ → „а само наличните?“ (no „от тях N налични“).
- run 7, devDebug of bea13790 (ЯВОРА with Claude). Demo flags: y-claude (GET `claude:true`; a POST with terms 2026-12-c
  is answered with engine claude — steps site→deep→wiki→web→write and a long 3-paragraph site answer), y-web (a web
  answer with an https source), y-reserve (engine bggpt); every POST line of the demo log carries `terms=`.
  `w39y_36x` light: offer, Claude consent (top / bottom / empty box), the privacy link, „Само BgGPT“ (declined → not
  remembered; accepted → 2026-12-a, kept after a restart), accept → 2026-12-c, steps, long answer + recording, web,
  reserve, phone number, Settings + withdrawal. `w39z_36x` dark: the same owner shots + Claude switched on after a
  BgGPT consent (offer, no automatic request). `w39w_36x` font 2.0 + tablet both orientations. `w39y_26` short pass.


## Runs and parts

debug/w30-check (runs in runs.txt, latest 51412621054 @ 2560366). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w39a_36x | COMPLETE; part=w39a_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w39c_36x | COMPLETE; part=w39c_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w39d_36x | COMPLETE; part=w39d_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w39k_36x | COMPLETE; part=w39k_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w39l_36x | COMPLETE; part=w39l_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w39m_36x | COMPLETE; part=w39m_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w39n_36x | COMPLETE; part=w39n_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w39o_26 | COMPLETE; part=w39o_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w39o_36x | COMPLETE; part=w39o_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w39t_36x | COMPLETE; part=w39t_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w39w_36x | COMPLETE; part=w39w_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w39y_26 | COMPLETE; part=w39y_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w39y_36x | COMPLETE; part=w39y_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w39z_36x | COMPLETE; part=w39z_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest)
devDebug 1.2.59 bea1379 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001900, w39-devstamp.py (yavora demo: /api/javora answered inside the app, the network guard; no FLAG_SECURE, demo reader Тихомир))
1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest)
app-base.apk 5456252 bytes
app-devstamp.apk 32719927 bytes
app.apk 5567540 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4542531 | 8853776
res | 498377 | 1420710
resources.arsc | 439244 | 439244
assets/dexopt | 23958 | 23958
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5928 | 26796
META-INF | 846 | 1288
TOTAL (entries) | 5532875 | 10816716

### APK size, ЯВОРА against 1.2.58 (same build setup)

group | 1.2.58 (bytes, compressed) | ЯВОРА | delta
---|---|---|---
dex | 4460726 | 4542531 | +81805
res (other) | 498378 | 498377 | -1
resources.arsc | 409828 | 439244 | +29416
assets | 23898 | 23958 | +60
lib/arm64-v8a | 8498 | 8498 | +0
lib/x86_64 | 6970 | 6970 | +0
lib/armeabi-v7a | 6523 | 6523 | +0
other | 5929 | 5928 | -1
META-INF | 847 | 846 | -1
APK file | 5456252 | 5567540 | +111288 (+108.7 KiB, +2.04 %)
without lib/x86_64 (the shipped ABIs) | | | +111288 (+108.7 KiB)

## w39a_36x

```
part w39a_36x; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4059 ms
## A1. Consent: the box empty → the error; decline; accept
YFLAGS []: 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
ANSWER offer [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
SHOT owner/yavora-light/y08-offer: text="Кога е роден Васил Левски?" content-desc="Вие: Кога е роден Васил Левски?" text="Най-близкото до въпроса, което намерих на сайта:" text="Името на читалището" text="справка" text="Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от мла
CONSENT shown: consent SHOWN; error no; offer no; POSTs 0
SHOT owner/yavora-light/y09-consent: text="Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец" text="новина · 24 юни 2026 г." text="С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден." text="Преди първия въпрос" text="Ще отговори и
CONSENT accept with the box empty: consent SHOWN; error SHOWN; offer no; POSTs 0
SHOT owner/yavora-light/y10-consent-error: text="Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец" text="новина · 24 юни 2026 г." text="С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден." text="Преди първия въпрос" text="Ще отговори и
CONSENT declined: consent no; error no; offer no; POSTs 0
IME now: org.pc.helper/.Ime
ANSWER offer-again [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
SHOT owner/yavora-light/y11-ai-steps: text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Еньовден в
CONSENT accepted → asked: POSTs 0 → 1; Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньо
SHOT owner/yavora-light/y12-ai-site: text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Еньовден в
## A2. Auto-ask afterwards; the switch „BgGPT се включва сам“
IME now: org.pc.helper/.Ime
ANSWER auto-on [Кой е първият учител в Яворец?]: Книги в библиотеката · НЧ „Васил Левски – 1922“ Из историята Началото на книжовността в Яворец 1909 Организирано читалищно дело По инициатива на Влади Илиев , секретаря Христо Лалев и… | село Яворец - история | история | Станчо Христов Йонков Заслужил учител Роден 19.01.1909 г. в Яворец. | Рожба на читалището | публикация | и граждански следи у Яворец, една която стана и учител на по-младите от нас в борбата ръководител против фашизма. генерация в за Тези хора се вляха в един здрав и завидно с д р у ж ен… | Изкуствен интелект · BgGPT 4 | (тестов отговор от сайта) Читалището е отворено от понеделник до петък. Въпрос: Кой е първият учител в Яворец? | Откъде е отговорът | Контакти · страница | 
AUTO on: POSTs 1 → 2 (expected +1 without the button)
AUTO switch tapped: checked=false selected=false bounds=[42,2190][1038,2316]
IME now: org.pc.helper/.Ime
ANSWER auto-off [Какво е хоро?]: Най-близкото до въпроса, което намерих на сайта: | С хоро и песен във Водица | новина · 26 септември 2026 г. | През почивните дни фолклорна група „Явор“ към НЧ „Васил Левски – 1922“ – с. Яворец взе участие във фестивала „С хоро и песен във Водица всяка есен“, който се проведе в с. Водица, община… | Клуб за народни танци | страница | танц — с игра, смях и любов към хорото. | Обучение по народни танци | новина · 16 май 2026 г. | Когато две села се хванат на едно хоро – Яворец и Батошево заедно в танца 🕺 Онази обява (за 16 май, 15:00 ч., с гост-лектор Георги Христов) се оказа не просто покана, а историческа следа… | Не е това, което търсите? | BgGPT ще прочете новините и страниците на сайта, а 
AUTO off: POSTs 2 → 2 (expected +0, the offer instead); offer shown
## A2b. Withdrawal in Settings (consent valid now) → the next BgGPT question asks for consent again
SETTINGS rows: [text="BgGPT се включва сам" text="Оттегли съгласието за BgGPT" ]
WITHDRAW: snackbar SHOWN
WITHDRAW: the rows after it [] (expected gone)
OPENED via more: title yes; text="Какво е хоро?" content-desc="Вие: Какво е хоро?" text="Най-близкото до въпроса, което намерих на сайта:" text="С хоро и песен във Водица" text="новина · 26 септември 2026 г." text="През почивнит
IME now: org.pc.helper/.Ime
ANSWER after-withdraw [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
AFTER WITHDRAW: consent SHOWN; error no; offer no; POSTs 2 (POSTs 2 → 2, expected +0)
RE-ACCEPTED: POSTs 3
## A3. A phone number in the question — nothing may be sent
IME now: org.pc.helper/.Ime
ANSWER personal [Кой е на телефон 0888 000 000?]: Връзка с читалището | Телефони: Пламен Христов (председател) — 0897 284 168; Даниела Цвяткова (секретар) — 0878 911 273. Имейл: chitalishte_yavorec@abv.bg. Адрес: пл. 9-ти Септември 3, с. Яворец. | Източник: Контакти | Питахте за друго? | Попитай BgGPT
PERSONAL local: POSTs 3 → 3 (must stay)
PERSONAL via „Попитай BgGPT“: POSTs 3 → 3 (must stay); notice „Във въпроса има лични данни“ SHOWN
SHOT owner/yavora-light/y16-personal: text="Изкуствен интелект · BgGPT 4" text="(тестов отговор от сайта) Читалището е отворено от понеделник до петък. Въпрос: Кога е роден Васил Левски?" text="Откъде е отговорът" text="Контакти · страница" text="Създадено от BgGPT на INSAIT по текстове от сайта. Може да съдържа грешки." text="Докладвай
## A4. The reply kinds (flag files): wiki, not found, not found + article, 429, cut stream, ready=false
YFLAGS [y-wiki]: y-wiki 
OPENED via more: title yes; text="Изкуствен интелект · BgGPT 4" text="(тестов отговор от сайта) Читалището е отворено от понеделник до петък. Въпрос: Кога е роден Васил Левски?" text="Откъде е отговорът" text="Контакти · страниц
IME now: org.pc.helper/.Ime
ANSWER ai-wiki [Кога е роден Васил Левски?]: Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Изкуствен интелект · BgGPT 4 | На нашия сайт няма отговор. Това е от Уикипедия: | (тестов отговор от Уикипедия) Васил Левски е роден на 18 юли 1837 г. в Карлово. Въпрос: Кога е роден Васил Левски? | Откъде е отговорът | Васил Левски · Уикипедия | Създадено от BgGPT на INSA
AI wiki: offer no; note [text="На нашия сайт няма отговор. Това е от Уикипедия:" text="Създадено от BgGPT на INSAIT по текстове от Уикипедия (CC BY-SA). Може да съдържа грешки." ]; POSTs 4
SHOT owner/yavora-light/y13-ai-wiki: text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец" text="новина · 24 юни 2026 г." text="С много настрое
YFLAGS [y-notfound]: y-notfound 
OPENED via more: title yes; text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Е
IME now: org.pc.helper/.Ime
ANSWER ai-notfound [Кога е роден Васил Левски?]: Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Изкуствен интелект · BgGPT 4 | Не открих сигурен отговор 
AI notfound: offer no; note [text="Не открих сигурен отговор на този въпрос. Най-добре попитайте читалището." ]; POSTs 5
SHOT owner/yavora-light/y14-not-found: text="Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото." text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „
YFLAGS [y-article]: y-article 
OPENED via more: title yes; text="Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото." text="Дигитален клуб в Народно читалище „Васил Левски–1922“"
IME now: org.pc.helper/.Ime
ANSWER ai-article [Кога е роден Васил Левски?]: Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Изкуствен интелект · BgGPT 4 | Не открих сигурен отговор 
AI article: offer no; note [text="Не открих сигурен отговор на този въпрос. Може да потърсите темата в Уикипедия:" ]; POSTs 6
YFLAGS [y-429]: y-429 
OPENED via more: title yes; text="Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото." text="Дигитален клуб в Народно читалище „Васил Левски–1922“"
IME now: org.pc.helper/.Ime
ANSWER ai-busy [Кога е роден Васил Левски?]: Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Твърде много въпроси за м
AI busy: offer no; note [text="Твърде много въпроси за минута. Опитайте след малко." ]; POSTs 7
SHOT owner/yavora-light/y17-busy: text="Името на читалището" text="справка" text="Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото." text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за
YFLAGS [y-cut]: y-cut 
OPENED via more: title yes; text="Името на читалището" text="справка" text="Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото." text="Дигитален кл
IME now: org.pc.helper/.Ime
ANSWER ai-cut [Кога е роден Васил Левски?]: Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Няма връзка с BgGPT. Опит
AI cut: offer no; note [text="Няма връзка с BgGPT. Опитайте пак след малко." ]; POSTs 8
YFLAGS [y-notready]: y-notready 
OPENED via more: title yes; text="Най-близкото до въпроса, което намерих на сайта:" text="Името на читалището" text="справка" text="Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиес
READY=false: subtitle [text="отговаря от данните на сайта и каталога"]; BgGPT on the screen: []
IME now: org.pc.helper/.Ime
ANSWER notready [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
READY=false ask: POSTs 8 → 8 (expected +0); offer no
## A5. The report: sent; 404 → the e-mail offer; offline
YFLAGS []: 
OPENED via more: title yes; text="Кога е роден Васил Левски?" content-desc="Вие: Кога е роден Васил Левски?" text="Най-близкото до въпроса, което намерих на сайта:" text="Името на читалището" text="справка" text="Името „Васил Ле
IME now: org.pc.helper/.Ime
ANSWER report-ok [Кога е роден Васил Левски?]: Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Изкуствен интелект · BgGPT 4 | (тестов отговор от сайта) Читалището е отворено от понеделник до петък. Въпрос: Кога е роден Васил Левски? | Откъде е отговорът | Контакти · страница | Създадено
SHOT owner/yavora-light/y15-report: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Докладвай отговора" text="Какво не е наред с отговора?" text="Грешен е" text="Обиден или вреден е" text="Друго" text="До читалището се изпращат само въпросът ви, отговорът, откъде е той (сайта или Уикипе
REPORT ok: thanks SHOWN; unavailable+e-mail no/no; offline no; reports 1
YFLAGS []: 
OPENED via more: title yes; text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обсто
IME now: org.pc.helper/.Ime
ANSWER report-404 [Кога е роден Васил Левски?]: Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Изкуствен интелект · BgGPT 4 | (тестов отговор от сайта) Читалището е отворено от понеделник до петък. Въпрос: Кога е роден Васил Левски? | Откъде е отговорът | Контакти · страница | Създадено
YFLAGS [y-report404]: y-report404 
REPORT 404: thanks no; unavailable+e-mail SHOWN/button; offline no; reports 2
YFLAGS []: 
OPENED via more: title yes; text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обсто
IME now: org.pc.helper/.Ime
ANSWER report-offline [Кога е роден Васил Левски?]: Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Изкуствен интелект · BgGPT 4 | (тестов отговор от сайта) Читалището е отворено от понеделник до петък. Въпрос: Кога е роден Васил Левски? | Откъде е отговорът | Контакти · страница | Създадено
YFLAGS [y-offline]: y-offline 
REPORT offline: thanks no; unavailable+e-mail no/no; offline SHOWN; reports 3
YFLAGS []: 
## A6. terms:true → consent again → no loop
YFLAGS [y-terms]: y-terms 
OPENED via more: title yes; text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обсто
IME now: org.pc.helper/.Ime
ANSWER terms [Кога е роден Васил Левски?]: Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Преди първия въпрос | Ще отговори изкуствен интелект — BgGPT 4 на INSAIT, създаден върху модела Gemma на Google. | • | Изпращат се въпросът ви и откъси от нашия сайт. Ако отговорът не е там, търсим темата в Уикипедия. | Не пишете имена, телефони, ЕГН и здравни данни. | Може да сгреши. Проверете по посочения източник. | После BgGPT ще се включва сам, когато аз нямам точен отговор. Може да го изключите. | На поне 14 години съм и приемам общите условия на BgGP
TERMS 1: consent SHOWN; error no; offer no; POSTs 12; outdated no
TERMS 2 (accepted again, the server still says terms): consent no; error no; offer no; POSTs 13; outdated SHOWN; POSTs 11 → 13 (a loop would keep growing)
TERMS after 15 s more: POSTs 13
YFLAGS []: 
## A8. Dark: the AI shots
YFLAGS []: 
OPENED via more: title yes; text="Кога е роден Васил Левски?" content-desc="Вие: Кога е роден Васил Левски?" text="Най-близкото до въпроса, което намерих на сайта:" text="Името на читалището" text="справка" text="Името „Васил Ле
IME now: org.pc.helper/.Ime
ANSWER dark-offer [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
SHOT owner/yavora-dark/y08-offer: text="Кога е роден Васил Левски?" content-desc="Вие: Кога е роден Васил Левски?" text="Най-близкото до въпроса, което намерих на сайта:" text="Името на читалището" text="справка" text="Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от мла
SHOT owner/yavora-dark/y09-consent: text="Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец" text="новина · 24 юни 2026 г." text="С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден." text="Преди първия въпрос" text="Ще отговори и
SHOT owner/yavora-dark/y11-ai-steps: text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Еньовден в
SHOT owner/yavora-dark/y12-ai-site: text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Еньовден в
YFLAGS [y-wiki]: y-wiki 
OPENED via more: title yes; text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обсто
IME now: org.pc.helper/.Ime
ANSWER ai-wiki [Кога е роден Васил Левски?]: Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Изкуствен интелект · BgGPT 4 | На нашия сайт няма отговор. Това е от Уикипедия: | (тестов отговор от Уикипедия) Васил Левски е роден на 18 юли 1837 г. в Карлово. Въпрос: Кога е роден Васил Левски? | Откъде е отговорът | Васил Левски · Уикипедия | Създадено от BgGPT на INSA
AI wiki: offer no; note [text="На нашия сайт няма отговор. Това е от Уикипедия:" text="Създадено от BgGPT на INSAIT по текстове от Уикипедия (CC BY-SA). Може да съдържа грешки." ]; POSTs 15
SHOT owner/yavora-dark/y13-ai-wiki: text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец" text="новина · 24 юни 2026 г." text="С много настрое
YFLAGS []: 
OPENED via more: title yes; text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Е
IME now: org.pc.helper/.Ime
ANSWER dark-personal [Кой е на телефон 0888 000 000?]: Връзка с читалището | Телефони: Пламен Христов (председател) — 0897 284 168; Даниела Цвяткова (секретар) — 0878 911 273. Имейл: chitalishte_yavorec@abv.bg. Адрес: пл. 9-ти Септември 3, с. Яворец. | Източник: Контакти | Питахте за друго? | Попитай BgGPT
SHOT owner/yavora-dark/y16-personal: text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — из
YFLAGS []: 
YAVORA SAFETY ai: requests answered inside the app: 33 (POST ask 15, reports 3); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39a_36x (API 36, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w39a_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 4 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.59 (2001900) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1831 мс, последен 1831 мс | Пълно показване: медиана 1831 мс, последно 1831 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.59 (2001900)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1831 мс, последен 1831 мс" text="Пълно показване: медиана 1831 мс, последно 1831 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4461', '13145']): 175 in 36 groups
      48  W/Codec2Client: query -- param skipped: index = #.
      34  W/ColorUtils: expected specified color aspects (#:#:#:#)
      16  W/HWUI: Image decoding logging dropped!
      12  E/MediaCodec: Media Quality Service not found.
      12  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
       7  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/HWUI: Unknown dataspace #
       2  W/yavorec.app.dev: Suspending all threads took: #.#ms
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/yavorec.app.dev: Verification of void okhttp#.ConnectionPool.<init>(int, long, java.util.concurrent.TimeUnit) took #.#ms (#.# b
       1  W/yavorec.app.dev: Verification of kotlin.Unit org.chyavorec.app.ui.screens.home.HomeScreenKt.$r#$lambda$#_hcH#OTTtJFU--#I#rmbNgQ
       1  W/yavorec.app.dev: Verification of kotlinx.serialization.KSerializer kotlinx.serialization.builtins.BuiltinSerializersKt.IntArray
       1  W/yavorec.app.dev: Verification of okio.HashingSink okio.Okio.hashingSink(okio.Sink, java.security.MessageDigest) took #.#ms (#.#
       1  W/yavorec.app.dev: Verification of void androidx.compose.runtime.BroadcastFrameClock$FrameAwaiter.resume(long) took #.#ms (#.# by
       1  W/yavorec.app.dev: Verification of void com.airbnb.lottie.compose.LottieAnimationKt.LottieAnimation(com.airbnb.lottie.LottieCompo
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#fc#dc-d#c#-#c#c-ba#-f#cebccb#ca, generation=#)
       1  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/yavorec.app.dev: Verification of kotlinx.serialization.KSerializer org.chyavorec.domain.model.ContentBlock$Companion.serializer
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#b#d
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#c#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#b#
       1  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
contact sheets: 5 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['13145']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=42 total=42
== Davey: 5
   davey events=5 max=949ms median=898ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w39c_36x

```
part w39c_36x; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## C-base-1. 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-1: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252;  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-1 installed n=5 min=2938ms median=3148ms max=3839ms  all=[3839, 3055, 2938, 3321, 3148]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-1 speed-prof n=5 min=2350ms median=2750ms max=3139ms  all=[2350, 3139, 2923, 2750, 2599]  states=['COLD']
## C-new-1. 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-1: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540;  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-1 installed n=5 min=2455ms median=2914ms max=3163ms  all=[2455, 2996, 2914, 2649, 3163]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-1 speed-prof n=5 min=2520ms median=2666ms max=2994ms  all=[2749, 2666, 2994, 2563, 2520]  states=['COLD']
## C-new-2. 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-2: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540;  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-2 installed n=5 min=2478ms median=3105ms max=3452ms  all=[2478, 3119, 3452, 3105, 2484]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-2 speed-prof n=5 min=2460ms median=2688ms max=2893ms  all=[2517, 2460, 2688, 2832, 2893]  states=['COLD']
## C-base-2. 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-2: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252;  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-2 installed n=5 min=2595ms median=3127ms max=3242ms  all=[3127, 3242, 2841, 3153, 2595]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-2 speed-prof n=5 min=2336ms median=2732ms max=3054ms  all=[2336, 3054, 3023, 2680, 2732]  states=['COLD']
## C9. Cold start summary (TotalTime of am start -W, ms; 10 per build and mode)
START base-installed-all n=10 min=2595ms median=3138ms max=3839ms  all=[3839, 3055, 2938, 3321, 3148, 3127, 3242, 2841, 3153, 2595]  states=['COLD']
START new-installed-all  n=10 min=2455ms median=2955ms max=3452ms  all=[2455, 2996, 2914, 2649, 3163, 2478, 3119, 3452, 3105, 2484]  states=['COLD']
START base-sp-all        n=10 min=2336ms median=2741ms max=3139ms  all=[2350, 3139, 2923, 2750, 2599, 2336, 3054, 3023, 2680, 2732]  states=['COLD']
START new-sp-all         n=10 min=2460ms median=2677ms max=2994ms  all=[2749, 2666, 2994, 2563, 2520, 2517, 2460, 2688, 2832, 2893]  states=['COLD']
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39c_36x (API 36, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w39c_36x app FATAL blocks: 0; ANR of the app: 0
12-23 13:43:38.303   630  2797 E ActivityManager: ANR in com.google.android.gms.persistent
12-23 13:43:38.303   630  2797 E ActivityManager: PID: 1334
12-23 13:43:38.303   630  2797 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: компилиран | Студен старт · 14 | Първи кадър: медиана 2656 мс, последен 2325 мс | Пълно показване: медиана 3031 мс, последно 2458 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.58 (2001800)" text="Профил: компилиран" text="Студен старт · 14" text="Първи кадър: медиана 2656 мс, последен 2325 мс" text="Пълно показване: медиана 3031 мс, последно 2458 мс" text="Няма записани грешки." content-desc=
APP W/E lines (pids ['4053', '5292', '5770', '5887', '6017', '6099', '6174', '6315', '6407', '6490', '6595', '6673', '6769', '6845', '7094', '7398', '7544', '7618', '7689', '7771', '7843', '7914', '8009', '8082', '8159', '8251', '8326', '8398', '8626', '8911', '9057', '9130', '9204', '9276', '9348', '9419', '9515', '9586', '9658', '9731', '9804', '9876', '10109', '10400', '10538', '10614', '10688', '10779', '10866', '10937', '11036', '11112', '11186', '11256', '11329', '11403']): 3210 in 46 groups
     971  W/Codec2Client: query -- param skipped: index = #.
     710  W/ColorUtils: expected specified color aspects (#:#:#:#)
     298  W/HWUI: Image decoding logging dropped!
     244  E/MediaCodec: Media Quality Service not found.
     244  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     244  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      56  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      56  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      56  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      56  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      56  W/HWUI: Unknown dataspace #
      56  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      56  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      15  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
      12  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zn#@deea#ad
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=ko#@#e#
       8  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=ko#@#ba#d#
       4  W/g.chyavorec.app: Suspending all threads took: #.#ms
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zn#@#e#
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zn#@#e#c#
       4  W/AMessage: failed to deliver message as target handler # is gone.
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=ko#@#ad#a#
       3  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at android.content.SharedPreferences android
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=ko#@deea#ad
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=ko#@#e#b#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zn#@cb#f#b
       2  W/g.chyavorec.app: Long monitor contention with owner tn# Dispatcher (#) at se# em#.i(int)(r#-map-id-#f#a#defb#da#f#fe#c#f#e#e#f#
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object u#.t(java.lang.Object)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4053', '5292', '5770', '5887', '6017', '6099', '6174', '6315', '6407', '6490', '6595', '6673', '6769', '6845', '7094', '7398', '7544', '7618', '7689', '7771', '7843', '7914', '8009', '8082', '8159', '8251', '8326', '8398', '8626', '8911', '9057', '9130', '9204', '9276', '9348', '9419', '9515', '9586', '9658', '9731', '9804', '9876', '10109', '10400', '10538', '10614', '10688', '10779', '10866', '10937', '11036', '11112', '11186', '11256', '11329', '11403']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 150
   skipped-frames events=150 max=161 total=7169
== Davey: 320
   davey events=320 max=2642ms median=942ms
== NativeLink: 56
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w39d_36x

```
part w39d_36x; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## F-dark. Fresh install, empty cache: ЯВОРА at once, „работно време“
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
FRESH: busy for 6 s; answer: Работно време на читалището | Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни. | Източник: Контакти; „не открих нищо“ no
SHOT y39/dark/fresh-answer: text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — из
## E-dark. Entries: Начало (leaf), search (empty and with a query), Още
SHOT owner/yavora-dark/y01-home-entry: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Наум Охридски" text="Честит имен ден на Наум, Бисер, Бисера, Бистра и всички, които празнуват!" text="Всички имена (5)" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" te
OPENED via home: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
SHOT owner/yavora-dark/y04-greeting: text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — из
ENTRY search (empty): ЯВОРА row SHOWN; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина…" content-desc="Сканирай баркод" text="Всички" text="Книги" text="Новини" text="Събития" 
IME now: org.pc.helper/.Ime
ENTRY search („кога е Коледа“): ЯВОРА row [text="Попитай ЯВОРА: „кога е Коледа“"]
OPENED via search: title yes; text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, щ
SHOT y39/dark/y02-search-entry-opened: text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — изкуствен интел
SEARCH → ЯВОРА asked: Коледа — Дядо Коледа пристига — 18–23 декември 2026. | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | днес | Източник: Културен календар
IME now: org.pc.helper/.Ime
SHOT owner/yavora-dark/y02-search-entry: text="читалище" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Попитай ЯВОРА: „читалище“" 
OPENED via more: title yes; text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, щ
SHOT owner/yavora-dark/y03-more-entry: text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Попитай ЯВОРА" text="Помощникът на читалището отговаря на въпроси" text="Стани член" 
## Q-dark. The questions, answered locally (no consent)
OPENED via more: title yes; text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, щ
IME now: org.pc.helper/.Ime
ANSWER q1 [Кой е председател на читалището?]: Председател | Председател на читалището е Пламен Христов. | Източник: Контакти | Питахте за друго? | Попитай BgGPT
SHOT owner/yavora-dark/y05-quick-answer: text="Работно време на читалището" text="Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни." text="Източник: Контакти" text="кога е Коледа" content-desc="Вие: кога е Коледа" text="Коледа — Дядо Коледа пристига — 18–23 декември 2026." text="18–23" text="
IME now: org.pc.helper/.Ime
ANSWER q2 [Кой води танцовия клуб?]: Ръководител на Клуба за народни танци | Ръководител на Клуба за народни танци е Ради Мирчев. | Източник: Клуб за народни танци | Питахте за друго? | Попитай BgGPT
IME now: org.pc.helper/.Ime
ANSWER q3 [какво има този уикенд]: За „този уикенд“ в календара на читалището няма обявени прояви. Най-близките предстоящи: | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | днес | 21–23 | Нова година | Новогодишни тържества и програма в читалището. | 2 | ЯНУ | Блага Димитрова | 105 г. от рождението на Блага Димитрова — българска писателка, поетеса и литературна критичка (1922–2003). | БИБЛИОТЕКА | след 10 дни | Източник: Културен календар | следващия месец | какво има този уикенд | Питахте за друго? | Попитай BgGPT
SHOT owner/yavora-dark/y06-events: text="Източник: Клуб за народни танци" text="какво има този уикенд" content-desc="Вие: какво има този уикенд" text="За „този уикенд“ в календара на читалището няма обявени прояви. Най-близките предстоящи:" text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" text="Коледни тържества в читалищ
IME now: org.pc.helper/.Ime
ANSWER q4 [какво предстои]: Предстоящи събития | Културният календар с всички събития месец по месец е на страницата „Събития“. | Източник: Събития
IME now: org.pc.helper/.Ime
ANSWER q5 [кога е Коледа]: Коледа — Дядо Коледа пристига — 18–23 декември 2026. | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | днес | Източник: Културен календар
IME now: org.pc.helper/.Ime
ANSWER q6 [детски книги]: Детски книги в каталога: 104 заглавия, 462 екземпляра, от тях 400 налични. | Забравеният пролетта | Даниела Пенчева | налична  ·  2024 · книга · за деца | Пътят на пътя | Георги Георгиев | Студеният мечтите | Петър Йорданов | Сянката на реката | Димитър Ангелов | налична  ·  2022 · книга · за деца | Покажи всички (104) | Източник: Електронен каталог
SHOT owner/yavora-dark/y07-books: text="18–23" text="ДЕК" text="Коледни тържества в читалището и ДГ „Дъга“." text="КОЛЕДНО" text="днес" text="Източник: Културен календар" text="детски книги" content-desc="Вие: детски книги" text="Детски книги в каталога: 104 заглавия, 462 екземпляра, от тях 400 налични." text="Забравеният пролетта" 
IME now: org.pc.helper/.Ime
ANSWER q7 [а само наличните?]: Детски книги, само наличните в каталога: 95 заглавия, 400 екземпляра, от тях 400 налични. | Забравеният пролетта | Даниела Пенчева | налична  ·  2024 · книга · за деца | Пътят на пътя | Георги Георгиев | Студеният мечтите | Петър Йорданов | Сянката на реката | Димитър Ангелов | налична  ·  2022 · книга · за деца | Покажи всички (95) | Източник: Електронен каталог
IME now: org.pc.helper/.Ime
ANSWER q8 [Къде гостува фолклорната група през септември?]: Най-близкото до въпроса, което намерих на сайта: | С хоро и песен във Водица | новина · 26 септември 2026 г. | През почивните дни фолклорна група „Явор“ към НЧ „Васил Левски – 1922“ – с. Яворец взе участие във фестивала „С хоро и песен във Водица всяка есен“, който се проведе в с. Водица, община… | Участие във фолклорни празници | събитие | Участие на групата за обработен фолклор в регионални фестивали. | Участия на фолклорната група | Участие в регионални фолклорни прояви и фестивали. | Не е това, което търсите? | BgGPT ще прочете новините и страниците на сайта, а ако отговорът не е там — и Уикипедия. | Попитай BgGPT
IME now: org.pc.helper/.Ime
ANSWER q9 [работно време]: Работно време на читалището | Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни. | Източник: Контакти
IME now: org.pc.helper/.Ime
ANSWER q10 [благодаря]: Моля! Ако потрябва още нещо — питайте. | какво има този уикенд | детски книги
IME now: org.pc.helper/.Ime
ANSWER q11 [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
SHOT owner/yavora-dark/y08-offer: text="Кога е роден Васил Левски?" content-desc="Вие: Кога е роден Васил Левски?" text="Най-близкото до въпроса, което намерих на сайта:" text="Името на читалището" text="справка" text="Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от мла
Q-dark: POST to BgGPT during the local questions: 0 (expected 0 — no consent)
YAVORA SAFETY dark: requests answered inside the app: 5 (POST ask 0, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39d_36x (API 36, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w39d_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.59 (2001900) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2008 мс, последен 2008 мс | Пълно показване: медиана 2008 мс, последно 2008 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.59 (2001900)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2008 мс, последен 2008 мс" text="Пълно показване: медиана 2008 мс, последно 2008 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4252', '8340']): 212 in 35 groups
      60  W/Codec2Client: query -- param skipped: index = #.
      44  W/ColorUtils: expected specified color aspects (#:#:#:#)
      19  W/HWUI: Image decoding logging dropped!
      15  E/MediaCodec: Media Quality Service not found.
      15  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      10  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       3  W/yavorec.app.dev: Suspending all threads took: #.#ms
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/HWUI: Unknown dataspace #
       2  W/AMessage: failed to deliver message as target handler # is gone.
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/yavorec.app.dev: Verification of androidx.sqlite.db.SupportSQLiteStatement androidx.room.RoomDatabase.compileStatement(java.lan
       1  W/yavorec.app.dev: Verification of void kotlinx.coroutines.internal.ThreadSafeHeap.setSize(int) took #.#ms (#.# bytecodes/s) (#B 
       1  W/yavorec.app.dev: Verification of int okhttp#.internal.http#.Hpack$Reader.evictToRecoverBytes(int) took #.#ms (#.# bytecodes/s) 
       1  W/yavorec.app.dev: Verification of void androidx.work.impl.WorkerWrapper$launch$#.invokeSuspend$lambda$#(androidx.work.impl.Worke
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=afdd#b-#fc-#-b#-ec#c#dcc#d#, generation=#)
       1  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/yavorec.app.dev: Verification of org.jsoup.nodes.Node org.jsoup.nodes.Node.doClone(org.jsoup.nodes.Node) took #.#ms (#.# byteco
       1  W/yavorec.app.dev: Verification of void kotlin.sequences.DistinctIterator.computeNext() took #.#ms (#.# bytecodes/s) (#B arena al
       1  W/yavorec.app.dev: Verification of java.lang.Object coil#.decode.BitmapFactoryDecoder.decode(kotlin.coroutines.Continuation) took
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@a#f#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@afde#
       1  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['8340']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=33 total=33
== Davey: 3
   davey events=3 max=908ms median=898ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w39k_36x

```
part w39k_36x; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 7325 ms
YFLAGS []: 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
## K0. A question, BgGPT answers to the end
IME now: org.pc.helper/.Ime
ANSWER k-local [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
K0 answered: POSTs 1; „Докладвай отговора“ VISIBLE (1909–1962, field top 2040); keyboard mInputShown=false
## K1. Gboard: tap the field — the end of the last card stays above the keyboard
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
K1 keyboard open: mInputShown=true; IME com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; „Докладвай отговора“ VISIBLE (1215–1268, field top 1346); AI tag VISIBLE (561–598, field top 1346)
## K2. Hide the keyboard — still at the end
K2 keyboard hidden: mInputShown=false; „Докладвай отговора“ VISIBLE (1909–1962, field top 2040)
## K3. Scrolled up to the greeting, open the keyboard — the list does not jump
K3 greeting before [515 762 2040] after the keyboard [515 762 1346] (NOT MOVED); keyboard mInputShown=true
## K4. A second question sent with Gboard open (typed with the test IME first: Gboard takes no Cyrillic by adb)
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
K4 before sending: mInputShown=true; field [text="работно време"]
K4 after: keyboard mInputShown=false; question VISIBLE (1485–1534, field top 2040); answer „Понеделник – четвъртък“ VISIBLE (1670–1851, field top 2040); POSTs 1
## K5. „детски книги“ then „а само наличните?“ — no „от тях N налични“ when all are available
IME now: org.pc.helper/.Ime
ANSWER k5a [детски книги]: Детски книги в каталога: 104 заглавия, 462 екземпляра, от тях 400 налични. | Забравеният пролетта | Даниела Пенчева | налична  ·  2024 · книга · за деца | Пътят на пътя | Георги Георгиев | Студеният мечтите | Петър Йорданов | Сянката на реката | Димитър Ангелов | налична  ·  2022 · книга · за деца | Покажи всички (104) | Източник: Електронен каталог
IME now: org.pc.helper/.Ime
ANSWER k5b [а само наличните?]: Детски книги, само наличните в каталога: 95 заглавия, 400 екземпляра. | Забравеният пролетта | Даниела Пенчева | налична  ·  2024 · книга · за деца | Пътят на пътя | Георги Георгиев | Студеният мечтите | Петър Йорданов | Сянката на реката | Димитър Ангелов | налична  ·  2022 · книга · за деца | Покажи всички (95) | Източник: Електронен каталог
K5 only available: [text="Детски книги, само наличните в каталога: 95 заглавия, 400 екземпляра."]; „от тях“ in it no
YAVORA SAFETY kbd: requests answered inside the app: 2 (POST ask 1, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39k_36x (API 36, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w39k_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.59 (2001900) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2870 мс, последен 2870 мс | Пълно показване: медиана 2870 мс, последно 2870 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.59 (2001900)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2870 мс, последен 2870 мс" text="Пълно показване: медиана 2870 мс, последно 2870 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4339', '7485']): 243 in 54 groups
      57  W/Codec2Client: query -- param skipped: index = #.
      45  W/ColorUtils: expected specified color aspects (#:#:#:#)
      16  W/HWUI: Image decoding logging dropped!
      15  E/MediaCodec: Media Quality Service not found.
      15  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      10  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      10  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       4  W/yavorec.app.dev: Suspending all threads took: #.#ms
       4  W/yavorec.app.dev: Long monitor contention with owner OkHttp Dispatcher (#) at okio.Sink okhttp#.internal.cache.DiskLruCache$Edit
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@d#c
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Unknown dataspace #
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       2  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object cv#.getValue()(r#-map-id
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/yavorec.app.dev: Verification of void okhttp#.OkHttpClient.<init>(okhttp#.OkHttpClient$Builder) took #.#ms (#.# bytecodes/s) (#
       1  W/yavorec.app.dev: Verification of void androidx.sqlite.db.framework.FrameworkSQLiteOpenHelper.<clinit>() took #.#ms (#.# bytecod
       1  W/yavorec.app.dev: Verification of java.lang.Object org.chyavorec.app.widget.MyCardWidgetKt.loadMemberCard(android.content.Contex
       1  W/yavorec.app.dev: Verification of void androidx.work.impl.utils.PackageManagerHelper.setComponentEnabled(android.content.pm.Pack
       1  W/yavorec.app.dev: Verification of void androidx.room.TriggerBasedInvalidationTracker$createFlow$#.<init>(androidx.room.TriggerBa
       1  W/yavorec.app.dev: Verification of kotlin.coroutines.Continuation[] kotlinx.coroutines.flow.SharedFlowSlot.freeLocked(kotlinx.cor
       1  W/yavorec.app.dev: Verification of java.lang.Object androidx.compose.animation.core.SuspendAnimationKt$$ExternalSyntheticLambda#.
       1  W/yavorec.app.dev: Verification of long com.airbnb.lottie.compose.LottieAnimatable$DefaultImpls.getLastFrameNanos(com.airbnb.lott
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['7485']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=77 total=238
== Davey: 16
   davey events=16 max=1918ms median=929ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w39l_36x

```
part w39l_36x; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## F-light. Fresh install, empty cache: ЯВОРА at once, „работно време“
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
FRESH: busy for 5 s; answer: Работно време на читалището | Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни. | Източник: Контакти; „не открих нищо“ no
SHOT y39/light/fresh-answer: text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — из
## E-light. Entries: Начало (leaf), search (empty and with a query), Още
SHOT owner/yavora-light/y01-home-entry: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Наум Охридски" text="Честит имен ден на Наум, Бисер, Бисера, Бистра и всички, които празнуват!" text="Всички имена (5)" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" te
OPENED via home: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
SHOT owner/yavora-light/y04-greeting: text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — из
ENTRY search (empty): ЯВОРА row SHOWN; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина…" content-desc="Сканирай баркод" text="Всички" text="Книги" text="Новини" text="Събития" 
IME now: org.pc.helper/.Ime
ENTRY search („кога е Коледа“): ЯВОРА row [text="Попитай ЯВОРА: „кога е Коледа“"]
OPENED via search: title yes; text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, щ
SHOT y39/light/y02-search-entry-opened: text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — изкуствен интел
SEARCH → ЯВОРА asked: Коледа — Дядо Коледа пристига — 18–23 декември 2026. | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | днес | Източник: Културен календар
IME now: org.pc.helper/.Ime
SHOT owner/yavora-light/y02-search-entry: text="читалище" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Попитай ЯВОРА: „читалище“" 
OPENED via more: title yes; text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, щ
SHOT owner/yavora-light/y03-more-entry: text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Попитай ЯВОРА" text="Помощникът на читалището отговаря на въпроси" text="Стани член" 
## Q-light. The questions, answered locally (no consent)
OPENED via more: title yes; text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, щ
IME now: org.pc.helper/.Ime
ANSWER q1 [Кой е председател на читалището?]: Председател | Председател на читалището е Пламен Христов. | Източник: Контакти | Питахте за друго? | Попитай BgGPT
SHOT owner/yavora-light/y05-quick-answer: text="Работно време на читалището" text="Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни." text="Източник: Контакти" text="кога е Коледа" content-desc="Вие: кога е Коледа" text="Коледа — Дядо Коледа пристига — 18–23 декември 2026." text="18–23" text="
IME now: org.pc.helper/.Ime
ANSWER q2 [Кой води танцовия клуб?]: Ръководител на Клуба за народни танци | Ръководител на Клуба за народни танци е Ради Мирчев. | Източник: Клуб за народни танци | Питахте за друго? | Попитай BgGPT
IME now: org.pc.helper/.Ime
ANSWER q3 [какво има този уикенд]: За „този уикенд“ в календара на читалището няма обявени прояви. Най-близките предстоящи: | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | днес | 21–23 | Нова година | Новогодишни тържества и програма в читалището. | 2 | ЯНУ | Блага Димитрова | 105 г. от рождението на Блага Димитрова — българска писателка, поетеса и литературна критичка (1922–2003). | БИБЛИОТЕКА | след 10 дни | Източник: Културен календар | следващия месец | какво има този уикенд | Питахте за друго? | Попитай BgGPT
SHOT owner/yavora-light/y06-events: text="Източник: Клуб за народни танци" text="какво има този уикенд" content-desc="Вие: какво има този уикенд" text="За „този уикенд“ в календара на читалището няма обявени прояви. Най-близките предстоящи:" text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" text="Коледни тържества в читалищ
IME now: org.pc.helper/.Ime
ANSWER q4 [какво предстои]: Предстоящи събития | Културният календар с всички събития месец по месец е на страницата „Събития“. | Източник: Събития
IME now: org.pc.helper/.Ime
ANSWER q5 [кога е Коледа]: Коледа — Дядо Коледа пристига — 18–23 декември 2026. | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | днес | Източник: Културен календар
IME now: org.pc.helper/.Ime
ANSWER q6 [детски книги]: Детски книги в каталога: 104 заглавия, 462 екземпляра, от тях 400 налични. | Забравеният пролетта | Даниела Пенчева | налична  ·  2024 · книга · за деца | Пътят на пътя | Георги Георгиев | Студеният мечтите | Петър Йорданов | Сянката на реката | Димитър Ангелов | налична  ·  2022 · книга · за деца | Покажи всички (104) | Източник: Електронен каталог
SHOT owner/yavora-light/y07-books: text="18–23" text="ДЕК" text="Коледни тържества в читалището и ДГ „Дъга“." text="КОЛЕДНО" text="днес" text="Източник: Културен календар" text="детски книги" content-desc="Вие: детски книги" text="Детски книги в каталога: 104 заглавия, 462 екземпляра, от тях 400 налични." text="Забравеният пролетта" 
IME now: org.pc.helper/.Ime
ANSWER q7 [а само наличните?]: Детски книги, само наличните в каталога: 95 заглавия, 400 екземпляра, от тях 400 налични. | Забравеният пролетта | Даниела Пенчева | налична  ·  2024 · книга · за деца | Пътят на пътя | Георги Георгиев | Студеният мечтите | Петър Йорданов | Сянката на реката | Димитър Ангелов | налична  ·  2022 · книга · за деца | Покажи всички (95) | Източник: Електронен каталог
IME now: org.pc.helper/.Ime
ANSWER q8 [Къде гостува фолклорната група през септември?]: Най-близкото до въпроса, което намерих на сайта: | С хоро и песен във Водица | новина · 26 септември 2026 г. | През почивните дни фолклорна група „Явор“ към НЧ „Васил Левски – 1922“ – с. Яворец взе участие във фестивала „С хоро и песен във Водица всяка есен“, който се проведе в с. Водица, община… | Участие във фолклорни празници | събитие | Участие на групата за обработен фолклор в регионални фестивали. | Участия на фолклорната група | Участие в регионални фолклорни прояви и фестивали. | Не е това, което търсите? | BgGPT ще прочете новините и страниците на сайта, а ако отговорът не е там — и Уикипедия. | Попитай BgGPT
IME now: org.pc.helper/.Ime
ANSWER q9 [работно време]: Работно време на читалището | Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни. | Източник: Контакти
IME now: org.pc.helper/.Ime
ANSWER q10 [благодаря]: Моля! Ако потрябва още нещо — питайте. | какво има този уикенд | детски книги
IME now: org.pc.helper/.Ime
ANSWER q11 [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
SHOT owner/yavora-light/y08-offer: text="Кога е роден Васил Левски?" content-desc="Вие: Кога е роден Васил Левски?" text="Най-близкото до въпроса, което намерих на сайта:" text="Името на читалището" text="справка" text="Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от мла
Q-light: POST to BgGPT during the local questions: 0 (expected 0 — no consent)
YAVORA SAFETY light: requests answered inside the app: 5 (POST ask 0, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39l_36x (API 36, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w39l_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.59 (2001900) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1664 мс, последен 1664 мс | Пълно показване: медиана 1664 мс, последно 1664 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.59 (2001900)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1664 мс, последен 1664 мс" text="Пълно показване: медиана 1664 мс, последно 1664 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4279', '8300']): 212 in 35 groups
      60  W/Codec2Client: query -- param skipped: index = #.
      43  W/ColorUtils: expected specified color aspects (#:#:#:#)
      19  W/HWUI: Image decoding logging dropped!
      15  E/MediaCodec: Media Quality Service not found.
      15  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      10  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       5  W/yavorec.app.dev: Suspending all threads took: #.#ms
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/HWUI: Unknown dataspace #
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/yavorec.app.dev: Verification of androidx.room.RoomOpenDelegate$ValidationResult androidx.work.impl.WorkDatabase_Impl$createOpe
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#c#da-#a-#a#-#c-e#ade#cb, generation=#)
       1  W/yavorec.app.dev: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at java.lang.Object kotlin.Synchronize
       1  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/yavorec.app.dev: Verification of java.lang.String org.jsoup.nodes.Entities.escapeString(java.lang.String, org.jsoup.nodes.Entit
       1  W/yavorec.app.dev: Verification of org.jsoup.helper.DataUtil$CharsetDoc org.jsoup.helper.DataUtil.detectCharset(org.jsoup.interna
       1  W/yavorec.app.dev: Verification of org.jsoup.select.Evaluator org.jsoup.select.QueryParser.cssNthChild(boolean, boolean) took #.#
       1  W/AMessage: failed to deliver message as target handler # is gone.
       1  W/yavorec.app.dev: Weak pointer dereference blocked for # milliseconds.
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#d#cc#
       1  W/yavorec.app.dev: Long monitor contention with owner OkHttp Dispatcher (#) at void okhttp#.internal.http#.Http#Writer.flush()(Ht
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#d
       1  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['8300']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=45 total=76
== Davey: 5
   davey events=5 max=1010ms median=835ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w39m_36x

```
part w39m_36x; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 8710 ms
YFLAGS []: 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
ANSWER m-offer [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
M0 consent accepted: POSTs 1
## M1. Steps, diamonds, words: a recording (animations on) and the same with animator scale 0
IME now: org.pc.helper/.Ime
REC an-ai-steps (emu): FRAMES: 96 recorded frames (0.00–7.36 s) → 222 frames at 30 fps
MOTION ai-steps: motion +0.20 … +6.83 s after the tap (6.63 s, 25 changed frames of 222; largest change 21.0 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 114)); picks [('25', '+1.83s'), ('mid', '+3.50s'), ('75', '+5.17s'), ('end', '+7.07s')]
MOTION on: Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може
REC an-ai-steps-anim0 (emu): FRAMES: 119 recorded frames (0.00–7.29 s) → 220 frames at 30 fps
MOTION ai-steps-anim0: motion +0.03 … +6.57 s after the tap (6.53 s, 16 changed frames of 220; largest change 21.0 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 114)); picks [('25', '+1.63s'), ('mid', '+3.30s'), ('75', '+4.93s'), ('end', '+6.97s')]
MOTION off (animator 0): Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може
## M2. Rotation during a request (asked once?)
IME now: org.pc.helper/.Ime
ROT during: step [] (1 BgGPT answer cards on the screen)
ROT after: POSTs 3 → 4 (expected +1); answer Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може
## M3. Leaving ЯВОРА and coming back during a request
IME now: org.pc.helper/.Ime
OPENED via more: title yes; text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обсто
LEAVE+RETURN: POSTs 4 → 5; answer Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може
## M4. An unfinished question: rotation, leaving and coming back
DRAFT after rotation: text="Недовършен въпрос за"
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
DRAFT after leaving and coming back: text="Недовършен въпрос за"
## M5. „Нов разговор“ during a request: no late answer
IME now: org.pc.helper/.Ime
NEW CONVERSATION during a request: question bubble 0; late answer no; greeting shown; POSTs 5 → 6
## M6. Home during a request, then back
IME now: org.pc.helper/.Ime
HOME+RETURN: on ЯВОРА yes; answer Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може; POSTs 6 → 7
## M7. The keyboard open: the field and the last answer visible
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
KEYBOARD: shown mInputShown=true; field [42 1346 1038 1496]; IME window [frame=[0,128][1080,2400] ]; last answer on screen yes
IME now: org.pc.helper/.Ime
YAVORA SAFETY motion: requests answered inside the app: 10 (POST ask 7, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39m_36x (API 36, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w39m_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 9 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.59 (2001900) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2994 мс, последен 2994 мс | Пълно показване: медиана 2994 мс, последно 2994 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.59 (2001900)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2994 мс, последен 2994 мс" text="Пълно показване: медиана 2994 мс, последно 2994 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4058', '7869']): 228 in 47 groups
      60  W/Codec2Client: query -- param skipped: index = #.
      46  W/ColorUtils: expected specified color aspects (#:#:#:#)
      16  W/HWUI: Image decoding logging dropped!
      16  E/MediaCodec: Media Quality Service not found.
      16  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      11  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       4  W/yavorec.app.dev: Suspending all threads took: #.#ms
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       4  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       3  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Unknown dataspace #
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/yavorec.app.dev: Verification of okhttp#.internal.connection.RealConnection okhttp#.internal.connection.RealConnectionPool.call
       1  W/yavorec.app.dev: Verification of void androidx.core.graphics.TypefaceCompat.<clinit>() took #.#ms (#.# bytecodes/s) (#B arena a
       1  W/yavorec.app.dev: Verification of java.lang.Object org.chyavorec.app.data.local.SettingsStore$special$$inlined$map$#$#.emit(java
       1  W/yavorec.app.dev: Verification of short kotlin.ULong.mod-xj#QHRw(long, short) took #.#ms (#.# bytecodes/s) (#B arena alloc)
       1  W/yavorec.app.dev: Verification of java.lang.Object org.chyavorec.app.data.local.RoomCatalogIndexStore.byAuthor(java.lang.String,
       1  W/yavorec.app.dev: Verification of java.lang.CharSequence org.chyavorec.data.site.HtmlContentExtractor.$r#$lambda$qSzcF#RNd#uvbr#
       1  W/yavorec.app.dev: Verification of org.chyavorec.domain.model.Event org.chyavorec.domain.model.Event$$serializer.deserialize(kotl
       1  W/yavorec.app.dev: Verification of java.lang.Object androidx.compose.material#.ripple.RippleNode$onAttach$#$#.emit(androidx.compo
       1  W/yavorec.app.dev: Verification of void okhttp#.internal.http#.Http#Reader.<init>(okio.BufferedSource, boolean) took #.#ms (#.# b
       1  W/yavorec.app.dev: Weak pointer dereference blocked for # milliseconds.
       1  W/yavorec.app.dev: Verification of java.lang.Object androidx.room.TriggerBasedInvalidationTracker$notifyInvalidation$#$invalidate
contact sheets: 10 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['7869']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 6
   skipped-frames events=6 max=70 total=268
== Davey: 23
   davey events=23 max=1676ms median=846ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w39n_36x

```
part w39n_36x; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 6956 ms
## N1. Light: the local answer, consent, BgGPT answers found:false + near + article
YFLAGS [y-near]: y-near 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
ANSWER near-local [Колко участници имаше на фестивала във Водица?]: Най-близкото до въпроса, което намерих на сайта: | С хоро и песен във Водица | новина · 26 септември 2026 г. | През почивните дни фолклорна група „Явор“ към НЧ „Васил Левски – 1922“ – с. Яворец взе участие във фестивала „С хоро и песен във Водица всяка есен“, който се проведе в с. Водица, община… | Участия на фолклорната група | събитие | Участие в регионални фолклорни прояви и фестивали. | ГОФ „Явор“ представи достойно Яворец на Националния фестивал „Песни в полите на Балкана“ – Жълтеш 2026 | новина · 11 юли 2026 г. | Групата за обработен фолклор „Явор“ с ръководител Станчо Кържин при НЧ „Васил Левски – 1922“ – с. Яворец взе участие в Националния фестивал „Песни в полите на Балкана“, който 
NEAR light: POSTs 0 → 1; note [text="Не съм сигурен в отговора. Най-вероятно той е тук:"]; page link [text="С хоро и песен във Водица · новина, 26 септември 2026 г."]; wiki link [text="Потърсете и в Уикипедия: Водица"]; contacts link no
SHOT owner/yavora-light/y18-near: text="През почивните дни фолклорна група „Явор“ към НЧ „Васил Левски – 1922“ – с. Яворец взе участие във фестивала „С хоро и песен във Водица всяка есен“, който се проведе в с. Водица, община…" text="Участия на фолклорната група" text="събитие" text="Участие в регионални фолклорни прояви и фестивали
## N2. The page link → the app's own news screen → back to the conversation
NEAR link: front topResumedActivity=ActivityRecord{80575231 u0 org.chyavorec.app.dev/org.chyavorec.app.MainActivity; ЯВОРА field gone; article [content-desc="С хоро и песен във Водица" text="СЪБИТИЕ  ·  26 септември 2026 г." text="С хоро и песен във Водица" text="През почивните дни фолклорна група „Явор“ към НЧ „Васил Левски – 1922“ – с. Яворец взе участие във фестивала „С хоро и песен във Водица всяка есен“, който се проведе в с. Водица, о]; „фестивала“ yes
NEAR back: ЯВОРА yes; question bubble 0; near note kept; POSTs 1
## N3. Dark
OPENED via more: title yes; text="През почивните дни фолклорна група „Явор“ към НЧ „Васил Левски – 1922“ – с. Яворец взе участие във фестивала „С хоро и песен във Водица всяка есен“, който се проведе в с. Водица, община…" text="
IME now: org.pc.helper/.Ime
ANSWER near-dark [Колко участници имаше на фестивала във Водица?]: През почивните дни фолклорна група „Явор“ към НЧ „Васил Левски – 1922“ – с. Яворец взе участие във фестивала „С хоро и песен във Водица всяка есен“, който се проведе в с. Водица, община… | Участия на фолклорната група | събитие | Участие в регионални фолклорни прояви и фестивали. | ГОФ „Явор“ представи достойно Яворец на Националния фестивал „Песни в полите на Балкана“ – Жълтеш 2026 | новина · 11 юли 2026 г. | Групата за обработен фолклор „Явор“ с ръководител Станчо Кържин при НЧ „Васил Левски – 1922“ – с. Яворец взе участие в Националния фестивал „Песни в полите на Балкана“, който се провежда на… | Изкуствен интелект · BgGPT 4 | Не съм сигурен в отговора. Най-вероятно той е тук: | С хоро и 
NEAR dark: POSTs 1 → 2; note shown
SHOT owner/yavora-dark/y18-near: text="През почивните дни фолклорна група „Явор“ към НЧ „Васил Левски – 1922“ – с. Яворец взе участие във фестивала „С хоро и песен във Водица всяка есен“, който се проведе в с. Водица, община…" text="Участия на фолклорната група" text="събитие" text="Участие в регионални фолклорни прояви и фестивали
## N4. Font 2.0, light
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
ANSWER near-font2 [Колко участници имаше на фестивала във Водица?]: Групата за обработен фолклор „Явор“ с ръководител Станчо Кържин при НЧ „Васил Левски – 1922“ – с. Яворец взе участие в Националния фестивал „Песни в полите на Балкана“, който се провежда на… | Изкуствен интелект · BgGPT 4 | Не съм сигурен в отговора. Най-вероятно той е тук: | С хоро и песен във Водица · новина, 26 септември 2026 г. | Потърсете и в Уикипедия: Водица | Докладвай отговора | Назад | ЯВОРА | Нов разговор
NEAR font2: POSTs 2 → 3; page link [text="С хоро и песен във Водица · новина, 26 септември 2026 г."]; wiki link [text="Потърсете и в Уикипедия: Водица"]
YAVORA SAFETY near: requests answered inside the app: 9 (POST ask 3, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39n_36x (API 36, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w39n_36x app FATAL blocks: 0; ANR of the app: 0
12-23 16:29:40.320   641  2800 E ActivityManager: ANR in com.google.android.gms.persistent
12-23 16:29:40.320   641  2800 E ActivityManager: PID: 1328
12-23 16:29:40.320   641  2800 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.59 (2001900) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1711 мс, последен 1711 мс | Пълно показване: медиана 1711 мс, последно 1711 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.59 (2001900)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1711 мс, последен 1711 мс" text="Пълно показване: медиана 1711 мс, последно 1711 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4327', '6748', '7266']): 251 in 39 groups
      72  W/Codec2Client: query -- param skipped: index = #.
      50  W/ColorUtils: expected specified color aspects (#:#:#:#)
      23  W/HWUI: Image decoding logging dropped!
      18  E/MediaCodec: Media Quality Service not found.
      18  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      13  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/HWUI: Unknown dataspace #
       2  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       2  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       2  W/yavorec.app.dev: Suspending all threads took: #.#ms
       2  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at okio.Path coil#.disk.DiskLruCache$Editor.
       2  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/yavorec.app.dev: Verification of void org.chyavorec.data.site.PageStoryExtractor.<clinit>() took #.#ms (#.# bytecodes/s) (#B ar
       1  W/yavorec.app.dev: Verification of void org.chyavorec.app.ui.components.LivingShevitsaKt.LivingShevitsa-#Azxhi#(org.chyavorec.app
       1  W/yavorec.app.dev: Verification of void okhttp#.internal.http#.Hpack$Reader.clearDynamicTable() took #.#ms (#.# bytecodes/s) (#B 
       1  W/yavorec.app.dev: Verification of boolean okhttp#.internal.http#.Http#Stream.isLocallyInitiated() took #.#ms (#.# bytecodes/s) (
       1  W/yavorec.app.dev: Verification of void okhttp#.internal.http#.Huffman.encode(okio.ByteString, okio.BufferedSink) took #.#ms (#.#
       1  W/yavorec.app.dev: Verification of boolean kotlinx.serialization.json.internal.StreamingJsonDecoder.coerceInputValue(kotlinx.seri
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=ba#a#f-bbda-#e#-#bf#-#ad#bf, generation=#)
       1  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void okhttp#.internal.cache.DiskLruCache.
       1  W/yavorec.app.dev: Verification of androidx.room.RoomOpenDelegate$ValidationResult org.chyavorec.app.data.local.CatalogDatabase_I
       1  W/yavorec.app.dev: Long monitor contention with owner main (#) at void android.view.Choreographer.doFrame(long, int, android.view
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Activity$$ExternalSyntheticLambda#@#bdade#
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['7266']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=67 total=195
== Davey: 8
   davey events=8 max=1495ms median=1057ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w39o_26

```
part w39o_26; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2120 ms
## O1. Short pass online: entries, two questions, BgGPT once
## E-offline-26. Entries: Начало (leaf), search (empty and with a query), Още
SHOT y39/offline-26/y01-home-entry: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Наум Охридски" text="Честит имен ден на Наум, Бисер, Бисера, Бистра и всички, които празнуват!" text="Всички имена (5)" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" te
OPENED via home: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
SHOT y39/offline-26/y04-greeting: text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — из
ENTRY search (empty): ЯВОРА row SHOWN; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина…" content-desc="Сканирай баркод" text="Всички" text="Книги" text="Новини" text="Събития" 
IME now: org.pc.helper/.Ime
ENTRY search („кога е Коледа“): ЯВОРА row [text="Попитай ЯВОРА: „кога е Коледа“"]
OPENED via search: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
SHOT y39/offline-26/y02-search-entry-opened: text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — из
SEARCH → ЯВОРА asked: Коледа — Дядо Коледа пристига — 18–23 декември 2026. | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | днес | Източник: Културен календар
IME now: org.pc.helper/.Ime
SHOT y39/offline-26/y02-search-entry: text="читалище" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Попитай ЯВОРА: „читалище“" 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
SHOT y39/offline-26/y03-more-entry: text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Попитай ЯВОРА" text="Помощникът на читалището отговаря на въпроси" text="Стани член" 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
ANSWER o1 [работно време]: Работно време на читалището | Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни. | Източник: Контакти
IME now: org.pc.helper/.Ime
ANSWER o2 [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
ONLINE AI: Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1
## O2. Airplane mode: local answers work, BgGPT is not offered
offline: airplane=0
OPENED via more: title yes; text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обсто
OFFLINE screen: subtitle []; BgGPT mentioned 1
IME now: org.pc.helper/.Ime
ANSWER offline [работно време]: Работно време на читалището | Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни. | Източник: Контакти
OFFLINE [работно време]: offer no
IME now: org.pc.helper/.Ime
ANSWER offline [кога е Коледа]: Коледа — Дядо Коледа пристига — 18–23 декември 2026. | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | днес | Източник: Културен календар
OFFLINE [кога е Коледа]: offer no
IME now: org.pc.helper/.Ime
ANSWER offline [детски книги]: Детски книги в каталога: 104 заглавия, 462 екземпляра, от тях 400 налични. | Забравеният пролетта | Даниела Пенчева | налична  ·  2024 · книга · за деца | Пътят на пътя | Георги Георгиев | Студеният мечтите | Петър Йорданов | Сянката на реката | Димитър Ангелов | налична  ·  2022 · книга · за деца | Покажи всички (104) | Източник: Електронен каталог
OFFLINE [детски книги]: offer no
IME now: org.pc.helper/.Ime
ANSWER offline [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
OFFLINE [Кога е роден Васил Левски?]: offer no
OPENED via more: title yes; text="Кога е роден Васил Левски?" content-desc="Вие: Кога е роден Васил Левски?" text="Най-близкото до въпроса, което намерих на сайта:" text="Името на читалището" text="справка" text="Името „Васил Ле
ROT yavora-26: turned (0 → 1): front app; text="Кога е роден Васил Левски?" content-desc="Вие: Кога е роден Васил Левски?" text="Най-близкото до въпроса, което намерих на сайта:" text="Името н
ROT yavora-26: back (0): front app; text="Кога е роден Васил Левски?" content-desc="Вие: Кога е роден Васил Левски?" text="Най-близкото до въпроса, което на; FATAL(any process)=0 of the app=0 ANR=0
YAVORA SAFETY offline-26: requests answered inside the app: 9 (POST ask 1, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39o_26 (API 26, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w39o_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.59 (2001900) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 861 мс, последен 861 мс | Пълно показване: медиана 861 мс, последно 861 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.59 (2001900)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 861 мс, последен 861 мс" text="Пълно показване: медиана 861 мс, последно 861 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5653', '8484']): 14 in 6 groups
       5  E/ResourceType: Style contains key with bad entry: #
       3  E/eglCodecCommon: glUtilsParamSize: unknow param #
       2  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       2  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#bd#aa#-#-#e-#-#b#d#ff#bf#c, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#cea-c#fa-#-a#-#db#bfbb#da, generation=#)
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['8484']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w39o_36x

```
part w39o_36x; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 8167 ms
## O1. Short pass online: entries, two questions, BgGPT once
## E-offline-36. Entries: Начало (leaf), search (empty and with a query), Още
SHOT y39/offline-36/y01-home-entry: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Наум Охридски" text="Честит имен ден на Наум, Бисер, Бисера, Бистра и всички, които празнуват!" text="Всички имена (5)" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" te
OPENED via home: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
SHOT y39/offline-36/y04-greeting: text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — из
ENTRY search (empty): ЯВОРА row SHOWN; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина…" content-desc="Сканирай баркод" text="Всички" text="Книги" text="Новини" text="Събития" 
IME now: org.pc.helper/.Ime
ENTRY search („кога е Коледа“): ЯВОРА row [text="Попитай ЯВОРА: „кога е Коледа“"]
OPENED via search: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
SHOT y39/offline-36/y02-search-entry-opened: text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — из
SEARCH → ЯВОРА asked: Коледа — Дядо Коледа пристига — 18–23 декември 2026. | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | днес | Източник: Културен календар
IME now: org.pc.helper/.Ime
SHOT y39/offline-36/y02-search-entry: text="читалище" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Попитай ЯВОРА: „читалище“" 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
SHOT y39/offline-36/y03-more-entry: text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Попитай ЯВОРА" text="Помощникът на читалището отговаря на въпроси" text="Стани член" 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
ANSWER o1 [работно време]: Работно време на читалището | Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни. | Източник: Контакти
IME now: org.pc.helper/.Ime
ANSWER o2 [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
## O2. Airplane mode: local answers work, BgGPT is not offered
offline: airplane=1
OPENED via more: title yes; text="Кога е роден Васил Левски?" content-desc="Вие: Кога е роден Васил Левски?" text="Най-близкото до въпроса, което намерих на сайта:" text="Името на читалището" text="справка" text="Името „Васил Ле
OFFLINE screen: subtitle []; BgGPT mentioned 0
IME now: org.pc.helper/.Ime
ANSWER offline [работно време]: Работно време на читалището | Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни. | Източник: Контакти
OFFLINE [работно време]: offer no
IME now: org.pc.helper/.Ime
ANSWER offline [кога е Коледа]: Коледа — Дядо Коледа пристига — 18–23 декември 2026. | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | днес | Източник: Културен календар
OFFLINE [кога е Коледа]: offer no
IME now: org.pc.helper/.Ime
ANSWER offline [детски книги]: Детски книги в каталога: 104 заглавия, 462 екземпляра, от тях 400 налични. | Забравеният пролетта | Даниела Пенчева | налична  ·  2024 · книга · за деца | Пътят на пътя | Георги Георгиев | Студеният мечтите | Петър Йорданов | Сянката на реката | Димитър Ангелов | налична  ·  2022 · книга · за деца | Покажи всички (104) | Източник: Електронен каталог
OFFLINE [детски книги]: offer no
IME now: org.pc.helper/.Ime
ANSWER offline [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
OFFLINE [Кога е роден Васил Левски?]: offer no
## O3. Font 2.0
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
ANSWER font2 [работно време]: Работно време на читалището | Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни. | Източник: Контакти
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
ROT yavora-36: turned (0 → 1): front app; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с ист
ROT yavora-36: back (0): front app; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на чи; FATAL(any process)=0 of the app=0 ANR=0
YAVORA SAFETY offline-36: requests answered inside the app: 10 (POST ask 0, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39o_36x (API 36, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w39o_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.59 (2001900) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2771 мс, последен 2771 мс | Пълно показване: медиана 2771 мс, последно 2771 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.59 (2001900)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2771 мс, последен 2771 мс" text="Пълно показване: медиана 2771 мс, последно 2771 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['3968', '8502', '9150']): 331 in 50 groups
      94  W/Codec2Client: query -- param skipped: index = #.
      70  W/ColorUtils: expected specified color aspects (#:#:#:#)
      27  W/HWUI: Image decoding logging dropped!
      24  E/MediaCodec: Media Quality Service not found.
      24  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      19  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      10  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/yavorec.app.dev: Suspending all threads took: #.#ms
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/HWUI: Unknown dataspace #
       3  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       2  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       2  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object kotlin.SynchronizedLazyI
       1  W/yavorec.app.dev: Verification of void androidx.graphics.shapes.MeasuredPolygon.<init>(androidx.graphics.shapes.Measurer, java.u
       1  W/yavorec.app.dev: Verification of okio.Buffer okio.Buffer.write(okio.ByteString) took #.#ms (#.# bytecodes/s) (#B arena alloc)
       1  W/yavorec.app.dev: Verification of java.lang.Object org.chyavorec.data.repository.CatalogRepository.loadSummaryFromDisk(kotlin.co
       1  W/yavorec.app.dev: Verification of void org.chyavorec.app.ui.screens.home.HomeScreenKt.HeroCaption(org.chyavorec.domain.model.New
       1  W/yavorec.app.dev: Verification of void androidx.datastore.preferences.protobuf.Protobuf.<init>() took #.#ms (#.# bytecodes/s) (#
       1  W/yavorec.app.dev: Verification of long kotlin.time.Duration.times-UwyO#pc(long, int) took #.#ms (#.# bytecodes/s) (#B arena allo
       1  W/yavorec.app.dev: Verification of void org.chyavorec.app.ui.screens.home.HomeScreenKt.HomeScreen(kotlin.jvm.functions.Function#,
       1  W/yavorec.app.dev: Verification of java.util.List okhttp#.internal.connection.RouteSelector.dnsLookup(java.net.Proxy, java.lang.S
       1  W/yavorec.app.dev: Verification of java.util.List androidx.work.impl.model.WorkSpecDao_Impl.getWorkStatusPojoFlowForTag$lambda$#(
       1  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void androidx.work.impl.WorkManagerImpl.i
       1  W/yavorec.app.dev: Verification of androidx.profileinstaller.DeviceProfileWriter androidx.profileinstaller.DeviceProfileWriter.ad
       1  W/yavorec.app.dev: Long monitor contention with owner binder:#_# (#) at boolean android.os.MessageQueue.enqueueMessageLegacy(andr
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['9150']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=39 total=149
== Davey: 11
   davey events=11 max=1272ms median=923ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w39t_36x

```
part w39t_36x; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 9358 ms
## T0. Tablet, rotation 0: entries, two questions, BgGPT once
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
ANSWER t0-a [работно време]: Работно време на читалището | Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни. | Източник: Контакти
IME now: org.pc.helper/.Ime
ANSWER t0-b [детски книги]: Детски книги в каталога: 104 заглавия, 462 екземпляра, от тях 400 налични. | Забравеният пролетта | Даниела Пенчева | налична  ·  2024 · книга · за деца | Пътят на пътя | Георги Георгиев | Студеният мечтите | Петър Йорданов | Сянката на реката | Димитър Ангелов | налична  ·  2022 · книга · за деца | Покажи всички (104) | Източник: Електронен каталог
IME now: org.pc.helper/.Ime
ANSWER t-ai [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
IME now: org.pc.helper/.Ime
ANSWER t0-ai [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
## T1. Tablet, rotation 1: entries, two questions, BgGPT once
OPENED via more: title yes; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" 
IME now: org.pc.helper/.Ime
ANSWER t1-a [работно време]: Новини | Още | Стари снимки за фотоархива | Документи и архив | Устав, отчети, юбилейният вестник | ЗАНИМАНИЯ | Извези шевица | Работно време на читалището | Понеделник – четвъртък: 08:00 – 16:30 ч., петък: 08:00 – 16:00 ч. Събота и неделя са почивни дни. | Източник: Контакти
IME now: org.pc.helper/.Ime
ANSWER t1-b [детски книги]: Начало | Каталог | Моето | Новини | Още | Съобщения | Събития | Дейности | Контакти | ЧИТАЛИЩЕТО | За читалището | История и мисия | Попитай ЯВОРА | Помощникът на читалището отговаря на въпроси | Стани член | Заявление · 2,00 € на година | Галерия | Снимки от сайта | Дари спомен | Стари снимки за фотоархива | Документи и архив | Устав, отчети, юбилейният вестник | ЗАНИМАНИЯ | Извези шевица | Детски книги в каталога: 104 заглавия, 462 екземпляра, от тях 400 налични. | Забравеният пролетта | Даниела Пенчева | налична  ·  2024 · книга · за деца | Пътят на пътя | Георги Георгиев | Студеният мечтите | Петър Йорданов | Сянката на реката | Димитър Ангелов | налична  ·  2022 · книга · за деца | Пока
IME now: org.pc.helper/.Ime
ANSWER t1-ai [Кога е роден Васил Левски?]: Начало | Каталог | Моето | Новини | Още | Съобщения | Събития | Дейности | Контакти | ЧИТАЛИЩЕТО | За читалището | История и мисия | Попитай ЯВОРА | Помощникът на читалището отговаря на въпроси | Стани член | Заявление · 2,00 € на година | Галерия | Снимки от сайта | Дари спомен | Стари снимки за фотоархива | Документи и архив | Устав, отчети, юбилейният вестник | ЗАНИМАНИЯ | Извези шевица | Търсене | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа
YAVORA SAFETY tablet-1: requests answered inside the app: 6 (POST ask 3, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39t_36x (API 36, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w39t_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
WARN: settings item =Диагностика|=Diagnostics not found
APP W/E lines (pids ['4218', '7707']): 414 in 52 groups
     127  W/Codec2Client: query -- param skipped: index = #.
      98  W/ColorUtils: expected specified color aspects (#:#:#:#)
      34  E/MediaCodec: Media Quality Service not found.
      34  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      29  W/HWUI: Image decoding logging dropped!
      29  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       3  W/yavorec.app.dev: Suspending all threads took: #.#ms
       3  W/AMessage: failed to post message as target looper for handler # is gone.
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/HWUI: Unknown dataspace #
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#eca#a#-#ff#-#fda-#e#-#a#ef#a#c#d, generation=#)
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/yavorec.app.dev: Verification of int okio.ByteString.indexOf(byte[], int) took #.#ms (#.# bytecodes/s) (#B arena alloc)
       1  W/yavorec.app.dev: Verification of android.graphics.Typeface androidx.core.graphics.TypefaceCompatApi#Impl.createFromFontFamilyFi
       1  W/yavorec.app.dev: Verification of kotlin.Unit org.chyavorec.app.ui.screens.home.HomeScreenKt.$r#$lambda$#IFQEU#w#Xnsri#mTOfdIoev
       1  W/yavorec.app.dev: Verification of androidx.compose.ui.graphics.ImageBitmap androidx.compose.ui.graphics.AndroidImageBitmap_andro
       1  W/yavorec.app.dev: Verification of void kotlinx.coroutines.flow.FlowKt__ShareKt$launchSharing$#.<init>(kotlinx.coroutines.flow.Sh
       1  W/yavorec.app.dev: Verification of void okhttp#.internal.http#.Http#Connection$Listener.<clinit>() took #.#ms (#.# bytecodes/s) (
       1  W/yavorec.app.dev: Verification of java.lang.Object androidx.room.TriggerBasedInvalidationTracker$createFlow$#$#.emit(int[], kotl
       1  W/yavorec.app.dev: Verification of void okhttp#.ResponseBody.<clinit>() took #.#ms (#.# bytecodes/s) (#B arena alloc)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=e#a#b#-#c#-#-#a#-#b#e#, generation=#)
       1  W/ConnectivityManager.CallbackHandler: callback not found for CALLBACK_AVAILABLE message
       1  W/yavorec.app.dev: Verification of java.lang.String kotlinx.serialization.json.internal.StreamingJsonDecoder.getDiscriminator() t
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['7707']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=50 total=201
== Davey: 12
   davey events=12 max=1616ms median=1094ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w39w_36x

```
part w39w_36x; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W1. Font 2.0: the consent (top, bottom) and the long answer
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 6484 ms
YFLAGS [y-claude]: y-claude 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с Claude" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какв
OPENED claude-font2: subtitle [text="отговаря от данните на сайта, а при нужда — с Claude"]
IME now: org.pc.helper/.Ime
ANSWER c-first [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото.
FONT2 consent: consent SHOWN [claude]; box18 no; box14 no; „Само BgGPT“ no; privacy link no; error no; POSTs 0
YFLAGS [y-claude y-fast]: y-claude y-fast 
FONT2 long: POSTs 1 terms 2026-12-c; tag Claude [365 523 1934]; paragraph 1 [544 1934 1934]; paragraph 3 [544 1934 1934]; note []
## W2-0. Tablet, rotation 0: the consent and the long answer
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4886 ms
YFLAGS [y-claude y-fast]: y-claude y-fast 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с Claude" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какв
OPENED claude-tablet-0: subtitle [text="отговаря от данните на сайта, а при нужда — с Claude"]
IME now: org.pc.helper/.Ime
ANSWER c-first [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
TABLET 0 consent: consent SHOWN [claude]; box18 yes; box14 no; „Само BgGPT“ yes; privacy link yes; error no; POSTs 0
TABLET 0 long: POSTs 1 terms 2026-12-c; tag Claude [961 990 2270]; paragraph 1 [1007 1844 2270]; paragraph 3 [1007 1844 2270]; note [text="Създадено от Claude на Anthropic по текстове от сайта. Може да съдържа грешки."]
## W2-1. Tablet, rotation 1: the consent and the long answer
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4798 ms
YFLAGS [y-claude y-fast]: y-claude y-fast 
OPENED via more: title yes; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" 
OPENED claude-tablet-1: subtitle [text="отговаря от данните на сайта, а при нужда — с Claude"]
IME now: org.pc.helper/.Ime
ANSWER c-first [Кога е роден Васил Левски?]: Начало | Каталог | Моето | Новини | Още | Съобщения | Събития | Дейности | Контакти | ЧИТАЛИЩЕТО | За читалището | История и мисия | Попитай ЯВОРА | Помощникът на читалището отговаря на въпроси | Стани член | Заявление · 2,00 € на година | Галерия | Снимки от сайта | Дари спомен | Стари снимки за фотоархива | Документи и архив | Устав, отчети, юбилейният вестник | ЗАНИМАНИЯ | Извези шевица | Бод по бод, като на кърпа | Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | нов
TABLET 1 consent: consent SHOWN [claude]; box18 yes; box14 no; „Само BgGPT“ yes; privacy link yes; error no; POSTs 0
TABLET 1 long: POSTs 1 terms 2026-12-c; tag Claude [230 259 1310]; paragraph 1 [276 1163 1310]; paragraph 3 [276 1163 1310]; note []
YAVORA SAFETY claude-tablet-1: requests answered inside the app: 3 (POST ask 1, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39w_36x (API 36, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w39w_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.59 (2001900) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2033 мс, последен 2033 мс | Пълно показване: медиана 2033 мс, последно 2033 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.59 (2001900)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2033 мс, последен 2033 мс" text="Пълно показване: медиана 2033 мс, последно 2033 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4378', '7362', '8436', '9449']): 645 in 53 groups
     202  W/Codec2Client: query -- param skipped: index = #.
     149  W/ColorUtils: expected specified color aspects (#:#:#:#)
      57  W/HWUI: Image decoding logging dropped!
      51  E/MediaCodec: Media Quality Service not found.
      51  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      46  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       7  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       5  W/yavorec.app.dev: Suspending all threads took: #.#ms
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/HWUI: Unknown dataspace #
       3  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       3  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       3  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object kotlin.SynchronizedLazyI
       3  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       2  W/yavorec.app.dev: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at void okhttp#.internal.http#.Http#Wr
       2  W/yavorec.app.dev: Weak pointer dereference blocked for # milliseconds.
       1  W/yavorec.app.dev: Verification of androidx.datastore.core.InterProcessCoordinator androidx.datastore.core.InterProcessCoordinato
       1  W/yavorec.app.dev: Verification of java.util.Iterator kotlin.text.MatcherMatchResult$groups$#.iterator() took #.#ms (#.# bytecode
       1  W/yavorec.app.dev: Verification of android.content.res.ColorStateList androidx.core.content.res.ResourcesCompat.inflateColorState
       1  W/yavorec.app.dev: Verification of java.util.Comparator kotlin.comparisons.ComparisonsKt__ComparisonsKt.thenByDescending(java.uti
       1  W/yavorec.app.dev: Verification of boolean okhttp#.internal.idn.Punycode.encodeLabel(java.lang.String, int, int, okio.Buffer) too
       1  W/yavorec.app.dev: Verification of java.lang.Object kotlinx.coroutines.channels.ChannelsKt__Channels_commonKt.consumeTo(kotlinx.c
       1  W/yavorec.app.dev: Verification of void org.chyavorec.app.notifications.Notifier.show(android.content.Context, org.chyavorec.app.
       1  W/yavorec.app.dev: Verification of androidx.datastore.preferences.protobuf.Schema androidx.datastore.preferences.protobuf.Manifes
       1  W/yavorec.app.dev: Verification of void kotlinx.serialization.json.internal.StringJsonLexer.consumeNextToken(char) took #.#ms (#.
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['9449']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=36 total=66
== Davey: 10
   davey events=10 max=1354ms median=877ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w39y_26

```
part w39y_26; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
## C1. Offer and the Claude consent (top, bottom, the box empty → error, nothing sent)
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1997 ms
YFLAGS [y-claude]: y-claude 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с Claude" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какв
OPENED claude-26: subtitle [text="отговаря от данните на сайта, а при нужда — с Claude"]
IME now: org.pc.helper/.Ime
ANSWER c-first [Кога е роден Васил Левски?]: Васил Левски – рождена дата | Васил Левски е роден в Карлово. Приетата дата е 18 юли 1837 г. (6 юли по стар стил). Според по-нови проучвания е възможно годината да е 1840. | Източник: История | Питахте за друго? | Попитай Claude
SHOT y39/claude-26/c01-offer: text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с Claude" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай Claude“ — 
OFFER: [text="Попитай Claude" ]
CONSENT claude: consent SHOWN [claude]; box18 yes; box14 no; „Само BgGPT“ no; privacy link yes; error no; POSTs 0
SHOT y39/claude-26/c02-consent-top: text="Васил Левски е роден в Карлово. Приетата дата е 18 юли 1837 г. (6 юли по стар стил). Според по-нови проучвания е възможно годината да е 1840." text="Източник: История" text="Преди първия въпрос" text="Ще отговори изкуствен интелект — Claude на Anthropic (САЩ). Когато той не е достъпен, отговар
SHOT y39/claude-26/c03-consent-bottom: text="Ще отговори изкуствен интелект — Claude на Anthropic (САЩ). Когато той не е достъпен, отговаря BgGPT 4 на INSAIT, създаден върху модела Gemma на Google." text="•" text="Изпращат се въпросът ви, до два предишни въпроса и откъси от нашия сайт. Ако отговорът не е там, търсим темата в Уикипедия и 
CONSENT empty box: consent no [claude]; box18 yes; box14 no; „Само BgGPT“ yes; privacy link yes; error SHOWN; POSTs 0
SHOT y39/claude-26/c04-consent-error: text="Ще отговори изкуствен интелект — Claude на Anthropic (САЩ). Когато той не е достъпен, отговаря BgGPT 4 на INSAIT, създаден върху модела Gemma на Google." text="•" text="Изпращат се въпросът ви, до два предишни въпроса и откъси от нашия сайт. Ако отговорът не е там, търсим темата в Уикипедия и 
## C4. Accept Claude: terms 2026-12-c, the steps, the long answer from its top, the reveal
STEPS claude: [Обмислям по-задълбочено…|Търся в Уикипедия…|Пиша отговора…]
ACCEPT claude: POSTs 0 → 1; terms 2026-12-c; tag Claude [303 340 1977]; paragraph 1 [363 1977 1977]; paragraph 3 [363 1977 1977]; note []
SHOT y39/claude-26/c06-long-answer: text="Изкуствен интелект · Claude" text="(тестов дълъг отговор на Claude, абзац 1) Народно читалище „Васил Левски – 1922“ в село Яворец е основано от местни учители и младежи, които искали селото да има място за книги, четене и събрания. Първите години библиотеката била малка, а представленията се и
## C5. The web answer (opens outside the app), the reserve (BgGPT 4)
YFLAGS [y-claude y-web]: y-claude y-web 
IME now: org.pc.helper/.Ime
ANSWER c-web [Кога е роден Васил Левски?]: Васил Левски – рождена дата | Васил Левски е роден в Карлово. Приетата дата е 18 юли 1837 г. (6 юли по стар стил). Според по-нови проучвания е възможно годината да е 1840. | Източник: История | Питахте за друго? | Попитай Claude
WEB: POSTs 1 → 1 terms 2026-12-c; note []; link []
SHOT y39/claude-26/c07-web-answer: text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с Claude" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай Claude“ — 
WEB link: not found
YFLAGS [y-claude y-reserve]: y-claude y-reserve 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с Claude" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какв
IME now: org.pc.helper/.Ime
ANSWER c-reserve [Кога е роден Васил Левски?]: Васил Левски – рождена дата | Васил Левски е роден в Карлово. Приетата дата е 18 юли 1837 г. (6 юли по стар стил). Според по-нови проучвания е възможно годината да е 1840. | Източник: История | Питахте за друго? | Попитай Claude
RESERVE: POSTs 1 → 1 terms 2026-12-c; tag []; note []
SHOT y39/claude-26/c08-reserve: text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с Claude" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай Claude“ — 
## C6. A phone number in the question — nothing sent
YFLAGS [y-claude]: y-claude 
IME now: org.pc.helper/.Ime
ANSWER c-personal [Кой е на телефон 0888 000 000?]: Връзка с читалището | Телефони: Пламен Христов (председател) — 0897 284 168; Даниела Цвяткова (секретар) — 0878 911 273. Имейл: chitalishte_yavorec@abv.bg. Адрес: пл. 9-ти Септември 3, с. Яворец. | Източник: Контакти | Питахте за друго? | Попитай Claude
PERSONAL: POSTs 1 → 1 (must stay); notice SHOWN
YAVORA SAFETY claude-26: requests answered inside the app: 3 (POST ask 1, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39y_26 (API 26, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w39y_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.59 (2001900) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 893 мс, последен 893 мс | Пълно показване: медиана 893 мс, последно 893 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.59 (2001900)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 893 мс, последен 893 мс" text="Пълно показване: медиана 893 мс, последно 893 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5591', '7972']): 10 in 6 groups
       2  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       2  E/ResourceType: Style contains key with bad entry: #
       2  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  E/eglCodecCommon: glUtilsParamSize: unknow param #
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=c#ee-d#b-#ee-#-#c#cfc#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#-#f#f-#b#-b#c-#d#c#f#, generation=#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['7972']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w39y_36x

```
part w39y_36x; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## C1. Offer and the Claude consent (top, bottom, the box empty → error, nothing sent)
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4914 ms
YFLAGS [y-claude]: y-claude 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с Claude" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какв
OPENED claude-light: subtitle [text="отговаря от данните на сайта, а при нужда — с Claude"]
IME now: org.pc.helper/.Ime
ANSWER c-first [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
SHOT owner/yavora-claude-light/c01-offer: text="Името на читалището" text="справка" text="Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото." text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за
OFFER: [text="Claude ще прочете новините и страниците на сайта, а ако отговорът не е там — Уикипедия и интернет." text="Попитай Claude" ]
CONSENT claude: consent SHOWN [claude]; box18 yes; box14 no; „Само BgGPT“ no; privacy link yes; error no; POSTs 0
SHOT owner/yavora-claude-light/c02-consent-top: text="С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден." text="Преди първия въпрос" text="Ще отговори изкуствен интелект — Claude на Anthropic (САЩ). Когато той не е достъпен, отговаря BgGP
SHOT owner/yavora-claude-light/c03-consent-bottom: text="Ще отговори изкуствен интелект — Claude на Anthropic (САЩ). Когато той не е достъпен, отговаря BgGPT 4 на INSAIT, създаден върху модела Gemma на Google." text="•" text="Изпращат се въпросът ви, до два предишни въпроса и откъси от нашия сайт. Ако отговорът не е там, търсим темата в Уикипедия и 
CONSENT empty box: consent no [claude]; box18 yes; box14 no; „Само BgGPT“ yes; privacy link yes; error SHOWN; POSTs 0
SHOT owner/yavora-claude-light/c04-consent-error: text="Ще отговори изкуствен интелект — Claude на Anthropic (САЩ). Когато той не е достъпен, отговаря BgGPT 4 на INSAIT, създаден върху модела Gemma на Google." text="•" text="Изпращат се въпросът ви, до два предишни въпроса и откъси от нашия сайт. Ако отговорът не е там, търсим темата в Уикипедия и 
## C2. The privacy link inside the consent → the in-app page → Back → the consent
PRIVACY: front org.chyavorec.app.dev/org.chyavorec.app.MainActivity; ЯВОРА field gone; [text="Виж и: Политика за поверителност" text="Последна актуализация: 23 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното мобилно приложение на Народно ]
PRIVACY back: consent no [claude]; box18 yes; box14 no; „Само BgGPT“ yes; privacy link yes; error SHOWN; POSTs 0
## C3. „Само BgGPT“ → the BgGPT consent; declined → not remembered (Claude offered again)
ONLY BGGPT consent: consent SHOWN [bggpt]; box18 no; box14 yes; „Само BgGPT“ no; privacy link no; error no; POSTs 0
SHOT owner/yavora-claude-light/c05-only-bggpt-consent: text="Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец" text="новина · 24 юни 2026 г." text="С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден." text="Преди първия въпрос" text="Ще отговори и
IME now: org.pc.helper/.Ime
ANSWER c-after-decline [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
AFTER „Само BgGPT“ + decline: offer []; POSTs 0
## C4. Accept Claude: terms 2026-12-c, the steps, the long answer from its top, the reveal
STEPS claude: [Обмислям по-задълбочено…|Пиша отговора…]
ACCEPT claude: POSTs 0 → 1; terms 2026-12-c; tag Claude [368 405 2040]; paragraph 1 [428 2040 2040]; paragraph 3 [428 2040 2040]; note []
YFLAGS [y-claude y-fast]: y-claude y-fast 
IME now: org.pc.helper/.Ime
REC an-claude-long (emu): FRAMES: 193 recorded frames (0.00–9.44 s) → 284 frames at 30 fps
MOTION claude-long: motion -0.07 … +7.53 s after the tap (7.60 s, 36 changed frames of 284; largest change 19.4 % of the screen; CONFETTI-LIKE (19 frames with ≥ 12 scattered cells, max 116)); picks [('25', '+1.83s'), ('mid', '+3.73s'), ('75', '+5.63s'), ('end', '+7.93s')]
LONG (recorded, 0.3 s steps): tag Claude [368 405 2040]; paragraph 1 [428 2040 2040]; paragraph 3 [428 2040 2040]; note []
SHOT owner/yavora-claude-light/c06-long-answer: text="Изкуствен интелект · Claude" text="(тестов дълъг отговор на Claude, абзац 1) Народно читалище „Васил Левски – 1922“ в село Яворец е основано от местни учители и младежи, които искали селото да има място за книги, четене и събрания. Първите години библиотеката била малка, а представленията се и
## C5. The web answer (opens outside the app), the reserve (BgGPT 4)
YFLAGS [y-claude y-web]: y-claude y-web 
IME now: org.pc.helper/.Ime
ANSWER c-web [Кога е роден Васил Левски?]: Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Изкуствен интелект · Claude | На нашия сайт няма отговор. Това е намерено в интернет — проверете източника: | (тестов отговор на Claude от интернет) Това е проверка на отговор с източник извън сайта. Въпрос: Кога е роден Васил Левски? | Откъде е отговорът | Example Domain 
WEB: POSTs 2 → 3 terms 2026-12-c; note [text="На нашия сайт няма отговор. Това е намерено в интернет — проверете източника:" text="Създадено от Claude на Anthropic по текстове от посочените страници. Може да съдържа грешки." ]; link [text="Example Domain (тестова страница) · example.com"]
SHOT owner/yavora-claude-light/c07-web-answer: text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец" text="новина · 24 юни 2026 г." text="С много настрое
WEB link: front com.android.chrome/org.chromium.chrome.browser.firstrun.FirstRunActivity
WEB back: front org.chyavorec.app.dev/org.chyavorec.app.MainActivity; answer kept yes
YFLAGS [y-claude y-reserve]: y-claude y-reserve 
OPENED via more: title yes; text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Е
IME now: org.pc.helper/.Ime
ANSWER c-reserve [Кога е роден Васил Левски?]: Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Изкуствен интелект · BgGPT 4 | (тестов отговор на резервата BgGPT) Читалището е отворено от понеделник до петък. Въпрос: Кога е роден Васил Левски? | Откъде е отговорът | Контакти · страница |
RESERVE: POSTs 3 → 4 terms 2026-12-c; tag [text="Изкуствен интелект · BgGPT 4"]; note [text="Създадено от BgGPT на INSAIT по текстове от сайта. Може да съдържа грешки."]
SHOT owner/yavora-claude-light/c08-reserve: text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Еньовден в
## C6. A phone number in the question — nothing sent
YFLAGS [y-claude]: y-claude 
IME now: org.pc.helper/.Ime
ANSWER c-personal [Кой е на телефон 0888 000 000?]: Връзка с читалището | Телефони: Пламен Христов (председател) — 0897 284 168; Даниела Цвяткова (секретар) — 0878 911 273. Имейл: chitalishte_yavorec@abv.bg. Адрес: пл. 9-ти Септември 3, с. Яворец. | Източник: Контакти | Питахте за друго? | Попитай Claude
PERSONAL: POSTs 4 → 4 (must stay); notice SHOWN
## C7. Settings › Поверителност: the rows for Claude; withdraw
SHOT owner/yavora-claude-light/c09-settings: text="Изчисти временните данни" text="Новините, събитията, каталогът, кориците и снимките, запазени за четене без интернет, и изтеглените документи. Изтеглят се наново при нужда" text="ПОВЕРИТЕЛНОСТ" text="Искай отключване за личните екрани" text="Не може да се включи: телефонът няма заключване на е
SETTINGS c09-settings: rows [text="Claude се включва сам" text="Оттегли съгласието за Claude и BgGPT" ]
WITHDRAW [Оттегли съгласието за Claude и BgGPT]: snackbar SHOWN; rows after []
## C8. „Само BgGPT“ accepted: terms 2026-12-a, kept after an app restart; withdraw → Claude offered again
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с Claude" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какв
IME now: org.pc.helper/.Ime
ANSWER c-only [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
ONLY BGGPT accepted: POSTs 4 → 5; terms 2026-12-a; tag [text="Изкуствен интелект · BgGPT 4"]
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
ANSWER c-restart [Кога е роден Васил Левски?]: Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Изкуствен интелект · BgGPT 4 | (тестов отговор от сайта) Читалището е отворено от понеделник до петък. Въпрос: Кога е роден Васил Левски? | Откъде е отговорът | Контакти · страница | Създадено
AFTER RESTART: POSTs 5 → 6 (auto, +1); terms 2026-12-a; offer []; consent no
SHOT owner/yavora-claude-light/c10-settings-bggpt: text="Корици по ISBN от covers.openlibrary.org и сканираните корици от каталога (сървърите виждат IP адреса). В личните екрани — никога" text="Корици само по Wi-Fi" text="По мобилни данни — само вече заредените корици, без нови заявки" text="Изчисти временните данни" text="Новините, събитията, катал
SETTINGS c10-settings-bggpt: rows [text="BgGPT се включва сам" text="Оттегли съгласието за BgGPT" ]
WITHDRAW [Оттегли съгласието за BgGPT]: snackbar SHOWN; rows after []
OPENED via more: title yes; text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обсто
IME now: org.pc.helper/.Ime
ANSWER c-after-withdraw [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
AFTER WITHDRAW: offer []; POSTs 6 → 6
AFTER WITHDRAW consent: consent SHOWN [claude]; box18 yes; box14 no; „Само BgGPT“ yes; privacy link yes; error no; POSTs 6
YAVORA SAFETY claude-light: requests answered inside the app: 12 (POST ask 6, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39y_36x (API 36, 1.2.59): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w39y_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 6 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.59 (2001900) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1426 мс, последен 1426 мс | Пълно показване: медиана 1426 мс, последно 1426 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.59 (2001900)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1426 мс, последен 1426 мс" text="Пълно показване: медиана 1426 мс, последно 1426 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4404', '9092', '10258']): 233 in 34 groups
      68  W/Codec2Client: query -- param skipped: index = #.
      49  W/ColorUtils: expected specified color aspects (#:#:#:#)
      22  W/HWUI: Image decoding logging dropped!
      17  E/MediaCodec: Media Quality Service not found.
      17  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      12  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/HWUI: Unknown dataspace #
       3  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       2  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       2  W/yavorec.app.dev: Suspending all threads took: #.#ms
       1  W/yavorec.app.dev: Verification of java.lang.String org.chyavorec.data.site.SiteJsonParser.text(kotlinx.serialization.json.JsonEl
       1  W/yavorec.app.dev: Verification of void kotlinx.serialization.internal.PluginGeneratedSerialDescriptor.<init>(java.lang.String, k
       1  W/yavorec.app.dev: Verification of kotlinx.coroutines.internal.ThreadSafeHeapNode kotlinx.coroutines.internal.ThreadSafeHeap.remo
       1  W/yavorec.app.dev: Verification of java.lang.Object kotlinx.serialization.json.internal.JsonTreeReader.readObject(kotlin.DeepRecu
       1  W/yavorec.app.dev: Verification of void org.chyavorec.data.repository.ReaderDataRepository.<init>(org.chyavorec.domain.service.Re
       1  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/yavorec.app.dev: Verification of void org.jsoup.parser.TreeBuilder.trackNodePosition(org.jsoup.nodes.Node, boolean) took #.#ms 
       1  W/yavorec.app.dev: Verification of void org.jsoup.parser.TokeniserState.<clinit>() took #.#ms (#.# bytecodes/s) (#B arena alloc)
       1  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object kotlin.SynchronizedLazyI
       1  W/yavorec.app.dev: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at void okhttp#.internal.cache.DiskLru
       1  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       1  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
contact sheets: 7 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['10258']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 3
   skipped-frames events=3 max=41 total=118
== Davey: 5
   davey events=5 max=968ms median=751ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w39z_36x

```
part w39z_36x; APK: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.59 a5e2273 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001900; update manifest: the real one (releases/latest) size 5567540 bytes
installed:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## C1. Offer and the Claude consent (top, bottom, the box empty → error, nothing sent)
installed the ЯВОРА demo build:  versionCode=2001900 minSdk=26 targetSdk=37  versionName=1.2.59-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 9431 ms
YFLAGS [y-claude]: y-claude 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с Claude" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какв
OPENED claude-dark: subtitle [text="отговаря от данните на сайта, а при нужда — с Claude"]
IME now: org.pc.helper/.Ime
ANSWER c-first [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
SHOT owner/yavora-claude-dark/c01-offer: text="Името на читалището" text="справка" text="Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото." text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за
OFFER: [text="Claude ще прочете новините и страниците на сайта, а ако отговорът не е там — Уикипедия и интернет." text="Попитай Claude" ]
CONSENT claude: consent SHOWN [claude]; box18 yes; box14 no; „Само BgGPT“ no; privacy link yes; error no; POSTs 0
SHOT owner/yavora-claude-dark/c02-consent-top: text="С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден." text="Преди първия въпрос" text="Ще отговори изкуствен интелект — Claude на Anthropic (САЩ). Когато той не е достъпен, отговаря BgGP
SHOT owner/yavora-claude-dark/c03-consent-bottom: text="Ще отговори изкуствен интелект — Claude на Anthropic (САЩ). Когато той не е достъпен, отговаря BgGPT 4 на INSAIT, създаден върху модела Gemma на Google." text="•" text="Изпращат се въпросът ви, до два предишни въпроса и откъси от нашия сайт. Ако отговорът не е там, търсим темата в Уикипедия и 
CONSENT empty box: consent no [claude]; box18 yes; box14 no; „Само BgGPT“ yes; privacy link yes; error SHOWN; POSTs 0
SHOT owner/yavora-claude-dark/c04-consent-error: text="Ще отговори изкуствен интелект — Claude на Anthropic (САЩ). Когато той не е достъпен, отговаря BgGPT 4 на INSAIT, създаден върху модела Gemma на Google." text="•" text="Изпращат се въпросът ви, до два предишни въпроса и откъси от нашия сайт. Ако отговорът не е там, търсим темата в Уикипедия и 
## C2. The privacy link inside the consent → the in-app page → Back → the consent
PRIVACY: front org.chyavorec.app.dev/org.chyavorec.app.MainActivity; ЯВОРА field gone; [text="Виж и: Политика за поверителност" text="Последна актуализация: 23 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното мобилно приложение на Народно ]
PRIVACY back: consent no [claude]; box18 yes; box14 no; „Само BgGPT“ yes; privacy link yes; error SHOWN; POSTs 0
## C3. „Само BgGPT“ → the BgGPT consent; declined → not remembered (Claude offered again)
ONLY BGGPT consent: consent SHOWN [bggpt]; box18 no; box14 yes; „Само BgGPT“ no; privacy link no; error no; POSTs 0
SHOT owner/yavora-claude-dark/c05-only-bggpt-consent: text="Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец" text="новина · 24 юни 2026 г." text="С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден." text="Преди първия въпрос" text="Ще отговори и
IME now: org.pc.helper/.Ime
ANSWER c-after-decline [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
AFTER „Само BgGPT“ + decline: offer []; POSTs 0
## C4. Accept Claude: terms 2026-12-c, the steps, the long answer from its top, the reveal
STEPS claude: [Обмислям по-задълбочено…|Пиша отговора…]
ACCEPT claude: POSTs 0 → 1; terms 2026-12-c; tag Claude [368 405 2040]; paragraph 1 [428 2040 2040]; paragraph 3 [428 2040 2040]; note []
YFLAGS [y-claude y-fast]: y-claude y-fast 
IME now: org.pc.helper/.Ime
REC an-claude-long (emu): FRAMES: 112 recorded frames (0.00–9.37 s) → 282 frames at 30 fps
MOTION claude-long: motion +0.37 … +8.23 s after the tap (7.87 s, 23 changed frames of 282; largest change 23.6 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 116)); picks [('25', '+2.33s'), ('mid', '+4.30s'), ('75', '+6.23s'), ('end', '+8.63s')]
LONG (recorded, 0.3 s steps): tag Claude [368 405 2040]; paragraph 1 [428 2040 2040]; paragraph 3 [428 2040 2040]; note []
SHOT owner/yavora-claude-dark/c06-long-answer: text="Изкуствен интелект · Claude" text="(тестов дълъг отговор на Claude, абзац 1) Народно читалище „Васил Левски – 1922“ в село Яворец е основано от местни учители и младежи, които искали селото да има място за книги, четене и събрания. Първите години библиотеката била малка, а представленията се и
## C5. The web answer (opens outside the app), the reserve (BgGPT 4)
YFLAGS [y-claude y-web]: y-claude y-web 
IME now: org.pc.helper/.Ime
ANSWER c-web [Кога е роден Васил Левски?]: Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Изкуствен интелект · Claude | На нашия сайт няма отговор. Това е намерено в интернет — проверете източника: | (тестов отговор на Claude от интернет) Това е проверка на отговор с източник извън сайта. Въпрос: Кога е роден Васил Левски? | Откъде е отговорът | Example Domain 
WEB: POSTs 2 → 3 terms 2026-12-c; note [text="На нашия сайт няма отговор. Това е намерено в интернет — проверете източника:" text="Създадено от Claude на Anthropic по текстове от посочените страници. Може да съдържа грешки." ]; link [text="Example Domain (тестова страница) · example.com"]
SHOT owner/yavora-claude-dark/c07-web-answer: text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец" text="новина · 24 юни 2026 г." text="С много настрое
WEB link: front com.android.chrome/org.chromium.chrome.browser.firstrun.FirstRunActivity
WEB back: front org.chyavorec.app.dev/org.chyavorec.app.MainActivity; answer kept yes
YFLAGS [y-claude y-reserve]: y-claude y-reserve 
OPENED via more: title yes; text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Е
IME now: org.pc.helper/.Ime
ANSWER c-reserve [Кога е роден Васил Левски?]: Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните летни празници – Еньовден. | Изкуствен интелект · BgGPT 4 | (тестов отговор на резервата BgGPT) Читалището е отворено от понеделник до петък. Въпрос: Кога е роден Васил Левски? | Откъде е отговорът | Контакти · страница |
RESERVE: POSTs 3 → 4 terms 2026-12-c; tag [text="Изкуствен интелект · BgGPT 4"]; note [text="Създадено от BgGPT на INSAIT по текстове от сайта. Може да съдържа грешки."]
SHOT owner/yavora-claude-dark/c08-reserve: text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на…" text="Еньовден в
## C6. A phone number in the question — nothing sent
YFLAGS [y-claude]: y-claude 
IME now: org.pc.helper/.Ime
ANSWER c-personal [Кой е на телефон 0888 000 000?]: Връзка с читалището | Телефони: Пламен Христов (председател) — 0897 284 168; Даниела Цвяткова (секретар) — 0878 911 273. Имейл: chitalishte_yavorec@abv.bg. Адрес: пл. 9-ти Септември 3, с. Яворец. | Източник: Контакти | Питахте за друго? | Попитай Claude
PERSONAL: POSTs 4 → 4 (must stay); notice SHOWN
## C7. Settings › Поверителност: the rows for Claude; withdraw
SHOT owner/yavora-claude-dark/c09-settings: text="Корици по ISBN от covers.openlibrary.org и сканираните корици от каталога (сървърите виждат IP адреса). В личните екрани — никога" text="Корици само по Wi-Fi" text="По мобилни данни — само вече заредените корици, без нови заявки" text="Изчисти временните данни" text="Новините, събитията, катал
SETTINGS c09-settings: rows [text="Claude се включва сам" text="Оттегли съгласието за Claude и BgGPT" ]
WITHDRAW [Оттегли съгласието за Claude и BgGPT]: snackbar SHOWN; rows after []
## C9. Claude off on the server: BgGPT consent given; then Claude on → the offer, no automatic request
YFLAGS []: 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
ANSWER c-off [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
CLAUDE OFF: subtitle []; offer []
CLAUDE OFF consent: consent SHOWN [bggpt]; box18 no; box14 yes; „Само BgGPT“ no; privacy link no; error no; POSTs 4
CLAUDE OFF accepted: POSTs 4 → 5; terms 2026-12-a
YFLAGS [y-claude]: y-claude 
OPENED via more: title yes; text="Дигитален клуб в Народно читалище „Васил Левски–1922“" text="новина · 1 май 2026 г." text="Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обсто
IME now: org.pc.helper/.Ime
ANSWER c-on [Кога е роден Васил Левски?]: Най-близкото до въпроса, което намерих на сайта: | Името на читалището | справка | Името „Васил Левски“ е избрано от самите основатели — след успеха на едноименната театрална пиеса, поставена от младежите на селото. | Дигитален клуб в Народно читалище „Васил Левски–1922“ | новина · 1 май 2026 г. | Цялата отговорност за съдържанието на документа се носи от НЧ „Васил Левски - 1922“ и при никакви обстоятелства не може да се приема, че този документ отразява официалното становище на… | Еньовден в НЧ „Васил Левски – 1922“ – с. Яворец | новина · 24 юни 2026 г. | С много настроение, усмивки и почит към българските традиции в НЧ „Васил Левски – 1922“ – с. Яворец отбелязахме един от най-магичните лет
CLAUDE ON: POSTs 5 → 5 (must stay: no automatic request); offer []; subtitle []
CLAUDE ON consent: consent SHOWN [claude]; box18 yes; box14 no; „Само BgGPT“ yes; privacy link yes; error no; POSTs 5
YAVORA SAFETY claude-dark: requests answered inside the app: 10 (POST ask 5, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w39z_36x (API 36, 1.2.59): FATAL(any process)=0 of the app=0 ANR=3; FATAL lines 0, ANR lines 4, app process deaths 0
W30C w39z_36x app FATAL blocks: 0; ANR of the app: 0
12-23 18:36:28.485   644  2801 E ActivityManager: ANR in com.google.android.gms.persistent
12-23 18:36:28.485   644  2801 E ActivityManager: PID: 1372
12-23 18:36:28.485   644  2801 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
--
12-23 18:37:14.044   644  3850 E ActivityManager: ANR in com.google.android.gms.persistent
12-23 18:37:14.044   644  3850 E ActivityManager: PID: 2942
12-23 18:37:14.044   644  3850 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.SIM_STATE_CHANGED flg=0x15000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedReceiver (has
--
12-23 18:37:38.934   644  4312 E ActivityManager: ANR in com.google.android.gms.persistent
12-23 18:37:38.934   644  4312 E ActivityManager: PID: 3933
12-23 18:37:38.934   644  4312 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
--
12-23 18:38:34.304   644  5281 E ActivityManager: ANR in com.google.android.gms.persistent
12-23 18:38:34.304   644  5281 E ActivityManager: PID: 4418
12-23 18:38:34.304   644  5281 E ActivityManager: Reason: executing service com.google.android.gms/.location.geocode.GeocodeService, waited 21367ms
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.59 (2001900) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2711 мс, последен 2711 мс | Пълно показване: медиана 2711 мс, последно 2711 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.59 (2001900)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2711 мс, последен 2711 мс" text="Пълно показване: медиана 2711 мс, последно 2711 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4158', '10408']): 215 in 47 groups
      57  W/Codec2Client: query -- param skipped: index = #.
      45  W/ColorUtils: expected specified color aspects (#:#:#:#)
      16  W/HWUI: Image decoding logging dropped!
      15  E/MediaCodec: Media Quality Service not found.
      15  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      10  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       3  W/yavorec.app.dev: Suspending all threads took: #.#ms
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/HWUI: Unknown dataspace #
       2  W/AMessage: failed to deliver message as target handler # is gone.
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/yavorec.app.dev: Verification of int androidx.compose.ui.unit.TextUnit.hashCode-impl(long) took #.#ms (#.# bytecodes/s) (#B are
       1  W/yavorec.app.dev: Verification of int org.chyavorec.domain.model.Loan.hashCode() took #.#ms (#.# bytecodes/s) (#B arena alloc)
       1  W/yavorec.app.dev: Verification of void org.chyavorec.data.repository.PersonalImageTrackingCache.<clinit>() took #.#ms (#.# bytec
       1  W/yavorec.app.dev: Verification of void androidx.work.impl.utils.CancelWorkRunnable.cancel(androidx.work.impl.WorkManagerImpl, ja
       1  W/yavorec.app.dev: Verification of void androidx.concurrent.futures.AbstractResolvableFuture.<clinit>() took #.#ms (#.# bytecodes
       1  W/yavorec.app.dev: Verification of void org.chyavorec.data.site.HtmlContentExtractor.walk(org.jsoup.nodes.Element, java.util.List
       1  W/yavorec.app.dev: Verification of okio.HashingSink okio.Okio.hashingSink(okio.Sink, javax.crypto.Mac) took #.#ms (#.# bytecodes/
       1  W/yavorec.app.dev: Verification of kotlin.Unit org.chyavorec.app.ui.screens.home.HomeScreenKt.BookRow$lambda$#$#(java.util.List, 
       1  W/yavorec.app.dev: Verification of kotlin.Unit org.chyavorec.app.ui.screens.home.HomeScreenKt.HomeScreen$lambda$#$#$#$#(boolean, 
       1  W/yavorec.app.dev: Verification of void org.chyavorec.app.ui.components.ShevitsaStill.trimMemory() took #.#ms (#.# bytecodes/s) (
       1  W/yavorec.app.dev: Verification of java.lang.Object androidx.compose.material#.ripple.RippleNode$onAttach$#$#.emit(androidx.compo
       1  W/yavorec.app.dev: Verification of void okhttp#.internal.http#.Http#Connection.writeWindowUpdateLater$okhttp(int, long) took #.#m
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['10408']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=59 total=191
== Davey: 13
   davey events=13 max=1566ms median=921ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 4 block(s) {'ANR': 4} → crashes.txt
```

