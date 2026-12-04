package utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

private val dateFormat = DateTimeFormatter.ofPattern("d.M.uuuu").withResolverStyle(ResolverStyle.STRICT)

fun readNextInt(prompt: String = ""): Int {
    while (true){
        print(prompt)
        val value = readln().trim().toIntOrNull()
        if (value != null) {
            return value
        }
        println("Please enter a valid integer.")
    }
}

fun readNextLine(prompt: String = ""): String {
    print(prompt)
    return readln()
}
fun readNextDouble(prompt: String = ""): Double {
    while (true) {
        print(prompt)

        val value = readln().trim().toDoubleOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid double.")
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