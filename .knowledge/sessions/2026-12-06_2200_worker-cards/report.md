# worker-cards report
Task: CurseForge cards 7.1.0.
- Changed: docs/art-final/item/* (7.1.0 textures), release/curseforge-design/src/cards 01,02,04,05,06,07,08,09,10 + out/*.png + preview.png, description.template.md, release/curseforge-images-7.1.0/ (+README).
- Smoketest: branch shots71/1.21.1 commit 5e6887c7 (card_shots scenario); lead ran it, PASS.
- Build: `py tools/build.py` ran, all 13 cards + preview written; 02, 05, 06, 09, 10 checked visually.
Open points:
- Bug (mod): player settings row "Mode Icons" shows the raw text `effortlessbuildingexpanded.p...` (and wheel rows show "Theme") in card_player_settings_wheel.png: a missing lang value for Wheel.modeIcons? Not changed, not on the cards.
- 11-items.png is the inventory, not the creative tab (the scenario did not select the mod tab). Cards do not use it.
- Cards 01,03,04,08,11,12,13 not re-read visually (only text/number edits or unchanged). Card 13 still states 6.0.0 benchmarks (measured data, unchanged).
- Removed unverifiable template sentence "The tier does not raise your power-level limits". Casual/Hardcore descriptions on card 07 come from BalancePreset.java, not the changelog.
- Mode tiles in card 03 are isometric renders, not wheel icons; unchanged.
