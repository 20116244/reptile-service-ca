import io.github.oshai.kotlinlogging.KotlinLogging
import model.Keeper
import model.Reptile
import model.ReptileKeeper
import persistence.JSONSerializer
import service.KeeperService
import service.ReptileKeeperService
import service.ReptileService
import utils.dateFormat
import utils.formatNumber
import utils.isValidName
import utils.isValidPhone
import utils.readNextBoolean
import utils.readNextDate
import utils.readNextDouble
import utils.readNextInt
import utils.readNextLine
import utils.readValidLine
import java.io.File

private val reptilesFile = File("reptiles.json")
private val keepersFile = File("keepers.json")
private val reptileKeepersFile = File("reptileKeepers.json")
private val reptileService = ReptileService(JSONSerializer(reptilesFile, Reptile::class.java))
private val reptileKeeperService = ReptileKeeperService(JSONSerializer(reptileKeepersFile, ReptileKeeper::class.java))
private val keeperService = KeeperService(JSONSerializer(keepersFile, Keeper::class.java), reptileKeeperService)
private var loadFailed = false
private val logger = KotlinLogging.logger {}

fun main() {
    logger.info { " Reptile Database Starting " }
    if (reptilesFile.exists() || keepersFile.exists()) {
        loadFailed = !loadAll()
    }
    runMenu()
    logger.info { " Reptile Database Exiting " }
}

