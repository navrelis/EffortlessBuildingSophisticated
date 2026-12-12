# Decisions

- #1 is already fixed in code since 4.0.0 (MyPlaceContext receives the real player; crash log came from an older build). Add defensive try/catch around third-party getStateForPlacement. Reason: other mods can still throw during preview, and that runs in the client tick.
- #4 fix places with the real inventory stack's data components (vanilla BlockItem.place order: BLOCK_ENTITY_DATA, applyComponentsFromItemStack, setPlacedBy with the player). Reason: the server currently places `new ItemStack(item)`, which drops all data.
- Survival replace reuses the survival-breaking tool/durability/drops/delay code. Reason: user choice; consistent balance with 4.1.0 mass breaking.
- Fabric gets real JSON config files (Gson, bundled with Minecraft). Reason: Fabric had no config file at all, so a "config option" would otherwise be impossible.
- Fabric work first, NeoForge parity afterwards in one task. Reason: avoids two agents editing mirrored logic at the same time; Fabric is the primary target.
- T3 runs in a git worktree so it can build in parallel with T1 without half-written code from the other agent breaking its compile.
- Fabric server config sync skips server-only values (whitelist). Reason: clients never need them and names should not leak to every joining player.
- Undo of a survival break now costs the block's item (derived from the state). Reason: it previously crashed (new ItemStack(null)); a free re-place would duplicate items since the drops were kept.
- Server skipFirst uses identity (==) and never matches after decoding; left as is because Quick Replace in Disable mode relies on the server handling the first position. Reason: changing it would break creative/survival quick replace in Disable mode.
- Survival: same-block targets are placed only as one-step merges (slab->double, +1 candle/pickle/egg), never mined; other same-block cases skipped. Server now rejects survival overwrites of non-replaceable blocks when survival replace is off. Reason: prevents mine-1-pay-1-get-2 dupes and closes a modified-client overwrite hole.
- NeoForge keeps its uncapped Building Upgrade supply (tier only gates access); its tooltip is reworded instead of adding a cap + anchor. Reason: least-risk honest fix; a cap on NeoForge would need the Fabric anchor port and changes balance without being asked.
- Version 4.2.1 for the limitation fixes. Reason: 4.2.0 jars may already be published by the user; a new version is safe either way.
- The Fabric startup ERROR 'No data fixer registered for' is left alone: it comes from the unofficial Sophisticated Backpacks Fabric port (empty EntityType id), not from this mod.
- Survival mod-breaking still refuses hardness>0 blocks without a tool (4.1.0 design, documented in ToolSelector); not changed. Reason: deliberate balance decision from the survival-breaking design, not a defect.
- (Round 2, supersedes the NeoForge 'uncapped supply' decision above) NeoForge now caps Building Upgrade supply per build and keeps the held-block anchor like Fabric; tooltip restored. Reason: user asked to remove the loader difference.

## Multi-version session (2026-09-24)
- Scope = every MC version with an SB release, on every loader that exists for it; SB integration only where SB exists for that loader+version. Reason: user answer "every mc version where the SB release exists", original goal "available on Forge, NeoForge and Fabric".
- Layout per version branch: MultiLoader-Template style (`common/` + loader folders, platform Services). Reason: ~40 builds; hand parity of two full copies already produced drift (Curios dedup, lang keys, recipe names).
- Both config backends kept (Fabric JSON, NeoForge/Forge TOML) behind one common API. Reason: existing user config files keep working.
- SB integration behind a common interface with a no-op default, SB classes per loader folder. Reason: Fabric port and official SB APIs differ; loaders/versions without SB must compile without it.
- Create stack (Flywheel/Ponder/Catnip/Vanillin) dropped in favour of the vanilla preview renderer from the 1.21.11 draft. Reason: only one Catnip call site; the stack does not exist for most target versions or Forge; smaller jars.
- Upstream jars git-ignored, manifest + fetch script committed on main. Reason: third-party binaries, public repo.
- Builds must work from a clean clone (CurseMaven/Modrinth/public mavens only). Reason: CI and future-proofing; the old Fabric build depended on loom-cache files.
- Recipe file names unified to the NeoForge names (`decompress_compressed_*`). Reason: one common resource set.
- Standalone Gradle build per loader folder (common/ shared via srcDir, shared props in one root file), no root multi-project build. Reason: FG6 (Gradle 8.4-8.8) and Loom 1.18 (Gradle >=9.7, JDK 25) cannot share one Gradle build on older branches; same pattern on every branch.
- Vendored the needed Catnip classes (MIT) instead of the 1.21.11 fallback renderer. Reason: the fallback draws opaque ghosts without checkerboard faces; vendoring keeps the 4.2.1 look with no runtime dependency.
- Declared minimum loader versions = oldest version the code was actually run on. Reason: an untested low floor becomes a NoSuchMethodError crash for players.
- One canonical copy of per-branch infra (CI workflow, release.ps1, build-all.ps1) in templates/branch on main, copied by scripts/sync-branch-infra.ps1. Reason: 16 branches would otherwise drift.

