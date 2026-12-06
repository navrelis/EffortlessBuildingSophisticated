# Handoff: EffortlessBuildingRemastered lead #2: 7.0.0 continue

Written 2026-12-06T15:33:00.845Z | branch main | last commit a0a36baa chore(knowledge): 1.20.4 merged | context 300,874 tokens

## Facts (written by Handoffer, do not edit)

**Git status**

```
?? .wrangler/
?? docs/comparison/harness/__pycache__/
?? handoff-2026-10-19-038d2ab6.md
?? handoff-2026-10-19-0bd7d658.md
?? handoff-2026-10-19-55abea98.md
?? handoff-2026-10-19-d25dfe99.md
?? tmp_changed.txt
?? tmp_out.txt
```

**Last commits**

```
a0a36baa chore(knowledge): 1.20.4 merged
6591de27 chore(knowledge): 26.1.2 perf restore
262e87c5 chore(knowledge): 26.1.2 state
15231b28 chore(knowledge): fewer parallel workers (user)
de3e0779 chore(knowledge): 1.21.11 port merged
```

**Diff stat**

no changes

**Team**

| name | stage | tokens | branch | progress |
|------|-------|--------|--------|----------|
| i10-creative-cap-100k-ti | idle | 229,638 | - | 5/5 |
| port-d | retired | 278,033 | - | 2/6, about 60 calls left |
| port-f | retired | 280,058 | - | 1/3, about 40 calls left |
| port-i | working | 203,318 | - | - |
| xray | idle | 156,424 | - | 3/3 |
| port-g | retired | 280,411 | - | 2/5, about 60 calls left |
| 7-0-0-progressive-breaki | retired | 310,599 | - | 6/8 |
| audit-modes | cleaned | 185,396 | - | 4/4 |
| shapes | idle | 232,687 | - | 4/5 |
| port-7-0-0-finish-1-18-2 | idle | 224,155 | - | 1/3 |
| card | cleaned | 110,986 | - | 2/2 |
| port-b2 | idle | 160,227 | - | 4/4 |
| tuning | idle | 270,265 | - | 3/3 |
| port-e | retired | 277,415 | - | 1/3, about 15 calls left |
| port-7-0-0-finish-1-21-5 | idle | 140,082 | - | 1/4 |
| names | cleaned | 110,276 | - | 1/1 |
| port-b3 | idle | 249,915 | - | 5/5 |
| port-7-0-0-finish-1-17-1 | working | 219,951 | - | - |
| undoprev | idle | 184,101 | - | 2/5 |
| port-7-0-0-finish-1-21-1 | idle | 155,547 | - | - |
| compare | cleaned | 166,569 | - | 1/1 |
| config | idle | 210,187 | - | 5/5 |
| modid | idle | 133,568 | - | - |
| audit-core | cleaned | 200,915 | - | 8/8 |
| port-b | retired | 277,651 | - | 1/4, about 60 calls left |
| port-c | retired | 277,975 | - | 1/6, about 60 calls left |
| balance | idle | 137,658 | - | 4/4 |
| port-7-0-0-fix-1-20-4-sm | idle | 178,116 | - | 2/2 |
| port-7-0-0-26-1-2 | idle | 114,287 | - | - |
| port-a | idle | 282,006 | - | 1/2, about 40 calls left |
| i4-steps-2-4-bag-picks-b | idle | 287,737 | - | 4/6, about 5 calls left |
| port-7-0-0-finish-1-19-4 | idle | 107,095 | - | 3/3 |
| port-7-0-0-finish-26-2 | idle | 161,302 | - | 1/1 |
| finish-benchmark-write-u | idle | 98,521 | - | - |
| bench | idle | 286,885 | - | 3/5, about 25 calls left |
| strips | cleaned | 132,479 | - | 4/4 |
| b2finish | idle | 138,745 | - | - |
| brand-text | idle | 127,830 | - | 1/1 |
| brand-art | idle | 112,388 | - | 1/1 |
| summary | cleaned | 63,624 | - | 3/3 |
| port-7-0-0-1-17-1-1-16-5 | retired | 284,229 | - | 0/3, about 150 calls left |
| sec | idle | 288,124 | - | 8/8 |
| buildpacket | retired | 279,679 | - | 1/4, about 5 calls left |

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
… and 33 more

