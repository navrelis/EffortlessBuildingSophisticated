# Plan

## 5.1.0 (session 2026-10-19): reach re-sync after respawn + balanced survival breaking
Usage tally (work units, long=2 short=1): Opus 2 (A3) / Sonnet 19 (A1, A2, F1, F2, B1, B2 long, A5, B2a long, B2b long, G1 short, K2 short, K4 short, K5 short, K6n short) -> Opus ~10%.

| ID | Task | Model | Size/Diff | Depends | Status |
|----|------|-------|-----------|---------|--------|
| A1 | mc/1.21.1: re-send power level after respawn (CommonEvents.onPlayerRespawned) + test | Sonnet | short/easy | - | done |
| A2 | mc/1.21.1: pure BalanceCooldown logic (rolling window, cooldown formula, persistence helpers) + unit tests | Sonnet | short/easy | - | done (942d396) |
| A3 | mc/1.21.1: balanced breaking integration (configs, effective-state rule, durability x, exhaustion, hunger gate, cooldown enforce + persistence, S2C state, HUD, action bar, settings GUI toggle, lang, tests) | Opus | long/hard | A1, A2 | done (ab565a5, pushed) |
| A4 | Port A1-A3 to the 16 other branches (groups) | Sonnet x2 | long/medium | A3 | done (all 16 branches, pushed) |
| A5 | 5.1.0 release material (patch notes, CHANGELOG, CurseForge changelog, description, README/docs) | Sonnet | short/easy | A3 | done |
| A6 | Verify all branches (test-all-versions), bump 5.1.0, commit, push, CurseForge upload, tags | lead | long | A4, A5 | done (161 pass; CF ids 9254487-9254534; tags) |
| A7 | Graphify update (G1 Sonnet, incremental), report, final push | lead | short | A6 | done |

DoD A1: after death the client's power level equals the server's without relog; test proof; all loaders build.
DoD A2: formula, window expiry, clamp, persistence round-trip covered by unit tests; no Minecraft imports.
DoD A3: option off = 5.0.2 behaviour exactly; option on = durability x, exhaustion, hunger gate, cooldown escalation/expiry, persistence across relog; dedicated vs singleplayer rule; HUD + action bar; all loaders build, unit tests, GameTests, runSmokeServer green.

## 5.0.2 hotfix: NeoForge BlockDropsEvent crash with Apothic Enchanting (2026-10-02) - DONE
User report (crash log, sophisticatedbuilding-neoforge-1.21.1-5.0.1, NeoForge 21.1.250, Apothic Enchanting 1.6.2):
UnsupportedOperationException in BoonComponent when our survival break posts BlockDropsEvent with an immutable `List.of()`.
Affected: NeoForge builds on mc/1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2 (neoforge + neoforge-26.1), 26.2.
Not affected: Forge (no drops event on our path), NeoForge 1.20.4 (no BlockDropsEvent), Fabric.

| ID | Task | Model | Depends | Status |
|----|------|-------|---------|--------|
| H1 | mc/1.21.1: fire BlockDropsEvent with the real drops as a mutable ItemEntity list, hand out what survives the event (cancel = no items/XP), all loaders' helpers adapted, NeoForge server smoke regression check | Opus | - | done (782d717 on mc/1.21.1) |
| H2 | Port H1 to the other 7 branches (1.21.4 -> 26.2) | Sonnet x2 | H1 | done |
| H3 | Verify per branch (build, unit tests, GameTests, runSmokeServer), commit, push, CI | lead | H2 | done (all 8 pushed; CI check pending) |
| H4 | 5.0.2 release material (8 branch patch notes, CHANGELOG, CurseForge changelog), bump the 8 branches, CurseForge dry run, upload after user OK | lead/Sonnet | H3 | done (uploaded 9041129-9041156, tags pushed) |

DoD H1/H2: no UnsupportedOperationException when a listener adds to the drops; items added by listeners reach the player like normal drops; removed items are not given; canceled event gives no items and no XP; Fabric/Forge behaviour unchanged; build + unit tests + GameTests + runSmokeServer (incl. new check) green.


Status: open / in progress / in review / done. Chains: forward (1.21.1 -> 26.2) and backward (1.21.1 -> 1.16.x) can run in parallel once F1 is done.

