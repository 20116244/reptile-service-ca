package service

import model.Keeper
import model.Reptile
import model.ReptileKeeper
import java.time.LocalDate
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReptileKeeperServiceTest {
    private lateinit var serializer: FakeSerializer<ReptileKeeper>
    private lateinit var links: ReptileKeeperService

    private fun reptile(
        id: Int,
        name: String,
    ) = Reptile(
        id = id,
        scientificName = "Test",
        name = name,
        species = "Hognose",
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

    private val clementine = reptile(1, "Clementine")
    private val luna = reptile(2, "Luna")
    private val lucky = reptile(3, "Lucky")
    private val melanie = Keeper(id = 10, name = "Melanie", phone = "0871234567")
    private val ann = Keeper(id = 20, name = "Ann", phone = "0857654321")

    @BeforeTest
    fun setup() {
        serializer = FakeSerializer()
        links = ReptileKeeperService(serializer)
    }

    @Test
    fun `linking a keeper to a reptile works`() {
        assertTrue(links.linkKeeperToReptile(reptileId = 1, keeperId = 10))
        assertEquals(listOf(10), links.getKeeperIdsForReptile(1))
    }

    @Test
    fun `the same link cannot be added twice`() {
        links.linkKeeperToReptile(1, 10)
        assertFalse(links.linkKeeperToReptile(1, 10))
        assertEquals(listOf(10), links.getKeeperIdsForReptile(1))
    }

    @Test
    fun `a reptile can have several keepers`() {
        links.linkKeeperToReptile(1, 10)
        links.linkKeeperToReptile(1, 20)
        assertEquals(listOf(10, 20), links.getKeeperIdsForReptile(1))
    }

    @Test
    fun `a keeper can look after several reptiles`() {
        links.linkKeeperToReptile(1, 10)
        links.linkKeeperToReptile(2, 10)
        links.linkKeeperToReptile(3, 20)
        assertEquals(listOf(1, 2), links.getReptileIdsForKeeper(10))
    }

    @Test
    fun `unlinking removes only that link`() {
        links.linkKeeperToReptile(1, 10)
        links.linkKeeperToReptile(1, 20)
        assertTrue(links.unlinkKeeperFromReptile(1, 10))
        assertEquals(listOf(20), links.getKeeperIdsForReptile(1))
    }

    @Test
    fun `unlinking a link that does not exist returns false`() {
        assertFalse(links.unlinkKeeperFromReptile(1, 10))
    }

    @Test
    fun `a reptile with no keepers returns an empty list`() {
        assertTrue(links.getKeeperIdsForReptile(5).isEmpty())
    }

    @Test
    fun `removing a keeper's links removes them from every reptile`() {
        links.linkKeeperToReptile(1, 10)
        links.linkKeeperToReptile(2, 10)
        links.linkKeeperToReptile(2, 20)
        links.removeLinksForKeeper(10)
        assertTrue(links.getReptileIdsForKeeper(10).isEmpty())
        assertEquals(listOf(20), links.getKeeperIdsForReptile(2))
    }

    @Test
    fun `saving then loading brings back the links`() {
        links.linkKeeperToReptile(1, 10)
        links.linkKeeperToReptile(2, 20)
        links.store()
        val reloaded = ReptileKeeperService(serializer)
        reloaded.load()
        assertEquals(listOf(10), reloaded.getKeeperIdsForReptile(1))
        assertEquals(listOf(2), reloaded.getReptileIdsForKeeper(20))
    }

    @Test
    fun `changes are tracked until saved`() {
        links.linkKeeperToReptile(1, 10)
        assertTrue(links.hasUnsavedChanges)
        links.store()
        assertFalse(links.hasUnsavedChanges)
    }

    @Test
    fun `links of reptiles that no longer exist are removed`() {
        links.linkKeeperToReptile(1, 10)
        links.linkKeeperToReptile(2, 10)
        links.linkKeeperToReptile(3, 20)

        links.removeLinksForReptilesNotIn(listOf(1, 3))

        assertEquals(listOf(1), links.getReptileIdsForKeeper(10))
        assertEquals(listOf(3), links.getReptileIdsForKeeper(20))
    }

    @Test
    fun `links are kept when all reptiles still exist`() {
        links.linkKeeperToReptile(1, 10)
        links.store()

        links.removeLinksForReptilesNotIn(listOf(1))

        assertEquals(listOf(10), links.getKeeperIdsForReptile(1))
        assertFalse(links.hasUnsavedChanges)
    }

    @Test
    fun `reptiles with no links are listed as without a keeper`() {
        links.linkKeeperToReptile(1, 10)

        val result = links.getReptilesWithoutKeeper(listOf(clementine, luna, lucky))

        assertEquals(listOf("Luna", "Lucky"), result.map { it.name })
    }

    @Test
    fun `no reptiles are without a keeper when all have one`() {
        links.linkKeeperToReptile(1, 10)
        links.linkKeeperToReptile(2, 20)

        assertTrue(links.getReptilesWithoutKeeper(listOf(clementine, luna)).isEmpty())
    }

    @Test
    fun `reptiles per keeper are counted and sorted with the most first`() {
        links.linkKeeperToReptile(1, 10)
        links.linkKeeperToReptile(1, 20)
        links.linkKeeperToReptile(2, 20)

        val counts = links.countReptilesPerKeeper(listOf(melanie, ann), listOf(clementine, luna, lucky))

        assertEquals(listOf("Ann" to 2, "Melanie" to 1), counts.map { it.first.name to it.second })
    }

    @Test
    fun `a keeper with no reptiles is counted as zero`() {
        val counts = links.countReptilesPerKeeper(listOf(melanie), listOf(clementine))

        assertEquals(listOf(0), counts.map { it.second })
    }

    @Test
    fun `reptiles not in the list are not counted for a keeper`() {
        links.linkKeeperToReptile(1, 10)
        links.linkKeeperToReptile(2, 10)

        val counts = links.countReptilesPerKeeper(listOf(melanie), listOf(clementine))

        assertEquals(listOf(1), counts.map { it.second })
    }
}
