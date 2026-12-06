# Worker balance – report

## Task 0: read worker rules (setup)
- Changed files: none (only this report).
- Evidence: read C:/Users/nikol/.claude/handoffer/worker-rules.md; replied "ready".
- Open points:
  - `fabric/`, `forge/`, `forge-1.21/`, `neoforge/` are untracked in this worktree. They existed before this session started and hold only build output (`build/`, `logs/`, `run/`, about 350 MB). Not committed on purpose: not my changes, and build artefacts do not belong in git. They are not covered by `.gitignore` here; left as is.
