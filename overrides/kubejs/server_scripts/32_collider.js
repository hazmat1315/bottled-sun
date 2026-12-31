// Bottled Sun: recipes for the Halden Collider (mod haldencollider), the bridge between fusion and antimatter.
// Inputs, energy in TeV, fe on top of what the ring itself uses, time in ticks at exactly that energy. A stronger beam is faster (up to 4x) and luckier with 'rare' (up to 3x)
ServerEvents.recipes(event => {
  let bqN = BSD.n, bqBy = (a, b, c, d) => [a, b, c, d][bqN]
  let bqId = id => 'bottledsun:collider/' + id, C = 'haldencollider:', B = 'bottledsun:', JAR = B + 'bottled_sun'
  let bqHas = (id, other) => Item.exists(id) ? id : other
  let bqPt = Item.exists(B + 'platinum_ingot'), CHIP = bqHas(B + 'chip_a', '#c:circuits/ultimate')

  // ---------------------------------------------------------------- the parts. The jar is only given out by the first ending, and it is never used up
  event.shaped(C + 'collider_controller', ['CKC', 'UPU', 'SOS'], { C: CHIP, K: JAR, U: '#c:circuits/ultimate', P: C + 'beam_pipe', S: '#c:plates/steel', O: B + 'plasma_core' }).keepIngredient(JAR).id(bqId('desk'))
  event.shaped(bqBy(12, 6, 4, 3) + 'x ' + C + 'beam_pipe', ['SCS', 'GZG', 'SCS'], { S: '#c:plates/steel', C: '#c:plates/copper', G: '#c:glass_blocks/cheap', Z: '#c:ingots/zirconium' }).id(bqId('pipe'))
  // four magnets are enough for any ring, one in each quarter, so they may cost something. A Supermagnet makes four, plain coils make two
  if (Item.exists(B + 'supermagnet')) event.shaped('4x ' + C + 'bending_magnet', ['SIS', 'PMP', 'SIS'], { S: '#c:plates/steel', I: 'tfmg:copper_wire', P: C + 'beam_pipe', M: B + 'supermagnet' }).id(bqId('magnet_super'))
  event.shaped('2x ' + C + 'bending_magnet', ['SES', 'PAP', 'SES'], { S: '#c:plates/steel', E: 'tfmg:electromagnetic_coil', P: C + 'beam_pipe', A: 'mekanism:alloy_atomic' }).id(bqId('magnet'))
  event.shaped(bqBy(4, 2, 2, 1) + 'x ' + C + 'accelerator_cavity', ['ZWZ', 'PLP', 'ZKZ'], { Z: '#c:ingots/zirconium', W: '#c:circuits/elite', P: C + 'beam_pipe', L: 'mekanism:laser_amplifier', K: JAR }).keepIngredient(JAR).id(bqId('cavity'))
  event.shaped(C + 'injector', [' H ', 'PLP', 'SAS'], { H: 'minecraft:hopper', P: C + 'beam_pipe', L: 'mekanism:laser_amplifier', S: '#c:plates/steel', A: 'mekanism:alloy_atomic' }).id(bqId('injector'))
  event.shaped(bqBy(2, 2, 1, 1) + 'x ' + C + 'cryo_pump', ['CMC', 'TPT', 'CSC'], { C: '#c:plates/copper', M: 'create:mechanical_pump', T: 'tfmg:steel_fluid_tank', P: C + 'beam_pipe', S: '#c:circuits/elite' }).id(bqId('cryo_pump'))
  event.shaped(C + 'detector', ['CKC', 'GPG', 'ALA'], { C: CHIP, K: JAR, G: 'ae2:quartz_vibrant_glass', P: C + 'beam_pipe', A: 'mekanism:alloy_atomic', L: B + 'plasma_core' }).keepIngredient(JAR).id(bqId('detector'))
  // a hall takes 40 shells and 80 yokes: five crafts of each on Medium
  event.shaped(bqBy(10, 8, 8, 5) + 'x ' + C + 'detector_tracker', ['SWS', 'WEW', 'SWS'], { S: ['ae2:silicon', 'tfmg:silicon_ingot'], W: '#c:wires/copper', E: '#c:circuits/elite' }).id(bqId('tracker'))
  event.shaped(bqBy(20, 16, 16, 10) + 'x ' + C + 'detector_yoke', ['SSS', 'SRS', 'SSS'], { S: '#c:ingots/steel', R: 'minecraft:white_dye' }).id(bqId('yoke'))

  // ---------------------------------------------------------------- collisions
  let bqTag = (tag, count) => ({ tag: tag, count: count || 1 }), bqItem = (item, count) => ({ item: item, count: count || 1 })
  let bqOut = (id, count, chance) => ({ id: id, count: count || 1, chance: chance === undefined ? 1 : chance }), bqRare = (id, count, chance) => ({ id: id, count: count || 1, chance: chance, rare: true })
  let bqGo = (id, inputs, energy, mfe, time, results) => event.custom({ type: 'haldencollider:colliding', inputs: inputs, energy: energy, fe: mfe * 1000000, time: time, results: results }).id(bqId('colliding/' + id))

  // cheap metals into dearer ones. The first three are for the first small ring
  bqGo('gold', [bqTag('c:ingots/lead', 8)], bqBy(25, 30, 35, 40), 80, 300, [bqOut('minecraft:gold_ingot', bqBy(6, 4, 3, 2)), bqRare('minecraft:gold_ingot', 4, 0.2)])
  bqGo('helium3', [bqTag('c:dusts/lithium', 4)], bqBy(25, 32, 40, 45), 150, 400, [bqOut(B + 'helium3', bqBy(4, 3, 2, 2)), bqRare(B + 'helium3', 2, 0.25)])
  bqGo('titanium', [bqTag('c:ingots/iron', 8)], bqBy(35, 42, 50, 60), 200, 400, [bqOut('northstar:titanium_ingot', bqBy(4, 3, 2, 2)), bqRare('mekanism:ingot_osmium', 2, 0.2)])
  bqGo('tungsten', [bqTag('c:ingots/lead', 6), bqTag('c:ingots/iron', 6)], bqBy(50, 62, 75, 85), 300, 500, [bqOut('northstar:tungsten_ingot', bqBy(4, 3, 2, 2)), bqRare('minecraft:netherite_scrap', 1, 0.08)])
  if (bqPt) bqGo('platinum', [bqTag('c:ingots/gold', 4)], bqBy(55, 70, 80, 95), 400, 600, [bqOut(B + 'platinum_ingot', bqBy(2, 1, 1, 1)), bqRare(B + 'platinum_ingot', 1, bqBy(0.4, 0.3, 0.2, 0.15))])
  // the ring eats nuclear waste, the opposite of what the reactor does
  bqGo('waste', [bqItem('sta:nuclear_waste', 6)], bqBy(60, 75, 90, 100), 500, 600, [bqOut('mekanism:ingot_lead', 4), bqOut('mekanism:pellet_plutonium', 1, bqBy(1, 0.8, 0.65, 0.5)), bqRare('mekanism:pellet_polonium', 1, bqBy(0.35, 0.25, 0.2, 0.15))])

  // antimatter without the Phase Shifter: no polonium and no nuclear waste, but a real ring, helium-3 and patience. The SPS needs 50 pellets worth of polonium, 20,000 million FE and about 20 minutes for one (Medium)
  bqGo('antimatter', [bqTag('c:ingots/osmium', 4), bqItem(B + 'helium3', 2)], bqBy(80, 100, 120, 140), bqBy(5000, 8000, 12000, 16000), bqBy(3600, 6000, 7200, 9000), [bqOut('mekanism:pellet_antimatter', 1, bqBy(1, 0.8, 0.65, 0.5)), bqRare('mekanism:pellet_antimatter', 1, bqBy(0.3, 0.2, 0.15, 0.1))])

  // strange matter: the thing you build the really big ring for
  bqGo('strange_matter', [bqTag('c:pellets/antimatter', 1), bqTag('c:ingots/refined_obsidian', 4)], bqBy(120, 150, 180, 210), bqBy(4000, 8000, 12000, 16000), 4800, [bqOut(B + 'helium3', 4), bqRare(C + 'strange_matter', 1, bqBy(0.6, 0.4, 0.3, 0.25))])
  bqGo('strange_antimatter', [bqItem(C + 'strange_matter', 1), bqTag('c:ingots/osmium', 16)], bqBy(120, 150, 180, 210), bqBy(6000, 12000, 18000, 24000), 4800, [bqOut('mekanism:pellet_antimatter', bqBy(5, 4, 3, 3)), bqRare('mekanism:pellet_antimatter', 1, 0.25)])
  if (Item.exists(B + 'exotic_matter') && Item.exists(B + 'quasicrystal')) event.shapeless('4x ' + B + 'exotic_matter', [C + 'strange_matter', B + 'quasicrystal', B + 'quasicrystal', B + 'quasicrystal', B + 'quasicrystal']).id(bqId('exotic_matter'))
})
