# gallery report
Done: release/curseforge-images-6.0.0/ with 01..11 (854x480 PNG, all <250 KB, largest 160 KB) + README table.
Source: fabric runSmokeClient (BUILD SUCCESSFUL, all checks pass incl. new one). Palette-quantised with ffmpeg to fit size.
Harness change: ClientScenarios.creativeTabScreenshot (client.creative_tab_screenshot): opens creative inventory, pages to mod tab, screenshot creative_tab.
Not done: 12-mod-list (Fabric has no mod list without Mod Menu; NeoForge title-screen scene not in harness).
Old name check: every visible mod title reads "Effortless Building Remastered" (01, 03 bottom right, 11 tab title); other images show no mod title. Viewed all but 03-10 only before quantisation (same scenes).
Note: 11 relies on Fabric's creative pages (arrow click at gui 302,62); NeoForge would need different coords.
