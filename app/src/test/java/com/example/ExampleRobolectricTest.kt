package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("المنوّع", appName)
  }

  @Test
  fun `instantiate MunawwaViewModel`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.ui.viewmodel.MunawwaViewModel(app)
    org.junit.Assert.assertNotNull(vm)
  }

  @Test
  fun `verify Quran 604 pages and bookmark functionality`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.ui.viewmodel.MunawwaViewModel(app)

    vm.setQuranCurrentPage(45)
    assertEquals(45, vm.quranCurrentPage.value)

    vm.saveQuranPageBookmark(45, "سورة البقرة")
    assertEquals(45, vm.quranBookmarkPage.value)

    val surah1 = com.example.data.repository.CompleteQuranData.getSurahForPage(1)
    assertEquals(1, surah1.number)

    val surahLast = com.example.data.repository.CompleteQuranData.getSurahForPage(604)
    assertEquals(114, surahLast.number)

    val juz30 = com.example.data.repository.CompleteQuranData.getJuzForPage(604)
    assertEquals(30, juz30)

    val juz1 = com.example.data.repository.CompleteQuranData.getJuzForPage(1)
    assertEquals(1, juz1)

    assertEquals(114, com.example.data.repository.CompleteQuranData.all114Surahs.size)
    org.junit.Assert.assertTrue(com.example.data.repository.QuranEnrichmentData.duaKhatmQuran.isNotBlank())
  }

  @Test
  fun `verify theme toggling and country selection`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.ui.viewmodel.MunawwaViewModel(app)

    val initialDark = vm.isDarkMode.value
    vm.toggleDarkMode()
    assertEquals(!initialDark, vm.isDarkMode.value)

    vm.setSelectedCountry("SA")
    assertEquals("SA", vm.selectedCountryCode.value)
  }
}
