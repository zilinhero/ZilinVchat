## 4.3.2 (151)

- Freeze developer-accepted runtime-phase8 (150). CN/OEM select the actual application Context ClassLoader before or after onCreate; one-attempt guard, exact fingerprint gates, feature mappings and Play installation path unchanged. On OEM the switched DelegateLastClassLoader restored incoming revoke and chat/favorite voice forwarding; CN Pixel 8 verified the unchanged-loader branch. External affected CN users have not yet retested.
- Phase 9 Play and OEM developer acceptance. Logs show incoming revoke blocks and local voice payload submissions on both; OEM also shows favorite forwarding and five matching classes. The supplied Phase 9 Play log does not show favorite forwarding, self revoke or reboot; no independent evidence claimed for those checks. Phase 8 CN log shows incoming revoke and chat/favorite payload submissions, not self revoke or reboot.
- Replace the existing donate_wechat.jpg resource with the supplied full poster (JPEG conversion only), retain both existing ImageView references and layout. Actual WeChat scanning and final signed APK smoke test pending.
- Known official-account read-all bug deferred by developer. No changes to hooks, settings, permissions, statistics or dependencies after Phase 8. Public distribution checks remain open; see PUBLIC_RELEASE_CHECKLIST.md.

## 4.3.2-runtime-phase8 (150)

- Based on Phase 6 (149), accepted by the developer in Phase 7 normal-mode and reboot checks. PID 1258 log shows two local voice substitutions, incoming revoke blocked, self revoke passed, five runtime classes matched; subsequent PID 8744 report shows one local voice substitution and one incoming revoke blocked. Restored speed mode is developer-confirmed, not independently documented by a new Dexopt dump.
- Extend the same single-install runtime Context loader selection to exact CN 3220 main process. Preserve OEM behavior and logs, Play and unknown-build gates, mappings, preferences and feature logic. Enable the existing class identity probe for CN as well (same verified five class names).
- CN acceptance and three-build regression pending. No new statistics, permissions, or network behavior.

## 4.3.1 (147)

- Freeze developer-accepted 4.3.1-diag-phase3 (146); only build/diagnostic version identifiers and release documentation changed.
- Local process diagnostics for voice forwarding and anti-revoke, including stage counts, hook hits, failure reasons and manual TXT export. No new network behavior; existing statistics unchanged. Tinker directory detection is a hint, not proof of loaded patches.
- Exact timestamp avatar gap 0/2/6dp, optional historical date suppression; public exports under Download/ZilinVchat/{Voice,Chat,Logs}/.
- Phase 1 Play and Phase 2 CN/OEM reports and logs reviewed; Phase 3 Play log plus developer acceptance and Phase 4 CN/OEM 20/20 developer acceptance. No separate Phase 4 logs or failing-user reports supplied. OEM cancellation not observed in Phase 2 logs; subsequently accepted by developer in normal regression, not claimed as independently logged. Play 3183 historical gates unchanged.
- Final APK not built or signed here. Existing statistics consent/visible-control and third-party dependency checks remain public-distribution blockers. See PUBLIC_RELEASE_CHECKLIST.md.

## 4.3.1-diag-phase3 (146)

- Based on 4.3.1-diag-phase1 (145), with normal voice-forward and anti-revoke diagnostic flows observed on Play 3202, CN 3220 and OEM 3220. OEM picker cancellation was not observed in supplied Phase 2 logs.
- Exact timestamp avatar gap: near 0dp, medium 2dp (existing default), far 6dp. Optional clock-only historical labels, preserving minute/second precision and default date behavior. Existing native timestamp switch and hook gates unchanged.
- Centralize public exports under Download/ZilinVchat/{Voice,Chat,Logs}/; existing WAV directory unchanged. No migration of old exports, no relocation of private caches or WeChat-native downloads. Logs refers to compatibility TXT reports; no new system log collection.
- Java 17 parsing of 138 application source files and 43 tool files, timestamp formatting/settings (288 combinations) and path constant JVM tests passed. Android compilation and device layout/export tests pending. No statistics or diagnostic behavior changes beyond report version and destination.

## 4.3.0 (144)

- Final source based on developer-accepted RC2 (143), with all six statistics smoke checks accepted on 2026-12-09. Only version identifiers and release documentation changed; no runtime feature, compatibility gate, statistics policy, permission or dependency changes.
- Custom message timestamps (native grouping independently configurable; minute/second precision, above/below avatar, three visibility levels); fix quoting messages containing references; add independent right-swipe forwarding; support type 47 stickers for both swipe actions on the three exact 8.0.80 builds.
- Active statistics progressive retry backoff: 1/2/5/10/20/30/60/90/120/180/240 minutes; daily budget, success target, payload and server protocol unchanged.
- Developer-confirmed Play 3202 regression 28/28, CN and OEM 20/20 each, sticker checks 12/12, RC1 smoke checks and RC2 6/6. No separate Play 3183 regression or per-build sticker logs claimed. Legacy gates unchanged.
- Signed Final APK not built here. Public distribution consent/visible control and third-party binary notice checks remain open; see PUBLIC_RELEASE_CHECKLIST.md.

## 4.3.0-rc2 (143)

- RC1 smoke test confirmed by developer. Active statistics failures now use cumulative same-day unsuccessful admissions to choose 1/2/5/10/20/30/60/90/120/180/240 minute retry intervals. Reserve the same tier before networking and persist the completion deadline after a failure. Existing deadlines and counters remain readable; no new keys or payload fields.
- Preserve registration throttle, success cadence, daily target and cap, deduplication, scheduling, consent settings, and all WeChat feature code. A large backwards clock adjustment retains the previous deadline escape behavior. Android build and network fault device test pending. Public distribution consent blocker remains unchanged.

## 4.3.0-rc1 (142)

- Developer confirmed Phase 6 sticker gestures 12/12; freeze 141. No new feature or compatibility changes.
- Lower routine timestamp and swipe-process traces to DEBUG, retain native action results, startup diagnostics and error reporting. No change to identity, timing, menu or gesture rules.
- Align README, compatibility notes and release checklist. Play 3183 remains on its existing gate; no independent new regression claimed. Statistics behavior unchanged; the hidden opt-out remains a public distribution blocker.
- Android build and RC1 smoke test pending; no signed APK generated.

## 4.3.0-emoji-phase6 (141)

- Developer accepted CN and OEM Phase 4/5 compatibility (20/20 each), reported sticker swipes not triggering.
- Add type 47 support on the three exact 8.0.80 routes, using the existing timestamp row resolver and exact RTChattingEmojiView class, stable message identity and a unique visible target. Both gestures reuse existing native menu verification; absent native actions are not synthesized.
- No changes to timestamp display, settings, gesture thresholds, or legacy gates. Java syntax parse and swipe/mapping JVM self-tests passed; Android build and sticker device tests pending.

## 4.3.0-compat-phase4 (140)

- Developer accepted Play 3202 Phase 3 regression (28/28); no repeat Play validation requested. Domestic and OEM 3220 only for this candidate's device tests. Play 3183 retains its prior compatibility gate; no new support claimed.
- Enable custom timestamp and enhanced swipe policy on both exact 3220 fingerprint routes using their existing shared UI mapping, domestic getView binding, and native menu validation. Preserve Play 3202 runtime behavior and other feature gates.
- Add a domestic-only quoted-reply outer identity candidate using verified current-row holder views or a corroborated holder chain; reject unresolved or conflicting candidates rather than act on an embedded reference.
- Java 17 syntax parse and four JVM self-tests passed. Android build and CN/OEM device verification pending. See docs/CHAT_COMPAT_PHASE4.md.

## 4.3.0-swipe-phase2 (139)

