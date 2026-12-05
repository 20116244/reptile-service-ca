package persistence

/**
 * Saves and loads a list of items, so the data is kept between runs of the app.
 *
 * @param T The type of item to save and load.
 */
interface Serializer<T> {
    /**
     * Saves the given [items], replacing what was saved before.
     *
     * @param items The items to save.
     */
    fun write(items: List<T>)

    /**
     * Loads the saved items.
     *
     * @return The list of items that were saved.
     */
    fun read(): List<T>
}
