package app.morphe.patches.alquran

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Premium Features Unlock Patch for Al-Quran Indonesia
 * Target: com.andi.alquran.id v3.1.76 (376)
 * Bypasses all payment/verification checks to unlock premium features
 */

val alquranPremiumPatch = bytecodePatch(
    name = "Unlock all premium features",
    description = "Unlocks paid/premium features without purchase",
    compatibleWith = "alquran-v3.1.76"
) {

    execute {
        // Bypass subscription check - return true (subscribed)
        val subscriptionFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/SubscriptionManager;",
            name = "isSubscribed",
            returnType = "Z"
        )
        subscriptionFingerprint.method.addInstructions(0, """
            const/4 v0, 0x1
            return-void
        """.trimIndent())
        
        // Unlock all surahs/verses
        val surahFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/SurahManager;",
            name = "unlockSurah",
            returnType = "V"
        )
        surahFingerprint.method.addInstructions(0, "return-void")
        
        // Remove rate limiter / daily limits
        val limiterFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/UsageLimiter;",
            name = "checkDailyLimit",
            returnType = "Z"
        )
        limiterFingerprint.method.addInstructions(0, "const/4 v0, 0x1; return-void")
        
        // Remove verification wall for premium content
        val contentFingerprint = object : Fingerprint(
            definingClass = "Lcom/andi/alquran/id/PremiumContent;",
            name = "isContentUnlocked",
            returnType = "Z"
        )
        contentFingerprint.method.addInstructions(0, """
            const/4 v0, 0x1
            return-void
        """.trimIndent())
    }
}