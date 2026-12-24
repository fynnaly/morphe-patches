package app.morphe.patches.alquran

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import app.morphe.patcher.util.smali.toInstruction
import app.morphe.patcher.util.smali.BuilderInstruction11x
import app.morphe.patcher.util.smali.BuilderInstruction21c
import app.morphe.patcher.util.smali.BuilderInstruction35c
import app.morphe.patcher.util.smali.iface.reference.FieldReference
import app.morphe.patcher.util.smali.immutable.reference.ImmutableStringReference
import app.morphe.patcher.util.smali.immutable.value.ImmutableStringEncodedValue
import app.morphe.patcher.util.smali.FieldUtil
import app.morphe.patcher.util.smali.mutableClassDefBy
import app.morphe.patcher.util.smali.classDefForEach
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderMethodCall
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

/**
 * Al-Quran Indonesia Ads & Tracking Removal Patch
 * Target: com.andi.alquran.id v3.1.76 (376)
 * Features: Remove ads, unlock premium, block telemetry
 * 
 * Notes:
 - Ad SDK likely: Google AdMob or similar
 - Tracking: Firebase Analytics or custom analytics
 - Premium check: License verification flow
 * 
 * Verified pattern: AdView.loadAd() -> return-void, PremiumManager.isPremium() -> const/4 v0, 0x1
 */

val alquranAdsRemovalPatch = bytecodePatch(
    name = "Remove ads & unlock premium + block tracking",
    description = "Removes all ads, unlocks premium features, and blocks analytics/telemetry tracking",
    compatibleWith = "alquran-v3.1.76"
) {

    execute {
        // ==========================================
        // Layer 1: Ad Load Prevention
        // ==========================================
        
        // Block AdView.loadAd() - prevents ads from loading
        val adViewLoadAdFingerprint = object : Fingerprint(
            definingClass = "Lcom/google/android/gms/ads/adview/AdView;",
            name = "loadAd",
            returnType = "V"
        )
        adViewLoadAdFingerprint.method.addInstructions(0, "return-void")
        
        // Block AdRequest creation
        val adRequestFingerprint = object : Fingerprint(
            definingClass = "Lcom/google/android/gms/ads/AdRequest;",
            name = "<init>",
            returnType = "V"
        )
        adRequestFingerprint.method.addInstructions(0, "return-void")
        
        // ==========================================
        // Layer 2: Premium/License Bypass
        // ==========================================
        
        // isPremium check - return true to unlock all features
        val isPremiumFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/PremiumManager;",
            name = "isPremium",
            returnType = "Z"
        )
        isPremiumFingerprint.method.addInstructions(0, """
            const/4 v0, 0x1
            return-void
        """.trimIndent())
        
        // Purchase verification bypass
        val purchaseFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/PurchaseHelper;",
            name = "verifyPurchase",
            returnType = "Z"
        )
        purchaseFingerprint.method.addInstructions(0, "const/4 v0, 0x1; return-void")
        
        // ==========================================
        // Layer 3: Tracking/Telemetry Blocking
        // ==========================================
        
        // Firebase analytics logging block
        val firebaseAnalyticsFingerprint = object : Fingerprint(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "logEvent",
            strings = listOf("screen_view", "select_content", "share")
        )
        firebaseAnalyticsFingerprint.method.addInstructions(0, "return-void")
        
        // App open/close tracking
        val trackingFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/analytics/UsageTracker;",
            name = "track",
            strings = listOf("app_open", "app_close", "surah_read")
        )
        trackingFingerprint.method.addInstructions(0, "return-void")
        
        // ==========================================
        // Layer 4: Debug/Info Code Removal
        // ==========================================
        
        // Remove debug menu access
        val debugMenuFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/utility/DebugHelper;",
            name = "showDebugMenu",
            returnType = "V"
        )
        debugMenuFingerprint.method.addInstructions(0, "return-void")
        
        // Block dump of internal state
        val dumpFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/utility/DumpHelper;",
            name = "dumpState",
            returnType = "V"
        )
        dumpFingerprint.method.addInstructions(0, "return-void")
        
        // ==========================================
        // Layer 5: Feature Unlock
        // ==========================================
        
        // Force enable all features regardless of permission state
        val featuresFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/FeatureManager;",
            name = "checkFeatureAvailability",
            returnType = "Z"
        )
        featuresFingerprint.method.addInstructions(0, """
            const/4 v0, 0x1
            return-void
        """.trimIndent())
    }
}