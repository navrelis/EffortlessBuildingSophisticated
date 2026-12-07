## Normal test

#### Speed and server lag

| Loader | Scenario | Mod | Complete | Blocks changed | Server done (ms) | Visible on client (ms) | Peak tick (ms) | Mean tick (ms) | Server work (ms) | Ticks | Max tick interval (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| fabric | floor_1k_place | original | 1/1 | 1024 | 47 | 88 | 4.2 | 2.5 | 5 | 2 | 52.2 |
| fabric | floor_1k_place | ours | 1/1 | 1024 | 277 | 346 | 1.8 | 1.1 | 2.3 | 2 | 50.2 |
| neoforge | cube_8k_break | original | 5/5 | 8000 | 87 | 207 | 23.7 | 12.2 | 24.4 | 2 | 50.9 |
| neoforge | cube_8k_break | ours | 5/5 | 8000 | 92 | 103 | 15.1 | 7.9 | 15.8 | 2 | 50.9 |
| neoforge | cube_8k_place | original | 5/5 | 8000 | 81 | 127 | 23.1 | 12.1 | 24.2 | 2 | 51 |
| neoforge | cube_8k_place | ours | 5/5 | 8000 | 261 | 297 | 14.2 | 7.5 | 15 | 2 | 48.2 |
| neoforge | floor_1k_break | original | 5/5 | 1024 | 98 | 158 | 4.3 | 2.8 | 5.6 | 2 | 51 |
| neoforge | floor_1k_break | ours | 5/5 | 1024 | 94 | 99 | 3.4 | 2.2 | 4.4 | 2 | 50.3 |
| neoforge | floor_1k_place | original | 5/5 | 1024 | 91 | 140 | 3.7 | 2.1 | 4.3 | 2 | 51.2 |
| neoforge | floor_1k_place | ours | 5/5 | 1024 | 284 | 294 | 2.7 | 1.7 | 3.4 | 2 | 50.5 |
| neoforge | floor_1k_place_survival | original | 5/5 | 1024 | 94 | 138 | 6.5 | 3.9 | 7.8 | 2 | 51.6 |
| neoforge | floor_1k_place_survival | ours | 5/5 | 1024 | 291 | 295 | 4.1 | 2.3 | 4.7 | 2 | 50.5 |

#### Network (whole operation window, wire bytes after compression)

| Loader | Scenario | Mod | C2S bytes | C2S packets | C2S mod bytes | C2S mod packets | S2C bytes | S2C packets | S2C mod packets |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| fabric | floor_1k_place | original | 291 | 10 | 87 | 1 | 1715 | 12 | 0 |
| fabric | floor_1k_place | ours | 438 | 17 | 139 | 2 | 1821 | 21 | 1 |
| neoforge | cube_8k_break | original | 302 | 11 | 69 | 1 | 173427 | 8017 | 0 |
| neoforge | cube_8k_break | ours | 1874 | 19 | 1581 | 2 | 13511 | 26 | 0 |
| neoforge | cube_8k_place | original | 324 | 10 | 95 | 1 | 13484 | 17 | 0 |
| neoforge | cube_8k_place | ours | 1944 | 18 | 1612 | 2 | 13640 | 32 | 0 |
| neoforge | floor_1k_break | original | 254 | 9 | 61 | 1 | 22366 | 1037 | 0 |
| neoforge | floor_1k_break | ours | 459 | 16 | 196 | 2 | 1931 | 18 | 0 |
| neoforge | floor_1k_place | original | 280 | 9 | 87 | 1 | 1879 | 12 | 0 |
| neoforge | floor_1k_place | ours | 511 | 16 | 222 | 2 | 1992 | 23 | 0 |
| neoforge | floor_1k_place_survival | original | 287 | 9 | 87 | 1 | 2027 | 29 | 0 |
| neoforge | floor_1k_place_survival | ours | 513 | 16 | 222 | 2 | 2120 | 38 | 0 |

#### Client frames

| Loader | Scenario | Mod | Idle FPS | Preview FPS | Preview p99 (ms) | Placing FPS | Placing p99 (ms) | Placing max (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|
| fabric | floor_1k_place | original | 6364 | 376 | 4.8 | 5177 | 0.7 | 5 |
| fabric | floor_1k_place | ours | 6111 | 630 | 3 | 4470 | 1.6 | 22.7 |
| neoforge | cube_8k_break | original | 3244 | 146 | 11.2 | 709 | 8.6 | 152.6 |
| neoforge | cube_8k_break | ours | 1599 | 577 | 6.1 | 1510 | 2.8 | 18.2 |
| neoforge | cube_8k_place | original | 1862 | 110 | 19.2 | 2407 | 2.4 | 21.4 |
| neoforge | cube_8k_place | ours | 2733 | 692 | 7.6 | 2497 | 2.6 | 22.3 |
| neoforge | floor_1k_break | original | 2880 | 644 | 4.3 | 1093 | 5.1 | 22.7 |
| neoforge | floor_1k_break | ours | 2193 | 1388 | 3 | 2066 | 4.7 | 7.7 |
| neoforge | floor_1k_place | original | 2769 | 213 | 11.3 | 3005 | 1.8 | 17.2 |
| neoforge | floor_1k_place | ours | 2222 | 350 | 9.3 | 2430 | 2.7 | 5.7 |
| neoforge | floor_1k_place_survival | original | 1587 | 267 | 7.8 | 1769 | 3.5 | 17.5 |
| neoforge | floor_1k_place_survival | ours | 1865 | 356 | 9.4 | 2275 | 2.8 | 7.8 |

#### Server heap (after full GC)

| Loader | Scenario | Mod | Before op (MiB) | After op (MiB) |
|---|---|---|---:|---:|
| fabric | floor_1k_place | original | 220.9 | 221 |
| fabric | floor_1k_place | ours | 222.1 | 222.2 |
| neoforge | cube_8k_break | original | 214.6 | 215.3 |
| neoforge | cube_8k_break | ours | 216 | 216.8 |
| neoforge | cube_8k_place | original | 214.8 | 214.6 |
| neoforge | cube_8k_place | ours | 215.2 | 216 |
| neoforge | floor_1k_break | original | 213.7 | 213.8 |
| neoforge | floor_1k_break | ours | 215.1 | 215.3 |
| neoforge | floor_1k_place | original | 213.6 | 213.7 |
| neoforge | floor_1k_place | ours | 215 | 215.1 |
| neoforge | floor_1k_place_survival | original | 220.8 | 220.9 |
| neoforge | floor_1k_place_survival | ours | 222.8 | 222.9 |

## Extreme test

#### Speed and server lag

| Loader | Scenario | Mod | Complete | Blocks changed | Server done (ms) | Visible on client (ms) | Peak tick (ms) | Mean tick (ms) | Server work (ms) | Ticks | Max tick interval (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| fabric | cube_97k_place | original | 1/1 | 97336 | 190 | 260 | 182.5 | 91.5 | 183 | 2 | 186 |
| fabric | cube_97k_place | ours | 1/1 | 97336 | 2629 | 2697 | 6.6 | 2.5 | 120.9 | 49 | 51.5 |
| neoforge | cube_30k_break | original | 5/5 | 29791 | 94 | 565 | 80.7 | 40.9 | 81.7 | 2 | 91 |
| neoforge | cube_30k_break | ours | 5/5 | 29791 | 99 | 141 | 52.3 | 26.5 | 53 | 2 | 64.3 |
| neoforge | cube_30k_place | original | 5/5 | 29791 | 84 | 113 | 65.9 | 33.3 | 66.7 | 2 | 73 |
| neoforge | cube_30k_place | ours | 5/5 | 29791 | 324 | 364 | 48.2 | 24.5 | 48.9 | 2 | 54.5 |

#### Network (whole operation window, wire bytes after compression)

| Loader | Scenario | Mod | C2S bytes | C2S packets | C2S mod bytes | C2S mod packets | S2C bytes | S2C packets | S2C mod packets |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| fabric | cube_97k_place | original | 328 | 11 | 95 | 1 | 169584 | 45 | 0 |
| fabric | cube_97k_place | ours | 523 | 21 | 143 | 2 | 149166 | 601 | 1 |
| neoforge | cube_30k_break | original | 302 | 11 | 69 | 1 | 647366 | 29812 | 0 |
| neoforge | cube_30k_break | ours | 9172 | 19 | 8879 | 2 | 51630 | 30 | 0 |
| neoforge | cube_30k_place | original | 335 | 11 | 95 | 1 | 51819 | 21 | 0 |
| neoforge | cube_30k_place | ours | 9238 | 18 | 8919 | 2 | 51925 | 32 | 0 |

#### Client frames

| Loader | Scenario | Mod | Idle FPS | Preview FPS | Preview p99 (ms) | Placing FPS | Placing p99 (ms) | Placing max (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|
| fabric | cube_97k_place | original | 5349 | 20 | 69.2 | 4290 | 0.6 | 67.9 |
| fabric | cube_97k_place | ours | 4791 | 4409 | 0.5 | 5117 | 0.5 | 18.4 |
| neoforge | cube_30k_break | original | 2792 | 37 | 59.8 | 611 | 3.4 | 530.9 |
| neoforge | cube_30k_break | ours | 2874 | 498 | 8.2 | 2243 | 2 | 35.1 |
| neoforge | cube_30k_place | original | 3198 | 44 | 37.8 | 3154 | 1.2 | 23.6 |
| neoforge | cube_30k_place | ours | 2489 | 345 | 18.5 | 2009 | 3 | 25.7 |

#### Server heap (after full GC)

| Loader | Scenario | Mod | Before op (MiB) | After op (MiB) |
|---|---|---|---:|---:|
| fabric | cube_97k_place | original | 221 | 229.8 |
| fabric | cube_97k_place | ours | 222.2 | 232.4 |
| neoforge | cube_30k_break | original | 218.1 | 220.8 |
| neoforge | cube_30k_break | ours | 219.8 | 222.8 |
| neoforge | cube_30k_place | original | 215.3 | 218.1 |
| neoforge | cube_30k_place | ours | 216.8 | 219.8 |

## Startup

| Loader | Mods | Runs | Process start to "Done" (ms) | Server "Done (s)" | Heap after startup (MiB) |
|---|---|---:|---:|---:|---:|
| fabric | none | 5 | 9004 | 0.37 | 177 |
| fabric | original | 5 | 8467 | 0.33 | 176.6 |
| fabric | ours | 5 | 8774 | 0.32 | 177.2 |
| neoforge | none | 5 | 8798 | 0.3 | 155.4 |
| neoforge | original | 5 | 10352 | 0.34 | 158 |
| neoforge | ours | 5 | 9212 | 0.32 | 167.6 |

## Feature checklist

| Check | fabric-original | fabric-ours | neoforge-original | neoforge-ours |
|---|---|---|---|---|
| build_mode.LINE | pass | pass | pass | pass |
| build_mode.WALL | pass | pass | pass | pass |
| build_mode.FLOOR | pass | pass | pass | pass |
| build_mode.CUBE | pass | pass | pass | pass |
| build_mode.DIAGONAL_LINE | pass | pass | pass | pass |
| build_mode.DIAGONAL_WALL | pass | pass | pass | pass |
| build_mode.SLOPE_FLOOR | pass | pass | pass | pass |
| build_mode.CIRCLE | pass | pass | pass | pass |
| build_mode.CYLINDER | pass | pass | pass | pass |
| build_mode.SPHERE | pass | pass | pass | pass |
| build_mode.PYRAMID | FAIL | pass | FAIL | pass |
| build_mode.CONE | FAIL | pass | FAIL | pass |
| build_mode.TERRAIN_MOUND | FAIL | pass | FAIL | pass |
| line_thickness_option | FAIL | pass | FAIL | pass |
| adventure_mode_refused | FAIL | pass | FAIL | pass |
| break_event_cancel_respected | FAIL | pass | FAIL | pass |
| survival_undo_redo_refund | FAIL | FAIL | FAIL | FAIL |
| place_event_cancel_respected | n/a | n/a | FAIL | pass |

