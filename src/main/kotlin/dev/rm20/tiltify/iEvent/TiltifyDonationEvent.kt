package dev.rm20.tiltify.iEvent

import com.hypixel.hytale.event.IEvent
import dev.rm20.tiltify.models.*

data class TiltifyDonationEvent(
    val id: String = "",
    val donor: DonorInfo = DonorInfo(),
    val amount: DonationAmount = DonationAmount(),
    val context: CampaignContext = CampaignContext(),
    val reward: RewardInfo = RewardInfo(),
    val poll: PollInfo = PollInfo(),
    val createdAt: String? = null,
    val completedAt: String? = null,
    val legacyId: Long = 0L,
    val sustained: Boolean = false,
    val meta: EventMeta = EventMeta()
) : IEvent<Void> {
    val donorName: String get() = donor.name
    val donorEmail: String? get() = donor.email
    val donorComment: String get() = donor.comment
    val hytaleUuid: String? get() = donor.hytaleUuid
    val Username: String? get() = donor.hytaleUsername
    val totalAmount: Double get() = amount.value
    val currency: String get() = amount.currency

    fun meetsThreshold(threshold: Double): Boolean = amount.value >= threshold
    fun hasRewards(): Boolean = reward.claims.isNotEmpty() || !reward.rewardId.isNullOrEmpty()
    fun hasPollOption(): Boolean = !poll.pollId.isNullOrEmpty()
}