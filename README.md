# Hytale X Tiltify

A Hytale plugin that connects to Tilitfy API and webhooks. It acts as a middleman for donation and campaign data, mapping donor to Hytale players, and exposing a developer-friendly API for other plugins to consume.

## Features

- Mapping donor Tiltify email or username with Hytale account
- Webhook when donations happen
- API integration


# Useage

#### Events:

- TiltifyDonationEvent

#### API

- getDonorProfile
- getDonorProfileByUuid
- getTotalDonatedByUuid
- getDonationsByUuid
- hasPlayerPurchasedReward