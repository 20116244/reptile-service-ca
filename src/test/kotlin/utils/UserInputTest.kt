package utils

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UserInputTest {
    @Test
    fun `valid date is parsed`() {
        assertEquals(LocalDate.of(2026, 9, 27), parseDateOrNull("27.9.2026"))
    }

    @Test
    fun `date with leading zeros and spaces is parsed`() {
        assertEquals(LocalDate.of(2026, 9, 7), parseDateOrNull(" 07.09.2026 "))
    }

    @Test
    fun `wrong format returns null instead of crashing`() {
        assertNull(parseDateOrNull("27/09/2026"))
    }

    @Test
    fun `text that is not a date returns null`() {
        assertNull(parseDateOrNull("hello"))
    }

    @Test
    fun `impossible date returns null`() {
        assertNull(parseDateOrNull("32.13.2026"))
    }

    @Test
    fun `day that does not exist in that month returns null`() {
        assertNull(parseDateOrNull("31.2.2026"))
    }

    @Test
    fun `29 February works in a leap year`() {
        assertEquals(LocalDate.of(2028, 2, 29), parseDateOrNull("29.2.2028"))
    }

    @Test
    fun `empty input returns null`() {
        assertNull(parseDateOrNull(""))
    }
}
