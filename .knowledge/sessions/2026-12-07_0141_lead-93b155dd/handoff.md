# Handoff: EffortlessBuildingRemastered lead #8: 7.1.0 release wrap-up

Written 2026-12-07T00:41:19.060Z | branch claude/funny-curran-28d6cf | last commit 82758fbf bench: delete stale mod configs before every server and client start | context 166,882 tokens

## Facts (written by Handoffer, do not edit)

**Git status**

clean

**Last commits**

```
82758fbf bench: delete stale mod configs before every server and client start
e2463a67 bench: drive 7.1.0 (jar names, no limit patching, 97k cube and 30k undo scenarios, blocks changed column)
27712b9f chore(knowledge): 7.1.0 ports merged, release jars, cards, wiki
2b1cfd2c Merge wiki 7.1.0: wheel, config, backpacks, what's new, new screenshots
c71a878a docs(wiki): use 7.1.0 screenshots
```

**Diff stat**

no changes

**Team**

| name | stage | tokens | branch | progress |
|------|-------|--------|--------|----------|
| art | idle | 204,961 | - | 2/2 |
| icons2 | retired | 283,078 | - | 1/4, about 5 calls left |
| spiral | idle | 134,128 | - | 7/7 |
| wiki | idle | 150,278 | - | 3/3 |
| bagart | idle | 172,484 | - | 3/3 |
| cfgfix | idle | 103,082 | - | - |
| port-7-1-0-forward-compi | idle | 164,997 | - | - |
| limit | idle | 113,439 | - | 5/5 |
| cards | idle | 226,860 | - | 3/5 |
| bench | idle | 144,268 | - | 1/3 |
| modes | idle | 232,294 | - | 5/5 |
| wheel | idle | 263,222 | - | 5/5 |
| port-7-1-0-backward-fixe | idle | 283,387 | - | 3/3 |
| fwd | idle | 298,272 | - | 8/8 |
| back | idle | 288,767 | - | 8/9, about 12 calls left |

**Open plan rows**

| F6b | Hub docs: CI + release sections after F5 | Sonnet | F5, F6a | - | open |
| P* | Ports, one task per branch (see matrix below); forward chain and backward chain | Opus | F1, F2 | 2 chains | open |
| H* | Adopt the smoke harness: 1.20.4 done (H2, e7dd5ce), 1.21.5 (H3) in progress, then every port | Opus | H1 | - | in progress |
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
| R2-GUI | 1.21.1 reference: PlayerSettingsGui = client config editor (radial + key), bag title fit, delete 6 dead widgets, harness checks, patch notes fixes section | h5b (resumed) in versions/1.21.1 | in progress |
| R2-PLAY | 1.21.1 reference: snow-merge undo refund, no charge for failed placements, Disable+QuickReplace single-block outline, dupe/loss audit | b6 (resumed) in local/wt/r2play-1.21.1 (branch wip/r2play-1.21.1) | in progress |
| d1e | Fabric GameTest hang under load: reproduce, thread dumps, root cause, fix | d1 (resumed) in versions/1.21.8, 1.18.2, 1.21.10 | in progress |
| h5d2 | NeoForge 1.20.1 client with the Forge 1.20.1 jar | h5d (resumed) in versions/1.20.1 | in progress |
| R2-PORT | port R2-GUI + R2-PLAY to the 15 other branches (h5b/h5c/h5d/h5e/pb7/pb8 groups) | resumed agents | open |
| R2-Z | full test-all-versions run, report, push | lead | open |
… and 38 more

**Progress of this session**

not available

## 1. Goal

