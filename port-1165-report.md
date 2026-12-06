# 1.16.5 port of 7.0.0 (port-f2), branch port-1.16.5 (worktree .claude/worktrees/port-1165) - PARTIAL, does NOT compile yet
Done: `git merge -s ours 79b1bd74`, `git merge mc/1.17.1` (58 conflicts). Resolved: gradle/props/pack.mcmeta/mod.json/README/TESTING kept 1.16.5
  (ForgeGradle 3/4 syntax, no Fabric gametest framework, pack_format 6) with ids renamed to effortlessbuildingexpanded; ServerPlace/BreakBlocks packets
  deleted; all conflicted .java files taken as 1.17.1 (theirs) with the 1.16.5 delta patched where it applied (13 files); the other ~40 need the
  1.16.5 delta redone: see `git diff 79b1bd74 mc/1.16.5 -- <file>` per file.
  Recipes: 7.0.0 reach_upgrade1/3 + omega bag used spyglass/amethyst (1.17+): replaced by glass_pane / prismarine_crystals (design choice, check).
Why it does not build: mc/1.16.5 is Java 8 (`java_version=8`), 7.0.0 code from 1.17.1 uses Java 16+. Measured over common/fabric/forge src:
  records 12 files/17 lines, `var` 27 files/120 lines, instanceof patterns 22 files/35, List/Map/Set.of + Stream.toList 36 files/107,
  switch arrows 5 files/61 lines, isBlank/strip/repeat/formatted 5 files/13. Then the 1.17 -> 1.16 API differences on top (not yet visible, javac stops at syntax errors).
Left (in order): 1. Java 8 syntax in ~60 files (mechanical but ~400 edits); 2. compile common+fabric, fix 1.16.5 API (mixins, GUI, PoseStack/MatrixStack names, registries);
  3. forge + forge-1.16.4 build; 4. Fabric test (no gametest framework on 1.16.5: FabricServerTests/ServerTestRunner), smoke servers; 5. file-list check vs mc/1.17.1.
Suggestion: split step 1 by package across 2-3 sessions (all files touched by 79b1bd74..mc/1.17.1 first: `git diff --name-only 79b1bd74 mc/1.17.1 -- '*.java'`).
Evidence: none beyond the merge commit (no build run successfully).

## Part A: Java 8 syntax (port-a2), common/.../building/{buildmode,buildmodifier,client,config,create,gui,item,render}, LegacyIds, ServerConfig
- Done: records BuildParams (+Options), ServerConfigEditor.Entry/Outcome -> final classes (same accessors, equals/hashCode/toString); `var` -> explicit types; instanceof patterns -> cast; List.of/copyOf, Stream.toList -> Java 8 equivalents; ModeOptions switch arrows -> case/break (file now has mixed CRLF/LF line endings).
- Check: `javac --release 8 -proc:none` over the part A files reports no syntax errors (only unresolved-symbol errors, which are expected before the 1.16 API step).
- Unsure: LegacyIds.java had no `java.util.List` import in HEAD (added); WeightedRandomizerBagItem lacked a CompoundTag import (added; 1.16 name is CompoundNBT). `var` types use the 1.17+ class names (e.g. LocalPlayer, ClientLevel) - to be renamed in the API step. Strings.repeat (Guava) left as is.
- Left for part B: network/, systems/, utilities/, tests, fabric/, forge/.
