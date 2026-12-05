package persistence

import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.kotlinModule
import java.io.File

/**
 * A [Serializer] that saves and loads items as JSON in a file, using Jackson.
 *
 * @param T The type of item to save and load.
 * @property file The JSON file to read from and write to, for example `reptiles.json`.
 * @property type The class of the items, used by Jackson to rebuild them when loading.
 * @constructor Creates a JSON serializer for the given [file] and item [type].
 */
class JSONSerializer<T>(
    private val file: File,
    private val type: Class<T>,
) : Serializer<T> {
    private val mapper =
        JsonMapper
            .builder()
            .addModule(kotlinModule())
            .build()

    /**
     * Writes the [items] to the file as nicely formatted JSON.
     *
     * @param items The items to save.
     */
    override fun write(items: List<T>) {
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, items)
    }

    /**
     * Reads the items back from the JSON file.
     *
     * @return The list of items stored in the file.
     */
    override fun read(): List<T> {
        val listType = mapper.typeFactory.constructCollectionType(List::class.java, type)
        return mapper.readValue(file, listType)
    }
}
