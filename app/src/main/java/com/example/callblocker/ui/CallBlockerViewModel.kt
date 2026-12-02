package com.example.callblocker.ui

import android.app.Application
import android.app.role.RoleManager
import android.content.Context
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import com.example.callblocker.data.CallBlockerRepository
import com.example.callblocker.model.BlockRule
import com.example.callblocker.model.BlockedCallLog
import com.example.callblocker.model.BlockerSettings
import com.example.callblocker.model.BlockerStats
import com.example.callblocker.model.CallHistoryItem
import com.example.callblocker.model.ContactItem
import com.example.callblocker.model.RejectionMode
import com.example.callblocker.model.RuleType
import com.example.callblocker.model.WhitelistEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CallBlockerUiState(
    val settings: BlockerSettings = BlockerSettings(),
    val blockRules: List<BlockRule> = emptyList(),
    val whitelist: List<WhitelistEntry> = emptyList(),
    val blockedLogs: List<BlockedCallLog> = emptyList(),
    val stats: BlockerStats = BlockerStats(),
    val contactsList: List<ContactItem> = emptyList(),
    val callHistoryList: List<CallHistoryItem> = emptyList(),
    val isRoleGranted: Boolean = false
)

class CallBlockerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CallBlockerRepository(application)
    private val _uiState = MutableStateFlow(CallBlockerUiState())
    val uiState: StateFlow<CallBlockerUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun refresh() {
        loadData()
    }

    private fun loadData() {
        val context = getApplication<Application>()
        val isGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            roleManager?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true
        } else {
            true
        }

        val settings = repository.getSettings()
        val rules = repository.getBlockRules()
        val whitelist = repository.getWhitelist()
        val logs = repository.getBlockedLogs()
        val stats = repository.getBlockerStats()

        _uiState.update {
            it.copy(
                settings = settings,
                blockRules = rules,
                whitelist = whitelist,
                blockedLogs = logs,
                stats = stats,
                isRoleGranted = isGranted
            )
        }
    }

    fun loadPickersData() {
        val context = getApplication<Application>()
        val contacts = repository.getContactsList()
        val history = repository.getCallHistoryList()
        _uiState.update {
            it.copy(
                contactsList = contacts,
                callHistoryList = history
            )
        }
    }

    fun toggleEnabled(enabled: Boolean) {
        val updated = repository.getSettings().copy(isEnabled = enabled)
        repository.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun toggleWhitelistOnly(whitelistOnly: Boolean) {
        val updated = repository.getSettings().copy(blockAllExceptWhitelist = whitelistOnly)
        repository.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun toggleBlockHidden(blockHidden: Boolean) {
        val updated = repository.getSettings().copy(blockPrivateHidden = blockHidden)
        repository.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun toggleAllowSavedContacts(allow: Boolean) {
        val updated = repository.getSettings().copy(allowSavedContacts = allow)
        repository.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun updateRejectionMode(mode: RejectionMode) {
        val updated = repository.getSettings().copy(rejectionMode = mode)
        repository.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun addBlockRule(pattern: String, type: RuleType, label: String) {
        if (pattern.isBlank()) return
        val rule = BlockRule(
            id = System.currentTimeMillis().toString(),
            pattern = pattern.trim(),
            type = type,
            label = label.ifBlank { if (type == RuleType.PREFIX) "Prefix rule" else "Block number" }
        )
        repository.addBlockRule(rule)
        loadData()
    }

    fun updateBlockRule(rule: BlockRule) {
        if (rule.pattern.isBlank()) return
        repository.addBlockRule(rule)
        loadData()
    }

    fun removeBlockRule(id: String) {
        repository.removeBlockRule(id)
        loadData()
    }

    fun addWhitelistEntry(pattern: String, isPrefix: Boolean, label: String) {
        if (pattern.isBlank()) return
        val entry = WhitelistEntry(
            id = System.currentTimeMillis().toString(),
            pattern = pattern.trim(),
            isPrefix = isPrefix,
            label = label.ifBlank { if (isPrefix) "Allowed Prefix" else "Allowed Number" }
        )
        repository.addWhitelistEntry(entry)
        loadData()
    }

    fun updateWhitelistEntry(entry: WhitelistEntry) {
        if (entry.pattern.isBlank()) return
        repository.addWhitelistEntry(entry)
        loadData()
    }

    fun removeWhitelistEntry(id: String) {
        repository.removeWhitelistEntry(id)
        loadData()
    }

    fun clearLogs() {
        repository.clearBlockedLogs()
        loadData()
    }

    fun exportBackupJson(): String {
        return repository.exportBackupJson()
    }

    fun importBackupJson(jsonString: String): Boolean {
        val success = repository.importBackupJson(jsonString)
        if (success) {
            loadData()
        }
        return success
    }
}
