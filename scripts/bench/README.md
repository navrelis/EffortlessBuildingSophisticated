# Benchmark: Effortless Building Expanded vs the original Effortless Building

Reproduces every number in [docs/comparison/benchmark.md](../../docs/comparison/benchmark.md).

```powershell
./scripts/bench/run-bench.ps1                      # everything, both loaders, 5 measured runs (+1 warm-up)
./scripts/bench/run-bench.ps1 -Loaders fabric -Mods ours -Runs 1 -Scenarios 'cube_8k_place' -SkipStartup
```

Takes about an hour. It needs Java 21 (`java` and `jcmd` on the PATH), the version worktree `versions/1.21.1`
(its release jars and its Gradle wrappers are used) and a second monitor for the client window (it falls back to the
main one). The Minecraft EULA has to be accepted by the user for the two local test servers:
`eula=true` in `local/bench/servers/neoforge/eula.txt` and `local/bench/servers/fabric/eula.txt`. The script never
writes these files.

## What it uses

Everything downloaded or installed goes to `local/bench/` (git-ignored, never committed).

| What | Version | SHA-256 | Bytes |
|---|---|---|---:|
| Effortless Building Expanded, NeoForge | 7.1.0 (`versions/1.21.1/neoforge/release`) | `535fb4dc0891657754162d3d55d180333221ea8cf1cee8de802349fdfaeec707` | 1198935 |
| Effortless Building Expanded, Fabric | 7.1.0 (`versions/1.21.1/fabric/release`) | `cca5d9ebdc3e6b0a6e9177f1e26506e08d5d84dc624efdec67656c5735664199` | 1222235 |
| Effortless Building (Requios), one jar for NeoForge and Fabric | 4.2+1.21.1, newest 1.21.1 release on Modrinth (2026-07-26) | `1fedbc3f6866541a96da24e75649ca5f9599b37e15a0b32a9c920ac3dbcf5f90` | 958842 |
| Fabric API (the only dependency of both mods on Fabric; none on NeoForge) | 0.116.19+1.21.1 | `45eaea339da225d036151f1781566fd57359679f565e4677e040e448617db86d` | 2453994 |
| NeoForge server installer | 21.1.251 | `f63d9011b89aa5db0f5cbe437bb21b2f8c2182ff0c6ac329b7bbf6c9b19bc741` | 6972016 |
| Fabric server launcher (loader 0.19.5, installer 1.1.2) | 0.19.5 | `809d99b16dd4d4b57384d128724ab0d6560f859aaba989dc6750d8437a447ed0` | 181840 |

The run also writes these, plus CPU, RAM, GPU, OS and Java, to `docs/comparison/data/environment.json`.

## How it works

- **Servers**: production dedicated servers (NeoForge 21.1.251, Fabric Loader 0.19.5) under `local/bench/servers`,
  superflat, peaceful, port 25599, offline mode, default network compression (256), `-Xms4G -Xmx4G`.
- **Harness mod `ebbench`** (`common/src`, loader glue in `neoforge/` and `fabric/`): dev-only, never part of the mod,
  works only through mixins so the same code runs on both loaders.
  - Server half (`BenchServer`, `NetCounter`): `/ebbench begin ...` clears the area, prepares the player (game mode,
    flying, 64 block interaction range, stone), waits, garbage-collects, resets the traffic counters and answers READY.
    Then every tick it records the server's work (tick time plus the tasks run before the tick, which is where
    packets are handled), the tick interval, and how many of the expected blocks are in the world. 40 ticks after the
    build is complete it sends everything back. The traffic is counted on the player's Netty pipeline: wire bytes
    (after compression), packets per type, and the wire size of each client-to-server packet.
  - Client half (`BenchClient`): a dev client (muted, unfocused, on the second monitor, deaf to real input; copied
    from the mod's smoke harness) joins the server, picks the build mode through each mod's own client build mode
    holder (`ModAdapter`, the only mod-specific code), aims and clicks through the vanilla key mappings like a player,
    records frame times (idle, preview, placing) and watches the client world until the build is visible.
- **Startup**: each server with no mod, our mod and the original (Fabric: always with Fabric API), without the
  harness, 1 warm-up + 5 starts of an existing world: process start to the "Done" line, then heap in use after a
  full GC (`jcmd GC.run`, `GC.heap_info`).
- `lib/Aggregate.ps1` takes the medians of the measured runs and writes `docs/comparison/data/summary*.{csv,md}`.

## Files

| File | Purpose |
|---|---|
| `run-bench.ps1` | Entry point: setup, harness build, startup runs, building runs, aggregation |
| `lib/Setup.ps1` | Downloads (with SHA-1 checks), server installs, `server.properties` |
| `lib/Aggregate.ps1` | Medians, CSV and the markdown tables |
| `common/src/main/java/ebbench/client/Scenario.java` | The scenarios (boxes, player positions, click targets) |

Scenarios are in two suites, `-Suite normal|extreme|all` (default all): normal = floor_1k place/break/survival, cube_8k place/break; extreme = cube_30k place/break/undo, cube_100k place/break. `cube_100k_*` (47^3 = 103,823 blocks) is over the original's hard cap of 100,000 (it clamps `creativeMaxBlocksPlaced`), so the original builds nothing (run with a 5 s timeout, reported as "not possible (cap 100,000)"); ours is raised to 110,000 by `Set-OursLimits`, the original to its maximum 100,000 by `Set-OriginalLimits`. `cube_30k_undo` builds a 30k cube, then runs the mod's own undo action and measures it (Ctrl+Z needs the Ctrl key held, so the harness calls `ModeOptions.performAction(player, UNDO)` of each mod). Re-running one suite keeps the other suite's records in `docs/comparison/data`. Since 7.0.0 builds above `Memory.maxBlocksPerTick` (2048) are
applied over several ticks; "server done" and "visible" are still detected from the world, so they include that time.
