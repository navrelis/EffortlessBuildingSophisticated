# Effortless Building Remastered (project)

Hard fork of Requios' Effortless Building (upstream: https://github.com/Requios/effortless-building-multi,
CF: curseforge.com/minecraft/mc-mods/effortless-building). Formerly Sophisticated Building; mod id
`effortlessbuildingremastered`, Java package `sophisticated.building`, license LGPL-3.0-only. Current release 6.0.0.
Public repo: github.com/navrelis/EffortlessBuildingSophisticated. CF slug `effortlessbuilding-remastered`.

## Structure
- `main` = hub, no game code: README, CHANGELOG, `docs/` (ARCHITECTURE, PORTING, RELEASING, TESTING, art-final, wiki),
  `scripts/` (test-all-versions.ps1, build-all-versions.ps1, bump-version.ps1, curseforge-upload.ps1, lib/GameWindow.ps1),
  `upstream/` (Sophisticated Backpacks jar manifest + fetch script), `release/` (CF changelogs, description,
  `curseforge-design/` image cards: `py tools/build.py` renders HTML/CSS cards via headless Edge to `out/*.png`, 880 px),
  `site/` (static wiki, `py build.py`, Cloudflare Pages project `effortlessbuilding`), `local/` (ignored scratch).
- One branch per MC version `mc/<ver>` (18: 1.16.3 .. 26.3), checked out as git worktrees in `versions/<ver>/`
  (ignored on main). Each: `common/`, `fabric/`, `neoforge/`, `forge/` (+ `forge-<mc>/` extras), `<loader>/release/*.jar`.
- Reference branch: `mc/1.21.1` (Fabric unit tests + GameTests; `runSmokeServer`/`runSmokeClient` harness, see docs/TESTING.md).

## Commands
- Build one branch: `cd versions/<ver>; ./build-all.ps1`
- Test all: `pwsh scripts/test-all-versions.ps1 [-Mc 1.21.1] [-Stages ...]`
- Test clients start muted on the second monitor (scripts/lib/GameWindow.ps1).

## Conventions
- Commit trailer `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`. Never stage graphify-out/ in feature commits.
- No third-party jars or secrets in git (`local/curseforge-token.txt` is ignored). Never force-push.
- Checkout moved from F:/Coding/EffortlessBuildingSophisticated (2026-12-06); `git worktree repair versions/*` fixed links.
