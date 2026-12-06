# Items and recipes

### Randomizer Bags

Put blocks in the bag as **templates**; building with the bag places a **random block from the templates** at every position. The blocks themselves are taken from your **inventory** (and from backpacks with a Building Upgrade), not from the bag, and only templates you actually have are picked (in Creative all of them).

- **Sneak + right-click** opens the bag. Each slot holds one item, and each block type fits only once.
- **Right-click** in Disable mode places one random block. In a build mode, hold the bag like a block: every block of the shape is a random pick (the preview shows the picks).
- With nothing left of any template: *"Missing blocks in inventory for randomizer bag!"*
- Renamed bags show their own name in the bag window.

| Bag | Slots | Recipe |
|---|---|---|
| Sophisticated Leather Randomizer Bag | 5 | any planks in the centre, leather above, below, left and right |
| Sophisticated Golden Randomizer Bag | 9 | leather in the centre, gold ingots on the sides, quartz in the corners |
| Sophisticated Diamond Randomizer Bag | 27 | leather in the centre, diamonds on the sides, amethyst shards in the corners |
| Omega Randomizer Bag | 54 | leather in the centre, netherite ingots on the sides, amethyst shards in the corners |

On Minecraft 1.16.x (no amethyst) the Diamond and Omega bags use prismarine crystals instead of amethyst shards.

**Omega weights:** in the Omega bag, **scroll the mouse wheel over a slot** to change its weight (1, 2, 3, 4, 5, 7, 10, 15, 20, 30, 40, 50, 65, 80, 90; default 1). A badge shows each weight; pointing at a slot shows *Weight* and the resulting *Chance* in percent. **Reset** sets all weights back to 1. The weights are stored on the bag.

![The mod's items in the inventory](shots/11-items.png)

![Omega Randomizer Bag with slot weights](https://media.forgecdn.net/attachments/2343/783/08-omega-bag-weights-png.png)

### Reach Upgrades

Right-click to consume. Each one raises your power level by one ([Power level and reach](Power-Level-and-Reach)) and must be used in order.

| Item | Needs power level | Gives | Recipe |
|---|---|---|---|
| Reach Upgrade 1 | 0 | level 1 | 4 slime balls around an ender pearl (plus shape) |
| Reach Upgrade 2 | 1 | level 2 | 4 blaze powder around an ender pearl (plus shape) |
| Reach Upgrade 3 | 2 | level 3 | end crystal in the centre, chorus fruit on the sides, ghast tears in the corners |

Using one out of order says *"Use Reach Upgrade N first."*; using one you already have says *"Already used this upgrade!"*. Reach upgrades are permanent: your power level is saved with you and kept through death, relog and server restarts.

### Compressed blocks

Crafting materials for the Building Upgrades: 9 blocks in a 3x3 give 1 compressed block, and 1 compressed block crafts back into 9.

| Item | Made from |
|---|---|
| Compressed Dirt | 9 dirt |
| Compressed Cobblestone | 9 cobblestone |
| Compressed Sand | 9 sand |
| Compressed Cobbled Deepslate | 9 cobbled deepslate (9 blackstone on Minecraft 1.16.x) |

### Building Upgrades

Backpack upgrades for Sophisticated Backpacks ([Sophisticated Backpacks integration](Sophisticated-Backpacks)). Each tier is crafted from the previous one:

| Item | Blocks per build from backpacks | Recipe |
|---|---|---|
| Building Upgrade Tier 1 | 32 | 8 Compressed Dirt around a Sophisticated Backpacks Upgrade Base |
| Building Upgrade Tier 2 | 64 | 8 Compressed Cobblestone around Tier 1 |
| Building Upgrade Tier 3 | 128 | 8 Compressed Sand around Tier 2 |
| Building Upgrade Tier 4 | 256 | 8 Compressed Cobbled Deepslate around Tier 3 |
| Omega Building Upgrade | 2048 | 7 netherite blocks, Tier 4 in the centre, a nether star bottom-centre |

The recipes only exist when Sophisticated Backpacks is installed.