- Developer accepted time-phase1 on Play 3202. Keep its time settings and layout unchanged; reuse its verified row-message resolver for swipe target identification.
- Play 3202 only: recognize quoted-reply candidate type 822083633, require the outer message's verified tag, current row, stable identity and native menu item. Do not select an embedded reference. Add independent opt-in right swipe to open native forwarding (or the existing verified voice-forward menu item if available).
- Keep existing gesture thresholds, cancellation, latch, vibration policy and non-Play behavior; do not send or choose recipients automatically. Unknown or absent menu actions fail closed, with the ordinary menu available when native long press succeeds.
- Java 17 syntax parse (136 files), gesture-rule and time-format JVM self-tests passed. Android compilation and actual quote/forward control discovery remain device-test gates. See docs/CHAT_SWIPE_PHASE2.md.

## 4.3.0-time-phase1 (138)

- First Play 3202 test candidate based on 4.2.0 (137). Replace the exact-time switch with a dedicated message-time settings page: independent original/exact time, minute/second precision, above/below avatar, three color-only visibility levels. Preserve original exact-time preference; restart required.
- Retain native grouping when enabled, reserve body top padding for the experimental above-avatar position, retain guarded overlay and restore-on-rebind behavior. Domestic/OEM retain previous configuration behavior pending compatibility tests; other feature gates unchanged.
- Java syntax and JVM formatting/config tests passed; Android build unavailable in the current environment and device tests pending. See docs/CHAT_TIMESTAMP_CUSTOM_PHASE1.md.

## 4.2.0 (137)

- Final source based on developer-accepted RC2 (136). Update build and diagnostic version identifiers; simplify compatibility copy without changing fingerprint or feature gates.
- RC1 smoke checks and RC2 icon checks accepted by developer. Play 8.0.79 legacy support retained; developer chose not to require a separate new regression run for release preparation. No independent new device-test evidence claimed.
- Public distribution checks remain listed in PUBLIC_RELEASE_CHECKLIST.md, including statistics consent/control and resolved dependency notices. Signed Final APK build and smoke check remain local tasks.

## 4.2.0-rc2 (136)

- Developer confirmed RC1 13/13 smoke checks; reported low-contrast PC login proxy icon on dark toolbar. Tint only the proxy ImageView using the verified native toolbar title's current text color (SRC_IN), preserving native glyph alpha, size, click, collapse and restoration. Cache tint separately from native bitmap and reset on proxy removal. Applies to the three supported 8.0.80 builds; no change to other features or statistics.
- RC2 Android build and targeted light/dark theme smoke test pending. Final planned versionCode 137; previous release gates remain open.

## 4.2.0-rc1 (135)

- Freeze developer-accepted v134 (OEM 35/35 regression; Play/CN video quote and OEM audio/favorite targeted acceptance). No new features.
- Remove development chat/DOM discovery, avatar bitmap sampling and diagnostic-only media extractor/player-field enumeration. Retain functional native hooks, identity guards and concise operational diagnostics. Remove raw original-button label logging, not manual click latch.
- Align version, README, privacy and third-party notices. Preserve stats policy and preferences; explicit consent review and final signed APK inspection remain release gates.
- RC1 Android build and post-cleanup device smoke test pending; no APK published.

## 4.2.0-chat-phase14C.3-OEM (134)

- Developer accepted OEM 14C.2.1 video swipe quote, 8/8 targeted checks. Extend the same verified video candidate resolver to exact Play 3202 and CN 3220; native menu, gesture thresholds, haptics and fail-closed message identity remain unchanged. Play/CN video quote still needs device acceptance.
- Enable shared local audio WAV export and format-validated forwarding (including RAW OPUS normalization) on exact OEM 3220. OEM 14C.1 signature/UI comparison and 14C.2 native SILK relay evidence support reuse of CN mapping. Enable favorite forwarding via shared domestic mapping (am.x, voice ID 0x7f0a2017); existing CN/OEM versioned initializer already includes independent favorite readiness. Preserve native successful-play and current view canonical path equality requirements. No codec or transport changes; OEM runtime audio acceptance pending.
- Align diagnostic version and settings descriptions. Legacy 3183, unknown fingerprints and secondary processes remain gated; stats unchanged.

## 4.2.0-chat-phase14C.2.1-OEM (133)

- OEM 14C.2 confirmed text/image/voice native quote, video timestamp type 43, compact banner, avatar and original-image actions. SwipeQuote previously accepted only types 1/3/34 on every build. Add OEM-only video candidate on the shared frame ID using the exact native video parent, current row, and existing verified video message resolver (43/62). Keep identity checks, thresholds, native quote menu verification, vibration policy and cancellation unchanged. Timestamp UI need not be enabled. Play/CN quote behavior unchanged; video native quote availability and runtime identity still require device verification. No voice feature gate or statistics changes.

## 4.2.0-chat-phase14C.2-OEM (132)

- OEM 14C.1 runtime discovery confirmed registered OEM fingerprint, CN-equivalent banner hierarchy, row/avatar/video mappings, native quote menu and original-image action. Enable six UI/gesture features using shared domestic mapping, including exact-zero ListView measurement and getView timestamp binding. Keep separate OEM route and all preference/identity checks.
- Disable only the OEM automatic read-only tree probe after discovery; retain CN/Play behavior. New voice save/OPUS and favorite forwarding remain gated for OEM until 14C.3. Existing OEM voice relay and read-all logic unchanged. Android build and device acceptance pending.

## 4.2.0-chat-phase14C.1-OEM (131)

- Freeze standard CN 14B.6.1 after Phase 14B.7 regression; preserve Play and CN functional implementation, statistics and all exact-build activation gates.
- Start OEM-specific read-only comparison against CN mappings: method signatures, field types, visible UI identities, video row and original-image label recognition. Do not activate new unverified OEM hooks. Existing rounded conversation-avatar support remains unchanged.
- Previous OEM static analysis documents identical resources.arsc, 12/18 identical DEX entries; 6 differed. Original APK was partial; no fresh binary comparison here. OEM runtime evidence required.

## 4.2.0-chat-phase14B.6.1-CN (130)

- CN favorite initialization fix: 14B.6 device log shows successful hook installation but no FAV_RELAY_READY / detail/menu events. The separate CN versioned route omitted the favorite readiness gate. Include enabled favorite in native duration and relay preflight; call FavoriteVoiceProbe.ready with actual relay hook readiness. Keep chat menu independently controlled by wantForward. OEM still excluded by exact FavoriteVoiceMapping. No playback, source binding, audio processing, or other feature changes. Device verification pending.

## 4.2.0-chat-phase14B.6-CN (129)

- CN 14B.5 SILK WAV export and native relay verified in device log; OPUS, independent-save and spoof coverage still pending.
- Enable favorite forwarding candidate on exact standard CN 3220, observed FavoriteVoiceDetailUI / FavChatVoiceView 0x7f0a2017 / y0 click. CN am.x#t is a tentative signature-checked candidate, not a proven mapping. Existing chat playback discovery provides exact runtime-controller fallback if first opening a chat voice.
- Require user play, native successful callback, exact foreground item, app-owned favorite file, and CN view h canonical path equality before source binding. Reuse existing snapshot/decode/native picker/recipient verification, no autoplay or pre-play forwarding. No paths or audio contents in diagnostics. Play, OEM and 3183 behavior preserved; CN device verification pending.

## 4.2.0-chat-phase14B.5-CN (128)

- Enable chat WAV export and shared validated local audio source/OPUS normalization on the exact standard CN 3220 fingerprint. Reuse native CN message, playback and send mapping and the verified CN chat host/popup. Do not expand OEM or 3183 behavior despite the shared legacy voice transport mapping.
- Preserve original audio, use the existing temporary-file decode/normalize/verification pipeline; unknown formats fail closed. Extend bounded voice-format diagnostics to CN. Favorite voice remains Play-only.
- User accepted 14B.4.1 compile-fix banner/video baseline. Android build and CN SILK/OPUS device verification pending; statistics and previous UI features unchanged.

## 4.2.0-chat-phase14B.4.1-CN-compile-fix (127)

- Move CN banner measurement hook out of prepareUsageStats into installCompactDeviceLogin(adapter), after feature and adapter checks and before attaching controllers. Restore the statistics lifecycle method byte-for-byte to Phase 14B.4. Preserve measurement behavior and all other features. Android compile and device verification pending.

