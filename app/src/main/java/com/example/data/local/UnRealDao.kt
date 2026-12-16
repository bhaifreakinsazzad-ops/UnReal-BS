package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UnRealDao {
    // Users
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Query("UPDATE users SET ghlLocationId = :locationId WHERE id = :userId")
    suspend fun updateUserGhlLocation(userId: String, locationId: String?)

    // Wallet Ledger
    @Query("SELECT * FROM wallet_ledger WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeLedger(userId: String): Flow<List<WalletLedgerEntity>>

    @Query("SELECT * FROM wallet_ledger WHERE userId = :userId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestLedgerEntry(userId: String): WalletLedgerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerEntry(entry: WalletLedgerEntity)

    // Deposit Requests
    @Query("SELECT * FROM deposit_requests WHERE userId = :userId ORDER BY createdAt DESC LIMIT 1")
    fun observeLatestDepositRequest(userId: String): Flow<DepositRequestEntity?>

    @Query("SELECT * FROM deposit_requests ORDER BY createdAt DESC")
    fun observeAllDepositRequests(): Flow<List<DepositRequestEntity>>

    @Query("SELECT * FROM deposit_requests WHERE id = :id LIMIT 1")
    suspend fun getDepositRequestById(id: String): DepositRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDepositRequest(request: DepositRequestEntity)

    // Virtual Cards & Orders
    @Query("SELECT * FROM virtual_cards WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeVirtualCards(userId: String): Flow<List<VirtualCardEntity>>

    @Query("SELECT * FROM virtual_cards WHERE id = :id LIMIT 1")
    suspend fun getVirtualCardById(id: String): VirtualCardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVirtualCard(card: VirtualCardEntity)

    @Query("SELECT * FROM virtual_card_orders WHERE userId = :userId ORDER BY createdAt DESC LIMIT 1")
    fun observeLatestCardOrder(userId: String): Flow<VirtualCardOrderEntity?>

    @Query("SELECT * FROM virtual_card_orders ORDER BY createdAt DESC")
    fun observeAllCardOrders(): Flow<List<VirtualCardOrderEntity>>

    @Query("SELECT * FROM virtual_card_orders WHERE id = :id LIMIT 1")
    suspend fun getCardOrderById(id: String): VirtualCardOrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCardOrder(order: VirtualCardOrderEntity)

    // Ad Campaigns
    @Query("SELECT * FROM ad_campaigns WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeCampaigns(userId: String): Flow<List<AdCampaignEntity>>

    @Query("SELECT * FROM ad_campaigns ORDER BY createdAt DESC")
    fun observeAllCampaigns(): Flow<List<AdCampaignEntity>>

    @Query("SELECT * FROM ad_campaigns WHERE id = :id LIMIT 1")
    suspend fun getCampaignById(id: String): AdCampaignEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCampaign(campaign: AdCampaignEntity)

    // AI Usage
    @Query("SELECT * FROM ai_usage WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeAiUsage(userId: String): Flow<List<AiUsageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiUsage(usage: AiUsageEntity)

    // Contacts
    @Query("SELECT * FROM contacts WHERE userId = :userId ORDER BY dateAdded DESC")
    fun observeContacts(userId: String): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContact(contact: ContactEntity)

    @Query("DELETE FROM contacts WHERE id IN (:ids)")
    suspend fun deleteContacts(ids: List<String>)

    @Query("SELECT * FROM contacts WHERE id IN (:ids)")
    suspend fun getContactsByIds(ids: List<String>): List<ContactEntity>

    // Conversations & Messages
    @Query("SELECT * FROM conversations WHERE userId = :userId ORDER BY lastMessageDate DESC")
    fun observeConversations(userId: String): Flow<List<ConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConversation(conv: ConversationEntity)

    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY dateAdded ASC")
    fun observeMessages(conversationId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    // Upgrade Requests
    @Query("SELECT * FROM upgrade_requests WHERE userId = :userId ORDER BY createdAt DESC LIMIT 1")
    fun observeLatestUpgradeRequest(userId: String): Flow<UpgradeRequestEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUpgradeRequest(req: UpgradeRequestEntity)

    // Applications
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(app: ApplicationEntity)

    @Query("SELECT * FROM applications ORDER BY createdAt DESC")
    fun observeApplications(): Flow<List<ApplicationEntity>>

    // Error Logs
    @Query("SELECT * FROM error_logs ORDER BY createdAt DESC LIMIT 20")
    fun observeErrorLogs(): Flow<List<ErrorLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertErrorLog(log: ErrorLogEntity)
}
