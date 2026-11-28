package al.trivia.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLanguageTest {
    @Test
    fun albanianSimsDefaultToAlbanian() {
        listOf("al", "xk", "mk").forEach { assertTrue(it, AppLanguage.defaultsToAlbanian(it, "US")) }
    }

    @Test
    fun simCountryWinsOverPhoneRegion() {
        assertFalse(AppLanguage.defaultsToAlbanian("it", "AL"))
    }

    @Test
    fun phoneRegionDecidesWithoutSim() {
        assertTrue(AppLanguage.defaultsToAlbanian("", "AL"))
        assertTrue(AppLanguage.defaultsToAlbanian("", "XK"))
        assertFalse(AppLanguage.defaultsToAlbanian("", "US"))
    }

    @Test
    fun noSignalStaysOnSystemLanguage() {
        assertFalse(AppLanguage.defaultsToAlbanian("", ""))
    }
}
