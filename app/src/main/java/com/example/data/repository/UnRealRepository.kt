package com.example.data.repository

import com.example.BuildConfig
import com.example.data.local.*
import com.example.data.model.*
import com.example.data.remote.AiServiceClient
import com.example.util.Formatting
import kotlinx.coroutines.flow.*
import java.util.UUID

class UnRealRepository(
    private val dao: UnRealDao,
    private val prefs: SessionPreferences,
    private val aiClient: AiServiceClient
) {
    val activeUserId: Flow<String?> = prefs.activeUserId
    val locale: Flow<AppLocale> = prefs.locale
    val freeMessagesRemainingToday: Flow<Int> = prefs.freeMessagesRemainingToday

    val activeUser: Flow<UserEntity?> = activeUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else dao.observeUserById(id)
    }

    fun observeLedger(userId: String): Flow<List<WalletLedgerEntity>> = dao.observeLedger(userId)

    fun observeWalletBalance(userId: String): Flow<Double> =
        dao.observeLedger(userId).map { list -> list.firstOrNull()?.balanceAfterBdt ?: 0.0 }

    fun observeLatestDepositRequest(userId: String): Flow<DepositRequestEntity?> =
        dao.observeLatestDepositRequest(userId)

    fun observeAllDepositRequests(): Flow<List<DepositRequestEntity>> =
        dao.observeAllDepositRequests()

    fun observeVirtualCards(userId: String): Flow<List<VirtualCardEntity>> =
        dao.observeVirtualCards(userId)

    fun observeLatestCardOrder(userId: String): Flow<VirtualCardOrderEntity?> =
        dao.observeLatestCardOrder(userId)

    fun observeAllCardOrders(): Flow<List<VirtualCardOrderEntity>> =
        dao.observeAllCardOrders()

    fun observeCampaigns(userId: String): Flow<List<AdCampaignEntity>> =
        dao.observeCampaigns(userId)

    fun observeAllCampaigns(): Flow<List<AdCampaignEntity>> =
        dao.observeAllCampaigns()

    fun observeAiUsage(userId: String): Flow<List<AiUsageEntity>> =
        dao.observeAiUsage(userId)

    fun observeContacts(userId: String): Flow<List<ContactEntity>> =
        dao.observeContacts(userId)

    fun observeConversations(userId: String): Flow<List<ConversationEntity>> =
        dao.observeConversations(userId)

    fun observeMessages(conversationId: String): Flow<List<MessageEntity>> =
        dao.observeMessages(conversationId)

    fun observeLatestUpgradeRequest(userId: String): Flow<UpgradeRequestEntity?> =
        dao.observeLatestUpgradeRequest(userId)

    fun observeAllUsers(): Flow<List<UserEntity>> = dao.observeAllUsers()

    fun observeErrorLogs(): Flow<List<ErrorLogEntity>> = dao.observeErrorLogs()

    fun observeApplications(): Flow<List<ApplicationEntity>> = dao.observeApplications()

    suspend fun toggleLocale() {
        val current = locale.first()
        prefs.setLocale(if (current == AppLocale.EN) AppLocale.BN else AppLocale.EN)
    }

    suspend fun signIn(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        val user = dao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("The email or password is incorrect."))
        if (user.passwordHash != Formatting.sha256(password)) {
            return Result.failure(IllegalArgumentException("The email or password is incorrect."))
        }
        prefs.setActiveUserId(user.id)
        return Result.success(user)
    }

    suspend fun register(businessName: String, email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        if (businessName.isBlank()) {
            return Result.failure(IllegalArgumentException("Business name is required."))
        }
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        if (password.length < 10) {
            return Result.failure(IllegalArgumentException("Your password must be at least 10 characters."))
        }
        if (dao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists."))
        }

        val existingUsers = dao.observeAllUsers().first()
        val envAdmin = BuildConfig.ADMIN_EMAIL.trim()
        val isAdmin = if (envAdmin.isNotBlank()) {
            cleanEmail.equals(envAdmin, ignoreCase = true)
        } else {
            existingUsers.isEmpty() // First device operator can test admin approvals
        }

        val user = UserEntity(
            id = UUID.randomUUID().toString(),
            email = cleanEmail,
            passwordHash = Formatting.sha256(password),
            businessName = businessName.trim(),
            ghlLocationId = null,
            isAdmin = isAdmin
        )
        dao.upsertUser(user)
        prefs.setActiveUserId(user.id)
        return Result.success(user)
    }

    suspend fun signOut() {
        prefs.setActiveUserId(null)
    }

    suspend fun verifyPassword(userId: String, password: String): Boolean {
        val user = dao.getUserById(userId) ?: return false
        return user.passwordHash == Formatting.sha256(password)
    }

    private suspend fun currentBalance(userId: String): Double {
        return dao.getLatestLedgerEntry(userId)?.balanceAfterBdt ?: 0.0
    }

    private suspend fun recordLedger(
        userId: String,
        kind: String,
        direction: String,
        amountBdt: Double,
        note: String?
    ): Double {
        val prev = currentBalance(userId)
        val next = if (direction == "credit") prev + amountBdt else (prev - amountBdt).coerceAtLeast(0.0)
        dao.insertLedgerEntry(
            WalletLedgerEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                kind = kind,
                direction = direction,
                amountBdt = amountBdt,
                balanceAfterBdt = next,
                note = note,
                createdAt = System.currentTimeMillis()
            )
        )
        return next
    }

    suspend fun requestDeposit(
        userId: String,
        userEmail: String,
        amountBdt: Double,
        method: String,
        note: String?
    ): Result<DepositRequestEntity> {
        if (amountBdt <= 0.0) return Result.failure(IllegalArgumentException("Enter a valid amount."))
        val req = DepositRequestEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            userEmail = userEmail,
            requestedAmountBdt = amountBdt,
            method = method,
            note = note?.trim()?.takeIf { it.isNotBlank() },
            status = "pending"
        )
        dao.upsertDepositRequest(req)
        return Result.success(req)
    }

    suspend fun orderAiBundle(
        userId: String,
        userEmail: String,
        bundle: AiBundle,
        method: String
    ): Result<DepositRequestEntity> {
        val req = DepositRequestEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            userEmail = userEmail,
            requestedAmountBdt = bundle.priceBdt,
            method = method,
            note = "AI Package: ${bundle.nameEn}",
            bundleCode = bundle.code,
            bundleCreditBdt = bundle.creditBdt,
            status = "pending"
        )
        dao.upsertDepositRequest(req)
        return Result.success(req)
    }

    suspend fun approveDepositRequest(requestId: String): Result<Unit> {
        val req = dao.getDepositRequestById(requestId)
            ?: return Result.failure(IllegalArgumentException("Request not found"))
        if (req.status != "pending") return Result.failure(IllegalStateException("Already processed"))
        val creditAmount = req.bundleCreditBdt ?: req.requestedAmountBdt
        val noteText = if (req.bundleCode != null) {
            "Bundle ${req.bundleCode} (${Formatting.bdt(req.requestedAmountBdt)} paid)"
        } else {
            "Approved ${req.method} deposit"
        }
        recordLedger(req.userId, "deposit", "credit", creditAmount, noteText)
        dao.upsertDepositRequest(req.copy(status = "approved"))
        return Result.success(Unit)
    }

    suspend fun rejectDepositRequest(requestId: String): Result<Unit> {
        val req = dao.getDepositRequestById(requestId)
            ?: return Result.failure(IllegalArgumentException("Request not found"))
        if (req.status != "pending") return Result.failure(IllegalStateException("Already processed"))
        dao.upsertDepositRequest(req.copy(status = "rejected"))
        return Result.success(Unit)
    }

    suspend fun requestVirtualCard(userId: String, userEmail: String, note: String?): Result<VirtualCardOrderEntity> {
        val order = VirtualCardOrderEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            userEmail = userEmail,
            requestedNote = note?.trim()?.takeIf { it.isNotBlank() },
            status = "pending"
        )
        dao.upsertCardOrder(order)
        return Result.success(order)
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
    ): Result<Unit> {
        val order = dao.getCardOrderById(orderId)
            ?: return Result.failure(IllegalArgumentException("Order not found"))
        if (order.status != "pending") return Result.failure(IllegalStateException("Order already processed"))
        val balance = currentBalance(order.userId)
        if (balance < chargeBdt) {
            return Result.failure(IllegalStateException("Customer wallet balance (${Formatting.bdt(balance)}) is below ${Formatting.bdt(chargeBdt)}"))
        }

        val cleanNum = cardNumber.filter { it.isDigit() }
        val last4 = cleanNum.takeLast(4).padStart(4, '0')
        if (chargeBdt > 0.0) {
            recordLedger(order.userId, "card_purchase", "debit", chargeBdt, "Virtual card •••• $last4")
        }

        val card = VirtualCardEntity(
            id = UUID.randomUUID().toString(),
            userId = order.userId,
            label = label.ifBlank { "Virtual Card" },
            cardBrand = brand.ifBlank { "Visa" },
            last4 = last4,
            expiryMonth = expiryMonth,
            expiryYear = expiryYear,
            credential = "PAN: $cardNumber | EXP: $expiryMonth/$expiryYear | CVV: $cvv",
            status = "active",
            revealed = false
        )
        dao.upsertVirtualCard(card)
        dao.upsertCardOrder(order.copy(status = "fulfilled", chargedAmountBdt = chargeBdt))
        return Result.success(Unit)
    }

    suspend fun revealVirtualCard(cardId: String, userId: String, password: String): Result<String> {
        if (!verifyPassword(userId, password)) {
            return Result.failure(IllegalArgumentException("Password verification failed."))
        }
        val card = dao.getVirtualCardById(cardId)
            ?: return Result.failure(IllegalArgumentException("Card not found"))
        if (card.revealed) {
            return Result.failure(IllegalStateException("This credential was already revealed once."))
        }
        dao.upsertVirtualCard(card.copy(revealed = true))
        return Result.success(card.credential)
    }

    suspend fun saveOrSubmitCampaign(
        userId: String,
        userEmail: String,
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
        if (name.isBlank()) return Result.failure(IllegalArgumentException("Business or product name is required."))
        val totalBudget = dailyBudgetBdt * durationDays
        if (submit && !AdServiceFee.meetsManagedMinimum(totalBudget)) {
            return Result.failure(IllegalArgumentException("Total ad budget must be at least ${Formatting.bdt(AdServiceFee.MIN_MANAGED_SPEND_BDT)}."))
        }
        val fee = AdServiceFee.serviceFeeBdt(totalBudget)

        var campaign = AdCampaignEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            userEmail = userEmail,
            name = name.trim(),
            objective = objective,
            platformsCsv = platforms.ifEmpty { listOf("facebook") }.joinToString(","),
            dailyBudgetBdt = dailyBudgetBdt,
            durationDays = durationDays,
            totalBudgetBdt = totalBudget,
            setupFeeBdt = fee,
            audienceLocation = audienceLocation.ifBlank { "Dhaka, Bangladesh" },
            audienceAgeMin = audienceAgeMin,
            audienceAgeMax = audienceAgeMax,
            audienceGender = audienceGender,
            headline = headline.trim(),
            primaryText = primaryText.trim(),
            whatsappNumber = whatsappNumber?.trim()?.takeIf { it.isNotBlank() },
            destinationUrl = destinationUrl?.trim()?.takeIf { it.isNotBlank() },
            status = "draft"
        )
        dao.upsertCampaign(campaign)

        if (submit) {
            val bal = currentBalance(userId)
            if (bal < fee) {
                return Result.failure(
                    IllegalStateException("Draft saved, but wallet balance (${Formatting.bdt(bal)}) is below setup fee (${Formatting.bdt(fee)}).")
                )
            }
            recordLedger(userId, "ad_setup_fee", "debit", fee, "Meta Ad setup fee: ${campaign.name}")
            campaign = campaign.copy(status = "submitted")
            dao.upsertCampaign(campaign)
        }
        return Result.success(campaign)
    }

    suspend fun updateCampaignAdmin(
        campaignId: String,
        newStatus: String,
        operatorNote: String?,
        rejectionReason: String?,
        reportedReach: Int?,
        reportedClicks: Int?,
        reportedSpendBdt: Double?
    ): Result<Unit> {
        val c = dao.getCampaignById(campaignId)
            ?: return Result.failure(IllegalArgumentException("Campaign not found"))
        if (newStatus == "rejected" && c.status in listOf("submitted", "in_review", "scheduled") && c.setupFeeBdt > 0) {
            recordLedger(c.userId, "ad_refund", "credit", c.setupFeeBdt, "Refund setup fee: ${c.name}")
        }
        dao.upsertCampaign(
            c.copy(
                status = newStatus,
                operatorNote = operatorNote?.takeIf { it.isNotBlank() },
                rejectionReason = rejectionReason?.takeIf { it.isNotBlank() },
                reportedReach = reportedReach ?: c.reportedReach,
                reportedClicks = reportedClicks ?: c.reportedClicks,
                reportedSpendBdt = reportedSpendBdt ?: c.reportedSpendBdt
            )
        )
        return Result.success(Unit)
    }

    data class MeteredChatOutcome(
        val reply: String,
        val balanceAfter: Double?,
        val freeRemainingToday: Int?
    )

    suspend fun sendMeteredAiChat(
        userId: String,
        model: AiModelRate,
        history: List<Pair<String, String>>,
        userMessage: String,
        locale: AppLocale
    ): Result<MeteredChatOutcome> {
        val isCheapestModel = model.modelId == "gpt-4o-mini"
        val currentBal = currentBalance(userId)
        val freeLeft = prefs.getRemainingFreeNow()

        if (currentBal <= 0.0 && !(isCheapestModel && freeLeft > 0)) {
            return Result.failure(IllegalStateException("INSUFFICIENT_BALANCE"))
        }

        val systemPrompt = if (locale == AppLocale.BN) {
            "তুমি UnReal Systems-এর সহায়ক বিজনেস AI। পরিষ্কার ও সংক্ষিপ্ত উত্তর দাও।"
        } else {
            "You are a concise, practical AI assistant for Bangladeshi businesses on UnReal Systems."
        }

        val completion = aiClient.complete(model, systemPrompt, history, userMessage, locale)
        val cost = model.calculateCostBdt(completion.inputTokens, completion.outputTokens)

        var usedFree: Int? = null
        var balanceAfter: Double? = currentBal

        if (isCheapestModel && freeLeft > 0) {
            usedFree = prefs.consumeFreeMessageIfAvailable()
        } else {
            if (currentBal < cost) {
                return Result.failure(IllegalStateException("INSUFFICIENT_BALANCE"))
            }
            balanceAfter = recordLedger(
                userId = userId,
                kind = "ai_usage",
                direction = "debit",
                amountBdt = cost,
                note = "${model.displayName} (${completion.inputTokens + completion.outputTokens} tok)"
            )
            dao.insertAiUsage(
                AiUsageEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    provider = model.providerLabel,
                    modelId = model.modelId,
                    inputTokens = completion.inputTokens,
                    outputTokens = completion.outputTokens,
                    costBdt = cost
                )
            )
        }

        return Result.success(
            MeteredChatOutcome(
                reply = completion.reply,
                balanceAfter = balanceAfter,
                freeRemainingToday = usedFree
            )
        )
    }

    suspend fun sendFreeAskAi(
        history: List<Pair<String, String>>,
        userMessage: String,
        locale: AppLocale,
        systemPromptOverride: String? = null
    ): String {
        val model = Catalogs.aiModelRates.first()
        val sys = systemPromptOverride ?: if (locale == AppLocale.BN) {
            "তুমি UnReal AI, UnReal Systems-এর AI বিজনেস অ্যাডভাইজার। বাংলায় বাস্তবসম্মত পরামর্শ দাও।"
        } else {
            "You are UnReal AI, an AI business advisor for operators using UnReal Systems. Keep advice practical and execution-ready."
        }
        return aiClient.complete(model, sys, history, userMessage, locale).reply
    }

    suspend fun createContact(
        userId: String,
        firstName: String,
        lastName: String,
        phone: String,
        email: String,
        type: String
    ): Result<Unit> {
        if (firstName.isBlank() && phone.isBlank() && email.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter a name, phone, or email."))
        }
        dao.upsertContact(
            ContactEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                phone = phone.trim(),
                email = email.trim(),
                type = type
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteContacts(ids: List<String>) {
        if (ids.isNotEmpty()) dao.deleteContacts(ids)
    }

    suspend fun tagContacts(ids: List<String>, tag: String) {
        val clean = tag.trim()
        if (clean.isBlank() || ids.isEmpty()) return
        dao.getContactsByIds(ids).forEach { c ->
            val tags = c.tagsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableSet()
            tags.add(clean)
            dao.upsertContact(c.copy(tagsCsv = tags.joinToString(",")))
        }
    }

    suspend fun createConversationAndMessage(
        userId: String,
        contactName: String,
        channelType: String,
        initialMessage: String
    ): ConversationEntity {
        val convId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val conv = ConversationEntity(
            id = convId,
            userId = userId,
            contactName = contactName.trim().ifBlank { "Customer" },
            channelType = channelType,
            lastMessageBody = initialMessage.trim(),
            lastMessageDate = now,
            unreadCount = 0
        )
        dao.upsertConversation(conv)
        if (initialMessage.isNotBlank()) {
            dao.insertMessage(
                MessageEntity(
                    id = UUID.randomUUID().toString(),
                    conversationId = convId,
                    body = initialMessage.trim(),
                    direction = "outbound",
                    channelType = channelType,
                    dateAdded = now
                )
            )
        }
        return conv
    }

    suspend fun sendConversationMessage(conv: ConversationEntity, body: String): Result<Unit> {
        val clean = body.trim()
        if (clean.isBlank()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        val now = System.currentTimeMillis()
        dao.insertMessage(
            MessageEntity(
                id = UUID.randomUUID().toString(),
                conversationId = conv.id,
                body = clean,
                direction = "outbound",
                channelType = conv.channelType,
                dateAdded = now
            )
        )
        dao.upsertConversation(conv.copy(lastMessageBody = clean, lastMessageDate = now, unreadCount = 0))
        return Result.success(Unit)
    }

    suspend fun submitUpgradeRequest(userId: String, note: String?): UpgradeRequestEntity {
        val req = UpgradeRequestEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            note = note?.trim()?.takeIf { it.isNotBlank() },
            status = "pending"
        )
        dao.upsertUpgradeRequest(req)
        return req
    }

    suspend fun assignUserGhlLocation(userId: String, locationId: String?) {
        dao.updateUserGhlLocation(userId, locationId?.trim()?.takeIf { it.isNotBlank() })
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
    ): Result<Unit> {
        if (businessName.isBlank() || ownerName.isBlank() || phone.isBlank() || serviceArea.isBlank() || mainProblem.isBlank()) {
            return Result.failure(IllegalArgumentException("Please fill in all required fields."))
        }
        dao.insertApplication(
            ApplicationEntity(
                id = UUID.randomUUID().toString(),
                businessName = businessName.trim(),
                ownerName = ownerName.trim(),
                phone = phone.trim(),
                email = email.trim(),
                businessType = businessType,
                serviceCategory = serviceCategory.trim(),
                serviceArea = serviceArea.trim(),
                avgOrderValue = avgOrderValue.trim(),
                monthlyInquiries = monthlyInquiries.trim(),
                teamSize = teamSize.trim(),
                mainProblem = mainProblem.trim(),
                wantsOpportunityCredit = wantsOpportunityCredit,
                preferredContact = preferredContact,
                intent = intent,
                serviceSlug = serviceSlug
            )
        )
        return Result.success(Unit)
    }

    suspend fun logError(source: String, message: String) {
        dao.insertErrorLog(
            ErrorLogEntity(
                id = UUID.randomUUID().toString(),
                source = source,
                message = message.take(400)
            )
        )
    }
}
