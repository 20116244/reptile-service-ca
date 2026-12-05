package service

import model.Keeper
import model.Reptile
import model.ReptileKeeper
import persistence.Serializer

/**
 * This class manages the links between reptiles and keepers (the many-to-many relationship).
 * It can link and unlink them, list the keepers of a reptile or the reptiles of a keeper,
 * and build the keeper reports. It uses a [Serializer] to load and store the links persistently.
 *
 * @property serializer A serializer instance for reading and writing the links.
 * @constructor Initializes the ReptileKeeperService with the specified [serializer].
 */
class ReptileKeeperService(
    private val serializer: Serializer<ReptileKeeper>,
) {
    private val links = ArrayList<ReptileKeeper>()

    /**
     * `true` when links were changed since the last load or store.
     */
    var hasUnsavedChanges = false
        private set

    /**
     * Assigns a keeper to a reptile.
     *
     * @param reptileId The ID of the reptile.
     * @param keeperId The ID of the keeper.
     * @return `true` if the link was added, `false` if it already existed.
     */
    fun linkKeeperToReptile(
        reptileId: Int,
        keeperId: Int,
    ): Boolean {
        if (links.any { it.reptileId == reptileId && it.keeperId == keeperId }) return false
        links.add(ReptileKeeper(reptileId, keeperId))
        hasUnsavedChanges = true
        return true
    }

    /**
     * Removes a keeper from a reptile.
     *
     * @param reptileId The ID of the reptile.
     * @param keeperId The ID of the keeper.
     * @return `true` if the link was removed, `false` if it did not exist.
     */
    fun unlinkKeeperFromReptile(
        reptileId: Int,
        keeperId: Int,
    ): Boolean {
        val removed = links.removeIf { it.reptileId == reptileId && it.keeperId == keeperId }
        if (removed) hasUnsavedChanges = true
        return removed
    }

    /**
     * Gets the IDs of all the keepers of a reptile.
     *
     * @param reptileId The ID of the reptile.
     * @return The IDs of its keepers.
     */
    fun getKeeperIdsForReptile(reptileId: Int): List<Int> = links.filter { it.reptileId == reptileId }.map { it.keeperId }

    /**
     * Gets the IDs of all the reptiles a keeper looks after.
     *
     * @param keeperId The ID of the keeper.
     * @return The IDs of their reptiles.
     */
    fun getReptileIdsForKeeper(keeperId: Int): List<Int> = links.filter { it.keeperId == keeperId }.map { it.reptileId }

    /**
     * Removes every link of a keeper, used when the keeper is deleted.
     *
     * @param keeperId The ID of the deleted keeper.
     */
    fun removeLinksForKeeper(keeperId: Int) {
        if (links.removeIf { it.keeperId == keeperId }) hasUnsavedChanges = true
    }

    /**
     * Removes the links of every reptile that is not in [reptileIds], used to clean up deleted reptiles.
     *
     * @param reptileIds The IDs of the reptiles to keep links for.
     */
    fun removeLinksForReptilesNotIn(reptileIds: List<Int>) {
        if (links.removeIf { it.reptileId !in reptileIds }) hasUnsavedChanges = true
    }

    /**
     * Finds the reptiles that have no keeper.
     *
     * @param reptiles The reptiles to check.
     * @return The reptiles from the list that are not linked to any keeper.
     */
    fun getReptilesWithoutKeeper(reptiles: List<Reptile>): List<Reptile> =
        reptiles.filter { reptile -> links.none { it.reptileId == reptile.id } }

    /**
     * Counts how many of the given reptiles each keeper looks after.
     *
     * @param keepers The keepers to count for.
     * @param reptiles The reptiles to count, other reptiles are ignored.
     * @return Each keeper with their number of reptiles, the keeper with the most first.
     */
    fun countReptilesPerKeeper(
        keepers: List<Keeper>,
        reptiles: List<Reptile>,
    ): List<Pair<Keeper, Int>> {
        val reptileIds = reptiles.map { it.id }
        return keepers
            .map { keeper -> keeper to links.count { it.keeperId == keeper.id && it.reptileId in reptileIds } }
            .sortedByDescending { it.second }
    }

    /**
     * Loads the links with the [serializer], replacing the current list.
     */
    fun load() {
        val loaded = serializer.read()
        links.clear()
        links.addAll(loaded)
        hasUnsavedChanges = false
    }

    /**
     * Saves the current links with the [serializer].
     */
    fun store() {
        serializer.write(links)
        hasUnsavedChanges = false
    }
}
