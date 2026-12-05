package service

import model.Keeper
import model.Reptile
import model.ReptileKeeper
import persistence.Serializer

class ReptileKeeperService(private val serializer: Serializer<ReptileKeeper>) {
    private val links = ArrayList<ReptileKeeper>()

    var hasUnsavedChanges = false
        private set

    fun linkKeeperToReptile(reptileId: Int, keeperId: Int): Boolean {
        if (links.any { it.reptileId == reptileId && it.keeperId == keeperId }) return false
        links.add(ReptileKeeper(reptileId, keeperId))
        hasUnsavedChanges = true
        return true
    }

    fun unlinkKeeperFromReptile(reptileId: Int, keeperId: Int): Boolean {
        val removed = links.removeIf { it.reptileId == reptileId && it.keeperId == keeperId }
        if (removed) hasUnsavedChanges = true
        return removed
    }

    fun getKeeperIdsForReptile(reptileId: Int): List<Int> =
        links.filter { it.reptileId == reptileId }.map { it.keeperId }

    fun getReptileIdsForKeeper(keeperId: Int): List<Int> =
        links.filter { it.keeperId == keeperId }.map { it.reptileId }

    fun removeLinksForKeeper(keeperId: Int) {
        if (links.removeIf { it.keeperId == keeperId }) hasUnsavedChanges = true
    }

    fun removeLinksForReptilesNotIn(reptileIds: List<Int>) {
        if (links.removeIf { it.reptileId !in reptileIds }) hasUnsavedChanges = true
    }

    fun getReptilesWithoutKeeper(reptiles: List<Reptile>): List<Reptile> =
        reptiles.filter { reptile -> links.none { it.reptileId == reptile.id } }

    fun countReptilesPerKeeper(keepers: List<Keeper>, reptiles: List<Reptile>): List<Pair<Keeper, Int>> {
        val reptileIds = reptiles.map { it.id }
        return keepers
            .map { keeper -> keeper to links.count { it.keeperId == keeper.id && it.reptileId in reptileIds } }
            .sortedByDescending { it.second }
    }

    fun load() {
        val loaded = serializer.read()
        links.clear()
        links.addAll(loaded)
        hasUnsavedChanges = false
    }

    fun store() {
        serializer.write(links)
        hasUnsavedChanges = false
    }
}
