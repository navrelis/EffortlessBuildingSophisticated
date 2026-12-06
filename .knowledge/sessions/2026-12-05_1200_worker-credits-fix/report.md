# credits-fix report (2026-12-05)
Task: Requioss -> Requios; LICENSE.txt notice "version 3 of the License" only (LGPL-3.0-only).
Commits (msg "docs: credit Requios correctly, LGPL-3.0-only wording", Co-Authored-By trailer, not pushed):
- main worktree claude/mystifying-ellis-9f780f 9c29224: README.md, LICENSE.txt
- fix/credits-<mc> (worktrees .claude/worktrees/credits-<mc>), each: LICENSE.txt, gradle/shared.properties (mod_authors),
  common/.../textures/gui/license.txt, common/.../textures/special/license.txt
  1.16.3 5497cc7, 1.16.5 ce79f83, 1.17.1 730f4db, 1.18.1 793bad4, 1.18.2 fb153dd, 1.19.2 c41970c, 1.19.4 9297802,
  1.20.1 3617269, 1.20.4 b54e2fe, 1.21.1 dc4974a, 1.21.4 f328a9b, 1.21.5 1cb4ebc, 1.21.8 127b339, 1.21.10 cee7e06,
  1.21.11 9f15994, 26.1.2 c1588dc, 26.2 9e786a0
Evidence: `git grep -c Requioss <branch> -- ':!.knowledge' ':!graphify-out'` -> 0 files on all 18; LICENSE.txt lines 1-12 contain no "any later" on all 18.
Metadata already consistent: mod_license=LGPL-3.0-only; fabric.mod.json/mods.toml use ${mod_license} or LGPL-3.0-only; main README says LGPL-3.0-only.
Open points:
- Left "Requioss" in .knowledge/plan.md, .knowledge/requirements.md (lead files, describe the fix) and graphify-out/ (generated graph) on main.
- LGPL text sections 6 ("or any later version" clauses, lines ~173-175) are the license body itself, left unchanged.
- No build/tests run (text-only change); mod_version untouched. Untracked fabric/, forge/ in main worktree left alone. No background tasks.
