package dev.rm20.tiltify.config

import com.hypixel.hytale.codec.KeyedCodec
import com.hypixel.hytale.codec.builder.BuilderCodec
import dev.rm20.codecannotation.Annotations.CodecAnnotations
import dev.rm20.codecannotation.AutoCodecBuilder
import lombok.Getter
import lombok.Setter

class TiltifyConfig {

    companion object {
        const val KEY: String = "TiltifyConfig"

        val CODEC: BuilderCodec<TiltifyConfig> = AutoCodecBuilder.create(
            TiltifyConfig::class.java,
            ::TiltifyConfig
        )

        val KEYED_CODEC: KeyedCodec<TiltifyConfig> = KeyedCodec(KEY, CODEC)
    }


    @CodecAnnotations.Field(value = "ServerPort", doc = "The local port for the embedded HTTP webhook server.")
    var serverPort: Int = 8080

    @CodecAnnotations.Field(value = "ClientId", doc = "Tiltify Application Client ID.")
    var clientId: String = "YOUR_CLIENT_ID"

    @CodecAnnotations.Field(value = "ClientSecret", doc = "Tiltify Application Client Secret.")
    var clientSecret: String = "YOUR_CLIENT_SECRET"

    @CodecAnnotations.Field(value = "WebhookEndpointId", doc = "The Webhook Endpoint UUID from your Tiltify Developer Dashboard.")
    var webhookEndpointId: String = "YOUR_WEBHOOK_ENDPOINT_ID"

    @CodecAnnotations.Field(value = "EventId", doc = "The Campaign, Team, or Event UUID you wish to subscribe to.")
    var eventId: String = "YOUR_CAMPAIGN_OR_EVENT_ID"

    @CodecAnnotations.Field(value = "WebhookSecret", doc = "The secret key used to verify HMAC SHA-256 signatures from Tiltify.")
    var webhookSecret: String = "YOUR_WEBHOOK_SECRET_KEY"

    @CodecAnnotations.Field(value = "VerifySignatures", doc = "Enforces HMAC SHA-256 signature checks on incoming HTTP POST payloads.")
    var verifySignatures: Boolean = true

    @CodecAnnotations.Field(value = "AutoSubscribeOnStart", doc = "Automatically register webhooks with Tiltify API when the Hytale server starts.")
    var autoSubscribeOnStart: Boolean = true

    @CodecAnnotations.Field(value = "AutoUnsubscribeOnShutdown", doc = "Automatically delete webhooks from Tiltify API when the Hytale server stops.")
    var autoUnsubscribeOnShutdown: Boolean = true
}