package model
import java.time.LocalDate
import utils.dateFormat
import utils.formatNumber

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
            "   Adopted: ${adoptionDate.format(dateFormat)}",
            "   Terrarium: $terrariumSizeCm cm, $habitat | Hot ${formatNumber(hotSideTempC)}°C / Cool ${formatNumber(coolSideTempC)}°C | Humidity ${formatNumber(humidityPercent)}%"
        ).joinToString("\n")
    }
}
