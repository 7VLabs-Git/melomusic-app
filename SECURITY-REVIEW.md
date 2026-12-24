# Security Review

Review scope: whole-project source review, covering Android application code, configuration, and manifests. Confirmed findings are listed below. Backend Row-Level Security policies and a dependency/CVE advisory database were not available locally, so several items remain risk notes rather than confirmed vulnerabilities.

## Summary

| # | Severity | File | Lines | Vulnerability | Confidence |
|---|----------|------|-------|---------------|------------|
| 1 | 🟠 HIGH | app/src/main/java/com/melomusic/app/MainActivity.kt | 2068-2080 | “Delete all data” leaves the separate Supabase authentication session/credentials resident and active | 9/10 |
| 2 | 🟡 MEDIUM | app/src/main/AndroidManifest.xml; app/src/main/java/com/melomusic/app/MainActivity.kt | 45-53; 617-624 | OAuth callback uses an unverified custom scheme and processes incoming bearer/refresh tokens without an established callback-origin proof | 8/10 |
| 3 | 🟡 MEDIUM | app/src/main/res/xml/network_security_config.xml | 8-13 | Cleartext HTTP is permitted for Saavn CDN domains and subdomains | 8/10 |
| 4 | 🟠 HIGH | app/src/main/java/com/melomusic/app/MainActivity.kt | 2068-2080 | Data-deletion/privacy action does not sign out or clear the separate authentication store | 9/10 |

Rows 1 and 4 describe the same underlying deletion/session issue from credential-retention and privacy/correctness perspectives.

## Confirmed findings

### 1 and 4. “Delete all data” does not clear authentication state

The handler clears general preferences, local lists, and the vault Room database, but it does not call `SupabaseSyncManager.signOut()` or clear the separate `melo_secure_auth`/`melo_supabase_auth` authentication storage. Because login state includes `supabaseSync.isLoggedIn`, the UI/account session may remain active after the operation, contrary to the apparent purpose of deleting all data.

**Impact:** Residual account credentials/session state remain on the device and deletion behavior may be misleading.

**Remediation:** Explicitly sign out and clear Supabase authentication storage. If remote vault data is not deleted, clearly say so in the UI and implement or document the intended scope. Add logged-in and logged-out deletion tests.

### 2. OAuth custom-scheme callback trust

The app declares a browsable `melomusic://auth-callback` custom scheme and processes bearer/refresh tokens from incoming intents. Android custom schemes are not cryptographically owner-bound and can be vulnerable to interception or preemption by another app. The reviewed code should validate OAuth state/nonce/PKCE as applicable and ensure callback intent provenance.

**Impact:** A malicious installed app may participate in or intercept the redirect and receive OAuth tokens, depending on Android/browser behavior and scheme resolution.

**Remediation:** Prefer a verified HTTPS App Link callback with `android:autoVerify="true"` and matching `assetlinks.json`, or use an approved Android OAuth/PKCE flow. Validate state and PKCE/nonces and reject callbacks lacking expected proof.

### 3. Cleartext permitted for CDN domains

The network security configuration permits cleartext traffic for `saavncdn.com` and `jiosaavn.com`, including subdomains.

**Impact:** Media/content integrity can be weakened on HTTP requests and could be modified by a network attacker if HTTP is used.

**Remediation:** Remove cleartext exceptions and require HTTPS. If a legacy host is unavoidable, scope the exception to the narrowest exact host(s), keep certificate validation enabled, and ensure auth/session-bearing traffic is never sent there.

## Additional risk notes requiring more evidence

- **OAuth callback hijacking:** custom-scheme callback use is confirmed; routine remote account takeover is not established. Exploitability depends on malicious-app installation and Android/browser scheme resolution.
- **Supabase Row-Level Security:** backend RLS/schema policies are not present in the workspace. Cross-account read/write exposure cannot be confirmed or ruled out.
- **Client keys:** an embedded Supabase anon key and Last.fm key appear to be public/client keys. No privileged Supabase service-role key was identified. They should not be described as secrets unless backend misuse or privileged permissions are demonstrated.
- **Dependency/CVE exposure:** AndroidX Security Crypto `1.1.0-alpha06`, OkHttp `4.12.0`, Gson `2.11.0`, Media3 `1.4.1`, and Room `2.7.0` were identified, but no local advisory database or lockfile-backed vulnerability scan was available. No CVEs are asserted.
- **Update host validation:** update URL host checks use suffix-based validation and are guarded by additional APK signature/package checks; practical exploitation would require control of an accepted host or bypassing signature/package verification, neither established here.
- **Widget artwork fetch:** the widget updater fetches artwork URLs derived from application state. SSRF impact depends on whether attacker-controlled cloud vault data can reach `thumbnailUrl` and on backend RLS/data-flow constraints not established in this workspace.

No hardcoded privileged Supabase service-role key or obvious remote-code-execution sink was identified in the reviewed source.
