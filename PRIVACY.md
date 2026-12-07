# Privacy policy

AutoScope does not collect, transmit or share any data. Current text: <https://github.com/jantursky/AutoScope/blob/main/PRIVACY.md>

- The app has no network permission. It cannot send anything off the device.
- It contains no analytics, advertising or crash reporting libraries.
- Diagnostic values (Android Auto host details, screen and touch information, car data you grant access to, phone state) are read while the app runs and shown on the phone and the car screen.
- Reports are saved only when you choose to, in the app's private storage on your phone. They leave the phone only when you share them yourself, with the system share sheet or the clipboard.
- Permissions are used for what their names say: car speed, fuel and mileage (`CAR_SPEED`, `CAR_FUEL`, `CAR_MILEAGE`) and location for the car's own sensor data, Wi-Fi and network state for the connection report. Each can be denied; the matching rows then show "permission missing".

## What else the app reads

- **Android Auto version.** A `<queries>` entry for `com.google.android.projection.gearhead` lets the app read the version name and code of the Android Auto app. It reads nothing else about other apps.
- **Wi-Fi and Bluetooth state.** The Network tab shows whether Wi-Fi and Bluetooth are on and, for Wi-Fi, the band, link speed and Wi-Fi standard of the connected network. Both are optional. It does not scan, pair or list devices, and it stores no network names.
- **Media entry point.** On a real car the Android Auto host can open AutoScope as a media app. It then lists Overview, Network, Permissions and Log as browse rows, plus "Mark this moment". The host and the car display receive the same phone side values you see in the app; nothing else is exposed and nothing is sent anywhere.
- **Notes.** A short note (up to 60 characters) you add to a saved report is stored in that report's JSON file on the phone and goes wherever you share the report. Do not put personal data in it.
- **Reports.** A saved report can contain the car make, year and a hashed model, screen size, the phone model and Android version, and the permission state. Check a report before you share it.

Deleting the app deletes all saved reports.

Contact: jan.tursky@gmail.com
