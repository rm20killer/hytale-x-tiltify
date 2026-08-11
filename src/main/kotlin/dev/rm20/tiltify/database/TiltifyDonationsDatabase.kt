package dev.rm20.tiltify.database

import com.google.gson.Gson
import dev.rm20.tiltify.Tiltify
import dev.rm20.tiltify.models.RewardInfo
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.javatime.datetime
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import org.jetbrains.exposed.v1.jdbc.upsert
import java.io.File
import java.time.LocalDateTime
import java.util.UUID
import java.util.concurrent.locks.ReentrantLock
import java.util.logging.Level
import kotlin.concurrent.withLock

/**
 * Donors table
 * Singleton object — a single shared instance.
 *
 * @constructor Creates a new DonorsTable
 */
object DonorsTable : Table("donors") {
    val email = varchar("email", 255)
    val name = varchar("name", 255)
    val hytaleUuid = varchar("hytale_uuid", 36).nullable()
    val hytaleUsername = varchar("hytale_username", 255).nullable()
    val totalDonated = double("total_donated").default(0.0)

    override val primaryKey = PrimaryKey(email)
}

/**
 * Donation table
 * Singleton object — a single shared instance.
 *
 * @constructor Creates a new DonationTable
 */
object DonationTable : Table("donations") {
    val id = varchar("id", 255)
    val donorEmail = reference("donor_email", DonorsTable.email)
    val amount = double("amount")
    val currency = varchar("currency", 10)
    val comment = text("comment").nullable()
    val rewardJson = text("reward_json").nullable()
    val timestamp = datetime("timestamp").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)
}

/**
 * Saved DonationData
 * Data class — a value holder; `equals`, `hashCode`, `toString` and `copy` are generated.
 *
 * @constructor Creates a new Donation
 * @property id
 * @property amount
 * @property currency
 * @property comment
 * @property reward
 * @property timestamp
 */
data class DonationData(
    val id: String,
    val amount: Double,
    val currency: String,
    val comment: String?,
    val reward: RewardInfo?,
    val timestamp: String?
)

/**
 * Donor profile
 * Data class — a value holder; `equals`, `hashCode`, `toString` and `copy` are generated.
 *
 * @constructor Creates a new DonorProfile
 * @property email
 * @property name
 * @property hytaleUuid the hytale uuid
 * @property hytaleUsername the hytale username
 * @property totalDonated the total donated
 * @property donations the list of saved dontations
 */
data class DonorProfile(
    val email: String,
    val name: String,
    val hytaleUuid: UUID?,
    val hytaleUsername: String?,
    val totalDonated: Double,
    val donations: List<DonationData>
)

/**
 * Tiltify donations database
 *
 * @constructor Creates a new TiltifyDonationsDatabase
 */
class TiltifyDonationsDatabase {
    private val DB_PATH: String = "mods/dev.rm20_hytale_tiltify/Data/tiltify_donations.db"
    private val gson = Gson()
    private val writeLock = ReentrantLock(true)

    init {
        init()
    }

    private fun init() {
        try {
            val dbFile = File(DB_PATH)
            val parentDir = dbFile.parentFile
            if (parentDir != null && !parentDir.exists()) {
                if (parentDir.mkdirs()) {
                    Tiltify.LOGGER.at(Level.INFO).log("Created database directory: ${parentDir.path}")
                }
            }

            Database.connect(
                url = "jdbc:sqlite:$DB_PATH?journal_mode=WAL&synchronous=NORMAL&busy_timeout=10000",
                driver = "org.sqlite.JDBC"
            )

            // create missing tables
            writeLock.withLock {
                transaction {
                    SchemaUtils.create(DonorsTable, DonationTable)
                }
            }
        } catch (e: Exception) {
            Tiltify.LOGGER.at(Level.SEVERE).log("Failed to initialize tiltify_donations.db", e)
        }
    }

    /**
     * Saves a donation and creates/updates the associated donor profile atomically.
     *
     * @param email
     * @param name
     * @param uuid
     * @param username
     * @param donation
     * @return `true` if the condition holds, `false` otherwise
     */
    fun saveDonation(
        email: String?,
        name: String,
        uuid: UUID?,
        username: String?,
        donation: DonationData
    ): SaveResult {
        val keyEmail = email?.lowercase()?.takeIf { it.isNotBlank() } ?: "anon_${name.lowercase()}"

        return writeLock.withLock {
            try {
                transaction {
                    // Checks for dupes
                    val exists = DonationTable.selectAll()
                        .where { DonationTable.id eq donation.id }
                        .count() > 0

                    if (exists) {
                        return@transaction SaveResult.DUPLICATE
                    }

                    // Update donors info
                    val currentTotal = DonorsTable
                        .select(DonorsTable.totalDonated)
                        .where { DonorsTable.email eq keyEmail }
                        .singleOrNull()
                        ?.get(DonorsTable.totalDonated) ?: 0.0

                    DonorsTable.upsert(DonorsTable.email) { stmt ->
                        stmt[DonorsTable.email] = keyEmail
                        stmt[DonorsTable.name] = name
                        if (uuid != null) stmt[DonorsTable.hytaleUuid] = uuid.toString()
                        if (username != null) stmt[DonorsTable.hytaleUsername] = username
                        stmt[DonorsTable.totalDonated] = currentTotal + donation.amount
                    }

                    // Update donations
                    DonationTable.upsert(DonationTable.id) { stmt ->
                        stmt[DonationTable.id] = donation.id
                        stmt[DonationTable.donorEmail] = keyEmail
                        stmt[DonationTable.amount] = donation.amount
                        stmt[DonationTable.currency] = donation.currency
                        stmt[DonationTable.comment] = donation.comment
                        stmt[DonationTable.rewardJson] = donation.reward?.let { gson.toJson(it) }
                        stmt[DonationTable.timestamp] = LocalDateTime.now()
                    }

                    SaveResult.SUCCESS
                }
            } catch (e: Exception) {
                Tiltify.LOGGER.at(Level.SEVERE).log("Failed to save donation ${donation.id} for $keyEmail", e)
                SaveResult.ERROR
            }
        }
    }