## 4.2.0-chat-phase14B.4.1-CN (126)

- Phase 14B.4 device log: native banner still 130px after height=0; title proxy click succeeded. User accepted video timestamps. Only CN header measurement changes.
- Hook LinearLayout.onMeasure only in exact CN route; override height spec to EXACTLY 0 only for the controller-owned, verified, active native banner whose layout height is already zero. Keep native width, visibility, original click and restore logic. Force layout on collapse/restore to invalidate cached measurements. If hook installation fails, leave native banner untouched.
- Add measured-height diagnostics; Play and other features unchanged. Actual ListView layout, login/logout and scroll require device verification.

## 4.2.0-chat-phase14B.4-CN (125)

- CN 3220: enable compact native device-login banner with observed ConversationListView hierarchy and toolbar; retain native click, restore, and visibility behavior. OEM remains gated.
- CN 3220: verify ao5.zb video row, ChattingVideoMvvmView, ao5.ac action tag and typed video message before applying the existing timestamp overlay. Actual video message binding and ListView collapse require device acceptance.
- Keep Phase 14B.3 accepted image/quote/vibration and statistics logic unchanged.

## 4.2.0-chat-phase14B.3-CN (124)
- CN original image: normalize Unicode and accept narrowly scoped original/download-original labels with optional size. Exact gallery button, wrapper, pager, uniqueness and per-page latch remain mandatory. Record bounded labels only on verified native original control; manual tap latches the exact control. Unknown labels still fail closed; actual CN runtime wording needs confirmation.
- System vibrator dump confirms both 80ms and 120ms notification effects rejected by global vibration settings (vibrateOn=false); retain Phase 14B.2 vibration code and require normal user settings for physical feedback. No system settings changes.
- Play behavior and other features unchanged. Android build/device test pending.

## 4.2.0-chat-phase14B.2-CN (123)
- CN-only swipe threshold feedback candidate: one 120ms notification waveform; retain silent/DND checks, no bypass flags, no duplicate pulse. Platform acceptance still needs device validation.
- CN-only original image: exact observed OperationLayerWrapper, 100ms touch settle, 80ms same-page/action confirmation, bounded 2.5s gallery follow and diagnostic button state without text contents. Preserve native click, label gate and once-per-page latch. Play timing unchanged.
- Other feature code unchanged; CN video timestamp remains pending.

## 4.2.0-chat-phase14B.1-CN (122)
- Exact CN fingerprint: candidate time (text/image/voice/emoji), avatar double-tap guard, chat avatar clip, swipe quote, original image. Shared Play behavior retained; OEM activation deferred.
- CN timestamp uses observed getView and exact holder timeTV; video not verified. Device banner, voice save and favorite relay remain pending. Read-only probes retained.
- Usage statistics and existing voice transport unchanged. Android build and device validation required.

## 4.2.0-chat-phase14B-CN (121)

- Skip new-feature adaptation for Play 3183; keep its existing functions.
- CN/OEM exact-build local structural discovery and mapped conversation rounded-avatar candidate.
- Keep Play 3202 features, statistics scheduling and all other functions unchanged.
- CN/OEM new-feature mapping and device validation pending.

## 4.2.0-chat-phase13.4-stats (119) — daily activity delivery only

- Base on accepted Phase 13.3-swipe, preserving multitouch cancellation and all enhancement hooks. Official-account returning red dot remains deferred.
- On an enabled installation's foreground signal, aim for 3 successful same-Beijing-day active acknowledgments, serially at roughly first use / +5s / +15s; retry failures after 60s. Persist attempt admission and next deadline before the request, success only after validated acknowledgment. Cap active attempts at 12 per installation/day, including build refreshes. Migrate the legacy single-ACK state without changing UUID or consent settings. A changed build may receive an additional ACK within the same daily budget after the 3-ACK target.
- One serial worker; stop at quota/cap/day rollover, cancel pending work on consent change. Foreground-only 60s local signals recover process death and midnight; no new alarm, service, wake lock or permissions. An admitted in-flight request may finish after disable; a killed process cannot guarantee all three acknowledgments.
- Keep API, endpoint, JSON fields, UUID, registration and transport checks. Correct current default-on documentation; no consent code changed. Explicit opt-in recommended before public release. Pure delivery/state tests and Java syntax check passed; Android build, server rate limits and real lifecycle scheduling require validation.

## 4.2.0-chat-phase13.3-swipe (118) — latch swipe quote after confirmation

- Base on Phase 13.2 only. User confirmed the 80 ms notification vibration works. The official-account returning red dot is explicitly deferred; do not modify the Read All path or claim it is fixed.
- Latch a verified captured gesture at the first valid 64 dp threshold (including final UP). Once latched, a normal UP commits the original message without re-testing displacement, vertical drift or the 1500 ms pre-latch limit. True system cancellation, multitouch, detached/rebound target and superseding gesture remain rejection conditions. Preserve the existing native menu verification, original-message identity and one-shot vibration policy. No auto-send.
- Extend diagnostic logs for release, invalidation and stale native targets. Pure gesture policy regression tests; real touch dispatch and Android build/device validation remain pending. Version code 118 avoids collision with other local experimental candidates.

## 4.2.0-chat-phase13.2 (115) — swipe haptic only

- Phase 13.1 log shows three submitted 32 ms touch vibration requests with successful native quote actions, but no perceptible vibration. Use an 80 ms single notification-usage pulse, following the existing PriorityChatReminder policy: respect silent ringer, DND, and explicitly disabled notification vibration intensity; no bypass flags or system setting changes. This intentionally uses the notification vibration channel rather than system touch feedback. Log non-sensitive policy values and request outcome, not physical delivery. Keep the original threshold and per-gesture latch. No fallback pulse after submission. Android/device validation pending.
- Phase 13.1 video time and read-all code unchanged. No new dependencies or permissions.

## 4.2.0-chat-phase13.1 (114) — regression fixes

- PLAY_8080 only: accept the observed gp5.ac/gp5.bc video hierarchy with a verified f9 video message (43/62), reject conflicting candidates, retain the avatar timestamp overlay.
- Left swipe: one 32 ms touch vibration at the completion threshold, including a final UP-only threshold crossing; no policy bypass, fallback to native CONFIRM when the vibrator is unavailable.
- Read all: log residual root classification; at most two native official root-only reconciliations after two consecutive zero-upstream checks and no other unread rows. Recheck the live upstream count and root selection before native save; no SQL writes, no invented success.
- Other accepted features unchanged. Android/device checks pending.

## 4.2.0-chat-phase12.3 (113) — fixed play-first favorite forwarding

- Product decision: revert Phase 12.2 experimental path-field calibration entirely. Base implementation on device-verified Phase 12.1; no direct forwarding from inferred fields, no new download or synchronization logic. Long press before a verified local playback binding prompts the user to play the selected voice. Preserve native playback, explicit forward menu, recipient selection and existing codec handling. Clear binding on pause, revalidate selected view and file before forwarding. Phase 12.2 logs confirm two successful native upload submissions after play (18660 and 7580 ms); both source snapshots were SILK. Direct forwarding is intentionally out of scope. Android device regression remains pending for this build.

## 4.2.0-chat-phase12.1 (111) — favorite voice detail forwarding candidate

- Phase 12 device evidence: FavoriteVoiceDetailUI, FavChatVoiceView 0x7f0a200e, y0 click listener, an.x native playback with absolute favorite path; detail view not long-clickable. Preserve the original favorite index menu. Add a long-press menu only to the exact standalone detail view; require one explicit native play in the current detail visit. Bind only the verified favorite path within WeChat app storage, never search unrelated files. Snapshot local bytes, decode to measure duration, reuse Phase 11.6 normalization and native picker/upload. Clear binding on pause and reject changed source or selection. Favorite and chat forward settings are independent; share relay hooks. Native listener signature, storage root, menu and device send still need validation.

## 4.2.0-chat-phase12 (110) — favorite voice discovery only

