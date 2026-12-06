## Task: finish mc/1.17.1 (port-h2), branch port-1.17.1b, commit 950a8cae
- Fixed gametest/smoketest/unit-test compile and runtime failures on 1.17.1; details in port-h-report.md.
- Evidence: ./build-all.ps1 green (fabric 283, forge 261 unit tests); Fabric runGametest 97/97; runSmokeServer Fabric 9 pass/1 skip, Forge 14 pass.
- 718928f7 is ancestor of HEAD. Main change: TerrainMound.typeOf if-chain. Open: LargeBuild 250 ms tick assertion may flake.