| ID | Task | Model | Depends | Parallel | Status |
|----|------|-------|---------|----------|--------|
| R1 | Read-only map: Fabric vs NeoForge 1.21.1 diff, loader touchpoints, Create stack, common/ split proposal | Sonnet | - | R2, R3 | done |
| R2 | Download SB + Core jars per loader/MC into `upstream/`, manifest + fetch script | Sonnet | - | R1, R3 | done |
| R3 | Toolchain matrix per MC/loader + merge analysis + proof builds (scratchpad) | Opus | - | R1, R2 | done |
| F1 | Branch `mc/1.21.1`: restructure into `common/` + `fabric/` + `neoforge/`, tests green | Opus | R1, R3 | - | done |
| F2 | Forge 1.21.1 loader folder (no SB for Forge 1.21.1) | Opus | F1 | - | done |
| F3 | (merged into F1) vanilla preview renderer, Create stack dropped | Opus | - | - | done |
| F4 | 1.21.1 dependency updates, version 4.3.0, jar naming, `release/` folders | Sonnet | F1 | - | done |
| F5 | Per-branch CI (GitHub Actions) + build/export script into <loader>/release/ | Sonnet | F2, F4 | - | done |
| F6a | Hub `main`: README + matrix, docs (architecture, porting, releasing), worktree + build-all-versions scripts, upstream refresh script + weekly watch workflow, cleanup/local/ | Sonnet | F1 | with F2, P-B1 | done |
| F6b | Hub docs: CI + release sections after F5 | Sonnet | F5, F6a | - | open |
| P-B1 | Port mc/1.20.4 (fabric + neoforge; forge later) | Opus | F4 | with F2, F6a | done |
| P-F1 | Port mc/1.21.4 (fabric, neoforge SB, forge) | Opus | F2 | with P-B1, F5 | done |
| P* | Ports, one task per branch (see matrix below); forward chain and backward chain | Opus | F1, F2 | 2 chains | open |
| T1 | In-game smoke-test harness incl. Sophisticated Backpacks functional scenarios (sb.* checks), dev-only, runSmokeClient/runSmokeServer, result JSON + screenshots; mc/1.21.1 first, then every port | Opus | F5 | - | done |
| T2 | scripts/test-all-versions.ps1 on main: runs build/unit/GameTest/smoke per branch+loader, report | Sonnet | - | with ports | done |
| F7 | templates/branch on main (canonical CI/release/build-all, actions v5-era, ubuntu-24.04) + sync-branch-infra.ps1; applied to mc/1.20.4 + release jars | Sonnet | F5 | with T1, T2, P-F1 | done |
| B1 | Fix OmegaRandomizerBagScreen native BufferBuilder leak (1.21.1, 1.20.4, then ports) | Sonnet | - | 1.20.4 first | done |
| P-B1f | Forge 1.20.4 build | Opus | P-B1 | with H2 (own worktree) | done (42d4100); H4 harness in progress |
| B2 | P1 progressive breaking + P2 tool factor | see report 2026-12-06_1300_worker-breaking | I9 | Opus | long | ServerBlockPlacer, BalancedBreaking, BreakPacing, HUD | 4 | done: merged f89d4d10 into mc/1.21.1 (restTicks + 4/tick sound cap not implemented) |
| P-F2 | Port mc/1.21.5 (RenderPipeline rewrite, GameTest rework, B1 folded in) | Opus+Sonnet | P-F1 | with T1 | done (7a462c3, CI green) |
| B1b | Leak fix on 1.21.4 | Sonnet | - | with P-F2 | done |
| P-B2 | Port mc/1.20.1 (forge incl. NeoForge 1.20.1 compat, fabric SB port) | Opus | P-B1 | with P-F2 | done (cfa2acb, CI green) |
| H1 | Adopt smoke harness on 1.21.4 (+ the 2 T1 prod fixes) | Opus | T1 | with P-F2, P-B2 | done (13e138d) |
| B1c+CI-S | Leak fix on 1.21.1; CI template runs runSmokeServer; docs; stale-log fix | Sonnet | T1 | with H1 | done (main + mc/1.21.1 5d90c3b); sync other branches as each gets the harness |
| H* | Adopt the smoke harness: 1.20.4 done (H2, e7dd5ce), 1.21.5 (H3) in progress, then every port | Opus | H1 | - | in progress |
| Z  | Final: e2e check all branches, graphify refresh, report, push | lead | all | - | done (196 pass / 0 fail; graph g1) |

## Definition of done
- R1/R3: written report with paths/evidence; R3 proof builds actually run.
- R2: jars verified (size, zip, sha1), manifest + fetch script idempotent, only manifest/script/README/.gitignore tracked.
- F1: same behaviour as 4.2.1; Fabric 77 unit + 17/17 GameTests, NeoForge build green; no logic drift between loaders.
- Each port: all loader builds green, unit tests green, dedicated server starts (with SB where it exists), jar in `<loader>/release/`, CI file present, manual checklist entry.

## Branch matrix (SB = Sophisticated Backpacks integration available; others build without it)
| Branch | Covers MC | Forge | NeoForge | Fabric | Chain |
|---|---|---|---|---|---|
| mc/1.21.1 | 1.21, 1.21.1 | yes (F2) | SB | SB (port) | base |
| mc/1.21.4 | 1.21.4 | yes | SB | yes | fwd 1 |
| mc/1.21.5 | 1.21.5 | yes | SB | yes | fwd 2 |
| mc/1.21.8 | 1.21.8 | yes | SB | yes | fwd 3 (done 6c19f36) |
| mc/1.21.10 | 1.21.10 | yes | SB | yes | fwd 4 |
| mc/1.21.11 | 1.21.11 | yes | SB | yes | fwd 5 |
| mc/26.1.2 | 26.1-26.1.2 (NeoForge 26.1.2 only) | yes | SB | yes | fwd 6 |
| mc/26.2 | 26.2 | yes | SB | yes | fwd 7 |
| mc/1.20.4 | 1.20.4 | yes | SB | SB (port) | back 1 |
| mc/1.20.1 | 1.20.1 | SB (also NeoForge 1.20.1) | (Forge jar) | SB (port) | back 2 |
| mc/1.19.2 | 1.19-1.19.2 (split 1.19 if runtime test fails) | SB | - | SB (port) | back 3 |
| mc/1.18.2 | 1.18.2 | SB | - | yes (no SB port) | back 4 |
| mc/1.18.1 | 1.18, 1.18.1 | SB | - | yes (no SB port) | back 5 |
| mc/1.17.1 | 1.17.1 | SB | - | yes (no SB port) | back 6 |
| mc/1.16.5 | 1.16.4, 1.16.5 | SB | - | yes (no SB port) | back 7 |
| mc/1.16.3 | 1.16.3 | SB (no Tool Swapper) | - | yes (no SB port) | back 8 |
Toolchains per cell: scratchpad TOOLCHAINS.md (R3); copied into the hub porting guide in F6.


Session stopped early by the user on 2026-09-24; continue from handoff.md.
| V1 | 1.21.1 jars on MC 1.21 (Fabric, NeoForge yes; Forge no) | Opus | - | - | done (f0dbd72) |
| V2 | Forge 1.21 jar (forge-1.21/ on mc/1.21.1) | Opus | V1 | - | done (58ea037) |
| B4 | 1.20.1 Forge unit tests fail on CI only (SecurityException signed IForgePlayer) | Opus | - | - | done |
| B5 | fabric-api floor = tested version on every branch (was "*") | tbd | ports | - | done on finished branches; ports adopt it |
| T4 | test-all-versions: parallel headless instances, shared window lock, report merge | Opus | T2 | - | done |
| H5 | Harness: GUI screen checks (bags, settings GUI, SB settings tab) on every branch | Opus | H* | - | done (all 16 branches) |