**Progress of this session**

5/18, about 4 calls left

## 1. Goal

Release 7.0.0 "Effortless Building Expanded" (mod id `effortlessbuildingexpanded`) on all 18 mc/* branches (1.16.3-26.3, Fabric/NeoForge/Forge), then: release jars, wiki deploy, CurseForge update (all after 7.0.0 release, user uploads images, lead updates CF in user's browser; ask before any push/publish). Reference branch mc/1.21.1 (worktree versions/1.21.1) is complete: B2 progressive breaking, I11 x-ray outline, I4 compact BuildRequest packet, I10 creative cap 100k (head 718928f7 + merges). **User needs the PC: run at most 2 workers at once (limit set to 2), avoid parallel Gradle/MC test servers.**

## 2. In progress when stopped

Port workers (each in own worktree, branch named below; do NOT write .knowledge on mc branches; lead strips `.knowledge/` + `port-*-report.md` at merge and moves the report to main `.knowledge/sessions/`):
- 1.20.1: port-e2 (local_3247ff82) branch `port-1.20.1` 9f20867a green (290 unit, 98 GameTests, smoke F15/Forge15); sent back to delete dead old `network/message/ServerPlaceBlocksPacket.java`/`ServerBreakBlocksPacket.java` (unregistered) and check ModPayload, compile only. Merge into mc/1.20.1 (worktree versions/1.20.1) after its report.
- 26.3: port-i (local_b30ec7db) branch `claude/interesting-tu-1c2555` ae91d80e: sent back because all I10 files were dropped (ShapeList, ConfigMigration, LargeBuilds, UndoTrimTest, ConfigMigrationTest, LargeBuildGameTest + test_environment json); restoring from mc/26.2. May still be running builds.
- 1.21.10: port-b3 (local_6dcea2d6) fix done at 27736771 on `claude/lucid-goldberg-41a70c` (perf features restored); NOT yet file-list-checked/merged.
- 1.21.8 follow-up: commit 362fd31e on `claude/blissful-bassi-ef96cd` (NeoForge single-scan getBuildingUpgradeState) after merged 7bb5b223 — merge into mc/1.21.8.
- PAUSED by user request (stopped mid-turn, context kept, resume with SendMessage one or two at a time):
  - 1.18.2/1.18.1: local_4efe9525 (from claude/determined-maxwell-35d35e, see port-g-report.md).
  - 1.21.5: local_0cda0267 (branch port-1.21.5b from port-1.21.5, see port-a-report.md).
  - 1.17.1: local_1bb00a02 (branch port-1.17.1b from port-1.17.1, see port-h-report.md).
  - 26.1.2: local_1d6b1770 branch `port-26.1.2` 0fa96b9c: build-all + 99 GameTests were green before the perf restore; after 0fa96b9c nothing built; smoke F/N never run.
- Idle stale sessions to archive when possible: port-b local_db17deed, port-b2 local_f959bcbb, port-c2 local_6ea4ef75 (1.21.11 merged), port-f2 local_93f373cb (1.19.4 merged), port-e2 after 1.20.1, port-b3 after 1.21.10.
Uncommitted files on main: none of mine (untracked .wrangler/, __pycache__, old handoff-2026-10-19 files are older junk).

## 3. Done since the last handoff (verified / unverified)

All on local branches, nothing pushed.
- mc/1.21.1: B2 f89d4d10, xray 53fd34b8, I4 29deba8b, I10 718928f7 — verified: build-all run by lead after B2 and xray; worker GameTests (97-98) + smoke F/N; diffs reviewed (BuildRequests, LargeBuilds, ConfigMigration).
- main: V4 card 13 (0cd384d4, png viewed), wiki strips/docs (merge after card; site build run by lead: 787 links ok, not deployed), all cards rendered by lead (`py tools/build.py`, no changes).
- Ports merged (each: worker build-all + Fabric test/GameTests + smoke reported; lead did file-list check vs mc/1.21.1, LegacyIds OLD_MODIDS check): mc/1.21.4 14b9cd28, mc/26.2 ec1f9f15 + bafbcad6 (perf restore), mc/1.21.8 7e2b8dc7, mc/1.19.4 db2d8e9b, mc/1.21.11 aaa0fe6d, mc/1.20.4 9f34a2ee. Lead did NOT rebuild after merging (merges were of tested heads).
- Handoffer worker limit now 2 for this project (`cli.js workers 2`).

## 4. Open work, in order

1. Merge ready/finishing ports (1.21.10 27736771 after file-list check; 1.21.8 362fd31e; 1.20.1 after dead-packet fix; 26.3 after I10 restore; 26.1.2 after build-all + test + smoke F/N). Review check: `git ls-tree -r --name-only` of common/src/main/java, common/src/test, fabric/src/gametest/java, fabric/src/test vs mc/1.21.1 or closest done port; I10 files + MaterialCostOverlayCacheTest/BlockClusterOutlineReuseTest present; OLD_MODIDS has both old ids; no old ServerPlace/BreakBlocksPacket.
2. Resume paused ports max 2 at a time: 1.21.5, 1.18.2→1.18.1, 1.17.1. Then new workers (Sonnet, one branch each, method in plan.md "I8 port state" + decisions): 1.19.2, 1.16.5, 1.16.3.
3. Plan rows I8 table in `.knowledge/plan.md` (update it; some rows outdated: 1.21.10/1.21.11/1.20.4/26.3).
4. Then: CHANGELOG.md on main needs I10 entries from mc/1.21.1 `changelog/PATCH_NOTES_7.0.0.md`; release jars (release.ps1 per branch, still 6.0.0 jars in release/); test-all-versions; manual checklist (modifier cap resync after MISMATCH, Server Settings screen, new icons, Terrain Mound, x-ray in game, Forge smoke on 1.21.x).
5. After release (user decision): wiki deploy (site/README.md wrangler commands), CF images/description in user's browser after user uploads renders (release/curseforge-design/out, release/curseforge-header), GitHub rename (ask), push (ask).

## 5. Known problems

- 26.3 port dropped all I10 code (sent back). 1.20.1 has dead old packet classes (sent back).
- Many ports drop 6.0.0 perf features via the `-s ours 3ae47c20` base; always check.
- Forge runSmokeServer not run on most 1.21.x ports; client smoke never run.
- restTicks / 4-per-tick sound cap of progressive breaking not implemented (B2 open points).
- I4: no GameTest for modifier-cap resync after MISMATCH.
- port-b (local_db17deed) refuses archive ("live work").

## 6. Decisions not yet in decisions.md

none (all recorded, incl. user's "at most ~2 parallel workers, needs PC" and port method/review check).

## 7. How to resume

1. `node "C:/Users/nikol/.claude/handoffer/cli.js" team`; read new worker reports.
2. Check/merge 1.21.10 (27736771) into versions/1.21.10 and 362fd31e into versions/1.21.8 (strip report files).
3. Wait for port-e2 (1.20.1) and port-i (26.3) reports; review and merge.
4. With 2 slots: resume paused workers via SendMessage ("continue, the user allows builds again; finish and report"), one at a time as slots free; then start 1.19.2, 1.16.5, 1.16.3.
5. State lives in `.knowledge/plan.md` (I8 port state table), `.knowledge/decisions.md` tail, `.knowledge/requirements.md` tail.

### Task text for the next session

Continue the work described in the handoff file at F:\Coding\EffortlessBuildingRemastered\.knowledge\sessions\2026-12-06_1633_lead-46fa212a\handoff.md. Read it fully, check it against the repo state first (main and the mc/* branches in versions/), then continue with section 4. Keep at most 2 workers running at once: the user needs the PC.
