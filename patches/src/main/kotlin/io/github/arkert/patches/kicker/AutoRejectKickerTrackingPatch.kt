package io.github.arkert.patches.kicker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// kicker 7.15.2, version code 950: this is the app's ready-status callback.
// It passes UsercentricsReadyStatus.b (service consents) into lr2, which
// then processes the SDK TCF result through KConsentGate.
private object ConsentInitializationFingerprint : Fingerprint(
    definingClass = "Lor2;",
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lcom/usercentrics/sdk/UsercentricsReadyStatus;",
            name = "b",
            type = "Ljava/util/List;"
        ),
        methodCall(
            definingClass = "Lcom/usercentrics/sdk/UsercentricsSDK;",
            name = "h",
            parameters = listOf("Lkotlin/jvm/functions/Function1;"),
            returnType = "V"
        )
    )
)

@Suppress("unused")
val autoRejectKickerTrackingPatch = patch(
    name = "Auto-Reject Kicker Optional Tracking",
    description = "Experimental: refuses optional Usercentrics services only on a fresh first run. Skips existing SDK consent history; may not remove separate PUR onboarding.",
    default = false
) {
    compatibleWith(kickerCompatibility)
    extendWith("extensions/extension.mpe")

    execute {
        val consentLoad = ConsentInitializationFingerprint.instructionMatches.first()
        val instruction = consentLoad.instruction as TwoRegisterInstruction
        val listRegister = instruction.registerA
        val readyStatusRegister = instruction.registerB

        ConsentInitializationFingerprint.method.addInstructions(
            consentLoad.index + 1,
            """
                invoke-static {v$readyStatusRegister, v$listRegister}, Lio/github/arkert/extension/kicker/ConsentDecisionHook;->rejectIfFirstLaunch(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
                move-result-object v$listRegister
            """.trimIndent()
        )
    }
}
