# 🦎 Reptile Database App

[![CI](https://github.com/20116244/reptile-service-ca/actions/workflows/build-test-report.yml/badge.svg)](https://github.com/20116244/reptile-service-ca/actions/workflows/build-test-report.yml)

A console app written in **Kotlin** for keeping track of your reptiles: their identity, morphs, health, diet, the terrarium setup each one needs, and the keepers who look after them.

Built as a college project in software engineering.

---

## ✨ Features

- **Add** a reptile with a full care profile
- **List** reptiles: all of them, or filtered by name, species, size, morphs, diet or health
- **Search** reptiles by name, species, morphs, diet or health from its own menu. Keepers can be searched by name from the keeper menu, and each result shows the reptiles they look after. Searches ignore upper/lower case and match part of a word ("clem" finds "Clementine")
- **Update** a reptile: pick which detail to change from a menu that shows the current values, and press 0 when done
- **Delete** a reptile, and **restore** it before you exit the app
- **Archive** reptiles you no longer keep, **unarchive** them, and view them in the archived list
- **Numbered lists:** Update, Delete, Archive, Unarchive and Restore show the reptiles with their numbers before asking which one, and the numbers are the same in every menu
- **Readable display:** each reptile is shown as a short card instead of raw data, with the names of its keepers
- **Keepers:** add, list, update and delete the people who look after your reptiles (name and phone number). When updating, press Enter to keep the current value
- **Reports:** an overview (active and archived reptiles, keepers, reptiles without a keeper), the list of reptiles without a keeper, and how many reptiles each keeper looks after, most first
- **Many-to-many links:** a reptile can have several keepers and a keeper can look after several reptiles. Assign or remove a keeper, and list the keepers of a reptile or the reptiles of a keeper. Deleting a keeper also removes their links, and a deleted reptile's links are removed when you exit (restore it before then to keep its keepers)
- **Safe input:** a wrong date (like `31.2.2026` or `27/09/2026`) asks again instead of crashing, numbers outside their range (friendliness 0–10, humidity 0–100%, no negative age, weight, length or terrarium size) are asked again, a keeper needs a name and a phone number made of digits, and a blank search tells you nothing was entered
- **Save and load** reptiles, keepers and their links to and from JSON files (`reptiles.json`, `keepers.json`, `reptileKeepers.json`). Both confirm when they work, and Load warns you before replacing unsaved changes
- **Safe exit:** data is saved automatically when you quit. If loading failed at startup, the app does **not** save, so your existing file can't be overwritten with an empty list
- **Logging** with [kotlin-logging](https://github.com/oshai/kotlin-logging)

---

## 📋 What gets stored for each reptile

| Field | Example | Type |
|---|---|---|
| Scientific name | *Heterodon nasicus* | Text |
| Nickname | Noodle | Text |
| Subspecies | Western hognose | Text |
| Sex | Female | Text |
| Age | 1 | Number (years) |
| Morphs | Albino, Anaconda | Text |
| Adoption date | 27.9.2026 | Date (day.month.year) |
| Weight | 45 | Grams |
| Length | 30 | Number (cm) |
| Diet | Frozen/thawed mice | Text |
| Health | Healthy | Text |
| Friendliness | 7 | Number (0–10) |
| Terrarium size | 90 | Number (cm) |
| Habitat | Sandy grasslands | Text |
| Hot side temperature | 32 | Number (°C) |
| Cold side temperature | 24 | Number (°C) |
| Humidity | 35 | Number (%) |

Each reptile and each keeper also gets an ID number automatically. The app uses these IDs to link keepers to reptiles.

## 🧑‍🌾 What gets stored for each keeper

| Field | Example | Type |
|---|---|---|
| Name | Melanie | Text |
| Phone | 087 123 4567 | Text |

---

## 🖥️ Main menu

```
 ----------------------------------
 |     Reptile Database App       |
 ----------------------------------
 | MAIN MENU                      |
 |   1) Add a Reptile             |
 |   2) List All Reptiles         |
 |   3) Update a Reptile Info     |
 |   4) Delete a Reptile Info     |
 |   5) Save a Reptile Profile    |
 |   6) Load a Reptile Profile    |
 |   7) Archive a Reptile Profile |
 |   8) Search a Reptile          |
 |   9) Restore a Reptile Profile |
 |  10) Unarchive a Reptile       |
 |  11) Manage Keepers            |
 |  12) Reports                   |
 ----------------------------------
 |   0) Exit                      |
 ----------------------------------
```

### List submenu

```
 1) List all reptiles
 2) List reptiles by name
 3) List reptiles by species
 4) List reptiles by size
 5) List reptiles by morphs
 6) List reptiles by diet
 7) List reptiles by health
 8) List archived reptiles
 0) Back to main menu
```

### Search submenu

```
 1) Name
 2) Species
 3) Morphs
 4) Diet
 5) Health
 0) Back to main menu
```

### Keeper submenu

```
 1) Add a Keeper
 2) List All Keepers
 3) Update a Keeper
 4) Delete a Keeper
 5) Assign Keeper to Reptile
 6) Remove Keeper from Reptile
 7) List Keepers of a Reptile
 8) List Reptiles of a Keeper
 9) Search Keepers by Name
 0) Back to main menu
```

### Reports submenu

```
 1) Overview
 2) Reptiles without a keeper
 3) Reptiles per keeper
 0) Back to main menu
```

### Example output

```
0: Clementine (Heterodon nasicus)
   Species: Western hognose | Sex: Female | Age: 4 years
   Morphs: Albino | Diet: Mice | Health: Healthy
   Size: 80 cm, 450 g | Friendliness: 6/10
   Adopted: 27.9.2026
   Terrarium: 120 cm, Sandy | Hot 30°C / Cool 27°C | Humidity 60%
   Keepers: Melanie, Ann
```

---

## 🚀 Getting started

### Requirements

- JDK 21
- IntelliJ IDEA (recommended). The Gradle wrapper is included, so you don't need to install Gradle

### Run it

```bash
git clone https://github.com/20116244/reptile-service-ca.git
cd reptile-service-ca
```

Open the project in IntelliJ IDEA and run `main()` in `src/main/kotlin/Main.kt`.

Or build the jar and run it from a terminal. The jar includes all its dependencies, so it runs on its own:

```bash
./gradlew build
java -jar build/libs/finalProject-4.0.jar
```

You can also download the ready-made jar from the latest run on the [Actions tab](https://github.com/20116244/reptile-service-ca/actions) (artifact **Jar with Dependencies**).

When it starts, the app looks for `reptiles.json`, `keepers.json` and `reptileKeepers.json` in the working directory and loads them if they're there.

### Run the tests

```bash
./gradlew test      # macOS / Linux
.\gradlew test      # Windows
```

There are 112 unit tests covering the reptile store, the keeper store, the keeper–reptile links and reports, the readable display, and date and number input.

### Other Gradle tasks

| Task | What it does | Output |
|---|---|---|
| `./gradlew test` | Runs the tests, then makes the JaCoCo coverage report | `build/reports/jacoco/test/html/index.html` |
| `./gradlew ktlintCheck` | Checks the code style with ktlint (also part of `build`) | `build/reports/ktlint/` |
| `./gradlew ktlintFormat` | Fixes the code style automatically | |
| `./gradlew dokkaGenerateHtml` | Builds the documentation website from the KDoc comments | `build/dokka/html/index.html` |
| `./gradlew build` | Compiles, checks the style, runs the tests and builds the jar | `build/libs/finalProject-4.0.jar` |

---

## ⚙️ Continuous integration

Every push and pull request to `main` runs the GitHub Actions workflow in `.github/workflows/build-test-report.yml`, using Java 21. It has four jobs, each one starting when the previous one passes:

1. **build**: compiles the app, checks the code style with ktlint and builds the jar
2. **test**: runs all the unit tests and makes the coverage report
3. **documentation**: generates the KDoc documentation website with Dokka
4. **deploy-docs**: publishes the documentation website to GitHub Pages (only on pushes to `main`)

Each job uploads its result, which you can download from the run's page on the [Actions tab](https://github.com/20116244/reptile-service-ca/actions):

- **Jar with Dependencies**: the app, ready to run with `java -jar`
- **Test report**: the results of every test
- **Code Coverage report**: the JaCoCo report, showing which code the tests cover
- **KDoc Documentation Site**: the documentation website (open `index.html`)

📖 The documentation is also online: **https://20116244.github.io/reptile-service-ca/**

---

## 🗂️ Project structure

```
.github/workflows/
└── build-test-report.yml       # CI: build, test, documentation and GitHub Pages jobs
src/
└── main/kotlin/
    ├── Main.kt                  # Entry point, menus, user input
    ├── model/
    │   ├── Reptile.kt           # Reptile data class
    │   ├── Keeper.kt            # Keeper data class
    │   └── ReptileKeeper.kt     # Link between one reptile and one keeper
    ├── service/
    │   ├── ReptileService.kt    # Reptile store logic (add, list, update, archive…)
    │   ├── KeeperService.kt     # Keeper store logic (add, update, delete…)
    │   └── ReptileKeeperService.kt # Links keepers and reptiles
    ├── persistence/
    │   ├── Serializer.kt        # Save/load interface
    │   └── JSONSerializer.kt    # JSON save/load with Jackson
    └── utils/
        ├── UserInput.kt         # Reads input (readNextInt, readNextLine, readNextDate…)
        ├── ValidateInput.kt     # Checks input (number ranges, dates) and the shared date format
        └── NumberUtilities.kt   # Shows numbers without a useless .0
└── test/kotlin/
    ├── model/
    │   └── ReptileTest.kt       # Readable display tests
    ├── service/
    │   ├── ReptileServiceTest.kt # Reptile store tests
    │   ├── KeeperServiceTest.kt # Keeper store tests
    │   ├── ReptileKeeperServiceTest.kt # Keeper–reptile link tests
    │   └── FakeSerializer.kt    # In-memory save/load used by the tests
    └── utils/
        └── ValidateInputTest.kt # Date, number, name and phone input tests
```

---

## 🛠️ Built with

- [Kotlin](https://kotlinlang.org/)
- [kotlin-logging](https://github.com/oshai/kotlin-logging) for logging
- [Jackson](https://github.com/FasterXML/jackson) for JSON storage
- [JUnit 5](https://junit.org/junit5/) for testing
- Gradle (Kotlin DSL)
- [JaCoCo](https://www.jacoco.org/jacoco/) for test coverage reports
- [ktlint](https://pinterest.github.io/ktlint/) for code style checks
- KDoc and [Dokka](https://github.com/Kotlin/dokka) for the documentation website
- [GitHub Actions](https://docs.github.com/en/actions) for continuous integration

---

## 🆕 What's new in V4

- New **Reports** menu (option 12): overview, reptiles without a keeper, and reptiles per keeper
- **Search keepers by name** from the keeper menu, with the reptiles each one looks after
- Keeper input is checked: a keeper needs a name and a phone number made of digits
- Cleaner code: input reading and checking split into separate files, repeated menu code removed, and the old "note" names replaced (`ReptileNote` is now `ReptileService`)
- **KDoc** comments on every class and function, with a **Dokka** documentation website
- **ktlint** code style checks and **JaCoCo** coverage reports
- The jar now includes all its dependencies, so it runs on its own
- **GitHub Actions** builds, tests and documents the app on every push and pull request
- Unit tests went from 90 to 112

## 🆕 What's new in V3

- New **Manage Keepers** menu (option 11): add, list, update and delete keepers
- **Many-to-many relationship:** assign keepers to reptiles, remove them, and list the keepers of a reptile or the reptiles of a keeper
- Reptile cards show the names of their keepers
- Each reptile now has an ID number, so links still work when reptiles are archived or the list changes
- Keepers and links are saved in `keepers.json` and `reptileKeepers.json`
- Unit tests went from 65 to 90

## 🆕 What's new in V2.1

- **Update** shows a menu with each detail and its current value: pick what to change instead of retyping all 18 fields
- **Number range checks:** friendliness 0–10, humidity 0–100%, no negative age, weight, length or terrarium size
- **Save** and **Load** confirm when they work, and Load warns you before replacing unsaved changes
- A failed Load no longer empties the reptile list
- Update no longer asks to archive the reptile: use the Archive / Unarchive options instead
- Unit tests went from 47 to 65

## 🆕 What's new in V2

- New **Search** menu: search by name, species, morphs, diet or health (before, only species)
- Reptiles are shown as a **readable card** instead of raw data
- **Numbered lists** before Update, Delete, Archive, Unarchive and Restore, with the same numbers in every menu
- A **wrong adoption date** no longer crashes the app: it asks again
- **Blank searches** show a message instead of listing every reptile
- Unit tests went from 23 to 47

---

## 🔮 Future improvements

- Feeding log for each reptile, with "days since last meal"
- Weight history to track growth over time

---

## 👩‍💻 Author

**Melanie**: software engineering student

📄 This project was made for educational purposes.
