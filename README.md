# Better Rivers Vanilla – WorldPainter Plugin Documentation

Better Rivers Vanilla is a WorldPainter layer plugin that turns painted river areas into shaped riverbeds when you export a Minecraft world. It deepens the bed, shapes the banks and bends, and can cut channels into hillsides. It is the version of Better Rivers without the Conquest Reforged features, so it needs no other mods.

## Overview

You paint the river with the Better Rivers Vanilla layer. On export, the plugin carves the bed under the painted area, fills it with water, and optionally dresses the bed and cliffs with materials of your choice.

| Item | Value |
|---|---|
| Plugin name | Better Rivers Vanilla (`org.riverlayers`), version 1.0.0 |
| WorldPainter | 2.27.1 (the version the plugin is built against) |
| Java | 17 |
| Minecraft | 1.20.1 (tested with Fabric) |

The layer has one settings dialog ("River layer settings") with three groups of controls: Shape, Material and Terrain carving.

## Interface

The River layer settings dialog lists the Shape, Material and Terrain carving controls from top to bottom, with a live preview of the river on the right.

### River Layer

![River layer settings dialog](images/river-layer-settings-dialog.jpg)

## Installing

You must use Dude's plugin loader to use this plugin.

Install either Better Rivers or Better Rivers Vanilla, not both: they use the same internal names and would clash. River layers made with Better Rivers still open in this version, and their Conquest settings are ignored. Bank layers and Arda mist are not part of this version either: a Bank layers layer already in a world does nothing and can be deleted.

## Quick start

1. Create a Better Rivers Vanilla layer and open its settings. Choose a depth and a bank steepness.

2. Paint the layer where you want rivers. The painted shape is the river's outline at the surface; draw it as wide as you want the water to be.

3. Export the world. The plugin works on the exported area plus a 256-block margin, so rivers that cross tile or region edges stay consistent.

4. Inspect the result in game. Water, banks and bed are produced at export time, not in the WorldPainter preview.

A good first setting is depth 6, bank steepness 5, bend erosion 2, smooth water off, and "River cuts into terrain" on.

## Settings reference

Every control in the layer editor, with its range and default.

### Shape controls

#### Riverbed depth

**Range (default):** 1–32 blocks (4)

![Riverbed depth slider at 1 block](images/riverbed-depth-slider-at-1-block.png)

![Riverbed depth slider at 32 blocks](images/riverbed-depth-slider-at-32-blocks.png)

How deep the river is cut below the surface at its deepest.

![A shallow river in game](images/a-shallow-river-in-game.jpg)

![A deeper river in game](images/a-deeper-river-in-game.jpg)

#### Bank steepness

**Range (default):** 1–20 (5)

![Bank steepness slider at 1](images/bank-steepness-slider-at-1.png)

![Bank steepness slider at 20](images/bank-steepness-slider-at-20.png)

How quickly the bed drops from the bank. Low values give a gentle V from the bank to the centre. High values squeeze the slope towards the edge, so the bed drops steeply at the bank and stays flat further in. Above 10 the slope limit is lifted progressively.

![River cross-section at bank steepness 1](images/river-cross-section-at-bank-steepness-1.jpg)

![River cross-section at bank steepness 20](images/river-cross-section-at-bank-steepness-20.jpg)

#### Bend erosion

**Range (default):** 0–10 (2)

![Bend erosion slider at 0](images/bend-erosion-slider-at-0.png)

![Bend erosion slider at 10](images/bend-erosion-slider-at-10.png)

Makes bends asymmetric: a deep channel and cliff on the outside of a bend and a shallow bar on the inside. 0 turns it off. The effect follows how sharp the bend is.

![A river bend with bend erosion 0](images/a-river-bend-with-bend-erosion-0.jpg)

![A river bend with bend erosion 10](images/a-river-bend-with-bend-erosion-10.jpg)

#### Water surface

**Range (default):** 0–2 (0)

![Water surface slider: Off](images/water-surface-slider-off.png)

![Water surface slider: 1 - stepped water](images/water-surface-slider-1-stepped-water.png)

![Water surface slider: 2 - smooth water](images/water-surface-slider-2-smooth-water.png)

0 = off. 1 = stepped water, with partial water layers so the surface slopes between whole-block levels and never rises above the banks. 2 = smooth water, with each layer spread over several blocks so the surface is one continuous line.

![River water with water surface Off](images/river-water-with-water-surface-off.jpg)

![River water with water surface 1 - stepped water](images/river-water-with-water-surface-1-stepped-water.jpg)

![River water with water surface 2 - smooth water](images/river-water-with-water-surface-2-smooth-water.jpg)

With water surface 0, each column's water follows the ground it was cut from. The exporter then tidies the surface steps and the water's edge (see the next section).

### Material controls

A list of rules replaces blocks on the riverbed and the cliffs. The first rule that fits a spot is used.

#### Material list

![Material list](images/material-list.png)

![Material list with minecraft:blackstone](images/material-list-with-minecraft-blackstone.png)

The riverbed and cliff materials, in order. The first one that fits a spot is used. Remove deletes the selected entry; Up and Down change its order.

