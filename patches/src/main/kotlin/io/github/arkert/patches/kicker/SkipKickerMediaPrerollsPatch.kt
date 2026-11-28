package io.github.arkert.patches.kicker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

// H() builds kicker's Google VAST ad URL for video playback.
private object VideoVastUrlFingerprint : Fingerprint(
    definingClass = "Lcom/tickaroo/kicker/google/ad/KGoogleAdManager;",
    name = "H",
    isStatic = false,
    returnType = "Ljava/lang/String;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;"
    )
)

// x() builds an audio advertisement VAST URL.
private object AudioVastUrlFingerprint : Fingerprint(
    definingClass = "Lcom/tickaroo/kicker/ads/KAbsAdManager;",
    name = "x",
    isStatic = false,
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;")
)

@Suppress("unused")
val skipKickerMediaPrerollsPatch = patch(
    name = "Skip Kicker Media Prerolls",
    description = "Experimental: skips generated video/audio ad URLs; may affect media playback.",
    default = false
) {
    compatibleWith(kickerCompatibility)

    execute {
        // These methods have local registers; return an empty string instead
        // of producing a VAST advertising URL. Do not modify media entitlement.
        val noAdUrl = """
            const-string v0, ""
            return-object v0
        """.trimIndent()
        VideoVastUrlFingerprint.method.addInstructions(0, noAdUrl)
        AudioVastUrlFingerprint.method.addInstructions(0, noAdUrl)
    }
}
