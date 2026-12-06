# Worker notes600: 6.0.0 release texts (branch claude/relaxed-jemison-e5b52a, from main a7edb58)

Commits: 792caf6 fb80004 974f001 d1e36ae 
Changed: release/curseforge-changelog-6.0.0.md (new), changelog/PATCH_NOTES_6.0.0.md (new), CHANGELOG.md (6.0.0 entry),
release/curseforge-description.md (rename, intro, jar/config migration notes), release/curseforge-summary-6.0.0.txt (225 chars),
README.md (name, id, Requios credit, LGPL-3.0-only, jar name).
Facts checked on mc/1.21.1: LegacyIds.java (namespace swap, renameKeys at login, copyConfig once, keybind ids unchanged),
CommonEvents:108, ModConfigs/SophisticatedBuildingForge/NeoForge + ServerLifecycleHooksMixin (config/, defaultconfigs/,
serverconfig/), f9d2e4d (16 item textures + logo, icon/logoFile), build.gradle archivesName ${mod_id}-<loader>-<mc>,
rename worker report (LegacyIdsTest, LegacyIdsGameTest, server.legacy_ids).

Open points:
- Facts verified on mc/1.21.1 only; other branches are still being ported.
- Radial menu change (94074b5/ab4de18: no description line under the hovered build mode) is on mc/1.21.1 but not in the
  texts (not in the brief; unknown whether every branch gets it).
- Description line about the 1.21.9+ key category id `key.category.sophisticatedbuilding.main` left as is (keybind ids
  stay old per LegacyIds; not verified on 1.21.9+ branches).
- "Compressed blocks" are items (CompressedBlockItem); the mod registers no blocks, so texts say "items", not blocks.
- Rename worker's manual 5.2.0 world proof and NeoForge/Forge server.legacy_ids are UNVERIFIED (their report).
- No tests apply (docs only). No background tasks.