fun mainMenu(): Int {
    print(
        """
         > ----------------------------------
         > |     Reptile Database App       |
         > ----------------------------------
         > | MAIN MENU                      |
         > |   1) Add a Reptile             |
         > |   2) List All Reptiles         |
         > |   3) Update a Reptile Info     |
         > |   4) Delete a Reptile Info     |
         > |   5) Save a Reptile Profile    |
         > |   6) Load a Reptile Profile    |
         > |   7) Archive a Reptile Profile |
         > |   8) Search a Reptile          |
         > |   9) Restore a Reptile Profile |
         > |  10) Unarchive a Reptile       |
         > |  11) Manage Keepers            |
         > |  12) Reports                   |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

fun runMenu() {
    var input: Int
    do {
        input = mainMenu()
        when (input) {
            1 -> addReptile()
            2 -> listMenu()
            3 -> updateReptileProfile()
            4 -> deleteReptileProfile()
            5 -> saveAll()
            6 -> loadFromMenu()
            7 -> archiveReptileInfo()
            8 -> searchReptiles()
            9 -> restoreReptileProfile()
            10 -> unarchiveReptileInfo()
            11 -> runKeeperMenu()
            12 -> reportsMenu()
            0 -> {
                if (loadFailed) {
                    println("Reptiles were not loaded, so they were not saved (to protect your file)")
                } else {
                    removeLinksOfDeletedReptiles()
                    saveAll()
                }
                logger.info { "Exiting App" }
            }
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun restoreReptileProfile() {
    val index =
        chooseIndex(
            reptileService.getDeletedReptiles(),
            "No deleted reptiles to restore",
            "Enter the index of the reptile to restore: ",
            ::printNumberedReptiles,
        ) ?: return
    reptileService.restoreReptile(index)
    println("Restored")
}

fun searchReptiles() {
    print(
        """
         > ----------------------------------
         > |   Search Reptiles By...        |
         > ----------------------------------
         > |   1) Name                      |
         > |   2) Species                   |
         > |   3) Morphs                    |
         > |   4) Diet                      |
         > |   5) Health                    |
         > ----------------------------------
         > |   0) Back to main menu         |
         > ----------------------------------
         > """.trimMargin(">"),
    )

    when (readNextInt("==>> ")) {
        1 -> searchByName()
        2 -> searchBySpecies()
        3 -> searchByMorphs()
        4 -> searchByDiet()
        5 -> searchByHealth()
        0 -> return
        else -> println("Invalid Option")
    }
}

fun <T> runSearch(
    prompt: String,
    label: String,
    itemName: String,
    search: (String) -> List<T>,
    printItems: (List<T>) -> Unit,
) {
    val text = readNextLine(prompt)
    if (text.isBlank()) {
        println("No $label entered")
        return
    }
    printListOrMessage(search(text), "No $itemName found with the $label \"${text.trim()}\"", printItems)
}

fun searchBySpecies() =
    runSearch("Enter species to search: ", "species", "reptiles", reptileService::searchReptilesBySpecies, ::printReptiles)

fun printReptiles(
    reptiles: List<Reptile>,
    numbered: Boolean = false,
) {
    reptiles.forEachIndexed { index, reptile ->
        val prefix = if (numbered) "$index: " else ""
        println(prefix + reptile.display())
        val keeperNames = keepersOf(reptile).joinToString(", ") { it.name }
        if (keeperNames.isNotEmpty()) println("   Keepers: $keeperNames")
        println()
    }
}

fun printNumberedReptiles(reptiles: List<Reptile>) = printReptiles(reptiles, numbered = true)

fun printNumberedKeepers(keepers: List<Keeper>) = keepers.forEachIndexed { index, keeper -> println("$index: ${keeper.display()}") }

fun <T> printListOrMessage(
    items: List<T>,
    emptyMessage: String,
    printItems: (List<T>) -> Unit,
) {
    if (items.isEmpty()) {
        println(emptyMessage)
    } else {
        printItems(items)
    }
}

fun <T> chooseIndex(
    items: List<T>,
    emptyMessage: String,
    prompt: String,
    printItems: (List<T>) -> Unit,
): Int? {
    if (items.isEmpty()) {
        println(emptyMessage)
        return null
    }
    printItems(items)
    val index = readNextInt(prompt)
    if (index !in items.indices) {
        println("Not found")
        return null
    }
    return index
}

fun chooseActiveReptileIndex(prompt: String): Int? =
    chooseIndex(reptileService.getActiveReptiles(), "No active reptiles", prompt, ::printNumberedReptiles)

fun chooseReptile(prompt: String): Reptile? {
    val index = chooseActiveReptileIndex(prompt) ?: return null
    return reptileService.getActiveReptiles()[index]
}

fun chooseKeeper(prompt: String): Keeper? {
    val keepers = keeperService.getKeepers()
    val index = chooseIndex(keepers, "No keepers", prompt, ::printNumberedKeepers) ?: return null
    return keepers[index]
}

fun archiveReptileInfo() {
    val index = chooseActiveReptileIndex("Enter the index of the reptile to archive: ") ?: return
    reptileService.archiveReptile(index)
    println("Archived")
}

fun unarchiveReptileInfo() {
    val index =
        chooseIndex(
            reptileService.getArchivedReptiles(),
            "No archived reptiles",
            "Enter the index of the reptile to unarchive: ",
            ::printNumberedReptiles,
        ) ?: return
    reptileService.unarchiveReptile(index)
    println("Unarchived")
}

fun loadFromMenu() {
    if (hasUnsavedChanges() &&
        !readNextBoolean("You have unsaved changes. Load anyway and lose them? (y/n): ")
    ) {
        println("Load cancelled")
        return
    }
    if (loadAll()) {
        loadFailed = false
    }
}

fun loadAll(): Boolean {
    if (!reptilesFile.exists() && !keepersFile.exists()) {
        println("No saved files found")
        return false
    }
    try {
        if (reptilesFile.exists()) reptileService.load()
        if (keepersFile.exists()) keeperService.load()
        if (reptileKeepersFile.exists()) reptileKeeperService.load()
        val count = reptileService.getAllReptiles().size
        println("Loaded $count reptile(s) and ${keeperService.getKeepers().size} keeper(s)")
        return true
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
        return false
    }
}

fun saveAll() {
    try {
        reptileService.store()
        keeperService.store()
        reptileKeeperService.store()
        println("Saved")
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

fun deleteReptileProfile() {
    val index = chooseActiveReptileIndex("Enter the index of the reptile to delete: ") ?: return
    reptileService.deleteReptile(index)
    println("Deleted")
}

fun updateMenu(reptile: Reptile): Int {
    print(
        """
         > ----------------------------------
         > |  Update ${reptile.name}
         > ----------------------------------
         > |   1) Nickname: ${reptile.name}
         > |   2) Scientific name: ${reptile.scientificName}
         > |   3) Species: ${reptile.species}
         > |   4) Sex: ${reptile.sex}
         > |   5) Age: ${reptile.age}
         > |   6) Morphs: ${reptile.morphs}
         > |   7) Adoption date: ${reptile.adoptionDate.format(dateFormat)}
         > |   8) Weight (g): ${reptile.weightGrams}
         > |   9) Length (cm): ${reptile.lengthCm}
         > |  10) Diet: ${reptile.diet}
         > |  11) Health: ${reptile.health}
         > |  12) Friendliness (0-10): ${reptile.friendliness}
         > |  13) Terrarium size (cm): ${reptile.terrariumSizeCm}
         > |  14) Habitat: ${reptile.habitat}
         > |  15) Hot side temperature (°C): ${reptile.hotSideTempC}
         > |  16) Cool side temperature (°C): ${reptile.coolSideTempC}
         > |  17) Humidity (%): ${reptile.humidityPercent}
         > ----------------------------------
         > |   0) Done
         > ----------------------------------
         > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

