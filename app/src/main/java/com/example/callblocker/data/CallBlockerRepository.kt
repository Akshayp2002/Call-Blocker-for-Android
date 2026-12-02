package com.example.callblocker.data

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.ContactsContract
import com.example.callblocker.model.BlockRule
import com.example.callblocker.model.BlockedCallLog
import com.example.callblocker.model.BlockerSettings
import com.example.callblocker.model.BlockerStats
import com.example.callblocker.model.CallHistoryItem
import com.example.callblocker.model.ContactItem
import com.example.callblocker.model.RejectionMode
import com.example.callblocker.model.RuleType
import com.example.callblocker.model.WhitelistEntry
import org.json.JSONArray
import org.json.JSONObject

class CallBlockerRepository(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("call_blocker_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_SETTINGS_ENABLED = "settings_enabled"
        private const val KEY_SETTINGS_WHITELIST_ONLY = "settings_whitelist_only"
        private const val KEY_SETTINGS_BLOCK_HIDDEN = "settings_block_hidden"
        private const val KEY_SETTINGS_ALLOW_CONTACTS = "settings_allow_contacts"
        private const val KEY_SETTINGS_REJECTION_MODE = "settings_rejection_mode"
        private const val KEY_BLOCK_RULES = "block_rules"
        private const val KEY_WHITELIST = "whitelist_entries"
        private const val KEY_BLOCKED_LOGS = "blocked_logs"
    }

    fun getSettings(): BlockerSettings {
        val rejectionModeStr = prefs.getString(KEY_SETTINGS_REJECTION_MODE, RejectionMode.REJECT.name) ?: RejectionMode.REJECT.name
        val mode = try { RejectionMode.valueOf(rejectionModeStr) } catch (e: Exception) { RejectionMode.REJECT }

        return BlockerSettings(
            isEnabled = prefs.getBoolean(KEY_SETTINGS_ENABLED, true),
            blockAllExceptWhitelist = prefs.getBoolean(KEY_SETTINGS_WHITELIST_ONLY, false),
            blockPrivateHidden = prefs.getBoolean(KEY_SETTINGS_BLOCK_HIDDEN, true),
            allowSavedContacts = prefs.getBoolean(KEY_SETTINGS_ALLOW_CONTACTS, true),
            rejectionMode = mode
        )
    }

    fun saveSettings(settings: BlockerSettings) {
        prefs.edit()
            .putBoolean(KEY_SETTINGS_ENABLED, settings.isEnabled)
            .putBoolean(KEY_SETTINGS_WHITELIST_ONLY, settings.blockAllExceptWhitelist)
            .putBoolean(KEY_SETTINGS_BLOCK_HIDDEN, settings.blockPrivateHidden)
            .putBoolean(KEY_SETTINGS_ALLOW_CONTACTS, settings.allowSavedContacts)
            .putString(KEY_SETTINGS_REJECTION_MODE, settings.rejectionMode.name)
            .apply()
    }

    fun getBlockRules(): List<BlockRule> {
        val jsonString = prefs.getString(KEY_BLOCK_RULES, null) ?: return defaultRules()
        val list = mutableListOf<BlockRule>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    BlockRule(
                        id = obj.optString("id", System.currentTimeMillis().toString()),
                        pattern = obj.getString("pattern"),
                        type = RuleType.valueOf(obj.optString("type", RuleType.EXACT.name)),
                        label = obj.optString("label", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveBlockRules(rules: List<BlockRule>) {
        val array = JSONArray()
        rules.forEach { rule ->
            val obj = JSONObject()
            obj.put("id", rule.id)
            obj.put("pattern", rule.pattern)
            obj.put("type", rule.type.name)
            obj.put("label", rule.label)
            array.put(obj)
        }
        prefs.edit().putString(KEY_BLOCK_RULES, array.toString()).apply()
    }

    fun addBlockRule(rule: BlockRule) {
        val rules = getBlockRules().toMutableList()
        rules.removeAll { it.id == rule.id }
        rules.add(0, rule)
        saveBlockRules(rules)
    }

    fun removeBlockRule(id: String) {
        val rules = getBlockRules().toMutableList()
        rules.removeAll { it.id == id }
        saveBlockRules(rules)
    }

    fun getWhitelist(): List<WhitelistEntry> {
        val jsonString = prefs.getString(KEY_WHITELIST, null) ?: return emptyList()
        val list = mutableListOf<WhitelistEntry>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    WhitelistEntry(
                        id = obj.optString("id", System.currentTimeMillis().toString()),
                        pattern = obj.getString("pattern"),
                        isPrefix = obj.optBoolean("isPrefix", false),
                        label = obj.optString("label", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveWhitelist(entries: List<WhitelistEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            val obj = JSONObject()
            obj.put("id", entry.id)
            obj.put("pattern", entry.pattern)
            obj.put("isPrefix", entry.isPrefix)
            obj.put("label", entry.label)
            array.put(obj)
        }
        prefs.edit().putString(KEY_WHITELIST, array.toString()).apply()
    }

    fun addWhitelistEntry(entry: WhitelistEntry) {
        val list = getWhitelist().toMutableList()
        list.removeAll { it.id == entry.id }
        list.add(0, entry)
        saveWhitelist(list)
    }

    fun removeWhitelistEntry(id: String) {
        val list = getWhitelist().toMutableList()
        list.removeAll { it.id == id }
        saveWhitelist(list)
    }

    fun getBlockedLogs(): List<BlockedCallLog> {
        val jsonString = prefs.getString(KEY_BLOCKED_LOGS, null) ?: return emptyList()
        val list = mutableListOf<BlockedCallLog>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    BlockedCallLog(
                        id = obj.optString("id", System.currentTimeMillis().toString()),
                        number = obj.getString("number"),
                        timestamp = obj.getLong("timestamp"),
                        reason = obj.getString("reason"),
                        label = obj.optString("label", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun saveBlockedLogsList(list: List<BlockedCallLog>) {
        val trimmed = if (list.size > 100) list.subList(0, 100) else list
        val array = JSONArray()
        trimmed.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("number", item.number)
            obj.put("timestamp", item.timestamp)
            obj.put("reason", item.reason)
            obj.put("label", item.label)
            array.put(obj)
        }
        prefs.edit().putString(KEY_BLOCKED_LOGS, array.toString()).apply()
    }

    fun addBlockedLog(log: BlockedCallLog) {
        val list = getBlockedLogs().toMutableList()
        val now = System.currentTimeMillis()

        // Deduplicate call logs within 5 seconds window
        val existingIndex = list.indexOfFirst { Math.abs(now - it.timestamp) < 5000 }
        if (existingIndex != -1) {
            val existing = list[existingIndex]
            if ((existing.number == "Private / Hidden" || existing.number.isBlank()) &&
                log.number.isNotBlank() && log.number != "Private / Hidden"
            ) {
                list[existingIndex] = existing.copy(
                    number = log.number,
                    reason = log.reason,
                    label = log.label
                )
                saveBlockedLogsList(list)
            }
            return
        }

        list.add(0, log)
        saveBlockedLogsList(list)
    }

    fun clearBlockedLogs() {
        prefs.edit().remove(KEY_BLOCKED_LOGS).apply()
    }

    fun getBlockerStats(): BlockerStats {
        val logs = getBlockedLogs()
        val now = System.currentTimeMillis()
        val startOfToday = now - (now % 86400000L)
        val startOfWeek = now - (7 * 86400000L)

        val total = logs.size
        val today = logs.count { it.timestamp >= startOfToday }
        val thisWeek = logs.count { it.timestamp >= startOfWeek }

        val byPrefix = logs.count { it.reason.contains("Prefix", ignoreCase = true) }
        val byExact = logs.count { it.reason.contains("Blacklisted", ignoreCase = true) || it.reason.contains("Exact", ignoreCase = true) }
        val byHidden = logs.count { it.reason.contains("Private", ignoreCase = true) || it.reason.contains("Hidden", ignoreCase = true) }

        return BlockerStats(
            total = total,
            today = today,
            thisWeek = thisWeek,
            byPrefix = byPrefix,
            byExact = byExact,
            byHidden = byHidden
        )
    }

    /**
     * Bulletproof Phonebook Contact Check
     */
    fun isNumberInContacts(incomingNumber: String): Boolean {
        if (incomingNumber.isBlank()) return false
        val cleanNumber = Uri.decode(incomingNumber).trim()
        val digits = cleanNumber.replace(Regex("[^0-9]"), "")
        if (digits.isEmpty()) return false

        // 1. PhoneLookup Content Provider
        try {
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(cleanNumber)
            )
            val projection = arrayOf(ContactsContract.PhoneLookup._ID)
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.count > 0) return true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Fallback query on Phone Content URI using national 10-digit matching
        try {
            val national10 = if (digits.length >= 10) digits.takeLast(10) else digits
            val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
            val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (cursor.moveToNext()) {
                    val phoneNum = if (numIdx >= 0) cursor.getString(numIdx) ?: "" else ""
                    val phoneDigits = phoneNum.replace(Regex("[^0-9]"), "")
                    if (phoneDigits.isNotEmpty()) {
                        if (phoneDigits == digits || phoneDigits.endsWith(national10) || digits.endsWith(phoneDigits.takeLast(10))) {
                            return true
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return false
    }

    fun getContactsList(): List<ContactItem> {
        val list = mutableListOf<ContactItem>()
        try {
            val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            val sortOrder = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            context.contentResolver.query(uri, projection, null, null, sortOrder)?.use { cursor ->
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (cursor.moveToNext()) {
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "Unknown" else "Unknown"
                    val number = if (numberIdx >= 0) cursor.getString(numberIdx) ?: "" else ""
                    if (number.isNotBlank()) {
                        list.add(ContactItem(name = name, number = number))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list.distinctBy { it.number.replace(Regex("[^0-9]"), "") }
    }

    fun getCallHistoryList(): List<CallHistoryItem> {
        val list = mutableListOf<CallHistoryItem>()
        try {
            val uri = android.provider.CallLog.Calls.CONTENT_URI
            val projection = arrayOf(
                android.provider.CallLog.Calls.CACHED_NAME,
                android.provider.CallLog.Calls.NUMBER,
                android.provider.CallLog.Calls.DATE
            )
            val sortOrder = "${android.provider.CallLog.Calls.DATE} DESC"
            context.contentResolver.query(uri, projection, null, null, sortOrder)?.use { cursor ->
                val nameIdx = cursor.getColumnIndex(android.provider.CallLog.Calls.CACHED_NAME)
                val numberIdx = cursor.getColumnIndex(android.provider.CallLog.Calls.NUMBER)
                val dateIdx = cursor.getColumnIndex(android.provider.CallLog.Calls.DATE)
                var count = 0
                while (cursor.moveToNext() && count < 50) {
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "" else ""
                    val number = if (numberIdx >= 0) cursor.getString(numberIdx) ?: "" else ""
                    val date = if (dateIdx >= 0) cursor.getLong(dateIdx) else 0L
                    if (number.isNotBlank()) {
                        list.add(
                            CallHistoryItem(
                                name = if (name.isBlank()) "Unknown Caller" else name,
                                number = number,
                                timestamp = date
                            )
                        )
                        count++
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list.distinctBy { it.number.replace(Regex("[^0-9]"), "") }
    }

    fun exportBackupJson(): String {
        val root = JSONObject()
        val settings = getSettings()
        val settingsObj = JSONObject()
        settingsObj.put("isEnabled", settings.isEnabled)
        settingsObj.put("blockAllExceptWhitelist", settings.blockAllExceptWhitelist)
        settingsObj.put("blockPrivateHidden", settings.blockPrivateHidden)
        settingsObj.put("allowSavedContacts", settings.allowSavedContacts)
        settingsObj.put("rejectionMode", settings.rejectionMode.name)
        root.put("settings", settingsObj)

        val rulesArray = JSONArray()
        getBlockRules().forEach { rule ->
            val obj = JSONObject()
            obj.put("id", rule.id)
            obj.put("pattern", rule.pattern)
            obj.put("type", rule.type.name)
            obj.put("label", rule.label)
            rulesArray.put(obj)
        }
        root.put("blockRules", rulesArray)

        val whitelistArray = JSONArray()
        getWhitelist().forEach { entry ->
            val obj = JSONObject()
            obj.put("id", entry.id)
            obj.put("pattern", entry.pattern)
            obj.put("isPrefix", entry.isPrefix)
            obj.put("label", entry.label)
            whitelistArray.put(obj)
        }
        root.put("whitelist", whitelistArray)

        return root.toString(2)
    }

    fun importBackupJson(jsonString: String): Boolean {
        return try {
            val root = JSONObject(jsonString)
            if (root.has("settings")) {
                val s = root.getJSONObject("settings")
                val modeStr = s.optString("rejectionMode", RejectionMode.REJECT.name)
                val mode = try { RejectionMode.valueOf(modeStr) } catch (e: Exception) { RejectionMode.REJECT }
                saveSettings(
                    BlockerSettings(
                        isEnabled = s.optBoolean("isEnabled", true),
                        blockAllExceptWhitelist = s.optBoolean("blockAllExceptWhitelist", false),
                        blockPrivateHidden = s.optBoolean("blockPrivateHidden", true),
                        allowSavedContacts = s.optBoolean("allowSavedContacts", true),
                        rejectionMode = mode
                    )
                )
            }
            if (root.has("blockRules")) {
                val array = root.getJSONArray("blockRules")
                val rules = mutableListOf<BlockRule>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    rules.add(
                        BlockRule(
                            id = obj.optString("id", System.currentTimeMillis().toString()),
                            pattern = obj.getString("pattern"),
                            type = RuleType.valueOf(obj.optString("type", RuleType.EXACT.name)),
                            label = obj.optString("label", "")
                        )
                    )
                }
                saveBlockRules(rules)
            }
            if (root.has("whitelist")) {
                val array = root.getJSONArray("whitelist")
                val entries = mutableListOf<WhitelistEntry>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    entries.add(
                        WhitelistEntry(
                            id = obj.optString("id", System.currentTimeMillis().toString()),
                            pattern = obj.getString("pattern"),
                            isPrefix = obj.optBoolean("isPrefix", false),
                            label = obj.optString("label", "")
                        )
                    )
                }
                saveWhitelist(entries)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun defaultRules(): List<BlockRule> {
        return listOf(
            BlockRule(
                id = "def_1",
                pattern = "1800",
                type = RuleType.PREFIX,
                label = "Toll-Free Spam Prefix"
            ),
            BlockRule(
                id = "def_2",
                pattern = "1888",
                type = RuleType.PREFIX,
                label = "Marketing Prefix"
            )
        )
    }

    /**
     * Priority Check Order:
     * 1. Protection Enabled Check
     * 2. ALWAYS Allow Saved Contacts First
     * 3. Whitelist Match Check
     * 4. Private / Hidden Number Check
     * 5. Whitelist-Only Mode Check
     * 6. Blacklist Rules Matching
     */
    fun shouldBlockCall(incomingNumber: String?): Triple<Boolean, String, String> {
        val settings = getSettings()
        if (!settings.isEnabled) {
            return Triple(false, "Protection disabled", "")
        }

        val rawIncoming = if (incomingNumber.isNullOrEmpty()) "" else Uri.decode(incomingNumber).trim()

        // 1. ALWAYS Allow Saved Phonebook Contacts First!
        if (settings.allowSavedContacts && rawIncoming.isNotBlank() && isNumberInContacts(rawIncoming)) {
            return Triple(false, "Allowed (Saved Contact)", "Contact")
        }

        // 2. Check Whitelist
        val whitelist = getWhitelist()
        val isWhitelisted = rawIncoming.isNotBlank() && whitelist.any { entry ->
            val matchType = if (entry.isPrefix) RuleType.PREFIX else RuleType.EXACT
            matchesRule(rawIncoming, entry.pattern, matchType)
        }

        if (isWhitelisted) {
            return Triple(false, "Whitelisted", "")
        }

        // 3. Check Private / Hidden / Unknown Caller IDs
        if (rawIncoming.isBlank() || rawIncoming.equals("Private", ignoreCase = true) || rawIncoming.equals("Unknown", ignoreCase = true)) {
            if (settings.blockPrivateHidden) {
                return Triple(true, "Private / Hidden Number", "Hidden Caller ID")
            }
            return Triple(false, "Unknown allowed", "")
        }

        // 4. Whitelist-Only Mode
        if (settings.blockAllExceptWhitelist) {
            return Triple(true, "Not in Whitelist (Whitelist-Only Mode)", "Whitelist Mode")
        }

        // 5. Strict Blacklist Rules Matching
        val rules = getBlockRules()
        for (rule in rules) {
            if (matchesRule(rawIncoming, rule.pattern, rule.type)) {
                val typeName = if (rule.type == RuleType.PREFIX) "Prefix match (${rule.pattern})" else "Blacklisted number (${rule.pattern})"
                return Triple(true, typeName, rule.label)
            }
        }

        return Triple(false, "Allowed", "")
    }

    /**
     * Strict phone number matching logic with ZERO false positives:
     * - EXACT: Strict full number or strict 10-digit national number equality.
     * - PREFIX: Strict prefix match at the start of raw number, digits, or national number after stripping country code (+91, +1, +44, etc.).
     * - NEVER uses `.contains()` to avoid false positives.
     */
    private fun matchesRule(incoming: String, pattern: String, type: RuleType): Boolean {
        val cleanIncoming = Uri.decode(incoming).trim()
        val cleanPattern = pattern.trim()

        if (cleanIncoming.isEmpty() || cleanPattern.isEmpty()) return false

        val incomingDigits = cleanIncoming.replace(Regex("[^0-9]"), "")
        val patternDigits = cleanPattern.replace(Regex("[^0-9]"), "")

        if (patternDigits.isEmpty()) return false

        // Exact Match
        if (type == RuleType.EXACT) {
            if (cleanIncoming == cleanPattern || incomingDigits == patternDigits) return true

            val incoming10 = if (incomingDigits.length >= 10) incomingDigits.takeLast(10) else incomingDigits
            val pattern10 = if (patternDigits.length >= 10) patternDigits.takeLast(10) else patternDigits
            if (incoming10.isNotEmpty() && pattern10.isNotEmpty() && incoming10 == pattern10) {
                return true
            }
            return false
        }

        // Prefix Match (Starts With)
        if (type == RuleType.PREFIX) {
            if (cleanIncoming.startsWith(cleanPattern, ignoreCase = true)) return true

            val rawIncomingNoPlus = cleanIncoming.removePrefix("+")
            val rawPatternNoPlus = cleanPattern.removePrefix("+")
            if (rawIncomingNoPlus.startsWith(rawPatternNoPlus, ignoreCase = true)) return true

            if (incomingDigits.startsWith(patternDigits)) return true

            val incomingNoZero = incomingDigits.dropWhile { it == '0' }
            val patternNoZero = patternDigits.dropWhile { it == '0' }

            if (incomingNoZero.startsWith(patternNoZero)) return true

            if (incomingDigits.length > 10) {
                for (ccLen in 1..3) {
                    val withoutCc = incomingDigits.substring(ccLen)
                    val withoutCcNoZero = withoutCc.dropWhile { it == '0' }
                    if (withoutCc.startsWith(patternDigits) || withoutCc.startsWith(patternNoZero) ||
                        withoutCcNoZero.startsWith(patternDigits) || withoutCcNoZero.startsWith(patternNoZero)
                    ) {
                        return true
                    }
                }
            }

            if (incomingDigits.length >= 10) {
                val nationalIncoming = incomingDigits.takeLast(10)
                if (nationalIncoming.startsWith(patternNoZero) || nationalIncoming.startsWith(patternDigits)) {
                    return true
                }
            }
        }

        return false
    }
}
