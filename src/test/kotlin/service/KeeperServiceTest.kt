package service

import model.Keeper
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KeeperServiceTest {

    private lateinit var serializer: FakeSerializer<Keeper>
    private lateinit var links: ReptileKeeperService
    private lateinit var keeperService: KeeperService

    @BeforeTest
    fun setup() {
        serializer = FakeSerializer()
        links = ReptileKeeperService(FakeSerializer())
        keeperService = KeeperService(serializer, links)
        keeperService.addKeeper(Keeper(name = "Melanie", phone = "0871234567"))
        keeperService.addKeeper(Keeper(name = "Ann", phone = "0857654321"))
    }

    @Test
    fun `adding keepers gives each one its own id`() {
        assertEquals(listOf(1, 2), keeperService.getKeepers().map { it.id })
    }

    @Test
    fun `a keeper can be found by its id`() {
        assertEquals("Ann", keeperService.findKeeperById(2)?.name)
    }

    @Test
    fun `finding a keeper with a wrong id returns null`() {
        assertNull(keeperService.findKeeperById(99))
    }

    @Test
    fun `updating a keeper changes its details and keeps its id`() {
        assertTrue(keeperService.updateKeeper(2, Keeper(name = "Annie", phone = "0850000000")))
        val updated = keeperService.findKeeperById(2)
        assertEquals("Annie", updated?.name)
        assertEquals("0850000000", updated?.phone)
    }

    @Test
    fun `updating with a wrong id returns false`() {
        assertFalse(keeperService.updateKeeper(99, Keeper(name = "Nobody")))
    }

    @Test
    fun `deleting a keeper removes it`() {
        assertTrue(keeperService.deleteKeeper(1))
        assertEquals(listOf("Ann"), keeperService.getKeepers().map { it.name })
    }

    @Test
    fun `deleting a keeper also removes their links to reptiles`() {
        links.linkKeeperToReptile(reptileId = 1, keeperId = 1)
        links.linkKeeperToReptile(reptileId = 2, keeperId = 1)
        links.linkKeeperToReptile(reptileId = 1, keeperId = 2)

        keeperService.deleteKeeper(1)

        assertTrue(links.getReptileIdsForKeeper(1).isEmpty())
        assertEquals(listOf(2), links.getKeeperIdsForReptile(1))
    }

    @Test
    fun `deleting with a wrong id keeps all links`() {
        links.linkKeeperToReptile(reptileId = 1, keeperId = 1)

        keeperService.deleteKeeper(99)

        assertEquals(listOf(1), links.getKeeperIdsForReptile(1))
    }

    @Test
    fun `deleting with a wrong id returns false`() {
        assertFalse(keeperService.deleteKeeper(99))
        assertEquals(2, keeperService.getKeepers().size)
    }

    @Test
    fun `saving then loading brings back the keepers`() {
        keeperService.store()
        val reloaded = KeeperService(serializer, links)
        reloaded.load()
        assertEquals(listOf("Melanie", "Ann"), reloaded.getKeepers().map { it.name })
    }

    @Test
    fun `new keepers after loading continue after the highest id`() {
        keeperService.store()
        val reloaded = KeeperService(serializer, links)
        reloaded.load()
        reloaded.addKeeper(Keeper(name = "Bob"))
        assertEquals(3, reloaded.getKeepers().last().id)
    }

    @Test
    fun `changes are tracked until saved`() {
        assertTrue(keeperService.hasUnsavedChanges)
        keeperService.store()
        assertFalse(keeperService.hasUnsavedChanges)
    }

    @Test
    fun `search by exact keeper name finds the keeper`() {
        assertEquals(listOf("Ann"), keeperService.searchKeepersByName("Ann").map { it.name })
    }

    @Test
    fun `search by keeper name ignores case`() {
        assertEquals(listOf("Melanie"), keeperService.searchKeepersByName("mElAnIe").map { it.name })
    }

    @Test
    fun `search by part of a keeper name finds the keeper`() {
        assertEquals(listOf("Melanie"), keeperService.searchKeepersByName("mel").map { it.name })
    }

    @Test
    fun `search by keeper name ignores spaces around the text`() {
        assertEquals(listOf("Ann"), keeperService.searchKeepersByName("  Ann  ").map { it.name })
    }

    @Test
    fun `search with no matching keeper returns an empty list`() {
        assertTrue(keeperService.searchKeepersByName("Godzilla").isEmpty())
    }

    @Test
    fun `blank keeper search returns an empty list`() {
        assertTrue(keeperService.searchKeepersByName("").isEmpty())
        assertTrue(keeperService.searchKeepersByName("   ").isEmpty())
    }
}