fun updateReptileProfile() {
    val index = chooseActiveReptileIndex("Index of the reptile to update: ") ?: return
    val original = reptileService.getActiveReptiles()[index]
    var current: Reptile = original
    do {
        val choice = updateMenu(current)
        current =
            when (choice) {
                1 -> current.copy(name = readNextLine("New Nickname: "))
                2 -> current.copy(scientificName = readNextLine("New Scientific Name: "))
                3 -> current.copy(species = readNextLine("New Species: "))
                4 -> current.copy(sex = readNextLine("New Sex (Male/Female/Unknown): "))
                5 -> current.copy(age = readNextInt("New Age (Years): ", min = 0))
                6 -> current.copy(morphs = readNextLine("New Morphs: "))
                7 -> current.copy(adoptionDate = readNextDate("New Adoption date (day.month.year): "))
                8 -> current.copy(weightGrams = readNextDouble("New Weight (Grams): ", min = 0.0))
                9 -> current.copy(lengthCm = readNextDouble("New Length (Cm): ", min = 0.0))
                10 -> current.copy(diet = readNextLine("New Diet: "))
                11 -> current.copy(health = readNextLine("New Health: "))
                12 -> current.copy(friendliness = readNextInt("New Friendliness (0-10): ", min = 0, max = 10))
                13 -> current.copy(terrariumSizeCm = readNextInt("New Terrarium size (Cm): ", min = 0))
                14 -> current.copy(habitat = readNextLine("New Habitat: "))
                15 -> current.copy(hotSideTempC = readNextDouble("New Hot side temperature (°C): "))
                16 -> current.copy(coolSideTempC = readNextDouble("New Cool side temperature (°C): "))
                17 -> current.copy(humidityPercent = readNextDouble("New Humidity (%): ", min = 0.0, max = 100.0))
                0 -> current
                else -> {
                    println("Invalid Option")
                    current
                }
            }
    } while (choice != 0)

    if (current == original) {
        println("No changes made")
    } else if (reptileService.updateReptile(index, current)) {
        println("Updated")
    } else {
        println("Not found")
    }
}

fun addReptile() {
    val scientificName = readNextLine("Scientific name: ")
    val name = readNextLine("Nickname: ")
    val species = readNextLine("Sub Species: ")
    val sex = readNextLine("Sex (Male/Female/Unknown): ")
    val age = readNextInt("Age (Years): ", min = 0)
    val morphs = readNextLine("Morphs: ")
    val adoptionDate = readNextDate("Adoption date (day.month.year): ")
    val weightGrams = readNextDouble("Weight (Grams): ", min = 0.0)
    val lengthCm = readNextDouble("Length (Cm): ", min = 0.0)
    val diet = readNextLine("Diet: ")
    val health = readNextLine("Health:")
    val friendliness = readNextInt("How friendly it is ? (0-10) ", min = 0, max = 10)
    val terrariumSizeCm = readNextInt("Terrarium size (cm): ", min = 0)
    val habitat = readNextLine("Habitat: ")
    val hotSideTempC = readNextDouble("Temperature in Hot side: ")
    val coolSideTempC = readNextDouble("Temperature in Cold side: ")
    val humidityPercent = readNextDouble("Humidity lvl (0-100%): ", min = 0.0, max = 100.0)

    reptileService.addReptile(
        Reptile(
            scientificName = scientificName,
            name = name,
            species = species,
            sex = sex,
            age = age,
            morphs = morphs,
            adoptionDate = adoptionDate,
            weightGrams = weightGrams,
            lengthCm = lengthCm,
            diet = diet,
            health = health,
            friendliness = friendliness,
            terrariumSizeCm = terrariumSizeCm,
            habitat = habitat,
            hotSideTempC = hotSideTempC,
            coolSideTempC = coolSideTempC,
            humidityPercent = humidityPercent,
        ),
    )
    println("Reptile added.")
}