## Session 2026-09-25, round 2 (user: "finish PlayerSettingsGui, fix randomizer bag, fix all bugs, all versions")
- PlayerSettingsGui becomes the in-game editor of the existing client config (Visuals + Performance: preview toggles, preview scale, appear/break animation length, render distance, limits, throttling). Reason: its "shader type/speed" controls had no feature behind them (no shader exists since the Create stack was dropped); the client config is the real per-player setting set. Opened from the radial menu (existing OPEN_PLAYER_SETTINGS action) and a keybinding (unbound by default, like other optional keys). Saves to the loader's client config file (Fabric JSON, Forge/NeoForge TOML) on Done/close.
- Randomizer bag titles: scaled down to fit the texture width (min scale), below that ellipsis + full title as tooltip. Reason: keeps the full name readable in every language and for renamed bags.
- The 6 unused widget classes in gui/elements are deleted on every branch. Reason: dead code, no screen uses them.
- The three bugs 4.2.1 left unchanged are fixed: snow-layer merge undo refunds the layer; a failed normal placement is not charged; Disable mode + Quick Replace on a single block shows its preview outline. Reason: user asked to fix all bugs.
- Order: reference on mc/1.21.1 (GUI + gameplay in parallel worktrees, lead merges), then ports per branch by the agents that did H5, then a full test-all-versions run.

## Round 3 (2026-09-25, after the 5.0.0 upload): bugs found while writing the description -> 5.0.1
- Fix: Fabric per-player data (power level, modifier settings) persisted; server-side validation of reach/build limits
  with the common config synced; Fabric claim/protection mods consulted (Fabric API break event, optional protection
  API); Array per-axis limit enforced; offhand-bag filter accepts only the bag's blocks; previous build mode tracks radial
  choices; dead lang/tooltips for unregistered items removed; hard-coded English -> translation keys; double-slab cost.
- Keep (earlier balance decisions): Protect Tile Entities also protects during survival mass breaking; survival mass
  breaking needs an effective tool. User may override.
- (2026-09-26) Balance decisions kept (user): Protect Tile Entities also protects during survival mass breaking; mass breaking needs an effective tool. Terrain Mound gets no alpha label (user).
- (2026-09-26) Tags: v<version> on main (as 5.0.0) plus v<version>+<mc> per branch (docs/RELEASING.md). Reason: per-branch tags point at the commit of each branch's jars.

## 5.0.2 hotfix (2026-10-02)
- NeoForge survival break posts BlockDropsEvent with the real drops (ItemEntity carriers, mutable list) and hands out exactly what survives the event; canceled = no items, no XP. Reason: matches NeoForge's own CommonHooks.handleBlockDrops, so drop-changing mods (Apothic Boon, auto-smelt, telekinesis) work instead of crashing or being ignored.
- The carrier ItemEntities are never added to the world; their stacks go through the existing drop callback (backpack/inventory). Reason: keeps our drop routing unchanged.
- 5.0.2 only on the 8 affected branches (all their loaders, since common/ changes); the 9 others stay 5.0.1. Upload via -JarDir with just those jars. Reason: releases are per branch (docs/RELEASING.md); re-uploading 9 unchanged branches would only be noise.

