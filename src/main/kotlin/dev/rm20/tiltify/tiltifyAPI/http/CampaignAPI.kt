package dev.rm20.tiltify.tiltifyAPI.http

import dev.rm20.tiltify.api.models.CampaignData
import dev.rm20.tiltify.api.models.CampaignMilestone
import dev.rm20.tiltify.models.MoneyAmount
import org.json.JSONObject
import java.util.concurrent.CompletableFuture

class CampaignAPI(private val client: TiltifyHttpClient) {

    fun getCampaign(campaignId: String): CompletableFuture<CampaignData> {
        return client.get("/campaigns/$campaignId").thenApply { json ->
            val data = json.getJSONObject("data")
            parseCampaignData(data)
        }
    }

    fun getCampaignMilestones(campaignId: String): CompletableFuture<List<CampaignMilestone>> {
        return client.get("/campaigns/$campaignId/milestones").thenApply { json ->
            val dataArray = json.optJSONArray("data") ?: return@thenApply emptyList()
            val list = mutableListOf<CampaignMilestone>()
            for (i in 0 until dataArray.length()) {
                val item = dataArray.getJSONObject(i)
                val amountObj = item.optJSONObject("amount")
                list.add(
                    CampaignMilestone(
                        id = item.optString("id"),
                        name = item.optString("name"),
                        amount = MoneyAmount(
                            value = amountObj?.optString("value")?.toDoubleOrNull() ?: 0.0,
                            currency = amountObj?.optString("currency") ?: "USD"
                        ),
                        reached = item.optBoolean("reached", false)
                    )
                )
            }
            list
        }
    }

    private fun parseCampaignData(data: JSONObject): CampaignData {
        val amountRaisedObj = data.optJSONObject("amount_raised")
        val totalAmountRaisedObj = data.optJSONObject("total_amount_raised")
        val goalObj = data.optJSONObject("goal")

        return CampaignData(
            id = data.getString("id"),
            name = data.optString("name", ""),
            slug = data.optString("slug", ""),
            description = data.optString("description"),
            status = data.optString("status"),
            amountRaised = MoneyAmount(
                value = amountRaisedObj?.optString("value")?.toDoubleOrNull() ?: 0.0,
                currency = amountRaisedObj?.optString("currency") ?: "USD"
            ),
            totalAmountRaised = MoneyAmount(
                value = totalAmountRaisedObj?.optString("value")?.toDoubleOrNull() ?: 0.0,
                currency = totalAmountRaisedObj?.optString("currency") ?: "USD"
            ),
            originalGoal = goalObj?.let {
                MoneyAmount(
                    value = it.optString("value")?.toDoubleOrNull() ?: 0.0,
                    currency = it.optString("currency") ?: "USD"
                )
            },
            causeId = data.optString("cause_id"),
            userId = data.optString("user_id"),
            teamEventId = data.optString("team_event_id"),
            publishedAt = data.optString("published_at"),
            updatedAt = data.optString("updated_at")
        )
    }
}