fun listMenu() {
    print(
        """
         > ----------------------------------
         > |        LIST MENU               |
         > ----------------------------------
         > |   1) List all reptiles         |
         > |   2) List reptiles by name     |
         > |   3) List reptiles by species  |
         > |   4) List reptiles by size     |
         > |   5) List reptiles by morphs   |
         > |   6) List reptiles by diet     |
         > |   7) List reptiles by health   |
         > |   8) List archived reptiles    |
         > ----------------------------------
         > |   0) Back to main menu         |
         > ----------------------------------
         > """.trimMargin(">"),
    )

    when (readNextInt("==>> ")) {
        1 -> listActiveReptiles()
        2 -> searchByName()
        3 -> searchBySpecies()
        4 -> listBySize()
        5 -> searchByMorphs()
        6 -> searchByDiet()
        7 -> searchByHealth()
        8 -> listArchivedReptiles()
        0 -> return
        else -> println("Invalid Option")
    }
}

fun searchByName() =
    runSearch("Enter the reptile's name to search: ", "name", "reptiles", reptileService::searchReptilesByName, ::printReptiles)

fun listActiveReptiles() = printListOrMessage(reptileService.getActiveReptiles(), "No active reptiles", ::printReptiles)

fun listBySize() =
    printListOrMessage(reptileService.getReptilesSortedByLength(), "No active reptiles") { reptiles ->
        reptiles.forEach { println("${formatNumber(it.lengthCm)} cm - ${it.name}") }
    }

fun searchByMorphs() = runSearch("Enter morph to search: ", "morph", "reptiles", reptileService::searchReptilesByMorphs, ::printReptiles)

fun searchByDiet() = runSearch("Enter diet to search: ", "diet", "reptiles", reptileService::searchReptilesByDiet, ::printReptiles)

fun searchByHealth() =
    runSearch("Enter health status to search: ", "health", "reptiles", reptileService::searchReptilesByHealth, ::printReptiles)

fun listArchivedReptiles() = printListOrMessage(reptileService.getArchivedReptiles(), "No archived reptiles", ::printReptiles)

fun removeLinksOfDeletedReptiles() {
    val reptileIds = reptileService.getAllReptiles().map { it.id }
    reptileKeeperService.removeLinksForReptilesNotIn(reptileIds)
}

fun hasUnsavedChanges(): Boolean =
    reptileService.hasUnsavedChanges || keeperService.hasUnsavedChanges || reptileKeeperService.hasUnsavedChanges

fun keepersOf(reptile: Reptile): List<Keeper> =
    reptileKeeperService.getKeeperIdsForReptile(reptile.id).mapNotNull { keeperService.findKeeperById(it) }

