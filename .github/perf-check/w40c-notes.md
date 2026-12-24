Emulator check of wave 40 (wave40/integ a3433eed): greeting cards („Честитки“) and the 8:00 notice „Празници и имени
дни“. Only the devDebug build (org.chyavorec.app.dev, no FLAG_SECURE) is used. The device clock is moved as root
(`settings put global auto_time 0`, `date`, TIME_SET), the editor is opened through the app's own non-exported link
entry (`day/<date>/greeting`, as the notice does). Nothing is sent anywhere: no sign-in, no form, no e-mail; „Сподели“
only opens the system share sheet. Times in the logs are the device's (GMT).

- `w40n_26` / `w40n_35` / `w40n_36x` — the notice (times of posting, the alarms, picture, buttons, lock screen, taps,
  no second notice, the next day, framework restart, Doze on 35 / 36, quiet day); API 26: the card render time.
- `w40p_36x` — Settings › Известия, „Моите хора“, „от твоя списък“, the lock screen.
- `w40e_36x` — the editor (light), the shared file. `w40d_35` — dark, large font, English.