- Phase 11.6 accepted: raw Opus normalized to 933 SILK packets and 18.66 s, verified and submitted through native upload; WAV save successful. Preserve audio processing and chat forwarding unchanged.
- Exact PLAY_8080: independent default-off diagnostic for favorites; bounded Activity, selected view/tag/listener schema, popup and known playback controller observation. No content, paths or audio logged, no new send or file access. Favorite mapping and forwarding implementation pending real-device evidence.

## 4.2.0-chat-phase11.6 (109) — development only

- Phase 11.5: all three encoding profiles fail at the same ResidualEnergyFLP assertion. Pinned upstream CorrMatrixFLP omits the first off-diagonal entry for each lag in the Gram matrix. Replace that class with complete double-accumulated correlations, and ResidualEnergyFLP with finite double-precision covariance arithmetic and a bounded positive fallback. Exclude only the two replaced classes from the extracted JAR. Preserve remaining assertions, original source handling, WAV save, and forward roundtrip verification. Local numerical regression tests; actual pinned codec and device forwarding not verified.

## 4.2.0-chat-phase11.5 (108) — development only

- Phase 11.4 device log confirms raw Opus 16 kHz, 933 packets, Android PCM 48 kHz, 18.66 s, WAV save successful. Two forwarding normalization attempts failed with AssertionError after decode. Preserve the accepted save path and original prefixed SILK relay path. Re-encode PCM with fresh 16 kHz low-complexity SILK state, alternate high-complexity profile and 24 kHz fallback; cap packet capacity at upstream 250 bytes. Each attempt uses unchanged original PCM, validates decoded duration and gross signal level, cleans temporary files and records failing stage and codec stack location without audio or identifiers. Never disable assertions or send partial files. No dependency change. Actual pinned encoder and device forwarding verification pending.

## 4.2.0-chat-phase11.4 (107) — development only

- Phase 11.3 log confirms voiceformat=7, `#!OPUS_RAW_V1`, 152211 bytes, native duration 18700 ms. Add strict mono raw-v1 container parsing, little-endian packet lengths, Opus TOC duration, bounded Ogg page generation with CRC, local Android MediaExtractor/MediaCodec Opus decoding, duration check, PCM WAV at native decoded sample rate, and SILK normalization for forwarding. Adapt 48/12 kHz PCM to 24 kHz for forwarding only. Unknown, malformed and zero-length loss packets fail closed; no original-file mutation or new dependency/network request. Fix stale RuntimeDiagnostics version string. Android build and real WeChat OPUS source verification pending.

## 4.2.0-chat-phase11.3 (106) — diagnostic only

- Phase 11.2: normal SILK save and forward accepted by developer. Unknown received source is 152211 bytes with first byte 0x23, no known SILK/AMR magic, rejected both by storage and playback. Keep source acceptance, WAV decode and forwarding unchanged. Add bounded ASCII container signature token, numeric voice XML format metadata, local MediaExtractor track inspection for rejected exact-key files, and native playback controller class diagnostics. No audio file export, no message content or paths in logs, no new network calls. Unknown formats remain rejected pending identification. Android build/device verification pending.

## 4.2.0-chat-phase11.2 (105) — development only

- Phase 11.1 log: four successful WAV exports; one missing source before playback, four unknown-codec failures after playback, and one native relay rejection. No evidence yet identifying the unknown format.
- Exact PLAY_8080: share exact storage-key/codec checks between save and forward, retry local storage if playback candidate is unrecognized, test bounded complete raw AMR/AMR-WB frame structure against native duration, support explicit alternate SILK prefix, normalize compatible sources locally before contact selection. Existing prefixed SILK fast path unchanged. Non-native AMR re-encoding to Tencent SILK is lossy and not device-verified; WAV remains PCM16. No source mutation, no additional networking. Temporary conversion files cleaned on completion/cancel; unknown/ambiguous formats fail closed. Diagnostic logs contain sizes, first byte, known magic offsets, codec and outcome, never paths, keys or audio samples. Gradle and actual failing sample validation pending.

## 4.2.0-chat-phase11.1 (104) — development only

- Save selected voice as PCM16 mono WAV. SILK uses the pinned pure Java libjitsi core (24 kHz); AMR uses Android MediaCodec (8/16 kHz). No network during decoding, no source mutation, no compressed export fallback. Decode to private temporary PCM, publish MediaStore WAV only after successful conversion; delete incomplete output. Existing menu and source resolution unchanged. Gradle dependency resolution and real device decode pending.

## 4.2.0-chat-phase11 (103) — development only

- Phase 10.4 developer acceptance 6/6; log confirms seven native original-image actions across multiple pager positions. Freeze image viewer logic.
- Exact PLAY_8080 only: independent opt-in save voice action in chat long-press menu; reuse selected type-34 message, existing playback association and bounded local voice directory lookup, with exact filename/key and codec checks for saving. No auto playback, recording, sending, network, conversion or source modification. Copy via MediaStore Downloads pending row; publish only after complete copy, delete partial output on failure. SILK/AMR/AMR-WB extensions based on source header. Save and forward can be enabled separately. Swipe-owned quote menus are excluded from save insertion. Android build, actual filename patterns and native menu layout pending device test.

## 4.2.0-chat-phase10.4 (102) — development only

- Phase 10.3 confirmed MMViewPager 0x7f0a34af, indices 100000/100001, and horizontal gestures. Resolve the exact visible pager independently of the action; inspect all visible matching original buttons instead of relying on the first ID match. Reject ambiguous or incomplete scans. Strict per-pager index deduplication; bounded post-swipe follow-up, diagnostic page/action state even without a visible button. Native download unchanged; Android build and device verification pending.

## 4.2.0-chat-phase10.3 (101) — development only

- Phase 10.2: single-image original action confirmed, swipe navigation failed. Prefer a pager near the verified original button instead of treating all visible pagers equally; record class, index and candidate count. Observe touch in the active viewer hierarchy as well as Activity, deduplicate gesture source, ignore multi-touch. If a new action episode follows a horizontal gesture after a prior attempt, rearm even when pager index is unchanged; require button absence or changed button/label, never retry merely because time elapsed. Keep the native click and exact button verification. Actual pager and device behavior pending verification.

## 4.2.0-chat-phase10.2 (100) — development only

- Phase 10.1 captured three manual original actions in LauncherUI: android.widget.Button, id 0x7f0a17bb. Recognize exact verified button ID and original label in LauncherUI or chat gallery, attach bounded/throttled pre-draw observation instead of waiting for independent gallery Activity. No scanning unopened images, outgoing gallery unchanged. Native click once per known pager position or unknown visible episode, rearm conservatively after detach or sustained absence with changed button/horizontal navigation. Manual click latches attempt. Multi-image behavior and Android compile pending device verification.

## 4.2.0-chat-phase10.1 (99) — development only

- Phase 10 enabled and hook installed, but no viewer OPEN event. Add Activity.onPostResume and application lifecycle callbacks, deduplicate active session, log actual foreground Activity class. Add bounded read-only explicit original-action click diagnostics and near-label metadata. Automatic clicking remains exact ImageGalleryUI only; outgoing gallery untouched. No content or identifiers logged. Device verification pending.

## 4.2.0-chat-phase10 (98) — development only

- Phase 9.3 full-row swipe quote accepted by developer (10/10). Freeze swipe quote and all other existing feature implementations.
- Add opt-in automatic view original in exact PLAY_8080 chat ImageGalleryUI only. Recognize an explicit visible enabled native action with original-image label, require stable candidate, wait until user touch ends, invoke its native click once per verified pager position per resumed session; unknown pager fallback at most one attempt per session. Never scan unopened chats, modify outgoing gallery, or retry downloads automatically. No new module network endpoint; native WeChat original download may consume data. Button and pager identification are runtime candidates, pending Android build and device verification.

## 4.2.0-chat-phase9.3 (97) — development only

