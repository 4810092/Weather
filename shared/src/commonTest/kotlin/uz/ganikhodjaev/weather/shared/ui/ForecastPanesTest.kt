package uz.ganikhodjaev.weather.shared.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ForecastPanesTest {
    private val book = ForecastDivision(true, 460f, 490f, 867f, true)

    @Test
    fun bookKeepsBothMarginsAndAccountsForAsymmetricSafeArea() {
        assertEquals(ForecastSplit(false, 460f, 377f), book.split(867f, 669f, false))
        assertEquals(ForecastSplit(false, 377f, 460f), book.split(867f, 669f, true))
    }

    @Test
    fun tabletopFollowsPhysicalTopInBothLanguages() {
        val tabletop = ForecastDivision(false, 415f, 448f, 890f, true)
        for (rtl in listOf(true, false)) {
            assertEquals(ForecastSplit(true, 415f, 442f), tabletop.split(669f, 890f, rtl))
        }
        assertEquals(
            ForecastSplit(false, 334.5f, 334.5f),
            tabletop.copy(active = false).split(669f, 890f, false)
        )
    }

    @Test
    fun openInnerScreenKeepsColumnsEvenWithoutAnActiveFold() {
        val flat = book.copy(active = false, start = 475f, end = 475f)
        assertEquals(ForecastSplit(false, 475f, 392f), flat.split(867f, 669f, false))
    }

    @Test
    fun rejectsStaleRotationNarrowPanesAndInvalidGeometry() {
        assertNull(book.split(669f, 867f, false))
        assertNull(book.copy(start = 200f).split(867f, 669f, false))
        assertNull(book.copy(end = 610f).split(867f, 669f, false))
        assertNull(book.copy(start = Float.NaN).split(867f, 669f, false))
        assertNull(book.copy(end = 300f).split(867f, 669f, false))
    }
}
