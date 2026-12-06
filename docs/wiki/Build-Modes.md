# Build modes

### How the clicks work

- **One click:** Disable and Single.
- **Two clicks:** Line, Wall, Floor, Circle. Click 1 sets the start, click 2 places.
- **Three clicks:** Cube, Diagonal Line, Diagonal Wall, Slope Floor, Cylinder, Sphere, Pyramid, Cone, Terrain Mound. Click 1 sets the start, click 2 a point at the **same height** (the base), click 3 the **height** (look up or down along the vertical line above the second point) and places.

Right-clicks place, left-clicks break the same shape. Options are shared between modes (for example *Filling* is one setting for all modes that have it) and go back to their defaults when you restart the game.

### Options

| Option | Choices | Default | Modes |
|---|---|---|---|
| Build Speed | Normal, Fast | Normal | Single |
| Filling | Filled, Hollow | Filled | Wall, Floor, Diagonal Wall, Circle, Cylinder, Sphere, Pyramid, Cone, Terrain Mound |
| Filling (cube) | Filled, Hollow, Skeleton | Filled | Cube |
| Line Thickness | 1, 3 or 5 Blocks Thick | 1 | Line, Diagonal Line |
| Raised Edge | Short Edge, Long Edge | Short Edge | Slope Floor |
| Start Point | Corner, Middle | Corner | Circle, Cylinder, Sphere, Cone, Terrain Mound |
| Natural Variation | Smooth, Natural | Natural | Terrain Mound |
| Terrain Shape | Mound, Slope, Flat, Mountain, Wall | Mound | Terrain Mound |

**Start Point:** with *Corner* your first click is a corner of the shape's bounding box and the second click the opposite corner; with *Middle* the first click is the centre and the second sets the radius.

### Basic modes

- **Disable** - *"Disable mod and use vanilla placement rules."* Your modifiers and Quick Replace still apply to blocks you place by hand.
- **Single** - *"Like vanilla, but with increased reach and placement preview."* One block per click at your placement reach. *Build Speed:* Normal repeats every 4 ticks while holding the button, Fast every tick.
- **Line** (2 clicks) - a straight line along X, Y or Z (the axis that best matches where you look). *Line Thickness* 1, 3 or 5 gives a square cross-section.
- **Wall** (2 clicks) - a vertical wall along X or Z. *Filled* or *Hollow* (outer frame only).
- **Floor** (2 clicks) - a horizontal rectangle at the height of click 1. *Filled* or *Hollow* (outline only).
- **Cube** (3 clicks) - floor corners, then height. *Filled*, *Hollow* (six faces, empty inside) or *Skeleton* (twelve edges).

### Diagonal modes

- **Diagonal Line** (3 clicks) - a straight line in any direction, from click 1 to the point set by clicks 2 and 3. Line Thickness 1, 3 or 5.
- **Diagonal Wall** (3 clicks) - a diagonal line on the floor (clicks 1 and 2) raised to the height of click 3. *Filled*, or *Hollow* (bottom and top line plus both end columns). Always one block thick.
- **Slope Floor** (3 clicks) - a ramp: clicks 1 and 2 set the rectangle, click 3 the height of the raised side. *Raised Edge*: slope along the *Short Edge* or the *Long Edge*.

### Circular modes

- **Circle** (2 clicks) - a flat circle or ellipse. Start Point; *Filled* disc or *Hollow* ring.
- **Cylinder** (3 clicks) - a circle extruded to a height. Start Point; filled or hollow tube.
- **Sphere** (3 clicks) - size on the floor, then height: spheres and ellipsoids. Start Point; *Filled* ball or *Hollow* shell.

### Roof modes

- **Pyramid** (3 clicks) - a rectangular base shrinking layer by layer up (or down) to the height. *Hollow* keeps the base and top layers full and only the outline of the layers in between.
- **Cone** (3 clicks) - a round base narrowing to a point. Start Point; *Filled* or *Hollow* (outer surface only).

### Terrain Mound

**Terrain Mound** (3 clicks) - *"Build natural-looking terrain shapes."* Click 1 sets the centre (or corner), click 2 the radius (at least 1), click 3 the maximum height (up to your max blocks per axis).

- *Filling:* **Filled** fills from the base up to the surface, **Hollow** places only the surface layer.
- *Natural Variation:* **Natural** (default) adds an uneven, natural surface, **Smooth** keeps the shape clean. It applies to shapes more than 2 blocks high. The variation is fixed per spot, so the preview does not flicker and you get exactly what you saw.
- *Terrain Shape:*
  - **Mound** - a rounded hill.
  - **Slope** - a ramp, highest on the side nearest to you, running down in the direction you look.
  - **Flat** - a plateau with stepped, irregular edges.
  - **Mountain** - a sharp, terraced peak.
  - **Wall** - a cliff that rises gently from your side and drops off steeply at the far side.

  Slope and Wall turn to match the direction you look when you build.

![Terrain Mound options in the radial menu](https://media.forgecdn.net/attachments/2343/778/03-terrain-mound-options-png.png)
