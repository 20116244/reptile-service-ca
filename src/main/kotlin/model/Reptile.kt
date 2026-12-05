package model
import utils.dateFormat
import utils.formatNumber
import java.time.LocalDate

/**
 * A reptile profile stored in the Reptile Database.
 *
 * It holds the reptile's identity, its care details and its terrarium set-up.
 *
 * @property id The unique ID of the reptile, given automatically when the reptile is added.
 * @property scientificName The scientific name of the species, for example *Heterodon nasicus*.
 * @property name The reptile's own name.
 * @property species The common name of the species.
 * @property sex The sex of the reptile.
 * @property age The age of the reptile in years.
 * @property morphs The colour or pattern morphs of the reptile.
 * @property adoptionDate The date the reptile was adopted.
 * @property weightGrams The weight of the reptile in grams.
 * @property lengthCm The length of the reptile in centimetres.
 * @property diet What the reptile eats.
 * @property health The current health of the reptile.
 * @property friendliness How friendly the reptile is, from 0 to 10.
 * @property terrariumSizeCm The size of the terrarium in centimetres.
 * @property habitat The type of habitat set up in the terrarium.
 * @property hotSideTempC The temperature of the hot side of the terrarium in °C.
 * @property coolSideTempC The temperature of the cool side of the terrarium in °C.
 * @property humidityPercent The humidity of the terrarium, from 0 to 100%.
 * @property isArchived `true` if the reptile is archived and hidden from the active list.
 * @constructor Creates a reptile profile with all its details.
 */
data class Reptile(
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
    var isArchived: Boolean = false,
) {
    /**
     * Builds a short readable card of the reptile for the menus.
     *
     * Archived reptiles are marked with `ARCHIVED`.v
     *
     * @return The reptile's details spread over several lines.
     */
    fun display(): String {
        val archivedTag = if (isArchived) " [ARCHIVED]" else ""
        val years = if (age == 1) "year" else "years"
        return listOf(
            "$name ($scientificName)$archivedTag",
            "   Species: $species | Sex: $sex | Age: $age $years",
            "   Morphs: $morphs | Diet: $diet | Health: $health",
            "   Size: ${formatNumber(lengthCm)} cm, ${formatNumber(weightGrams)} g | Friendliness: $friendliness/10",
            "   Adopted: ${adoptionDate.format(dateFormat)}",
            "   Terrarium: $terrariumSizeCm cm, $habitat | Hot ${formatNumber(
                hotSideTempC,
            )}°C / Cool ${formatNumber(coolSideTempC)}°C | Humidity ${formatNumber(humidityPercent)}%",
        ).joinToString("\n")
    }
}
