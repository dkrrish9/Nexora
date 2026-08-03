package com.example.nexora.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalLanguage = staticCompositionLocalOf { "en" }

object Translator {
    private val englishToHindi = mapOf(
        // Navigation & Titles
        "Home" to "होम",
        "Academics" to "अकादमिक",
        "Clubs" to "क्लब",
        "Events" to "इवेंट्स",
        "Calendar" to "कैलेंडर",
        "Community" to "कम्युनिटी",
        "Settings" to "सेटिंग्स",
        "Profile" to "प्रोफाइल",
        "Dashboard" to "डैशबोर्ड",
        "Acads" to "अकादमिक",
        "Social" to "कम्युनिटी",
        "Res" to "संसाधन",
        
        // Home Screen
        "Personal Details" to "व्यक्तिगत विवरण",
        "Academic Snapshot" to "अकादमिक सारांश",
        "Attendance" to "उपस्थिति",
        "CGPA" to "सीजीपीए",
        "Clubs & Societies" to "क्लब और सोसायटियां",
        "Explore Clubs" to "क्लबों की खोज करें",
        "My Clubs" to "मेरे क्लब",
        "Recruitment" to "भर्ती",
        "Upcoming Events" to "आगामी इवेंट्स",
        "Registered Events" to "पंजीकृत इवेंट्स",
        "All Events" to "सभी इवेंट्स",
        
        // Academics & Calendar
        "Subjects" to "विषय",
        "Assignments" to "असाइनमेंट",
        "Exams" to "परीक्षाएं",
        "Holidays" to "छुट्टियां",
        "Personal Tasks" to "व्यक्तिगत कार्य",
        
        // Community
        "Campus Forum" to "कैंपस फोरम",
        "Discussions" to "चर्चाएं",
        "Lost & Found" to "खोया-पाया",
        "Team Finder" to "टीम खोजें",
        "Marketplace" to "मार्केटप्लेस",
        "Reputation" to "प्रतिष्ठा",
        "Classmates" to "सहपाठी",
        
        // Settings Categories
        "Appearance" to "सजावट",
        "Language" to "भाषा",
        "Downloads" to "डाउनलोड",
        "Privacy" to "गोपनीयता",
        "Notifications" to "सूचनाएं",
        "Account" to "अकाउंट",
        "Storage" to "स्टोरेज",
        "Accessibility" to "पहुंच",
        "About Nexora" to "नेक्सोरा के बारे में",
        
        // Subtitles
        "Customize themes and colors" to "थीम और रंग कस्टमाइज़ करें",
        "Choose your language" to "अपनी भाषा चुनें",
        "Manage downloads" to "डाउनलोड प्रबंधित करें",
        "Control your profile visibility" to "अपनी प्रोफाइल गोपनीयता नियंत्रित करें",
        "Notification settings" to "सूचनाएं सेटिंग्स",
        "Manage accounts and security" to "अकाउंट और सुरक्षा प्रबंधित करें",
        "Database and cache sizes" to "डेटाबेस और कैश का आकार",
        "Accessibility controls" to "पहुंच-योग्यता नियंत्रण",
        "App info and licenses" to "ऐप जानकारी और लाइसेंस",
        
        // Actions
        "Save" to "सहेजें",
        "Cancel" to "रद्द करें",
        "Confirm" to "पुष्टि करें",
        "Search" to "खोजें",
        "Sort by" to "सॉर्ट करें",
        "Delete" to "हटाएं",
        "Delete All" to "सभी हटाएं",
        "Clear Cache" to "कैश साफ करें",
        "Sign Out" to "साइन आउट"
    )

    fun translate(text: String, lang: String): String {
        if (lang == "hi") {
            return englishToHindi[text] ?: text
        }
        return text
    }
}

@Composable
fun String.localized(): String {
    val lang = LocalLanguage.current
    return Translator.translate(this, lang)
}

fun String.localized(lang: String): String {
    return Translator.translate(this, lang)
}
