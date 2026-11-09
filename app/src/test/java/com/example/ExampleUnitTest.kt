package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun athkar_progressCalculation_isAccurate() {
    val athkar = com.example.data.model.Athkar(
      id = "test_1",
      text = "سبحان الله وبحمده",
      repeatCount = 3,
      currentCount = 1,
      type = com.example.data.model.AthkarType.MORNING
    )

    assertEquals(1f / 3f, athkar.progress, 0.001f)
    assertEquals(2, athkar.remainingCount)
    assertFalse(athkar.isCompleted)

    val completedAthkar = athkar.copy(currentCount = 3, isCompleted = true)
    assertEquals(1f, completedAthkar.progress, 0.001f)
    assertEquals(0, completedAthkar.remainingCount)
    assertTrue(completedAthkar.isCompleted)
  }

  @Test
  fun athkarDataSource_hasValidMorningAndEveningAthkar() {
    val morning = com.example.data.model.AthkarDataSource.morningAthkar
    val evening = com.example.data.model.AthkarDataSource.eveningAthkar

    assertTrue(morning.isNotEmpty())
    assertTrue(evening.isNotEmpty())
    assertTrue(morning.all { it.repeatCount > 0 && it.text.isNotBlank() })
    assertTrue(evening.all { it.repeatCount > 0 && it.text.isNotBlank() })
  }

  @Test
  fun quranData_hasComplete114Surahs() {
    val surahs = com.example.data.repository.CompleteQuranData.all114Surahs
    assertEquals(114, surahs.size)
    assertEquals(1, surahs.first().id)
    assertEquals(114, surahs.last().id)
    assertTrue(surahs.all { it.nameAr.isNotBlank() && it.ayahsCount > 0 })

    val fatihah = com.example.data.repository.CompleteQuranData.getSurahById(1)
    assertEquals("سورة الفاتحة", fatihah.nameAr)
    assertEquals(7, fatihah.ayahsCount)

    val ikhlas = com.example.data.repository.CompleteQuranData.getSurahById(112)
    assertEquals("سورة الإخلاص", ikhlas.nameAr)
    assertEquals(4, ikhlas.ayahsCount)
  }
}

