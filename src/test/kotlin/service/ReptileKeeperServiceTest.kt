package service

import model.ReptileKeeper
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReptileKeeperServiceTest {

    private lateinit var serializer: FakeSerializer<ReptileKeeper>
    private lateinit var links: ReptileKeeperService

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
}
