# Handoff: EffortlessBuildingRemastered lead #4: 7.0.0 ports merge

Written 2026-12-06T18:08:56.757Z | branch main | last commit 3ae21673 chore(knowledge): CF slug fixed, wiki redeployed | context 285,013 tokens

## Facts (written by Handoffer, do not edit)

**Git status**

```
?? .knowledge/sessions/2026-12-06_1633_lead-46fa212a/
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
3ae21673 chore(knowledge): CF slug fixed, wiki redeployed
c2ea3717 Merge CF slug fix (effortlessbuilding-expanded) and description layout
d956b399 fix: CurseForge slug, description layout (centered style, Bisect banner last)
f92cd9de chore(knowledge): CF description layout, wrong CF slug in wiki (open)
240a0a54 Merge CurseForge fixes: Expanded mod name in upload script, 7.0.0 description template
```

**Diff stat**

no changes

**Team**

| name | stage | tokens | branch | progress |
|------|-------|--------|--------|----------|
| i10-creative-cap-100k-ti | idle | 229,638 | - | 5/5 |
| port-d | retired | 278,033 | - | 2/6, about 60 calls left |
| port-f | retired | 280,058 | - | 1/3, about 40 calls left |
| port-i | idle | 219,117 | - | - |
| xray | idle | 156,424 | - | 3/3 |
| port-g | retired | 280,411 | - | 2/5, about 60 calls left |
| 7-0-0-progressive-breaki | retired | 310,599 | - | 6/8 |
| audit-modes | cleaned | 185,396 | - | 4/4 |
| shapes | idle | 232,687 | - | 4/5 |
| port-7-0-0-finish-1-18-2 | idle | 95,319 | - | 2/2 |
| card | cleaned | 110,986 | - | 2/2 |
| port-b2 | idle | 162,869 | - | 4/4 |
| tuning | idle | 270,265 | - | 3/3 |
| port-e | retired | 277,415 | - | 1/3, about 15 calls left |
| port-7-0-0-finish-1-21-5 | idle | 229,546 | - | 1/4 |
| names | cleaned | 110,276 | - | 1/1 |
| port-b3 | idle | 249,915 | - | 5/5 |
| port-7-0-0-finish-1-17-1 | idle | 242,057 | - | - |
| undoprev | idle | 184,101 | - | 2/5 |
| port-7-0-0-finish-1-21-1 | idle | 280,519 | - | 4/4, about 2 calls left |
| compare | cleaned | 166,569 | - | 1/1 |
| config | idle | 210,187 | - | 5/5 |
| modid | idle | 133,568 | - | - |
| audit-core | cleaned | 200,915 | - | 8/8 |
| port-b | retired | 277,651 | - | 1/4, about 60 calls left |
| port-c | retired | 277,975 | - | 1/6, about 60 calls left |
| balance | idle | 137,658 | - | 4/4 |
| port-7-0-0-fix-1-20-4-sm | retired | 276,252 | - | 2/5, about 25 calls left |
| port-7-0-0-26-1-2 | idle | 176,076 | - | - |
| port-a | idle | 282,006 | - | 1/2, about 40 calls left |
| i4-steps-2-4-bag-picks-b | idle | 287,737 | - | 4/6, about 5 calls left |
| port-7-0-0-finish-1-19-4 | idle | 241,051 | - | 4/4 |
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
… and 34 more

**Progress of this session**

3/4, about 4 calls left

## 1. Goal

Release 7.0.0 "Effortless Building Expanded" on all 18 mc/* branches, push, upload to CurseForge, update CF description and deploy the wiki. **This is DONE.** The user is restarting the PC; there is no active task. The next session only answers new user requests and optionally cleans up.

## 2. In progress when stopped

none. No workers running. All idle worker sessions are finished (their branches merged into mc/* or main). Untracked junk on main (.wrangler/, __pycache__, handoff-2026-10-19-*.md, tmp_*.txt) is old and not ours.

## 3. Done since the last handoff (verified / unverified)

All verified by the lead (diff review, builds/smoke run by lead, live URL checks); all committed and pushed (main + all mc/*).
- 7.0.0 merged on all 18 branches (1.16.3 to 26.3), incl. Java 8 back-conversion for 1.16.5/1.16.3; perf restore checked on every port.
- /ebr renamed to /ebe everywhere (never released, no alias).
- release.ps1 green on all 18 branches; jars committed ("release: 7.0.0 jars").
- 51 jars uploaded to CurseForge project 1414718 (last file id 10091702) via scripts/curseforge-upload.ps1.
- CF description replaced (16 new images, header centred via style, BisectHosting banner at the end); template release/curseforge-design/description.template.md matches.
- Wiki: Pages project effortlessbuilding-expanded created and deployed (https://effortlessbuilding-expanded.pages.dev); old project effortlessbuilding 301-redirects. CF slug fixed to effortlessbuilding-expanded (c2ea3717) and redeployed.
- Final report: .knowledge/sessions/2026-12-06_1735_lead-release-700/report.md.

## 4. Open work, in order

Nothing required. Optional:
1. Archive ~20 idle finished worker sessions (Handoffer cleanup refuses them because their branches merged into mc/*, not main); ask the user or let them archive from the sidebar. Old worker worktrees under .claude/worktrees/ can then be removed.
2. Manual in-game checklist in the report (user).
3. Smoke clients were not run on most ports (optional).

## 5. Known problems

- Worker sessions in auto mode are denied Gradle runs; the lead must run Gradle itself (user allowed: "i allow all").
- 26.x Fabric Gradle needs JDK 25: JAVA_HOME=C:/Users/nikol/.gradle/jdks/eclipse_adoptium-25-amd64-windows.2 (others JDK 21).
- Handoffer worker limit counts idle workers; new workers can't start until old ones are archived.

## 6. Decisions not yet in decisions.md

none (all recorded, incl. CF layout and slug fix).

## 7. How to resume

1. `node "C:/Users/nikol/.claude/handoffer/cli.js" team`, retire the old lead as the prompt says.
2. Read report.md above and the tail of .knowledge/decisions.md.
3. Ask the user what is next (e.g. archive old worker sessions); start nothing on your own.

### Task text for the next session

Read the handoff file at F:\Coding\EffortlessBuildingRemastered\.knowledge\sessions\2026-12-06_1908_lead-33d4b7c9\handoff.md. 7.0.0 is fully released; check the repo state briefly, then ask the user what to do next (optional: archive the old idle worker sessions).
