# fwd report: 7.1.0 forward port
Method: 3-way `git merge-file` (base 671d2acd, theirs e976b385) per file, then hand-adapted per branch (scripts in session scratchpad).
Commits: 1.21.4 69c1913c (this worktree), 1.21.5 47aa94f5, 1.21.8 3e067d66, 1.21.10 2ce50a49, 1.21.11 7139692a, 26.1.2 2fa68cb2, 26.2 5a7dd9f4, 26.3 see worktree p71-26.3.
Loaders: common + neoforge (SB tab/container removed) + fabric (only ConfigMigration in FabricBootstrap; Fabric has no SB here, forge untouched).
Open points: nothing built (no Gradle). 1.21.8+ wheel shapes via GuiQuads; 26.x use GuiGraphicsExtractor names (checked vs 1.21.8/26.1.2 sources jars, 26.2/26.3 by analogy).
Smoketest: GuiScenarios new code calls GLFW.glfwSetWindowSize(getWindow().getWindow()...) - not adapted for 26.x (26.3 is SDL); smoketests not compiled by me.
Credits watermark line removed in the wheel on 26.x (as 1.21.1 did); 1.21.4-1.21.11 had none.
