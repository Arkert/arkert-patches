# Comunio patches

Target: `de.herrenabend_sport_verein.comuniodroid`, version **1.12.86** (tested against the code of APKPure XAPK version code **456**).

The implementation is version-specific and has **not** yet been verified by running the patched app on a device.

| Patch | Default | Behavior |
| --- | --- | --- |
| Hide Banner Ads | Enabled | Stops the observed `i2.k` and `i2.r` banner creation/reload paths. |
| Hide Fullscreen Ads | Enabled | Skips the app's `ComdroidApplication.f(ActivityComunio)` interstitial-show method (Google Ads and Ogury). Does not necessarily prevent ad network preloading. |
| Hide Ad-Free Upsell | Enabled | Omits the native `announcement_adfree` upsell view. |
| Hide Top Announcements | **Disabled** | Omits the generic `announcement` view. **May also hide non-advertising server announcements**, so enable only if desired. |

These patches **do not** unlock Plus/Pro features, bypass payments, or change account entitlements. Other advertisement providers or UI paths may remain.

## Device acceptance checklist

- Patch an **unmodified** Comunio 1.12.86 XAPK, not an already patched APK.
- Install the patched app after backing up local app data. Re-signing can require uninstalling the original app.
- Navigate through main screens and menus several times: no fullscreen interruption.
- Verify scrolling, navigation, matchday and transfer screens, and the absence of banner overlays.
- Verify the ad-free upsell is absent. Enable *Hide Top Announcements* only if the remaining Plus promotion is shown in the generic announcement strip, accepting that other notices will also be hidden.
- Check that no purchasing entitlements were modified and report any crash or residual ads before claiming full coverage.

Do not commit proprietary APK/XAPK input files, decompiled app assets, or private signing keys.

## Further candidate improvements (not implemented)

- Remove empty space left behind by advertisement placeholders, if a device test confirms it remains.
- Suppress remaining ad prefetch/network requests without touching account entitlements or unrelated SDK initialization.
- Hide additional Plus purchase **promotions** only after identifying the exact view; do not alter Plus feature access.

Only ship these after inspecting the target version and validating the affected user flows.