## 5.1.0 (2026-10-19)
- Reach "not permanent" = client not re-synced after respawn (server data was always kept). Fix: send PowerLevelPacket in onPlayerRespawned. Reason: vanilla creates a new client player on respawn; login/dimension change already re-send.
- Balance on/off: dedicated server -> server config only; integrated server (singleplayer/LAN host) -> host's client setting OR server config. Reason: user: "client is for singleplayer, server decides for everyone"; the integrated server runs in the client JVM, so it can read the host's client config without a packet.
- Cooldown uses real-time epoch millis stored in the player's saved data. Reason: user wants it to survive relog and offline time.
- Cooldown formula: uses in last 30 min (incl. this one) n; cooldown = 15 s if n <= 10, else min(120 s, 15 s + (n-10)*5 s). Reason: user's 15 s base / 1-2 min heavy-use range; linear and predictable.
- One-block operations exempt from all balance rules. Reason: they equal a vanilla break.
- Split: pure cooldown logic (Sonnet) separate from the integration (Opus). Reason: keep Opus to the subtle part.
- 5.1.0 upload through the project's own scripts/curseforge-upload.ps1 (not the generic uploader). Reason: all earlier releases of project 1414718 used it; plan metadata conventions (48 files, ranges, relations) live there.
- Graph refresh only via the incremental Python recipe. Reason: `graphify update .` treats the ignored versions/ worktrees as removed and prunes ~3600 nodes.

## 5.1.1 + client checks (2026-10-19, session 3)
- Smoke harness SmokeWindowMixin on Forge 36 (1.16.5) uses @Redirect of EarlyProgressVisualization.handOffWindow instead of @Inject; on 1.21.1 Forge/NeoForge @At(unsafe = true). Reason: Mixin >= 0.8.3 refuses callback injections into constructors before RETURN; Forge 36's patched Mixin 0.8.4.12 has no `unsafe` attribute, Mixin 0.8.7 does. Dev-only, no release.
- 5.1.1 only for mc/1.16.5 (3 jars), uploaded with -JarDir; the fix is client-side (packet registration), server unchanged. Reason: only branch with the bug; precedent 5.0.2.
- 1.19.4 Forge pack fix released as 5.1.2 (user choice), only the Forge jar uploaded (Fabric 1.19.4 jar unchanged, stays 5.1.0 on CurseForge; branch source says 5.1.2). Reason: only the Forge jar changed; 5.1.1 was already used for 1.16.5.
- 5.1.2 on every jar (user: one version everywhere). Reason: user wants a single version number across all files; no code change except Forge 1.19.4; 1.16.5 trio re-uploaded as 5.1.2 (5.1.1 files stay as older files).

