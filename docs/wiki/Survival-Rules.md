# Survival rules

Nothing is free in Survival, and the server checks everything. Players who may not build (for example in Adventure mode) cannot use the mod; a server can also disable it in Survival or limit it to a whitelist ([Configuration](Configuration)).

### Which items are used

- **Every block costs its item.** Blocks you cannot pay for are marked and skipped; the rest is placed.
- **Multi-item blocks cost all their items:** a double slab costs two slabs, three candles three candles; a merge costs only the item it adds.
- **Order:** first your backpacks (with an enabled Building Upgrade, up to its tier), then the stack in your hand, then the rest of your inventory.
- **Items with data keep it:** a named block, a filled shulker box or a Supplementaries sack is placed from that exact stack with its name and contents (main hand first, then offhand, then inventory).
- **Failed placements are not charged:** if the server does not place a block (a protection mod cancels it on NeoForge or Forge, a claim mod refuses it through the Common Protection API on Fabric, water plants in the Nether, the block is already there), you keep the item.
- With a Building Upgrade active and the same block in your backpack, the **last block in your hand stays**, so your hand never runs empty while the backpack still has more.

### Mass breaking

On by default (`SurvivalBreaking.enabled`).

- **Tool choice:** main hand, rest of the hotbar, inventory, offhand, then the tools in a backpack with an enabled Tool Swapper or Advanced Tool Swapper. The **first effective tool** for each block is used (pickaxe, axe, shovel, hoe, shears). Blocks that need the correct tool for drops (stone, ores) only accept the correct tool.
- Blocks that break instantly (flowers, torches, grass) need no tool. A block without an effective tool that does not require one can be broken with the tool in your main hand; with no tool at all, such blocks are skipped (no bare-hand mass mining).
- **Unbreakable blocks** are always skipped. **Tools never break:** a tool with 1 use left is not used.
- **Durability, drops, hunger:** one use per block (Unbreaking, Fortune and Silk Touch work as in vanilla), drops go straight into your inventory, 0.005 exhaustion per block like vanilla mining. With balanced breaking on (below), mass breaking costs more.
- **Protected blocks are skipped:** spawn protection (operators excepted), world border, adventure-mode rules and, on NeoForge and Forge, protection mods that cancel the break event; on Fabric, the mod fires Fabric API's player block break events and, where installed, asks the Common Protection API too, so claim mods that use either are respected.
- **Mining delay:** the mod adds up the vanilla mining time of every block with its tool and waits that long, at most 2 seconds by default (`maxDelayTicks` = 40). A countdown shows *"Breaking N blocks in X s"* with a progress bar. Before you click, the HUD shows the tools that will be used (with a count each), a barrier icon with the number of blocks that cannot be broken, and the estimated time (`~X s`).
- If nothing can be broken: *"No suitable tool for the selected blocks (switch to Disable mode for vanilla mining)"*; if some are skipped: *"N Block(s) skipped: no suitable tool"*.

In Creative, mass breaking is instant, needs no tools and drops nothing.

### Survival replace

Off by default (`SurvivalReplace.enabled`). When on, the replace modes and Quick Replace work in Survival: each block in the way is **mined** with the rules above (tool, durability, drops into your inventory, hunger, skipping, delay shown as *"Replacing N blocks in X s"*), then the new block is placed and paid for. The item is checked first; without the item or a tool, nothing is mined or charged at that spot.

### Balanced survival breaking

**On by default** since 5.2.0; with it off nothing changes. When it is on, build-mode mass breaking and the mining done by survival replace cost survival players more, so they are no longer a shortcut past mining. Breaking a **single block**, **Creative** players and **placing** are never affected.

- **Who decides:** on a dedicated server only the server config decides: `BalancedBreaking2.enabled` (default true) applies to all players. In singleplayer, and on a LAN world you host, only your **Balanced Breaking** toggle in the Player Settings decides (client config `Gameplay.balancedBreakingEnabled`, default on); the server config's `enabled` is ignored there, so you can always switch it off.
- **Durability:** every mined block costs the tool `durabilityMultiplier` uses (default 2, 1 - 20) instead of 1. Unbreaking applies like in vanilla. With `SurvivalBreaking.stopBeforeToolBreaks` a tool is only used while it has more uses left than that.
- **Hunger:** `exhaustionPerBlock` 0.02 per stone block instead of 0.005, weighted like the cooldown (softer blocks less, harder ones up to twice, better tools a little less): 2048 stone with an iron pickaxe cost about 10 food points. An operation is refused while your food level is below `minFoodLevel` (default 7, so at 6 or lower).
- **Cooldown:** each mined block counts its hardness / 1.5 (stone 1, dirt about 0.33, deepslate 2, obsidian and harder 3, at least 0.1). The cooldown is 2 s plus 43 ms per counted block, at most 90 s. With an iron pickaxe: 10 stone 2.4 s, 64 stone 4.7 s, 2048 stone 87.5 s, 2048 deepslate 90 s. It is real time: it keeps running while you are offline and survives relog, restart, death and respawn.
- **Tools and Building Upgrade:** a faster tool takes 5 % off each block's cooldown and hunger per doubling of its mining speed (Efficiency included) above a stone pickaxe, at most 20 % (diamond 5 %, netherite with Efficiency V about 15 %). With Sophisticated Backpacks each tier of the Building Upgrade makes the cooldown 5 % shorter (tier 5: 25 %).
- **Escalation (off by default):** a server can set `cooldownStepSeconds` to add seconds for every operation within the last `cooldownWindowMinutes` beyond the first `cooldownFreeUses`.
- **Feedback:** if an operation is refused, a message above the hotbar tells you why (cooldown seconds left, or too hungry); the HUD shows the remaining cooldown below the break countdown.
- **Settings:** all numbers are in the server config, section `BalancedBreaking2` ([Configuration](Configuration); the 5.1 section `BalancedBreaking` is no longer read). Client and server both need 5.2.0 for this behaviour.

### Undo and redo

**Ctrl+Z** / **Ctrl+Y** (or the radial menu buttons). The server keeps the last **50** actions per player (`Memory.undoStackSize`, 10 to 200), with a separate redo list. The lists are cleared when you log out or change dimension and are not kept over a server restart. Undo and redo happen immediately (no delay).

In Survival they follow the same rules as building and breaking:

- **Undoing a build** mines the placed blocks with your tools and gives you their **drops** (placed stone mined with a normal pickaxe gives cobblestone). Blocks you cannot mine stay.
- **Undoing a break** places the blocks back and **costs their items** (all items of multi-item blocks).
- **Undoing a merge** takes exactly the added item off the block without mining and gives it back.
- **Undoing a replace** mines the new block and restores the old one (needs survival replace and the old block's item).
- **Redo** works the same way in the other direction.
- Entries that fail **stay in the list** and are retried first next time; if nothing at all worked you get *"Nothing could be undone (missing items or blocks you can't mine)"*. A block already back in its old state counts as undone.

In Creative, undo and redo are instant and free.
