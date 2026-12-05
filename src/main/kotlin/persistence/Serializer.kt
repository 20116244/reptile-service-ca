package persistence

interface Serializer<T> {
    fun write(items: List<T>)
    fun read(): List<T>
}
