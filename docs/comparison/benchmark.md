# Benchmark: Effortless Building Expanded vs the original Effortless Building

Measured on 2026-12-06 in the real game, Minecraft 1.21.1, NeoForge 21.1.251 and Fabric Loader 0.19.5 (Fabric API 0.116.19).
Reproduce with [`scripts/bench/`](../../scripts/bench/README.md); raw data is in [`data/`](data/), the full tables in [`data/summary.md`](data/summary.md).

**What was measured:** our **6.0.0** release jars (not 7.0.0) against **Effortless Building 4.2+1.21.1** by Requios (one jar for both loaders).
7.0.0 changes preview and security but not yet the build packet, so the network and server numbers should carry over; the preview/FPS numbers may not.

## Result in short

- **Ours wins:** server lag on big builds (peak tick 30-60 % lower), client FPS while previewing big builds (about 6-12x on a 30k cube), network traffic of big breaks (12x less), feature coverage.
- **The original wins:** time until a placed build is complete (about 90 ms vs 250-320 ms), bytes the client sends (about 0.3 KB vs 0.5-9 KB per build), and a few small things listed under [Where the original wins](#where-the-original-wins).

## Method

- Two production dedicated servers (NeoForge, Fabric), superflat, peaceful, offline mode, default network compression, `-Xms4G -Xmx4G`.
- A dev-only harness mod (`ebbench`, mixins only, same code on both loaders) drives a real client: it joins the server, selects the build mode through each mod's own client build mode holder, aims and clicks through the vanilla key mappings and records what happens. It is never part of either mod.
- Scenarios: floor 1k (about 1,000 blocks), cube 8k, cube 30k (29,791 blocks), each as place and break; floor 1k placed in survival. Per scenario 1 warm-up and 5 measured runs; every table value is the **median** of the 5. All 5/5 runs completed, all blocks were placed and broken by both mods.
- Server side: tick time plus the tasks run before the tick (this is where packets are handled), counted for the ticks of the operation; traffic is counted on the player's Netty pipeline (wire bytes after compression, packets, per-packet size).
- "Server done" = click until all expected blocks are in the server world. "Visible on client" = click until the client world shows the whole build.
- Startup: per config 1 warm-up and 5 starts of an existing world, process start to the "Done" line; heap measured after a full GC (`jcmd GC.run`).

## Environment

| | |
|---|---|
| CPU | Intel Core i5-14600KF (14 cores, 20 threads) |
| RAM | 63.8 GB |
| GPU | AMD Radeon RX 9070 XT |
| OS | Windows 11 Pro |
| Java | OpenJDK 21.0.10 (Microsoft build) |
| Server JVM | `-Xms4G -Xmx4G` |
| Client JVM | `-Xms4G -Xmx4G` (dev client, muted, on a second monitor) |

Jars: ours NeoForge 951,018 bytes, ours Fabric 970,663 bytes, original 958,842 bytes (SHA-256 in [`data/environment.json`](data/environment.json)).

## Building: server time

Median, ms. Peak tick = longest single server tick during the operation (lower is better; 50 ms is a full tick). Done / visible = see Method (lower is better).

| Loader | Scenario | Peak tick ours | Peak tick orig. | Done ours | Done orig. | Visible ours | Visible orig. |
|---|---|---:|---:|---:|---:|---:|---:|
| NeoForge | floor 1k place | 2.7 | 3.7 | 284 | 91 | 294 | 140 |
| NeoForge | floor 1k place (survival) | 4.1 | 6.5 | 291 | 94 | 295 | 138 |
| NeoForge | cube 8k place | 14.2 | 23.1 | 261 | 81 | 297 | 127 |
| NeoForge | cube 30k place | 48.2 | 65.9 | 324 | 84 | 364 | 113 |
| NeoForge | floor 1k break | 3.4 | 4.3 | 94 | 98 | 99 | 158 |
| NeoForge | cube 8k break | 15.1 | 23.7 | 92 | 87 | 103 | 207 |
| NeoForge | cube 30k break | 52.3 | 80.7 | 99 | 94 | 141 | 565 |
| Fabric | floor 1k place | 2.6 | 3.6 | 230 | 51 | 290 | 90 |
| Fabric | floor 1k place (survival) | 2.9 | 5.1 | 237 | 48 | 296 | 88 |
| Fabric | cube 8k place | 10.4 | 27.7 | 246 | 90 | 301 | 125 |
| Fabric | cube 30k place | 33.0 | 81.0 | 261 | 92 | 314 | 128 |
| Fabric | floor 1k break | 3.7 | 4.0 | 86 | 52 | 97 | 97 |
| Fabric | cube 8k break | 15.0 | 24.1 | 80 | 63 | 100 | 244 |
| Fabric | cube 30k break | 47.9 | 89.0 | 98 | 108 | 143 | 797 |

Reading: ours has the lower peak tick in every scenario (the original does the whole build in one go and its 30k place/break tick is 66-89 ms, over the 50 ms budget; ours spreads it). The price: a placed build is complete 150-240 ms later than with the original. Breaks are faster to show on the client with ours (the original has to send every block change).

## Building: network

Median, whole operation window, wire bytes after compression. C2S = client to server, S2C = server to client.

| Loader | Scenario | C2S bytes ours | C2S bytes orig. | C2S packets ours / orig. | S2C bytes ours | S2C bytes orig. | S2C packets ours / orig. |
|---|---|---:|---:|---:|---:|---:|---:|
| NeoForge | floor 1k place | 511 | 280 | 16 / 9 | 1,992 | 1,879 | 23 / 12 |
| NeoForge | cube 8k place | 1,944 | 324 | 18 / 10 | 13,640 | 13,484 | 32 / 17 |
| NeoForge | cube 30k place | 9,238 | 335 | 18 / 11 | 51,925 | 51,819 | 32 / 21 |
| NeoForge | floor 1k break | 459 | 254 | 16 / 9 | 1,931 | 22,366 | 18 / 1,037 |
| NeoForge | cube 8k break | 1,874 | 302 | 19 / 11 | 13,511 | 173,427 | 26 / 8,017 |
| NeoForge | cube 30k break | 9,172 | 302 | 19 / 11 | 51,630 | 647,366 | 30 / 29,812 |
| Fabric | floor 1k place | 522 | 280 | 17 / 9 | 1,782 | 1,704 | 20 / 12 |
| Fabric | cube 8k place | 1,946 | 328 | 19 / 11 | 13,429 | 13,298 | 29 / 16 |
| Fabric | cube 30k place | 9,235 | 335 | 18 / 11 | 51,739 | 51,644 | 30 / 21 |
| Fabric | floor 1k break | 470 | 254 | 17 / 9 | 2,391 | 22,191 | 71 / 1,037 |
| Fabric | cube 8k break | 1,874 | 313 | 19 / 12 | 14,261 | 173,252 | 103 / 8,016 |
| Fabric | cube 30k break | 9,172 | 302 | 19 / 11 | 52,391 | 647,191 | 107 / 29,811 |

Reading: breaking is where ours wins big (the original sends one block-update packet per block: 29.8k packets, 647 KB for a 30k break; ours 30-107 packets, 52 KB). Placing is a tie on S2C (both about 52 KB for 30k blocks; the original is 0.1-0.2 % smaller). C2S is the original's win: its build packet is constant ~0.3 KB, ours grows with the build (9 KB for 30k blocks; all of it in our mod's two packets). Absolute numbers are small either way.

