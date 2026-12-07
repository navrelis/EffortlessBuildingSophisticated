
## Task gtfix (Fabric GameTests, test code only)
Branches (worktrees local/wt/gtfix-<mc>), one commit each, `git diff mc/<mc>..gtfix/<mc> --stat` = 2 test files only:
gtfix/1.20.1 9751194f, gtfix/1.21.4 05868e0a, gtfix/1.21.5 05ed6ace, gtfix/26.2 c66e5830.
Causes: (1) BuildRequestGameTest took `getDelayedEntries().iterator().next()` = any queued entry, not its player's; now `entryOf(player)`.
(2) ServerConfigEditGameTest preset test assumed the default preset, but other tests' ConfigScope.baseline() leave it on "custom" while running; the test now runs `ebe config reset Preset.preset` first.
Evidence: `runGametest --no-daemon` run 2x per branch, all pass: 1.20.1 and 1.21.4 "All 98 required tests passed", 1.21.5 and 26.2 "All 99" (26.2 with JDK 25). Logs local/wt/gtfix-<mc>-{1,2}.log.
Other Fabric branches: NOT unaffected, same latent code. BuildRequest `iterator().next()`: mc/1.20.4, 1.21.1, 1.21.11. Preset line: all fabric branches 1.16.3-26.3. They passed in the re-release run by test order luck; same two edits apply (not done, not verified).