## Status 2026-09-25 (session stopped by usage limit)
Done + pushed + CI green: mc/1.21.1 (+forge-1.21), 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2, 1.20.4,
1.20.1, 1.19.2 (+forge-1.19), 1.18.2, 1.18.1 (+forge-1.18), 1.17.1. Paused: mc/1.16.5, mc/1.16.3 (local commits),
H5 GUI checks on 13 branches (uncommitted). Open: final all-versions run, README matrix/CHANGELOG/PORTING, graphify,
report. See handoff.md.

## Session 2026-09-25 (continuation)
Running agents: pb7 (finish mc/1.16.5 incl. 1.16.4 verdict), pb8 (mc/1.16.3 phase A; phase B = merge final 1.16.5 on the lead's message),
h5b (1.21.4/1.21.5/1.21.8), h5c (1.21.10/1.21.11/26.1.2/26.2), h5d (1.20.4/1.20.1/1.19.2), h5e (1.18.2/1.18.1/1.17.1),
d1 (override-skip vs configuration cache on forge-1.21/forge-1.19; README matrix, CHANGELOG, PORTING on main).
Agents commit locally, the lead reviews and pushes. After that: final all-versions run (lead), report, graphify, memory.

## Status 2026-09-25 end
All 16 branches done, pushed, CI green; final all-versions run 196 pass / 0 fail. Open: user decision on original-code findings; load-only Fabric GameTest hangs. See handoff.md.

## Round 2 (2026-09-25, user: finish PlayerSettingsGui, fix bag titles, fix all bugs, all versions)
| ID | Task | Agent | Status |
|---|---|---|---|
| R2-GUI | 1.21.1 reference: PlayerSettingsGui = client config editor (radial + key), bag title fit, delete 6 dead widgets, harness checks, patch notes fixes section | h5b (resumed) in versions/1.21.1 | in progress |
| R2-PLAY | 1.21.1 reference: snow-merge undo refund, no charge for failed placements, Disable+QuickReplace single-block outline, dupe/loss audit | b6 (resumed) in local/wt/r2play-1.21.1 (branch wip/r2play-1.21.1) | in progress |
| d1e | Fabric GameTest hang under load: reproduce, thread dumps, root cause, fix | d1 (resumed) in versions/1.21.8, 1.18.2, 1.21.10 | in progress |
| h5d2 | NeoForge 1.20.1 client with the Forge 1.20.1 jar | h5d (resumed) in versions/1.20.1 | in progress |
| R2-PORT | port R2-GUI + R2-PLAY to the 15 other branches (h5b/h5c/h5d/h5e/pb7/pb8 groups) | resumed agents | open |
| R2-Z | full test-all-versions run, report, push | lead | open |
Agent budget: 9 of 10 spawned; round 2 uses resumed agents only.

## Status 2026-09-25 evening (session stopped by the user) - see handoff.md
5.0.0 released on CurseForge (48 jars). Round 3 (5.0.1 fixes) on all 17 branches, pushed; 1.19.2/1.20.1/1.20.4 only
build + unit tests verified. Open: finish verification, 5.0.1 release material, bump, upload (user OK), client runs
(user go), final run, report, graphify.

## Session 2026-09-26: release 5.0.1
| ID | Task | Model | Depends | Status |
|---|---|---|---|---|
| V3 | mc/1.19.2, 1.20.1, 1.20.4: runGametest, runServer (SB), runSmokeServer + NoSb, Fabric no-SB bytecode check (0 diffs) | lead (runs) | - | done (1.19.2 10 pass, 1.20.1 7, 1.20.4 9; 0 fail; bytecode 0 diffs) |
| M1 | bump-version.ps1 keeps an existing PATCH_NOTES_<new>.md (no rename; 5.0.0 notes stay), -WhatIf + detached-worktree test | Sonnet | - | done (5b477f6) |
| M2 | Release texts on main: CHANGELOG.md 5.0.1, release/curseforge-changelog-5.0.1.md, description section 13 "Known issues"; PATCH_NOTES_5.0.1.md on mc/1.21.1 (missing there) | Sonnet | - | done (cace3e5, mc/1.21.1 f788358) |
| M3 | check-fabric-no-sb-bytecode.ps1: Common Protection API on the classpath (uncommitted from last session) - proven by V3 | lead | V3 | done (bebf6ce; 0 diffs on 1.19.2/1.20.1/1.20.4) |
| B6 | Bump all 17 branches to 5.0.1, check 48 jars, commit per branch, push | lead (runs script) | V3, M1, M2 | done (17 branches, 48 jars 5.0.1, pushed) |
| C6 | CurseForge dry run, user OK, upload, tag v5.0.1 | lead | B6 | done (user OK; 48 files, ids 8974400-8974447; tags v5.0.1 + v5.0.1+<mc>) |
| K1 | Client smoke runs on every branch (only after "Clients erlaubt") | lead | B6 | blocked (user go) |
| Z6 | test-all-versions final, report, graphify, memory, push | lead | B6 | open |

## 5.1.0 client checks (2026-10-19, user: "a few" client tests, then upload if needed)
| ID | Task | Model | Size | Status |
|----|------|-------|------|--------|
| K2 | mc/1.21.1 client smoke: client.respawn_power_level, client.balanced_breaking, client.balanced_settings_toggle; runSmokeClient fabric/neoforge/forge | Sonnet | short | done: 29386a7 on mc/1.21.1 (fabric 27/27, neoforge 27/27, forge 19/19, forge-1.21 19/19) |
| K3 | runSmokeClient (existing checks) on 26.2, 1.20.1, 1.16.5 | lead | short | done: Fabric 3/3 pass; Forge harness crash; 1.16.5 packet bug found |
| K4 | mc/1.16.5: register CommonConfigSyncPacket (CLIENTBOUND) + verify | Sonnet/lead | short | done: forge-1.16.4 + forge + fabric runSmokeClient pass (no_mod_errors); 85d1399 |
| K5 | Smoke harness: SmokeWindowMixin that applies on Forge/NeoForge (1.16.5 forge, 1.21.1 forge/neoforge); other branches = follow-up | Sonnet | short | done on all branches (redirect for Mixin 0.8.4/0.8.5, unsafe=true for 0.8.7); every Forge/NeoForge client passes |
| K6 | 5.1.1 for mc/1.16.5 only: notes, bump, upload (-JarDir), tag | lead + Sonnet | short | done: bump, push, tags, CurseForge upload (ids 9255707-9255709, 173 log entries) |
| K7 | mc/1.19.4 Forge pack.mcmeta keys (Forge 45: forge:server_data_pack_format; data pack was TOO_NEW) | Sonnet/lead | short | done: fix 2bda9e7 (full test 7 pass/0 fail, client 16/16); user chose 5.1.2: release 6c35ea7 on mc/1.19.4, Forge jar only uploaded (CF file id 9256239), tags v5.1.2+1.19.4 / v5.1.2 |
| K9 | 5.1.2 on every jar: notes (Sonnet), bump 16 branches, doc repair (Sonnet), jar CRC compare, commit/push, dry run, upload 47, tags | lead + Sonnet | long | done: CF log 221 entries, tags v5.1.2+<mc> on 17 branches |
| K8 | report.md + incremental graph refresh + final push | lead/Sonnet | short | done: report.md, graph refresh (5253 nodes, b7a5b8e), status board pushed |

## 5.2.0 balance rework (2026-12-05, lead #1)
| ID | Task | Definition of done | Depends | Model | Size | Files | Wave | Status |
|----|------|--------------------|---------|-------|------|-------|------|--------|
| R1 | mc/1.21.1: block-weighted cooldown + hunger, tool/upgrade reductions, new defaults (on) | decisions 5.2.0 formula; unit tests + gametests green on fabric; all loaders build | - | Sonnet | long | `common/**` balance + config + tests, `fabric/src/gametest/**`, docs | 1 | done (458339d on mc/1.21.1; 4 loaders build) |
| R2 | Port R1 to the 16 other branches | each branch builds, unit tests (+ gametests where present) green | R1 | Sonnet x3 | long | per branch | 2 | done (all 17 branches merged) |
| R3 | 5.2.0 notes, bump 17 branches, push (no upload) | jars 5.2.0, pushed | R2 | lead + Sonnet | short | release docs | 3 | done (pushed, tags v5.2.0, CurseForge 48 files) |

## Credits + 26.3 (2026-12-05, lead #1)
| ID | Task | Definition of done | Depends | Model | Size | Files | Wave | Status |
|----|------|--------------------|---------|-------|------|-------|------|--------|
| C1 | Credits/license fix on main + 17 branches | no "Requioss"; LGPL-3.0-only everywhere | - | Sonnet | short | `README.md`, `LICENSE.txt`, `gradle/shared.properties` per branch | 1 | done (merged main + 17 branches) |
| P1 | mc/26.3 port (Fabric, NeoForge, Forge) | builds, unit tests, gametests green; 5.2.0 jars | - | Sonnet | long | new branch | 1 | done (mc/26.3 pushed, tag v5.2.0+26.3) |
| U1 | CurseForge 26.3 upload | after name decision | P1 | lead | short | - | 2 | blocked (user: name first) |
| A1 | Art concept: new logo + item textures (randomizer bags, building/reach upgrades, upgrade template, compressed blocks) | concept doc + preview sheet for user approval; no textures replaced yet | - | Opus (user asked) | short | `docs/art-concept/**` | 1 | in review (user picks) |
| W1 | Remove the text that pops up above the hotbar for some wheel modes (pyramid, mound), all branches | text gone, builds green | - | Sonnet | short | radial/HUD code per branch | 1 | done (merged 17 branches) |
| A2 | Fable art: 5 versions each of reach, building, compressed, logo | docs/art-fable preview for user pick | A1 | Fable (user asked) | short | `docs/art-fable/**` | 1 | proposed (card) |
| T1 | (replaced by N1-N6 below) | - | - | - | - | - | - | superseded |

## 6.0.0 rename + art (2026-12-05, lead #2)
| # | Task | Definition of done | Depends | Model | Size | Files | Wave | Status |
|---|------|--------------------|---------|-------|------|-------|------|--------|
| N1 | mc/1.21.1: rename to Effortless Building Remastered, id `effortlessbuildingremastered`, migration of old ids/data/configs | 4 loaders build; unit + game tests green; test proves old ids load; 5.2.0 world converts | - | Opus | long | mc/1.21.1 whole tree | 1 | done (49591de on mc/1.21.1; 4 builds, 51 gametests, server smoke 4 loaders incl. legacy_ids) |
| N2 | Final art set in `docs/art-final/` (picked 16x16 textures under mod names, logo v4 recoloured to v1 bg, icon 128 + 400) | files present, preview sheet | - | Sonnet | short | `docs/art-final/**` | 1 | done (0ed2759) |
| N3 | mc/1.21.1: install art-final textures + mod icon (fabric icon, mods.toml logoFile) | builds; icon visible in mod list | N1, N2 | Sonnet | short | assets textures, metadata | 2 | done (8bee062) |
| N4 | In-game check 1.21.1 (runSmokeClient + screenshots, 5.2.0 world) | smoke green, screenshots reviewed | N3 | lead | short | - | 3 | done (fabric client smoke 24 shots, 0 missing textures; reach/compressed not on screen -> manual checklist) |
| N5 | Port N1+N3 to 17 branches (4 Sonnet groups) | each branch builds + tests green | N4 | Sonnet x4 | long | per branch | 4 | done (all 17 merged + pushed) |
| N6 | 6.0.0 release: notes, bump, tags, CF upload all jars, CF page (title, logo, summary, description) in user's Chrome | all jars on CF, page updated | N5 | lead + Sonnet | long | release docs | 5 | done except CF description redesign (cf-design running): 51 jars on CF + GitHub releases, tags v6.0.0*, page name/logo/summary/gallery/header done, wiki live |
| N7 | CurseForge description as image cards (`release/curseforge-design/`) | 12 cards + template merged; description on CF updated with uploaded image URLs | N6 | Opus | long | `release/curseforge-design/*`, `release/curseforge-description.md` | 6 | done (cards 5fe8fdeb, description 9a235e02 saved on CF in Markdown mode) |
| N8 | Wiki website in card style for Cloudflare Pages `effortlessbuilding.pages.dev` | `py site/build.py` exits 0, 15 pages + 404, links ok, screenshots reviewed; deployed by lead | N7 | Sonnet | long | `site/*` | 6 | done (merged d48d8145, deployed to https://effortlessbuilding.pages.dev) |

## Comparison vs original (session 2026-12-06)
| # | Task | Definition of done | Depends | Model | Size | Files | Wave | Status |
|---|------|--------------------|---------|-------|------|-------|------|--------|
| V1 | Source comparison ours (mc/1.21.1) vs upstream effortless-building-multi | `docs/comparison/differences.md`: per area (modes, modifiers, survival, items, undo, network, perf code, config, loaders/versions, bugs fixed) what differs and who is better, each claim with file refs on both sides; list of in-game-checkable features | - | Sonnet | long | `docs/comparison/differences.md` | 1 | in progress |
| V2 | In-game benchmark both mods, 1.21.1 NeoForge + Fabric | `scripts/bench/` harness + `docs/comparison/benchmark.md`: MSPT/time for same build ops (place+break, sizes up to ~30k), network bytes/op, startup time, heap, jar size, repeated runs with median; raw data in `docs/comparison/data/` | - | Opus | long | `scripts/bench/**`, `docs/comparison/benchmark.md`, `docs/comparison/data/**` | 1 | done |
| V3 | In-game feature checklist from V1 list, both mods | checklist table in `docs/comparison/benchmark.md` with pass/fail per mod/loader | V1, V2 | Opus (bench) | short | `docs/comparison/benchmark.md` | 2 | done |
| V4 | Render "why Remastered is better" card | new card in `release/curseforge-design` (src + out png, 880 px), only verified wins, linked at top of description template | V1-V3 | Sonnet | short | `release/curseforge-design/**` | 3 | done: card 13 merged into main (upload of png needed) |
| V5 | Audit: bugs/perf/security all versions, secure compact build packet design, in-game server config, AE2 need | `docs/comparison/audit-core.md` with ranked findings (file:line), designs, recommendation | V1 | Fable | long | `docs/comparison/audit-core.md` | 2 | in progress |
| V6 | Audit: quality of every build mode, esp. Cone, Pyramid, Terrain Mound; renders before/after proposal | `docs/comparison/audit-modes.md` + images in `docs/comparison/modes/` | V1 | Fable | long | `docs/comparison/audit-modes.md`, `docs/comparison/modes/**` | 2 | in progress |

## 7.0.0 improvements (was planned as 6.1.0) (user chose all, plus new shapes; 2026-12-06)
Reference branch mc/1.21.1 first (workers cut from mc/1.21.1), then ported to the 17 other branches. Specs: docs/comparison/audit-core.md, audit-modes.md.
| # | Task | Definition of done | Depends | Model | Size | Files | Wave | Status |
|---|------|--------------------|---------|-------|------|-------|------|--------|
| I1 | Security + bag fixes: S1-S5, S7, B1-B4, B9, refusal feedback (8.2) + hostile-packet GameTests | each finding has a test or GameTest; all loaders build; tests green | V5 | Sonnet | long | systems/ServerBlockPlacer, utilities/BlockSet, ModifierLimits, BuildLimits, network/message/*Packet (place/break/modifier/undo/redo), bag item, lang | 1 | in progress |
| I2 | Terrain Mound rewrite + shape fixes (hollow shell, ellipsoid, cone tip, Slope Floor thickness) | unit tests per shape (symmetry, closed hollow, counts); renders match prototype | V6 | Sonnet | long | buildmode/buildmodes/*, shape tests | 1 | done (806ba04a) |
| I3 | Undo/redo (B5 redo clear, B6 BE data) + preview recompute on input change (P1) | tests for undo/redo; preview unchanged visually; all builds green | V5 | Sonnet | medium | systems/UndoRedo, BuildModeHistory, client preview classes | 1 | done (0c1104ec) |
| I4 | Design A: compact server-authoritative build packet + version handshake | ~50 B/op, mismatch -> resync, old clients rejected cleanly, GameTests | I1 | Opus | long | network, BuilderChain, ServerBlockPlacer | 2 | done: merged 29deba8b into mc/1.21.1 (47 B per 30k place; 97 GameTests, smoke F+N green). Manual check: modifier cap resync after MISMATCH (no GameTest); Forge smoke not run |
| I5 | Design B: /ebr config command + permission + sync, then server settings screen | command + screen on all loaders, tests | - | Sonnet | long | CommonEvents, config, new command/screen, CommonConfigSyncPacket, lang | 2 | open |
| I6 | New shapes (e.g. Dome, Arch, Torus) with icons | modes + options + icons + tests | I2 | Sonnet | medium | buildmode/*, icons, lang | 2 | in progress |
| I7 | P2 spread builds over ticks, P3, 8.1 per-dimension list, B7/B8 check | config, tests | I4 | Sonnet | medium | ServerBlockPlacer, config | 3 | open |
| I8 | Port I1-I7 to 17 branches, test-all-versions, bump 6.1.0, changelog | all branches green | I1-I7 | Sonnet x3 | long | versions/* | 4 | in progress: port-a 1.21.4+1.21.5, port-b 1.21.8+1.21.10, port-c 1.21.11+26.1.2, port-d 26.2+26.3, port-e 1.20.4+1.20.1, port-f 1.19.4+1.19.2, port-g 1.18.2+1.18.1; open: 1.17.1, 1.16.5, 1.16.3; I10 delta merged later |
| R1 | Rebrand art: logo/banner/title + all CF cards with "Effortless Building Expanded"; then "why Expanded is better" card (V4) | renders 880 px, preview checked | - | Sonnet | medium | `release/curseforge-design/**`, `release/curseforge-header/**`, `docs/art-final/**` | 2 | in progress |
| R2 | Rebrand text on main: README, docs, wiki, site (URLs, name), CF description/summary, changelog 6.1.0 draft | no "Remastered" except "formerly" lines; site builds; links ok | - | Sonnet | medium | `README.md`, `CHANGELOG.md`, `docs/**` (not comparison/art-final), `site/**`, `release/*.md`, `release/*.txt` | 2 | in progress |
| I9 | Mod id -> `effortlessbuildingexpanded` + migration from both old ids (registry aliases, assets/lang/data paths, player data keys, configs, keybind ids stay) | old worlds/configs/items load; GameTests for migration | I5 | Sonnet | long | whole mc/1.21.1 resources + ids | 3 | open |
| B1 | Balance review + proposal (progressive breaking, 60 s cap, presets) | `docs/balance/balance-7.0.md` | - | Fable | medium | `docs/balance/**` | 2 | in progress |
| B2 | P1 progressive breaking + P2 tool factor | see report 2026-12-06_1300_worker-breaking | I9 | Opus | long | ServerBlockPlacer, BalancedBreaking, BreakPacing, HUD | 4 | done: merged f89d4d10 into mc/1.21.1 (restTicks + 4/tick sound cap not implemented) |
| B3 | P3 levels, P4 reach recipes, P5 hunger 0.01 + durability 1.5, P6 presets, P7 replace on, P9 bags | config defaults + recipes + tests | I9 | Sonnet | medium | CommonConfig, ServerConfig (presets), recipes, bag items | 4 | done (merged into mc/1.21.1) |
| I10 | Creative cap way up (user): default ~100k blocks (range up to 1M), creative per-axis + server hard cap raised, placement spread over ticks (audit P2), preview beyond 4096 as outline, undo memory bounded; measured MSPT/heap before release | no tick over ~50 ms for a 100k creative fill; GameTests | I4 | Opus (with I4) | long | ServerBlockPlacer, CommonConfig, ServerConfig, preview | 5 | done: merged 718928f7 into mc/1.21.1 (100k place max tick 48-69 ms in gametest) |
| I11 | Break preview x-ray outline (user): outline of blocks to be broken renders THROUGH blocks (no depth test, faint fill/edges) so the player sees the full size/depth; place preview unchanged unless same helper; files `render/BuildRenderTypes`, `PreviewRenderHelper`, `BlockPreviews`; works with progressive breaking job | visible through terrain in dev client screenshot; all loaders build | - | Sonnet | short | `common/.../render/**` | 4 | done: merged 53fd34b8 into mc/1.21.1 (screenshot checked) |

### I4 steps
1. `BuildParams` (mode, options, anchors, facing, face, hit, replace mode) passed through all build modes and modifiers; client fills it from its state; no protocol change; unit test per mode: same positions as before. Commit.
2. Bags: pick = f(seed, pos, contents, weights); server recomputes from its own stack. Commit.
3. `BuildRequest` C2S (~50 B) + `BuildResult` S2C, server steps per audit-core.md §5 (reach, limits during generation, count+hash, MISMATCH), old packet ids removed. Commit.
4. Version handshake (Forge PROTOCOL_VERSION, NeoForge versioned, Fabric Hello), GameTests round trip + mismatch. build-all, test, runGametest, smoke Fabric+NeoForge. Commit.

### I8 port state (2026-12-06 ~17:00, lead #4)
| Branch | State | Next |
|---|---|---|
| 1.21.4 | DONE: merged 14b9cd28 into mc/1.21.4 (98 GameTests, smoke F/N/Forge) | - |
| 1.21.5 | DONE: f04d8e26 merged (fccfebe9); NeoForge/Forge smoke not run (worker denied Gradle) | smoke in R2-Z |
| 1.21.8 | DONE: 7e2b8dc7 + follow-up 362fd31e merged (41b34c35) | - |
| 1.21.10 | DONE: 27736771 merged into mc/1.21.10 (file list = 1.21.8) | - |
| 1.21.11 | DONE: merged into mc/1.21.11 (290 unit, GameTests, smoke F/N) | - |
| 26.1.2 | DONE: acadc52e merged; smoke F 9/9 + N 18/18 run by lead (Fabric needs JDK 25: JAVA_HOME=~/.gradle/jdks/eclipse_adoptium-25-amd64-windows.2) | - |
| 26.2 | DONE: merged ec1f9f15 into mc/26.2 (99 GameTests, smoke F/N) | - |
| 26.3 | DONE: b696e44b merged (fb51abfb), I10 + perf restore | - |
| 1.20.4 | DONE: merged 9f34a2ee | - |
| 1.20.1 | DONE: e4d59fac merged (965231d1), dead packets removed | - |
| 1.19.4 | DONE: merged db2d8e9b into mc/1.19.4 (290 unit, 98 GameTests, smoke F/Forge) | - |
| 1.19.2 | DONE: a305bfb0 merged (port-f2 reused; 98 GameTests, smoke F/Forge/Forge-1.19) | - |
| 1.18.2, 1.18.1 | DONE: ae2a2ce9 / 79f8208f merged (perf restore; 98 GameTests, smoke F/Forge/forge-1.18) | - |
| 1.17.1 | DONE: 8d32390e merged (perf restore, smoke F/Forge at 950a8cae) | - |
| 1.16.5 | DONE: 533c2730 merged (Java 8 back-conversion; build-all, 102 server tests, smoke F/Forge/Forge-1.16.4) | - |
| 1.16.3 | DONE: 17140ad0 merged (build-all, 102 server tests, smoke F/Forge) | - |

## 7.0.1 hotfix (2026-12-06, reference mc/1.21.1, then all branches)

| # | Task | Definition of done | Depends | Model | Size | Files | Wave | Status |
|---|------|--------------------|---------|-------|------|-------|------|--------|
| HF1 | Block limit: migration root cause + clickable [Raise limit] for ops | old 10000 migrated once, tests, SUGGEST_COMMAND works | - | Sonnet | M | `ConfigMigration.java`, `ServerConfig.java`, `ServerBlockPlacer.java` (validateBlockSet), `en_us.json` (message keys) | 1 | done (17d55424 on mc/1.21.1, in-game untested) |
| HF2 | Radial wheel: modern default, per-part styles (4-5 each) + presets, better icons | findings, options in config GUI, screenshots of presets | - | Fable | L | `gui/buildmode/*`, `ClientConfig.java`, gui textures, `en_us.json` (gui keys) | 1 | done (31d31cea on mc/1.21.1, Modern A default) |
| HF3 | Audit every build mode: preview + placement correctness | mode table ok/fixed/open, tests per mode | - | Fable | L | `buildmode/*`, `render/BlockPreviews.java` | 1 | done (973a01c4 on mc/1.21.1, 5 fixes, in-game untested) |
| HF4 | Port 7.1.0 (mc/1.21.1 671d2acd..e976b385) to 17 branches: split into HF4F/HF4B | see rows | HF1-10 | Sonnet | L | per branch | 4 | done (17 branches merged, all loaders green) |
| HF4F | Forward chain: 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2, 26.3 (branch port71/<v> per mc/<v>) | lead build per loader green, unit tests green, PATCH_NOTES_7.1.0.md | HF4 | Sonnet (fwd) | L | all files of the 7.1.0 diff on each branch | 4 | 1.21.4, 1.21.5, 1.21.8 merged; done (all 8 merged) |
| HF4B | Backward chain: 1.20.4, 1.20.1, 1.19.4, 1.19.2, 1.18.2, 1.18.1, 1.17.1, 1.16.5, 1.16.3 | same; no SB tab removal at 1.18.2 and below | HF4 | Sonnet (back) | L | same | 4 | done (all 9 merged) |
| HF11 | 7.1.0 CHANGELOG.md section on main + changelog/PATCH_NOTES_7.1.0.md on mc/1.21.1 | facts match the HF rows | HF1-10 | Sonnet | S | `CHANGELOG.md`, `changelog/PATCH_NOTES_7.1.0.md` | 4 | done (main 7f7a48a5, mc/1.21.1 c8999998) |
| HF12 | Bump 7.1.0 all branches, release.ps1, push, tags, GitHub releases, CF upload (dry run first) | 18 branches released, CF ids logged | HF4F, HF4B, HF11 | lead | M | jars, gradle.properties | 5 | jars released+pushed, CF uploaded (..10100859); GitHub releases open |
| HF5 | New art everywhere (GUI icons, modifier/bag screens, items) matching Modern wheel | style guide, all textures redrawn, smoke green, old-vs-new contact sheet | HF2 | Fable | L | `textures/gui/*` (not wheel_icons), `textures/item/*` | 2 | done (9cad9835 on mc/1.21.1) |
| HF6 | Icons/widgets: 3-4 shaded design variants (side/option buttons, fill row, widgets), user picks | variants selectable, 2 passes each, contact sheet | HF5 | Fable | L | `gui/icons.png`, `gui/widgets.png` | 2 | done (e5c11cf7, default A) |
| HF7 | Wheel mode icons: 3-4 shaded variants matching button variant A | selectable, 2 passes each, contact sheet | HF6 | Fable | M | `gui/wheel_icons.png` (+ variants), RadialMenu icon lookup | 2 | done (6fce0fc4 incl. spiral redraw) |
| HF8 | Spiral Staircase build shape: gaps, detached treads, floating blocks (user in-game) | root cause, property tests, smoke shots | - | Fable | M | `SpiralStaircase.java`, shape tests | 3 | done (e976b385, in-game untested) |
| HF9 | Compressed blocks back to old art; bag item art candidates previewed for user | revert committed, preview-bags.png | - | Fable | S | `item/compressed_*.png`, `item/*randomizerbag.png` | 3 | done (17137e81, Modern v1 bags) |
| HF10 | Remove Building Upgrade settings tab from Sophisticated Backpacks GUI (user: looks faulty, backpack toggles the upgrade) | tab + registration + lang + smoke refs gone, builds green | HF9 | Fable (bagart, queued) | S | `BuildingUpgradeSettingsTab.java` (fabric, neoforge), integration registration | 3 | done (17137e81) |
| HF13 | CurseForge cards re-rendered with 7.1.0 art + new screenshots, description template 7.1.0 | out/*.png show new art, user uploads, lead fixes CF description | HF4 | Sonnet (cards) | M | `release/curseforge-design/**`, `docs/art-final/item/*`, `release/curseforge-images-7.1.0/*` | 6 | done (caa43f53), user uploads images |
| HF14 | Wiki updated to 7.1.0 (wheel, config, SB tab, images) and redeployed | build.py link check green, lead deploys | HF4 | Sonnet (wiki) | M | `site/**` | 6 | done (2b1cfd2c, deployed) |
| HF15 | Config-upgrade crash fix (null-safe defineChoice) on all mc/* | repro crash gone on 1.21.1 NeoForge, all branches build green | - | Sonnet (cfgfix) | M | `*ConfigHelper.java` | 7 | done (fix711/* merged into mc/*, unit test red/green) |
| HF16 | Re-release 7.1.0 with fix: release.ps1, push, archive old CF files, CF re-upload, GitHub releases v7.1.0+<mc> | jars on CF + GitHub | HF15 | lead + worker | M | jars, gradle.properties, changelogs | 8 | done 2026-12-07: pushed, 51 CF files live (37 new ids 10111781-10111865 + 14 byte-identical Fabric jars restored from archive after CF rejected the duplicates), GitHub releases v7.1.0+<mc> x18 |
| HF17 | Benchmark 7.1 vs 4.2, card 13 + benchmark.md | summary.md from a clean run, card rebuilt, user re-uploads | - | Sonnet (bench) | S | `docs/comparison/**`, `release/curseforge-design/**` | 7 | done 2026-12-07: normal + extreme suites merged, card 13 live (attachments/2352/609) |
| HF18 | CF description page from template with image URLs | live page matches template | HF13 | lead (Chrome) | S | - | 7 | done 2026-12-07 (card 13 URL swap after re-upload) |
| HF19 | Smoke harness fixes from triage: drop removed SB log check, wipe stale run/world, retry-once flakes, 1.20.1 GuiScenarios cast, old-forge SB switch scenario, 1.19.2 sb_* wrappers | offline tests + affected stages pass; mc/* main sources unchanged | HF15 | Sonnet (cfgfix) | M | `scripts/test-all-versions*.ps1`, smoke test sources on smokefix/<mc> | 8 | done 2026-12-07 (merged) |
| HF20 | Fabric GameTest isolation (BuildRequestGameTest shared placer, ServerConfigEdit preset) on 1.20.1/1.21.4/1.21.5/26.2 | gametest 2x green each; test files only | HF15 | Sonnet (bench) | M | `src/gametest/**` on gtfix/<mc> | 8 | done 2026-12-07 (merged) |
| HF22 | Wheel draws no mode icons on 1.16.3, 1.16.5 (+1.16.4), 1.17.1 fabric+forge (user report, lead screenshot sweep): fix, rebuild 7.1.0 jars on affected branches | icons visible in smoke screenshots on every loader | HF15 | Sonnet (bench) | M | wheel render code on wheelfix/<mc> | 8 | done 2026-12-07 (merged, screenshots checked) |
| HF23 | 1.21.4 all loaders: mod item models missing (missing-texture items): fix, rebuild 7.1.0 jars | no Missing model lines, items visible | HF15 | Sonnet (bench) | S | resources on itemfix/1.21.4 | 8 | done 2026-12-07 (merged, screenshots checked) |
| HF21 | Full smoke rerun with fixed harness, then HF16 publish | report all pass/warn | HF19, HF20, HF22, HF23 | lead | S | - | 9 | done 2026-12-07 (710b + reruns 710c/710d green, screenshot sweep ok) |

## 26.4 port (2026-12-12, lead #13)
| # | Task | Definition of done | Depends | Model | Size | Files | Wave | Status |
|---|---|---|---|---|---|---|---|---|
| Q1 | mc/26.4 versions, metadata, first half of the common port | committed, reviewed with Q1b | - | Sonnet | long | `versions/26.4/**` | 1 | stopped at context limit (54cc75af, does not compile) |
| Q1b | `common/` + `fabric/` on 26.4 | Fabric builds, unit tests, gametests, server + client smoke green | Q1 | Sonnet | long | `common/**`, `fabric/**` | 2 | open |
| Q1c | `neoforge/` without Backpacks, then `forge/` | both build, tests and smoke green, 3 jars in release/ | Q1b | Sonnet | long | `neoforge/**`, `forge/**`, `*/release/` | 3 | NeoForge done, merged (b75410ff); Forge merged (8556eaf4); lead test run 10 pass, 0 fail |
| Q2 | Hub support for 26.4 | scripts know 26.4, offline tests green, docs/site matrix list it | - | Sonnet | short | `scripts/lib/CurseForgeRelease.ps1`, `README.md`, `docs/PORTING.md`, `CHANGELOG.md`, `site/build.py`, `release/` | 1 | done, PORTING notes merged |
| Q3 | Screenshot check, CurseForge upload, push | 3 files live | Q1, Q2 | lead | short | - | 4 | done: CF ids 10247146 (Fabric), 10247147 (Forge), 10247149 (NeoForge) |

## 7.1.1: issue 8 (2026-12-19, lead #16)
| # | Task | Definition of done | Depends | Model | Size | Files | Wave | Status |
|---|---|---|---|---|---|---|---|---|
| P1 | Connect panes/bars/fences/walls in batch place, break and preview on mc/1.21.1 | gametest + unit tests green, reviewed | - | Sonnet (pane-fix) | M | `common/**`, `fabric/src/gametest/**` | 1 | done (2026-12-20) |
| P2 | Port P1 to the other 18 mc/* branches | all loaders build, tests green | P1 | Sonnet | long | `versions/**` | 2 | done (2026-12-20) |
| P3 | Version 7.1.1, jars, changelogs, smoke run, screenshot sweep | 51+ jars, run green | P2 | Sonnet + lead | long | `*/release/`, `release/`, `CHANGELOG.md` | 3 | done (2026-12-20) |
| P4 | Push, CurseForge upload, GitHub releases | files live | P3 | lead | M | - | 4 | done (2026-12-20) |

## 7.1.2: Minecraft 26.4.1 (2026-12-26, lead #18)
| # | Task | Definition of done | Depends | Model | Size | Files | Wave | Status |
|---|---|---|---|---|---|---|---|---|
| R1 | Port mc/26.4.1 (3 loaders), hub support, changelog | 3 jars 7.1.2, full test script green | - | Sonnet (port-2641) | long | `versions/26.4.1/**`, `scripts/**`, `README.md`, `CHANGELOG.md`, `docs/**`, `site/**`, `release/*.md` | 1 | in progress |
| R2 | Bump 19 branches to 7.1.2, build jars | only 7.1.2 jars, committed | - | Sonnet (bump-712) | long | `versions/**` except 26.4.1 | 1 | in progress |
| R3 | Test run, push, CurseForge upload, GitHub releases | files live | R1, R2 | lead | M | - | 2 | open |

State 2026-12-26: R2 done (19 mc/* committed, 54 jars 7.1.2 verified; 1.19.2/1.20.1/1.20.4 worktrees show one uncommitted entry each, check). R1: mc/26.4.1 f1c89704 green, hub 31b46568 on claude/cool-austin-e7f580; port-2641 now enabling NeoForge Backpacks.
R3 left: review+merge hub into main, push main + mc/*, `scripts/curseforge-upload.ps1 -ExpectVersion 7.1.2` (dry run, then -Upload), GitHub releases v7.1.2+<mc> x20, site/CF description only if wanted, cleanup workers.
R1-R3 done 2026-12-26: 57 files on CurseForge (ids ..10630213), 20 GitHub releases v7.1.2+<mc>, main and mc/* pushed. Not done: site deploy, live CurseForge description/images.
2026-12-26: site deployed and CF description live for 26.4.1. New card URLs: 2502/656 (01-hero), 2502/657 (11-versions), 2502/658 (13-why). description.final.md still has the 2385/938-940 URLs and '7.1.0.jar' (live says 7.1.2): update with the next hub change.
CF editor load breaks the raw HTML header: restore description.final.md lines 1-2 before Save, then screenshot the public page.
