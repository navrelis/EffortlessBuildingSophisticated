## Task: security fixes (audit-core S1-S5, B1-B4, B9, 8.2)
Branch claude/nice-archimedes-92d530, rebased on mc/1.21.1.
- S1 RequestChecks: state must belong to item, item held or in held bag, operator blocks need op creative; break packet clears states.
- S2 BlockSet.decode bounded (max blocks, palette 1024, index check).
- S3/B3 RequestBudget + validation.maxRequestsPerSecond (30), one pending break, 16 queued, apply time clamped to +40.
- S4 ModifierLimits.sanitize (8 modifiers, known keys, reach cap); S5 long maths in reach check.
- B1 bag charged once; B2 dimension in DelayedEntry; B4 client limit only for BuilderChain set; B9 ice returns true.
- 8.2 new lang keys (en_us only).
Evidence: build-all.ps1 OK; Fabric unit tests + runGametest 68/68; runSmokeServer Fabric 14 checks, NeoForge 17 checks PASSED.
Open: B9 only runs on NeoForge/Forge (Fabric stub); operator list has version-specific blocks; S5 shape check needs design A; held-item rule applies in survival too; worktree was wiped once and redone. No background tasks left running.
