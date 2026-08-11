package dev.rm20.tiltify.api.models

import dev.rm20.tiltify.models.MoneyAmount
import java.time.Instant

data class CampaignData(
    val id: String,
    val name: String,
    val slug: String,
    val description: String?,
    val status: String?,
    val amountRaised: MoneyAmount,
    val totalAmountRaised: MoneyAmount,
    val originalGoal: MoneyAmount?,
    val causeId: String?,
    val userId: String?,
    val teamEventId: String?,
    val publishedAt: String?,
    val updatedAt: String?
)

data class CampaignMilestone(
    val id: String,
    val name: String,
    val amount: MoneyAmount,
    val reached: Boolean
)