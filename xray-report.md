# xray report (plan row I11)
Break preview outline is now also drawn dimly through terrain.

Changed files (render only):
- `create/catnip/outliner/Outline.java`: `OutlineParams.seeThrough()` flag.
- `create/catnip/outliner/BlockClusterOutline.java`: `renderSeeThrough` draws a copy of the cluster's faces (15% alpha)
  and edges (35% alpha) with no depth test, in the early buffer phase; the normal outline is drawn on top as before.
  Same visibleEdges/visibleFaces, so vertex count at most doubles, no new batching.
- `create/catnip/render/OutlineRenderTypes.java`: `outlineXray()` / `outlineXrayFaces()`, translucent, color-only write.
- `render/PreviewRenderHelper.java`: `showCluster(..., boolean seeThrough)` overload (old signature unchanged).
- `render/BlockPreviews.java`: break previews (valid, invalid, pending-break) pass `true`. Place preview unchanged.

Key finding: `RenderStateShard.NO_DEPTH_TEST` does NOT disable depth in world rendering on 1.21.1 (its setup skips
GL_ALWAYS, depth test stays enabled). `BuildRenderTypes.LINES/PLANES` use it too and are therefore depth tested in
practice. The new types force `depthFunc(GL_ALWAYS)` through a custom LayeringStateShard (restored to GL_LEQUAL).

Evidence:
- `build-all.ps1`: "All loader builds succeeded."; Fabric `gradlew test` green.
- `xray-shot.png`: a 5x2x4 break selection fully behind a 1-thick stone wall, its box visible through the wall
  (made with a temporary smoke scenario calling `showCluster(..., true)` every tick; scenario not committed).
- Progressive-break outline: generic path, any cluster outline with `seeThrough()` gets it. Not tested with a real job.

Open points: alpha factors 0.35/0.15 are constants in `renderSeeThrough`; the showAABB break box ("break" slot, reach
outline) is not see-through. Not run on NeoForge/Forge clients (they build).
