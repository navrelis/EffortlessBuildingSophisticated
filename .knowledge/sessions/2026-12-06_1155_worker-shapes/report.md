# shapes report (task 1: audit fixes on mc/1.21.1)
Changed: buildmode/ShapeMath.java (new: shell/fill/inEllipse), buildmodes/{TerrainMound,Circle,Cone,Pyramid,Sphere,SlopeFloor}.java; tests TerrainMoundTest, ShapeFixesTest, ShapeTestSupport (common/src/test, run on all loaders).
Each mode got a pure static overload (no Player/ModeOptions); old signatures delegate. TerrainMound.Type enum added (ModeOptions.ActionEnum cannot init in unit tests).
Evidence: ./build-all.ps1 -> all 4 loaders BUILD SUCCESSFUL incl. unit tests; fabric runGametest -> "All 51 required tests passed".
Terrain/ellipsoid/cone counts equal proto.py exactly (30 terrain cases, 5 sphere, 5 cone). PNGs: F:/Coding/EffortlessBuildingRemastered/local/shapes/java_terrain_types.png, java_hollow.png (+ java_dump.txt).
Open points: Slope/Wall direction = first click -> second click (slope descends toward 2nd click) - assumption; Pyramid keeps old step sizes (equal-steps optional, not done); Cone/Pyramid/Terrain step-2 preview still Circle/Floor; filled Ellipse (non-square Circle) is slightly asymmetric from old atan2 float code (pre-existing, not touched); hollow circles now thinner. Not verified in-game.
Shape ideas: Dome (S, half ellipsoid), Arch (M), Torus/ring (M), Spiral stairs (M-L), Stairs/ramp (S), Cylinder caps/hollow top (S).