- Phase 9.2 native quote popup suppression accepted. Expand swipe start from the bubble rectangle to the entire visible chat-list width at the verified bubble's visible vertical band. Keep the existing 24dp capture / 64dp release thresholds, text/image/voice checks, native scroll/tap/long-press behavior and hidden quote-menu flow. Exclude inter-message spacing and timestamp-only areas; reject overlapping candidates. Lock the original message identity on ACTION_DOWN; use a visible interior bubble coordinate for a blank-area swipe. No new network requests or automatic sending. Android build and on-device acceptance pending.

## 4.2.0-chat-phase9.2 (96) — development only

- Phase 9.1 text, image and voice quote accepted; native long-press popup briefly flashes. Preserve gesture thresholds and native menu action. Hide only a verified swipe-owned popup before show; keep its content and separate popup decor transparent until detach or reuse. Execute the native quote click immediately after synchronous long press returns, or queue it for asynchronous menu creation. Restore on failure/timeout; ordinary long presses remain visible. No message sending, new network requests or unrelated feature changes. Device visual verification pending; native text-selection highlight may need separate adjustment.

## 4.2.0-chat-phase9.1 (95) — development only

- Phase 9 plain text swipe quote accepted on PLAY_8080, four verified native menu clicks. Add exact image and voice bubble checks (types 3 and 34), preserve native text behavior, require verified native quote menu item for every type. Media support pending on-device verification.
- Add bounded 12dp follow motion and one haptic tick at completion threshold. Restore native translation on release, cancellation, invalidation, new gesture or detach. No message sending, no new network requests. Video and file bubbles unchanged. Android build and device acceptance pending.

## 4.2.0-chat-phase9 (94) — development only

- Phase 8.4 rounded avatars accepted on PLAY_8080; preserve all existing rendering and settings code.
- Add opt-in swipe left to quote verified plain text bubbles on exact PLAY_8080. Detect horizontal gesture, cancel native touch only after capture, require sufficient leftward release. Revalidate native message identity before invoking the native long press and the verified quote menu item. Never send a message, no new network requests. Non-text messages unchanged; native menu may briefly appear. Android build and on-device acceptance pending.

## 4.2.0-chat-phase8.4 (93) — development only

- Phase 8.3 confirmed native chat ImageView.onDraw, du1.e BitmapDrawable subclass and 72x72 drawable bounds within 94x94 hardware avatar views. The declared du1.e draw method has not yet been observed directly. Replace broad render diagnostics with scoped ImageView.onDraw and du1.e.draw canvas clipping; do not change view layers, layout, image data, or listeners. Keep conversation list outline implementation unchanged.
- At most two ephemeral local alpha samples at 10% and 20% offsets and center; native 2px corner transparency was insufficient to establish circularity. No image files, RGB logs, or new network requests. Device rendering validation pending.

## 4.2.0-chat-phase8.3 (92) — diagnostic only

- Phase 8.2 software composite executed but chat avatars remained square. Remove chat avatar software layer and canvas modifications; preserve working conversation list outline clipping.
- On exact PLAY_8080 with rounded avatar enabled, inspect actual native class declarations, image setters, draw methods, avatar/mask/child metadata and at most two transient local alpha-only samples. No RGB, chat contents, user identifiers, files or uploads added. No changes to chat message layout or touch.
- Android build and device diagnostics pending. This is not a claimed visual fix.

## 4.2.0-chat-phase8.2 (91) — development only

- Phase 8.1 mask outline and dispatchDraw clipping ran but did not visibly round chat avatars. Conversation list clipping stays unchanged.
- For verified message MaskLayout only, use a software layer and isolate the full native draw; erase the four outer corners with DST_OUT after rendering. Guard nested dispatchDraw fallback, restore canvas state, log actual entry and hardware flag. Do not modify row size, timestamp overlay, touch listeners or other features.
- PLAY_8080 only. Android build and real-device rendering still need verification; localized software rendering may incur overhead.

## 4.2.0-chat-phase8.1 (90) — development only

- Phase 8 conversation list rounding accepted; message avatar rounding not visible despite applied logs.
- Preserve conversation outline implementation. For verified message avatars clip native MaskLayout instead of its inner image, including guarded canvas clipping of native dispatchDraw and balanced canvas save/restore. No row, time overlay, touch, or network changes.
- Exact PLAY_8080 only; Android compilation and device visual validation pending.

## 4.2.0-chat-phase8 (89) — development only

- Phase 7 core double-tap blocking accepted on PLAY_8080 (five logged blocks); unexpected switch reset remains a regression item.
- Add opt-in rounded avatars for mapped conversation rows and native message avatars on PLAY_8080 only. Use native view outline clipping (50% of shorter edge); preserve size, positions, and touch behavior. Restore conversation avatar outline before native rebind.
- No network or other feature changes; chat time short-row warning remains a regression item. Android build and device validation pending.

## 4.2.0-chat-phase7 (88) — development only

- Phase 6 (long-message unfolding) cancelled by maintainer; preserve native folding.
- Phase 5.1 accepted on PLAY_8080, light/dark profiles; timestamp implementation unchanged.
- Add opt-in chat avatar double-tap guard scoped to PLAY_8080 and verified message avatar hierarchy. First tap and ordinary long press pass through. Rapid second touch is consumed; native behavior and scroll require device validation.
- No other feature or network changes.

## 4.2.0-chat-phase5.1 (86) — development only

- PLAY_8080: move exact time from the center label to below each native avatar; anchor on actual avatar geometry, use a noninteractive row overlay, reserve minimum space only for short rows and suppress the native centered label for matched rows.
- Keep the full date on separate line for historical messages, time to seconds; native theme text color, same setting key. Restore native visibility/minimum sizes before adapter rebind. Unverified messages or rows without a verified avatar retain native rendering.
- No network or other feature changes. Runtime layout verification required.

## 4.2.0-chat-phase5 (85) — development only

- PLAY_8080: per-message exact timestamp using the verified bubble tag a.d.b and native h0.timeTV, with compact vertical padding and pre-measure handling.
- Separate opt-in setting; preserve all earlier hooks and the accepted device login feature. No network changes. Long-message unfolding is deferred to Phase 6.
- Skip rows without a verified message rather than invent timestamps. Runtime verification required.

## 4.2.0-chat-phase4.2 (84) — development only

- Phase 4.1 identified chat host, avatar and quote popup, but yielded no message binding path.
- Probe known voice tag path and bounded gp5/chat wrapper graph; log type and field names only.
- Observe fixed “更多信息” suffix in MMNeat7extView text arguments and inspect TextPreviewUI independently of the chat tree dump limit.
- Correct runtime version label. No existing business hook or network changes; no new functional feature yet.

## 4.2.0-chat-phase4.1 (83) — development only

- Phase 4 log had no chat probe records; add explicit gate and lifecycle diagnostics.
- Temporary fresh diagnostic switch defaults on for exact PLAY_8080 only; can be turned off.
- Add dedicated chat activity tree fallback and bounded class/field-path-only message binding discovery.
- No existing feature logic or network changes.

## 4.2.0-chat-phase4 (82) — development only

- Accepted device-phase3 is retained unchanged.
- Add opt-in read-only chat UI discovery on exact PLAY_8080 only. No message content logging or new network calls.
- Defer other-build adaptation until all new features are accepted.

# 更新日志

## v4.2.0-device-phase3 (81) — 开发测试版

- 精简设备登录提示：改用绘制前布局处理、保留原行压缩状态、缓存滚动脱离的原生状态；仅 Play 3202，待真机验收。
- 详见 docs/DEVICE_LOGIN_PHASE3.md。

## v4.1.0 (78) — 2026-12-06

- 新增 OEM 微信 8.0.80（3220）独立精确指纹适配，15 项核心功能全部开放；开发者确认 Phase 4 专项真机验收 20/20 通过。
- 保留 OEM 全部已读冷启动捕获修复及原生调用安全校验。Phase 3.1 和 Phase 4 日志确认首轮通过、剩余未读为零。
- 原有三个构建及使用统计功能不变。正式版仅调整版本标识、兼容状态文字、发布文档及离线检查入口；正式 APK 待签名构建、覆盖安装及回归抽测。

## v4.1.0-phase4 (77) — 开发测试版

