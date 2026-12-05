package utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

/**
 * The date format used in the app: day.month.year, for example `27.9.2026`.
 * Impossible dates like `31.2.2026` are refused.
 */
val dateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d.M.uuuu").withResolverStyle(ResolverStyle.STRICT)

/**
 * Turns text into a whole number if it is valid and between [min] and [max].
 *
 * @param text The text to read.
 * @param min The smallest number allowed.
 * @param max The biggest number allowed.
 * @return The number, or `null` if the text is not a whole number or is out of range.
 */
fun parseIntInRange(
    text: String,
    min: Int = Int.MIN_VALUE,
    max: Int = Int.MAX_VALUE,
): Int? = text.trim().toIntOrNull()?.takeIf { it in min..max }

/**
 * Turns text into a decimal number if it is valid and between [min] and [max].
 *
 * @param text The text to read.
 * @param min The smallest number allowed.
 * @param max The biggest number allowed.
 * @return The number, or `null` if the text is not a number or is out of range.
 */
fun parseDoubleInRange(
    text: String,
    min: Double = -Double.MAX_VALUE,
    max: Double = Double.MAX_VALUE,
): Double? = text.trim().toDoubleOrNull()?.takeIf { it in min..max }

/**
 * Turns text into a date using [dateFormat].
 *
 * @param text The text to read, for example `27.9.2026`.
 * @return The date, or `null` if the text is not a valid date.
 */
fun parseDateOrNull(text: String): LocalDate? = runCatching { LocalDate.parse(text.trim(), dateFormat) }.getOrNull()

/**
 * Checks that a name is not empty.
 *
 * @param text The name to check.
 * @return `true` if the name has at least one character that is not a space.
 */
fun isValidName(text: String): Boolean = text.isNotBlank()

/**
 * Checks that a phone number is made of digits, with spaces allowed between them.
 *
 * @param text The phone number to check.
 * @return `true` if the phone number has at least one digit and only digits or spaces.
 */
fun isValidPhone(text: String): Boolean {
    val phone = text.trim()
    return phone.any { it.isDigit() } && phone.all { it.isDigit() || it == ' ' }
}
