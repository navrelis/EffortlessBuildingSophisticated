# port-119: 5.2.0 balance rework port (in progress)

- mc/1.19.2: branch port/5.2.0-1.19.2 (this worktree), commit amended with the getBuildingUpgradeTier fix; builds running.
- mc/1.19.4, 1.20.1, 1.20.4: worktrees ../port-119-<mc>, branches port/5.2.0-<mc>; patched, not yet committed/verified.
- API adaptations: Efficiency via EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_EFFICIENCY, tool);
  upgrade tier via Services.backpacks().getBuildingUpgradeTier(player) (no getBuildingUpgradeState here);
  player.level field on 1.19.x; local assertTrue in 1.19.2 gametests; client balanced smoke scenarios do not exist
  on these branches, so only the sb.tool_swapper_tools damage check was ported there.
