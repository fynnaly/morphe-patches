package app.morphe.patches.alquran

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode

/**
 * Analytics & Telemetry Blocker for Al-Quran Indonesia
 * Target: com.andi.alquran.id v3.1.76 (376)
 * Blocks all user tracking, analytics, and crash reporting
 */

val alquranTrackingBlocker = bytecodePatch(
    name = "Block analytics & telemetry",
    description = "Blocks all user tracking, analytics, and crash reporting",
    compatibleWith = "alquran-v3.1.76"
) {

    execute {
        // Firebase Analytics events - block logEvent with common strings
        val faFingerprint = object : Fingerprint(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "logEvent",
            returnType = "V"
        )
        faFingerprint.method.addInstructions(0, "return-void")
        
        // Crash reporting bypass
        val crashReportFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/CrashReport;",
            name = "reportCrash",
            returnType = "V"
        )
        crashReportFingerprint.method.addInstructions(0, "return-void")
        
        // Usage statistics sending
        val statsFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/analytics/StatsSender;",
            name = "sendStats",
            returnType = "V"
        )
        statsFingerprint.method.addInstructions(0, "return-void")
        
        // Location tracking for prayer times (if present)
        val locationFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/PrayerManager;",
            name = "updateLocation",
            returnType = "V"
        )
        locationFingerprint.method.addInstructions(0, "return-void")
        
        // Block custom analytics call
        val customAnalyticsFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/analytics/InternalTracker;",
            name = "track",
            strings = listOf("event_", "analytics_", "metric_")
        )
        customAnalyticsFingerprint.method.addInstructions(0, "return-void")
    }
}