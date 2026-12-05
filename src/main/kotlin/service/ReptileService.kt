package service

import model.Reptile
import persistence.Serializer

/**
 * This class manages the list of reptiles and provides functionality for adding, updating, deleting,
 * archiving, restoring and searching reptiles. It uses a [Serializer] to load and store the reptiles persistently.
 *
 * The index used by update, delete and archive is the reptile's number in the list of active reptiles.
 *
 * @property serializer A serializer instance for reading and writing the reptiles.
 * @constructor Initializes the ReptileService with the specified [serializer].
 */
class ReptileService(
    private val serializer: Serializer<Reptile>,
) {
    private val reptiles = ArrayList<Reptile>()
    private val deletedReptiles = ArrayList<Reptile>()
    private var lastId = 0

    /**
     * `true` when reptiles were changed since the last load or store.
     */
    var hasUnsavedChanges = false
        private set

    /**
     * Loads the reptiles with the [serializer], replacing the current list.
     * Reptiles saved without an ID are given one.
     */
    fun load() {
        val loaded = serializer.read()
        reptiles.clear()
        reptiles.addAll(loaded)
        lastId = reptiles.maxOfOrNull { it.id } ?: 0
        reptiles.filter { it.id == 0 }.forEach { it.id = ++lastId }
        hasUnsavedChanges = false
    }

    /**
     * Saves the current reptiles with the [serializer].
     */
    fun store() {
        serializer.write(reptiles)
        hasUnsavedChanges = false
    }

    /**
     * Adds a new [Reptile] to the list and gives it the next free ID.
     *
     * @param reptile The [Reptile] to be added.
     * @return `true` if the reptile was successfully added.
     */
    fun addReptile(reptile: Reptile): Boolean {
        reptile.id = ++lastId
        hasUnsavedChanges = true
        return reptiles.add(reptile)
    }

    /**
     * Replaces an active reptile by the [updated] reptile, keeping the same ID.
     *
     * @param index The number of the reptile in the active list.
     * @param updated The new details of the reptile.
     * @return `true` if the reptile was updated, `false` if the index is not valid.
     */
    fun updateReptile(
        index: Int,
        updated: Reptile,
    ): Boolean {
        val realIndex = activeToRealIndex(index) ?: return false
        updated.id = reptiles[realIndex].id
        reptiles[realIndex] = updated
        hasUnsavedChanges = true
        return true
    }

    /**
     * Deletes an active reptile. It is kept in the deleted list so it can be restored until the app closes.
     *
     * @param index The number of the reptile in the active list.
     * @return `true` if the reptile was deleted, `false` if the index is not valid.
     */
    fun deleteReptile(index: Int): Boolean {
        val realIndex = activeToRealIndex(index) ?: return false
        deletedReptiles.add(reptiles.removeAt(realIndex))
        hasUnsavedChanges = true
        return true
    }

    private fun activeToRealIndex(index: Int): Int? {
        val active = getActiveReptiles()
        if (index !in active.indices) return null
        return reptiles.indexOfFirst { it === active[index] }
    }

    /**
     * Finds a reptile by its ID.
     *
     * @param id The ID of the reptile to find.
     * @return The [Reptile] with this ID, or `null` if there is none.
     */
    fun findReptileById(id: Int): Reptile? = reptiles.find { it.id == id }

    /**
     * Gets all the reptiles, active and archived.
     *
     * @return The list of all reptiles.
     */
    fun getAllReptiles(): List<Reptile> = reptiles

    /**
     * Gets the reptiles deleted since the app started.
     *
     * @return The list of deleted reptiles.
     */
    fun getDeletedReptiles(): List<Reptile> = deletedReptiles

    /**
     * Brings a deleted reptile back into the list.
     *
     * @param index The number of the reptile in the deleted list.
     * @return `true` if the reptile was restored, `false` if the index is not valid.
     */
    fun restoreReptile(index: Int): Boolean {
        if (index !in deletedReptiles.indices) return false
        reptiles.add(deletedReptiles.removeAt(index))
        hasUnsavedChanges = true
        return true
    }

    /**
     * Gets the reptiles that are not archived.
     *
     * @return The list of active reptiles.
     */
    fun getActiveReptiles(): List<Reptile> = reptiles.filter { !it.isArchived }

    /**
     * Archives an active reptile, hiding it from the active list without deleting it.
     *
     * @param index The number of the reptile in the active list.
     * @return `true` if the reptile was archived, `false` if the index is not valid.
     */
    fun archiveReptile(index: Int): Boolean {
        val active = getActiveReptiles()
        if (index !in active.indices) return false
        active[index].isArchived = true
        hasUnsavedChanges = true
        return true
    }

    /**
     * Moves an archived reptile back to the active list.
     *
     * @param index The number of the reptile in the archived list.
     * @return `true` if the reptile was unarchived, `false` if the index is not valid.
     */
    fun unarchiveReptile(index: Int): Boolean {
        val archived = getArchivedReptiles()
        if (index !in archived.indices) return false
        archived[index].isArchived = false
        hasUnsavedChanges = true
        return true
    }

    /**
     * Searches the active reptiles whose species contains the given text, ignoring case.
     *
     * @param species The text to search for.
     * @return The matching reptiles, or an empty list if the text is blank.
     */
    fun searchReptilesBySpecies(species: String): List<Reptile> = searchActive(species) { it.species }

    /**
     * Searches the active reptiles whose name contains the given text, ignoring case.
     *
     * @param searchName The text to search for.
     * @return The matching reptiles, or an empty list if the text is blank.
     */
    fun searchReptilesByName(searchName: String): List<Reptile> = searchActive(searchName) { it.name }

    /**
     * Searches the active reptiles whose morphs contain the given text, ignoring case.
     *
     * @param morphs The text to search for.
     * @return The matching reptiles, or an empty list if the text is blank.
     */
    fun searchReptilesByMorphs(morphs: String): List<Reptile> = searchActive(morphs) { it.morphs }

    /**
     * Searches the active reptiles whose diet contains the given text, ignoring case.
     *
     * @param diet The text to search for.
     * @return The matching reptiles, or an empty list if the text is blank.
     */
    fun searchReptilesByDiet(diet: String): List<Reptile> = searchActive(diet) { it.diet }

    /**
     * Searches the active reptiles whose health contains the given text, ignoring case.
     *
     * @param health The text to search for.
     * @return The matching reptiles, or an empty list if the text is blank.
     */
    fun searchReptilesByHealth(health: String): List<Reptile> = searchActive(health) { it.health }

    private fun searchActive(
        text: String,
        field: (Reptile) -> String,
    ): List<Reptile> {
        if (text.isBlank()) return emptyList()
        return getActiveReptiles().filter { field(it).contains(text.trim(), ignoreCase = true) }
    }

    /**
     * Gets the active reptiles sorted from shortest to longest.
     *
     * @return The active reptiles sorted by [Reptile.lengthCm].
     */
    fun getReptilesSortedByLength(): List<Reptile> = getActiveReptiles().sortedBy { it.lengthCm }

    /**
     * Gets the reptiles that are archived.
     *
     * @return The list of archived reptiles.
     */
    fun getArchivedReptiles(): List<Reptile> = reptiles.filter { it.isArchived }
}
