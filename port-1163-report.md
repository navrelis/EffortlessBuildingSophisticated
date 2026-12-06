# port-1163: 7.0.0 on Minecraft 1.16.3 (branch port-1.16.3, by port-c2)
Method: `git merge -s ours 005351a7` (1.16.5 6.0.0 state), then `git merge mc/1.16.5` (79bafe13): 20 conflicts, none left.
Resolved: files whose 1.16.3 side was only comments/Java-8 cosmetics -> mc/1.16.5 text (OmegaRandomizerBagScreen, ModifierLimits(+Test), ServerScenarios, FabricServerTests, LegacyIdsGameTest, SophisticatedBuildingForgeClient); files with real 1.16.3 differences -> 1.16.3 code + 7.0.0 patch:
- PlayerSettingsGui: no widget tooltips / list API (hoveredTooltip, own list background) + 7.0.0 Server Settings button; ServerSettingsGui (new in 7.0.0) given the same list render/scrollbar (no setRenderBackground, getRowRight).
- FabricCommonEvents: Fabric API 0.25 (no ServerPlayConnectionEvents; unused imports of 7.0.0 dropped).
- BuildingUpgradeSettingsTab: SB 1.0.0.94 API (ImmutableMap, tooltip key); ForgeLegacyIds: Forge 34 getAllMappings; SmokeWindowMixin: @Inject (Forge 34 mixin), forge-1.16.4/ stays deleted.
- fabric/forge build.gradle, README, TESTING: 1.16.3 versions/text, modid effortlessbuildingexpanded (README/TESTING result tables NOT re-measured; see below).
- ServerScenarios sb_tool_swapper_tools skips via whyNoToolSwapper() (no Tool Swapper on 1.16.3).
## Verification (all green, one Gradle at a time)
- `./build-all.ps1`: all loaders succeeded.
- Unit tests: fabric 290, forge 268, 0 failures. Fabric `test runGametest`: "All 102 required tests passed" (server tests incl. LargeBuild, creative cap).
- `runSmokeServer`: Fabric PASSED 9 checks (1 skipped), Forge PASSED 15 checks (1 skipped), 0 failed.
- Not run: smoke clients, release jars rebuild.
## 1.16.3-only differences vs mc/1.16.5 (file list)
- Added: fabric mixins GameRendererMixin, PlayerListMixin, ServerPlayerMixin (events Fabric API 0.25 lacks; method prefixes still `effortlessbuildingremastered$`, harmless).
- Deleted: forge-1.16.4/, forge ToolSwapperIntegration, changelog PATCH_NOTES_5.1.1.
- Modified (versions/API): gradle/shared+smoketest, fabric/forge build.gradle + properties, mods.toml/fabric.mod.json ranges, GuiGraphics, CompatHelper, GUI classes (RadialMenu, ModifiersScreenList, Slider/TitleFit, Create* shims), CommonConfigSyncPacket, ServerBlockPlacer, smoketest + SB fixture, LangKeysTest, ForgeConfigHelper area.
## Open points
- README/TESTING contain 6.0.0-era 1.16.3 result tables; counts above are the new ones.
- fabric/forge release/ jars are still the 6.0.0 ones.