    /**
     * Retrieves full donor profile including all historical donations.
     *
     * @param emailOrName the email or name
     * @return the donor profile
     */
    fun getDonorProfileByEmail(emailOrName: String): DonorProfile? {
        val key = emailOrName.lowercase()

        return try {
            transaction {
                val donorRow = DonorsTable.selectAll().where {
                    (DonorsTable.email eq key) or (DonorsTable.name.lowerCase() eq key)
                }.singleOrNull() ?: return@transaction null

                val donorEmail = donorRow[DonorsTable.email]

                val donationsList = DonationTable.selectAll()
                    .where { DonationTable.donorEmail eq donorEmail }
                    .orderBy(DonationTable.timestamp to SortOrder.DESC)
                    .map { row ->
                        val rewardRaw = row[DonationTable.rewardJson]
                        val parsedReward = rewardRaw?.let { gson.fromJson(it, RewardInfo::class.java) }

                        DonationData(
                            id = row[DonationTable.id],
                            amount = row[DonationTable.amount],
                            currency = row[DonationTable.currency],
                            comment = row[DonationTable.comment],
                            reward = parsedReward,
                            timestamp = row[DonationTable.timestamp].toString()
                        )
                    }

                val uuidStr = donorRow[DonorsTable.hytaleUuid]

                DonorProfile(
                    email = donorEmail,
                    name = donorRow[DonorsTable.name],
                    hytaleUuid = uuidStr?.let { UUID.fromString(it) },
                    hytaleUsername = donorRow[DonorsTable.hytaleUsername],
                    totalDonated = donorRow[DonorsTable.totalDonated],
                    donations = donationsList
                )
            }
        } catch (e: Exception) {
            Tiltify.LOGGER.at(Level.SEVERE).log("Failed to load donor profile for: $emailOrName", e)
            null
        }
    }

    /**
     * Updates an existing donation's comment.
     *
     * @param donationId the donation id
     * @param newComment the new comment
     * @return `true` if the condition holds, `false` otherwise
     */
    fun updateDonationComment(donationId: String, newComment: String): Boolean {
        return writeLock.withLock {
            try {
                transaction {
                    DonationTable.update({ DonationTable.id eq donationId }) {
                        it[comment] = newComment
                    }
                } > 0
            } catch (e: Exception) {
                Tiltify.LOGGER.at(Level.SEVERE).log("Failed to update comment for donation $donationId", e)
                false
            }
        }
    }

    /**
     * Manually links a Hytale UUID and username to a donor profile by email.
     *
     * @param email
     * @param uuid
     * @param username
     * @return `true` if the condition holds, `false` otherwise
     */
    fun linkPlayerToDonor(email: String, uuid: UUID, username: String): Boolean {
        val keyEmail = email.lowercase()
        return writeLock.withLock {
            try {
                transaction {
                    DonorsTable.update({ DonorsTable.email eq keyEmail }) {
                        it[hytaleUuid] = uuid.toString()
                        it[hytaleUsername] = username
                    }
                } > 0
            } catch (e: Exception) {
                Tiltify.LOGGER.at(Level.SEVERE).log("Failed to link player $username to email $email", e)
                false
            }
        }
    }

    /**
     * Retrieves full donor profile by Hytale UUID.
     *
     * @param uuid Hytale UUID
     * @return the donor profile
     */
    fun getDonorProfileByUuid(uuid: UUID): DonorProfile? {
        val uuidStr = uuid.toString()

        return try {
            transaction {
                val donorRow = DonorsTable.selectAll().where {
                    DonorsTable.hytaleUuid eq uuidStr
                }.singleOrNull() ?: return@transaction null

                val donorEmail = donorRow[DonorsTable.email]

                val donationsList = DonationTable.selectAll()
                    .where { DonationTable.donorEmail eq donorEmail }
                    .orderBy(DonationTable.timestamp to SortOrder.DESC)
                    .map { row ->
                        val rewardRaw = row[DonationTable.rewardJson]
                        val parsedReward = rewardRaw?.let { gson.fromJson(it, RewardInfo::class.java) }

                        DonationData(
                            id = row[DonationTable.id],
                            amount = row[DonationTable.amount],
                            currency = row[DonationTable.currency],
                            comment = row[DonationTable.comment],
                            reward = parsedReward,
                            timestamp = row[DonationTable.timestamp].toString()
                        )
                    }

                DonorProfile(
                    email = donorEmail,
                    name = donorRow[DonorsTable.name],
                    hytaleUuid = uuid,
                    hytaleUsername = donorRow[DonorsTable.hytaleUsername],
                    totalDonated = donorRow[DonorsTable.totalDonated],
                    donations = donationsList
                )
            }
        } catch (e: Exception) {
            Tiltify.LOGGER.at(Level.SEVERE).log("Failed to load donor profile for UUID: $uuid", e)
            null
        }
    }

    enum class SaveResult {
        SUCCESS,
        DUPLICATE,
        ERROR
    }
}