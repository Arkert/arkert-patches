# kicker patches

## Supported input

- Android app: **kicker – Fußball News**
- Package: `com.netbiscuits.kicker`
- Version: **7.15.2**, version code **950**
- Source inspected: user-provided APKPure XAPK with `base` + `arm64_v8a`, `de`, and `xxhdpi` splits
- Minimum SDK: **24**, target SDK: **37** (from XAPK metadata)

The implementation uses APK-specific method signatures obtained from the provided DEX files, not guesses about ad SDKs. The user has tested media-preroll suppression on Android: some videos worked but others returned to the home screen with the previous empty-string implementation. The corrected behavior below is **not yet device-verified**. Patches are not verified for other app builds.

## Available patches

| Patch | Default | App-specific intervention | Limitation |
| --- | --- | --- | --- |
| Hide Kicker Interstitial Ads | **On** | Skips `KGoogleAdManager.J(Context,String,String,Map)` (request) and `.L(Activity)` (display) | Does not target every possible mediated SDK integration |
| Hide Kicker In-Feed Ads | **On** | Skips `KAdBanner.c(...)` (RecyclerView binding) and `KCUiBannerCompose.a(...)` (Compose banner renderer) | Some blank feed slots may remain; other native widgets or web ads may exist |
| Hide Kicker Sticky Ads | **On** | Skips `KIAddonActivityAds.v1(View)` (ad view attachment) | A banner may still be prefetched before display |
| Skip Kicker Media Prerolls | **Off** | Returns `null` ad-tag URLs from `KGoogleAdManager.H(...)` (video VAST) and `KAbsAdManager.x(String)` (audio VAST) | **Experimental**: can affect video/audio playback; turn on only if needed and test carefully |

No premium feature unlock, purchase/license bypass, account modification, paywall removal or analytics/consent spoofing is included. Labels for paid-only articles remain visible. Advertising embedded in webpages, Taboola widgets, or remote content may not be removed by these native-code patches.

## Manual test checklist

1. Keep a backup of your installed app data. Installing a differently signed patched package may require uninstalling the original.
2. Patch the unmodified **7.15.2 (950)** XAPK from this analysis. Confirm the patching log says all selected fingerprints matched; a successful Gradle build alone is not enough.
3. Test navigation, article lists and feeds, match center, videos, and any login/sync flows. Watch for blank advertising placeholders.
4. Navigate repeatedly to test interstitial suppression; rotate the screen and background/resume the app.
5. Open several articles, including feed elements rendered with RecyclerView and Compose, to check the two feed paths.
6. Test sticky/banner positions on multiple screens. Record ad-network and UI regressions separately.
7. Only then, as a **separate test**, enable `Skip Kicker Media Prerolls`. Verify both media start/seek/end/error flows; disable immediately if playback breaks.
8. Confirm purchase and premium article access are unchanged. Report any remaining ads by screen with a screenshot or corresponding log.

Do not commit APK/XAPK files, proprietary decompiled assets, account data, or signing secrets. For new versions, repeat a DEX-method audit before widening compatibility.

## Experimental automatic rejection of optional tracking

`Auto-Reject Kicker Optional Tracking` is **off by default**. The optional patch targets the
Usercentrics readiness callback in **7.15.2 (950)**. It attempts to refuse optional services
only if `shouldCollectConsent` is true and **all** SDK consent histories are empty. The helper
uses the installed Usercentrics SDK's `denyAllForTCF`/`denyAll` implementation and then leaves
kicker's existing `KConsentGate` update callback intact. It does not write consent directly to kicker storage
or grant subscription features.

**Limitations and test gate:** This behavior was based on static APK analysis and is not yet
confirmed on a freshly installed device. The app has a separate consent-or-pay/PUR onboarding
flow; an SDK-level rejection might still leave that flow visible. Do not mistake an absent
banner for a completed privacy decision. The underlying SDK API uses its own consent type and
may record automatic rejection as an explicit interaction. Do not enable by default or merge
into a stable release until this behavior is checked on a fresh test install.

Test this optional patch separately with a clean test installation and verify that (1) optional
vendor/purpose decisions are false after first launch, (2) they persist after restarting, (3)
consent settings remain editable, (4) existing SDK and app-level decisions survive
updating the patched app, and (5) PUR subscription and normal content access behave correctly.
Never clear an existing app's data solely to test this without backing it up.


## Video/audio preroll regression and fix (2026-11-28)

The previous experimental preroll patch returned an **empty string** as the VAST tag.
This caused some videos to close and return to the app's home screen; others played.
On the inspected 7.15.2 DEX, the app's own `KAdManagerNoAds.u(...)` and `.x(...)`
return **`null`**, not an empty string, for both media-ad tag requests.
The podcast playback builder (`ac4.invokeSuspend`) checks for `null` before
creating a Media3 `AdsConfiguration`: an empty string does not skip that step.

The revised patch returns `null` from the two app-specific ad-tag methods.
It does not patch player error handlers, video content URLs, playback state
machines, purchases or account entitlements. This is still **experimental**.

Device regression checklist (separate from other patches):

1. Record at least two videos that previously returned to the home screen, plus two that already worked.
2. Apply the new **dev** bundle to a fresh, unmodified kicker 7.15.2 (950) XAPK.
3. Enable *Skip Kicker Media Prerolls* explicitly. Confirm no unexpected navigation, content start, seek, pause, end, replay, background/resume.
4. Check podcasts/audio playback separately, including next/previous items.
5. Compare with the original app; any playback failure is a release blocker. Keep the patch off by default until confirmed.

## Consent versus PUR onboarding

The free first-run screen shown by the user offers **consent to advertising/tracking**
or a paid PUR subscription; it does not visibly offer a free "reject all" option.
Usercentrics SDK consent state, kicker's `KConsentGate` and the PUR/onboarding access
flow are separate mechanisms. The experimental Usercentrics auto-rejection patch
cannot be considered to bypass the PUR screen or to guarantee tracking-free access.
It remains opt-in on dev only. **Do not auto-accept tracking or fabricate subscription state.**
A privacy-only follow-up must verify individual SDK/vendor decisions and actual
network behavior independently of whether the PUR screen disappears.