- OEM Phase 3.1 全部已读冷启动专项验收通过，保留九个存储捕获 Hook。
- 开放 OEM 剩余业务候选适配：屏蔽正在输入、语音转发、语音时长、防撤回（及提示）、聊天导出、重要会话提醒。
- 复用 CN 3220 映射，保留独立指纹、主进程门控和原运行时安全预检；统计及原有三个构建不改。
- 已通过 OEM 18 个 DEX 的关键锚点与 Java 离线测试，待 Android 编译和真机验收。

## v4.1.0-phase3.1 (76) — 开发测试版

- OEM 3220 冷启动后全部已读预检未就绪：增加已确认签名的会话存储构造及查询捕获 Hook，仅 OEM 生效。
- 增加预检等待日志中的 storeReady 和候选数量，不记录聊天内容，不主动调用宿主查询来触发捕获，不改变原生已读及校验路径。
- 其他功能及统计策略不变；待真机复测。

## v4.1.0-phase3 (75) — 开发测试版

- OEM Phase 2 真机验收通过；Phase 3 新增聊天列表美化、全部已读候选适配，复用 CN 3220 映射。
- 修正运行诊断版本标识和 OEM 设置页面阶段说明。
- 其他业务功能仍关闭，原有三个构建及统计策略不变。

## v4.1.0-phase2 (74) — 开发测试版

- OEM 3220 Phase 1 日志验收通过；新增原图、九图限制、语音倍速及视频倍速候选适配，保留签名检查。
- 18 个 DEX 中 6 个与 CN 不同，继续独立指纹路由；聊天列表和业务功能暂不开放。
- 原有三个构建及统计策略不变；等待 Android 编译与真机验收。详见 docs/OEM_8080_PHASE2.md。

## v4.0.0 (72) — 2026-12-06

- 新增默认关闭、主动授权的使用统计：随机安装 UUID、安装与活跃统计、模块及微信构建和 Android 版本分布；自建 HTTPS 服务，私有统计后台。
- 官网微信 8.0.80（3220）匹配既有 CN_8080 构建适配；无需新增适配器。
- 优化语音转发菜单图标、同步显示、宽度与间距；美化好友 WXID 查看及复制入口；补充隐藏桌面图标的系统限制说明。
- 开发者确认 RC1 最终验收 28/28；Play 3202 日志确认加载、配置读取、授权控制、登记、活跃上报、原生模糊及菜单显示前注入。其他专项以开发者勾选结果为依据。
- 正式源码只更新版本标识及发布文档，保留 RC1 的功能、配置、统计协议和兼容映射。正式签名 APK 尚需本地构建及覆盖安装确认。


## v4.0.0-rc1 (71) — 正式发布候选版

- 汇总 v4 主动授权统计、官网 3220 兼容验证、语音转发菜单图标和同步显示及间距优化、WXID 入口美化、隐藏图标说明。
- RC3 八项专项验收由开发者确认通过；冻结功能，更新版本标识、官网构建说明、隐私与发布文档，移除临时菜单宽度诊断日志。
- 统计协议、服务端、兼容适配器和核心业务逻辑保持不变。该条为历史候选记录；后续开发者已确认 RC1 最终验收通过，正式版本见上。

以下 Phase 2–10 条目保留为历史记录。

## v4.0.0-phase10-rc3 (70) — 开发测试版

- RC2 已由开发者确认通过；优化好友资料页 WXID 入口，移除绿色实体按钮及阴影，优先复用资料信息行的原生文字样式，保留安全回退。
- 仅调整展示；保留原联系人标识读取、查看弹窗、复制逻辑及提示，不改变语音菜单、统计和兼容性参数。待真机验收。

## v4.0.0-phase10-rc2 (69) — 开发测试版

- RC1 专项验收 12/12 由开发者确认通过；截图中转发项宽度偏窄。
- 转发项在测量时匹配相邻原生收藏项实际宽度，保留固定宽度、权重及父容器限制。
- 保留 RC1 图标及无固定延迟插入策略。无其他业务或统计变更，开发者确认间距验收通过。

## v4.0.0-phase10-rc1 (68) — 开发测试版

- 官网 3220 使用既有 CN_8080；Pixel 5 / Android 12 的 Phase 3 功能回归由开发者确认通过。
- 优化语音转发菜单插入时机，移除 180ms 固定延迟；增加原生资源优先的图标、匹配原生菜单样式。
- 隐藏桌面图标补充系统生成应用详情入口的说明，不修改底层实现。
- 统计协议、业务适配及服务端不变。候选待真机验收。

## v4.0.0-phase3 (67) — 开发测试版

- 单一授权开关保持不变；模块进程在授权后使用 HTTPS 上报登记与微信前台活跃。
- 本机 IPC 只接受同空间微信 UID 的无数据前台信号；不向微信返回授权或 UUID。
- 新增 INTERNET 权限，禁用明文流量；固定统计 User-Agent，不发送硬件标识。
- 成功上报后持久去重，失败后仅在后续机会重试；无定时后台唤醒。
- 保持既有功能适配及保护门禁。待 Android 编译、真机与公网验收。

## v4.0.0-phase2 (66) — 开发测试版

- 关于页新增单一「参与使用统计」开关及小字说明，默认关闭，无二次确认。
- 本机独立私有配置保存授权和随机 UUID v4；首次授权时生成，关闭保留，重新开启复用。
- 本阶段没有网络权限、统计网络请求、微信进程统计 Hook 或远程配置同步；现有增强功能及适配器保持不变。
- Java 状态逻辑自测通过；Android 构建和真机验收待执行。

## v3.1.1 (65) — 2026-12-04

- 修复前后台切换后的真实模糊边框与玻璃材质异常，保留 RC1 渲染恢复方案。
- 全部已读按钮改为绘制前及生命周期驱动的显隐，取消原定时轮询。
- RC1 8/8、RC2 9/9 开发者真机验收通过；Play 3202 / Android 17 日志确认显隐、模糊恢复及已读入口（无待处理未读）。其他构建保留原适配，未进行本热修复专项回归。
- 正式源码仅更新版本标识和文档；正式 APK 待本地签名构建及覆盖安装确认。旧 Android 兼容模糊路径仍未真机验证。

以下候选版本条目为历史记录。

## v3.1.1-rc2 (64)

- RC1 玻璃前后台恢复经开发者测试通过。
- 全部已读按钮取消 700/1200ms 定时轮询，改为绘制前可见性检查及 Activity 生命周期监听；保留已读业务逻辑、外观与构建门禁。待真机验收。

## v3.1.1-rc1 (63)

- 修复候选：真实背景模糊在微信前后台切换后边框及材质失效。窗口焦点恢复时重新建立渲染节点，玻璃材质独立绘制。
- 保留原有配置、兼容性门禁与业务 Hook。待真机复测。

## v3.1.0 (62) — 2026-12-04

- 新增本地兼容性报告、撤回提示自定义、导航栏六种外观预设及文字开关、全部已读五种外观预设及三种内容。
- 支持两类控件共享真实背景模糊与回退材质；设置预览节流和重置。
- Play 3202 / Android 17 已完成 Phase 1–8 分阶段验收；原生模糊及实际全部已读有日志证据。
- RC1 三个构建共 18 项回归由开发者确认通过（无独立 RC1 日志）；正式版仅更新版本标识与发布文档，保留必要诊断。旧系统 GPU 兼容及回退路径仍未真机验证，正式签名 APK 待本地构建与覆盖安装抽测。

## v3.0.0 (49) — 2026-12-04

- 新增国内微信 8.0.80（3220）独立构建适配，RC1 国内版 21 项功能经开发者最终真机勾选验收通过。
- 修复国内3220与 Google Play 3202 的公众号、服务号已读后重启恢复问题；3183保留旧路径，不移植此修复。
- 保留精确指纹门禁、主进程保护及未知构建保护；清理临时诊断 Hook 与高频日志。
- 国内版已验证 40,415 条好友记录和 185 条群聊记录的完整写入；部分发送者和未知消息类型解析仍有限制。
- 正式源码仅更新 RC1 的版本标识和发布文档，不改变业务逻辑。正式签名 APK 待本地构建、安装及发布；Play 3202 的专项修复已于 5A12 验收，未收到独立 RC1 复测日志。

