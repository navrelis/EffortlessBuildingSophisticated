# cfgfix report
Fix: defineChoice (Forge/NeoForge ConfigHelper) passes `new ArrayList<>(choices)` to defineInList (null-safe contains). Fabric already resets missing keys (ConfigSpec).
Test: neoforge ChoiceConfigUpgradeTest (NPE red before fix on 1.21.1, green after), copied to all NeoForge branches. Real-client repro NOT run (unit test reproduces the NPE path).
Branches fix711/<mc> (worktrees .claude/worktrees/fix711-<mc>), one commit each; build results: scratchpad results.txt, still running at the time of writing (see lead message for final).
