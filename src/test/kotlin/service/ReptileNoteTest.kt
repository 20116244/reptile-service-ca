package service

import model.Reptile
import persistance.Serializer
import java.time.LocalDate
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReptileNoteTest {

    private class BrokenSerializer : Serializer<Reptile> {
        override fun write(items: List<Reptile>) {}
        override fun read(): List<Reptile> = throw IllegalStateException("broken file")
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
        reptileNote = ReptileNote(FakeSerializer<Reptile>())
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

    @Test
    fun `adding a reptile makes the list one bigger`() {
        reptileNote.addReptile(reptile("Spike", "Bearded Dragon"))
        assertEquals(4, reptileNote.getActiveReptiles().size)
    }

    @Test
    fun `updating a reptile changes its details`() {
        val result = reptileNote.updateReptile(0, reptile("Clemmie", "Hognose"))
        assertTrue(result)
        assertEquals("Clemmie", reptileNote.getActiveReptiles()[0].name)
    }

    @Test
    fun `updating one detail keeps all the other details`() {
        val luna = reptileNote.getActiveReptiles()[1]
        assertTrue(reptileNote.updateReptile(1, luna.copy(diet = "Crickets")))
        val updated = reptileNote.getActiveReptiles()[1]
        assertEquals("Crickets", updated.diet)
        assertEquals(luna.copy(diet = "Crickets"), updated)
    }

    @Test
    fun `updating several details one after another keeps every change`() {
        val luna = reptileNote.getActiveReptiles()[1]
        val changed = luna.copy(name = "Moon").copy(friendliness = 9).copy(health = "Shedding")
        reptileNote.updateReptile(1, changed)
        val updated = reptileNote.getActiveReptiles()[1]
        assertEquals("Moon", updated.name)
        assertEquals(9, updated.friendliness)
        assertEquals("Shedding", updated.health)
        assertEquals(luna.species, updated.species)
    }

    @Test
    fun `updating after saving marks unsaved changes`() {
        reptileNote.store()
        val luna = reptileNote.getActiveReptiles()[1]
        reptileNote.updateReptile(1, luna.copy(diet = "Crickets"))
        assertTrue(reptileNote.hasUnsavedChanges)
    }

    @Test
    fun `updating with a wrong index returns false`() {
        assertFalse(reptileNote.updateReptile(99, reptile("Nobody", "None")))
    }

    @Test
    fun `deleting a reptile moves it to the deleted list`() {
        assertTrue(reptileNote.deleteReptile(0))
        assertEquals(2, reptileNote.getActiveReptiles().size)
        assertEquals("Clementine", reptileNote.getDeletedReptiles()[0].name)
    }

    @Test
    fun `deleting with a wrong index returns false`() {
        assertFalse(reptileNote.deleteReptile(99))
        assertEquals(3, reptileNote.getActiveReptiles().size)
    }

    @Test
    fun `deleting uses the same numbers as the active list when a reptile is archived`() {
        reptileNote.archiveReptile(0)
        assertTrue(reptileNote.deleteReptile(0))
        assertEquals("Luna", reptileNote.getDeletedReptiles()[0].name)
        assertEquals("Clementine", reptileNote.getArchivedReptiles()[0].name)
        assertEquals(listOf("Lucky"), reptileNote.getActiveReptiles().map { it.name })
    }

    @Test
    fun `updating uses the same numbers as the active list when a reptile is archived`() {
        reptileNote.archiveReptile(0)
        assertTrue(reptileNote.updateReptile(1, reptile("Lucky Updated", "Corn Snake")))
        assertEquals(listOf("Luna", "Lucky Updated"), reptileNote.getActiveReptiles().map { it.name })
        assertEquals("Clementine", reptileNote.getArchivedReptiles()[0].name)
    }

    @Test
    fun `archived reptiles cannot be deleted or updated by number`() {
        reptileNote.archiveReptile(0)
        reptileNote.archiveReptile(0)
        reptileNote.archiveReptile(0)
        assertFalse(reptileNote.deleteReptile(0))
        assertFalse(reptileNote.updateReptile(0, reptile("Nobody", "None")))
        assertEquals(3, reptileNote.getArchivedReptiles().size)
    }

    @Test
    fun `restoring picks the right reptile when several are deleted`() {
        reptileNote.deleteReptile(0)
        reptileNote.deleteReptile(0)
        assertTrue(reptileNote.restoreReptile(1))
        assertEquals(listOf("Clementine"), reptileNote.getDeletedReptiles().map { it.name })
        assertEquals(listOf("Lucky", "Luna"), reptileNote.getActiveReptiles().map { it.name })
    }

    @Test
    fun `restoring with a wrong index returns false`() {
        reptileNote.deleteReptile(0)
        assertFalse(reptileNote.restoreReptile(5))
        assertEquals(1, reptileNote.getDeletedReptiles().size)
    }

    @Test
    fun `empty search returns no reptiles for every search type`() {
        assertTrue(reptileNote.searchReptilesByName("").isEmpty())
        assertTrue(reptileNote.searchReptilesBySpecies("").isEmpty())
        assertTrue(reptileNote.searchReptilesByMorphs("").isEmpty())
        assertTrue(reptileNote.searchReptilesByDiet("").isEmpty())
        assertTrue(reptileNote.searchReptilesByHealth("").isEmpty())
    }

    @Test
    fun `search with only spaces returns no reptiles`() {
        assertTrue(reptileNote.searchReptilesByName("   ").isEmpty())
        assertTrue(reptileNote.searchReptilesByDiet("   ").isEmpty())
    }

    @Test
    fun `search ignores spaces around the text`() {
        assertEquals(listOf("Luna"), reptileNote.searchReptilesByName("  Luna  ").map { it.name })
    }

    @Test
    fun `adding a reptile marks unsaved changes`() {
        assertTrue(reptileNote.hasUnsavedChanges)
    }

    @Test
    fun `saving clears unsaved changes`() {
        reptileNote.store()
        assertFalse(reptileNote.hasUnsavedChanges)
    }

    @Test
    fun `archiving after saving marks unsaved changes again`() {
        reptileNote.store()
        reptileNote.archiveReptile(0)
        assertTrue(reptileNote.hasUnsavedChanges)
    }

    @Test
    fun `a failed delete does not mark unsaved changes`() {
        reptileNote.store()
        reptileNote.deleteReptile(99)
        assertFalse(reptileNote.hasUnsavedChanges)
    }

    @Test
    fun `loading clears unsaved changes`() {
        reptileNote.store()
        reptileNote.addReptile(reptile("Spike", "Bearded Dragon"))
        reptileNote.load()
        assertFalse(reptileNote.hasUnsavedChanges)
        assertEquals(3, reptileNote.getActiveReptiles().size)
    }

    @Test
    fun `a failed load keeps the reptiles already in memory`() {
        val note = ReptileNote(BrokenSerializer())
        note.addReptile(reptile("Clementine", "Hognose"))
        assertFailsWith<IllegalStateException> { note.load() }
        assertEquals(listOf("Clementine"), note.getActiveReptiles().map { it.name })
        assertTrue(note.hasUnsavedChanges)
    }

    @Test
    fun `each added reptile gets its own id`() {
        val ids = reptileNote.getActiveReptiles().map { it.id }
        assertEquals(listOf(1, 2, 3), ids)
    }

    @Test
    fun `a reptile can be found by its id`() {
        assertEquals("Luna", reptileNote.findReptileById(2)?.name)
        assertEquals(null, reptileNote.findReptileById(99))
    }

    @Test
    fun `updating a reptile keeps its id`() {
        reptileNote.updateReptile(0, reptile("Clemmie", "Hognose"))
        assertEquals(1, reptileNote.getActiveReptiles()[0].id)
    }

    @Test
    fun `loading an old file without ids gives every reptile an id`() {
        val serializer = FakeSerializer<Reptile>()
        serializer.saved = listOf(reptile("Old1", "Hognose"), reptile("Old2", "Gecko"))
        val note = ReptileNote(serializer)
        note.load()
        assertEquals(listOf(1, 2), note.getActiveReptiles().map { it.id })
        note.addReptile(reptile("New", "Python"))
        assertEquals("New", note.findReptileById(3)?.name)
    }

    @Test
    fun `loading keeps existing ids and new reptiles continue after the highest`() {
        val serializer = FakeSerializer<Reptile>()
        serializer.saved = listOf(reptile("A", "Hognose").copy(id = 5), reptile("B", "Gecko").copy(id = 9))
        val note = ReptileNote(serializer)
        note.load()
        note.addReptile(reptile("C", "Python"))
        assertEquals(listOf(5, 9, 10), note.getActiveReptiles().map { it.id })
    }

    @Test
    fun `restoring a deleted reptile brings it back`() {
        reptileNote.deleteReptile(0)
        assertTrue(reptileNote.restoreReptile(0))
        assertEquals(3, reptileNote.getActiveReptiles().size)
        assertTrue(reptileNote.getDeletedReptiles().isEmpty())
    }

    @Test
    fun `restoring when nothing is deleted returns false`() {
        assertFalse(reptileNote.restoreReptile(0))
    }

    @Test
    fun `archiving a reptile moves it to the archived list`() {
        assertTrue(reptileNote.archiveReptile(0))
        assertEquals(2, reptileNote.getActiveReptiles().size)
        assertEquals("Clementine", reptileNote.getArchivedReptiles()[0].name)
    }

    @Test
    fun `archiving with a wrong index returns false`() {
        assertFalse(reptileNote.archiveReptile(99))
    }

    @Test
    fun `unarchiving a reptile makes it active again`() {
        reptileNote.archiveReptile(0)
        assertTrue(reptileNote.unarchiveReptile(0))
        assertEquals(3, reptileNote.getActiveReptiles().size)
        assertTrue(reptileNote.getArchivedReptiles().isEmpty())
    }

    @Test
    fun `unarchiving when nothing is archived returns false`() {
        assertFalse(reptileNote.unarchiveReptile(0))
    }

    @Test
    fun `search by species finds the right reptile`() {
        val results = reptileNote.searchReptilesBySpecies("gecko")
        assertEquals(1, results.size)
        assertEquals("Luna", results[0].name)
    }

    @Test
    fun `search by morphs finds matching reptiles`() {
        val gecko = reptile("Sunny", "Leopard Gecko")
        gecko.morphs = "Tangerine"
        reptileNote.addReptile(gecko)

        val results = reptileNote.searchReptilesByMorphs("tangerine")
        assertEquals(1, results.size)
        assertEquals("Sunny", results[0].name)
    }

    @Test
    fun `search by diet finds matching reptiles`() {
        val dragon = reptile("Spike", "Bearded Dragon")
        dragon.diet = "Crickets"
        reptileNote.addReptile(dragon)

        val results = reptileNote.searchReptilesByDiet("crickets")
        assertEquals(1, results.size)
        assertEquals("Spike", results[0].name)
    }

    @Test
    fun `search by health finds matching reptiles`() {
        val sickOne = reptile("Rex", "Iguana")
        sickOne.health = "Shedding problems"
        reptileNote.addReptile(sickOne)

        val results = reptileNote.searchReptilesByHealth("shedding")
        assertEquals(1, results.size)
        assertEquals("Rex", results[0].name)
    }

    @Test
    fun `searches do not show archived reptiles`() {
        reptileNote.archiveReptile(0)
        assertTrue(reptileNote.searchReptilesByName("Clementine").isEmpty())
    }

    @Test
    fun `reptiles are sorted from shortest to longest`() {
        val big = reptile("Big", "Python")
        big.lengthCm = 200.0
        val tiny = reptile("Tiny", "Gecko")
        tiny.lengthCm = 10.0
        reptileNote.addReptile(big)
        reptileNote.addReptile(tiny)

        val sorted = reptileNote.getReptilesSortedByLength()
        assertEquals("Tiny", sorted.first().name)
        assertEquals("Big", sorted.last().name)
    }

    @Test
    fun `saving then loading brings back the saved reptiles`() {
        reptileNote.store()
        reptileNote.addReptile(reptile("Spike", "Bearded Dragon"))
        assertEquals(4, reptileNote.getActiveReptiles().size)

        reptileNote.load()
        assertEquals(3, reptileNote.getActiveReptiles().size)
        assertEquals("Clementine", reptileNote.getActiveReptiles()[0].name)
    }

    @Test
    fun `saving then loading keeps archived reptiles archived`() {
        reptileNote.archiveReptile(0)
        reptileNote.store()
        reptileNote.load()

        assertEquals(1, reptileNote.getArchivedReptiles().size)
        assertEquals("Clementine", reptileNote.getArchivedReptiles()[0].name)
    }
}
