package dev.rm20.tiltify.models


/**
 * Event meta
 * Data class — a value holder; `equals`, `hashCode`, `toString` and `copy` are generated.
 *
 * @constructor Creates a new EventMeta
 * @property metaId the meta id
 * @property eventType the event type
 * @property attemptedAt the attempted at
 * @property generatedAt the generated at
 * @property subscriptionSourceId the subscription source id
 * @property subscriptionSourceType the subscription source type
 */
data class EventMeta(
    val metaId: String? = null,
    val eventType: String? = null,
    val attemptedAt: String? = null,
    val generatedAt: String? = null,
    val subscriptionSourceId: String? = null,
    val subscriptionSourceType: String? = null
)

/**
 * Donor info
 * Data class — a value holder; `equals`, `hashCode`, `toString` and `copy` are generated.
 *
 * @constructor Creates a new DonorInfo
 * @property name
 * @property email
 * @property comment
 * @property hytaleUuid the hytale uuid
 * @property hytaleUsername the hytale username
 */
data class DonorInfo(
    val name: String = "",
    val email: String? = null,
    val comment: String = "",
    val hytaleUuid: String? = null,
    val hytaleUsername: String? = null
)

/**
 * Donation amount
 * Data class — a value holder; `equals`, `hashCode`, `toString` and `copy` are generated.
 *
 * @constructor Creates a new DonationAmount
 * @property value
 * @property currency
 */
data class DonationAmount(
    val value: Double = 0.0,
    val currency: String = "USD"
)

/**
 * Campaign context
 * Data class — a value holder; `equals`, `hashCode`, `toString` and `copy` are generated.
 *
 * @constructor Creates a new CampaignContext
 * @property campaignId the campaign id
 * @property causeId the cause id
 * @property fundraisingEventId the fundraising event id
 * @property teamEventId the team event id
 * @property targetId the target id
 * @property facts
 */
data class CampaignContext(
    val campaignId: String? = null,
    val causeId: String? = null,
    val fundraisingEventId: String? = null,
    val teamEventId: String? = null,
    val targetId: String? = null,
    val facts: List<FactInfo> = emptyList()
)

/**
 * Fact info
 * Data class — a value holder; `equals`, `hashCode`, `toString` and `copy` are generated.
 *
 * @constructor Creates a new FactInfo
 * @property id
 * @property name
 * @property usageType the usage type
 */
data class FactInfo(
    val id: String = "",
    val name: String = "",
    val usageType: String = ""
)

/**
 * Reward info
 * Data class — a value holder; `equals`, `hashCode`, `toString` and `copy` are generated.
 *
 * @constructor Creates a new RewardInfo
 * @property rewardId the reward id
 * @property rewardCustomQuestion the reward custom question
 * @property claims list of rewards
 * @property claimed has claimed reward
 */
data class RewardInfo(
    val rewardId: String? = null,
    val rewardCustomQuestion: String? = null,
    val claims: List<RewardClaim> = emptyList(),
    val claimed: Boolean = false
)

/**
 * Reward claim
 * Data class — a value holder; `equals`, `hashCode`, `toString` and `copy` are generated.
 *
 * @constructor Creates a new RewardClaim
 * @property id
 * @property rewardId the reward id
 * @property quantity
 * @property customQuestion the custom question
 * @property claimed has claimed reward
 */
data class RewardClaim(
    val id: String = "",
    val rewardId: String? = null,
    val quantity: Int = 1,
    val customQuestion: String? = null,
    val claimed: Boolean = false
)

/**
 * Poll info
 * Data class — a value holder; `equals`, `hashCode`, `toString` and `copy` are generated.
 *
 * @constructor Creates a new PollInfo
 * @property pollId the poll id
 * @property pollOptionId the poll option id
 */
data class PollInfo(
    val pollId: String? = null,
    val pollOptionId: String? = null
)
