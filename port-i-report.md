# port-i report: 7.0.0 on mc/26.3 (branch claude/interesting-tu-1c2555)
Method: `merge -s ours 3ae47c20`, `merge -s ours mc/1.21.1` (ancestry only), then tree = port-d's final 26.2 tree (13ee0346, which is the
mc/1.21.1 merge already resolved + 26.2 API port) plus `git diff mc/26.2 mc/26.3` applied with `apply -3` (26.3 deltas:
Minecraft/loader versions, fabric/forge/neoforge props, FabricClientHelper etc., smoke window mixins, ice-melt in BlockHelper,
copyConfigs local/synced). Conflicts resolved: 26.3 side + id expanded; docs/Omega screen kept the port version.
Release dirs (6.0.0 jars) = mc/26.3's; mod_version 7.0.0, minecraft_version 26.3.

## 26.3 adaptations on top of the 26.2 port
- ServerSettingsGui: GLFW is gone -> InputConstants.KEY_RETURN/KEY_NUMPADENTER; BagWeights: tooltip(..., null, false).
- Tests: Tag/getList -> getListOrEmpty/getCompoundOrEmpty/getStringOr/getIntOr, getLongArray Optional.
- Gametests: save(ServerPlayer) helper via TagValueOutput, profile.id(), setSelectedSlot, assemble(input), Items.BANNER.white(),
  registry get() returns Optional (LegacyIdsGameTest).
- Smoketests: GameRules.KEEP_INVENTORY get/set, mc.gui.screen()/setScreen, missing imports, getSelectedSlot, MODERATOR PermissionSet,
  ItemStack.OPTIONAL_CODEC, TagValueOutput/Input for player save/load.
- BUG found in the 26.2 port (not in 26.3 only): the blanket remastered->expanded rename also changed the OLD id in LegacyIds.OLD_MODIDS,
  LegacyIdsTest, ModConfigs comment. Fixed here (old ids = sophisticatedbuilding, effortlessbuildingremastered). mc/26.2 branch of port-d has it still.

## Verification (all green)
- `./build-all.ps1`: fabric/forge/neoforge BUILD SUCCESSFUL. Unit tests: fabric 275, neoforge 256, forge 256 (0 failed).
- Fabric `runGametest`: All 98 required tests passed.
- `runSmokeServer`: Fabric PASSED 9 checks, 0 failed, 1 skipped; NeoForge PASSED 18 checks, 0 failed, 1 skipped.
- Commits: see `git log` (last: "26.3: fix legacy item id gametest" + this report).

## Skipped / open
- runSmokeClient / Forge runSmokeServer not run (not requested). Forge-1.21 dir and fabric/neoforge BackpackIntegration stay deleted as in 26.2.
- Smoketest namespace in LegacyIdsTest uses effortlessbuildingexpanded_smoketest (1.21.1 has ..remastered_smoketest; irrelevant).
- Docs (README/TESTING) are the 1.21.1 text with 26.3 title only; not rewritten for 26.3.
