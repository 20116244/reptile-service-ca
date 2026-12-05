package service

import persistence.Serializer

class FakeSerializer<T> : Serializer<T> {
    var saved: List<T> = emptyList()

    override fun write(items: List<T>) {
        saved = items.toList()
    }

    override fun read(): List<T> = saved
}
