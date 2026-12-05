package utils

import java.time.LocalDate

/**
 * Asks the user for a whole number until they enter a valid one between [min] and [max].
 *
 * @param prompt The text shown before the input.
 * @param min The smallest number allowed.
 * @param max The biggest number allowed.
 * @return The number entered by the user.
 */
fun readNextInt(
    prompt: String = "",
    min: Int = Int.MIN_VALUE,
    max: Int = Int.MAX_VALUE,
): Int {
    while (true) {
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

/**
 * Asks the user for a line of text.
 *
 * @param prompt The text shown before the input.
 * @return The text entered by the user.
 */
fun readNextLine(prompt: String = ""): String {
    print(prompt)
    return readln()
}

/**
 * Asks the user for a line of text until [isValid] accepts it.
 *
 * @param prompt The text shown before the input.
 * @param errorMessage The message shown when the text is not valid.
 * @param isValid The check the text must pass, for example [isValidPhone].
 * @return The valid text, without spaces at the start or end.
 */
fun readValidLine(
    prompt: String,
    errorMessage: String,
    isValid: (String) -> Boolean,
): String {
    while (true) {
        val text = readNextLine(prompt)
        if (isValid(text)) {
            return text.trim()
        }
        println(errorMessage)
    }
}

/**
 * Asks the user for a decimal number until they enter a valid one between [min] and [max].
 *
 * @param prompt The text shown before the input.
 * @param min The smallest number allowed.
 * @param max The biggest number allowed.
 * @return The number entered by the user.
 */
fun readNextDouble(
    prompt: String = "",
    min: Double = -Double.MAX_VALUE,
    max: Double = Double.MAX_VALUE,
): Double {
    while (true) {
        print(prompt)

        val value = parseDoubleInRange(readln(), min, max)
        if (value != null) {
            return value
        }

        when {
            min == -Double.MAX_VALUE && max == Double.MAX_VALUE -> println("Please enter a valid double.")
            max == Double.MAX_VALUE -> println("Please enter a number of ${formatNumber(min)} or more.")
            else -> println("Please enter a number between ${formatNumber(min)} and ${formatNumber(max)}.")
        }
    }
}

/**
 * Asks the user a yes or no question.
 *
 * @param prompt The text shown before the input.
 * @return `true` if the user enters y, yes or true, `false` for anything else.
 */
fun readNextBoolean(prompt: String = ""): Boolean {
    print(prompt)
    return when (readlnOrNull()?.lowercase()) {
        "y", "yes", "true" -> true
        else -> false
    }
}

/**
 * Asks the user for a date until they enter a valid one as day.month.year.
 *
 * @param prompt The text shown before the input.
 * @return The date entered by the user.
 */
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
