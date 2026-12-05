package model

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReptileTest {
    private fun reptile(
        age: Int = 4,
        lengthCm: Double = 80.0,
        weightGrams: Double = 450.0,
        isArchived: Boolean = false,
    ) = Reptile(
        scientificName = "Heterodon nasicus",
        name = "Clementine",
        species = "Western hognose",
        sex = "Female",
        age = age,
        morphs = "Albino",
        adoptionDate = LocalDate.of(2026, 9, 27),
        weightGrams = weightGrams,
        lengthCm = lengthCm,
        diet = "Mice",
        health = "Healthy",
        friendliness = 6,
        terrariumSizeCm = 120,
        habitat = "Sandy",
        hotSideTempC = 30.0,
        coolSideTempC = 27.0,
        humidityPercent = 60.0,
        isArchived = isArchived,
    )

    @Test
    fun `display starts with the name and scientific name`() {
        assertEquals("Clementine (Heterodon nasicus)", reptile().display().lines()[0])
    }

    @Test
    fun `display shows the full card`() {
        val expected =
            listOf(
                "Clementine (Heterodon nasicus)",
                "   Species: Western hognose | Sex: Female | Age: 4 years",
                "   Morphs: Albino | Diet: Mice | Health: Healthy",
                "   Size: 80 cm, 450 g | Friendliness: 6/10",
                "   Adopted: 27.9.2026",
                "   Terrarium: 120 cm, Sandy | Hot 30°C / Cool 27°C | Humidity 60%",
            )
        assertEquals(expected, reptile().display().lines())
    }

    @Test
    fun `adoption date uses the same format the user types`() {
        assertTrue(reptile().display().contains("Adopted: 27.9.2026"))
    }

    @Test
    fun `whole numbers are shown without decimals`() {
        val text = reptile().display()
        assertTrue(text.contains("80 cm, 450 g"))
        assertFalse(text.contains(".0"))
    }

    @Test
    fun `decimal numbers keep their decimals`() {
        assertTrue(reptile(lengthCm = 80.5, weightGrams = 451.3).display().contains("80.5 cm, 451.3 g"))
    }

    @Test
    fun `age of one says year instead of years`() {
        assertTrue(reptile(age = 1).display().contains("Age: 1 year"))
        assertFalse(reptile(age = 1).display().contains("1 years"))
    }

    @Test
    fun `archived reptile is marked as archived`() {
        assertTrue(reptile(isArchived = true).display().lines()[0].endsWith("[ARCHIVED]"))
    }

    @Test
    fun `active reptile is not marked as archived`() {
        assertFalse(reptile().display().contains("ARCHIVED"))
    }
}
