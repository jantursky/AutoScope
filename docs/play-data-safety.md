# Play Data Safety answers

The answers entered in Play Console for AutoScope, and what each one rests on. Update this file with every change to permissions or data handling.

| Question | Answer | Basis |
| --- | --- | --- |
| Does the app collect or share user data? | No | No network permission (`AndroidManifest.xml` has no `INTERNET`), no analytics, ads or crash reporting libraries. Values are read on the device and stay there. |
| Is all data encrypted in transit? | Not applicable | Nothing is transmitted. |
| Can users request deletion? | Not applicable | Nothing is collected. Saved reports live in the app's private storage and are deleted from the Reports tab or by uninstalling. |
| Location | Not collected | `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` are declared only so the car's own location sensor can be read for the diagnostic report. The value stays on the device. |
| Vehicle data | Not collected | `com.google.android.gms.permission.CAR_SPEED`, `CAR_FUEL` and `CAR_MILEAGE` are read for display and for reports the user saves and shares. |
| Wi-Fi and network state | Not collected | `ACCESS_WIFI_STATE` and `ACCESS_NETWORK_STATE` feed the Network tab. |
| Other apps | Not collected | One `<queries>` entry for `com.google.android.projection.gearhead` reads the Android Auto version. |

Privacy policy: <https://github.com/jantursky/AutoScope/blob/main/PRIVACY.md>
