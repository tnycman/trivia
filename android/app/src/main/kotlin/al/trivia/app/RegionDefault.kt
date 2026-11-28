package al.trivia.app

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.TelephonyManager
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import java.util.Locale
import kotlinx.coroutines.flow.first

private val Context.languageStore: DataStore<Preferences> by preferencesDataStore(name = "app_language")
private val REGION_DEFAULT_DONE = booleanPreferencesKey("region_default_done")

/** Runs once per install, so a later "System default" in system settings is never overridden. */
internal suspend fun applyRegionDefaultOnce(context: Context) {
    val store = context.applicationContext.languageStore
    if (store.data.first()[REGION_DEFAULT_DONE] == true) return
    store.edit { it[REGION_DEFAULT_DONE] = true }
    if (!AppCompatDelegate.getApplicationLocales().isEmpty) return
    if (AppLanguage.defaultsToAlbanian(simCountry(context), Locale.getDefault().country)) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(AppLanguage.ALBANIAN))
    }
}

private fun simCountry(context: Context): String {
    val pm = context.packageManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        !pm.hasSystemFeature(PackageManager.FEATURE_TELEPHONY_SUBSCRIPTION)
    ) return ""
    return context.getSystemService(TelephonyManager::class.java)?.simCountryIso.orEmpty()
}
