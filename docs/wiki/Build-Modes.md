# Build modes

### How the clicks work

- **One click:** Disable and Single.
- **Two clicks:** Line, Wall, Floor, Circle. Click 1 sets the start, click 2 places.
- **Three clicks:** Cube, Diagonal Line, Diagonal Wall, Slope Floor, Cylinder, Sphere, Dome, Torus, Pyramid, Cone, Arch, Stairs, Spiral Staircase, Terrain Mound. Click 1 sets the start, click 2 a point at the **same height** (the base), click 3 the **height** (look up or down along the vertical line above the second point) and places.

Right-clicks place, left-clicks break the same shape. Options are shared between modes (for example *Filling* is one setting for all modes that have it) and go back to their defaults when you restart the game.

### Options

| Option | Choices | Default | Modes |
|---|---|---|---|
| Build Speed | Normal, Fast | Normal | Single |
| Filling | Filled, Hollow | Filled | Wall, Floor, Diagonal Wall, Circle, Cylinder, Sphere, Dome, Torus, Pyramid, Cone, Arch, Stairs, Spiral Staircase, Terrain Mound |
| Filling (cube) | Filled, Hollow, Skeleton | Filled | Cube |
| Line Thickness | 1, 3 or 5 Blocks Thick | 1 | Line, Diagonal Line, Arch (depth) |
| Raised Edge | Short Edge, Long Edge | Short Edge | Slope Floor |
| Start Point | Corner, Middle | Corner | Circle, Cylinder, Sphere, Dome, Torus, Cone, Spiral Staircase, Terrain Mound |
| Top and Bottom | Open, Closed | Open | Cylinder (only when Hollow) |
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
- **Diagonal Wall** (3 clicks) - a diagonal line on the floor (clicks 1 and 2) raised to the height of click 3. *Filled*, or *Hollow* (bottom and top line plus both end columns). Always one block thick; it always reaches the last click.
- **Slope Floor** (3 clicks) - a ramp: clicks 1 and 2 set the rectangle, click 3 the height of the raised side. *Raised Edge*: slope along the *Short Edge* or the *Long Edge*. Line Thickness does not affect it. The ramp always reaches the last click.

### Circular modes

- **Circle** (2 clicks) - a flat circle or ellipse. Start Point; *Filled* disc or *Hollow* ring (closed, no gaps). One block wide, it is a line.
- **Cylinder** (3 clicks) - a circle extruded to a height. Start Point; filled or hollow tube. *Top and Bottom* (hollow only): **Open** leaves the tube open, **Closed** adds a floor and a ceiling.
- **Sphere** (3 clicks) - size on the floor, then height: spheres and real ellipsoids. Start Point; *Filled* ball or *Hollow* shell (closed, no gaps).
- **Dome** (3 clicks) - the upper half of an ellipsoid standing on the base ellipse (clicks 1 and 2), as high as click 3 (below the base if click 3 is lower). Start Point; *Filled*, or *Hollow*: a shell that is closed on the sides and top and open at the bottom.
- **Torus** (3 clicks) - a ring lying flat. Clicks 1 and 2 give the outer ellipse, click 3 the thickness of the tube. Start Point; *Filled* or *Hollow* (a pipe; closed even when the tube is thicker than the ring). A 1x1 torus is one block.

### Roof modes

- **Pyramid** (3 clicks) - a rectangular base shrinking layer by layer up (or down) to the height. *Hollow* is a closed shell with no gaps.
- **Cone** (3 clicks) - a round base narrowing to a point, with the tip in the centre. Start Point; *Filled* or *Hollow* (closed outer surface, no gaps).

### Arch, stairs and spiral

- **Arch** (3 clicks) - a half ellipse standing upright. Clicks 1 and 2 give the span (along the longer horizontal side), click 3 the height at the crown. *Line Thickness* (1, 3 or 5) sets the depth of the arch, centred on the first click. *Filled* is the whole half ellipse (a gate wall), *Hollow* only the curve.
- **Stairs** (3 clicks) - a staircase over the rectangle of clicks 1 and 2, rising along its longer side from the first click up to the height of click 3 (going down if click 3 is lower). Every column is one tread. *Filled* also fills the support below, *Hollow* places only the tread and the riser up to it; steeper than 1:1 it starts on the ground.
- **Spiral Staircase** (3 clicks) - clicks 1 and 2 give the centre and the radius, click 3 the height. One step per layer, turning counter-clockwise, with a full turn every few steps (always enough for headroom). Since 7.1.0 each tread is a wedge that reaches the centre post in one piece at every size, with no floating blocks. Start Point; *Filled* adds a central pillar, *Hollow* leaves only the steps.

### Terrain Mound

**Terrain Mound** (3 clicks) - *"Build natural-looking terrain shapes."* Click 1 sets the centre (or corner), click 2 the radius (at least 1), click 3 the maximum height (up to your max blocks per axis).

- *Filling:* **Filled** fills from the base up to the surface, **Hollow** is a closed skin (no holes) with an empty inside.
- *Natural Variation:* **Natural** (default) shapes smooth, natural-looking hills, **Smooth** keeps the shape clean. The shape is the same every time, so the preview does not flicker and you get exactly what you saw.
- The terrain never rises above the height you clicked. The direction of Slope and Wall comes from your clicks (towards the second click), not from where the camera looks.
- *Terrain Shape:*
  - **Mound** - a rounded hill.
  - **Slope** - a ramp, highest at the first click and running down towards the second click.
  - **Flat** - a plateau with stepped, irregular edges.
  - **Mountain** - a sharp, terraced peak.
  - **Wall** - a cliff that rises gently from the first click and drops off steeply at the far side.

![Terrain Mound options in the radial menu](https://media.forgecdn.net/attachments/2343/778/03-terrain-mound-options-png.png)
