## Normal test

#### Speed and server lag

| Loader | Scenario | Mod | Complete | Blocks changed | Server done (ms) | Visible on client (ms) | Peak tick (ms) | Mean tick (ms) | Server work (ms) | Ticks | Max tick interval (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| fabric | cube_8k_break | original | 5/5 | 8000 | 70 | 177 | 13.4 | 6.9 | 13.7 | 2 | 50.1 |
| fabric | cube_8k_break | ours | 5/5 | 8000 | 207 | 297 | 3.7 | 2.5 | 12.4 | 5 | 51 |
| fabric | cube_8k_place | original | 5/5 | 8000 | 72 | 88 | 14.2 | 7.2 | 14.5 | 2 | 51.1 |
| fabric | cube_8k_place | ours | 5/5 | 8000 | 408 | 498 | 4.1 | 2.1 | 10.6 | 5 | 51.1 |
| fabric | floor_1k_break | original | 5/5 | 1024 | 79 | 99 | 2.5 | 1.4 | 2.9 | 2 | 50.7 |
| fabric | floor_1k_break | ours | 5/5 | 1024 | 55 | 97 | 2.3 | 1.3 | 2.7 | 2 | 50.8 |
| fabric | floor_1k_place | original | 5/5 | 1024 | 75 | 94 | 1.9 | 1.2 | 2.5 | 2 | 50.1 |
| fabric | floor_1k_place | ours | 5/5 | 1024 | 256 | 347 | 1.4 | 0.9 | 1.7 | 2 | 50.8 |
| fabric | floor_1k_place_survival | original | 5/5 | 1024 | 76 | 94 | 2.5 | 1.4 | 2.8 | 2 | 50.3 |
| fabric | floor_1k_place_survival | ours | 5/5 | 1024 | 255 | 345 | 1.8 | 1.1 | 2.1 | 2 | 50.8 |
| neoforge | cube_8k_break | original | 5/5 | 8000 | 71 | 182 | 14.5 | 7.4 | 14.8 | 2 | 50.6 |
| neoforge | cube_8k_break | ours | 5/5 | 8000 | 214 | 247 | 3.9 | 2.5 | 12.5 | 5 | 51.1 |
| neoforge | cube_8k_place | original | 5/5 | 8000 | 71 | 86 | 12.8 | 6.6 | 13.1 | 2 | 50.6 |
| neoforge | cube_8k_place | ours | 5/5 | 8000 | 467 | 499 | 4.3 | 2.4 | 12.1 | 5 | 51 |
| neoforge | floor_1k_break | original | 5/5 | 1024 | 82 | 98 | 2.9 | 1.6 | 3.2 | 2 | 50.5 |
| neoforge | floor_1k_break | ours | 5/5 | 1024 | 63 | 98 | 2.4 | 1.4 | 2.7 | 2 | 50.6 |
| neoforge | floor_1k_place | original | 5/5 | 1024 | 77 | 93 | 2.2 | 1.4 | 2.7 | 2 | 51.1 |
| neoforge | floor_1k_place | ours | 5/5 | 1024 | 312 | 346 | 1.7 | 1 | 2 | 2 | 51.1 |
| neoforge | floor_1k_place_survival | original | 5/5 | 1024 | 79 | 94 | 3.5 | 1.9 | 3.8 | 2 | 50.6 |
| neoforge | floor_1k_place_survival | ours | 5/5 | 1024 | 314 | 347 | 2.5 | 1.4 | 2.8 | 2 | 50.6 |

#### Network (whole operation window, wire bytes after compression)

| Loader | Scenario | Mod | C2S bytes | C2S packets | C2S mod bytes | C2S mod packets | S2C bytes | S2C packets | S2C mod packets |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| fabric | cube_8k_break | original | 313 | 12 | 69 | 1 | 173252 | 8017 | 0 |
| fabric | cube_8k_break | ours | 430 | 18 | 142 | 2 | 13793 | 120 | 1 |
| fabric | cube_8k_place | original | 328 | 11 | 95 | 1 | 13298 | 16 | 0 |
| fabric | cube_8k_place | ours | 473 | 19 | 142 | 2 | 13021 | 46 | 1 |
| fabric | floor_1k_break | original | 254 | 9 | 61 | 1 | 22180 | 1036 | 0 |
| fabric | floor_1k_break | ours | 384 | 16 | 139 | 2 | 2419 | 71 | 1 |
| fabric | floor_1k_place | original | 280 | 9 | 87 | 1 | 1704 | 12 | 0 |
| fabric | floor_1k_place | ours | 427 | 16 | 139 | 2 | 1831 | 21 | 1 |
| fabric | floor_1k_place_survival | original | 291 | 10 | 87 | 1 | 1849 | 28 | 0 |
| fabric | floor_1k_place_survival | ours | 427 | 16 | 139 | 2 | 1966 | 37 | 1 |
| neoforge | cube_8k_break | original | 313 | 12 | 69 | 1 | 173427 | 8017 | 0 |
| neoforge | cube_8k_break | ours | 434 | 19 | 142 | 2 | 13076 | 43 | 1 |
| neoforge | cube_8k_place | original | 328 | 11 | 95 | 1 | 13473 | 16 | 0 |
| neoforge | cube_8k_place | ours | 476 | 19 | 142 | 2 | 13221 | 49 | 1 |
| neoforge | floor_1k_break | original | 254 | 9 | 61 | 1 | 22311 | 1035 | 0 |
| neoforge | floor_1k_break | ours | 384 | 16 | 139 | 2 | 1945 | 19 | 1 |
| neoforge | floor_1k_place | original | 280 | 9 | 87 | 1 | 1879 | 12 | 0 |
| neoforge | floor_1k_place | ours | 427 | 16 | 139 | 2 | 1986 | 22 | 1 |
| neoforge | floor_1k_place_survival | original | 291 | 10 | 87 | 1 | 2025 | 28 | 0 |
| neoforge | floor_1k_place_survival | ours | 427 | 16 | 139 | 2 | 2139 | 38 | 1 |

#### Client frames

| Loader | Scenario | Mod | Idle FPS | Preview FPS | Preview p99 (ms) | Placing FPS | Placing p99 (ms) | Placing max (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|
| fabric | cube_8k_break | original | 5711 | 224 | 5.5 | 1539 | 4.3 | 128.3 |
| fabric | cube_8k_break | ours | 5451 | 1029 | 2.3 | 5499 | 0.8 | 2.9 |
| fabric | cube_8k_place | original | 6630 | 189 | 6.8 | 5772 | 0.3 | 5.7 |
| fabric | cube_8k_place | ours | 6209 | 1912 | 1.6 | 5140 | 0.5 | 2.3 |
| fabric | floor_1k_break | original | 6636 | 1380 | 1.4 | 1769 | 1.4 | 16.1 |
| fabric | floor_1k_break | ours | 6243 | 1140 | 1.9 | 5139 | 0.8 | 2.5 |
| fabric | floor_1k_place | original | 6453 | 441 | 3.1 | 6422 | 0.3 | 2.8 |
| fabric | floor_1k_place | ours | 6122 | 687 | 2.8 | 4788 | 1.4 | 3.3 |
| fabric | floor_1k_place_survival | original | 3814 | 422 | 3.2 | 4794 | 0.4 | 2.5 |
| fabric | floor_1k_place_survival | ours | 3612 | 634 | 2.8 | 3637 | 1.5 | 3.7 |
| neoforge | cube_8k_break | original | 5561 | 208 | 5.8 | 1371 | 4.6 | 135 |
| neoforge | cube_8k_break | ours | 5355 | 1000 | 2.3 | 5334 | 0.9 | 2.8 |
| neoforge | cube_8k_place | original | 6660 | 173 | 7.2 | 5693 | 0.3 | 6 |
| neoforge | cube_8k_place | ours | 6146 | 1832 | 1.6 | 5047 | 0.5 | 2.2 |
| neoforge | floor_1k_break | original | 6375 | 1304 | 1.5 | 1938 | 1.3 | 17.1 |
| neoforge | floor_1k_break | ours | 6117 | 1111 | 1.9 | 4983 | 0.9 | 2.5 |
| neoforge | floor_1k_place | original | 6457 | 399 | 3.3 | 6264 | 0.3 | 2.7 |
| neoforge | floor_1k_place | ours | 5936 | 611 | 2.9 | 4738 | 1.6 | 3.5 |
| neoforge | floor_1k_place_survival | original | 3822 | 382 | 3.4 | 4771 | 0.4 | 2.6 |
| neoforge | floor_1k_place_survival | ours | 3661 | 582 | 3 | 3580 | 1.7 | 3.7 |

#### Server heap (after full GC)

| Loader | Scenario | Mod | Before op (MiB) | After op (MiB) |
|---|---|---|---:|---:|
| fabric | cube_8k_break | original | 287.9 | 288.6 |
| fabric | cube_8k_break | ours | 242.3 | 243.2 |
| fabric | cube_8k_place | original | 287.3 | 287.8 |
| fabric | cube_8k_place | ours | 241.4 | 242.3 |
| fabric | floor_1k_break | original | 287.2 | 287.3 |
| fabric | floor_1k_break | ours | 241.3 | 241.4 |
| fabric | floor_1k_place | original | 289.7 | 287.2 |
| fabric | floor_1k_place | ours | 242.2 | 241.3 |
| fabric | floor_1k_place_survival | original | 294.1 | 294.2 |
| fabric | floor_1k_place_survival | ours | 242.3 | 242.5 |
| neoforge | cube_8k_break | original | 266.7 | 267.4 |
| neoforge | cube_8k_break | ours | 223.8 | 224.7 |
| neoforge | cube_8k_place | original | 266.1 | 266.7 |
| neoforge | cube_8k_place | ours | 223 | 223.8 |
| neoforge | floor_1k_break | original | 266 | 266.1 |
| neoforge | floor_1k_break | ours | 222.8 | 224 |
| neoforge | floor_1k_place | original | 268.6 | 266.1 |
| neoforge | floor_1k_place | ours | 223.8 | 222.8 |
| neoforge | floor_1k_place_survival | original | 273 | 273.1 |
| neoforge | floor_1k_place_survival | ours | 223.6 | 223.8 |

## Extreme test

#### Speed and server lag

| Loader | Scenario | Mod | Complete | Blocks changed | Server done (ms) | Visible on client (ms) | Peak tick (ms) | Mean tick (ms) | Server work (ms) | Ticks | Max tick interval (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| fabric | cube_30k_break | original | 5/5 | 29791 | 70 | 533 | 49.3 | 24.8 | 49.7 | 2 | 75 |
| fabric | cube_30k_break | ours | 5/5 | 29791 | 758 | 849 | 5.4 | 2.7 | 43.9 | 16 | 51.4 |
| fabric | cube_30k_place | original | 5/5 | 29791 | 64 | 88 | 36.7 | 18.5 | 37 | 2 | 63.1 |
| fabric | cube_30k_place | ours | 5/5 | 29791 | 957 | 1048 | 3.7 | 2.2 | 34.4 | 16 | 51.6 |
| fabric | cube_30k_undo | original | 5/5 | 29791 | 30 | 56 | 24.5 | 12.4 | 24.8 | 2 | 50.3 |
| fabric | cube_30k_undo | ours | 5/5 | 29791 | 709 | 799 | 3.5 | 2.4 | 39 | 16 | 51.3 |
| fabric | cube_97k_break | original | 5/5 | 97336 | 168 | 1910 | 160.1 | 80.5 | 161 | 2 | 186.7 |
| fabric | cube_97k_break | ours | 5/5 | 97336 | 2408 | 2497 | 15.9 | 2.9 | 143 | 49 | 55.3 |
| fabric | cube_97k_place | original | 5/5 | 97336 | 158 | 236 | 149 | 74.7 | 149.4 | 2 | 161.7 |
| fabric | cube_97k_place | ours | 5/5 | 97336 | 2608 | 2698 | 4.3 | 2.3 | 112.2 | 49 | 51.7 |
| neoforge | cube_30k_break | original | 5/5 | 29791 | 70 | 543 | 50.7 | 25.5 | 51.1 | 2 | 79.1 |
| neoforge | cube_30k_break | ours | 5/5 | 29791 | 765 | 798 | 6.3 | 3 | 47.4 | 16 | 51.5 |
| neoforge | cube_30k_place | original | 5/5 | 29791 | 61 | 85 | 43 | 21.7 | 43.3 | 2 | 62.1 |
| neoforge | cube_30k_place | ours | 5/5 | 29791 | 1017 | 1050 | 4.3 | 2.6 | 41.2 | 16 | 51.5 |
| neoforge | cube_30k_undo | original | 5/5 | 29791 | 33 | 61 | 28 | 14.2 | 28.4 | 2 | 51.1 |
| neoforge | cube_30k_undo | ours | 5/5 | 29791 | 717 | 750 | 3.5 | 2.6 | 41.3 | 16 | 51.4 |
| neoforge | cube_97k_break | original | 5/5 | 97336 | 177 | 1972 | 168.5 | 84.5 | 169 | 2 | 179.1 |
| neoforge | cube_97k_break | ours | 5/5 | 97336 | 2415 | 2447 | 15 | 3.1 | 151.5 | 49 | 51.6 |
| neoforge | cube_97k_place | original | 5/5 | 97336 | 156 | 232 | 148.4 | 74.4 | 148.7 | 2 | 168 |
| neoforge | cube_97k_place | ours | 5/5 | 97336 | 2664 | 2696 | 4.6 | 2.7 | 131.3 | 49 | 51.7 |

#### Network (whole operation window, wire bytes after compression)

| Loader | Scenario | Mod | C2S bytes | C2S packets | C2S mod bytes | C2S mod packets | S2C bytes | S2C packets | S2C mod packets |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| fabric | cube_30k_break | original | 313 | 12 | 69 | 1 | 647191 | 29812 | 0 |
| fabric | cube_30k_break | ours | 463 | 20 | 143 | 2 | 47484 | 193 | 1 |
| fabric | cube_30k_place | original | 339 | 12 | 95 | 1 | 51644 | 21 | 0 |
| fabric | cube_30k_place | ours | 495 | 20 | 143 | 2 | 46930 | 116 | 1 |
| fabric | cube_30k_undo | original | 111 | 4 | 26 | 1 | 51354 | 17 | 0 |
| fabric | cube_30k_undo | ours | 155 | 5 | 42 | 1 | 46344 | 101 | 0 |
| fabric | cube_97k_break | original | 257 | 10 | 69 | 1 | 2115319 | 97381 | 0 |
| fabric | cube_97k_break | ours | 498 | 21 | 143 | 2 | 148459 | 679 | 1 |
| fabric | cube_97k_place | original | 328 | 11 | 95 | 1 | 169573 | 44 | 0 |
| fabric | cube_97k_place | ours | 523 | 21 | 143 | 2 | 149168 | 601 | 1 |
| neoforge | cube_30k_break | original | 313 | 12 | 69 | 1 | 647366 | 29812 | 0 |
| neoforge | cube_30k_break | ours | 462 | 19 | 143 | 2 | 46712 | 115 | 1 |
| neoforge | cube_30k_place | original | 339 | 12 | 95 | 1 | 51819 | 21 | 0 |
| neoforge | cube_30k_place | ours | 495 | 20 | 143 | 2 | 47157 | 118 | 1 |
| neoforge | cube_30k_undo | original | 111 | 4 | 26 | 1 | 51429 | 17 | 0 |
| neoforge | cube_30k_undo | ours | 166 | 6 | 42 | 1 | 46452 | 102 | 0 |
| neoforge | cube_97k_break | original | 257 | 10 | 69 | 1 | 2115505 | 97381 | 0 |
| neoforge | cube_97k_break | ours | 502 | 22 | 143 | 2 | 147748 | 601 | 1 |
| neoforge | cube_97k_place | original | 328 | 11 | 95 | 1 | 169737 | 44 | 0 |
| neoforge | cube_97k_place | ours | 551 | 22 | 143 | 2 | 149442 | 603 | 1 |

#### Client frames

| Loader | Scenario | Mod | Idle FPS | Preview FPS | Preview p99 (ms) | Placing FPS | Placing p99 (ms) | Placing max (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|
| fabric | cube_30k_break | original | 5567 | 69 | 16.6 | 1081 | 2.3 | 474 |
| fabric | cube_30k_break | ours | 5558 | 4909 | 0.3 | 5049 | 0.4 | 2.6 |
| fabric | cube_30k_place | original | 5977 | 73 | 15.8 | 5343 | 0.3 | 22.5 |
| fabric | cube_30k_place | ours | 5817 | 5391 | 0.3 | 5491 | 0.3 | 2.5 |
| fabric | cube_30k_undo | original | 5746 | 0 | 0 | 5569 | 0.3 | 24.7 |
| fabric | cube_30k_undo | ours | 5704 | 0 | 0 | 5674 | 0.3 | 2.4 |
| fabric | cube_97k_break | original | 6443 | 19 | 59.2 | 399 | 3.4 | 1806.5 |
| fabric | cube_97k_break | ours | 5999 | 4151 | 0.4 | 4650 | 0.4 | 5.1 |
| fabric | cube_97k_place | original | 5738 | 21 | 51.5 | 5213 | 0.3 | 70.5 |
| fabric | cube_97k_place | ours | 5449 | 5089 | 0.3 | 5840 | 0.3 | 6 |
| neoforge | cube_30k_break | original | 5675 | 64 | 17.8 | 1025 | 2.5 | 487 |
| neoforge | cube_30k_break | ours | 5359 | 4757 | 0.4 | 4776 | 0.4 | 3.4 |
| neoforge | cube_30k_place | original | 5932 | 67 | 16.5 | 5387 | 0.4 | 21.1 |
| neoforge | cube_30k_place | ours | 5410 | 5151 | 0.3 | 5368 | 0.3 | 2.4 |
| neoforge | cube_30k_undo | original | 5941 | 0 | 0 | 5592 | 0.3 | 25.7 |
| neoforge | cube_30k_undo | ours | 5609 | 0 | 0 | 5449 | 0.4 | 2.6 |
| neoforge | cube_97k_break | original | 6523 | 17 | 64.8 | 367 | 2.6 | 1868.1 |
| neoforge | cube_97k_break | ours | 6084 | 4129 | 0.4 | 4435 | 0.5 | 5.1 |
| neoforge | cube_97k_place | original | 5613 | 19 | 56 | 5208 | 0.3 | 70.8 |
| neoforge | cube_97k_place | ours | 5320 | 5174 | 0.3 | 5704 | 0.4 | 5.5 |

#### Server heap (after full GC)

| Loader | Scenario | Mod | Before op (MiB) | After op (MiB) |
|---|---|---|---:|---:|
| fabric | cube_30k_break | original | 291.3 | 294 |
| fabric | cube_30k_break | ours | 242.1 | 242.3 |
| fabric | cube_30k_place | original | 288.6 | 291.3 |
| fabric | cube_30k_place | ours | 243.2 | 242.1 |
| fabric | cube_30k_undo | original | 314.7 | 315.7 |
| fabric | cube_30k_undo | ours | 244.4 | 242.3 |
| fabric | cube_97k_break | original | 303 | 311.6 |
| fabric | cube_97k_break | ours | 243 | 242.1 |
| fabric | cube_97k_place | original | 294.2 | 303 |
| fabric | cube_97k_place | ours | 242.5 | 243 |
| neoforge | cube_30k_break | original | 270.2 | 272.9 |
| neoforge | cube_30k_break | ours | 223.6 | 223.6 |
| neoforge | cube_30k_place | original | 267.4 | 270.2 |
| neoforge | cube_30k_place | ours | 224.7 | 223.6 |
| neoforge | cube_30k_undo | original | 293.3 | 294.3 |
| neoforge | cube_30k_undo | ours | 225.9 | 223.8 |
| neoforge | cube_97k_break | original | 281.9 | 290.5 |
| neoforge | cube_97k_break | ours | 223.6 | 223.5 |
| neoforge | cube_97k_place | original | 273.1 | 281.9 |
| neoforge | cube_97k_place | ours | 223.8 | 223.5 |

## Startup

| Loader | Mods | Runs | Process start to "Done" (ms) | Server "Done (s)" | Heap after startup (MiB) |
|---|---|---:|---:|---:|---:|
| fabric | none | 5 | 7085 | 0.28 | 177 |
| fabric | original | 5 | 6976 | 0.27 | 177.2 |
| fabric | ours | 5 | 7156 | 0.27 | 176.5 |
| neoforge | none | 5 | 7989 | 0.26 | 157.5 |
| neoforge | original | 5 | 8167 | 0.27 | 158 |
| neoforge | ours | 5 | 8173 | 0.3 | 166.7 |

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

