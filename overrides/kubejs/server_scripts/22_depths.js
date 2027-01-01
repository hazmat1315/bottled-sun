// Bottled Sun: recipes for the way down, and what you bring back
ServerEvents.recipes(event => {
  let I = i => ({ item: i }), T = t => ({ tag: t }), ID = i => 'bottledsun:depths/' + i, W = (f, a) => ({ type: 'neoforge:single', fluid: f, amount: a }), O = (id, count) => ({ id: id, count: count || 1 })
  let mech = (id, pattern, key, out, count) => event.custom({ type: 'create:mechanical_crafting', accept_mirrored: true, pattern: pattern, key: key, result: O(out, count) }).id(ID(id))
  let make = (id, type, inp, out, heat, time) => { let j = { type: 'create:' + type, ingredients: inp, results: out }; if (heat) j.heat_requirement = heat; if (time) j.processing_time = time; event.custom(j).id(ID(id)) }
  // ways down
  mech('pit_cage', ['CPC', 'BKB', 'SGS'], { C: I('minecraft:chain'), P: I('create:rope_pulley'), B: I('create:brass_casing'), K: I('bottledsun:deep_core'), S: T('c:plates/iron'), G: I('create:large_cogwheel') }, 'bottledsun:pit_cage')
  mech('dive_bell', ['CPC', 'GKG', 'CSC'], { C: T('c:plates/copper'), P: I('create:hose_pulley'), G: T('c:glass_blocks'), K: I('bottledsun:pressure_core'), S: T('c:ingots/steel') }, 'bottledsun:dive_bell')
  mech('crater_gate', ['PSP', 'NKN', 'PSP'], { P: I('bottledsun:pressure_alloy'), S: T('c:plates/titanium'), N: I('minecraft:netherite_scrap'), K: I('bottledsun:seal_9') }, 'bottledsun:crater_gate')
  // staying alive
  mech('habitat_core', ['GPG', 'SMS', 'GCG'], { G: T('c:glass_blocks'), P: I('create:mechanical_pump'), S: T('c:ingots/steel'), M: I('create:precision_mechanism'), C: I('create:copper_casing') }, 'bottledsun:habitat_core')
  mech('coolant_post', [' F ', 'CPC', 'CIC'], { F: I('create:propeller'), C: T('c:plates/copper'), P: I('create:fluid_pipe'), I: I('create:brass_casing') }, 'bottledsun:coolant_post')
  event.custom({ type: 'create:filling', ingredients: [T('c:plates/copper'), W('tfmg:cooling_fluid', 250)], results: [O('bottledsun:coolant_cell', 3)] }).id(ID('coolant_cell'))
  make('coolant_cell_salts', 'mixing', [T('c:plates/copper'), I('minecraft:snowball'), I('minecraft:snowball'), I('minecraft:sugar')], [O('bottledsun:coolant_cell')])
  make('coolant_cell_kelp', 'mixing', [T('c:plates/copper'), I('minecraft:kelp'), I('minecraft:kelp'), I('minecraft:quartz'), W('minecraft:water', 500)], [O('bottledsun:coolant_cell')])
  event.shaped('bottledsun:pressure_liner', ['P P', 'PLP', 'PPP'], { P: 'bottledsun:pressure_alloy', L: 'minecraft:leather_chestplate' }).id(ID('pressure_liner'))
  event.shaped('bottledsun:sea_scooter', ['PB ', 'CMC', ' R '], { P: 'create:propeller', B: '#c:plates/brass', C: '#c:plates/copper', M: 'create:precision_mechanism', R: '#c:dusts/redstone' }).id(ID('sea_scooter'))
  // the little two-seat submarine, for a first look round. The steel and alloy ones went in 2.5, when you could build proper ones: the items still work if you have them
  mech('sub_copper', [' CGC ', 'CCKCC', 'PCSCP', ' CCC '], { C: T('c:plates/copper'), G: T('c:glass_blocks'), K: I('bottledsun:pressure_core'), P: I('create:propeller'), S: I('create:precision_mechanism') }, 'haldensub:submarine_copper')
  // submarines you build, with Create: Deep Seas. The parts that make one need a Pressure Core, and so does everything that needs those parts
  let SEA = 'create_submarine:', CORE = 'bottledsun:pressure_core'
  ;['ballast_tank', 'oxygen_diffuser', 'submarine_propeller', 'sonar', 'electrolyzer', 'water_thruster', 'decompression_chamber', 'barometer'].forEach(i => event.remove({ id: SEA + i }))
  event.shaped('4x ' + SEA + 'ballast_tank', ['STS', 'TKT', 'STS'], { S: '#c:plates/steel', T: 'create:fluid_tank', K: CORE }).id(ID('ballast_tank'))
  event.shaped('2x ' + SEA + 'oxygene_diffuser', [' P ', 'LKL', 'EDE'], { P: 'create:propeller', L: 'create:redstone_link', K: CORE, E: 'create:electron_tube', D: 'create:item_drain' }).id(ID('oxygen_diffuser'))
  event.shaped('4x ' + SEA + 'submarine_propeller', ['PSP', 'SKS', 'PSP'], { P: 'create:propeller', S: 'create:shaft', K: CORE }).id(ID('submarine_propeller'))
  event.shaped(SEA + 'sonar', ['ATA', 'SKS', 'CCC'], { A: 'minecraft:amethyst_shard', T: 'create:transmitter', S: '#c:plates/brass', K: CORE, C: '#c:plates/copper' }).id(ID('sonar'))
  event.shaped(SEA + 'electrolyzer', ['GPG', 'CEC', 'SSS'], { G: '#c:glass_blocks/colorless', P: 'simulated:spring', C: '#c:plates/copper', E: 'create:electron_tube', S: '#c:plates/steel' }).id(ID('electrolyzer'))
  event.shaped(SEA + 'water_thruster', [' P ', 'CWC', 'CCC'], { P: 'create:mechanical_pump', C: '#c:plates/copper', W: SEA + 'submarine_propeller' }).id(ID('water_thruster'))
  event.shaped('2x ' + SEA + 'decompression_chamber', ['CGC', 'PTP', 'CGC'], { C: '#c:plates/copper', G: '#c:glass_blocks', P: 'create:mechanical_pump', T: SEA + 'ballast_tank' }).id(ID('decompression_chamber'))
  event.shaped(SEA + 'barometer', ['GGG', 'GWG', 'SSS'], { G: 'bottledsun:hull_glass', W: 'minecraft:water_bucket', S: '#c:plates/steel' }).id(ID('barometer'))
  // what we leave out. The Seaglide is our Sea Scooter, the suit pieces belong to a pressure rule we don't use, and Hull Glass does the job of their glass
  ;['create_high_seas:seaglide', SEA + 'diving_chestplate', SEA + 'diving_leggings', SEA + 'iron_pressurizer', SEA + 'copper_pressurizer'].forEach(i => event.remove({ output: i }))
  // boats can come as early as cars do
  event.remove({ id: 'create_high_seas:boat_engine' })
  event.shaped('2x create_high_seas:boat_engine', [' L ', 'PKP', ' B '], { L: 'minecraft:lever', P: 'create:propeller', K: 'bottledsun:andesite_core', B: 'minecraft:blast_furnace' }).id(ID('boat_engine'))
  // ships. The shuttle belongs to the first trip up, the hauler to the first trip that needed more boots
  mech('shuttle', [' GGG ', 'TPKPT', 'TSMST', 'T F T'], { G: T('c:glass_blocks'), T: T('c:plates/titanium'), P: I('tfmg:heavy_plate'), K: I('bottledsun:logic_core'), S: I('tfmg:steel_mechanism'), M: I('northstar:circuit'), F: I('northstar:rocket_thruster') }, 'haldensub:shuttle')
  mech('hauler', ['PCCCP', 'PCUCP', 'PHFHP'], { P: I('bottledsun:pressure_alloy'), C: T('c:chests'), U: I('haldensub:shuttle'), H: I('bottledsun:helium3'), F: I('northstar:rocket_thruster') }, 'haldensub:hauler')
  // pressure alloy: titanium for the shape, steel for the weight, benthium for the attitude
  make('pressure_alloy', 'mixing', [T('c:ingots/titanium'), T('c:ingots/steel'), T('c:ingots/steel'), T('c:nuggets/benthium'), T('c:nuggets/benthium')], [O('bottledsun:pressure_alloy', BSD.n === 0 ? 3 : 2)], 'superheated', 200)
  make('pressure_alloy_hotwork', 'mixing', [T('c:ingots/titanium'), T('c:ingots/titanium'), T('c:ingots/hotwork_steel'), T('c:nuggets/benthium'), T('c:nuggets/benthium')], [O('bottledsun:pressure_alloy', BSD.n === 0 ? 5 : 4)], 'superheated', 200)
  // building blocks
  event.stonecutting('4x bottledsun:hull_plating', '#c:ingots/steel').id(ID('hull_plating')); event.shaped('8x bottledsun:hull_glass', ['GGG', 'GSG', 'GGG'], { G: '#c:glass_blocks', S: '#c:ingots/steel' }).id(ID('hull_glass'))
  event.stonecutting('4x bottledsun:alloy_plating', 'bottledsun:pressure_alloy').id(ID('alloy_plating')); event.shaped('8x bottledsun:alloy_glass', ['GGG', 'GPG', 'GGG'], { G: '#c:glass_blocks', P: 'bottledsun:pressure_alloy' }).id(ID('alloy_glass'))
  event.shaped('4x bottledsun:hull_light', [' P ', 'PGP', ' P '], { P: 'bottledsun:hull_plating', G: 'minecraft:glowstone' }).id(ID('hull_light'))
  make('rust_plating', 'splashing', [I('bottledsun:works_plating')], [O('bottledsun:rust_plating')]); make('rust_grille', 'splashing', [I('bottledsun:works_grille')], [O('bottledsun:rust_grille')])
})
// endless veins that only exist down there. Richer than anything at home, if you can keep a drill alive
ServerEvents.recipes(event => {
  let vein = (id, name, item, out, biome, salt, ticks, stress, drill) => {
    event.custom({ type: 'createoreexcavation:vein', name: JSON.stringify({ text: name }), icon: { id: item, count: 1 }, finite: 'never', amountMultiplierMin: 10.0, amountMultiplierMax: 30.0, priority: 0, biomeWhitelist: biome, placement: { spacing: 16, separation: 4, salt: salt } }).id('bottledsun:vein/' + id)
    event.custom({ type: 'createoreexcavation:drilling', output: out, ticks: Math.round(ticks * BSD.drill), stress: stress, veinId: 'bottledsun:vein/' + id, drill: { tag: drill || 'createoreexcavation:drills' }, priority: 0 }).id('bottledsun:drilling/' + id)
  }
  vein('nodule_field', 'Nodule Field', 'bottledsun:abyssal_nodule', [{ id: 'bottledsun:abyssal_nodule', count: 2 }], 'bottledsun:deep', 70030001, 300, 256)
  vein('cinder_seam', 'Cinder Seam', 'bottledsun:cinder', [{ id: 'bottledsun:cinder' }], 'bottledsun:underworks', 70030002, 300, 256)
  vein('mixed_lode', 'Halden Mixed Lode', 'minecraft:raw_iron', [{ id: 'minecraft:raw_iron', count: 3 }, { id: 'minecraft:raw_copper', count: 2 }, { id: 'minecraft:raw_gold', count: 1, chance: 0.5 }], 'bottledsun:underworks', 70030003, 400, 256)
  vein('trinity_bed', 'Trinity Bed', 'bottledsun:crater_glass', [{ id: 'bottledsun:crater_glass', count: 2 }], 'bottledsun:crater', 70030004, 300, 512, 'bottledsun:hard_drills')
})
// the handheld scanner: late enough that the Create Ore Excavation finder still matters
ServerEvents.recipes(event => {
  let S = 'scannable:'
  ;['scanner', 'rare_ores_module', 'block_module', 'chest_module', 'range_module'].forEach(i => event.remove({ id: S + i }))
  event.shaped(S + 'scanner', ['I I', 'BQB', 'BEB'], { I: '#c:plates/iron', B: '#c:plates/brass', Q: 'bottledsun:brass_core', E: 'create:precision_mechanism' }).id('bottledsun:depths/scanner')
  event.shapeless(S + 'rare_ores_module', [S + 'blank_module', 'minecraft:diamond', 'bottledsun:core_sample']).id('bottledsun:depths/rare_ores_module')
  event.shapeless(S + 'block_module', [S + 'blank_module', 'create:precision_mechanism', '#c:stones']).id('bottledsun:depths/block_module')
  event.shapeless(S + 'chest_module', [S + 'blank_module', 'create:precision_mechanism', '#c:chests']).id('bottledsun:depths/chest_module')
  event.shapeless(S + 'range_module', [S + 'blank_module', 'create:electron_tube', 'minecraft:amethyst_shard']).id('bottledsun:depths/range_module')
})
