package model
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val displayDateFormat = DateTimeFormatter.ofPattern("d.M.uuuu")

private fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()

data class Reptile (
    var id: Int = 0,
    val scientificName: String,
    var name: String,
    var species: String,
    var sex: String,
    var age: Int,
    var morphs: String,
    var adoptionDate: LocalDate,
    var weightGrams: Double,
    var lengthCm: Double,
    var diet: String,
    var health: String,
    var friendliness: Int,
    var terrariumSizeCm: Int,
    var habitat: String,
    var hotSideTempC: Double,
    var coolSideTempC: Double,
    var humidityPercent: Double,
    var isArchived: Boolean = false
) {
    fun display(): String {
        val archivedTag = if (isArchived) " [ARCHIVED]" else ""
        val years = if (age == 1) "year" else "years"
        return listOf(
            "$name ($scientificName)$archivedTag",
            "   Species: $species | Sex: $sex | Age: $age $years",
            "   Morphs: $morphs | Diet: $diet | Health: $health",
            "   Size: ${formatNumber(lengthCm)} cm, ${formatNumber(weightGrams)} g | Friendliness: $friendliness/10",
            "   Adopted: ${adoptionDate.format(displayDateFormat)}",
            "   Terrarium: $terrariumSizeCm cm, $habitat | Hot ${formatNumber(hotSideTempC)}°C / Cool ${formatNumber(coolSideTempC)}°C | Humidity ${formatNumber(humidityPercent)}%"
        ).joinToString("\n")
    }
}
