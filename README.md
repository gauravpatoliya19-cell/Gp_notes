# 📝 GP_notes - Secure Modern Android Notes App

**GP_notes** is a production-grade, 100% Kotlin Android application built with modern **Jetpack Compose (Material 3)**, **Room Database**, and **Enterprise Data Security (AES-256 GCM + Biometrics)**.

---

## 🚀 Ready-to-Install Binaries

Both APK and AAB build targets have been successfully compiled:
* **APK (Ready to install on any Android phone)**:
  `C:\notes\binaries\GP_notes.apk`
* **AAB (Android App Bundle for Google Play Store upload)**:
  `C:\notes\binaries\GP_notes.aab`

---

## 🌟 Key Features Inspired by Your Demo Images

### 1. 📂 Folders & Styles (Matching Image 1)
* **Tab-like Colored Folder Cards**:
  * ⭐ `IMPORTANT` (Soft Pink)
  * 💼 `Work Notes` (Orange)
  * 👶 `Kids Stuff` (Yellow)
  * 🍴 `Recipes` (Gold)
  * 🛍️ `Shopping List` (Soft Green)
  * 📖 `To Read` (Soft Purple)
  * 🔑 `Password Hints` (Encrypted / Grey)
  * 📁 `Misc / General` (White)
* **Live Note Counts**: Dynamic count badges displaying the real-time number of notes in each folder.
* **Lined Paper Notepad Editor**: Ruled paper lines background toggle for an authentic notepad experience.

### 2. 📱 Samsung Notes Navigation Drawer (Matching Image 2)
* **Side Drawer Menu**:
  * Settings gear icon with notification dot.
  * `All notes` with total notes counter.
  * `Shared notes` with BETA badge.
  * `Recycle bin` with trash counter.
  * `Folders` list with count per folder.
  * `Manage folders` pill button to dynamically create custom folders.

### 3. 🌙 Samsung Notes Dark Grid View (Matching Image 3)
* **2-Column Dark Grid Layout**:
  * Preview of note code/text directly inside the card.
  * Note title underneath each card (`Text note 12/10`).
  * Formatted date underneath (`12 Oct`).
  * Grouped chronologically by months (`PINNED`, `Today`, `Sept`, `Aug`, etc.).
  * Top navigation bar with Hamburger menu, PDF export icon, Search, and 3-dots.
  * Bottom-right Floating Action Button (FAB) with pencil icon.

---

## 🔒 Enterprise Data Security Features

1. **Hardware-Backed AES-256 GCM Encryption**:
   * Uses `AndroidKeyStore` to generate and safeguard hardware encryption keys.
   * Locked notes have their text fully encrypted in the database using AES/GCM/NoPadding with 128-bit authentication tags.
2. **Biometric Authentication (Fingerprint & Face ID)**:
   * Uses `androidx.biometric.BiometricPrompt`.
   * Unlocks protected notes and folders instantly with your fingerprint or face recognition.
3. **Master PIN Protection**:
   * Salted SHA-256 master PIN fallback if biometric hardware is unavailable.
4. **Screenshot & Recording Protection (`FLAG_SECURE`)**:
   * Built-in security toggle to block screen capture, screen recording, and hide note preview in the Android recent apps task switcher.

---

## 💬 Dynamic Pop Messages & Dialogs

* **Dynamic Pop Message Dialog**: Custom animated popups with state-based icons (`SUCCESS`, `INFO`, `WARNING`, `ERROR`, `CONFIRM`).
* **Dynamic Quick Actions Pop Menu**: Pin/Unpin, Lock/Unlock with Biometrics, Color Picker, Note Stats, Share, and Delete.
* **Dynamic Folder Creator Popup**: Add custom folders with custom icons and pastel colors.
* **Dynamic PIN Pop Dialog**: Secure modal dialog for PIN setup and verification.
* **Dynamic Note Stats Popup**: Word count, character count, lines, and estimated reading time.

---

## 🛠️ Build Commands (Using Terminal)

```powershell
# Navigate to workspace
cd C:\notes

# Assemble Debug APK:
.\gradlew assembleDebug

# Build Android App Bundle (AAB):
.\gradlew bundleDebug
```
