package com.example.callblocker.model

enum class RuleType {
    EXACT,
    PREFIX
}

enum class RejectionMode {
    REJECT,
    SILENT_MUTE
}

data class BlockRule(
    val id: String,
    val pattern: String,
    val type: RuleType,
    val label: String = ""
)

data class WhitelistEntry(
    val id: String,
    val pattern: String,
    val isPrefix: Boolean = false,
    val label: String = ""
)

data class BlockedCallLog(
    val id: String,
    val number: String,
    val timestamp: Long,
    val reason: String,
    val label: String = ""
)

data class BlockerSettings(
    val isEnabled: Boolean = true,
    val blockAllExceptWhitelist: Boolean = false,
    val blockPrivateHidden: Boolean = true,
    val allowSavedContacts: Boolean = true,
    val rejectionMode: RejectionMode = RejectionMode.REJECT
)

data class ContactItem(
    val name: String,
    val number: String
)

data class CallHistoryItem(
    val name: String,
    val number: String,
    val timestamp: Long
)

data class BlockerStats(
    val total: Int = 0,
    val today: Int = 0,
    val thisWeek: Int = 0,
    val byPrefix: Int = 0,
    val byExact: Int = 0,
    val byHidden: Int = 0
)