#### Block ID or custom material

![Block ID or custom material](images/block-id-or-custom-material.png)

![Block ID or custom material: minecraft:blackstone](images/block-id-or-custom-material-minecraft-blackstone.png)

Add a block such as `minecraft:stone` or a custom material from the project. can also edit existing materials.

![Riverbed and cliffs in minecraft:blackstone](images/riverbed-and-cliffs-in-minecraft-blackstone.jpg)

#### Place on slope

![Place on slope: Any slope](images/place-on-slope-any-slope.png)

![Place on slope: Above](images/place-on-slope-above.png)

![Place on slope: Below](images/place-on-slope-below.png)

Any slope, only slopes steeper than the angle, or only slopes gentler than it.

#### Slope angle

![Slope angle: 0](images/slope-angle-0.png)

![Slope angle: 45](images/slope-angle-45.png)

In degrees: 0 is flat, 45 is one block up per block, 90 is a vertical wall.

![Riverbed and cliffs in minecraft:blackstone](images/riverbed-and-cliffs-in-minecraft-blackstone.jpg)

![Slope angle in game](images/slope-angle-in-game.jpg)

#### Centre out to (blocks from bank)

![Centre out to: 0](images/centre-out-to-0.png)

![Centre out to: 10](images/centre-out-to-10.png)

![Material list: blackstone to 10, sand to 20](images/material-list-blackstone-to-10-sand-to-20.png)

The material covers the river from the centre out to this distance from the bank. 0 covers everything, right to the bank and the cliffs. materials with higher values overwrite materials with lower values.

![Riverbed and cliffs in minecraft:blackstone](images/riverbed-and-cliffs-in-minecraft-blackstone.jpg)

![Centre out to in game](images/centre-out-to-in-game.jpg)

![Centre out to in game, several materials](images/centre-out-to-in-game-several-materials.jpg)

### Terrain carving

#### River cuts into terrain, max slope

**Range (default):** angle in degrees (20)

![River cuts into terrain, max slope 1](images/river-cuts-into-terrain-max-slope-1.png)

![River cuts into terrain, max slope 20](images/river-cuts-into-terrain-max-slope-20.png)

Where the ground is steeper than the angle, the river keeps to the angle and cuts a steep, rough V-shaped channel into the ground instead of following it.

![River cut into terrain at max slope](images/river-cut-into-terrain-at-max-slope.jpg)

![River cut into terrain, second view](images/river-cut-into-terrain-second-view.jpg)

#### Cut wall angle

**Range (default):** degrees from vertical, 1–80 (20)

![Cut wall angle control](images/cut-wall-angle-control.png)

![Cut wall angle control at 80](images/cut-wall-angle-control-at-80.png)

How far the walls the cut leaves beside the river lean back from vertical. Low values give steep walls, 1 is nearly sheer; high values give gentle banks and a wider cut. The default of 20 matches the fixed angle used before this setting existed. A wall gentler than the default keeps its angle only for the first 12 blocks from the water, then rises at the default angle to meet the ground, so a gentle setting does not cut a hillside down for tens of blocks. It applies around waterfalls too: the face beside the fall stays straight up to the level the water falls from, and the angled wall starts from there. Needs "River cuts into terrain".

![Cut wall angle in game](images/cut-wall-angle-in-game.jpg)

![Cut wall angle with waterfalls in game](images/cut-wall-angle-with-waterfalls-in-game.jpg)

#### Staggered cut

**Range (default):** on/off (off)

![Staggered cut checkbox](images/staggered-cut-checkbox.png)

![Staggered cut checkbox ticked](images/staggered-cut-checkbox-ticked.png)

Cuts the walls in ledges and cliffs, like an eroded gorge, instead of one even slope. Each step is a sheer face about 4–6 blocks high with a flat ledge at least 2 blocks deep, and each ledge runs along the gorge as a shelf for a good stretch before it steps up or down. The ledges and faces are left a little rough (up to about two thirds of a block) and the edges of the ledges are ragged, so they read as naturally eroded rock. The ledges never cut deeper than the even wall and on average follow the cut wall angle, so a steep angle leaves room for only one or two ledges and a wider angle gives more. Needs "River cuts into terrain".

![Staggered cut in game](images/staggered-cut-in-game.jpg)

![Staggered cut in game, second view](images/staggered-cut-in-game-second-view.jpg)

#### Round the top edge over

**Range (default):** blocks, 0–8 (3)

![Round the top edge over control](images/round-the-top-edge-over-control.png)

Curves the top edge of a cut wall over into the surrounding terrain instead of ending in a sharp lip, by lowering the ground just behind the edge. The number is how far back from the edge the curve reaches and about how far the ground drops at the edge; 0 leaves the edge sharp. The curve is at most half as deep as the wall is high, so walls under 3 blocks are left alone. It never lowers ground to within a block of the water. It rounds the whole length of the cut. Within 3 blocks of a waterfall the ground is never cut below a block above the top of that fall, so the edge is not cut back behind the fall. The ground only eases off moving away from the edge, so no lone lowered row is left further back. Needs "River cuts into terrain".

![Round the top edge over in game](images/round-the-top-edge-over-in-game.jpg)

