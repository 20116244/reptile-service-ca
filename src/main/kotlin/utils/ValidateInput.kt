package utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

val dateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d.M.uuuu").withResolverStyle(ResolverStyle.STRICT)

fun parseIntInRange(text: String, min: Int = Int.MIN_VALUE, max: Int = Int.MAX_VALUE): Int? =
    text.trim().toIntOrNull()?.takeIf { it in min..max }

fun parseDoubleInRange(text: String, min: Double = -Double.MAX_VALUE, max: Double = Double.MAX_VALUE): Double? =
    text.trim().toDoubleOrNull()?.takeIf { it in min..max }

fun parseDateOrNull(text: String): LocalDate? =
    runCatching { LocalDate.parse(text.trim(), dateFormat) }.getOrNull()

fun isValidName(text: String): Boolean = text.isNotBlank()

fun isValidPhone(text: String): Boolean {
    val phone = text.trim()
    return phone.any { it.isDigit() } && phone.all { it.isDigit() || it == ' ' }
}
