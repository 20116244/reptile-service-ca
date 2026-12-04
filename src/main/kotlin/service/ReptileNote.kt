package service

import model.Reptile
import persistance.Serializer

class ReptileNote(private val serializer: Serializer) {
    private val reptiles = ArrayList<Reptile>()
    private val deletedReptiles = ArrayList<Reptile>()

    fun load() {
        reptiles.clear()
        reptiles.addAll(serializer.read())
    }

    fun store() {
        serializer.write(reptiles)
    }
    fun addReptile(reptile: Reptile): Boolean =
        reptiles.add(reptile)

    fun updateReptile(index: Int, updated: Reptile): Boolean {
        val realIndex = activeToRealIndex(index) ?: return false
        reptiles[realIndex] = updated
        return true
    }
    fun deleteReptile(index: Int): Boolean {
        val realIndex = activeToRealIndex(index) ?: return false
        deletedReptiles.add(reptiles.removeAt(realIndex))
        return true
    }
    private fun activeToRealIndex(index: Int): Int? {
        val active = getActiveReptiles()
        if (index !in active.indices) return null
        return reptiles.indexOfFirst { it === active[index] }
    }
    fun getDeletedReptiles(): List<Reptile> = deletedReptiles
    fun restoreReptile(index: Int): Boolean {
        if (index !in deletedReptiles.indices) return false
        reptiles.add(deletedReptiles.removeAt(index))
        return true
    }
    fun getActiveReptiles(): List<Reptile> =
        reptiles.filter { !it.isArchived }
    fun archiveReptile(index: Int): Boolean {
        val active = getActiveReptiles()
        if (index !in active.indices) return false
        active[index].isArchived = true
        return true
    }
    fun unarchiveReptile(index: Int): Boolean {
        val archived = getArchivedReptiles()
        if (index !in archived.indices) return false
        archived[index].isArchived = false
        return true
    }
    fun searchReptilesBySpecies(species: String): List<Reptile> =
        getActiveReptiles().filter { it.species.contains(species, ignoreCase = true) }
    fun searchReptilesByName(searchName: String): List<Reptile> =
        getActiveReptiles().filter { it.name.contains(searchName, ignoreCase = true) }
    fun searchReptilesByMorphs(morphs: String): List<Reptile> =
        getActiveReptiles().filter { it.morphs.contains(morphs, ignoreCase = true) }
    fun searchReptilesByDiet(diet: String): List<Reptile> =
        getActiveReptiles().filter { it.diet.contains(diet, ignoreCase = true) }
    fun searchReptilesByHealth(health: String): List<Reptile> =
        getActiveReptiles().filter { it.health.contains(health, ignoreCase = true) }
    fun getReptilesSortedByLength(): List<Reptile> =
        getActiveReptiles().sortedBy { it.lengthCm }
    fun getArchivedReptiles(): List<Reptile> =
        reptiles.filter { it.isArchived }
}