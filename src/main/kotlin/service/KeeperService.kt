package service

import model.Keeper
import persistence.Serializer

/**
 * This class manages the list of keepers and provides functionality for adding, updating,
 * deleting and searching keepers. It uses a [Serializer] to load and store the keepers persistently.
 *
 * @property serializer A serializer instance for reading and writing the keepers.
 * @property links The [ReptileKeeperService] used to remove a keeper's links when the keeper is deleted.
 * @constructor Initializes the KeeperService with the specified [serializer] and [links].
 */
class KeeperService(
    private val serializer: Serializer<Keeper>,
    private val links: ReptileKeeperService,
) {
    private val keepers = ArrayList<Keeper>()
    private var lastId = 0

    /**
     * `true` when keepers were changed since the last load or store.
     */
    var hasUnsavedChanges = false
        private set

    /**
     * Adds a new [Keeper] to the list and gives it the next free ID.
     *
     * @param keeper The [Keeper] to be added.
     */
    fun addKeeper(keeper: Keeper) {
        keeper.id = ++lastId
        keepers.add(keeper)
        hasUnsavedChanges = true
    }

    /**
     * Gets all the keepers.
     *
     * @return The list of all keepers.
     */
    fun getKeepers(): List<Keeper> = keepers

    /**
     * Finds a keeper by their ID.
     *
     * @param id The ID of the keeper to find.
     * @return The [Keeper] with this ID, or `null` if there is none.
     */
    fun findKeeperById(id: Int): Keeper? = keepers.find { it.id == id }

    /**
     * Searches the keepers whose name contains the given text, ignoring upper and lower case.
     *
     * @param text The text to search for.
     * @return The matching keepers, or an empty list if the text is blank.
     */
    fun searchKeepersByName(text: String): List<Keeper> {
        if (text.isBlank()) return emptyList()
        return keepers.filter { it.name.contains(text.trim(), ignoreCase = true) }
    }

    /**
     * Replaces the keeper with the given ID by the [updated] keeper, keeping the same ID.
     *
     * @param id The ID of the keeper to update.
     * @param updated The new details of the keeper.
     * @return `true` if the keeper was updated, `false` if no keeper has this ID.
     */
    fun updateKeeper(
        id: Int,
        updated: Keeper,
    ): Boolean {
        val index = keepers.indexOfFirst { it.id == id }
        if (index == -1) return false
        updated.id = id
        keepers[index] = updated
        hasUnsavedChanges = true
        return true
    }

    /**
     * Deletes the keeper with the given ID and removes all their links to reptiles.
     *
     * @param id The ID of the keeper to delete.
     * @return `true` if the keeper was deleted, `false` if no keeper has this ID.
     */
    fun deleteKeeper(id: Int): Boolean {
        val removed = keepers.removeIf { it.id == id }
        if (removed) {
            hasUnsavedChanges = true
            links.removeLinksForKeeper(id)
        }
        return removed
    }

    /**
     * Loads the keepers with the [serializer], replacing the current list.
     */
    fun load() {
        val loaded = serializer.read()
        keepers.clear()
        keepers.addAll(loaded)
        lastId = keepers.maxOfOrNull { it.id } ?: 0
        hasUnsavedChanges = false
    }

    /**
     * Saves the current keepers with the [serializer].
     */
    fun store() {
        serializer.write(keepers)
        hasUnsavedChanges = false
    }
}
