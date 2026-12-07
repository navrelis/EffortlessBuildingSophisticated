## Normal test

#### Speed and server lag

| Loader | Scenario | Mod | Complete | Blocks changed | Server done (ms) | Visible on client (ms) | Peak tick (ms) | Mean tick (ms) | Server work (ms) | Ticks | Max tick interval (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| fabric | cube_8k_break | ours | 5/5 | 8000 | 211 | 297 | 3.8 | 2.4 | 12.1 | 5 | 51.7 |
| fabric | cube_8k_place | ours | 5/5 | 8000 | 412 | 498 | 4.2 | 2.1 | 10.7 | 5 | 51.5 |
| neoforge | cube_8k_break | ours | 5/5 | 8000 | 222 | 247 | 6.4 | 3.9 | 19.3 | 5 | 62.3 |
| neoforge | cube_8k_place | ours | 5/5 | 8000 | 470 | 498 | 7.1 | 3.9 | 19.4 | 5 | 61.1 |

#### Network (whole operation window, wire bytes after compression)

| Loader | Scenario | Mod | C2S bytes | C2S packets | C2S mod bytes | C2S mod packets | S2C bytes | S2C packets | S2C mod packets |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| fabric | cube_8k_break | ours | 434 | 19 | 142 | 2 | 13793 | 120 | 1 |
| fabric | cube_8k_place | ours | 484 | 20 | 142 | 2 | 13018 | 46 | 1 |
| neoforge | cube_8k_break | ours | 445 | 20 | 142 | 2 | 13043 | 43 | 1 |
| neoforge | cube_8k_place | ours | 484 | 20 | 142 | 2 | 13227 | 49 | 1 |

#### Client frames

| Loader | Scenario | Mod | Idle FPS | Preview FPS | Preview p99 (ms) | Placing FPS | Placing p99 (ms) | Placing max (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|
| fabric | cube_8k_break | ours | 5041 | 1001 | 2.4 | 4915 | 0.9 | 3 |
| fabric | cube_8k_place | ours | 5837 | 1843 | 1.7 | 4593 | 0.6 | 2.8 |
| neoforge | cube_8k_break | ours | 4481 | 892 | 2.7 | 4647 | 1 | 3.4 |
| neoforge | cube_8k_place | ours | 4938 | 1749 | 1.7 | 4290 | 0.7 | 3.4 |

#### Server heap (after full GC)

| Loader | Scenario | Mod | Before op (MiB) | After op (MiB) |
|---|---|---|---:|---:|
| fabric | cube_8k_break | ours | 240 | 240.8 |
| fabric | cube_8k_place | ours | 239.1 | 240 |
| neoforge | cube_8k_break | ours | 221.6 | 222.5 |
| neoforge | cube_8k_place | ours | 220.8 | 221.6 |

## Extreme test

#### Speed and server lag

| Loader | Scenario | Mod | Complete | Blocks changed | Server done (ms) | Visible on client (ms) | Peak tick (ms) | Mean tick (ms) | Server work (ms) | Ticks | Max tick interval (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| fabric | cube_30k_break | ours | 5/5 | 29791 | 762 | 848 | 5.4 | 2.7 | 43.8 | 16 | 51.1 |
| fabric | cube_30k_place | ours | 5/5 | 29791 | 962 | 1048 | 6.1 | 2.3 | 36.8 | 16 | 51.9 |
| fabric | cube_97k_break | ours | 5/5 | 97336 | 2410 | 2497 | 15.8 | 2.9 | 144 | 49 | 52.1 |
| fabric | cube_97k_place | ours | 5/5 | 97336 | 2610 | 2697 | 5 | 2.4 | 116.2 | 49 | 51.7 |
| neoforge | cube_30k_break | ours | 5/5 | 29791 | 770 | 799 | 6.8 | 3.9 | 62.8 | 16 | 52.4 |
| neoforge | cube_30k_place | ours | 5/5 | 29791 | 1024 | 1049 | 8 | 4.2 | 67.4 | 16 | 62.4 |
| neoforge | cube_97k_break | ours | 5/5 | 97336 | 2426 | 2446 | 53.4 | 5 | 243.4 | 49 | 74.2 |
| neoforge | cube_97k_place | ours | 5/5 | 97336 | 2674 | 2697 | 7.6 | 4 | 197.5 | 49 | 63.2 |

#### Network (whole operation window, wire bytes after compression)

| Loader | Scenario | Mod | C2S bytes | C2S packets | C2S mod bytes | C2S mod packets | S2C bytes | S2C packets | S2C mod packets |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| fabric | cube_30k_break | ours | 470 | 20 | 143 | 2 | 47492 | 194 | 1 |
| fabric | cube_30k_place | ours | 484 | 19 | 143 | 2 | 46917 | 115 | 1 |
| fabric | cube_97k_break | ours | 491 | 21 | 143 | 2 | 148445 | 678 | 1 |
| fabric | cube_97k_place | ours | 523 | 21 | 143 | 2 | 149185 | 602 | 1 |
| neoforge | cube_30k_break | ours | 470 | 20 | 143 | 2 | 46745 | 115 | 1 |
| neoforge | cube_30k_place | ours | 484 | 19 | 143 | 2 | 47152 | 118 | 1 |
| neoforge | cube_97k_break | ours | 491 | 21 | 143 | 2 | 147726 | 600 | 1 |
| neoforge | cube_97k_place | ours | 551 | 22 | 143 | 2 | 149437 | 603 | 1 |

#### Client frames

| Loader | Scenario | Mod | Idle FPS | Preview FPS | Preview p99 (ms) | Placing FPS | Placing p99 (ms) | Placing max (ms) |
|---|---|---|---:|---:|---:|---:|---:|---:|
| fabric | cube_30k_break | ours | 4908 | 4393 | 0.5 | 4476 | 0.5 | 3 |
| fabric | cube_30k_place | ours | 5204 | 4810 | 0.4 | 4948 | 0.4 | 2.4 |
| fabric | cube_97k_break | ours | 5454 | 4055 | 0.5 | 4403 | 0.5 | 5.7 |
| fabric | cube_97k_place | ours | 4804 | 4534 | 0.5 | 4925 | 0.5 | 5.7 |
| neoforge | cube_30k_break | ours | 4382 | 3899 | 0.7 | 3996 | 0.8 | 3.7 |
| neoforge | cube_30k_place | ours | 5179 | 4745 | 0.5 | 4724 | 0.5 | 3.1 |
| neoforge | cube_97k_break | ours | 5291 | 3878 | 0.5 | 4085 | 0.6 | 6.2 |
| neoforge | cube_97k_place | ours | 4732 | 4205 | 0.5 | 4937 | 0.5 | 6.6 |

#### Server heap (after full GC)

| Loader | Scenario | Mod | Before op (MiB) | After op (MiB) |
|---|---|---|---:|---:|
| fabric | cube_30k_break | ours | 239.1 | 239.1 |
| fabric | cube_30k_place | ours | 240.8 | 239.1 |
| fabric | cube_97k_break | ours | 239.8 | 238.9 |
| fabric | cube_97k_place | ours | 239.1 | 239.8 |
| neoforge | cube_30k_break | ours | 220.8 | 220.9 |
| neoforge | cube_30k_place | ours | 223.4 | 220.7 |
| neoforge | cube_97k_break | ours | 220.7 | 221.7 |
| neoforge | cube_97k_place | ours | 220.9 | 220.7 |

