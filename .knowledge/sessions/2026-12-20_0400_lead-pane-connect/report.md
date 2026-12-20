# Lead #16: issue 8, release 7.1.1
- Fix: panes, iron bars, fences, walls placed in a batch connect (world and preview), all 19 mc/* branches. 1.21.4+ needed the newer `updateShape` signature.
- Released 7.1.1: 54 jars on CurseForge, 19 GitHub releases v7.1.1+<mc>, main and mc/* pushed.
- Tests: test-all-versions 180 pass, 1 fail, 89 n/a. The fail is the script: 26.4 neoforge server stage expects Sophisticated Backpacks although `sophisticated_integration=false` excludes it from the jar.
- Screenshot sweep: preview and placed rows alike on all 54 loader folders; no missing-model lines.
- User decision: lead applied the fix itself and ran the test script once at the end instead of per-branch worker tests.
- Not checked: connected panes in a running client (GameTests cover placement on Fabric only).
- Open: GitHub issue 8 has no reply and stays open; workers pane-fix/port-old/port-new branches not merged into main, so cleanup refused.
