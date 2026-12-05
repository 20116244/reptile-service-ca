package persistence

import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.kotlinModule
import java.io.File

class JSONSerializer<T>(private val file: File, private val type: Class<T>) : Serializer<T> {
    private val mapper = JsonMapper.builder()
        .addModule(kotlinModule())
        .build()

    override fun write(items: List<T>) {
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, items)
    }

    override fun read(): List<T> {
        val listType = mapper.typeFactory.constructCollectionType(List::class.java, type)
        return mapper.readValue(file, listType)
    }
}
