package service

import model.Keeper
import persistence.Serializer

class KeeperService(
    private val serializer: Serializer<Keeper>,
    private val links: ReptileKeeperService
) {
    private val keepers = ArrayList<Keeper>()
    private var lastId = 0

    var hasUnsavedChanges = false
        private set

    fun addKeeper(keeper: Keeper) {
        keeper.id = ++lastId
        keepers.add(keeper)
        hasUnsavedChanges = true
    }

    fun getKeepers(): List<Keeper> = keepers

    fun findKeeperById(id: Int): Keeper? = keepers.find { it.id == id }

    fun searchKeepersByName(text: String): List<Keeper> {
        if (text.isBlank()) return emptyList()
        return keepers.filter { it.name.contains(text.trim(), ignoreCase = true) }
    }

    fun updateKeeper(id: Int, updated: Keeper): Boolean {
        val index = keepers.indexOfFirst { it.id == id }
        if (index == -1) return false
        updated.id = id
        keepers[index] = updated
        hasUnsavedChanges = true
        return true
    }

    fun deleteKeeper(id: Int): Boolean {
        val removed = keepers.removeIf { it.id == id }
        if (removed) {
            hasUnsavedChanges = true
            links.removeLinksForKeeper(id)
        }
        return removed
    }

    fun load() {
        val loaded = serializer.read()
        keepers.clear()
        keepers.addAll(loaded)
        lastId = keepers.maxOfOrNull { it.id } ?: 0
        hasUnsavedChanges = false
    }

    fun store() {
        serializer.write(keepers)
        hasUnsavedChanges = false
    }
}
