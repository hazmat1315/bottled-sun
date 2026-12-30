// Bottled Sun: recipes for the Long Dark (chapter 13). Everything here is built round the Swarm Heart, which only a full swarm gives, and which is never used up
ServerEvents.recipes(event => {
  const RID = id => 'bottledsun:dark/' + id, H = 'bottledsun:swarm_heart', B = 'bottledsun:'
  const heart = (out, pat, key, id) => { key.H = H; event.shaped(out, pat, key).keepIngredient(H).id(RID(id)) }
  heart(B + 'star_gate', ['ATA', 'PHP', 'RKR'], { A: B + 'answer_book', T: 'mekanism:teleportation_core', P: B + 'pressure_alloy', R: 'mekanism:ingot_refined_obsidian', K: B + 'plasma_core' }, 'star_gate')
  // one for each dead sun, and one more
  heart(B + 'ignition_dock', ['CLC', 'SHS', 'IWI'], { W: B + 'answer_book', C: '#c:circuits/elite', L: 'mekanismgenerators:hohlraum', S: 'sta:steel_casing', I: 'create:industrial_iron_block' }, 'ignition_dock')
  heart(B + 'star_uplink', ['RTR', 'AHW', 'PIP'], { W: B + 'answer_book', R: 'minecraft:lightning_rod', T: 'mekanism:teleportation_core', A: 'mekanism:alloy_atomic', P: B + 'works_plating', I: B + 'intake' }, 'star_uplink')
  heart(B + 'star_jar', ['GSG', 'SHS', 'GLG'], { G: '#c:ingots/refined_glowstone', S: 'dysoncubeproject:solar_sail', L: 'mekanismgenerators:hohlraum' }, 'star_jar')
  // the spark: a Tesla Coil over a depot or belt. 12 million FE takes about five minutes at the coil's standard rate
  event.custom({ type: 'createaddition:charging', ingredients: [{ item: B + 'star_jar' }], energy: [6000000, 12000000, 18000000, 24000000][BSD.n], max_charge_rate: 100000, results: [{ id: B + 'bottled_star' }] }).id(RID('bottled_star'))
  // souvenirs
  event.stonecutting(B + 'dark_tile', B + 'dark_stone').id(RID('dark_tile')); event.stonecutting(B + 'dark_pylon', B + 'dark_stone').id(RID('dark_pylon'))
})
