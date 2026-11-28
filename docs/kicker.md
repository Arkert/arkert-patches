# kicker patches

## Supported input

- Android app: **kicker – Fußball News**
- Package: `com.netbiscuits.kicker`
- Version: **7.15.2**, version code **950**
- Source inspected: user-provided APKPure XAPK with `base` + `arm64_v8a`, `de`, and `xxhdpi` splits
- Minimum SDK: **24**, target SDK: **37** (from XAPK metadata)

The implementation uses APK-specific method signatures obtained from the provided DEX files, not guesses about ad SDKs. These patches have **not yet been applied to the APK or tested on a real device**. They are not verified for other app builds.

## Available patches

| Patch | Default | App-specific intervention | Limitation |
| --- | --- | --- | --- |
| Hide Kicker Interstitial Ads | **On** | Skips `KGoogleAdManager.J(Context,String,String,Map)` (request) and `.L(Activity)` (display) | Does not target every possible mediated SDK integration |
| Hide Kicker In-Feed Ads | **On** | Skips `KAdBanner.c(...)` (RecyclerView binding) and `KCUiBannerCompose.a(...)` (Compose banner renderer) | Some blank feed slots may remain; other native widgets or web ads may exist |
| Hide Kicker Sticky Ads | **On** | Skips `KIAddonActivityAds.v1(View)` (ad view attachment) | A banner may still be prefetched before display |
| Skip Kicker Media Prerolls | **Off** | Returns empty strings from `KGoogleAdManager.H(...)` (video VAST) and `KAbsAdManager.x(String)` (audio VAST) | **Experimental**: can affect video/audio playback; turn on only if needed and test carefully |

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