## 5.2.0 balance rework (2026-12-05)
- Block weight w = clamp(hardness / 1.5, 0.1, 3.0) (stone = 1, deepslate 2, obsidian 3). Reason: "harder blocks cost like the seconds to break them", bounded so obsidian is not punishing.
- Tool reduction r = clamp(0.05 * log2(speed / 4), 0, 0.20), speed = tool destroy speed on the block + (eff > 0 ? eff^2 + 1 : 0). Iron ~3%, netherite+Eff V ~16%. Reason: user: tools shorten it "only a little".
- Cooldown = min(90 s, 2 s + 43 ms * sum(w * (1 - r))) * (1 - 0.05 * upgradeTier). Stone: 10 blocks 2.4 s, 64 blocks 4.7 s, 2048 blocks ~88 s. Reason: user's ~90 s for 2048, scaled down linearly.
- Escalation per use kept in code but default step 0 (off). Reason: block weighting already prices big work; flat escalation was the complaint.
- Hunger per block = 0.02 * min(w, 2) * (1 - r): 2048 stone ~41 exhaustion (~half bar), 2048 hard ~82 (~full bar). Reason: user's numbers.
- Durability multiplier default 5 -> 2. Reason: 5x stopped netherite tools after ~400 blocks; user: think from the player's side.
- Cost comes from the estimate the server already makes (estimateBreak / estimateReplaceMining loop every block once). Reason: no extra scan, no lag.
- New config section/keys so the new defaults (incl. enabled = true) reach existing installs instead of their saved old values. Reason: saved config files keep old defaults.
- (2026-12-05) License = LGPL-3.0-only everywhere (mod_license, README, LICENSE.txt notice). Reason: mod_license and README already say -only; upstream ships plain LGPL-3.0 text with no "or later" grant, so a fork must not widen it.
- (2026-12-05) mc/26.3 cut from mc/26.2; versions from official sources (Forge 66.1.8 recommended; Fabric API 0.160.6+26.3 / loader 0.19.5 and NeoForge 26.3.0.1-beta seen upstream, worker checks for newer). SB integration only if an SB 26.3 file exists.
- (2026-12-05) Art concept worker on Opus. Reason: user asked explicitly for Opus for the pixel art.
- (2026-12-05) start_session silently drops a model above the lead's family (Fable from an Opus lead): art-fable started on Opus. Fixed with set_session_model claude-fable-5-2 + redo message. Always check get_session model after starting a Fable worker.
- (2026-12-05) Name "Effortless Building Remastered", mod id `effortlessbuildingremastered`, old id migrated. Reason: user decision.
- (2026-12-05) Java package `sophisticated.building` stays. Reason: invisible to players; renaming it on 18 branches is a huge diff with no gain.
- (2026-12-05) Keybind ids/translation keys stay unchanged. Reason: options.txt stores them; changing them drops players' bindings.
- (2026-12-05) Rename + art released together as 6.0.0. Reason: mod id change breaks addons/packs/datapacks referencing the old id.
- (2026-12-05) Rename design N1 on Opus. Reason: cross-loader registry remapping + save/config migration is subtle; one wrong alias loses players' items.
- (2026-12-05) Final art assembled once in `docs/art-final/` on main, ports copy from there. Reason: one source for 18 branches.
- 2026-12-06 Logo recolour (lime/amber variants) via worker logo-fable: user asked for Fable 5.2; app ran it on Opus 5.5 (Fable not available to start). Reason: user request, art task.
- 2026-12-06 Gallery screenshots redone on 1.21.1 (worker gallery, Sonnet) for the rename. Reason: user request, old shots show old name.
- 2026-12-06 CurseForge description redesign (image cards + renders) via worker cf-design on Opus 5.5: design-heavy art direction across 3 reference projects. Reason: user request, design task.
- Wiki site: static Python generator in `site/` (no Node, no new dependency), deployed with wrangler direct upload; reason: reuses the cf-design renders and CSS, wrangler is already logged in.
- wiki-site worker on Sonnet: design system already exists, clear spec.
- Pages project `effortlessbuilding` created with `wrangler pages project create --force` (wrangler 4.171 otherwise delegates new static projects to Workers, which gives no pages.dev address).
- (2026-12-06) bench worker on Opus: driving two different mods' internals for a fair automated benchmark (MSPT, packet bytes) on two loaders is unclear, harness-heavy work. compare on Sonnet (clear read-only spec).
- (2026-12-06) Comparison and benchmark results live on main in `docs/comparison/`; benchmark harness is dev-only, never in release jars or mc/* branches.
- (2026-12-06) audit-core + audit-modes on Fable 5.2: user asked explicitly for two Fable 5.2 workers (review pass: bugs, perf, secure compact packets, in-game server config, AE2 need, build-mode quality). Read-only audits first, implementation after the user picks.
- (2026-12-06) Rebrand 6.1.0: display name "Effortless Building Expanded" (user choice). Mod id `effortlessbuildingremastered` stays: a second id change right after 6.0.0 breaks addons, datapacks, packs and worlds again for no player-visible gain; the id is invisible to players.
- (2026-12-06) New Pages project `effortlessbuilding-expanded` (effortlessbuilding-expanded.pages.dev); old project `effortlessbuilding` becomes a 301 redirect. CF title + slug change done in the browser at release.
- (2026-12-06) Release number 7.0.0 instead of 6.1.0 (user asked, lead agreed): rebrand + new network protocol (old clients cannot join new servers) + stricter placement rules are breaking changes.
- (2026-12-06) User overrode the lead: mod id changes to `effortlessbuildingexpanded` in 7.0.0, with migration from `effortlessbuildingremastered` and `sophisticatedbuilding`. Done on mc/1.21.1 after the config task merges (lang/assets paths move).
- (2026-12-06) balance worker on Fable 5.2 (user request): feature review + balance proposal; user wants balanced breaking to take time while breaking (capped 60 s) instead of a lockout cooldown.
- (2026-12-06) Balance 7.0 (user): P1 progressive breaking (60 s cap, no lockout) yes; P2 tools up to 40 % yes; P3+P4 friendlier levels (max stays 2048 blocks) yes; P5 hunger halved (0.01) but durability multiplier 1.5 (user wants 1.5-2x, not 1x); P6 presets, P7 survival replace on, P9 bags yes; P8 NO: Building Upgrade caps (32/64/128/256/2048) and recipes stay.
- (2026-12-06) P1 + P2 on Opus (multi-tick break job with an undo set open across ticks, cancel/logout/dimension paths); P3-P7, P9 on Sonnet after the mod id change (recipe/data paths move).
- (2026-12-06) Creative cap raise bundled with the compact packet task (I4): today's per-block packet and one-tick placement make 100k blocks a lag spike; only safe with the compact packet + tick spreading.
- (2026-12-06) I4 (compact server-authoritative build packet) on Opus: security boundary + BuildParams refactor across every mode/modifier with client/server determinism (bags seed, hash). Steps: BuildParams refactor first (no protocol change), then new packet + version handshake. I10 (creative cap, tick spread) after I4 and xray merge, Sonnet.
- (2026-12-06) Worker reports from mc/* branches: lead strips `.knowledge/` and root report files at merge and copies them to main's `.knowledge/sessions/`.
- (2026-12-06) User allowed archiving workers merged into mc/* (Handoffer cleanup only checks main); 14 finished workers archived. Wiki strips (worker strips) and V4 card run parallel to I4.
- (2026-12-06) Wiki strips done (merged into main); site redeploy still open (needs user OK).
- (2026-12-06) User asked for more parallel workers: limit raised to 8; ports by `git merge mc/1.21.1` into each mc/* branch, 7 Sonnet workers x 2 branches; the I10 fixes follow as a second merge.
- (2026-12-06) Port method: `git merge -s ours 3ae47c20` (mc/1.21.1 6.0.0) as synthetic base, then `git merge mc/1.21.1` (~70 vs ~270 conflicts). Two branches per worker overflowed context; one branch per worker, follow-ups continue from WIP branches. Worker limit 12 (user).
- (2026-12-06) Port review check: compare `git ls-tree -r --name-only` of common/src + fabric/src with mc/1.21.1 / closest done port; 26.3 port had dropped all I10 files despite containing 718928f7 (sent back).
- (2026-12-06 lead #2 at handoff) Open: merge port-b2 follow-up commits after 7bb5b223 on claude/blissful-bassi-ef96cd (NeoForge getBuildingUpgradeState single-scan) into mc/1.21.8; merge 1.21.10/1.21.11/26.3 after their fixes (check file list vs mc/1.21.1); 1.19.2, 1.16.5, 1.16.3 not started. User asked if ~5 parallel would be faster; lead: likely yes, parallel Gradle builds + MC test servers compete for CPU/RAM; keep at most ~5-6 running.
- (2026-12-06) User: needs the PC; run way fewer in parallel. Worker limit 2. Paused (stopped mid-turn, resume via SendMessage): 1.18.2/1.18.1 local_4efe9525, 1.21.5 local_0cda0267, 1.17.1 local_1bb00a02, 26.1.2 local_1d6b1770. Still running: 26.3 fix (port-i), 1.20.4/1.20.1 (local_3247ff82). 1.21.10 fix done at 27736771 (merge after file-list check).
- (2026-12-06) 26.1.2: port-j finished port-26.1.2 f5722db3 (build-all, 99 GameTests green); smoke Fabric/NeoForge NOT run (paused for user PC load) - run before merge.
- (2026-12-06) 26.1.2: perf features restored 0fa96b9c (RecordingBufferSource/VertexRecorder not needed, 26.2-only render path); needs build-all + tests + smoke F/N before merge.
- (2026-12-06) 1.20.4 merged into mc/1.20.4; 1.20.1 port-1.20.1 9f20867a green but has dead old ServerPlace/BreakBlocksPacket classes (unregistered) - delete, then merge.
- (2026-12-06) 1.16.5 port: 7.0.0 needs Java 8 back-conversion (~70 files); split into sequential syntax parts A/B then API/build part C, reusing idle workers since Handoffer counts 10 idle finished workers against the limit of 2 (cleanup refuses: branches merge into mc/*, not main).
- (2026-12-06) 1.16.5 recipes: reach_upgrade1/3 and omega bag use glass_pane/prismarine_crystals instead of spyglass/amethyst (1.17+ items), by port-f2.
- (2026-12-06) 7.0.0 released: release.ps1 on all 18 branches (green), pushed main + mc/*, 51 jars uploaded to CF (ids ..10091702). Plan DisplayName edited to 'Effortless Building Expanded' because scripts/lib/CurseForgeRelease.ps1 still defaults ModName to Remastered (fix in the script before the next release).
- (2026-12-06) Wiki: created Cloudflare Pages project effortlessbuilding-expanded (legacy Pages via --force; wrangler 4.171 delegates new projects to Workers) and deployed; old project effortlessbuilding serves the 301 redirect.
- (2026-12-06) Lead ran Gradle smoke/release runs itself after the user's 'i allow all'; worker sessions in auto mode stayed denied. 26.x Fabric needs JAVA_HOME = Gradle JDK 25.
- (2026-12-06) CF description: header centred via <p style="text-align:center"> (CF strips align=), BisectHosting banner moved to the end (user). Template description.template.md must get the same two changes.
- (2026-12-06) DONE (c2ea3717, wiki redeployed): real CurseForge slug is effortlessbuilding-expanded; site/build.py URLS['curseforge'] uses effortless-building-expanded (404). Fix, rebuild and redeploy the wiki (py site/build.py; npx wrangler pages deploy site/dist --project-name effortlessbuilding-expanded --branch main). Check other repo links with git grep effortless-building-expanded.
- 2026-12-06: HF2/HF3 on Fable 5.2 because the user asked for Fable to review wheel design and build modes. HF1 Sonnet (clear spec).
- 2026-12-06: Wheel default preset = Modern (user loves it); watermark stays removed; bottom label overlap fixed before merge.
- 2026-12-06: License stays LGPL-3.0-only. ARR only if Requios (and other contributors) give written permission; then remove remaining original code first.
- 2026-12-06: GitHub history before 6.0.0 removed on user request (each branch starts at a 6.0.0 baseline commit crediting Requios/LGPL); pre-6.0.0 tags and the 5.1.3 release deleted. Full backup: F:/Coding/EffortlessBuildingSophisticated-full-history-2026-12-06.bundle (local only).
- 2026-12-06: HF5 art on Fable 5.2 (user request). Workers limit, modes archived (merged into mc/1.21.1) to free the 2-worker limit.
- 2026-12-06: Art feedback: keep modifiers art + dark bag screens, old bag item textures; icons/widgets get 3-4 shaded variants (HF6, Fable, user request).
- 2026-12-06: Button icons default A (iso ink), mode icons default A (colour), user choices.
- 2026-12-06: Release version 7.1.0 (new features + fixes). User tests Fabric 1.21.1 in game before porting to the other 17 branches.
- 2026-12-06: Compressed block textures revert to old art (user). Spiral audit 'ok' was wrong: in-game gaps/floating blocks; HF8 on Fable.
- 2026-12-06: User asked to re-render all CF description images with the new art, then fix the CF description, then the wiki (HF13, HF14).
- 2026-12-07: Benchmark re-run on 7.1.0 vs original 4.2 for card 13 (user request), worker bench (Sonnet).
- 2026-12-07: 7.1.0 crashes on NeoForge/Forge when an old client config lacks new defineInList choice keys (immutable List.contains(null) NPE); fix in the config helpers on all mc/* (worker cfgfix, Sonnet), re-released as 7.1.0 (user: archive old CF files, re-upload).
- 2026-12-07: All 51 CurseForge 7.1.0 files archived (user request) before the fixed 7.1.0 re-upload; CF description replaced with the 7.1.0 template (saved).
- (2026-12-07) Every release run gets a lead screenshot sweep (outlier detection across all 51 loaders + log grep for missing models) before publishing; passing smoke checks alone missed broken wheel icons (1.16/1.17) and missing item models (1.21.4).
- 2026-12-07: NeoForge 1.20.4 client-bound payloads use Minecraft.player on the main thread, because the 20.4 PlayPayloadContext captures the player on the netty thread, so after a respawn the power level landed on the old player. This was a real bug; the earlier triage had called it flaky. The 1.20.4 neoforge jar was rebuilt and stays 7.1.0.
- 2026-12-07: The 1.21.4 forge smoke failure came from stale build/sourceSets assets (the old namespace); the release jars were clean, so only the build output was deleted.
- 2026-12-07: CF rejects a re-upload that is byte-identical to an existing file, even an archived one. In that case restore the archived file instead of uploading it again (done for 14 Fabric 7.1.0 jars).
- 2026-12-07: CF description Configuration file table (1201 px, cut off in the 836 px column) replaced live by the list version from release/curseforge-design/description.final.md; nothing else changed.
- 2026-12-07: CF gallery images unfeatured (no carousel above the description, logo on top, user request). Pitfall: the CF author editor turns the HTML header (title + Discord/Wiki buttons) into escaped markdown when it loads; after any editor save, restore the first 2 lines as raw HTML from description.template.md.
- 2026-12-12: mc/26.4 is cut from mc/26.3 and ships as 7.1.0. Sophisticated Backpacks/Core have no 26.4 build yet, so the NeoForge 26.4 jar is built without the Backpacks integration (same pattern as Forge 26.3); add it once SB releases for 26.4.
