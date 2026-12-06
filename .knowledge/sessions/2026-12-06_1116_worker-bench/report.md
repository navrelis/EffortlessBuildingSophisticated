# Worker bench: report

## Task: in-game benchmark, ours 6.0.0 vs original 4.2 (1.21.1, NeoForge + Fabric)
Status: harness and scripts done and verified in trial runs; the full building data is being collected (rerun started, see below); benchmark.md not written yet (context limit).

Changed files: scripts/bench/** (harness mod ebbench, run-bench.ps1, lib/Setup.ps1, lib/Aggregate.ps1, README.md).
Commits: 59c84e2e, bf719133, 362a6a8c, 1ff61d45, f6f750f4, 1c33bdc4, + the final commit of this report.

Evidence:
- Trials: neoforge ours/original, fabric ours/original all produce client-results.jsonl; 29791/29791 blocks placed and broken by both on NeoForge (local/bench/out/*).
- Startup: docs/comparison/data/startup.jsonl (all 6 configs, 1+5 runs) is complete and committed.
- Building: the first full run measured only neoforge-ours (docs/comparison/data/building-neoforge-ours.jsonl), then failed because runClient recompiles the harness and I had edited it mid-run.
  A rerun of all four labels (`run-bench.ps1 -SkipStartup`, log local/bench/logs/full2.log, ~30 min) was started at the end of my session. It overwrites building-*.jsonl and writes summary*.{csv,md}.

To finish (successor):
1. Check full2.log ends with "Wrote ...summary.md"; commit docs/comparison/data.
2. Write docs/comparison/benchmark.md from data/summary.md + environment.json (CPU i5-14600KF, 63.8 GB RAM, RX 9070 XT, Java 21.0.10 Microsoft, server -Xms4G -Xmx4G).
   Fairness notes: ours' creative limit raised 10000 -> 50000 (the original's default) by run-bench; ours needs power level 3 for the survival floor (set by the harness);
   survival break not measured (original only breaks player-placed blocks in survival, ours has balanced breaking); dev client vs production servers; block interaction range set to 64 for both.
3. Feature checklist: `run-bench.ps1 -Checklist` (code committed, compiled, NOT yet run). Checks build modes, line thickness, adventure mode, place/break event cancel, survival undo/redo refunds. Bedrock (#37) and spawn protection not covered.

Trial hints (1 run, not final): C2S per build ours ~0.7 KB (1k floor) / ~2.4 KB (8k cube) vs original ~0.3 KB constant -> original wins on C2S; ours' 1k floor visible ~290 ms after the click vs ~90 ms for the original; the original's 30k break sends ~650 KB S2C.

Open points: no background task of mine is running except the rerun (PowerShell task, ends by itself; it kills its own servers on failure).