## v3.0.0-rc1 (48)

- 国内微信8.0.80（3220）独立版本路由，保留 Phase 7 全功能映射。
- 3220及3202原生聚合已读持久化修复保留；3183按开发者决定不移植此修复。
- 移除33个CN聚合诊断Hook、菜单/长按追踪、启动及批处理诊断快照、早期只读探针；保留业务验证。
- 修正设置页兼容状态，减少数据库候选及查询诊断日志。
- 正式签名APK构建及最终真机回归待完成。以下阶段记录为历史状态。

> **v3.0.0-phase7 (47)**：国内微信3220聊天导出及重要会话提醒候选适配，Phase 6 为基线；真机验收待执行。详见 [Phase 7](docs/CN_8080_PHASE7.md)。

> **v3.0.0-phase6 (46)**：国内微信3220聊天列表美化候选适配，5B已真机验收；已读及语音业务逻辑不变。详见 [Phase 6](docs/CN_8080_PHASE6.md)。

> v3.0.0-phase5a12 (44): Play 8.0.80 (3202) aggregate read port trial. CN 3220 retains Phase 5A11; Play 3183 unchanged. Device acceptance pending.

## v3.0.0-phase5a11 (43)

- 国内3220：保留公众号5A9路径及服务号5A10隔离逻辑，新增微信原生通知批量已读入口 `tw.r0#Ej(long)`（参数沿用聊天组件的批量已读常量）；独立验证原生通知计数，不清空历史消息，不直接写SQL。仍待真机持久化验证。

## v3.0.0-phase5a10 (42)

- 国内3220：5A9 公众号时间线已读已通过重启验收，保留其逻辑。服务号隔离 onEnterAsync 调用，停止模块提前保存服务号根会话及并行业务调用，观察原生回调是否完成持久化。新增9个只读观测点；其他版本保持不变。
- 本版是时序隔离试验，不保证服务号即时或持久化已读。

## v3.0.0-phase5a9 (41)

- 3220: 调用公众号原生时间线已读与服务号原生业务入口，独立核验上游计数；仍需真机验证。

## v3.0.0-phase5a8 (40)

- CN 3220：对照追踪原生 C++ onEnterAsync、数据变更事件、清除任务、通知计数及公众号时间线已读列表长度；不输出 ID、原始参数或消息内容。
- 保留 5A7 行为，未宣称持久化修复；Play 不变。

## v3.0.0-phase5a7 (39)

- CN 3220：两类聚合根都通过 X1(0)、a2(0) 清普通及免打扰未读，保留公众号 flag 和业务通知调用；增加被动业务模型计数与原生调用追踪。
- 仅修复试验，不保证跨重启；不直接写 SQL、不改 Play。

## v3.0.0-phase5a6 (38)

- CN 3220：聚合根会话独立对象保存试验，公众号 c2(2048)+W，服务号 X1(0)+W（W 转发 Y(true,true)），再调用已有业务通知已读方法。普通会话仍使用 b0，根会话最后执行。
- 增加根会话 attrflag 及未读数诊断；不直接写 SQL，不自动重试，不改 Play 路径。重启持久化尚待验证。

## v3.0.0-phase5a5 (37)

- Phase 5A4 重启红点复现；保留该试验行为，仅增加 30 秒模块/原生对照追踪及 12 个精确业务调用观测点，整数参数不解释为成功码。
- Play 路径不变，未修复持久化问题。

## v3.0.0-phase5a4 (36)

- 国内 3220：仅对用户点击时有未读的公众号/服务号根会话，在原生 b0 成功后调用各自专用的原生业务通知已读方法；失败不自动重试。保留诊断及安全门禁。Play 路径未变。
- 这是修复试验，原生业务方法返回不代表异步同步完成；重启验收待执行。

## v3.0.0-phase5a3 (35)

- 国内 3220：长按全部已读开启30秒、最多100条去重的原生 WCDB 写调用元数据追踪。只观察宿主操作，不修改原生行为。
- 保留候选池、点击防抖及聚合快照；Play 路径不变。尚未实现持久化修复。

## v3.0.0-phase5a2 (34)

- CN 3220 聚合未读只读诊断、700ms 防抖；Play 原有行为不变。
- 尚未验证聚合未读持久化修复。

## v3.0.0-phase5a1 (33)

- 国内 3220：按身份去重的弱引用数据库候选池（最多8个），点击时按最近宿主捕获顺序逐个只读预检。
- 找不到有效对象或原生接口尚未就绪时有限重试（21轮，间隔500ms）；禁止在原生调用开始后自动重跑。
- 排除模块自身查询导致的候选污染，保留原生 b0、数量校验及最终剩余未读校验。
- 输入状态及其他适配门禁不变；Android 编译与真机复验待完成。

## v3.0.0-phase5a (32)

- Phase 4 十项真机验收通过。
- 国内版新增已读及输入状态独立映射与白名单。
- 防撤回及语音转发、时长设置留待下一阶段。

## v3.0.0-phase4 (31)

- Phase 3 六项功能真机验收通过。
- CN 3220 独立媒体试验路由，新增原图、图片上限、语音和视频倍速。
- CN 视频接口 ys4.m，初始化入口 xa；严格签名检查。
- 其余业务及聊天列表 Hook 保持关闭。

# v3.0.0-phase3 — 国内版界面试验 (versionCode 30)

- 3220 主进程独立试验「我」页面隐藏、悬浮导航、好友 WXID；其他功能与子进程保持门禁。
- 停用高频视图树日志，改为有限的界面标记摘要。
- Phase 2 已观察到聊天列表、好友资料、相册与预览；启动日志和「我」/「发现」细节缺失，需真机专项验证。

# v3.0.0-phase2 — 国内版静态扫描与只读诊断 (versionCode 29)

- 3220 主进程增加有限生命周期观察；不执行增强 Hook。
- DEX 类定义及字符串盘点见 docs/CN_8080_PHASE2_STATIC.txt。
- Phase 1 截图及四个子进程验收通过；主进程日志待补验。

# v3.0.0-phase1 — 国内微信构建识别 (versionCode 28)

- 新增 CN_8080 与独立保护路由，3220 不安装增强 Hook。
- 设置页显示国内版识别及保护状态；原设置、3183/3202 路由不变。
- 实际 3220 样本 JDK 门禁自测通过，Android 编译、真机验收及旧样本完整回归待验证。

# v2.1.0 — 隐藏桌面图标 (versionCode 27)

- 「关于 ZilinVchat」新增「应用设置 → 隐藏桌面图标」，默认关闭，实时生效，按 Android 用户空间独立保存。
- 使用独立 LauncherAlias，保留 MainActivity、Xposed 模块设置及 INFO 启动入口；不禁用应用、不更改微信 Hook、无需同步框架。
- 隐藏后从 Vector/LSPosed 或 ADB 打开设置恢复。Android 10+ 合成应用信息图标及桌面刷新行为需真机确认。
- 包名、签名要求、原设置键及微信适配映射不变；新增功能待 Android Studio 构建和真机验收。

# v2.0.0 — 多版本适配与设置界面重构 (versionCode 26)

- 支持 Google Play 微信 8.0.79 (3183) 与 8.0.80 (3202) 指定构建，未知构建暂停增强 Hook。
- 保留 20 项功能；独立版本参数、动态定位及离线兼容检查工具。
- 七分类二级设置、深色主题、精简说明、从属参数折叠；保留设置及原打赏码。
- 关于页新增 QQ 群 186569587，点击复制群号。
- 基于 Phase 12 CompileFix 真机验收通过的源码；仅修改版本标识、关于页及发布文档，未变更 Hook 行为。
- 3202 已获开发者验收；3183 最终回归尚未完成，重要会话部分专项与大型导出压力测试略过。正式 APK 编译、签名及 QQ 入口实机验证待进行。

# v2.0.0-phase12 — Settings UI (versionCode 25)

