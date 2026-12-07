# Benchmark: Effortless Building Expanded vs the original Effortless Building

Measured on 2026-12-07 in the real game, Minecraft 1.21.1, NeoForge 21.1.251 and Fabric Loader 0.19.5 (Fabric API 0.116.19).
Reproduce with [`scripts/bench/`](../../scripts/bench/README.md); raw data is in [`data/`](data/), the full tables in [`data/summary.md`](data/summary.md).

**What was measured:** our **7.1.0** release jars against **Effortless Building 4.2+1.21.1** by Requios (one jar for both loaders). Two tests: a **normal test** (1,024 to 8,000 blocks, what players build every day) and an **extreme test** (29,791 to 97,336 blocks, plus the undo of a 29,791 block build).

## Result in short

**All measured categories** (each has its own table below, for every scenario, both loaders, ours and the original): server tick (peak, mean, work, tick interval), time until the build is complete on the server and visible on the client, network (client-to-server and server-to-client bytes and packets), client frames (idle, preview and placing FPS, p99 and worst frame), server heap after a full GC, startup time, jar size and a feature checklist. The preview FPS figures are *not like-for-like*, see [Preview with the cap raised](#preview-with-the-cap-raised-fair-preview-run).

**Normal test (1k floors, 8k cube)**
- Ours has the lower server peak tick on cubes (4 ms vs 13-15 ms for 8k); on floors both are under 4 ms.
- Preview FPS is not comparable: ours caps ghost blocks at 4,096 (an outline or bounding box above 4,096 / 16,384), the original draws every block.
- Breaking an 8k cube sends 13 KB to the client with ours, 173 KB with the original (13x).
- **The original is faster to finish a placed build:** 71-72 ms vs 408-467 ms for 8k, 75-77 ms vs 256-312 ms for a 1k floor. It also sends fewer bytes to the server (about 0.3 KB vs 0.4-0.5 KB per build) and breaks a 1k floor slightly slower than ours (79-82 ms vs 55-63 ms).

**Extreme test (30k and 97k cubes, 30k undo)**
- Ours has a peak tick of 3.5-6 ms (30k) and 4-16 ms (97k). The original does the whole build in one tick: 37-51 ms at 30k and **148-169 ms at 97k** (over three 50 ms ticks; the next tick starts up to 187 ms late).
- Preview FPS is not comparable (ours shows an outline above 4,096 blocks instead of ghost blocks). After a 97k break the worst client frame is 5 ms with ours, about 1.8 s with the original.
- Breaking sends 148 KB (97k) with ours, 2.1 MB with the original (14x). The original's client drops to about 400 FPS after a 97k break with a worst frame of about 1.8 s; ours stays at about 4,400-4,650 FPS and 5 ms.
- **The original is faster to finish:** 156-177 ms vs 2.4-2.7 s for 97k, and 30-33 ms vs 709-717 ms for a 30k undo. A 30k or 97k *break* also becomes visible on the client sooner with the original (533-543 ms vs 798-849 ms at 30k, 1.9-2.0 s vs 2.4-2.5 s at 97k).
- Memory: server heap after the operation is 40-70 MiB lower with ours (about 224-244 MiB vs 267-315 MiB).

**Both:** startup time is the same within noise (7-8 s), all 5/5 runs of every scenario completed with every block placed or broken.

## Method

- Two production dedicated servers (NeoForge, Fabric), superflat, peaceful, offline mode, default network compression, `-Xms4G -Xmx4G`.
- A dev-only harness mod (`ebbench`, mixins only, same code on both loaders) drives a real client: it joins the server, selects the build mode through each mod's own client build mode holder, aims and clicks through the vanilla key mappings and records what happens. It is never part of either mod.
- Scenarios. **Normal test:** floor 1k place, floor 1k place in survival, floor 1k break, cube 8k place, cube 8k break. **Extreme test:** cube 30k place and break (29,791 blocks), cube 97k place and break (46x46x46 = 97,336 blocks), cube 30k undo (a 30k build, then the mod's own undo action, with the box becoming empty). The 97k cube is the largest cube that fits both mods' limit of 100,000 blocks. Per scenario 1 warm-up and 5 measured runs; every table value is the **median** of the 5.
- Server side: tick time plus the tasks run before the tick (this is where packets are handled), counted for the ticks of the operation; traffic is counted on the player's Netty pipeline (wire bytes after compression, packets).
- "Server done" = click until all expected blocks are in the server world (with our chunked placing this includes the several ticks it takes). "Visible on client" = click until the client world shows the whole build.
- Startup: per config 1 warm-up and 5 starts of an existing world, process start to the "Done" line; heap measured after a full GC (`jcmd GC.run`).
- Before every start all mod config files of both mods are deleted (no stale 7.0 or 6.0 settings).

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

Jars: ours NeoForge 1,198,935 bytes, ours Fabric 1,222,235 bytes, original 958,842 bytes (SHA-256 in [`data/environment.json`](data/environment.json)).

# Normal test

Median, ms. Done = click until all blocks are in the server world, visible = until the client world shows them, peak tick = longest single server tick of the operation (50 ms is a full tick). Ticks = server ticks the operation took.

## Speed and server lag

| Loader | Scenario | Done ours | Done orig. | Visible ours | Visible orig. | Peak tick ours | Peak tick orig. | Ticks ours / orig. |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| NeoForge | floor 1k place | 312 | 77 | 346 | 93 | 1.7 | 2.2 | 2 / 2 |
| NeoForge | floor 1k place (survival) | 314 | 79 | 347 | 94 | 2.5 | 3.5 | 2 / 2 |
| NeoForge | floor 1k break | 63 | 82 | 98 | 98 | 2.4 | 2.9 | 2 / 2 |
| NeoForge | cube 8k place | 467 | 71 | 499 | 86 | 4.3 | 12.8 | 5 / 2 |
| NeoForge | cube 8k break | 214 | 71 | 247 | 182 | 3.9 | 14.5 | 5 / 2 |
| Fabric | floor 1k place | 256 | 75 | 347 | 94 | 1.4 | 1.9 | 2 / 2 |
| Fabric | floor 1k place (survival) | 255 | 76 | 345 | 94 | 1.8 | 2.5 | 2 / 2 |
| Fabric | floor 1k break | 55 | 79 | 97 | 99 | 2.3 | 2.5 | 2 / 2 |
| Fabric | cube 8k place | 408 | 72 | 498 | 88 | 4.1 | 14.2 | 5 / 2 |
| Fabric | cube 8k break | 207 | 70 | 297 | 177 | 3.7 | 13.4 | 5 / 2 |

Reading: the original completes every placed build in 2 ticks (71-77 ms); ours takes 2-5 ticks (255-470 ms). In return our peak tick is 1.5-3.5x lower on cubes. Floors are small enough that neither mod strains the server; the original is simply sooner. Breaking a floor is about as fast with both (ours is a little sooner in server time); breaking an 8k cube takes ours 207-214 ms vs 70-71 ms on the server and is visible on the client later too (247-297 ms vs 177-182 ms): another win for the original.

## Network

Median, whole operation window, wire bytes after compression. C2S = client to server, S2C = server to client.

| Loader | Scenario | C2S bytes ours | C2S bytes orig. | S2C bytes ours | S2C bytes orig. | S2C packets ours / orig. |
|---|---|---:|---:|---:|---:|---:|
| NeoForge | floor 1k place | 427 | 280 | 1,986 | 1,879 | 22 / 12 |
| NeoForge | floor 1k place (survival) | 427 | 291 | 2,139 | 2,025 | 38 / 28 |
| NeoForge | floor 1k break | 384 | 254 | 1,945 | 22,311 | 19 / 1,035 |
| NeoForge | cube 8k place | 476 | 328 | 13,221 | 13,473 | 49 / 16 |
| NeoForge | cube 8k break | 434 | 313 | 13,076 | 173,427 | 43 / 8,017 |
| Fabric | floor 1k place | 427 | 280 | 1,831 | 1,704 | 21 / 12 |
| Fabric | floor 1k place (survival) | 427 | 291 | 1,966 | 1,849 | 37 / 28 |
| Fabric | floor 1k break | 384 | 254 | 2,419 | 22,180 | 71 / 1,036 |
| Fabric | cube 8k place | 473 | 328 | 13,021 | 13,298 | 46 / 16 |
| Fabric | cube 8k break | 430 | 313 | 13,793 | 173,252 | 120 / 8,017 |

Reading: a break sends one block update per block with the original (8,017 packets, 173 KB for 8k); ours sends 43-120 packets and 13 KB. Placing is a tie on S2C. C2S is slightly lower with the original (0.3 KB vs 0.4-0.5 KB): both are now a constant-size request, ours is about 140 bytes larger.

## Client frames

Median FPS in the dev client (uncapped, tiny scene: compare ratios, not absolute values). Preview = build preview visible before the click; placing = the second after the click.

| Loader | Scenario | Preview FPS ours | Preview FPS orig. | Placing FPS ours | Placing FPS orig. | Worst frame ours / orig. (ms) |
|---|---|---:|---:|---:|---:|---:|
| NeoForge | floor 1k place | 611 | 399 | 4,738 | 6,264 | 3.5 / 2.7 |
| NeoForge | floor 1k place (survival) | 582 | 382 | 3,580 | 4,771 | 3.7 / 2.6 |
| NeoForge | floor 1k break | 1,111 | 1,304 | 4,983 | 1,938 | 2.5 / 17.1 |
| NeoForge | cube 8k place | 1,832 | 173 | 5,047 | 5,693 | 2.2 / 6.0 |
| NeoForge | cube 8k break | 1,000 | 208 | 5,334 | 1,371 | 2.8 / 135.0 |
| Fabric | floor 1k place | 687 | 441 | 4,788 | 6,422 | 3.3 / 2.8 |
| Fabric | floor 1k place (survival) | 634 | 422 | 3,637 | 4,794 | 3.7 / 2.5 |
| Fabric | floor 1k break | 1,140 | 1,380 | 5,139 | 1,769 | 2.5 / 16.1 |
| Fabric | cube 8k place | 1,912 | 189 | 5,140 | 5,772 | 2.3 / 5.7 |
| Fabric | cube 8k break | 1,029 | 224 | 5,499 | 1,539 | 2.9 / 128.3 |

Reading: preview FPS is not comparable, because ours caps ghost blocks at 4,096 (outline or bounding box above 4,096 / 16,384) while the original draws every block; the preview columns only show how each mod behaves. Placing FPS is higher with the original on floor places (about 1.3x on both loaders) and much higher with ours after an 8k break on NeoForge and Fabric (5,300-5,500 vs 1,370-1,540). The idle FPS (no build visible) differs by under 10 % in every pair.

## Server heap (after a full GC)

| Loader | Scenario | Heap ours (MiB) | Heap orig. (MiB) |
|---|---|---:|---:|
| NeoForge | floor 1k place | 222.8 | 266.1 |
| NeoForge | floor 1k place (survival) | 223.8 | 273.1 |
| NeoForge | floor 1k break | 224.0 | 266.1 |
| NeoForge | cube 8k place | 223.8 | 266.7 |
| NeoForge | cube 8k break | 224.7 | 267.4 |
| Fabric | floor 1k place | 241.3 | 287.2 |
| Fabric | floor 1k place (survival) | 242.5 | 294.2 |
| Fabric | floor 1k break | 241.4 | 287.3 |
| Fabric | cube 8k place | 242.3 | 287.8 |
| Fabric | cube 8k break | 243.2 | 288.6 |

# Extreme test

Cube 30k = 29,791 blocks, cube 97k = 46x46x46 = 97,336 blocks (both mods allow 100,000 at most). Undo = a 30k build followed by the mod's own undo action; only the undo is measured.

## Speed and server lag

| Loader | Scenario | Done ours | Done orig. | Visible ours | Visible orig. | Peak tick ours | Peak tick orig. | Ticks ours / orig. |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| NeoForge | cube 30k place | 1,017 | 61 | 1,050 | 85 | 4.3 | 43.0 | 16 / 2 |
| NeoForge | cube 30k break | 765 | 70 | 798 | 543 | 6.3 | 50.7 | 16 / 2 |
| NeoForge | cube 30k undo | 717 | 33 | 750 | 61 | 3.5 | 28.0 | 16 / 2 |
| NeoForge | cube 97k place | 2,664 | 156 | 2,696 | 232 | 4.6 | 148.4 | 49 / 2 |
| NeoForge | cube 97k break | 2,415 | 177 | 2,447 | 1,972 | 15.0 | 168.5 | 49 / 2 |
| Fabric | cube 30k place | 957 | 64 | 1,048 | 88 | 3.7 | 36.7 | 16 / 2 |
| Fabric | cube 30k break | 758 | 70 | 849 | 533 | 5.4 | 49.3 | 16 / 2 |
| Fabric | cube 30k undo | 709 | 30 | 799 | 56 | 3.5 | 24.5 | 16 / 2 |
| Fabric | cube 97k place | 2,608 | 158 | 2,698 | 236 | 4.3 | 149.0 | 49 / 2 |
| Fabric | cube 97k break | 2,408 | 168 | 2,497 | 1,910 | 15.9 | 160.1 | 49 / 2 |

Reading: this is the original's problem and its strength at once. It builds 97,336 blocks in two ticks, the first of which takes 148-149 ms (placing) or 160-169 ms (breaking): three times the 50 ms budget, and the next tick starts up to 187 ms late. Ours spreads the build over 49 ticks (2,048 blocks per tick), so no tick is longer than 4-5 ms (place) or 15-16 ms (break; breaking also updates the neighbours), at the price of 2.4-2.7 s until the build is complete. At 30k blocks the original's peak tick is 37-51 ms, still within a tick; ours 3.5-6.3 ms. Undo of a 30k build is the same pattern (28 ms in one tick vs 3.5 ms over 16 ticks, 33 ms vs 717 ms until done).

## Network

| Loader | Scenario | C2S bytes ours | C2S bytes orig. | S2C bytes ours | S2C bytes orig. | S2C packets ours / orig. |
|---|---|---:|---:|---:|---:|---:|
| NeoForge | cube 30k place | 495 | 339 | 47,157 | 51,819 | 118 / 21 |
| NeoForge | cube 30k break | 462 | 313 | 46,712 | 647,366 | 115 / 29,812 |
| NeoForge | cube 30k undo | 166 | 111 | 46,452 | 51,429 | 102 / 17 |
| NeoForge | cube 97k place | 551 | 328 | 149,442 | 169,737 | 603 / 44 |
| NeoForge | cube 97k break | 502 | 257 | 147,748 | 2,115,505 | 601 / 97,381 |
| Fabric | cube 30k place | 495 | 339 | 46,930 | 51,644 | 116 / 21 |
| Fabric | cube 30k break | 463 | 313 | 47,484 | 647,191 | 193 / 29,812 |
| Fabric | cube 30k undo | 155 | 111 | 46,344 | 51,354 | 101 / 17 |
| Fabric | cube 97k place | 523 | 328 | 149,168 | 169,573 | 601 / 44 |
| Fabric | cube 97k break | 498 | 257 | 148,459 | 2,115,319 | 679 / 97,381 |

Reading: a 97k break is 2.1 MB and 97,381 packets with the original and 148 KB, 600-680 packets with ours (14x). Placing is a tie (170 KB vs 149 KB, ours 12 % lower at 97k). C2S bytes are 0.3 KB (original) vs 0.5 KB (ours).

## Client frames

| Loader | Scenario | Preview FPS ours | Preview FPS orig. | Placing FPS ours | Placing FPS orig. | Worst frame ours / orig. (ms) |
|---|---|---:|---:|---:|---:|---:|
| NeoForge | cube 30k place | 5,151 | 67 | 5,368 | 5,387 | 2.4 / 21.1 |
| NeoForge | cube 30k break | 4,757 | 64 | 4,776 | 1,025 | 3.4 / 487.0 |
| NeoForge | cube 30k undo | 0 | 0 | 5,449 | 5,592 | 2.6 / 25.7 |
| NeoForge | cube 97k place | 5,174 | 19 | 5,704 | 5,208 | 5.5 / 70.8 |
| NeoForge | cube 97k break | 4,129 | 17 | 4,435 | 367 | 5.1 / 1,868.1 |
| Fabric | cube 30k place | 5,391 | 73 | 5,491 | 5,343 | 2.5 / 22.5 |
| Fabric | cube 30k break | 4,909 | 69 | 5,049 | 1,081 | 2.6 / 474.0 |
| Fabric | cube 30k undo | 0 | 0 | 5,674 | 5,569 | 2.4 / 24.7 |
| Fabric | cube 97k place | 5,089 | 21 | 5,840 | 5,213 | 6.0 / 70.5 |
| Fabric | cube 97k break | 4,151 | 19 | 4,650 | 399 | 5.1 / 1,806.5 |

Reading: preview FPS is not comparable: ours caps ghost blocks at 4,096 (outline or bounding box above 4,096 / 16,384), so its preview is far cheaper by design than the original's full ghost preview. The 30k undo has no preview (it is not a click sequence). After a 97k break the original's client drops to 370-400 FPS with a worst frame of about 1.8 s; ours stays at about 4,400-4,650 FPS, worst frame 5 ms.

## Server heap (after a full GC)

| Loader | Scenario | Heap ours (MiB) | Heap orig. (MiB) |
|---|---|---:|---:|
| NeoForge | cube 30k place | 223.6 | 270.2 |
| NeoForge | cube 30k break | 223.6 | 272.9 |
| NeoForge | cube 30k undo | 223.8 | 294.3 |
| NeoForge | cube 97k place | 223.5 | 281.9 |
| NeoForge | cube 97k break | 223.5 | 290.5 |
| Fabric | cube 30k place | 242.1 | 291.3 |
| Fabric | cube 30k break | 242.3 | 294.0 |
| Fabric | cube 30k undo | 242.3 | 315.7 |
| Fabric | cube 97k place | 243.0 | 303.0 |
| Fabric | cube 97k break | 242.1 | 311.6 |

Ours is 40-70 MiB lower on both loaders and does not grow with the build; the original grows by 8-9 MiB per 97k operation.

# Preview with the cap raised (fair-preview run)

The preview FPS of ours is **not like-for-like** with the original: ours draws at most `GHOST_LIMIT = 4096` ghost blocks (`PreviewRules.java`) and an outline or bounding box above that (`CLUSTER_LIMIT = 16384`); the original draws every ghost block. To check whether the cap was the only reason, the cube scenarios were run again with ours at `maxBlockPreviews = 100000` (raw summary: [`data-fairpreview/summary.md`](data-fairpreview/summary.md), ours only). **The raised setting changed nothing:** the hard limits 4,096 and 16,384 stay in force, so ours still shows an outline above those sizes. The differences between the two ours columns are run-to-run noise (about 10 %).

Each cell: idle FPS / preview FPS / preview p99 (ms) / placing FPS / placing max (ms). Medians of 5 runs.

| Scenario | Loader | Ours, default cap | Ours, cap 100000 | Original |
|---|---|---|---|---|
| cube_8k_place | fabric | 6209 / 1912 / 1.6 / 5140 / 2.3 | 5837 / 1843 / 1.7 / 4593 / 2.8 | 6630 / 189 / 6.8 / 5772 / 5.7 |
| cube_8k_place | neoforge | 6146 / 1832 / 1.6 / 5047 / 2.2 | 4938 / 1749 / 1.7 / 4290 / 3.4 | 6660 / 173 / 7.2 / 5693 / 6 |
| cube_8k_break | fabric | 5451 / 1029 / 2.3 / 5499 / 2.9 | 5041 / 1001 / 2.4 / 4915 / 3 | 5711 / 224 / 5.5 / 1539 / 128 |
| cube_8k_break | neoforge | 5355 / 1000 / 2.3 / 5334 / 2.8 | 4481 / 892 / 2.7 / 4647 / 3.4 | 5561 / 208 / 5.8 / 1371 / 135 |
| cube_30k_place | fabric | 5817 / 5391 / 0.3 / 5491 / 2.5 | 5204 / 4810 / 0.4 / 4948 / 2.4 | 5977 / 73.5 / 15.8 / 5343 / 22.5 |
| cube_30k_place | neoforge | 5410 / 5151 / 0.3 / 5368 / 2.4 | 5179 / 4745 / 0.5 / 4724 / 3.1 | 5932 / 67.1 / 16.5 / 5387 / 21.1 |
| cube_30k_break | fabric | 5558 / 4909 / 0.3 / 5049 / 2.6 | 4908 / 4393 / 0.5 / 4476 / 3 | 5567 / 68.8 / 16.6 / 1081 / 474 |
| cube_30k_break | neoforge | 5359 / 4757 / 0.4 / 4776 / 3.4 | 4382 / 3899 / 0.7 / 3996 / 3.7 | 5675 / 63.6 / 17.8 / 1025 / 487 |
| cube_97k_place | fabric | 5449 / 5089 / 0.3 / 5840 / 6 | 4804 / 4534 / 0.5 / 4925 / 5.7 | 5738 / 21.4 / 51.5 / 5213 / 70.5 |
| cube_97k_place | neoforge | 5320 / 5174 / 0.3 / 5704 / 5.5 | 4732 / 4205 / 0.5 / 4937 / 6.6 | 5613 / 19.3 / 56 / 5208 / 70.8 |
| cube_97k_break | fabric | 5999 / 4151 / 0.4 / 4650 / 5.1 | 5454 / 4055 / 0.5 / 4403 / 5.7 | 6443 / 19.3 / 59.2 / 399 / 1806 |
| cube_97k_break | neoforge | 6084 / 4129 / 0.4 / 4435 / 5.1 | 5291 / 3878 / 0.5 / 4085 / 6.2 | 6523 / 16.8 / 64.8 / 367 / 1868 |

- Preview FPS of ours is about 1,000-1,900 at 8k and 3,900-5,200 at 30k and 97k, against 17-224 for the original. **Not like-for-like: ours draws an outline, the original draws every ghost block.** The original's number falls because it recomputes and draws the whole preview every frame.
- **Like-for-like** (1k floor, under 4,096, so both draw all ghost blocks): ours is about 1.5x the preview FPS on a floor place (687 vs 441 Fabric, 611 vs 399 NeoForge) and a tie to slightly lower on a floor break (1,140 vs 1,380 Fabric, 1,111 vs 1,304 NeoForge).
- Not affected by the cap: placing FPS and worst frame after a place or break (ours 2-7 ms, the original up to 1.9 s after a 97k break).

# Startup and size

Median of 5 starts, process start to the "Done" line; heap after a full GC.

| Loader | Mods | Start to Done (ms) | Heap after startup (MiB) |
|---|---|---:|---:|
| NeoForge | none | 7,989 | 157.5 |
| NeoForge | original | 8,167 | 158.0 |
| NeoForge | ours | 8,173 | 166.7 |
| Fabric | none | 7,085 | 177.0 |
| Fabric | original | 6,976 | 177.2 |
| Fabric | ours | 7,156 | 176.5 |

All differences are inside the run-to-run spread of about 0.5-1 s. Jar size: ours 1,198,935 (NeoForge) and 1,222,235 (Fabric) bytes, original 958,842 bytes (about 25 % more, for the extra items, modes and art).

# Feature checklist

Pass/fail measured in the game by the harness (`run-bench.ps1 -Checklist`), same checks for both mods and loaders.

| Check | Ours NeoForge | Ours Fabric | Original NeoForge | Original Fabric |
|---|:--:|:--:|:--:|:--:|
| 10 shared build modes (Line, Wall, Floor, Cube, Diagonal Line/Wall, Slope Floor, Circle, Cylinder, Sphere) | pass | pass | pass | pass |
| Pyramid, Cone, Terrain Mound build modes | pass | pass | fail | fail |
| Line thickness option | pass | pass | fail | fail |
| Adventure mode: building refused | pass | pass | fail | fail |
| Other mod cancels block break event | pass | pass | fail | fail |
| Other mod cancels block place event | pass | not tested (no Fabric place event) | fail | not tested |
| Survival undo/redo refunds items | inconclusive | inconclusive | inconclusive | inconclusive |

Survival undo/redo: in all four configs the harness saw no change after the undo key press (the key needs Ctrl held), so this check says nothing about either mod. Details per check (blocks placed etc.) are in [data/summary.md](data/summary.md) and the checklist-*.jsonl files.

# Where the original wins

1. **Time until a placed or broken build exists:** 71-77 ms for 1k to 8k blocks, 156-177 ms for 97k, 30-33 ms for a 30k undo. Ours: 255-470 ms (1k to 8k), 2.4-2.7 s (97k), 717 ms (30k undo). The cause is deliberate: ours builds 2,048 blocks per tick so that no tick is long.
2. **Breaks become visible sooner on the client:** 177-182 ms vs 247-297 ms (8k), 533-543 ms vs 798-849 ms (30k), 1.9-2.0 s vs 2.4-2.5 s (97k).
3. **Client to server traffic:** 0.25-0.34 KB for any build vs 0.38-0.55 KB with ours (both constant, ours about 140 bytes more).
4. **Placing FPS right after a floor place:** about 1.3x higher with the original.
5. **Heap after NeoForge startup:** 158.0 vs 166.7 MiB (Fabric: equal).
6. **Jar size:** ours is about 25 % larger.

# Fairness notes

- Both mods ran on the same hardware, world, scenarios and harness code; only the mod-specific build mode selection differs (`ModAdapter`).
- Both mods run at their defaults, with one change: the original's creative build limit (default 50,000, hard maximum 100,000) is raised to 100,000 in its world config so that the 97k cube is allowed; ours already allows 100,000. Our survival floor needs power level 3, which the harness sets. Block interaction range was set to 64 for both.
- Dev client against production dedicated servers, one client at a time, muted on a second monitor. FPS values are of an uncapped dev client with a tiny scene and are only comparable within a table.
- Ours is "build everything on the server over several ticks" (2,048 blocks per tick); that is the cause of both the low peak tick and the later completion. Both numbers are real, neither is hidden.
- The original is one jar for both loaders; ours are two jars. The original has no Fabric place event, so that check was not run for Fabric.

# What could not be measured

- Survival breaking (the original only breaks player-placed blocks in survival, ours has balanced breaking: not comparable).
- Survival undo/redo refunds (the harness cannot hold Ctrl; the 30k undo above uses each mod's own undo action in creative).
- Bedrock handling and spawn protection (not covered by the harness).
- Multiplayer over a real network (all traffic is on localhost; byte counts are wire bytes after compression, so they hold, latency would not).
- GPU/render cost of the preview in a normal (vsync-limited) client.
