package model

/**
 * A link between one [Reptile] and one [Keeper].
 *
 * This class makes the many-to-many relationship possible: each link stores
 * only the two IDs it connects.
 *
 * @property reptileId The ID of the linked reptile.
 * @property keeperId The ID of the linked keeper.
 * @constructor Creates a link between the reptile with [reptileId] and the keeper with [keeperId].
 */
data class ReptileKeeper(
    var reptileId: Int = 0,
    var keeperId: Int = 0,
)