- Seven category pages with native back navigation, grouped controls, system dark theme and compatibility details.
- Remove obsolete voice forwarding duration copy and long operation instructions; keep original donation resource in About.
- Preserve preference keys, ranges, defaults and framework synchronization; subordinate controls collapse without resetting values.
- No functional Hook changes. CompileFix added the missing Toast import; developer confirmed Android build and device acceptance passed.

# v2.0.0-phase11 — Release preparation (versionCode 24)

- Centralize exact-build route selection and retain the tested 3202 feature gates and 3183 legacy path.
- Align settings, module metadata and release documentation; reduce repeated recall database INFO logs without changing capture behavior.
- Preserve all feature mappings and historical analysis notes; add repeatable offline fingerprint and JDK checks.
- Phase 10: 22/23 UI checklist items marked; developer explicitly waives remaining specialized checks. Log confirms list management, group toggle, one 60-second cycle and vibration request. No claim of exhaustive verification.
- Phase 11 Android build and final device regression pending; 3183 final regression and large export stress test outstanding.

## v2.0.0 Phase 10 (development)

- Add 3202 priority chat native switch and mute lookup mappings. Preserve live settings, account-scoped storage, and shared DB capture.
- Phase 9 user acceptance passed; large history stress test remains outstanding.
- Android build/device acceptance pending.

## v2.0.0 Phase 9 (development)

- Phase 8.1 cold-start recall notice verified on 3202.
- Chat export candidate: exact-build native preference resource mapping and independent shared DB capture.
- Priority reminder remains gated. Android build/device verification pending.

# Changelog

## v2.0.0-phase8.1 — Early notice store capture candidate

- Phase 8: 16/16 device checks marked complete; log nevertheless shows first remote recall blocked without notice because store was not ready.
- 3202 only: observe the host message store getter return during early initialization. Preserve native insert capture as fallback. No forced getter invocation, new host store or direct database write.
- Cold-start notice behavior still requires real-device verification.

## v2.0.0-phase8 — Anti-revoke candidate

- Phase 7: all 18 real-device checks confirmed.
- Exact-build revoke and native notice mappings; independently gated runtime anchor scans.
- Unified 3202 shared DB capture for read-all and recall, even when read-all is disabled. Self/unknown recalls pass through.
- Candidate only; Android build and device verification pending.

## v2.0.0-phase7 — Voice candidates

- Exact-build voice mapping, duration and forwarding signature checks; runtime candidate only.
- Phase 6: all 13 real-device checks confirmed; 12 native read calls succeeded, remaining=0.

## v2.0.0-phase6 — Read-all and typing candidates

- Exact-build native read storage mapping, RecyclerView button host detection, and existing read-only preflight/native batch verification.
- Reuse typing scanner with exact 3202 target confirmation.
- Keep all other legacy business hooks blocked on 3202.

## v2.0.0-phase5 — Gallery and playback candidates

- Phase 4.1 真机验收通过（8.0.80 RecyclerView 路径及六项列表美化）。
- 独立 PlaybackCompatibility 参数映射，保留 3183 参数；3202 候选参数经静态 DEX 检查。
- 3202 单独放行图片数量、语音及视频倍速；复用原有控制逻辑，运行时校验签名。
- 新增功能尚未真机验证；未知构建仍拦截，其他未适配功能仍停用。

## v2.0.0-phase4.1 — Recycler binding candidate

- Phase 4 真机日志仅显示安装成功，无条目匹配或应用记录；前四项回归正常。
- 3202 增加 oq5.o#h 的 Recycler 绑定路径，继续保留 ListView 路径和真实布局资源映射。
- 添加限量绑定诊断，不采集昵称、文本或账号标识。versionCode=16。待 Android 编译及真机验证。

## v2.0.0-phase4 — Chat list compatibility candidate

- Phase 3 开发者真机验收完成；原图 Intent 注入正常，UI 复选框回退未找到控件。
- 按真实布局建立 3183/3202 独立资源映射，复用列表绑定、行高修正和配置。
- 3202 仅新增聊天列表候选功能；其他未验证功能继续阻断。versionCode=15。待完整 Android 编译和真机测试。

## v1.4.0 — Priority Chat Reminder

- 新增好友及群聊的重要会话标记，复用微信原生开关，位于聊天信息页底部。
- 任意重要会话存在未读消息时周期性振动；全部已读停止；多会话共用计时器，新消息不重置周期。
- 提醒间隔 1–120 分钟（默认 5 分钟）、单次/三连/长振动、会话免打扰策略及名单管理；默认关闭，实时生效。
- 名单按微信核心库路径隔离并持久化；熄屏时按需申请系统唤醒闹钟，无常驻唤醒锁。
- 保留原十九项功能和配置，versionCode=11，移除阶段性探测代码，常规诊断改为可选调试日志。
- 常规真机测试由开发者确认通过；本次部分日志证实 60 秒周期和全部已读停止，未记录 Doze 唤醒事件。深度休眠仍可能延迟；正式签名 APK 待构建与回归。

## v1.3.0 — Chat history TXT export

- 新增好友及群聊聊天记录 TXT 导出，独立开关，默认关闭。
- 支持全部历史、最近 7/30/90 天、最近一年及自定义日期；支持全部消息文字化或仅文字消息。
- 保留可读取的本地元数据，媒体文件不导出；UTF-8 TXT 固定写入 Download，完成后仅提示结果。
- 复用微信原生设置行，适配浅色与深色主题。
- 复用已打开的 WCDB 核心库连接，限制候选范围，检查数据源、消息数量与文件发布结果；不提取密钥，不增加权限或依赖。
- 保留 v1.2.0 的十八项功能、原应用 ID 与原设置键；versionCode 提升至 4。
- Phase 6 已通过开发者好友及群聊真机测试；部分群成员名称未能识别，账号切换隔离及超大历史压力测试未完成，正式签名包仍需构建验证。

## v1.2.0 — Chat list customization

- 新增聊天列表美化：隐藏会话分割线、隐藏置顶会话灰色背景（浅色模式）、调整聊天条目高度（50–150%）、调整聊天头像大小（50–150%）、隐藏最后一条消息预览、隐藏企业微信标识。
- 支持独立开关、布局最小高度保护及一键恢复默认；同步后重启微信生效。
- 修复缩小内部布局后外层会话仍保持原高度的问题；经 Phase 3.1 真机测试，80% 时内外层高度均为105px（原131px）。
- 保留 v1.1.0 的十二项功能、原应用 ID 和原设置键；versionCode 提升至 3。
- 深色模式置顶背景暂不处理；正式包签名及回归测试由发布者完成。

## v1.1.0 — Playback speed enhancements

- 新增聊天视频默认2倍速和收到的语音默认2倍速，独立开关，默认关闭。
- 视频改为等待原生播放器初始化且正在播放，再调用倍速回调并核对播放器报告的倍率；有限重试，手动调速取消待执行任务。针对冷启动首个视频不生效的问题。
- 设置页底部加入品牌标语与微信收款码，支持点击放大，不新增联网权限。
- 原有十项功能、包名、兼容版本及签名升级路径保持不变。
- 核心倍速实现已真机通过；冷启动修正和本次整合需完成最终回归测试。

## v1.0.0 — Initial public release

- 首次发布 **ZilinVchat** 的完整 Android Studio 源码。
- 适配 **Vector / LSPosed** 与 **libxposed API 102**。
- 实现十项微信增强功能：入口隐藏、WXID、默认原图、扩展选图、悬浮导航、全部已读、语音转发、语音时长设置、输入状态控制、防撤回与提示。
- 支持悬浮导航及全部已读按钮的外观与位置设置。
- 支持收发双方语音的原生转发与原始时长继承。
- 隐藏「我」页面入口时在首帧绘制前生效。
- 经测试的主要运行环境：Google Play 微信 **8.0.79（3183）**、Pixel 9 Pro、Android 17、Vector-LSPosed。

当前仅对上述环境的兼容性有实测依据；其他微信版本需要单独适配与验证。
