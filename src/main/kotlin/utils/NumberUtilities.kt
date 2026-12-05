package utils

/**
 * Formats a number without a useless `.0`, so `12.0` becomes `12` but `12.5` stays `12.5`.
 *
 * @param value The number to format.
 * @return The number as text.
 */
fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
