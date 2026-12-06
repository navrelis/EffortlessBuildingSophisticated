# Worker balance – report

## Task 0: read worker rules (setup)
- Changed files: none (only this report).
- Evidence: read C:/Users/nikol/.claude/handoffer/worker-rules.md; replied "ready".
- Open points:
  - `fabric/`, `forge/`, `forge-1.21/`, `neoforge/` are untracked in this worktree. They existed before this session started and hold only build output (`build/`, `logs/`, `run/`, about 350 MB). Not committed on purpose: not my changes, and build artefacts do not belong in git. They are not covered by `.gitignore` here; left as is.

## Task 1: balance review and proposals for 7.0.0
- Changed files: `docs/balance/balance-7.0.md` (new). No code changes.
- Evidence: numbers read from `versions/1.21.1` (`CommonConfig.java`, `ServerConfig.java`, `BalanceRules.java`, `BalanceCooldown.java`, `ServerBlockPlacer.java`, recipe JSONs); other mods' norms from WebSearch (sources linked in the doc). Worked examples computed by hand from the formulas.
- Top proposals: P1 progressive breaking (0.6 ticks per work unit, cap 60 s, no lockout), P2 tool effect doubled, P3 level-0 limits opened (reach 8, 256 blocks, 16 per axis), P4 reach upgrade recipes pre-dragon, P5 durability 1x and hunger halved, P6 presets casual/balanced/hardcore, P7 survival replace on, P8 Building Upgrade caps and omega recipe, P9 bags.
- Open points:
  - Nothing play-tested; `ticksPerUnit` 0.6 is the first value to tune.
  - P2 and P5 go against two earlier user numbers (tool effect "only a little", durability 2); user's call.
  - Not checked in code: Unbreaking on mod breaks, where bags take blocks from, how tier caps are registered.
  - Found: omega Building Upgrade costs 7 netherite blocks (252 ancient debris); survival replace is off by default.
  - P6 touches the same config files as the `config` worker.
  - Untracked `fabric/`, `forge/`, `forge-1.21/`, `neoforge/` (build output, pre-existing) still not committed.
- Background tasks: none started.