Effortless Building Expanded 7.1.0 released flawlessly everywhere. 7.1.0 had a crash (NeoForge/Forge: an old 7.0 client config lacks the new defineInList choice keys, so ImmutableCollections.contains(null) throws an NPE at mod loading). User decisions (2026-12-07, in .knowledge/requirements.md): fix it and re-release as **7.1.0** (no version bump). The 51 old 7.1.0 CF files are already archived. Re-upload the fixed jars as 7.1.0, **smoke test the new builds first and make sure they work** (user's explicit words), then the benchmark + card 13, GitHub releases v7.1.0+<mc> with the fixed jars, final report, cleanup. The user is away and said to continue alone.

NOTE: the lead's shell cwd drifted into the bench worktree (.claude/worktrees/nifty-lederberg-d3aca0), which is why this file sits there. Main checkout: F:\Coding\EffortlessBuildingRemastered (branch main). Use absolute paths / git -C.

## 2. In progress when stopped

- **Smoke run** (background, may still be running or killed by the handoff): `pwsh ./scripts/test-all-versions.ps1 -Stages gametest,server,client,smoke -ReportDir local/test-reports/rerelease-710` from F:\Coding\EffortlessBuildingRemastered, log local/test-all-rerelease-710.log, report local/test-reports/rerelease-710/report.md. Check whether it finished; if incomplete, rerun it (build stage skipped because release.ps1 already built + unit-tested every branch). Only java/gradle processes it started should be killed if stale.
- Planted on purpose for the crash test: versions/1.21.1/neoforge/run/config/effortlessbuildingexpanded-client.toml and versions/1.21.1/forge/run/config/effortlessbuildingexpanded-client.toml (copies of the stale 7.0 config local/bench/clients/neoforge/config/effortlessbuildingexpanded-client.toml). The client stage of 1.21.1 neoforge/forge must load without crash and the toml must gain the wheel keys (preset, background, shape, icons, labels, highlight, buttonIcons, modeIcons). These run/ files are untracked dev-run files.
- Worker **bench** (local_8502f3ad-6843-4ca4-a73b-63fbe214be1a, Sonnet, worktree .claude/worktrees/nifty-lederberg-d3aca0, branch claude/funny-curran-28d6cf): committed 82758fbf (run-bench.ps1 deletes stale effortlessbuilding*/sophisticatedbuilding* configs before every server/client start; reviewed OK by lead). Idle, waiting for summary.md from the full benchmark run.
- Worker **cfgfix** (local_1b58060a-277b-4a53-ab1c-2ac03dcd02a1, Sonnet, branch claude/jovial-wilson-63e2ba): done, merged into main (9ad06592). Can be cleaned up.

## 3. Done since the last handoff (verified / unverified)

- Verified (lead diff review): fix711/<mc> on all 18 branches = `new java.util.ArrayList<>(choices)` in defineChoice of Forge/NeoForgeConfigHelper + NeoForge unit test ChoiceConfigUpgradeTest (worker: red NPE before, green after) + PATCH_NOTES_7.1.0.md fix bullet. Fast-forward merged into every mc/* (versions/<mc> worktrees).
- Verified: release.ps1 green on all 18 (26.x needed JAVA_HOME = ~/.gradle/jdks/eclipse_adoptium-25-amd64-windows.2); commit "release: 7.1.0 jars (config upgrade fix)" on every mc/* (e.g. 1.21.1 08dfcf35, 26.3 67f81065). 1.21.1 neoforge jar contains the fixed helper. NOT pushed yet.
- Verified: main has merge 9ad06592 (CHANGELOG.md + release/curseforge-changelog-7.1.0.md fix bullet) and knowledge commits (459834f9, f8ed44a5, latest "chore(knowledge): 7.1.0 fix rebuilt"). NOT pushed.
- Verified (in Chrome): all 51 CF 7.1.0 files archived (files list now starts with 7.0.0). CF description (project 1414718) replaced with release/curseforge-design/description.template.md filled with the 16 image URLs (from .knowledge/sessions/2026-12-06_2330_lead-port710/notes.md) and saved; preview header rendered correctly. Filled copy: C:/Users/nikol/AppData/Local/Temp/claude/s/123003362978/scratchpad/desc.md.
- EULA set (user accepted): local/bench/servers/{neoforge,fabric}/eula.txt.

## 4. Open work, in order

1. Smoke results (see 2): all stages pass, 1.21.1 neoforge/forge client loads with the stale config. Any failure: give a precise task to a Sonnet worker; nothing is uploaded until green. Then delete the two planted run/config toml files? (untracked, harmless; leave or delete.)
2. Push main and all mc/* (git push origin main mc/<each>), only after smoke green.
3. CF re-upload (HF16): back up local/curseforge-plan-7.1.0.json first (the dry run overwrites it), then `pwsh scripts/curseforge-upload.ps1 -Remote -ExpectVersion 7.1.0 -Changelog release/curseforge-changelog-7.1.0.md` (reads origin/mc/*, so after the push), compare with the old plan (51 entries, same display names, game versions, relations), then `-Upload -Plan local/curseforge-plan-7.1.0.json -Yes`. Upload log skips only same name AND same SHA, so changed jars upload; unchanged jars (some Fabric jars are byte-identical, e.g. 1.16.3 fabric) WOULD BE SKIPPED but their old files are archived: those must be re-uploaded too (unarchive them on CF via the files page, or remove their entries from local/curseforge-upload-log.json backup-first). Decide and verify 51 live files at the end.
4. Benchmark (HF17): from the bench worktree root `pwsh ./scripts/bench/run-bench.ps1` in the background (70-80 min, nothing else CPU-heavy at the same time). Send docs/comparison/data/summary.md path to bench; it rewrites docs/comparison/benchmark.md and card 13; review, merge into main, push. User then re-uploads out/13-why-expanded.png; swap its URL in the CF description (also alt text "measured on 6.0.0" -> 7.1.0).
5. GitHub releases: tags v7.1.0+<mc> per branch like v6.0.0+<mc>, `gh release create` with <loader>/release/*.jar and changelog/PATCH_NOTES_7.1.0.md (user approved GitHub uploads).
6. Final report, `knowledge` budget check, cleanup (cfgfix, bench when done, worktrees fix711-*, branches fix711/*, plus old ones listed in the previous handoff: p71-*, notes-*, shots-*, port71/*, notes71/*, shots71/1.21.1), old leads via `team`.

## 5. Known problems

- Smoke run state unknown at handoff time.
- Real-client repro of the crash was never run by cfgfix; the smoke client stage with the planted stale config is the real-client check.
- Previous known issues still apply (11-items screenshot is inventory, en_us.json control char, Handoffer guard limits workers to 2).

## 6. Decisions not yet in decisions.md

- Smoke stages without 'build' because release.ps1 already ran gradlew build with unit tests on every branch.
- 26.x release builds need JAVA_HOME set to JDK 25 (release.ps1 does not pick it itself; test-all-versions does via ci_gradle_jdk).

## 7. How to resume

1. `node "C:/Users/nikol/.claude/handoffer/cli.js" team`; retire this lead as the prompt says.
2. Check local/test-all-rerelease-710.log and local/test-reports/rerelease-710/report.md; rerun the smoke command if incomplete.
3. When green: push, CF re-upload (section 4.3, mind byte-identical jars), then benchmark, GitHub releases, report.
State: .knowledge/plan.md rows HF15-HF18, requirements.md / decisions.md last lines (2026-12-07).

### Task text for the next session

Continue the work described in the handoff file at F:\Coding\EffortlessBuildingRemastered\.claude\worktrees\nifty-lederberg-d3aca0\.knowledge\sessions\2026-12-07_0141_lead-93b155dd\handoff.md. Read it fully, check it against the repo state first, then continue with section 4 (smoke results first; nothing is uploaded before the new builds are verified working).

## Start of the next lead (written by Handoffer)

No new session was opened for this handoff: the prompt cache of the old lead was about to expire while the user was away. The user starts the next lead in a new session with `/lead F:\Coding\EffortlessBuildingRemastered\.claude\worktrees\nifty-lederberg-d3aca0\.knowledge\sessions\2026-12-07_0141_lead-93b155dd\handoff.md`. If that is you, do this first:

1. This work lives in the git worktree F:\Coding\EffortlessBuildingRemastered\.claude\worktrees\nifty-lederberg-d3aca0. Before anything else, switch this session's working directory to that worktree (use the change-directory tool if you have one). If you can't, run every git and build command with explicit paths into it (git -C "F:\Coding\EffortlessBuildingRemastered\.claude\worktrees\nifty-lederberg-d3aca0" ...) and never edit files in the main checkout F:\Coding\EffortlessBuildingRemastered.
2. Name this session now: run node "C:/Users/nikol/.claude/handoffer/cli.js" lead-name, then call set_session_title with session_id "self" and the printed name, a colon and a 2 to 4 word topic. Then retire the session you replace, local_73490b5f-5bd9-4448-bfc4-313a8a040ffb: read its title with get_session, set its title to "(old) " plus that title unless it already starts with "(old)", and run node "C:/Users/nikol/.claude/handoffer/cli.js" old-lead local_73490b5f-5bd9-4448-bfc4-313a8a040ffb. Archive it with archive_session only if that command prints "archive". The user allows this in every session. If it prints "keep", leave it; the team command lists it once it can go.
3. Run node "C:/Users/nikol/.claude/handoffer/cli.js" team --take local_e307d7fb-abaa-4779-8cf0-66453522f601: this session becomes the lead of team local_e307d7fb-abaa-4779-8cf0-66453522f601 and Handoffer tells each worker its new lead. Then run node "C:/Users/nikol/.claude/handoffer/cli.js" team and read any new worker reports. If the take is refused because the old lead is not archived, the user wrote in the old lead again after this handoff and it is still the lead: tell the user that and wait.
4. Continue from section 7 of this file.
