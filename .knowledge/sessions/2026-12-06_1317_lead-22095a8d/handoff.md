# Handoff: EffortlessBuildingRemastered lead #1: Compare vs original

Written 2026-12-06T12:17:01.475Z | branch main | last commit 59589a3b chore(knowledge): benchmark merged | context 288,653 tokens

## Facts (written by Handoffer, do not edit)

**Git status**

```
?? .wrangler/
?? docs/comparison/harness/__pycache__/
?? handoff-2026-10-19-038d2ab6.md
?? handoff-2026-10-19-0bd7d658.md
?? handoff-2026-10-19-55abea98.md
?? handoff-2026-10-19-d25dfe99.md
```

**Last commits**

```
59589a3b chore(knowledge): benchmark merged
28410246 Merge bench2: in-game benchmark vs original (harness, data, benchmark.md, checklist)
0e20049e chore(knowledge): bench2 report
b1a25063 bench: benchmark.md, checklist data, undo key mapping fix in harness
a37d2733 bench: full run data
```

**Diff stat**

no changes

**Team**

| name | stage | tokens | branch | progress |
|------|-------|--------|--------|----------|
| 7-0-0-progressive-breaki | retired | 310,599 | - | 6/8 |
| audit-modes | cleaned | 185,396 | - | 4/4 |
| shapes | idle | 232,687 | - | 4/5 |
| tuning | idle | 270,265 | - | 3/3 |
| names | cleaned | 110,276 | - | 1/1 |
| undoprev | idle | 184,101 | - | 2/5 |
| compare | cleaned | 166,569 | - | 1/1 |
| config | idle | 210,187 | - | 5/5 |
| modid | idle | 133,568 | - | - |
| audit-core | cleaned | 200,915 | - | 8/8 |
| balance | idle | 137,658 | - | 4/4 |
| finish-benchmark-write-u | idle | 98,521 | - | - |
| bench | idle | 286,885 | - | 3/5, about 25 calls left |
| brand-text | idle | 127,830 | - | 1/1 |
| brand-art | idle | 112,388 | - | 1/1 |
| summary | cleaned | 63,624 | - | 3/3 |
| sec | idle | 288,124 | - | 8/8 |

**Open plan rows**

| F6b | Hub docs: CI + release sections after F5 | Sonnet | F5, F6a | - | open |
| P* | Ports, one task per branch (see matrix below); forward chain and backward chain | Opus | F1, F2 | 2 chains | open |
| B2 | P1 progressive breaking + P2 tool factor | see report 2026-12-06_1300_worker-breaking | I9 | Opus | long | ServerBlockPlacer, BalancedBreaking, BreakPacing, HUD | 4 | in progress: branch `breaking` (head d54c923b, config in new BreakPacing section) unit+GameTests green; smoketest still uses removed cooldown API (does not compile); must rebase on mc/1.21.1 390bcaca (tuning: presets wrap ServerConfig, BalancePreset rows for new keys); new Sonnet/Opus worker continues |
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
… and 24 more

**Progress of this session**

3/7, about 6 calls left

## 1. Goal

