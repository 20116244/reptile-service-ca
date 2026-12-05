package model

/**
 * A person who looks after one or more reptiles.
 *
 * A keeper is linked to reptiles through [ReptileKeeper], so a keeper can look after
 * several reptiles and a reptile can have several keepers.
 *
 * @property id The unique ID of the keeper, given automatically when the keeper is added.
 * @property name The keeper's name.
 * @property phone The keeper's phone number, made of digits and spaces.
 * @constructor Creates a keeper with the given [id], [name] and [phone].
 */
data class Keeper(
    var id: Int = 0,
    var name: String = "",
    var phone: String = "",
) {
    /**
     * Builds a short readable version of the keeper for the menus.
     *
     * @return The keeper's name followed by their phone number in brackets.
     */
    fun display(): String = "$name ($phone)"
}
