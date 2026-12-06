# back2 report

## Tasks 1+2 (p71 worktrees)
- 1.18.2 ef87f3c1, 1.18.1 19ccd6c7+381eb8f7, 1.17.1 (RadialMenu+guiScale), 1.16.5 3a1f071c: RadialMenu RandomSource/TranslatableComponent/Collectors imports, ServerBlockPlacer bad import (1.16.5), GuiScenarios guiScale field (<1.19) and Java 8 + no 1.17 items (1.16.5), forge-1.18 / forge-1.16.4 smoketest SophisticatedBackpacksScreens rewritten. 1.19.4/1.19.2 audited, unchanged. Unverified: no Gradle run.

## Task 3: port71/1.16.3
- git apply --3way of `git diff mc/1.16.5 port71/1.16.5` minus forge-1.16.4 overlay; resolved FabricClientEvents (kept onRenderLevel), deleted forge BuildingUpgradeSettingsTab + SophisticatedBackpacksClientIntegration, rewrote common smoketestBackpacks Screens for SB 0.94 API.
- Open: SB 1.16.4-0.94 has no upgrade on/off switch, so switchOffUpgrade returns false and smoketest sb.backpack_upgrade_switch will fail there; the removed tab was the only toggle on that SB version. Not built.
