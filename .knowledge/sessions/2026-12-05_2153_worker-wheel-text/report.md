# wheel-text (in progress)
- Text: RadialMenu drew the hovered mode's `modedescription.*` string in gray at middleY+100 (below the wheel, above the hotbar). Only normal, normal_plus, pyramid, cone, terrain_mound had non-empty descriptions, so only they showed it. It is the wheel's own mode description (no separate tooltip); removed.
- Removed: draw call + fields descriptionTextColor/buildModeDescriptionHeight (RadialMenu), BuildModeEnum.getDescriptionKey, 15 modedescription keys (en_us.json). Action-button descriptions (ModeOptions.getDescriptionKey) kept.
- Builds/tests: pending.
