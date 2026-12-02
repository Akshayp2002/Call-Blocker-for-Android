# 🛡️ Call Blocker - Modern Call Screening & Spam Shield

A modern, fast, and feature-rich Android call blocking application built with **Jetpack Compose**, **Material 3**, and Android's official **CallScreeningService** API.

---
<img width="2912" height="1440" alt="Gemini_Generated_Image_xnn8alxnn8alxnn8" src="https://github.com/user-attachments/assets/0389113e-31ae-400b-be7f-fd836abebfa3" />

## 🌟 Key Features

### 🛡️ Smart Call Blocking Engine
- **Prefix Matching ("Starts With")**: Block calls starting with specific country codes, area codes, or toll-free prefixes (e.g., `+1800`, `1888`, `099`, `7034`).
- **Exact Number Matching**: Block specific individual numbers.
- **Allow Saved Contacts (Priority Protection)**: Unconditionally allow calls from anyone saved in your phone's address book so friends and family are never accidentally blocked.
- **Block Private & Hidden Numbers**: One-tap toggle to automatically reject calls with no caller ID, hidden numbers, or private callers.
- **Whitelist & Whitelist-Only Mode**:
  - Maintain a list of allowed numbers/prefixes.
  - **"Block All Except Whitelist" Mode**: Reject all incoming calls except those explicitly whitelisted.

### ⚙️ Customizable Blocking Actions
- **Reject & Hang Up**: Disallows and ends the incoming call immediately.
- **Silent Mute**: Silences the ringer without hanging up or letting the caller know they were blocked.

### 📊 Protection Analytics & Visual Charts
- **Real-Time Counters**: Track calls blocked **Today**, **This Week**, and **Total All-Time**.
- **Visual Breakdown Bar**: See percentages of calls blocked by **Prefix rules**, **Exact rules**, and **Hidden/Private Caller IDs**.

### 🔔 Instant System Notifications
- Receive real-time Android notifications whenever a call is rejected (e.g., *"Call Blocked: +18005550199 (Prefix match (1800))"*).
- Tap the notification to jump straight to the **Call Logs** screen.

### 💾 Backup & Restore (JSON)
- **Export Backup**: Generate a clean JSON backup string of your settings, block rules, and whitelist entries with a 1-tap **Copy JSON** button.
- **Restore Backup**: Paste any exported JSON backup to restore your rules instantly.

### 📇 Quick Contacts & Recent Calls Picker
- **Pick from Contacts**: Add numbers directly from your phonebook without typing.
- **Pick from Call History**: Select recent incoming callers from your call log to block or allow in one tap.

### ✏️ Editable Rule Lists
- Easily update or edit any rule in your **Block List** or **Whitelist** at any time.

---

## 🎨 UI & Design Highlights

- **Material 3 Light Blue Palette**: Fresh, modern light-blue theme in Light Mode and rich contrast in Dark Mode.
- **Google Phone Style Launcher Icon**: Features a blue dialer adaptive icon with **Android 13+ Material You Dual-Color / Themed Icon** support (`monochrome`).
- **Collapsible Advanced Options**: Advanced settings (Rejection Action & Backup/Restore) are tucked inside a clean, expandable card to keep the home screen uncluttered.
- **Keypad Optimization**: Automatic Phone Keypad on number fields and Text Keyboard on label/note fields.

---

## 🏗️ System Architecture

- **Primary Engine**: `CallScreeningServiceImpl` extending `android.telecom.CallScreeningService` (API 29+).
- **Fallback Engine**: `CallBlockerReceiver` listening to `TelephonyManager.ACTION_PHONE_STATE_CHANGED` for OEM compatibility (Samsung, Xiaomi, OPPO, OnePlus).
- **Storage**: Fast, lightweight `SharedPreferences` persistence with JSON serialization and zero heavy 3rd-party dependencies.
- **UI Framework**: 100% Declarative **Jetpack Compose** with Material 3 components.

---

## 📱 Required Permissions

- `android.permission.BIND_SCREENING_SERVICE` (Call Screening Service)
- `android.permission.READ_PHONE_STATE` (Call state detection)
- `android.permission.READ_CALL_LOG` (Call log history picker)
- `android.permission.ANSWER_PHONE_CALLS` (Ending calls on fallback)
- `android.permission.READ_CONTACTS` (Phonebook contact matching)
- `android.permission.POST_NOTIFICATIONS` (Android 13+ notification alerts)

---

## 🧪 Testing Instructions

### 1. Grant Call Screening Role
Open the app and tap **Enable Screener Role** on the top banner (or go to Android **Settings** → **Apps** → **Default Apps** → **Caller ID & Spam app** → Select **Call Blocker**).

### 2. Test via ADB Shell (Android Emulator or Device)
Set Call Blocker as active screener:
```bash
adb shell telecom set-test-call-screening-app com.example.callblocker
```

Simulate an incoming call on emulator:
```bash
adb shell gsm call +18005550199
```

---

## 📦 APK File Location

The compiled, ready-to-share APK is located at:
```
CallBlocker/CallBlocker.apk
```
