package utils

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ValidateInputTest {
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

    @Test
    fun `number inside the range is accepted`() {
        assertEquals(7, parseIntInRange("7", 0, 10))
    }

    @Test
    fun `numbers on the edge of the range are accepted`() {
        assertEquals(0, parseIntInRange("0", 0, 10))
        assertEquals(10, parseIntInRange("10", 0, 10))
    }

    @Test
    fun `number above the range is rejected`() {
        assertNull(parseIntInRange("50", 0, 10))
    }

    @Test
    fun `negative number is rejected when the minimum is 0`() {
        assertNull(parseIntInRange("-3", min = 0))
    }

    @Test
    fun `text is rejected as a whole number`() {
        assertNull(parseIntInRange("ten", 0, 10))
    }

    @Test
    fun `whole number with no range accepts negatives`() {
        assertEquals(-5, parseIntInRange("-5"))
    }

    @Test
    fun `decimal number inside the range is accepted`() {
        assertEquals(45.5, parseDoubleInRange(" 45.5 ", 0.0, 100.0))
    }

    @Test
    fun `negative weight is rejected`() {
        assertNull(parseDoubleInRange("-450", min = 0.0))
    }

    @Test
    fun `humidity over 100 is rejected`() {
        assertNull(parseDoubleInRange("120", 0.0, 100.0))
    }

    @Test
    fun `keeper name with text is valid`() {
        assertTrue(isValidName("Melanie"))
    }

    @Test
    fun `blank keeper name is rejected`() {
        assertFalse(isValidName(""))
        assertFalse(isValidName("   "))
    }

    @Test
    fun `phone with digits and spaces is valid`() {
        assertTrue(isValidPhone("087 123 4567"))
        assertTrue(isValidPhone("0871234567"))
    }

    @Test
    fun `phone with letters is rejected`() {
        assertFalse(isValidPhone("087abc"))
    }

    @Test
    fun `blank phone is rejected`() {
        assertFalse(isValidPhone(""))
        assertFalse(isValidPhone("   "))
    }
}
