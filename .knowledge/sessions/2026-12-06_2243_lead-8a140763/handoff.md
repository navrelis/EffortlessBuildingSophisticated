# Handoff: EffortlessBuildingRemastered lead #6: NeoForge coverage check

Written 2026-12-06T21:43:28.048Z | branch main | last commit babf1004 chore(knowledge): HF8 spiral merged | context 283,077 tokens

## Facts (written by Handoffer, do not edit)

**Git status**

```
?? .knowledge/sessions/2026-12-06_1633_lead-46fa212a/
?? .knowledge/sessions/2026-12-06_1908_lead-33d4b7c9/
?? .knowledge/sessions/2026-12-06_2230_lead-hotfix/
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
babf1004 chore(knowledge): HF8 spiral merged
4a59a7d1 chore(knowledge): HF9, HF10 merged
45d2007a chore(knowledge): HF10 remove upgrade tab
122a0ce0 chore(knowledge): HF8 spiral, HF9 bag art
c06dd760 chore(knowledge): spiral redraw merged
```

**Diff stat**

no changes

**Team**

| name | stage | tokens | branch | progress |
|------|-------|--------|--------|----------|
| art | idle | 204,961 | - | 2/2 |
| icons2 | retired | 283,078 | - | 1/4, about 5 calls left |
| spiral | idle | 134,128 | - | 7/7 |
| bagart | idle | 172,484 | - | 3/3 |
| limit | idle | 113,439 | - | 5/5 |
| modes | idle | 232,294 | - | 5/5 |
| wheel | idle | 263,222 | - | 5/5 |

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
… and 35 more

**Progress of this session**

10/11, about 3 calls left

## 1. Goal