fun keeperMenu(): Int {
    print(
        """
         > ----------------------------------
         > |        KEEPER MENU             |
         > ----------------------------------
         > |   1) Add a Keeper              |
         > |   2) List All Keepers          |
         > |   3) Update a Keeper           |
         > |   4) Delete a Keeper           |
         > |   5) Assign Keeper to Reptile  |
         > |   6) Remove Keeper from Reptile|
         > |   7) List Keepers of a Reptile |
         > |   8) List Reptiles of a Keeper |
         > |   9) Search Keepers by Name    |
         > ----------------------------------
         > |   0) Back to main menu         |
         > ----------------------------------
         > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

fun runKeeperMenu() {
    var input: Int
    do {
        input = keeperMenu()
        when (input) {
            1 -> addKeeper()
            2 -> listKeepers()
            3 -> updateKeeper()
            4 -> deleteKeeper()
            5 -> assignKeeperToReptile()
            6 -> removeKeeperFromReptile()
            7 -> listKeepersOfReptile()
            8 -> listReptilesOfKeeper()
            9 -> searchKeepers()
            0 -> return
            else -> println("Invalid Option")
        }
    } while (true)
}

fun addKeeper() {
    val name = readValidLine("Keeper name: ", "Name can't be blank.", ::isValidName)
    val phone = readValidLine("Phone: ", "Please enter a phone number using digits (spaces allowed).", ::isValidPhone)
    keeperService.addKeeper(Keeper(name = name, phone = phone))
    println("Keeper added.")
}

fun listKeepers() = printListOrMessage(keeperService.getKeepers(), "No keepers", ::printNumberedKeepers)

fun updateKeeper() {
    val keeper = chooseKeeper("Enter the index of the keeper to update: ") ?: return
    val name = readNextLine("New name (Enter to keep ${keeper.name}): ").trim().ifBlank { keeper.name }
    val phone =
        readValidLine(
            "New phone (Enter to keep ${keeper.phone}): ",
            "Please enter a phone number using digits (spaces allowed), or press Enter to keep it.",
        ) { it.isBlank() || isValidPhone(it) }.ifBlank { keeper.phone }
    if (name == keeper.name && phone == keeper.phone) {
        println("No changes made")
        return
    }
    keeperService.updateKeeper(keeper.id, Keeper(name = name, phone = phone))
    println("Updated")
}

fun deleteKeeper() {
    val keeper = chooseKeeper("Enter the index of the keeper to delete: ") ?: return
    keeperService.deleteKeeper(keeper.id)
    println("Deleted")
}

fun assignKeeperToReptile() {
    val reptile = chooseReptile("Enter the index of the reptile: ") ?: return
    val keeper = chooseKeeper("Enter the index of the keeper to assign: ") ?: return
    if (reptileKeeperService.linkKeeperToReptile(reptile.id, keeper.id)) {
        println("${keeper.name} now looks after ${reptile.name}")
    } else {
        println("${keeper.name} already looks after ${reptile.name}")
    }
}

fun removeKeeperFromReptile() {
    val reptile = chooseReptile("Enter the index of the reptile: ") ?: return
    val keepers = keepersOf(reptile)
    val index =
        chooseIndex(
            keepers,
            "${reptile.name} has no keepers",
            "Enter the index of the keeper to remove: ",
            ::printNumberedKeepers,
        ) ?: return
    val keeper = keepers[index]
    reptileKeeperService.unlinkKeeperFromReptile(reptile.id, keeper.id)
    println("${keeper.name} no longer looks after ${reptile.name}")
}

fun listKeepersOfReptile() {
    val reptile = chooseReptile("Enter the index of the reptile: ") ?: return
    printListOrMessage(keepersOf(reptile), "${reptile.name} has no keepers") { keepers ->
        println("Keepers of ${reptile.name}:")
        keepers.forEach { println("   ${it.display()}") }
    }
}

fun reptilesOf(keeper: Keeper): List<Reptile> =
    reptileKeeperService.getReptileIdsForKeeper(keeper.id).mapNotNull { reptileService.findReptileById(it) }

fun listReptilesOfKeeper() {
    val keeper = chooseKeeper("Enter the index of the keeper: ") ?: return
    val reptiles = reptilesOf(keeper)
    printListOrMessage(reptiles, "${keeper.name} doesn't look after any reptiles") {
        println("Reptiles looked after by ${keeper.name}:")
        printReptiles(it)
    }
}

fun printKeepersWithReptiles(keepers: List<Keeper>) {
    keepers.forEach { keeper ->
        println(keeper.display())
        val reptileNames = reptilesOf(keeper).joinToString(", ") { it.name }
        if (reptileNames.isNotEmpty()) println("   Looks after: $reptileNames")
    }
}

fun searchKeepers() =
    runSearch("Enter the keeper's name to search: ", "name", "keepers", keeperService::searchKeepersByName, ::printKeepersWithReptiles)

fun reportsMenu() {
    print(
        """
         > ----------------------------------
         > |        REPORTS MENU            |
         > ----------------------------------
         > |   1) Overview                  |
         > |   2) Reptiles without a keeper |
         > |   3) Reptiles per keeper       |
         > ----------------------------------
         > |   0) Back to main menu         |
         > ----------------------------------
         > """.trimMargin(">"),
    )

    when (readNextInt("==>> ")) {
        1 -> overviewReport()
        2 -> reptilesWithoutKeeperReport()
        3 -> reptilesPerKeeperReport()
        0 -> return
        else -> println("Invalid Option")
    }
}

fun overviewReport() {
    val active = reptileService.getActiveReptiles()
    println("Active reptiles: ${active.size}")
    println("Archived reptiles: ${reptileService.getArchivedReptiles().size}")
    println("Keepers: ${keeperService.getKeepers().size}")
    println("Reptiles without a keeper: ${reptileKeeperService.getReptilesWithoutKeeper(active).size}")
}

fun reptilesWithoutKeeperReport() {
    val active = reptileService.getActiveReptiles()
    val emptyMessage = if (active.isEmpty()) "No active reptiles" else "Every reptile has a keeper"
    printListOrMessage(reptileKeeperService.getReptilesWithoutKeeper(active), emptyMessage) { reptiles ->
        println("Reptiles without a keeper:")
        reptiles.forEach { println("   ${it.name} (${it.scientificName})") }
    }
}

fun reptilesPerKeeperReport() {
    val counts = reptileKeeperService.countReptilesPerKeeper(keeperService.getKeepers(), reptileService.getActiveReptiles())
    printListOrMessage(counts, "No keepers") { rows ->
        rows.forEach { (keeper, count) ->
            val word = if (count == 1) "reptile" else "reptiles"
            println("${keeper.display()}: $count $word")
        }
    }
}
