# bump-712: 7.1.1 -> 7.1.2 on 19 mc/ branches
Commits (release: 7.1.2, not pushed): 1.16.3=5ebfdfa7 1.16.5=09c9aefa 1.17.1=ebd34339 1.18.1=664beb7d 1.18.2=4bf8373a 1.19.2=95a6935b 1.19.4=9535ecd8 1.20.1=de0c4af5 1.20.4=c856a95f 1.21.1=97d1ac72 1.21.10=4c3b522c 1.21.11=12e67998 1.21.4=7b92383b 1.21.5=3b31d7aa 1.21.8=91100191 26.1.2=14837405 26.2=20f0be5e 26.3=e75855af 26.4=0ce9fc2a
Evidence:
- bump-version.ps1 -Version 7.1.2 (19 versions): exit 0, release.ps1 successful for each.
- verify script: 54 jars, 0 bad (one jar per release folder, -7.1.2 name, SHA256SUMS matches, in-jar version 7.1.2, listed in patch notes).
Changed per branch: gradle/shared.properties, changelog/PATCH_NOTES_7.1.2.md, */release/ (mc/1.19.2 also README.md jar names).
Open points: no in-game test of the new jars; untracked local/ in some worktrees left alone; no background tasks running.
