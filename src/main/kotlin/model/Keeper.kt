package model

data class Keeper(
    var id: Int = 0,
    var name: String = "",
    var phone: String = ""
) {
    fun display(): String = "$name ($phone)"
}