Release **7.1.0** of Effortless Building Expanded on all 18 mc/* branches. All 7.1.0 work is done and merged on the reference branch `mc/1.21.1` (worktree `versions/1.21.1`, pushed). The user tested Fabric 1.21.1 in game and said: "awesome everything looks good now. please port to all other versions". After that: version bump to 7.1.0, `release.ps1` per branch, push, then upload to CurseForge (project 1414718, `scripts/curseforge-upload.ps1` / curseforge-upload skill) and GitHub releases. The user approved the upload earlier ("bump the version and upload to github and curseforge"), after they had tested in game.

## 2. In progress when stopped

none. No worker is running. Idle workers `spiral` (local_b299a144...) and `bagart` (local_a9430429...) are finished and merged into mc/1.21.1. Archive them; Handoffer cleanup refuses because they merged into mc/1.21.1, not main. Untracked `.knowledge/sessions/2026-12-06_2230_lead-hotfix/` holds the user's spiral bug screenshots (spiral-bug-*.webp); commit it or leave it.

## 3. Done since the last handoff (verified / unverified)

All of this is on mc/1.21.1 (HEAD e976b385), pushed. The lead ran `cd fabric; ./gradlew build` (exit 0) after each merge, and the NeoForge build after most of them. The user checked it in game on Fabric 1.21.1.
- HF1 limit (17d55424): Fabric ran ConfigMigration after the JOIN config sync, so the old 10000 limit stayed. It now runs at SERVER_STARTING. Ops get a [Raise limit] SUGGEST_COMMAND `/ebe config set Validation.maxBlocksPlacedAtOnce <n>`.
- HF3 modes (973a01c4): fixed Circle/Cylinder 1-wide, hollow Stairs, Slope Floor/Diagonal Wall end blocks, hollow Torus, and the axis-limit refusal in `BuildRequests` lastPos. New BuildModeShapesTest.
- HF2 wheel (31d31cea): Modern wheel, 5 presets plus modern_flat/soft/compact, per-part options (WheelStyle, ClientConfig.Wheel), watermark removed, action bar hidden while the wheel is open.
- HF5 art (9cad9835): new GUI and items art, modifiers art, dark bag screens (label colours in 4 bag screen classes), and gui/icons_classic.png for the classic wheel icons.
- HF6 (e5c11cf7): button icons in 4 variants, client config `wheel.buttonIcons`, default a (iso ink).
- HF7 (b3ecbb08 + 6fce0fc4): mode icons in variants `wheel.modeIcons` glyphs|a|b|c|d, default a (colour); detail pass and spiral icon redraw.
- HF9/HF10 (17137e81): compressed block textures back to the 7.0.0 art, bag items set to Modern v1 (user pick), Building Upgrade SB settings tab and upgrade container registration removed (fabric + neoforge). Fabric smoke passed; NeoForge only built.
- HF8 spiral (e976b385): SpiralStaircase treads are now rasterised per wedge. Fabric test, gametest and smoke passed. The user walked it in game in the last test run, as part of "everything looks good".
- GitHub history before 6.0.0 removed: all branches force-pushed by the user, old tags and the 5.1.3 release deleted, local branches reset. Backup: F:/Coding/EffortlessBuildingSophisticated-full-history-2026-12-06.bundle.

## 4. Open work, in order

1. Port mc/1.21.1's 7.1.0 changes (everything since the merge-base with the 7.0.0 state, i.e. merges 17d55424..e976b385) to the other 17 branches: 1.16.3, 1.16.5 (Java 8), 1.17.1, 1.18.1, 1.18.2, 1.19.2, 1.19.4, 1.20.1, 1.20.4, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2, 26.3. Pre-1.20 has no GuiGraphics (PoseStack/blit APIs) and no SB port on 1.18.2 and below (so no tab removal there). Use Sonnet port workers, a few branches each, forward and backward chains as in 7.0.0. Textures copy over 1:1. Handoffer allows 2 workers at once (`/workers` can raise it if the user agrees; the user did not answer that question). Port workers can't run Gradle in auto mode; the lead runs the builds.
2. Version bump to 7.1.0 on all branches, plus changelog/patch notes (CHANGELOG.md, changelog folder).
3. Run `release.ps1` per branch and commit the jars ("release: 7.1.0 jars"). The 26.x Fabric builds need JDK 25 (see Known problems).
4. Push main + all mc/*. Tag v7.1.0 per branch as for 6.0.0 if wanted, plus GitHub releases.
5. CurseForge upload via the curseforge-upload skill / `scripts/curseforge-upload.ps1` (dry run first), project 1414718. Update the CF description if needed (template release/curseforge-design/description.template.md).
6. Final report and cleanup.

## 5. Known problems

- Worker sessions often start on Opus when Fable/Sonnet is asked for. Fix: set_session_model, then stop_session (needs the hook-quoted input on the second try), then SendMessage "continue".
- 26.x Fabric Gradle needs JAVA_HOME=C:/Users/nikol/.gradle/jdks/eclipse_adoptium-25-amd64-windows.2.
- Force-push and remote tag deletion are blocked for the lead by auto mode; the user ran those commands themselves.
- Not checked: NeoForge/Forge in game for all 7.1.0 changes; wheel presets other than Modern with the new mode icons; GUI scale 4 for the new spiral icon in variants b-d.

## 6. Decisions not yet in decisions.md

- Spiral Staircase hollow now leaves the centre open; block counts changed (NewShapesTest 131->160). Accepted with the merge.
- The SB upgrade container registration was removed together with the tab, because Sophisticated Core builds a tab per registered container with no null check.

## 7. How to resume

1. Run `node "C:/Users/nikol/.claude/handoffer/cli.js" team`, retire the old lead as the prompt says, and archive the idle workers spiral and bagart.
2. Read .knowledge/plan.md (rows HF1-HF10) and the tail of decisions.md.
3. Plan the port rows (HF4, split per branch group) in plan.md and start the Sonnet port workers from the mc/<v> branches with the mc/1.21.1 merges as the source of the diff.
4. Build each port yourself, then run the release steps of section 4.

### Task text for the next session

Continue the work described in the handoff file at F:\Coding\EffortlessBuildingRemastered\.knowledge\sessions\2026-12-06_2243_lead-8a140763\handoff.md. Read it fully, check it against the repo state first, then continue with section 4 (port 7.1.0 from mc/1.21.1 to the other 17 branches, bump to 7.1.0, release, push, CurseForge + GitHub upload; the user already approved).