User's original task: compare our mod with the original Effortless Building (Requios, github.com/Requios/effortless-building-multi), measure in-game which is better, then render a new CurseForge card "why ours is better" for the top of the description (repo only, user uploads; card shows ONLY verified/measured wins).
Grew into release **7.0.0 "Effortless Building Expanded"** (rename, new mod id `effortlessbuildingexpanded`), with: security fixes, shape fixes + Terrain Mound rewrite, new modes, undo/preview fixes, in-game server config, balance rework (progressive breaking instead of cooldown, 60 s cap), secure compact build packet, creative cap way higher, x-ray break outline, then port to all 18 mc/* branches, test, release, wiki deploy (new domain), CurseForge update. User wants it to feel like "the best QoL building tool ever". Ask the user before any publish/upload/push to CF/GitHub/Pages.

## 2. In progress when stopped

- **B2 progressive breaking** (plan row B2): branch `breaking` (head d54c923b, from mc/1.21.1 at d1cb4c5c), worker retired at its limit. Done: BreakPacing, break job, HUD, GameTests, unit tests green, config in new `BreakPacing` section, cooldown keys removed from BalancedBreaking2. NOT done: `common/src/smoketest` still uses the removed cooldown API (does not compile, so build-all and runSmokeServer never ran); not rebased on mc/1.21.1 390bcaca (tuning: presets wrap ServerConfig via `PresetValue`/`BalancePreset`; add rows for ticksPerUnit/maxSeconds/restTicks). Reports: `.knowledge/sessions/2026-12-06_1300_worker-breaking/report.md` (copy of breaking-report.md) and the worker's own `2026-12-06_1254_worker-7-0-0-progressive-breaki/report.md` on its branch.
- No other worker is working. Idle sessions still linked (all finished, merged; archive them): bench (local_725124da; its worktree held bench data, already merged into main), finish-benchmark-write-u (local_95dd29d8, merged as bench2), tuning (local_7e92a6b9, merged), 7-0-0-progressive-breaki (local_324983b8, at limit, branch `breaking` must stay).
- Uncommitted on main: only untracked junk (`.wrangler/`, `docs/comparison/harness/__pycache__/`, old handoff-2026-10-19 files) — not this session's work; `__pycache__` should go in .gitignore.

## 3. Done since the last handoff (verified / unverified)

On main (committed, NOT pushed): `.knowledge/project.md` (new), `docs/comparison/differences.md` (source comparison), `audit-core.md` (Fable security/perf audit), `audit-modes.md` + `modes/*.png` + `harness/`, `benchmark.md` + `data/` + `scripts/bench/` (verified: read summary; median of 5), `docs/naming/names.md`, `docs/balance/balance-7.0.md`, rebrand text (README, CHANGELOG 7.0.0, wiki site/, release/curseforge-description.md, curseforge-changelog-7.0.0.md, summary-7.0.0.txt; site build passes per worker, I did not run it), rebrand art (title.png, cards 01/03/04/12, hero shows 7.0.0 — hero checked visually), CF summary QoL line.
On local branch mc/1.21.1 (worktree versions/1.21.1, committed, NOT pushed), merge heads: shapes 806ba04a + d74385ad (new modes; icons checked visually), undoprev 0c1104ec, sec 1a6630e5, wall fix 7233bd58, config c178ce60, modid d1cb4c5c (7.0.0, id effortlessbuildingexpanded, migration from both old ids), tuning 390bcaca. Each verified by the worker (build-all, Fabric unit + GameTests 84/84 latest, runSmokeServer Fabric+NeoForge); the combined head 390bcaca was built/tested by tuning (its branch was cut from d1cb4c5c and merged clean). Not tested in a real client: Server Settings screen, new icons, Terrain Mound in game. Forge migration code compiled only.

## 4. Open work, in order

1. Finish B2 (Opus or Sonnet with the report as spec): rebase `breaking` on mc/1.21.1, fix smoketest, presets rows, full build-all + GameTests + smoke; merge.
2. I11 x-ray break outline (Sonnet, render classes) — user request; can run parallel to 1.
3. I4 + I10 (Opus, one or two tasks): secure compact build packet (audit-core.md section 5) + creative cap ~100k (range to 1M) with tick-spread placement, preview outline >4096, bounded undo; also look at our placement delay (benchmark: original completes placed builds 51-94 ms vs ours 230-324 ms). After 1 (both touch ServerBlockPlacer).
4. I7 (audit P2/P3, per-dimension list, B7/B8) optional/fold into 3.
5. I8 port everything to the 17 other branches (Sonnet groups; watch version-specific APIs listed in worker reports: StreamCodec, saveWithFullMetadata, operator block list LIGHT/VAULT etc.), test-all-versions, bump 7.0.0, jars.
6. Wiki strips/images for new modes (site STRIPS) + redeploy site to new Pages project `effortlessbuilding-expanded` and old `effortlessbuilding` as redirect (`site/dist-redirect`, lead runs wrangler; commands in site/README.md).
7. V4 "why Expanded is better" card from benchmark wins (release/curseforge-design, Sonnet) — only real wins: lower peak tick on 30k place/break, 6-12x preview FPS, 30k break 52 KB vs 647 KB and 141 ms vs 565-797 ms, adventure/protection respected, extra modes, versions 1.16.3-26.3 + Forge, security. Then CF title/slug/description update (ask user), GitHub repo rename (ask user), CF upload (ask user).
8. Final report + push (ask before push).

## 5. Known problems

- `breaking` branch: smoketest compile errors (removed cooldown API); not rebased.
- Benchmark original wins (report to user, not on card): placed-build completion time, C2S bytes (fixed by I4), placing FPS 5/6 scenarios, ~1-10 MB heap, jar size.
- Config: canEdit in Server Settings stale until relog/change after /op.
- tuning: golden bag quartz->amethyst not done (not approved).
- Survival undo/redo, bedrock, spawn protection not measured by bench harness.
- Old untracked handoff-2026-10-19-*.md files in repo root (from an earlier session; leave or ask).

## 6. Decisions not yet in decisions.md

- Workers on mc/* branches must not write `.knowledge/` there (lead copies reports to main). modid worker did once (ad6c88ef); lead merged 402f00e1 instead.
- Cards (own_initiative proposals) drop source_branch: briefs must start with `git checkout -b <name> mc/1.21.1`.
- Fable workers: start with a "reply ready" brief, then set_session_model claude-fable-5-2, then send the real task.
- User declined new names (Buildwright etc.); chose "Effortless Building Expanded" over keeping Remastered.

## 7. How to resume

1. `node "C:/Users/nikol/.claude/handoffer/cli.js" team`; archive idle finished sessions (bench, finish-benchmark-write-u, tuning, the retired breaking worker) and run `cleanup` for those merged into main.
2. Read `.knowledge/plan.md` (rows I*, B2, B3, R1, R2, V4, I10, I11 at the end), `decisions.md` tail, this file, `.knowledge/sessions/2026-12-06_1300_worker-breaking/report.md`.
3. Start a worker to finish B2 on branch `breaking` and a Sonnet worker for I11 (both from mc/1.21.1 / `breaking`).
4. Tell the user the state in ≤5 lines (benchmark results already reported to them).

### Task text for the next session

Continue the work described in the handoff file at F:\Coding\EffortlessBuildingRemastered\.knowledge\sessions\2026-12-06_1317_lead-22095a8d\handoff.md. Read it fully, check it against the repo state first (main and versions/1.21.1 on mc/1.21.1), then continue with section 4.