![Round the top edge over in game, second view](images/round-the-top-edge-over-in-game-second-view.jpg)

#### Waterfalls, carve at most

**Range (default):** blocks (4)

![Waterfalls, carve at most 4 blocks](images/waterfalls-carve-at-most-4-blocks.png)

![Waterfalls, carve at most 20 blocks](images/waterfalls-carve-at-most-20-blocks.png)

Where the river would have to cut deeper below the surface than this, it stays shallow and drops in a sheer eroded wall with water falling down it. The block under the foot of each fall becomes water where the pool is in front of it, and where the foot is level with the top of the pool it pours into, it is turned to water so the pool lies flat. Needs "River cuts into terrain".

![Waterfalls in game](images/waterfalls-in-game.jpg)

![Waterfalls in game, second view](images/waterfalls-in-game-second-view.jpg)

## How the export works

The exporter runs in two phases, carving and then adding features, one WorldPainter tile or region at a time.

### Carving

1. **Bed profile.** The depth at each painted column comes from its distance to the bank and the Bank steepness setting.

2. **Bend erosion.** Bends get a deep outside and a shallow inside, then the profile is smoothed along and across the river.

3. **Slope limits.** The bed may not be steeper than a limit that rises with the steepness setting, and bumps are filled in.

4. **Terrain cut.** With "River cuts into terrain", the ground beside the river is cut back in walls at the cut wall angle (optionally in ledges, with a rounded top edge) (and waterfalls are made where the cut would be too deep). The cut looks well beyond the exported tile so neighbouring tiles agree.

5. **Water.** The bed is carved and the river filled with water, following the water surface setting. At each point along the river the water is level from bank to bank and held no higher than the lower bank, so it only slopes down along the river.

6. **River mouth.** Where the river runs into existing water (a lake or the sea), its bed opens out in a fan that widens away from the river and slopes gently down until it meets the bed of the water. The fan keeps the material of that bed, and its edges blend into the bed beside it. A beach standing out of the water is cut only where the river itself runs through it, and its edge is rounded off. The mouth is cut once the whole export is finished, so it fits whatever other layers (Slabify, say) made of the bed, and the fan uses the block on top of that bed. A river painted out over existing water does not reshape that water’s bed.

### Adding features

After carving, the exporter dresses the result in this order:

1. Tidy the water edge and surface steps (water surface 0 only).

2. Place waterfalls and replace bed materials with the Material rules.

3. Open the foot of each waterfall into its pool, and bring the water right up to the walls.

4. Cover bare wall faces, and any of the terrain's own rock left showing, with the wall material.

5. Fill dry notches in the river with water.

6. Fill slots in the bed under the water: along the foot of the wall, and anywhere the bed is higher on two opposite sides of a one-block-wide slot. A slot is filled in whole blocks, where it is at least half a block deep.

7. Cover stone or soil left showing in the cut with the wall material, except blocks of the material rules’ own materials.

8. Make the water at the foot of each waterfall full blocks.

9. Finish the waterfalls: the block under each foot, and the foot level with the pool (see Waterfalls above). Step 6 then runs again.

10. Clean the water line: wall material in the water's top row becomes the bed material, or water where the water beside it is shallow. Wall material rising out of the water with more wall above it, where the river cuts into the terrain, stays.

11. Fill water left lying on the cut ground outside the painted river, so the water's edge follows the paint.

12. At the very top of the river’s edge, just under the water’s surface, a whole block of wall material becomes the bed’s material for flat ground. In the river the slope for the material rules is measured on the smooth bed. Walls cut into the terrain and waterfall faces keep their rock.

13. Once the whole export is finished, raise any bank lower than the water beside it with whole blocks of its own material, where the water is at least half a block deep. This runs after the neighbouring areas are exported, so banks on the edge of an area are raised too.

The exporter works on the exported area plus a 256-block margin (wide rivers need a long reach to work out their depth), and the far-field terrain cut samples much further out, so rivers crossing tile edges should join up.

## Recipes and tips

| Look you want | Settings to start from |
|---|---|
| Gentle lowland stream | Depth 3–4, bank steepness 2–3, bend erosion 2–4, cut into terrain on with angle 5–10 |
| Meandering river with pools | Depth 8–12, bend erosion 8–10. The outside of each bend gets a deep channel and cliff |
| Canyon or gorge | Depth 12 or more, bank steepness 12–20, cut into terrain on, a steep max slope |
| Calm flat water | Water surface 2 for a continuous surface, or 0 with the tidy pass |

Tips:

- Deep rivers with a low steepness are inherently steep near the bank. A 25-block-wide river 13 blocks deep needs a slope close to 1 block per block. That slope is built from full blocks and looks stepped.
- Very wide rivers (about 100 blocks) have wide bends. Bend erosion is smoothed over a distance that grows with the river's half-width, up to 20 blocks, judged on the river's width where each block is, so neighbouring regions build the same bed.
- Set the cut angle low (about 2 degrees) for the gentlest cut walls.
- Slabify or another layer can be painted over the sea at a river’s mouth: the mouth is cut after it and uses the block on top of its bed.
