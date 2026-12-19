# Requirements

## Session 2026-10-19: 5.1.0 (reach-upgrade fix + balanced survival breaking)
- Reach upgrades must stay after consumption. Finding: server saves them (relog/death/dimension OK), but the client is
  not re-synced after death -> client acts as level 0 until relog. Fix on all branches.
- New option "balanced survival breaking", off by default.
  - Dedicated server: the server config decides for all players. Singleplayer: the client setting decides (server config also counts).
  - Covers survival build-mode breaking + survival replace mining; one-block operations count like vanilla; creative never affected; placing not affected.
  - Tool durability x5 per block (server config); stopBeforeToolBreaks keeps working.
  - Hunger: 0.075 exhaustion per block (user value); refused when food level <= 6.
  - Cooldown: base 15 s; uses in the last 30 real-time minutes; first 10 keep 15 s, +5 s per extra use, max 120 s; old uses expire. Server config.
  - One operation = one use (not weighted by block count).
  - Cooldown survives relog and offline time (stored with the player, real-time clock).
  - Feedback: action bar on refusal (cooldown seconds / too hungry) + HUD cooldown next to the break countdown.
- All 17 branches, version 5.1.0, push to GitHub (mc/* branches + main), upload to CurseForge (user approved upfront).
- Lead decides all other details. No new dependencies.

# Requirements (session 2026-09-24, multi-version)

## Goal
Sophisticated Building (only mod, only repo: navrelis/EffortlessBuildingSophisticated, public) for every Minecraft
version that has a Sophisticated Backpacks (SB) release, on Forge, NeoForge and Fabric wherever that loader exists
for the version. Backpacks integration only where SB exists for that loader+version; elsewhere the mod works without it.

## User answers
- Scope: every MC version with an SB release (release files, no alpha/beta). "Do whatever is needed, merge whatever you need"
  -> one jar may cover several MC versions (declared range) when verified compatible.
- Everything else: lead's defaults accepted, lead decides:
  - `main` = hub (README + support matrix, porting guide, shared scripts, CI templates, .knowledge, docs, upstream manifest).
  - One branch per MC version `mc/<version>` with `common/` + one folder per loader (`forge/`, `neoforge/`, `fabric/`),
    each loader folder holds its Gradle project and `release/` with the latest built jar
    `sophisticatedbuilding-<loader>-<mc>-<ver>.jar` (jars committed there only).
  - Local: root = main checkout, version branches as git worktrees under `versions/<mc>/` (ignored on main).
  - Upstream SB + Sophisticated Core jars: latest release per loader/version in `upstream/`, git-ignored (third-party,
    public repo), reproducible via committed manifest + fetch script. Builds resolve deps from Maven (CurseMaven/Modrinth).
  - Mod version 4.3.0 everywhere; update 1.21.1 deps to latest; no new gameplay features beyond porting; fix found bugs.
  - CI: GitHub Actions per version branch (build all loaders + unit tests; GameTests where available).
  - Every port: builds, unit tests green, dedicated server starts with SB (where it exists). In-game checks -> manual checklist.
  - Cleanup: remove empty `net/`, `temp-fabric-src/`, `.scratch_javap/`; old `Fabric-0.19.2-1.21.11/` only as reference,
    then removed; `DevInstance_*` -> ignored `local/`; patch notes into version branches, overall changelog on main.
  - Push: new `mc/*` branches directly; main converted to hub after `mc/1.21.1` is verified.

## Constraints
- Existing 1.21.1 code (4.2.1) is the source of truth: 77 Fabric unit tests + 17 GameTests must stay green.
- Sophisticated integration stays optional and guarded (Exception | LinkageError).
- No secrets, no third-party jars in git. Never force-push.
- Commit trailer: `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.
- Never stage graphify-out/ in feature commits; refresh the graph at the end (incremental recipe, never plain `graphify update .`).

## User addition (2026-09-24, during the ports)
- "When finished, run a test script for all versions that checks everything works." -> automated all-versions test
  script on main (build, unit tests, GameTests, server + client in-game smoke scenarios per loader), run at the end
  over every branch; results in the final report. User observed a "very buggy" Forge window during the work
  (details not given; our agents' smoke-test clients run automated check hooks and unfinished ports).
- User addition: the tests must also prove the mod works WITH Sophisticated Backpacks (not only build/start):
  in-world checks where SB exists - Building Upgrade supplies blocks, disabled upgrade ignored, tier cap, HUD count
  sync, Tool Swapper tools for survival breaking, worn backpack (Curios/Trinkets/Accessories where present).
- User (2026-09-24): every test client must start MUTED and on the SECOND monitor (secondary = DISPLAY1 left of the primary). -> scripts/lib/GameWindow.ps1 + move-game-window.ps1 (T2), built into the smoke harness (T1); add to PORT_BRIEF.

## User addition (2026-09-25, round 2)
- Scope widened: every MC version with ANY Sophisticated Backpacks file (release, beta or alpha) gets our mod on Fabric,
  NeoForge and Forge wherever the loader exists - also on beta loader builds (NeoForge 26.1 / 26.1.1). CurseForge list
  (2026-09-25): Forge 1.16.3-1.20.1, NeoForge 1.20.1-26.2 (incl. 26.1, 26.1.1), Fabric port 1.19.2, 1.19.4 (beta only),
  1.20.1, 1.20.4, 1.21.1. New: mc/1.19.4 (Fabric with SB beta, Forge 45 without SB); NeoForge jar for 26.1/26.1.1.
- Always test with Sophisticated Backpacks + Building Upgrade where SB exists; test fast; fix bugs when encountered.

## Session 2026-12-05: 5.2.0 gentler, block-based balance (Discord: "cooldown is fixed")
- Balanced breaking ON by default (server + singleplayer client). Rewarding QoL tool, player-friendly, not annoying.
- Cooldown scales with the blocks of the operation: about 90 s for 2048 normal blocks (cap 90 s), scaled down linearly; 10 blocks only a couple of seconds.
- Harder blocks cost more (cooldown + hunger). Hunger for 2048 blocks: soft/stone about half the bar, hard blocks at most a full bar.
- Better tools lower the cost only a little. Building Upgrade lowers the cooldown 5% per tier, 25% at tier 5.
- No XP cost. Keep the existing block cap (maxBlocksPlacedAtOnce). No lag: no extra block scan.
- All 17 branches as 5.2.0, push to GitHub; CurseForge upload approved by the user (2026-12-05, "dont forget to upload to github and curseforge").

## Session 2026-12-05 (later): credits, 26.3, name
- Fix credits/license: author "Requios" (not "Requioss"), one license wording everywhere.
- New branch mc/26.3 for Fabric, NeoForge, Forge (5.2.0).
- No CurseForge upload until the user decided the mod's name (user asked for a naming recommendation).
- Art feedback (2026-12-05): compressed blocks approved; logo = variant A (named + nameless), iterate more detail;
  building upgrades keep the original base plate, only a better centre block; randomizer bags redo without dice/top;
  reach upgrades new design.
- Art round 3 (user, directly with art-concept): building upgrades (round 2 stone-brick centre), compressed blocks, bag design A approved; logo A redrawn (64px grid, rounded cursor) - pending; reach upgrades: pick A (plate+block+arrow) or B (blueprint).
- Art round 5 (user): logo A nameless, no cursor = final; reach upgrades without plate, pick E/F/G (72679cc).
- Art (user via art-concept, 2026-12-05): reach E/F/G rejected. User wants a FRESH worker on Fable 5.2 (claude-fable-5-2): 5 versions each of reach upgrades, building upgrades (original plate, centre only), compressed blocks, logo (nameless, no cursor). Proposed as card art-fable. art-concept stopped.

## Art picks + release (user, 2026-12-05, final)
- Reach upgrades: art-fable v2 (divider). Compressed blocks: art-fable v1 (2x2). Building upgrades: art-fable v1 (original plate, grass centre).
  Randomizer bags: art-concept design A (`docs/art-concept/items/*randomizerbag_A.png`). Logo: art-fable v4 (gate) design with v1's background.
- Put the new textures into the mod on ALL 18 branches (mc/1.16.3 .. mc/26.3), check them in-game (client smoke/screenshots), then release
  (new patch version, e.g. 5.2.1) and publish ALL new versions to CurseForge (incl. 26.3). User approved the upload.
- Browser: use the user's own Chrome (Claude in Chrome, mcp__claude-in-chrome__*), NOT the built-in browser, for CurseForge web work
  (project logo, description). "Update everything regarding that."
- Name: unchanged for now (see naming.md); no rename asked.

## Rename + art release (user, 2026-12-05, latest decision; replaces "Name: unchanged" above)
- Mod becomes **Effortless Building Remastered**; the mod id changes too (new id `effortlessbuildingremastered`).
- Old worlds keep working: old `sophisticatedbuilding:*` items/blocks convert to the new ids per loader; old saved player data
  (balance cooldown, reach/power level), old config files and keybinds carry over.
- Picked textures + new logo/icon go in on all 18 branches together with the rename; in-game check; one release (6.0.0);
  all jars to CurseForge (approved); CurseForge title/logo/summary/description updated in the user's Chrome.

## Session 2026-12-06: comparison vs original Effortless Building
- Compare our source (mc/1.21.1) with upstream Requios/effortless-building-multi: what is better, what differs.
- Measure in-game on 1.21.1 NeoForge AND Fabric, both mods: large-build speed/lag (MSPT), network bytes per operation,
  startup time/memory/jar size, feature checklist verified in-game.
- Render a new "why Remastered is better" card for the top of the CF description; repo only, user uploads.
- Card shows only real (verified/measured) wins; losses are reported to the user, not shown.
- (2026-12-06) User: CurseForge images/description update and wiki deploy wait until 7.0.0 is released; then lead updates CF in the user's browser after the user uploads the renders (release/curseforge-design/out, release/curseforge-header).
- (2026-12-06) User: "i allow all just finisht the job and upload it": finish all 18 ports, then push main + mc/* to GitHub and upload all 7.0.0 jars to CurseForge (approved). CF description/images and wiki deploy stay as in the line above.
- (2026-12-06) User: rename command /ebr to /ebe (mod is Effortless Building Expanded); /ebr was never released, so no alias. Then update CurseForge and deploy the wiki.
- 2026-12-06: Too-many-blocks message gets a SUGGEST_COMMAND [Raise limit] for ops (user choice); wheel styles per part plus presets (user choice). Hotfix collects all user-reported problems before upload.
- (2026-12-07) User: ship the config-upgrade crash fix as 7.1.0 again: archive the 51 uploaded 7.1.0 files on CurseForge, rebuild 7.1.0 jars with the fix, re-upload as 7.1.0; GitHub releases v7.1.0+<mc> with the fixed jars. User accepted the Minecraft EULA for the local bench servers. CF description via Claude in Chrome.
- 2026-12-07: user chose to fix the smoke harness and rerun green before publishing 7.1.0 (triage: 46 fails = harness/flaky/test isolation, none release-blocking; crash fix verified in real client).
- 2026-12-07: Benchmark is reported as two tests: a normal test (floor 1k, cube 8k) and an extreme test (cube 30k, cube ~100k).
- 2026-12-07: Card 13 shows fair FPS numbers (ours with maxBlockPreviews raised so both mods draw every preview block; bench data in local/bench-data-fairpreview). All curseforge-design cards are re-rendered at 2x, with pixel-font sizes on whole multiples and no smoothing (feedback: text looked blurry/upscaled).

## Session 2026-12-12: port to 26.4
- Port the mod to 26.4 for NeoForge, Forge and Fabric (all three loaders have 26.4 builds), quick test, upload to CurseForge (requested by the user in the task).

## 2026-12-19: issue 8 (batch-placed panes do not connect), release 7.1.1
- User approved: fix on all 19 versions, all always carry the same mod version and fix; release as 7.1.1 (CurseForge upload + GitHub releases, push).
- Not approved: posting on / closing the GitHub issue (offer a draft).