## Client frames

Median FPS in the dev client (uncapped, tiny scene, so absolute values are in the thousands; compare ratios, not values). Preview = build preview visible before the click; placing = the second after the click.

| Loader | Scenario | Idle ours / orig. | Preview ours / orig. | Placing ours / orig. |
|---|---|---:|---:|---:|
| NeoForge | cube 30k place | 2,489 / 3,198 | 345 / 44 | 2,009 / 3,154 |
| NeoForge | cube 30k break | 2,874 / 2,792 | 498 / 37 | 2,243 / 611 |
| NeoForge | cube 8k place | 2,733 / 1,862 | 692 / 110 | 2,497 / 2,407 |
| NeoForge | cube 8k break | 1,599 / 3,244 | 577 / 146 | 1,510 / 709 |
| NeoForge | floor 1k place | 2,222 / 2,769 | 350 / 213 | 2,430 / 3,005 |
| NeoForge | floor 1k break | 2,193 / 2,880 | 1,388 / 644 | 2,066 / 1,093 |
| Fabric | cube 30k place | 3,090 / 2,720 | 280 / 45 | 1,951 / 2,454 |
| Fabric | cube 30k break | 2,572 / 3,090 | 287 / 43 | 1,989 / 326 |
| Fabric | cube 8k place | 3,172 / 2,668 | 950 / 107 | 2,624 / 2,514 |
| Fabric | cube 8k break | 2,946 / 2,384 | 1,137 / 134 | 2,600 / 541 |
| Fabric | floor 1k place | 2,071 / 2,479 | 400 / 239 | 1,494 / 2,598 |
| Fabric | floor 1k break | 2,949 / 2,491 | 863 / 687 | 2,227 / 795 |

