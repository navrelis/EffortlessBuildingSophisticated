# Sophisticated Backpacks integration

### Building Upgrade

Put a **Building Upgrade** into a backpack's upgrade slot. While it is **enabled**, builds take blocks from that backpack before your inventory. The tier sets **how many blocks one build may take from your backpacks**: 32, 64, 128, 256 or 2048 (Omega). It does **not** raise your power-level limits (reach, blocks per axis, blocks placed at once); those still apply. Anything above the tier limit comes from your inventory.

- **One per backpack** (*"Only one building upgrade can be installed per backpack"*); you can swap it for another tier directly.
- **Several backpacks:** all backpacks you carry with an enabled upgrade supply blocks; the limit is the highest tier among them.
- **Where backpacks count:** main inventory, offhand, the chest slot, and worn backpacks in **Curios** (Forge, NeoForge), **Trinkets** or **Accessories** slots, as far as Sophisticated Backpacks itself supports them.
- **Matching:** a backpack stack must be the same item with the same data as the block you build with.
- **No settings tab:** since 7.1.0 the Building Upgrade adds no tab of its own to the backpack window. Only enabled upgrades supply blocks (Sophisticated Backpacks' own switch for upgrades); a disabled upgrade supplies nothing.
- **HUD:** the block counts on screen include the blocks in your backpacks ([Player Settings and HUD](Player-Settings-and-HUD)).
- **Tooltip:** *"Place up to N blocks at once from backpack inventory"*.

### Tool Swapper

Survival mass breaking also uses the tools stored in a backpack that has an **enabled Tool Swapper or Advanced Tool Swapper** upgrade (not set to "no swap"). The Advanced Tool Swapper's filter is respected. Durability is taken from the tool in the backpack.

### Where the integration exists

| Loader | Minecraft versions with integration |
|---|---|
| NeoForge | every NeoForge version up to 26.3 (not yet 26.4 or 26.4.1): 1.20.4, 1.21/1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1/26.1.1, 26.1.2, 26.2, 26.3, and 1.20.1 through the Forge jar |
| Forge | 1.16.3, 1.16.4, 1.16.5, 1.17.1, 1.18, 1.18.1, 1.18.2, 1.19/1.19.1, 1.19.2, 1.20.1 |
| Fabric (unofficial Fabric port of Sophisticated Backpacks) | 1.19.2, 1.19.4 (beta builds), 1.20.1, 1.20.4, 1.21.1 |

Everywhere else (for example Fabric 1.21.4 or Forge 1.20.4 and newer) there is no Sophisticated Backpacks build for that loader, and the mod runs **standalone**. Minecraft 26.4 and 26.4.1: not yet, on any loader, because Sophisticated Backpacks has no 26.4 build.

### Without Sophisticated Backpacks

Everything else works. The five Building Upgrade items still exist (so worlds and item lists stay intact) but are inert placeholders without recipes and without any effect. Nothing is read from backpacks and mass breaking only uses your own tools.
