# Dear Gormint (Android)

[Direct Download Link](https://link2.it/E3peC)

A Kotlin/Jetpack Compose port of [Dear Gormint](https://github.com/Pankajtanwarbanna/dear-gormint) iOS App. Mount the phone, start a ride, and the app turns sensor-detected road impacts into a tongue-in-cheek “bump bill”.

## Screenshots

<p align="left">
  <img src="screenshots/screen_1_1.png" width="250" />
  <img src="screenshots/screen_1_2.png" width="250" />
  <img src="screenshots/screen_1_3.png" width="250" />
  <img src="screenshots/screen_2_1.png" width="250" />
  <img src="screenshots/screen_2_2.png" width="250" />
  <img src="screenshots/screen_3.png" width="250" />
</p>

## What it does

- Detects impacts from phone motion at roughly 100 Hz.
- Records GPS distance and a simplified route.
- Streams full motion and location telemetry to per-ride CSV files.
- Saves ride summaries as JSON and shows the receipt-style home, history, recording and ride-detail screens.
- Supports light and dark receipt themes, with an Auto/Light/Dark selector on the Settings tab.
- Offers a typeface choice between IBM Plex Sans and Google Sans Flex on the Settings tab.
- Shares a ride summary or the raw CSV files through Android’s share sheet.

## Data and privacy

- No account or backend is used.
- Ride data lives in app-private storage: `files/Khadda`.
- Summaries are stored in `Khadda/rides.json`; raw telemetry is stored under `Khadda/Rides/<ride-id>/`.
- Deleting a ride removes its summary and its CSV directory.
- Sharing only happens through an explicit Android share action.
- The ride-detail map uses OpenStreetMap tiles, so map tile requests go to OpenStreetMap when that screen is opened.

## Permissions

- Fine/coarse location: records distance, speed and the route during a ride.
- Notifications: shows the ongoing ride notification that keeps background recording alive; the notification also has a Stop action.
- Foreground service (`location`/`health`) and wake lock: keep a ride recording while the app is in the background or the screen is off.
- High sampling rate sensors: allows motion sampling at roughly 100 Hz.
- Internet: loads OpenStreetMap tiles for the ride-detail map.

Location and notification access are requested once during first-launch onboarding. Location is optional. If it is denied, motion recording still runs and the app reports “GPS denied - motion only”.

## Build and test

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Notes

- IBM Plex Sans and Google Sans Flex are bundled under the SIL Open Font License; the licenses are in `app/src/main/assets`.