Reading: preview FPS is a clear win for ours in every scenario (6-12x for 8k-30k blocks). Idle FPS has no consistent winner (it swings both ways, +-50 %, with no build visible: this is noise, not a mod effect). Placing FPS: ours is far better after breaks (the original's 30k break drops the client to ~330-610 FPS with a 240-530 ms worst frame); after places the original is higher in 5 of 6 scenarios (e.g. 3,154 vs 2,009 on 30k NeoForge), the worst frame of both stays below 40 ms.

## Memory, startup, size

| Metric | Loader | none | original | ours |
|---|---|---:|---:|---:|
| Server start to "Done" (ms) | NeoForge | 8,798 | 10,352 | 9,212 |
| Server start to "Done" (ms) | Fabric | 9,004 | 8,467 | 8,774 |
| Heap after startup, after GC (MiB) | NeoForge | 155.4 | 158.0 | 167.6 |
| Heap after startup, after GC (MiB) | Fabric | 177.0 | 176.6 | 177.2 |
| Jar size (bytes) | NeoForge | | 958,842 | 951,018 |
| Jar size (bytes) | Fabric | | 958,842 | 970,663 |

Server heap during the building runs (after GC) differs by 1-2 MiB (ours higher in all 14 pairs, e.g. 239 vs 237 MiB Fabric 30k break). Start-up differences are within the run-to-run spread of about 0.5-1 s; only "original slower on NeoForge" is bigger than that, and we do not claim it.

## Feature checklist

Pass/fail measured in the game by the harness (`run-bench.ps1 -Checklist`), same checks for both mods and loaders.

| Check | Ours NeoForge | Ours Fabric | Original NeoForge | Original Fabric |
|---|:--:|:--:|:--:|:--:|
| 10 shared build modes (Line, Wall, Floor, Cube, Diagonal Line/Wall, Slope Floor, Circle, Cylinder, Sphere) | pass | pass | pass | pass |
| Pyramid build mode | pass | pass | fail | fail |
| Cone build mode | pass | pass | fail | fail |
| Terrain Mound build mode | pass | pass | fail | fail |
| Line thickness option | pass | pass | fail | fail |
| Adventure mode: building refused (1,024-block floor) | pass (0 placed) | pass (0 placed) | fail (64 placed) | fail (64 placed) |
| Other mod cancels block place event | pass (0/1,024) | not tested (no Fabric place event) | fail (1,024/1,024) | not tested |
| Other mod cancels block break event | pass (0/1,024) | pass (0/1,024) | fail (1,024/1,024) | fail (1,024/1,024) |
| Survival undo/redo refunds items | inconclusive | inconclusive | inconclusive | inconclusive |

Survival undo/redo: for all four configs the harness saw no change after undo (1,024 blocks and 64 stone before and after), so the harness keypress apparently does not trigger undo; this check says nothing about either mod. Placing in survival did consume the stone for both mods (1,088 stone -> 64 left after 1,024 blocks).

## Where the original wins

1. **Time until a placed build exists:** 51-94 ms (floor/8k/30k alike) vs ours 230-324 ms to complete on the server, 90-140 ms vs 290-364 ms until visible on the client. On 1k floors even the break completes sooner on Fabric (52 vs 86 ms server done; client-visible equal).
2. **Client to server traffic:** ~0.3 KB and 9-12 packets for any build vs 0.5 KB (1k) / 1.9 KB (8k) / 9.2 KB (30k) and 16-19 packets with ours.
3. **S2C bytes when placing:** 0.1-0.2 % lower for the original (1,704 vs 1,782 bytes on a Fabric 1k floor); practically a tie.
4. **Client FPS during/after placing:** higher for the original in 5 of 6 place scenarios (largest: Fabric floor 1k 2,598 vs 1,494).
5. **Server heap:** 1-2 MiB lower during builds on both loaders; after NeoForge startup 158.0 vs 167.6 MiB.
6. **Fabric startup:** 8,467 vs 8,774 ms (within noise); **Fabric jar size:** 958,842 vs 970,663 bytes.

## Fairness notes

- Both mods ran on the same hardware, world, scenarios and harness code; only the mod-specific build mode selection differs (`ModAdapter`).
- Our creative build-size limit was raised from 10,000 to 50,000 (the original's default) so both can build 30k; our survival floor needs power level 3, which the harness sets. Block interaction range was set to 64 for both.
- Dev client against production dedicated servers, one client at a time, muted on a second monitor. FPS values are of an uncapped dev client with a tiny scene and are only comparable within this table.
- Our 6.0.0 is "build everything on the server over several ticks"; that is the cause of both the low peak tick and the later completion. Both numbers are real, neither is hidden.
- The original is one jar for both loaders; ours are two jars. The original has no Fabric place event, so that check was not run for Fabric.

## What could not be measured

- Survival breaking (the original only breaks player-placed blocks in survival, ours has balanced breaking: not comparable).
- Undo/redo refunds (harness keypress did not trigger undo for any config, see above).
- Bedrock handling and spawn protection (not covered by the harness).
- Multiplayer over a real network (all traffic is on localhost; byte counts are wire bytes after compression, so they hold, latency would not).
- GPU/render cost of the preview in a normal (vsync-limited) client; 7.0.0's new preview.
