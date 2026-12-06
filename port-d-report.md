# port-d report (UNFINISHED: stopped at context limit)

## mc/26.2 (branch claude/nifty-lederberg-d3aca0), 2 commits: merge fe44e277 + WIP commit on top
Method: `git merge -s ours 3ae47c20` (mc/1.21.1's 6.0.0 commit) first as synthetic merge base, then `git merge mc/1.21.1`
-> only 68 conflicts instead of 271. Resolved: ids remastered->expanded everywhere (paths + content), 7.0.0 recipes
(ingredient changes, converted to plain-string format), version-specific API kept.
Adapted to 26.2: LegacyIds (Identifier, multi OLD_MODIDS), OutlineRenderTypes x-ray (pipeline, no depth), BagWeights
(GuiGraphicsExtractor + tooltip stratum), ServerSettingsGui (extract*/extractContent, EditBox without setFilter ->
insertText override, keyPressed(KeyEvent)), permissions (ServerConfigEditor.levelCheck(PermissionSet)), tag Optional APIs,
UndoRedo block entity restore (TagValueInput), Inventory.getSelectedSlot, BlockSet.markChanged/getChangeCount re-added,
NeoForge/Forge/Fabric legacy-id mixins/aliases (loop over OLD_MODIDS), gametests converted (no FabricGameTest/template,
environment json per batch), smoke: server_config_command instance+environment+function.
Forge-1.21 dir, fabric/neoforge BackpackIntegration files stay deleted (not on 26.2).

## State / verification
- Fabric `compileJava` GREEN (JAVA_HOME = ~/.gradle/jdks/eclipse_adoptium-25-amd64-windows.2).
- NOT done: Fabric compileTestJava/compileGametestJava/compileSmoketestJava errors left (~25): LegacyIdsTest:58
  (getLongArray Optional), ModifierLimitsTest (Tag import, getListOrEmpty/getCompoundOrEmpty/getStringOr/getIntOr),
  LegacyIdsGameTest (save(ServerPlayer) helper with TagValueOutput like ours 377037f5, profile.id()), then re-run.
- NOT run: build-all.ps1, gradlew test, runGametest, runSmokeServer (Fabric/NeoForge), NeoForge+Forge compile (never compiled after merge).
- mod_version is 7.0.0 (shared.properties merged). Release jars/changelog: not touched beyond merge.
- mc/26.3 NOT started (same procedure: `git checkout -b port-26.3 mc/26.3; git merge -s ours 3ae47c20; git merge mc/1.21.1`,
  then reuse the 26.2 resolutions; helpers in %TEMP%/.../scratchpad were mine, not needed).
Tips: javap on ~/.gradle/caches/fabric-loom/26.2/minecraft-merged.jar for API; javac output is German ("Fehler").
