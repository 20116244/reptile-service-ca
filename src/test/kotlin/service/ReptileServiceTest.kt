package service

import model.Reptile
import persistence.Serializer
import java.time.LocalDate
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReptileServiceTest {
    private class BrokenSerializer : Serializer<Reptile> {
        override fun write(items: List<Reptile>) {}

        override fun read(): List<Reptile> = throw IllegalStateException("broken file")
    }

    private lateinit var reptileService: ReptileService

    private fun reptile(
        name: String,
        species: String,
    ) = Reptile(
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
        humidityPercent = 40.0,
    )

    @BeforeTest
    fun setup() {
        reptileService = ReptileService(FakeSerializer<Reptile>())
        reptileService.addReptile(reptile("Clementine", "Hognose"))
        reptileService.addReptile(reptile("Luna", "Leopard Gecko"))
        reptileService.addReptile(reptile("Lucky", "Corn Snake"))
    }

    @Test
    fun `search by exact name finds the reptile`() {
        val results = reptileService.searchReptilesByName("Clementine")
        assertEquals(1, results.size)
        assertEquals("Clementine", results[0].name)
    }

    @Test
    fun `search by name ignores case`() {
        val results = reptileService.searchReptilesByName("cLeMeNtInE")
        assertEquals(1, results.size)
    }

    @Test
    fun `search by partial name finds all matches`() {
        val results = reptileService.searchReptilesByName("lu")
        assertEquals(listOf("Luna", "Lucky"), results.map { it.name })
    }

    @Test
    fun `search by name with no match returns empty list`() {
        assertTrue(reptileService.searchReptilesByName("Godzilla").isEmpty())
    }

    @Test
    fun `adding a reptile makes the list one bigger`() {
        reptileService.addReptile(reptile("Spike", "Bearded Dragon"))
        assertEquals(4, reptileService.getActiveReptiles().size)
    }

    @Test
    fun `updating a reptile changes its details`() {
        val result = reptileService.updateReptile(0, reptile("Clemmie", "Hognose"))
        assertTrue(result)
        assertEquals("Clemmie", reptileService.getActiveReptiles()[0].name)
    }

    @Test
    fun `updating one detail keeps all the other details`() {
        val luna = reptileService.getActiveReptiles()[1]
        assertTrue(reptileService.updateReptile(1, luna.copy(diet = "Crickets")))
        val updated = reptileService.getActiveReptiles()[1]
        assertEquals("Crickets", updated.diet)
        assertEquals(luna.copy(diet = "Crickets"), updated)
    }

    @Test
    fun `updating several details one after another keeps every change`() {
        val luna = reptileService.getActiveReptiles()[1]
        val changed = luna.copy(name = "Moon").copy(friendliness = 9).copy(health = "Shedding")
        reptileService.updateReptile(1, changed)
        val updated = reptileService.getActiveReptiles()[1]
        assertEquals("Moon", updated.name)
        assertEquals(9, updated.friendliness)
        assertEquals("Shedding", updated.health)
        assertEquals(luna.species, updated.species)
    }

    @Test
    fun `updating after saving marks unsaved changes`() {
        reptileService.store()
        val luna = reptileService.getActiveReptiles()[1]
        reptileService.updateReptile(1, luna.copy(diet = "Crickets"))
        assertTrue(reptileService.hasUnsavedChanges)
    }

    @Test
    fun `updating with a wrong index returns false`() {
        assertFalse(reptileService.updateReptile(99, reptile("Nobody", "None")))
    }

    @Test
    fun `deleting a reptile moves it to the deleted list`() {
        assertTrue(reptileService.deleteReptile(0))
        assertEquals(2, reptileService.getActiveReptiles().size)
        assertEquals("Clementine", reptileService.getDeletedReptiles()[0].name)
    }

    @Test
    fun `deleting with a wrong index returns false`() {
        assertFalse(reptileService.deleteReptile(99))
        assertEquals(3, reptileService.getActiveReptiles().size)
    }

    @Test
    fun `deleting uses the same numbers as the active list when a reptile is archived`() {
        reptileService.archiveReptile(0)
        assertTrue(reptileService.deleteReptile(0))
        assertEquals("Luna", reptileService.getDeletedReptiles()[0].name)
        assertEquals("Clementine", reptileService.getArchivedReptiles()[0].name)
        assertEquals(listOf("Lucky"), reptileService.getActiveReptiles().map { it.name })
    }

    @Test
    fun `updating uses the same numbers as the active list when a reptile is archived`() {
        reptileService.archiveReptile(0)
        assertTrue(reptileService.updateReptile(1, reptile("Lucky Updated", "Corn Snake")))
        assertEquals(listOf("Luna", "Lucky Updated"), reptileService.getActiveReptiles().map { it.name })
        assertEquals("Clementine", reptileService.getArchivedReptiles()[0].name)
    }

    @Test
    fun `archived reptiles cannot be deleted or updated by number`() {
        reptileService.archiveReptile(0)
        reptileService.archiveReptile(0)
        reptileService.archiveReptile(0)
        assertFalse(reptileService.deleteReptile(0))
        assertFalse(reptileService.updateReptile(0, reptile("Nobody", "None")))
        assertEquals(3, reptileService.getArchivedReptiles().size)
    }

    @Test
    fun `restoring picks the right reptile when several are deleted`() {
        reptileService.deleteReptile(0)
        reptileService.deleteReptile(0)
        assertTrue(reptileService.restoreReptile(1))
        assertEquals(listOf("Clementine"), reptileService.getDeletedReptiles().map { it.name })
        assertEquals(listOf("Lucky", "Luna"), reptileService.getActiveReptiles().map { it.name })
    }

    @Test
    fun `restoring with a wrong index returns false`() {
        reptileService.deleteReptile(0)
        assertFalse(reptileService.restoreReptile(5))
        assertEquals(1, reptileService.getDeletedReptiles().size)
    }

    @Test
    fun `empty search returns no reptiles for every search type`() {
        assertTrue(reptileService.searchReptilesByName("").isEmpty())
        assertTrue(reptileService.searchReptilesBySpecies("").isEmpty())
        assertTrue(reptileService.searchReptilesByMorphs("").isEmpty())
        assertTrue(reptileService.searchReptilesByDiet("").isEmpty())
        assertTrue(reptileService.searchReptilesByHealth("").isEmpty())
    }

    @Test
    fun `search with only spaces returns no reptiles`() {
        assertTrue(reptileService.searchReptilesByName("   ").isEmpty())
        assertTrue(reptileService.searchReptilesByDiet("   ").isEmpty())
    }

    @Test
    fun `search ignores spaces around the text`() {
        assertEquals(listOf("Luna"), reptileService.searchReptilesByName("  Luna  ").map { it.name })
    }

    @Test
    fun `adding a reptile marks unsaved changes`() {
        assertTrue(reptileService.hasUnsavedChanges)
    }

    @Test
    fun `saving clears unsaved changes`() {
        reptileService.store()
        assertFalse(reptileService.hasUnsavedChanges)
    }

    @Test
    fun `archiving after saving marks unsaved changes again`() {
        reptileService.store()
        reptileService.archiveReptile(0)
        assertTrue(reptileService.hasUnsavedChanges)
    }

    @Test
    fun `a failed delete does not mark unsaved changes`() {
        reptileService.store()
        reptileService.deleteReptile(99)
        assertFalse(reptileService.hasUnsavedChanges)
    }

    @Test
    fun `loading clears unsaved changes`() {
        reptileService.store()
        reptileService.addReptile(reptile("Spike", "Bearded Dragon"))
        reptileService.load()
        assertFalse(reptileService.hasUnsavedChanges)
        assertEquals(3, reptileService.getActiveReptiles().size)
    }

    @Test
    fun `a failed load keeps the reptiles already in memory`() {
        val service = ReptileService(BrokenSerializer())
        service.addReptile(reptile("Clementine", "Hognose"))
        assertFailsWith<IllegalStateException> { service.load() }
        assertEquals(listOf("Clementine"), service.getActiveReptiles().map { it.name })
        assertTrue(service.hasUnsavedChanges)
    }

    @Test
    fun `each added reptile gets its own id`() {
        val ids = reptileService.getActiveReptiles().map { it.id }
        assertEquals(listOf(1, 2, 3), ids)
    }

    @Test
    fun `a reptile can be found by its id`() {
        assertEquals("Luna", reptileService.findReptileById(2)?.name)
        assertEquals(null, reptileService.findReptileById(99))
    }

    @Test
    fun `updating a reptile keeps its id`() {
        reptileService.updateReptile(0, reptile("Clemmie", "Hognose"))
        assertEquals(1, reptileService.getActiveReptiles()[0].id)
    }

    @Test
    fun `loading an old file without ids gives every reptile an id`() {
        val serializer = FakeSerializer<Reptile>()
        serializer.saved = listOf(reptile("Old1", "Hognose"), reptile("Old2", "Gecko"))
        val service = ReptileService(serializer)
        service.load()
        assertEquals(listOf(1, 2), service.getActiveReptiles().map { it.id })
        service.addReptile(reptile("New", "Python"))
        assertEquals("New", service.findReptileById(3)?.name)
    }

    @Test
    fun `loading keeps existing ids and new reptiles continue after the highest`() {
        val serializer = FakeSerializer<Reptile>()
        serializer.saved = listOf(reptile("A", "Hognose").copy(id = 5), reptile("B", "Gecko").copy(id = 9))
        val service = ReptileService(serializer)
        service.load()
        service.addReptile(reptile("C", "Python"))
        assertEquals(listOf(5, 9, 10), service.getActiveReptiles().map { it.id })
    }

    @Test
    fun `restoring a deleted reptile brings it back`() {
        reptileService.deleteReptile(0)
        assertTrue(reptileService.restoreReptile(0))
        assertEquals(3, reptileService.getActiveReptiles().size)
        assertTrue(reptileService.getDeletedReptiles().isEmpty())
    }

    @Test
    fun `restoring when nothing is deleted returns false`() {
        assertFalse(reptileService.restoreReptile(0))
    }

    @Test
    fun `archiving a reptile moves it to the archived list`() {
        assertTrue(reptileService.archiveReptile(0))
        assertEquals(2, reptileService.getActiveReptiles().size)
        assertEquals("Clementine", reptileService.getArchivedReptiles()[0].name)
    }

    @Test
    fun `archiving with a wrong index returns false`() {
        assertFalse(reptileService.archiveReptile(99))
    }

    @Test
    fun `unarchiving a reptile makes it active again`() {
        reptileService.archiveReptile(0)
        assertTrue(reptileService.unarchiveReptile(0))
        assertEquals(3, reptileService.getActiveReptiles().size)
        assertTrue(reptileService.getArchivedReptiles().isEmpty())
    }

    @Test
    fun `unarchiving when nothing is archived returns false`() {
        assertFalse(reptileService.unarchiveReptile(0))
    }

    @Test
    fun `search by species finds the right reptile`() {
        val results = reptileService.searchReptilesBySpecies("gecko")
        assertEquals(1, results.size)
        assertEquals("Luna", results[0].name)
    }

    @Test
    fun `search by morphs finds matching reptiles`() {
        val gecko = reptile("Sunny", "Leopard Gecko")
        gecko.morphs = "Tangerine"
        reptileService.addReptile(gecko)

        val results = reptileService.searchReptilesByMorphs("tangerine")
        assertEquals(1, results.size)
        assertEquals("Sunny", results[0].name)
    }

    @Test
    fun `search by diet finds matching reptiles`() {
        val dragon = reptile("Spike", "Bearded Dragon")
        dragon.diet = "Crickets"
        reptileService.addReptile(dragon)

        val results = reptileService.searchReptilesByDiet("crickets")
        assertEquals(1, results.size)
        assertEquals("Spike", results[0].name)
    }

    @Test
    fun `search by health finds matching reptiles`() {
        val sickOne = reptile("Rex", "Iguana")
        sickOne.health = "Shedding problems"
        reptileService.addReptile(sickOne)

        val results = reptileService.searchReptilesByHealth("shedding")
        assertEquals(1, results.size)
        assertEquals("Rex", results[0].name)
    }

    @Test
    fun `searches do not show archived reptiles`() {
        reptileService.archiveReptile(0)
        assertTrue(reptileService.searchReptilesByName("Clementine").isEmpty())
    }

    @Test
    fun `reptiles are sorted from shortest to longest`() {
        val big = reptile("Big", "Python")
        big.lengthCm = 200.0
        val tiny = reptile("Tiny", "Gecko")
        tiny.lengthCm = 10.0
        reptileService.addReptile(big)
        reptileService.addReptile(tiny)

        val sorted = reptileService.getReptilesSortedByLength()
        assertEquals("Tiny", sorted.first().name)
        assertEquals("Big", sorted.last().name)
    }

    @Test
    fun `saving then loading brings back the saved reptiles`() {
        reptileService.store()
        reptileService.addReptile(reptile("Spike", "Bearded Dragon"))
        assertEquals(4, reptileService.getActiveReptiles().size)

        reptileService.load()
        assertEquals(3, reptileService.getActiveReptiles().size)
        assertEquals("Clementine", reptileService.getActiveReptiles()[0].name)
    }

    @Test
    fun `saving then loading keeps archived reptiles archived`() {
        reptileService.archiveReptile(0)
        reptileService.store()
        reptileService.load()

        assertEquals(1, reptileService.getArchivedReptiles().size)
        assertEquals("Clementine", reptileService.getArchivedReptiles()[0].name)
    }

    @Test
    fun `all reptiles includes active and archived ones`() {
        reptileService.archiveReptile(0)
        assertEquals(listOf("Clementine", "Luna", "Lucky"), reptileService.getAllReptiles().map { it.name })
    }

    @Test
    fun `all reptiles leaves out deleted ones`() {
        reptileService.deleteReptile(0)
        assertEquals(listOf("Luna", "Lucky"), reptileService.getAllReptiles().map { it.name })
    }
}
