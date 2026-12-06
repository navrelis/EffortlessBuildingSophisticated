# release600 (in progress)
- Done: scripts renamed (commit on this branch), offline tests green (127 + 105 passed).
- Done: 18 worktrees local/release-600/<mc> on release-600-<mc>, PATCH_NOTES_6.0.0.md added (uncommitted there).
- Running: bump-version build (log local/logs/release600-bump.log). Left: verify jars, commit per branch, CF dry run.

## Final
- Scripts: 2 commits on claude/determined-hodgkin-ae5a93; offline tests 127+105 pass. Added 26.3 to KnownMinecraftVersions (dry run threw without).
- 18 branches release-600-<mc> committed 'release: 6.0.0' (worktrees local/release-600/<mc>); 51 jars, all in SHA256SUMS, metadata 6.0.0 + id effortlessbuildingremastered, no old jars. Verify output: local/logs/verify.txt; build log local/logs/release600-bump.log.
- Plan: local/curseforge-plan-6.0.0.json, 51 entries = 5.2.0 plan (48) + 3 for 26.3; otherwise identical names/loaders/java/relations. No token: ids unresolved. Jars staged in local/release-600-jars (plan paths point there).
- Open: lead will send new icon -> rebuild + re-run dry run.
