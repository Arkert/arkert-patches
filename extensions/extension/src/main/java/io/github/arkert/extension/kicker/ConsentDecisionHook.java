package io.github.arkert.extension.kicker;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Experimental compatibility shim for kicker 7.15.2 (950).
 *
 * Never replaces an existing consent decision. All reflection fails closed:
 * if a SDK shape changes, the original response is returned untouched.
 *
 * Calls the installed Usercentrics SDK rather than simulating a visual
 * button click or writing consent values directly into app storage.
 */
@SuppressWarnings({"unused", "rawtypes", "unchecked"})
public final class ConsentDecisionHook {
    private ConsentDecisionHook() {}

    public static List<?> rejectIfFirstLaunch(Object readyStatus, List<?> currentConsents) {
        if (readyStatus == null || currentConsents == null || currentConsents.isEmpty()) {
            return currentConsents;
        }
        try {
            if (!"com.usercentrics.sdk.UsercentricsReadyStatus"
                    .equals(readyStatus.getClass().getName())) {
                return currentConsents;
            }
            // Status.a is shouldCollectConsent in the inspected build.
            if (!booleanField(readyStatus, "a")) {
                return currentConsents;
            }

            // The ConsentHistory (field c) must be present and empty for
            // EVERY service. A CMP re-prompt after an earlier decision is
            // NOT a first launch and must never reset that decision.
            LinkedHashMap<String, Boolean> rejected = new LinkedHashMap<>();
            for (Object consent : currentConsents) {
                if (consent == null || !"com.usercentrics.sdk.UsercentricsServiceConsent"
                        .equals(consent.getClass().getName())) {
                    return currentConsents;
                }
                Object history = objectField(consent, "c");
                if (!(history instanceof List) || !((List) history).isEmpty()) {
                    return currentConsents;
                }
                Object serviceId = objectField(consent, "a");
                if (!(serviceId instanceof String) || ((String) serviceId).isEmpty()) {
                    return currentConsents;
                }
                rejected.put((String) serviceId, Boolean.FALSE);
            }
            if (rejected.isEmpty()) {
                return currentConsents;
            }

            // Resolves names verified in the original 7.15.2 (950) DEX.
            Class<?> sdkFacade = Class.forName("com.usercentrics.sdk.Usercentrics");
            Object sdk = sdkFacade.getMethod("a").invoke(null);
            if (sdk == null) return currentConsents;

            Class<?> sdkApi = Class.forName("com.usercentrics.sdk.UsercentricsSDK");
            Class<?> layerType = Class.forName("com.usercentrics.sdk.services.tcf.TCFDecisionUILayer");
            Field firstLayer = layerType.getDeclaredField("b");
            firstLayer.setAccessible(true);
            Object layer = firstLayer.get(null);

            // e() is Usercentrics denyAllForTCF followed by denyAll()
            // for the GDPR service map. The SDK itself leaves mandatory
            // services enabled as required by its configured settings.
            Method deny = sdkApi.getMethod(
                    "e", layerType, LinkedHashMap.class, LinkedHashMap.class, LinkedHashMap.class);
            Object updated = deny.invoke(sdk, layer,
                    new LinkedHashMap<>(), new LinkedHashMap<>(), rejected);
            if (!(updated instanceof List)) return currentConsents;

            // The original kicker callback consumes this flag next. Only
            // after a successful native save do we mark collection done.
            Field shouldCollect = readyStatus.getClass().getDeclaredField("a");
            shouldCollect.setAccessible(true);
            shouldCollect.setBoolean(readyStatus, false);
            return (List<?>) updated;
        } catch (ReflectiveOperationException | SecurityException | LinkageError ex) {
            // Do not hide the banner or pretend that a decision was stored.
            return currentConsents;
        }
    }

    private static Object objectField(Object target, String name)
            throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static boolean booleanField(Object target, String name)
            throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.getBoolean(target);
    }
}
