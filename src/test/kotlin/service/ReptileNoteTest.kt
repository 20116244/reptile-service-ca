package service

import model.Reptile
import persistance.Serializer
import java.time.LocalDate
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReptileNoteTest {

    // Fake serializer so the tests never touch reptiles.json
    private class FakeSerializer : Serializer {
        override fun write(reptiles: List<Reptile>) {}
        override fun read(): List<Reptile> = emptyList()
    }

    private lateinit var reptileNote: ReptileNote

    private fun reptile(name: String, species: String) = Reptile(
        scientificName = "Test",
        name = name,
        species = species,
        sex = "Female",
        age = 1,
        morphs = "Normal",
        adoptionDate = LocalDate.of(2026, 1, 1),
        weightGrams = 100.0,
        lengthCm = 30.0,
        diet = "Mice",
        health = "Healthy",
        friendliness = 5,
        terrariumSizeCm = 90,
        habitat = "Desert",
        hotSideTempC = 31.0,
        coolSideTempC = 24.0,
        humidityPercent = 40.0
    )

    @BeforeTest
    fun setup() {
        reptileNote = ReptileNote(FakeSerializer())
        reptileNote.addReptile(reptile("Clementine", "Hognose"))
        reptileNote.addReptile(reptile("Luna", "Leopard Gecko"))
        reptileNote.addReptile(reptile("Lucky", "Corn Snake"))
    }

    @Test
    fun `search by exact name finds the reptile`() {
        val results = reptileNote.searchReptilesByName("Clementine")
        assertEquals(1, results.size)
        assertEquals("Clementine", results[0].name)
    }

    @Test
    fun `search by name ignores case`() {
        val results = reptileNote.searchReptilesByName("cLeMeNtInE")
        assertEquals(1, results.size)
    }

    @Test
    fun `search by partial name finds all matches`() {
        val results = reptileNote.searchReptilesByName("lu")
        assertEquals(listOf("Luna", "Lucky"), results.map { it.name })
    }

    @Test
    fun `search by name with no match returns empty list`() {
        assertTrue(reptileNote.searchReptilesByName("Godzilla").isEmpty())
    }
}
