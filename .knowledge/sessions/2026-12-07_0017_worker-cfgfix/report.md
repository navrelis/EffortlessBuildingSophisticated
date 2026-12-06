# cfgfix report
Fix: defineChoice (Forge/NeoForge ConfigHelper) passes `new ArrayList<>(choices)` to defineInList (null-safe contains). Fabric already resets missing keys (ConfigSpec).
Test: neoforge ChoiceConfigUpgradeTest (NPE red before fix on 1.21.1, green after), copied to all NeoForge branches. Real-client repro NOT run (unit test reproduces the NPE path).
Branches fix711/<mc> (worktrees .claude/worktrees/fix711-<mc>), one commit each; build results: scratchpad results.txt, still running at the time of writing (see lead message for final).

## Final
All loaders on all 18 fix711/* branches: gradlew build exit 0 (26.x Fabric needs JAVA_HOME=JDK25; passes with it).
- 1.16.3 fb5f35c9
- 1.16.5 74b60da5
- 1.17.1 5f17e91a
- 1.18.1 54ae6000
- 1.18.2 972d02b2
- 1.19.2 ab7465df
- 1.19.4 5d381d2f
- 1.20.1 f0c4fc3d
- 1.20.4 444eb0ac
- 1.21.1 fe396f2e
- 1.21.10 73f839da
- 1.21.11 3dd96061
- 1.21.4 a20d435d
- 1.21.5 58ca56a2
- 1.21.8 8463f925
- 26.1.2 83e79706
- 26.2 b08bfbf6
- 26.3 9b0f2ecf
