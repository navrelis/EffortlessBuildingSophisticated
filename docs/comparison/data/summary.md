### Speed and server lag

| Loader | Scenario | Mod | Complete | Server done (ms) | Visible on client (ms) | Peak tick (ms) | Mean tick (ms) | Server work (ms) | Ticks | Max tick interval (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| fabric | cube_30k_break | original | 5/5 | 108 | 797 | 89 | 45.4 | 90.8 | 2 | 116.6 |
| fabric | cube_30k_break | ours | 5/5 | 98 | 143 | 47.9 | 24.5 | 48.9 | 2 | 65.6 |
| fabric | cube_30k_place | original | 5/5 | 92 | 128 | 81 | 41 | 82.1 | 2 | 91.2 |
| fabric | cube_30k_place | ours | 5/5 | 261 | 314 | 33 | 16.9 | 33.8 | 2 | 50.6 |
| fabric | cube_8k_break | original | 5/5 | 63 | 244 | 24.1 | 12.4 | 24.8 | 2 | 63.2 |
| fabric | cube_8k_break | ours | 5/5 | 80 | 100 | 15 | 7.8 | 15.6 | 2 | 50.7 |
| fabric | cube_8k_place | original | 5/5 | 90 | 125 | 27.7 | 14.6 | 29.3 | 2 | 56.8 |
| fabric | cube_8k_place | ours | 5/5 | 246 | 301 | 10.4 | 5.9 | 11.7 | 2 | 50.4 |
| fabric | floor_1k_break | original | 5/5 | 52 | 97 | 4 | 2.5 | 4.9 | 2 | 50.7 |
| fabric | floor_1k_break | ours | 5/5 | 86 | 97 | 3.7 | 2.4 | 4.9 | 2 | 50.4 |
| fabric | floor_1k_place | original | 5/5 | 51 | 90 | 3.6 | 2.3 | 4.6 | 2 | 51.1 |
| fabric | floor_1k_place | ours | 5/5 | 230 | 290 | 2.6 | 1.9 | 3.8 | 2 | 50.4 |
| fabric | floor_1k_place_survival | original | 5/5 | 48 | 88 | 5.1 | 3.1 | 6.1 | 2 | 62.1 |
| fabric | floor_1k_place_survival | ours | 5/5 | 237 | 296 | 2.9 | 1.9 | 3.8 | 2 | 50.7 |
| neoforge | cube_30k_break | original | 5/5 | 94 | 565 | 80.7 | 40.9 | 81.7 | 2 | 91 |
| neoforge | cube_30k_break | ours | 5/5 | 99 | 141 | 52.3 | 26.5 | 53 | 2 | 64.3 |
| neoforge | cube_30k_place | original | 5/5 | 84 | 113 | 65.9 | 33.3 | 66.7 | 2 | 73 |
| neoforge | cube_30k_place | ours | 5/5 | 324 | 364 | 48.2 | 24.5 | 48.9 | 2 | 54.5 |
| neoforge | cube_8k_break | original | 5/5 | 87 | 207 | 23.7 | 12.2 | 24.4 | 2 | 50.9 |
| neoforge | cube_8k_break | ours | 5/5 | 92 | 103 | 15.1 | 7.9 | 15.8 | 2 | 50.9 |
| neoforge | cube_8k_place | original | 5/5 | 81 | 127 | 23.1 | 12.1 | 24.2 | 2 | 51 |
| neoforge | cube_8k_place | ours | 5/5 | 261 | 297 | 14.2 | 7.5 | 15 | 2 | 48.2 |
| neoforge | floor_1k_break | original | 5/5 | 98 | 158 | 4.3 | 2.8 | 5.6 | 2 | 51 |
| neoforge | floor_1k_break | ours | 5/5 | 94 | 99 | 3.4 | 2.2 | 4.4 | 2 | 50.3 |
| neoforge | floor_1k_place | original | 5/5 | 91 | 140 | 3.7 | 2.1 | 4.3 | 2 | 51.2 |
| neoforge | floor_1k_place | ours | 5/5 | 284 | 294 | 2.7 | 1.7 | 3.4 | 2 | 50.5 |
| neoforge | floor_1k_place_survival | original | 5/5 | 94 | 138 | 6.5 | 3.9 | 7.8 | 2 | 51.6 |
| neoforge | floor_1k_place_survival | ours | 5/5 | 291 | 295 | 4.1 | 2.3 | 4.7 | 2 | 50.5 |

### Network (whole operation window, wire bytes after compression)

| Loader | Scenario | Mod | C2S bytes | C2S packets | C2S mod bytes | C2S mod packets | S2C bytes | S2C packets | S2C mod packets |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| fabric | cube_30k_break | original | 302 | 11 | 69 | 1 | 647191 | 29811 | 0 |
| fabric | cube_30k_break | ours | 9172 | 19 | 8879 | 2 | 52391 | 107 | 0 |
| fabric | cube_30k_place | original | 335 | 11 | 95 | 1 | 51644 | 21 | 0 |
| fabric | cube_30k_place | ours | 9235 | 18 | 8920 | 2 | 51739 | 30 | 0 |
| fabric | cube_8k_break | original | 313 | 12 | 69 | 1 | 173252 | 8016 | 0 |
| fabric | cube_8k_break | ours | 1874 | 19 | 1581 | 2 | 14261 | 103 | 0 |
| fabric | cube_8k_place | original | 328 | 11 | 95 | 1 | 13298 | 16 | 0 |
| fabric | cube_8k_place | ours | 1946 | 19 | 1614 | 2 | 13429 | 29 | 0 |
| fabric | floor_1k_break | original | 254 | 9 | 61 | 1 | 22191 | 1037 | 0 |
| fabric | floor_1k_break | ours | 470 | 17 | 196 | 2 | 2391 | 71 | 0 |
| fabric | floor_1k_place | original | 280 | 9 | 87 | 1 | 1704 | 12 | 0 |
| fabric | floor_1k_place | ours | 522 | 17 | 222 | 2 | 1782 | 20 | 0 |
| fabric | floor_1k_place_survival | original | 280 | 9 | 87 | 1 | 1852 | 28 | 0 |
| fabric | floor_1k_place_survival | ours | 484 | 15 | 222 | 2 | 1937 | 36 | 0 |
| neoforge | cube_30k_break | original | 302 | 11 | 69 | 1 | 647366 | 29812 | 0 |
| neoforge | cube_30k_break | ours | 9172 | 19 | 8879 | 2 | 51630 | 30 | 0 |
| neoforge | cube_30k_place | original | 335 | 11 | 95 | 1 | 51819 | 21 | 0 |
| neoforge | cube_30k_place | ours | 9238 | 18 | 8919 | 2 | 51925 | 32 | 0 |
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

### Client frames

| Loader | Scenario | Mod | Idle FPS | Preview FPS | Preview p99 (ms) | Placing FPS | Placing p99 (ms) | Placing max (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|
| fabric | cube_30k_break | original | 3090 | 43 | 49.4 | 326 | 36.3 | 240.2 |
| fabric | cube_30k_break | ours | 2572 | 287 | 13.4 | 1989 | 3.6 | 36.3 |
| fabric | cube_30k_place | original | 2720 | 45 | 46.9 | 2454 | 1.3 | 29.8 |
| fabric | cube_30k_place | ours | 3090 | 280 | 15.9 | 1951 | 3.4 | 31.9 |
| fabric | cube_8k_break | original | 2384 | 134 | 13 | 541 | 11.1 | 68.9 |
| fabric | cube_8k_break | ours | 2946 | 1137 | 3.7 | 2600 | 2 | 17.9 |
| fabric | cube_8k_place | original | 2668 | 107 | 17.4 | 2514 | 1.5 | 18.7 |
| fabric | cube_8k_place | ours | 3172 | 950 | 5 | 2624 | 1.4 | 10 |
| fabric | floor_1k_break | original | 2491 | 687 | 4.3 | 795 | 6.2 | 20.7 |
| fabric | floor_1k_break | ours | 2949 | 863 | 4.6 | 2227 | 2.7 | 12.9 |
| fabric | floor_1k_place | original | 2479 | 239 | 9.3 | 2598 | 2 | 14.6 |
| fabric | floor_1k_place | ours | 2071 | 400 | 7.3 | 1494 | 4.5 | 7.1 |
| fabric | floor_1k_place_survival | original | 1537 | 222 | 10 | 1563 | 5.4 | 17.2 |
| fabric | floor_1k_place_survival | ours | 1997 | 335 | 8.5 | 1788 | 3.1 | 8.9 |
| neoforge | cube_30k_break | original | 2792 | 37 | 59.8 | 611 | 3.4 | 530.9 |
| neoforge | cube_30k_break | ours | 2874 | 498 | 8.2 | 2243 | 2 | 35.1 |
| neoforge | cube_30k_place | original | 3198 | 44 | 37.8 | 3154 | 1.2 | 23.6 |
| neoforge | cube_30k_place | ours | 2489 | 345 | 18.5 | 2009 | 3 | 25.7 |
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

### Server heap (after full GC)

| Loader | Scenario | Mod | Before op (MiB) | After op (MiB) |
|---|---|---|---:|---:|
| fabric | cube_30k_break | original | 237.1 | 239.9 |
| fabric | cube_30k_break | ours | 239 | 241.9 |
| fabric | cube_30k_place | original | 235.4 | 237.2 |
| fabric | cube_30k_place | ours | 235.9 | 239 |
| fabric | cube_8k_break | original | 233.6 | 234.4 |
| fabric | cube_8k_break | ours | 235.1 | 235.9 |
| fabric | cube_8k_place | original | 234 | 233.6 |
| fabric | cube_8k_place | ours | 234.3 | 235.1 |
| fabric | floor_1k_break | original | 232.9 | 233 |
| fabric | floor_1k_break | ours | 234.2 | 234.3 |
| fabric | floor_1k_place | original | 232.8 | 232.9 |
| fabric | floor_1k_place | ours | 234.1 | 234.2 |
| fabric | floor_1k_place_survival | original | 240.9 | 240 |
| fabric | floor_1k_place_survival | ours | 242.9 | 243 |
| neoforge | cube_30k_break | original | 218.1 | 220.8 |
| neoforge | cube_30k_break | ours | 219.8 | 222.8 |
| neoforge | cube_30k_place | original | 215.3 | 218.1 |
| neoforge | cube_30k_place | ours | 216.8 | 219.8 |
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

### Dedicated server startup

| Loader | Mods | Runs | Process start to "Done" (ms) | Server "Done (s)" | Heap after startup (MiB) |
|---|---|---:|---:|---:|---:|
| fabric | none | 5 | 9004 | 0.37 | 177 |
| fabric | original | 5 | 8467 | 0.33 | 176.6 |
| fabric | ours | 5 | 8774 | 0.32 | 177.2 |
| neoforge | none | 5 | 8798 | 0.3 | 155.4 |
| neoforge | original | 5 | 10352 | 0.34 | 158 |
| neoforge | ours | 5 | 9212 | 0.32 | 167.6 |

