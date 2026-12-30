// Bottled Sun: recipes for chapter 10 (antimatter) and chapter 12 (the Dyson swarm)
ServerEvents.recipes(event => {
  const RID = id => 'bottledsun:sky/' + id
  const JAR = 'bottledsun:bottled_sun', PLAN = 'bottledsun:rev10_plan'

  // ---------------------------------------------------------------- the Supercritical Phase Shifter. The jar is only given out by the first ending, and it is never used up
  event.remove({ id: 'mekanism:sps_casing' }); event.remove({ id: 'mekanism:supercharged_coil' })
  // the smallest legal SPS needs 60 casings plus 3 ports (72 casings in all). At one casing for four polonium pellets that was 288 pellets
  event.shaped('8x mekanism:sps_casing', ['HPH', 'AKA', 'HPH'], { H: 'mekanism:hdpe_sheet', P: '#c:pellets/polonium', A: 'mekanism:alloy_atomic', K: JAR }).keepIngredient(JAR).id(RID('sps_casing'))
  event.shaped('mekanism:supercharged_coil', ['CKC', 'ULU', 'PPP'], { C: '#c:ingots/copper', K: JAR, U: '#c:circuits/ultimate', L: 'mekanism:laser', P: '#c:pellets/polonium' }).keepIngredient(JAR).id(RID('supercharged_coil'))
  // one pellet used to take 1,000 mB of antimatter, which is a million mB of polonium. Both directions use the same number, so nothing can loop
  const AM = [30, 50, 75, 100][BSD.n]
  event.remove({ id: 'mekanism:processing/lategame/antimatter_pellet/from_gas' }); event.remove({ id: 'mekanism:processing/lategame/antimatter/from_pellet' })
  event.custom({ type: 'mekanism:crystallizing', input: { amount: AM, chemical: 'mekanism:antimatter' }, output: { count: 1, id: 'mekanism:pellet_antimatter' } }).id(RID('antimatter_pellet'))
  event.custom({ type: 'mekanism:oxidizing', input: { count: 1, tag: 'c:pellets/antimatter' }, output: { amount: AM, id: 'mekanism:antimatter' } }).id(RID('antimatter_from_pellet'))

  // ---------------------------------------------------------------- the swarm. Revision 10 is a drawing, so it is kept. Each railgun uses up one Works Seal X
  ;['em_railejector_controller', 'ray_receiver_controller', 'solar_sail', 'solar_sail_package', 'beam', 'beam_package'].forEach(i => event.remove({ id: 'dysoncubeproject:' + i }))
  const D = 'dysoncubeproject:'
  event.shaped(D + 'em_railejector_controller', ['BSB', 'UKU', 'PAW'], { B: D + 'beam', S: 'bottledsun:seal_10', U: '#c:circuits/ultimate', K: PLAN, P: 'bottledsun:pressure_alloy', A: '#c:pellets/antimatter', W: 'bottledsun:answer_book' }).keepIngredient(PLAN).id(RID('railgun'))
  event.shaped(D + 'ray_receiver_controller', ['SSS', 'TKT', 'PEW'], { S: D + 'solar_sail', T: '#c:plates/titanium', K: PLAN, P: 'bottledsun:pressure_alloy', E: '#c:circuits/elite', W: 'bottledsun:answer_book' }).keepIngredient(PLAN).id(RID('receiver'))
  // plain crafting on purpose: hands, mechanical crafters and AE2 can all make them
  event.shaped('8x ' + D + 'solar_sail', ['GPG', 'SAS', ' A '], { G: '#c:glass_panes/colorless', P: 'tfmg:plastic_sheet', S: ['ae2:silicon', 'tfmg:silicon_ingot'], A: '#c:plates/aluminum' }).id(RID('solar_sail'))
  event.shaped(D + 'solar_sail_package', ['SSS', 'SFS', 'SSS'], { S: D + 'solar_sail', F: '#c:plates/steel' }).id(RID('solar_sail_package'))
  event.shaped('32x ' + D + 'beam', ['ITI', 'TPT', 'ITI'], { I: '#c:ingots/steel', T: '#c:plates/titanium', P: 'bottledsun:pressure_alloy' }).id(RID('beam'))
  event.shaped(D + 'beam_package', [' B ', 'BCB', ' B '], { B: D + 'beam', C: '#c:plates/copper' }).id(RID('beam_package'))
})
