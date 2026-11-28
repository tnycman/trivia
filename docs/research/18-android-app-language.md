# 18. Android app language: in-app picker and Albanian default by region

PLAN Phase 1 "per-app locales"; register UF-11 ("Albanian first, English second; in-app picker; default Albanian when the region is AL/XK/MK"). Sources read 2026-11-28; quotes verbatim.

## Why the app showed English

`values/strings.xml` is Albanian (`unqualifiedResLocale=sq`), `values-en` is English. With no app language set, Android follows the phone's system language, so an English phone gets `values-en`. Nothing in the app sets a language yet.

## Per-app language API

| Source | Text |
|---|---|
| [App languages](https://developer.android.com/guide/topics/resources/app-languages) | "For backward compatibility with Android 12 (API level 32) and lower, we strongly recommend using the AndroidX support library (`AppCompatDelegate`) when implementing an in-app language picker." |
| same | "If you're using Compose with `setApplicationLocales`, you must extend your activity from `AppCompatActivity`. Otherwise, setting the app locale won't work." |
| same | "calling `setApplicationLocales` recreates your `Activity`, unless your app handles locale configuration changes by itself." |
| same | "If you use the public APIs for your in-app language picker, the device's system settings are automatically updated to match whichever language the user selects through your in-app experience." |
| same | "Note that setting an `autoStoreLocales` value to `true` causes a blocking read on the main thread and might cause a `StrictMode` `diskRead` and `diskWrite` violation." |
| same | "Omitting the manifest entry or setting `autoStoreLocales` to `false` signals that you are handling your own storage." |
| [AppCompatDelegate](https://developer.android.com/reference/androidx/appcompat/app/AppCompatDelegate) | "This API work with the AppCompatActivity context, not for others context, for Android 12 (API level 32) and earlier." |
| same | "On API level 33 and above, this API will handle storage automatically." |
| same | "This API should always be called after Activity.onCreate(), apart from any exceptions explicitly mentioned in this documentation." |
| same | `getApplicationLocales`: "Returns a `LocaleListCompat#getEmptyLocaleList()` if no app-specific locales are set." |
| same | "Pass a `LocaleListCompat#getEmptyLocaleList()` to reset to the system locale." |
| same | Opt-in storage for API ≤ 32: `<service android:name="androidx.appcompat.app.AppLocalesMetadataHolderService" android:enabled="false" android:exported="false"><meta-data android:name="autoStoreLocales" android:value="true" /></service>` |
| [AppCompatActivity](https://developer.android.com/reference/androidx/appcompat/app/AppCompatActivity) | "Note that every activity that extends this class has to be themed with `Theme.AppCompat` or a theme that extends that theme." |
| [AppCompat releases](https://developer.android.com/jetpack/androidx/releases/appcompat) | Stable `androidx.appcompat:appcompat:1.8.0`, August 12, 2026 |

Not stated by either page: any region-based or first-launch default. That part is ours (UF-11).

## What "region" can mean

| Signal | Source | Text |
|---|---|---|
| SIM country | [TelephonyManager.getSimCountryIso](https://developer.android.com/reference/android/telephony/TelephonyManager#getSimCountryIso()) | "Returns the ISO-3166-1 alpha-2 country code equivalent for the SIM provider's country code." Returns "the lowercase 2 character ISO-3166-1 alpha-2 country code, or empty string is not available." Requires feature `FEATURE_TELEPHONY_SUBSCRIPTION`; no permission named |
| Network country | [TelephonyManager.getNetworkCountryIso](https://developer.android.com/reference/android/telephony/TelephonyManager#getNetworkCountryIso()) | "…of the current registered operator or the cell nearby, if available." Throws `UnsupportedOperationException` "If the device does not have `FEATURE_TELEPHONY_RADIO_ACCESS`." |
| Phone region setting | [Locale.getCountry](https://developer.android.com/reference/java/util/Locale#getCountry()) | "Returns the country/region code for this locale, which should either be the empty string, an uppercase ISO 3166 2-letter code, or a UN M.49 3-digit code." |

Kosovo has no official ISO 3166 code. Android's own table maps it to `xk` ([AOSP MccTable.java](https://android.googlesource.com/platform/frameworks/opt/telephony/+/refs/heads/main/src/java/com/android/internal/telephony/MccTable.java)):

- `sTable.add(new MccEntry(221, "xk", 2)); // Kosovo`
- `sTable.add(new MccEntry(276, "al", 2)); // Albania (Republic of)`
- `sTable.add(new MccEntry(294, "mk", 2)); // The Former Yugoslav Republic of Macedonia`

The file itself says "This table has not been verified." Wikipedia's MCC list agrees on 221/276/294. The ITU E.212 list was not checked.

What each signal means for us:
- **SIM country:** the carrier's country. An English-language phone with an Albanian SIM gets Albanian. A tourist roaming in Albania keeps English. Diaspora with a foreign SIM gets English and can switch in the app.
- **Network country:** where the phone is now, so roaming tourists would get Albanian.
- **Phone region setting:** usually follows the language chosen at setup (for example "English (United States)" gives `US`), so it would not have caught the owner's phone.

## Settled points

- Language API: `AppCompatDelegate.setApplicationLocales` / `getApplicationLocales` (appcompat 1.8.0). `MainActivity` extends `AppCompatActivity` with a `Theme.AppCompat` descendant theme.
- Storage on Android 12 and lower: `autoStoreLocales` (library-managed). Android 13+ stores it itself.
- Theme: `Theme.AppCompat.Light.NoActionBar`, defined in [appcompat themes.xml](https://android.googlesource.com/platform/frameworks/support/+/refs/heads/androidx-main/appcompat/appcompat/src/main/res/values/themes.xml) (keeps today's light window).
- The region default runs once, only when no app language is set. A flag in Preferences DataStore (`datastore-preferences` 1.3.0, one top-level `preferencesDataStore` instance: "Never create more than one instance of `DataStore` for a given file in the same process", [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)) stops it from overriding a later "System default" chosen in system settings.
- `FEATURE_TELEPHONY_SUBSCRIPTION` is "Added in API level 33" ([PackageManager](https://developer.android.com/reference/android/content/pm/PackageManager)), so the feature check runs only on 33+.
- Picker: Material 3 `SingleChoiceSegmentedButtonRow` / `SegmentedButton` / `SegmentedButtonDefaults.itemShape(index, count)` (added in 1.2.0).
- "Region" (owner, 2026-11-28): the SIM's country (`getSimCountryIso`, checked only when `FEATURE_TELEPHONY_SUBSCRIPTION` is present); when that is empty, the phone's region setting (`Locale.getCountry`). `al`, `xk` or `mk` gives Albanian (register UF-11).
