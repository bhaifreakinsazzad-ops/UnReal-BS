package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val passwordHash: String,
    val businessName: String,
    val ghlLocationId: String? = null,
    val isAdmin: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_ledger")
data class WalletLedgerEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val kind: String, // deposit, card_purchase, card_refund, ai_usage, ad_setup_fee, ad_refund
    val direction: String, // credit, debit
    val amountBdt: Double,
    val balanceAfterBdt: Double,
    val note: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "deposit_requests")
data class DepositRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userEmail: String,
    val requestedAmountBdt: Double,
    val method: String,
    val note: String? = null,
    val bundleCode: String? = null,
    val bundleCreditBdt: Double? = null,
    val status: String = "pending", // pending, approved, rejected
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "virtual_cards")
data class VirtualCardEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val label: String,
    val cardBrand: String,
    val last4: String,
    val expiryMonth: Int,
    val expiryYear: Int,
    val credential: String,
    val status: String = "active",
    val revealed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "virtual_card_orders")
data class VirtualCardOrderEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userEmail: String,
    val requestedNote: String? = null,
    val chargedAmountBdt: Double? = null,
    val status: String = "pending", // pending, fulfilled, rejected
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ad_campaigns")
data class AdCampaignEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userEmail: String,
    val name: String,
    val objective: String,
    val platformsCsv: String,
    val dailyBudgetBdt: Double,
    val durationDays: Int,
    val totalBudgetBdt: Double,
    val setupFeeBdt: Double,
    val audienceLocation: String,
    val audienceAgeMin: Int,
    val audienceAgeMax: Int,
    val audienceGender: String,
    val headline: String,
    val primaryText: String,
    val whatsappNumber: String? = null,
    val destinationUrl: String? = null,
    val status: String = "draft", // draft, submitted, in_review, scheduled, live, paused, completed, rejected, cancelled
    val rejectionReason: String? = null,
    val operatorNote: String? = null,
    val reportedReach: Int? = null,
    val reportedClicks: Int? = null,
    val reportedSpendBdt: Double? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_usage")
data class AiUsageEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val provider: String,
    val modelId: String,
    val inputTokens: Int,
    val outputTokens: Int,
    val costBdt: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val type: String = "lead", // lead, customer, prospect
    val tagsCsv: String = "",
    val source: String = "Agency OS",
    val dateAdded: Long = System.currentTimeMillis()
) {
    val fullName: String
        get() = "$firstName $lastName".trim().ifBlank { email.ifBlank { phone.ifBlank { "Unknown" } } }
}

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val contactName: String,
    val email: String = "",
    val channelType: String = "TYPE_WHATSAPP",
    val lastMessageBody: String = "",
    val lastMessageDate: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val body: String,
    val direction: String, // inbound, outbound
    val channelType: String,
    val dateAdded: Long = System.currentTimeMillis()
)

@Entity(tableName = "upgrade_requests")
data class UpgradeRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val note: String? = null,
    val status: String = "pending",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "applications")
data class ApplicationEntity(
    @PrimaryKey val id: String,
    val businessName: String,
    val ownerName: String,
    val phone: String,
    val email: String,
    val businessType: String,
    val serviceCategory: String,
    val serviceArea: String,
    val avgOrderValue: String,
    val monthlyInquiries: String,
    val teamSize: String,
    val mainProblem: String,
    val wantsOpportunityCredit: String,
    val preferredContact: String,
    val intent: String?,
    val serviceSlug: String?,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "error_logs")
data class ErrorLogEntity(
    @PrimaryKey val id: String,
    val source: String,
    val message: String,
    val createdAt: Long = System.currentTimeMillis()
)
