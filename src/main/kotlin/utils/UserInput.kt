package utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

private val dateFormat = DateTimeFormatter.ofPattern("d.M.uuuu").withResolverStyle(ResolverStyle.STRICT)

fun parseIntInRange(text: String, min: Int = Int.MIN_VALUE, max: Int = Int.MAX_VALUE): Int? =
    text.trim().toIntOrNull()?.takeIf { it in min..max }

fun parseDoubleInRange(text: String, min: Double = -Double.MAX_VALUE, max: Double = Double.MAX_VALUE): Double? =
    text.trim().toDoubleOrNull()?.takeIf { it in min..max }

private fun showNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()

fun readNextInt(prompt: String = "", min: Int = Int.MIN_VALUE, max: Int = Int.MAX_VALUE): Int {
    while (true){
        print(prompt)
        val value = parseIntInRange(readln(), min, max)
        if (value != null) {
            return value
        }
        when {
            min == Int.MIN_VALUE && max == Int.MAX_VALUE -> println("Please enter a valid integer.")
            max == Int.MAX_VALUE -> println("Please enter a whole number of $min or more.")
            else -> println("Please enter a whole number between $min and $max.")
        }
    }
}

fun readNextLine(prompt: String = ""): String {
    print(prompt)
    return readln()
}
fun readNextDouble(prompt: String = "", min: Double = -Double.MAX_VALUE, max: Double = Double.MAX_VALUE): Double {
    while (true) {
        print(prompt)

        val value = parseDoubleInRange(readln(), min, max)
        if (value != null) {
            return value
        }

        when {
            min == -Double.MAX_VALUE && max == Double.MAX_VALUE -> println("Please enter a valid double.")
            max == Double.MAX_VALUE -> println("Please enter a number of ${showNumber(min)} or more.")
            else -> println("Please enter a number between ${showNumber(min)} and ${showNumber(max)}.")
        }
    }
}
fun readNextBoolean(prompt: String = ""): Boolean {
    print(prompt)
    return when (readlnOrNull()?.lowercase()) {
        "y", "yes", "true" -> true
        else -> false
    }
}

fun parseDateOrNull(text: String): LocalDate? =
    runCatching { LocalDate.parse(text.trim(), dateFormat) }.getOrNull()

fun readNextDate(prompt: String = ""): LocalDate {
    while (true) {
        print(prompt)
        val date = parseDateOrNull(readln())
        if (date != null) {
            return date
        }
        println("Please enter a valid date as day.month.year (for example 27.9.2026).")
    }
}