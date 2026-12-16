package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.model.*
import com.example.data.repository.UnRealRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatMessageUi(
    val id: String,
    val role: String, // "user" or "assistant"
    val content: String,
    val ts: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(private val repo: UnRealRepository) : ViewModel() {

    val locale: StateFlow<AppLocale> = repo.locale
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLocale.EN)

    val activeUser: StateFlow<UserEntity?> = repo.activeUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val freeRemainingToday: StateFlow<Int> = repo.freeMessagesRemainingToday
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BrandConfig.DAILY_FREE_AI_MESSAGES)

    val walletBalance: StateFlow<Double> = activeUser.flatMapLatest { user ->
        if (user == null) flowOf(0.0) else repo.observeWalletBalance(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val ledger: StateFlow<List<WalletLedgerEntity>> = activeUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repo.observeLedger(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestDepositRequest: StateFlow<DepositRequestEntity?> = activeUser.flatMapLatest { user ->
        if (user == null) flowOf(null) else repo.observeLatestDepositRequest(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val virtualCards: StateFlow<List<VirtualCardEntity>> = activeUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repo.observeVirtualCards(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestCardOrder: StateFlow<VirtualCardOrderEntity?> = activeUser.flatMapLatest { user ->
        if (user == null) flowOf(null) else repo.observeLatestCardOrder(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val campaigns: StateFlow<List<AdCampaignEntity>> = activeUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repo.observeCampaigns(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiUsage: StateFlow<List<AiUsageEntity>> = activeUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repo.observeAiUsage(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contacts: StateFlow<List<ContactEntity>> = activeUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repo.observeContacts(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val conversations: StateFlow<List<ConversationEntity>> = activeUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repo.observeConversations(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestUpgradeRequest: StateFlow<UpgradeRequestEntity?> = activeUser.flatMapLatest { user ->
        if (user == null) flowOf(null) else repo.observeLatestUpgradeRequest(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Admin / Operator flows
    val allUsers: StateFlow<List<UserEntity>> = repo.observeAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDepositRequests: StateFlow<List<DepositRequestEntity>> = repo.observeAllDepositRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCardOrders: StateFlow<List<VirtualCardOrderEntity>> = repo.observeAllCardOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCampaigns: StateFlow<List<AdCampaignEntity>> = repo.observeAllCampaigns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val errorLogs: StateFlow<List<ErrorLogEntity>> = repo.observeErrorLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val applications: StateFlow<List<ApplicationEntity>> = repo.observeApplications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observeMessages(conversationId: String): Flow<List<MessageEntity>> =
        repo.observeMessages(conversationId)

    fun toggleLocale() {
        viewModelScope.launch { repo.toggleLocale() }
    }

    suspend fun signIn(email: String, password: String): Result<UserEntity> =
        repo.signIn(email, password)

    suspend fun register(businessName: String, email: String, password: String): Result<UserEntity> =
        repo.register(businessName, email, password)

    fun signOut() {
        viewModelScope.launch { repo.signOut() }
    }

    suspend fun requestDeposit(amountBdt: Double, method: String, note: String?): Result<DepositRequestEntity> {
        val user = activeUser.value ?: return Result.failure(IllegalStateException("Not signed in"))
        return repo.requestDeposit(user.id, user.email, amountBdt, method, note)
    }

    suspend fun orderBundle(bundle: AiBundle, method: String): Result<DepositRequestEntity> {
        val user = activeUser.value ?: return Result.failure(IllegalStateException("Not signed in"))
        return repo.orderAiBundle(user.id, user.email, bundle, method)
    }

    suspend fun approveDeposit(requestId: String) = repo.approveDepositRequest(requestId)
    suspend fun rejectDeposit(requestId: String) = repo.rejectDepositRequest(requestId)

    suspend fun requestVirtualCard(note: String?): Result<VirtualCardOrderEntity> {
        val user = activeUser.value ?: return Result.failure(IllegalStateException("Not signed in"))
        return repo.requestVirtualCard(user.id, user.email, note)
    }

    suspend fun assignVirtualCard(
        orderId: String,
        label: String,
        brand: String,
        cardNumber: String,
        expiryMonth: Int,
        expiryYear: Int,
        cvv: String,
        chargeBdt: Double
    ) = repo.assignVirtualCard(orderId, label, brand, cardNumber, expiryMonth, expiryYear, cvv, chargeBdt)

    suspend fun revealVirtualCard(cardId: String, password: String): Result<String> {
        val user = activeUser.value ?: return Result.failure(IllegalStateException("Not signed in"))
        return repo.revealVirtualCard(cardId, user.id, password)
    }

    suspend fun saveOrSubmitCampaign(
        name: String,
        objective: String,
        platforms: List<String>,
        dailyBudgetBdt: Double,
        durationDays: Int,
        audienceLocation: String,
        audienceAgeMin: Int,
        audienceAgeMax: Int,
        audienceGender: String,
        headline: String,
        primaryText: String,
        whatsappNumber: String?,
        destinationUrl: String?,
        submit: Boolean
    ): Result<AdCampaignEntity> {
        val user = activeUser.value ?: return Result.failure(IllegalStateException("Not signed in"))
        return repo.saveOrSubmitCampaign(
            user.id, user.email, name, objective, platforms, dailyBudgetBdt, durationDays,
            audienceLocation, audienceAgeMin, audienceAgeMax, audienceGender, headline,
            primaryText, whatsappNumber, destinationUrl, submit
        )
    }

    suspend fun updateCampaignAdmin(
        campaignId: String,
        newStatus: String,
        operatorNote: String?,
        rejectionReason: String?,
        reportedReach: Int?,
        reportedClicks: Int?,
        reportedSpendBdt: Double?
    ) = repo.updateCampaignAdmin(
        campaignId, newStatus, operatorNote, rejectionReason,
        reportedReach, reportedClicks, reportedSpendBdt
    )

    suspend fun sendMeteredAiChat(
        model: AiModelRate,
        history: List<Pair<String, String>>,
        userMessage: String
    ): Result<UnRealRepository.MeteredChatOutcome> {
        val user = activeUser.value ?: return Result.failure(IllegalStateException("Not signed in"))
        return repo.sendMeteredAiChat(user.id, model, history, userMessage, locale.value)
    }

    suspend fun sendFreeAskAi(
        history: List<Pair<String, String>>,
        userMessage: String,
        systemPromptOverride: String? = null
    ): String {
        return repo.sendFreeAskAi(history, userMessage, locale.value, systemPromptOverride)
    }

    suspend fun createContact(
        firstName: String,
        lastName: String,
        phone: String,
        email: String,
        type: String
    ): Result<Unit> {
        val user = activeUser.value ?: return Result.failure(IllegalStateException("Not signed in"))
        return repo.createContact(user.id, firstName, lastName, phone, email, type)
    }

    suspend fun deleteContacts(ids: List<String>) = repo.deleteContacts(ids)
    suspend fun tagContacts(ids: List<String>, tag: String) = repo.tagContacts(ids, tag)

    suspend fun createConversationAndMessage(
        contactName: String,
        channelType: String,
        initialMessage: String
    ): ConversationEntity? {
        val user = activeUser.value ?: return null
        return repo.createConversationAndMessage(user.id, contactName, channelType, initialMessage)
    }

    suspend fun sendConversationMessage(conv: ConversationEntity, body: String): Result<Unit> {
        val res = repo.sendConversationMessage(conv, body)
        if (res.isFailure) {
            repo.logError("conversations-send", res.exceptionOrNull()?.message ?: "unknown failure")
        }
        return res
    }

    suspend fun submitUpgradeRequest(note: String?): UpgradeRequestEntity? {
        val user = activeUser.value ?: return null
        return repo.submitUpgradeRequest(user.id, note)
    }

    suspend fun assignUserGhlLocation(userId: String, locationId: String?) {
        repo.assignUserGhlLocation(userId, locationId)
    }

    suspend fun submitApplication(
        businessName: String,
        ownerName: String,
        phone: String,
        email: String,
        businessType: String,
        serviceCategory: String,
        serviceArea: String,
        avgOrderValue: String,
        monthlyInquiries: String,
        teamSize: String,
        mainProblem: String,
        wantsOpportunityCredit: String,
        preferredContact: String,
        intent: String?,
        serviceSlug: String?
    ) = repo.submitApplication(
        businessName, ownerName, phone, email, businessType, serviceCategory, serviceArea,
        avgOrderValue, monthlyInquiries, teamSize, mainProblem, wantsOpportunityCredit,
        preferredContact, intent, serviceSlug
    )

    companion object {
        fun factory(repo: UnRealRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(repo) as T
            }
        }
    }
}
