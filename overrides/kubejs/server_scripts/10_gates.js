// Bottled Sun: chapter gates. Each chapter ends in a core; the next chapter's key machines need it.
const BS = 'bottledsun:'
const R_ID = id => 'bottledsun:' + id

ServerEvents.recipes(event => {
  const rm = ids => ids.forEach(id => event.remove({ id: id }))
  const I = i => ({ item: i }), T = t => ({ tag: t })
  const ing = s => s.startsWith('#') ? T(s.substring(1)) : I(s)
  const out = (id, count) => ({ id: id, count: count || 1 })
  const add = (id, json) => event.custom(json).id(R_ID(id))
  const fluid = (id, amount) => ({ type: 'neoforge:single', fluid: id, amount: amount })

  // assembly line helper: steps are item ids / tags, 'press', '!item' (kept) or {fluid,amount}
  const INC = BS + 'incomplete_core'
  const line = (id, base, steps, result, count, hardExtra) => add('assembly/' + id, {
    type: 'create:sequenced_assembly', ingredient: ing(base), loops: 1, transitional_item: { id: INC },
    results: [out(result, bsOut(count))],
    sequence: (BSD.n >= 3 && hardExtra ? hardExtra.concat(steps) : steps).map(s => {
      if (s === 'press') return { type: 'create:pressing', ingredients: [I(INC)], results: [{ id: INC }] }
      if (s === 'cut') return { type: 'create:cutting', ingredients: [I(INC)], processing_time: 60, results: [{ id: INC }] }
      if (typeof s === 'object') return { type: 'create:filling', ingredients: [I(INC), fluid(s.fluid, s.amount)], results: [{ id: INC }] }
      let keep = s.startsWith('!')
      let j = { type: 'create:deploying', ingredients: [I(INC), ing(keep ? s.substring(1) : s)], results: [{ id: INC }] }
      if (keep) j.keep_held_item = true
      return j
    })
  })
  const basin = (id, type, inputs, outputs, heat, time) => {
    let j = { type: 'create:' + type, ingredients: inputs, results: outputs }
    if (heat) j.heat_requirement = heat
    if (time) j.processing_time = time
    add(type + '/' + id, j)
  }

  // ---------------------------------------------------------------- Chapter 1 -> 2
  basin('andesite_core', 'compacting', [I('create:andesite_casing'), I('create:cogwheel'), I('create:large_cogwheel'), T('c:plates/copper'), T('c:plates/copper'), T('c:plates/iron'), T('c:plates/iron')], [out(BS + 'andesite_core', bsOut(2))])
  rm(['create:crafting/kinetics/empty_blaze_burner'])
  event.shaped('create:empty_blaze_burner', [' P ', 'PCP', ' P '], { P: '#c:plates/iron', C: BS + 'andesite_core' }).id(R_ID('gate/empty_blaze_burner'))

  // ---------------------------------------------------------------- Chapter 2 -> 3
  line('brass_core', '#c:plates/brass', ['create:precision_mechanism', 'create:electron_tube', BS + 'andesite_core', BS + 'seal_1', 'press'], BS + 'brass_core', 2, ['create:precision_mechanism'])
  rm(['createoreexcavation:drilling_machine', 'createoreexcavation:extractor', 'createoreexcavation:sample_drill', 'create:crafting/kinetics/steam_engine',
    'createdieselgenerators:crafting/diesel_engine', 'createdieselgenerators:crafting/huge_diesel_engine'])
  add('gate/drilling_machine', { type: 'create:mechanical_crafting', accept_mirrored: true, pattern: ['BCB', 'SKS', 'BDB'], key: { B: T('c:plates/brass'), C: I('create:brass_casing'), S: I('create:shaft'), K: I(BS + 'brass_core'), D: I('create:mechanical_drill') }, result: out('createoreexcavation:drilling_machine') })
  add('gate/extractor', { type: 'create:mechanical_crafting', accept_mirrored: true, pattern: ['BCB', 'SKS', 'BDB'], key: { B: T('c:plates/brass'), C: I('create:mechanical_pump'), S: I('create:shaft'), K: I(BS + 'brass_core'), D: I('create:mechanical_drill') }, result: out('createoreexcavation:extractor') })
  event.shaped('createoreexcavation:sample_drill', [' T ', 'BCB', ' D '], { T: 'create:electron_tube', B: '#c:plates/brass', C: 'create:brass_casing', D: 'create:mechanical_drill' }).id(R_ID('gate/sample_drill'))
  event.shaped('4x create:steam_engine', ['GKG', ' A ', ' C '], { G: '#c:plates/gold', K: BS + 'brass_core', A: 'create:andesite_alloy', C: '#c:storage_blocks/copper' }).id(R_ID('gate/steam_engine'))
  event.shaped('createdieselgenerators:diesel_engine', [' K ', 'PBP', 'SFS'], { K: BS + 'brass_core', P: 'createdieselgenerators:engine_piston', B: '#c:storage_blocks/brass', S: 'minecraft:polished_blackstone_slab', F: 'create:fluid_pipe' }).id(R_ID('gate/diesel_engine'))
  event.shaped('createdieselgenerators:huge_diesel_engine', ['AFA', 'SES', 'PKP'], { A: 'create:andesite_alloy', F: 'minecraft:flint_and_steel', S: '#c:plates/brass', E: 'create:steam_engine', P: 'createdieselgenerators:engine_piston', K: BS + 'deep_core' }).id(R_ID('gate/huge_diesel_engine'))

  // ---------------------------------------------------------------- Chapter 3 -> 4
  line('deep_core', BS + 'core_sample', [BS + 'brass_core', '#c:plates/obsidian', 'create:electron_tube', BS + 'seal_2', 'press'], BS + 'deep_core', 2, ['minecraft:diamond'])
  rm(['tfmg:crafting/materials/coke_oven', 'tfmg:crafting/materials/blast_furnace_output',
    // every early or one-step steel recipe in the pack
    'createbigcannons:compacting/iron_to_cast_iron_ingot', 'createbigcannons:mixing/alloy_steel', 'createbigcannons:mixing/alloy_nethersteel_cast_iron', 'cgs:mixing/steel_ingot', 'sta:mixing/steel_ingot'])
  event.shaped('4x tfmg:coke_oven', [' C ', 'CKC', ' C '], { C: '#c:ingots/cast_iron', K: BS + 'deep_core' }).id(R_ID('gate/coke_oven'))
  event.shaped('tfmg:blast_furnace_output', ['BCB', 'CKC', 'BCB'], { B: 'tfmg:fireproof_bricks', C: 'tfmg:cast_iron_pipe', K: BS + 'deep_core' }).id(R_ID('gate/blast_furnace_output'))
  // route B steel: no blast furnace, but it eats coke and needs superheat
  if (BSD.n < 3) basin('crucible_steel', 'mixing', [T('c:ingots/cast_iron'), I('tfmg:coal_coke'), I('tfmg:limesand')], [out('mekanism:ingot_steel', BSD.n === 0 ? 2 : 1)], 'superheated', 600)

  // ---------------------------------------------------------------- Chapter 4 -> 5
  line('pressure_core', 'tfmg:heavy_machinery_casing', [BS + 'deep_core', 'tfmg:steel_mechanism', '#c:plates/steel', BS + 'seal_3', 'press'], BS + 'pressure_core', 2, ['tfmg:steel_mechanism'])
  rm(['tfmg:crafting/materials/pumpjack_base', 'createdieselgenerators:crafting/pumpjack_bearing', 'createdieselgenerators:crafting/distillation_controller', 'tfmg:crafting/materials/steel_distillation_controller'])
  event.shaped('tfmg:pumpjack_base', ['STS', 'MKM', 'OQO'], { S: '#c:strings', T: 'tfmg:steel_fluid_tank', M: 'tfmg:steel_mechanism', K: BS + 'pressure_core', O: 'tfmg:steel_pipe', Q: 'tfmg:industrial_pipe' }).id(R_ID('gate/tfmg_pumpjack_base'))
  event.shaped('createdieselgenerators:pumpjack_bearing', ['AZA', 'KBK', 'AZA'], { A: 'create:andesite_alloy', Z: '#c:ingots/zinc', K: BS + 'pressure_core', B: 'create:mechanical_bearing' }).id(R_ID('gate/cdg_pumpjack_bearing'))
  event.shaped('createdieselgenerators:distillation_controller', ['PCP', 'SKS'], { P: 'create:fluid_pipe', C: 'minecraft:clock', S: '#c:plates/steel', K: BS + 'pressure_core' }).id(R_ID('gate/cdg_distillation'))
  event.shaped('tfmg:steel_distillation_controller', ['SPS', 'EKE', 'MHM'], { S: '#c:plates/lead', P: 'tfmg:industrial_pipe', E: 'create:electron_tube', K: BS + 'pressure_core', M: 'tfmg:steel_mechanism', H: 'tfmg:heavy_machinery_casing' }).id(R_ID('gate/tfmg_distillation'))

  // ---------------------------------------------------------------- Chapter 5 -> 6
  line('logic_core_circuits', BS + 'pressure_core', ['tfmg:plastic_sheet', 'tfmg:circuit_board', 'create:precision_mechanism', BS + 'seal_4', 'press'], BS + 'logic_core', BSD.n >= 3 ? 2 : 3, ['tfmg:circuit_board'])
  if (BSD.n < 3) line('logic_core_processors', BS + 'pressure_core', ['ae2:logic_processor', 'ae2:calculation_processor', 'ae2:engineering_processor', 'tfmg:plastic_sheet', BS + 'seal_4', 'press'], BS + 'logic_core', 1)
  rm(['ae2:network/crafting/cpu_crafting_unit', 'ae2:network/parts/terminals_pattern_encoding', 'ae2:network/crafting/molecular_assembler', 'sta:basic_centrifuge', 'sta:industrial_pump',
    'ballistix:launchercontrolpaneltier1_noelectro', 'ballistix:launchercontrolpaneltier2_noelectro', 'ballistix:launchercontrolpaneltier3_noelectro', 'ae2wtlib:pattern_encoding/upgrade_wireless_pattern_encoding_terminal'])
  event.shaped('4x ae2:crafting_unit', ['IPI', 'CKC', 'ILI'], { I: '#c:ingots/iron', P: 'ae2:calculation_processor', C: 'ae2:fluix_glass_cable', K: BS + 'logic_core', L: 'ae2:logic_processor' }).id(R_ID('gate/crafting_unit'))
  event.shapeless('ae2:pattern_encoding_terminal', ['ae2:crafting_terminal', 'ae2:engineering_processor', BS + 'logic_core']).id(R_ID('gate/pattern_encoding_terminal'))
  event.shaped('4x ae2:molecular_assembler', ['IGI', 'AKF', 'IGI'], { I: '#c:ingots/iron', G: 'ae2:quartz_glass', A: 'ae2:annihilation_core', K: BS + 'logic_core', F: 'ae2:formation_core' }).id(R_ID('gate/molecular_assembler'))
  event.shaped('sta:basic_centrifuge', [' B ', 'SKS', ' X '], { B: 'create:basin', S: '#c:plates/steel', K: BS + 'logic_core', X: 'sta:steel_casing' }).id(R_ID('gate/basic_centrifuge'))
  event.shapeless('2x sta:industrial_pump', ['create:mechanical_pump', 'create:mechanical_pump', 'sta:steel_casing', BS + 'pressure_core']).id(R_ID('gate/industrial_pump'))
  event.shaped('ballistix:launchercontrolpaneltier1', ['SGS', 'CKC', 'SSS'], { S: '#c:plates/steel', G: '#c:glass_panes', C: '#c:wires/copper', K: BS + 'logic_core' }).id(R_ID('gate/launcher_control'))
  event.shaped('ballistix:launchercontrolpaneltier2', ['SCS', 'GPG', 'SCS'], { S: '#c:plates/steel', C: '#c:wires/copper', G: '#c:ingots/gold', P: 'ballistix:launchercontrolpaneltier1' }).id(R_ID('gate/launcher_control_2'))
  event.shaped('ballistix:launchercontrolpaneltier3', ['SCS', 'GPG', 'SCS'], { S: '#c:plates/steel', C: 'tfmg:circuit_board', G: '#c:gems/diamond', P: 'ballistix:launchercontrolpaneltier2' }).id(R_ID('gate/launcher_control_3'))

  // ---------------------------------------------------------------- Chapter 6 -> 7
  line('fissile_core', 'sta:fuel_rod', [BS + 'logic_core', '#c:ingots/zirconium', 'sta:steel_casing', BS + 'seal_5', 'press'], BS + 'fissile_core', 3, ['tfmg:circuit_board'])
  rm(['sta:steel_vat', 'sta:control_rod', 'sta:control_rod_guide', 'sta:pressuriser'])
  event.shaped('16x sta:steel_vat', ['SSS', 'SKS', 'SSS'], { S: '#c:plates/steel', K: BS + 'fissile_core' }).id(R_ID('gate/steel_vat'))
  event.shaped('4x sta:control_rod', ['Z', 'K', 'Z'], { Z: '#c:ingots/zirconium', K: BS + 'fissile_core' }).id(R_ID('gate/control_rod'))
  event.shaped('2x sta:control_rod_guide', [' B ', 'BVB', ' B '], { B: 'minecraft:iron_bars', V: 'sta:steel_vat' }).id(R_ID('gate/control_rod_guide'))
  event.shapeless('sta:pressuriser', ['sta:reinforced_tank', 'create:precision_mechanism', 'create:electron_tube', BS + 'fissile_core']).id(R_ID('gate/pressuriser'))

  // ---------------------------------------------------------------- Chapter 7 -> 8
  line('critical_core', BS + 'fissile_core', ['!' + BS + 'cherenkov_crystal', 'sta:accumulator', 'sta:electric_generator', BS + 'seal_6', 'press'], BS + 'critical_core', 2, ['tfmg:circuit_board'])
  rm(['mekanism:metallurgic_infuser', 'mekanism:steel_casing', 'mekanismgenerators:generator/heat', 'mekanismgenerators:fission_reactor/casing'])
  event.shaped('mekanism:metallurgic_infuser', ['IFI', 'RKR', 'IFI'], { I: '#c:ingots/steel', F: 'minecraft:furnace', R: '#c:dusts/redstone', K: BS + 'critical_core' }).id(R_ID('gate/metallurgic_infuser'))
  event.shaped('8x mekanism:steel_casing', ['SGS', 'OKO', 'SGS'], { S: '#c:ingots/steel', G: '#c:glass_blocks/cheap', O: '#c:ingots/osmium', K: BS + 'critical_core' }).id(R_ID('gate/mek_casing'))
  event.shaped('mekanismgenerators:heat_generator', ['III', 'WOW', 'CFC'], { I: '#c:ingots/steel', W: 'mekanism:steel_casing', O: '#c:ingots/osmium', C: '#c:ingots/copper', F: 'minecraft:furnace' }).id(R_ID('gate/heat_generator'))
  event.shaped('4x mekanismgenerators:fission_reactor_casing', [' L ', 'LXL', ' L '], { L: '#c:ingots/lead', X: 'mekanism:steel_casing' }).id(R_ID('gate/mek_fission_casing'))
  // spent Split the Atom fuel-chain waste feeds the plasma chapter
  add('route/waste_to_mekanism', { type: 'mekanism:oxidizing', input: { item: 'sta:nuclear_waste', count: 1 }, output: { id: 'mekanism:nuclear_waste', amount: 2000 } })
  // lithium from the ground as well as from brine
  add('route/lithium_ingot', { type: 'mekanism:oxidizing', input: { tag: 'c:ingots/lithium', count: 1 }, output: { id: 'mekanism:lithium', amount: 1000 } })

  // ---------------------------------------------------------------- Chapter 8 -> 9
  line('plasma_core', BS + 'critical_core', ['mekanism:ultimate_control_circuit', 'mekanism:alloy_atomic', 'mekanism:pellet_polonium', 'mekanism:laser_amplifier', BS + 'seal_7', 'press'], BS + 'plasma_core', 1)
  rm(['mekanismgenerators:reactor/controller'])
  event.shaped('mekanismgenerators:fusion_reactor_controller', ['CGC', 'FKF', 'FTF'], { C: 'mekanism:ultimate_control_circuit', G: BS + 'seal_8', F: 'mekanismgenerators:fusion_reactor_frame', K: BS + 'plasma_core', T: 'mekanism:basic_chemical_tank' }).id(R_ID('gate/fusion_controller'))

  // either oil mod's crude works in either refinery
  ;[['', 340, [['heavy_oil', 80], ['diesel', 60], ['kerosene', 30], ['naphtha', [200, 140, 90, 60][BSD.n]], ['gasoline', 60], ['lpg', 60]]], ['_no_naphtha', 330, [['heavy_oil', 120], ['diesel', 60], ['kerosene', 30], ['gasoline', 60], ['lpg', 60]]], ['_light_distillation', 200, [['heavy_oil', 150], ['diesel', 45], ['gasoline', 5]]]].forEach(r => {
    event.remove({ id: 'tfmg:distillation/crude_oil' + r[0] })
    event.custom({ type: 'tfmg:distillation', ingredients: [{ type: 'neoforge:tag', tag: 'c:crude_oil', amount: r[1] }], results: r[2].map(x => ({ id: 'tfmg:' + x[0], amount: x[1] })) }).id('tfmg:distillation/crude_oil' + r[0])
  })

  // ---------------------------------------------------------------- Armoury: big weapons follow the big science
  rm(['sta:mechanical_crafting/nuclear_bomb_small', 'sta:mechanical_crafting/nuclear_bomb_medium'])
  const nk = { C: I('sta:steel_casing'), F: I('sta:firing_set'), I: I('sta:neutron_initiator'), L: I('sta:explosive_lens'), P: I('sta:uranium_pit'), R: I('sta:reactor_glass_casing'), X: I('create:sturdy_sheet'), K: I(BS + 'critical_core') }
  add('gate/bomb_small', { type: 'create:mechanical_crafting', accept_mirrored: false, pattern: ['XCKCX', 'CLRLC', 'LIPFL', 'CLRLC', 'XCLCX'], key: nk, result: out('sta:nuclear_bomb_small') })
  add('gate/bomb_medium', { type: 'create:mechanical_crafting', accept_mirrored: false, pattern: ['XBCKCBX', 'BCLLLCB', 'CLRPRLC', 'CLFTILC', 'CLRPRLC', 'BCLLLCB', 'XBGCGBX'], key: Object.assign({ B: I('create:brass_casing'), G: I('create:precision_mechanism'), T: I('sta:depleted_uranium_tamper') }, nk), result: out('sta:nuclear_bomb_medium') })
  event.forEachRecipe({ output: 'ballistix:nuclear' }, r => event.remove({ id: r.getId() }))
  event.forEachRecipe({ output: 'ballistix:antimatter' }, r => event.remove({ id: r.getId() }))
  event.shaped('ballistix:nuclear', ['SSS', 'SBS', 'SKS'], { S: '#c:plates/steel', B: 'sta:nuclear_bomb_small', K: BS + 'critical_core' }).id(R_ID('gate/ballistix_nuclear'))
  event.shaped('ballistix:antimatter', ['SAS', 'ANA', 'SAS'], { S: '#c:plates/steel', A: 'mekanism:pellet_antimatter', N: 'ballistix:nuclear' }).id(R_ID('gate/ballistix_antimatter'))
})
