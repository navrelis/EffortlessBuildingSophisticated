# wheel-text: remove popup text under the radial wheel
- The text: RadialMenu drew the hovered mode's `sophisticatedbuilding.modedescription.<mode>` string in gray at middleY+100 (under the wheel, just above the hotbar). Only normal (Disable), normal_plus (Single), pyramid, cone and terrain_mound have non-empty strings, so only those modes showed it. This IS the wheel's mode description (modes have no other tooltip), so it is removed; action-button tooltips (ModeOptions.getDescriptionKey) are kept.
- Changed files (every branch): common/.../gui/buildmode/RadialMenu.java (draw call, fields descriptionTextColor/buildModeDescriptionHeight), common/.../buildmode/BuildModeEnum.java (getDescriptionKey), common/.../lang/en_us.json (15 modedescription keys; no other user). No test/smoke scenario checked the text.
- mc/1.21.1 (this branch): 94074b5. build all loaders (fabric/forge/forge-1.21/neoforge) rc=0, fabric test rc=0, fabric runGametest rc=0, fabric runSmokeClient "PASSED (27 checks, 0 failed)"; screenshot radial_menu.png shows Disable hovered with no description line.
- Ports (branch fix/wheel-text-<mc>, worktree ../wheel-<mc>), all loaders `build` rc=0 + fabric `test` rc=0:
  1.16.3 86d7a3b | 1.16.5 1592ec6 | 1.17.1 661da26 | 1.18.1 acce0b4 | 1.18.2 22ec880 | 1.19.2 a399988 | 1.19.4 c083b68 | 1.20.1 be15fd1
  1.20.4 411b00c | 1.21.4 51ce76d | 1.21.5 2fec411 | 1.21.8 7f0f1f3 | 1.21.10 26b3e4e | 1.21.11 4546e92 | 26.1.2 e254488 | 26.2 d2c361e
- Popup was present on all 17 branches; none skipped.
- Open points: 26.1.2/26.2 fabric needs JDK 25 (JAVA_HOME default is 21 -> Loom fails); rebuilt with ~/.gradle/jdks/eclipse_adoptium-25. Gametest/smoke run only on 1.21.1 (not on ports). Not pushed. No background tasks left running.
