# Create: Cursed

A Create 6 addon (NeoForge 1.21.1) that connects Create with **Cursed Culling**. 1 mB of liquid cursed energy = 1 CE.

Requires Create 6.0.10+, Create Aeronautics (with Sable 2.0+) and Cursed Culling. Curios is optional.

## Content

- **Liquid Cursed Energy** (fluid + bucket). Made in a heated Create **mixer** from a Cursed Remnant and 250 mB of water, which gives 250 mB. Standing in a pool of it regenerates your CE.
- **Cursed Motor** (rotation generator). Pipe cursed energy into it and scroll on its side to set the speed (±256 RPM). It burns fuel in proportion to its speed (2 mB/t at 256 RPM) and gives 32 SU per RPM. Engineer's goggles show its tank.
- **Cursed Link**. The anchor for your personal CE reservoir. It has a 4,000 mB buffer of its own and also uses any fluid container touching it. Put it against a Create Fluid Tank for a huge reservoir. Right-click with an empty hand to see how much it can reach.
- **Cursed Harness**. Sneak-right-click a Cursed Link to bind it, then wear it in the chest slot or a Curios **back** slot.
  - While worn, it refills your CE from the link at 100 CE/s.
  - Channel (V) while your CE is full to bank the overflow into the reservoir.
  - Works in the same dimension, while the link's chunk is loaded.
- **Curse Ward** (rotation consumer, 8 SU/RPM). While spinning, it projects a veil with an 8–24 block radius that grows with speed. Curses inside take cursed-energy damage every second, and no new curses spawn inside it.
- **Cursed Blade**. Fill an iron sword with 1,000 mB of liquid cursed energy using a **spout**. It's diamond-tier and always hurts curses at full strength.

## Airship parts (Create Aeronautics / Sable)

Both blocks burn liquid cursed energy from an internal tank, which you fill with pipes. They only push when they're part of an assembled Aeronautics ship.

- **Cursed Thruster**. The nozzle points back toward you when you place it, so it pushes the way you were looking. A redstone signal is the throttle: 0 is off and 15 gives 1,200 pN of thrust, using 3 mB/t at full power. The force is applied at the block itself, so thrusters mounted off-centre will also turn the ship. Right-click to see the throttle and fuel.
- **Cursed Floater**. When it switches on, it locks onto its current height and holds the ship there. Floaters share the ship's weight between them, and each one gives at most 400 pN of lift. Right-click to raise the hover height by 2 blocks, or sneak-right-click to lower it. A redstone signal switches it off so the ship can land. Uses 0.25 mB/t.

## Code map

- `Balance.java`: all numbers.
- `block/motor`, `block/link`, `block/ward`: the machines.
- `event/HarnessHandler.java`: harness and fluid-pool logic.
- `physics/`: Sable force helpers and the shared fuelled-propulsion block entity.
- `compat/CuriosCompat.java`: Curios lookup, only loaded when Curios is installed.
