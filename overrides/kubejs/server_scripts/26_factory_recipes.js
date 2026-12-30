// Bottled Sun: recipes for factory orders, perks, patents, drones, and fixed oil yields
ServerEvents.recipes(event => {
  const RID = id => 'bottledsun:works/' + id, I = i => ({ item: i }), T = t => ({ tag: t }), P = 'bottledsun:works_plating'
  event.shaped('bottledsun:intake', ['PFP', 'PAP', 'PPP'], { P: P, F: 'minecraft:hopper', A: 'bottledsun:andesite_core' }).id(RID('intake'))
  event.shaped('bottledsun:surplus_bin', ['PCP', 'PHP', 'PPP'], { P: P, C: 'minecraft:composter', H: 'minecraft:hopper' }).id(RID('surplus_bin'))
  event.shaped('bottledsun:dispatch_hatch', ['WHW', 'WCW', 'WWW'], { W: '#minecraft:planks', H: 'minecraft:hopper', C: 'minecraft:chest' }).id(RID('dispatch_hatch'))
  event.shaped('bottledsun:bottle_plinth', ['CGC', 'PAP', 'PPP'], { P: P, C: '#c:ingots/copper', G: '#c:glass_blocks', A: 'bottledsun:andesite_core' }).id(RID('plinth'))
  event.shaped('bottledsun:drone_pad', ['PYP', 'PLP', 'PPP'], { P: P, Y: '#c:dyes/yellow', L: 'bottledsun:logic_core' }).id(RID('drone_pad'))
  event.shaped('bottledsun:prospector_drone', ['R R', 'AEA', 'R R'], { R: 'create:propeller', A: '#c:ingots/aluminum', E: 'ae2:engineering_processor' }).id(RID('drone'))
  // home upgrades, one per world
  event.shaped('bottledsun:upgrade_moon', ['TST', 'SFS', 'TST'], { T: '#c:raw_materials/titanium', S: 'northstar:lunar_sapphire_shard', F: 'bottledsun:smog_scrubber' }).id(RID('up_moon'))
  event.shaped('bottledsun:upgrade_mars', ['MRM', 'RBR', 'MRM'], { M: 'northstar:raw_martian_iron_ore', R: 'minecraft:redstone_block', B: 'minecraft:bell' }).id(RID('up_mars'))
  event.shaped('bottledsun:upgrade_venus', ['AHA', 'HPH', 'AHA'], { A: 'northstar:volcanic_ash_item', H: 'minecraft:hopper', P: 'create:precision_mechanism' }).id(RID('up_venus'))
  event.shaped('bottledsun:upgrade_mercury', ['WLW', 'LDL', 'WLW'], { W: 'northstar:raw_tungsten_ore', L: 'minecraft:lapis_block', D: 'bottledsun:prospector_drone' }).id(RID('up_mercury'))
  // perk tools: kept in the grid, and AE2 can use them too
  const keep = (out, inp, tool, id) => { inp.push(tool); event.shapeless(out, inp).keepIngredient(tool).id(RID(id)) }
  const rep = (i, n) => { let o = []; for (let k = 0; k < n; k++) o.push(i); return o }, eight = i => rep(i, 8)
  const DIE = 'bottledsun:stamping_die', JIG = 'bottledsun:pipe_jig', MOULD = 'bottledsun:casting_mould'
  keep('8x create:iron_sheet', eight('minecraft:iron_ingot'), DIE, 'die_iron'); keep('8x create:copper_sheet', eight('minecraft:copper_ingot'), DIE, 'die_copper'); keep('8x create:golden_sheet', eight('minecraft:gold_ingot'), DIE, 'die_gold'); keep('8x create:brass_sheet', eight('create:brass_ingot'), DIE, 'die_brass')
  keep('32x create:fluid_pipe', ['create:copper_sheet', 'create:copper_sheet', 'minecraft:copper_ingot', 'minecraft:copper_ingot'], JIG, 'jig_pipe'); keep('16x create:chute', ['create:iron_sheet', 'create:iron_sheet', 'minecraft:iron_ingot'], JIG, 'jig_chute')
  keep('16x create:andesite_funnel', ['create:andesite_alloy', 'create:andesite_alloy', 'create:andesite_alloy', 'minecraft:dried_kelp'], JIG, 'jig_funnel'); keep('8x create:brass_funnel', ['create:brass_ingot', 'create:brass_ingot', 'create:electron_tube', 'minecraft:dried_kelp'], JIG, 'jig_brass_funnel'); keep('16x create:belt_connector', ['minecraft:dried_kelp', 'minecraft:dried_kelp', 'minecraft:dried_kelp', 'minecraft:dried_kelp'], JIG, 'jig_belt')
  keep('8x tfmg:heavy_plate', eight('#c:ingots/steel'), MOULD, 'mould_heavy'); keep('8x sta:steel_sheet', eight('#c:ingots/steel'), MOULD, 'mould_sheet'); keep('4x tfmg:cast_iron_pipe', rep('#c:ingots/cast_iron', 3), MOULD, 'mould_pipe'); keep('8x tfmg:steel_pipe', rep('#c:ingots/steel', 3), MOULD, 'mould_steel_pipe')
  // patents and sunshards: a deployer holds them and never uses them up
  const deploy = (id, input, tool, results) => event.custom({ type: 'create:deploying', keep_held_item: true, ingredients: [input, I(tool)], results: results }).id(RID(id))
  const pat = (k, input, results) => deploy('patent_' + k, input, 'bottledsun:patent_' + k, results)
  pat('cold_alloy', I('minecraft:andesite'), [{ id: 'create:andesite_alloy' }])
  pat('tube', I('create:polished_rose_quartz'), [{ id: 'create:electron_tube', count: 2 }])
  pat('one_pass', I('create:golden_sheet'), [{ id: 'create:precision_mechanism', chance: 0.66 }, { id: 'minecraft:gold_nugget', count: 3, chance: 0.34 }])
  pat('assay', I('bottledsun:core_sample'), [{ id: 'minecraft:raw_gold' }, { id: 'tfmg:nickel_ingot', chance: 0.4 }, { id: 'minecraft:diamond', chance: 0.05 }])
  pat('direct_steel', T('c:ingots/cast_iron'), [{ id: 'mekanism:ingot_steel', chance: 0.5 }, { id: 'minecraft:iron_nugget', count: 4, chance: 0.5 }])
  pat('dry_coke', I('minecraft:coal'), [{ id: 'tfmg:coal_coke' }])
  pat('bioplastic', I('minecraft:dried_kelp_block'), [{ id: 'tfmg:plastic_sheet' }])
  pat('printed', I('ae2:engineering_processor'), [{ id: 'tfmg:circuit_board', chance: 0.5 }, { id: 'create:copper_nugget', count: 3, chance: 0.5 }])
  pat('rich_ore', T('sta:crushed_uranium'), [{ id: 'sta:yellowcake' }, { id: 'sta:yellowcake', chance: 0.35 }])
  pat('fluor', I('sta:raw_fluorite'), [{ id: 'sta:fluoride', count: 3 }])
  pat('cast_vessel', I('sta:steel_casing'), [{ id: 'sta:steel_vat', count: 2 }])
  pat('cold_infuse', I('minecraft:copper_ingot'), [{ id: 'mekanism:alloy_infused' }])
  pat('seeding', I('sta:nuclear_waste'), [{ id: 'mekanism:pellet_polonium', chance: 0.125 }])
  const RAW = { iron: 'minecraft:raw_iron', copper: 'minecraft:raw_copper', gold: 'minecraft:raw_gold', zinc: 'create:raw_zinc', osmium: 'mekanism:raw_osmium', tin: 'mekanism:raw_tin', lead: 'mekanism:raw_lead', nickel: 'tfmg:raw_nickel', uranium: 'sta:raw_uranium' }
  for (let k in RAW) if (Item.exists(RAW[k])) deploy('sunshard_' + k, I(RAW[k]), 'bottledsun:sunshard', [{ id: 'create:crushed_raw_' + k, count: 4 }])
  // oil: the tower gave so little naphtha that one plastic sheet took three buckets of crude
  // the main tower recipe itself is in 10_gates.js
  const F = (f, a) => ({ type: 'neoforge:single', fluid: f, amount: a })
  event.custom({ type: 'tfmg:vat_machine_recipe', machines: ['tfmg:mixing'], allowed_vat_types: ['tfmg:cast_iron_vat', 'tfmg:steel_vat', 'tfmg:firebrick_lined_vat'], ingredients: [F('tfmg:lpg', 500)], results: [{ id: 'tfmg:propylene', amount: 350 }], min_size: 1, heat_level: 2 }).id(RID('lpg_cracking'))
  // Easy: one basin instead of a tower
  if (BSD.n === 0) event.custom({ type: 'create:mixing', heat_requirement: 'heated', ingredients: [{ type: 'neoforge:tag', tag: 'c:crude_oil', amount: 250 }], results: [{ id: 'tfmg:naphtha', amount: 100 }, { id: 'tfmg:diesel', amount: 100 }] }).id(RID('easy_oil'))
  // steel: the furnace should beat the basin, and nobody gets to cast three ingots from two
  event.remove({ id: 'tfmg:industrial_blasting/steel_from_raw_iron' }); event.remove({ id: 'tfmg:industrial_blasting/steel' }); event.remove({ id: 'createbigcannons:compacting/forge_steel_ingot' })
  const blast = (id, input, steel, time, air) => event.custom({ type: 'tfmg:industrial_blasting', ingredients: [input, T('tfmg:flux')], results: [{ id: 'tfmg:molten_steel', amount: steel }, { id: 'tfmg:molten_slag', amount: steel }, { id: 'tfmg:furnace_gas', amount: 200 }], processing_time: time, hot_air_usage: air }).id(RID(id))
  blast('blast_raw', T('c:raw_materials/iron'), 288, 15, 40); blast('blast_crushed', I('create:crushed_raw_iron'), 144, 8, 20)
  event.custom({ type: 'create:compacting', ingredients: [{ type: 'neoforge:tag', tag: 'c:molten_steel', amount: 144 }], results: [{ id: 'mekanism:ingot_steel' }] }).id(RID('forge_steel'))
  // chapter 8: factory plastic can become Mekanism plastic, so the reaction chamber can wait until polonium
  event.custom({ type: 'mekanism:enriching', input: { item: 'tfmg:plastic_sheet', count: 2 }, output: { id: 'mekanism:hdpe_sheet', count: 1 } }).id(RID('hdpe'))
  // blueprints belong in the hands of anyone who has built one cottage
  event.remove({ id: 'create:crafting/schematics/schematicannon' }); event.remove({ id: 'create:crafting/schematics/empty_schematic' })
  event.shaped('create:schematicannon', [' I ', 'LCL', 'SSS'], { I: '#c:plates/iron', L: '#minecraft:logs', C: 'create:andesite_casing', S: '#c:stones' }).id('create:crafting/schematics/schematicannon')
  event.shapeless('create:empty_schematic', ['minecraft:paper', '#c:dyes']).id('create:crafting/schematics/empty_schematic')
})
