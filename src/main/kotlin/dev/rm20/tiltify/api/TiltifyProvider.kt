package dev.rm20.tiltify.api

import dev.rm20.tiltify.database.DonationData
import dev.rm20.tiltify.database.DonorProfile
import dev.rm20.tiltify.database.TiltifyDonationsDatabase
import java.util.UUID

class TiltifyProvider(private val database: TiltifyDonationsDatabase) : TiltifyAPI {

    override fun getDonorProfile(emailOrName: String): DonorProfile? {
        return database.getDonorProfileByEmail(emailOrName)
    }

    override fun getDonorProfileByUuid(uuid: UUID): DonorProfile? {
        return database.getDonorProfileByUuid(uuid)
    }

    override fun getTotalDonatedByUuid(uuid: UUID): Double {
        return getDonorProfileByUuid(uuid)?.totalDonated ?: 0.0
    }

    override fun getDonationsByUuid(uuid: UUID): List<DonationData> {
        return getDonorProfileByUuid(uuid)?.donations ?: emptyList()
    }

    override fun hasPlayerPurchasedReward(uuid: UUID, rewardId: String): Boolean {
        val profile = getDonorProfileByUuid(uuid) ?: return false
        return profile.donations.any { donation ->
            donation.reward?.rewardId == rewardId ||
                    donation.reward?.claims?.any { claim -> claim.rewardId == rewardId } == true
        }
    }
}