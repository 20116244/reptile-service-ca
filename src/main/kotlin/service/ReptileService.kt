package service

import model.Reptile
import persistence.Serializer

class ReptileService(private val serializer: Serializer<Reptile>) {
    private val reptiles = ArrayList<Reptile>()
    private val deletedReptiles = ArrayList<Reptile>()
    private var lastId = 0

    var hasUnsavedChanges = false
        private set

    fun load() {
        val loaded = serializer.read()
        reptiles.clear()
        reptiles.addAll(loaded)
        lastId = reptiles.maxOfOrNull { it.id } ?: 0
        reptiles.filter { it.id == 0 }.forEach { it.id = ++lastId }
        hasUnsavedChanges = false
    }

    fun store() {
        serializer.write(reptiles)
        hasUnsavedChanges = false
    }
    fun addReptile(reptile: Reptile): Boolean {
        reptile.id = ++lastId
        hasUnsavedChanges = true
        return reptiles.add(reptile)
    }

    fun updateReptile(index: Int, updated: Reptile): Boolean {
        val realIndex = activeToRealIndex(index) ?: return false
        updated.id = reptiles[realIndex].id
        reptiles[realIndex] = updated
        hasUnsavedChanges = true
        return true
    }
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
    fun findReptileById(id: Int): Reptile? = reptiles.find { it.id == id }
    fun getAllReptiles(): List<Reptile> = reptiles
    fun getDeletedReptiles(): List<Reptile> = deletedReptiles
    fun restoreReptile(index: Int): Boolean {
        if (index !in deletedReptiles.indices) return false
        reptiles.add(deletedReptiles.removeAt(index))
        hasUnsavedChanges = true
        return true
    }
    fun getActiveReptiles(): List<Reptile> =
        reptiles.filter { !it.isArchived }
    fun archiveReptile(index: Int): Boolean {
        val active = getActiveReptiles()
        if (index !in active.indices) return false
        active[index].isArchived = true
        hasUnsavedChanges = true
        return true
    }
    fun unarchiveReptile(index: Int): Boolean {
        val archived = getArchivedReptiles()
        if (index !in archived.indices) return false
        archived[index].isArchived = false
        hasUnsavedChanges = true
        return true
    }
    fun searchReptilesBySpecies(species: String): List<Reptile> =
        searchActive(species) { it.species }
    fun searchReptilesByName(searchName: String): List<Reptile> =
        searchActive(searchName) { it.name }
    fun searchReptilesByMorphs(morphs: String): List<Reptile> =
        searchActive(morphs) { it.morphs }
    fun searchReptilesByDiet(diet: String): List<Reptile> =
        searchActive(diet) { it.diet }
    fun searchReptilesByHealth(health: String): List<Reptile> =
        searchActive(health) { it.health }
    private fun searchActive(text: String, field: (Reptile) -> String): List<Reptile> {
        if (text.isBlank()) return emptyList()
        return getActiveReptiles().filter { field(it).contains(text.trim(), ignoreCase = true) }
    }
    fun getReptilesSortedByLength(): List<Reptile> =
        getActiveReptiles().sortedBy { it.lengthCm }
    fun getArchivedReptiles(): List<Reptile> =
        reptiles.filter { it.isArchived }
}