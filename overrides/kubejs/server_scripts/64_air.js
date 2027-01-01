// Create Aeronautics, fitted to the chapters. Balloons and wheels come with andesite, engines and propellers with brass,
// the driving drill after the Brass Core, helicopters with steel, and levitite with Mekanism.
ServerEvents.recipes(event => {
  let rm = ids => ids.forEach(id => event.remove({ id: id }))
  let out = (id, n) => ({ id: id, count: n || 1 })
  let add = (id, json) => event.custom(json).id('bottledsun:air/' + id)
  let CORE = 'bottledsun:'

  // a balloon takes over a hundred envelopes, so wool goes twice as far
  let dyes = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black']
  dyes.forEach(c => {
    rm(['aeronautics:' + c + '_envelope', 'aeronautics:deploying/deploying_envelope_' + c])
    event.shaped('8x aeronautics:' + c + '_envelope', ['WS', 'SW'], { W: 'minecraft:' + c + '_wool', S: 'minecraft:stick' }).id('bottledsun:air/' + c + '_envelope')
    add('deploying/' + c + '_envelope', { type: 'create:deploying', ingredients: [{ item: 'minecraft:' + c + '_wool' }, { item: 'minecraft:stick' }], results: [out('aeronautics:' + c + '_envelope', 6)] })
  })
  // glue without bees
  event.shapeless('simulated:honey_glue', ['#c:plates/iron', 'create:super_glue']).id('bottledsun:air/honey_glue')

  // two parts that took ages and came out as scrap half the time
  let line = (id, loops, steps, result) => {
    let T = 'simulated:incomplete_' + id
    rm(['simulated:sequenced_assembly/' + id])
    add('assembly/' + id, { type: 'create:sequenced_assembly', ingredient: { tag: 'c:plates/iron' }, loops: loops, transitional_item: { id: T }, results: [out(result, 1)],
      sequence: steps.map(s => s === 'cut' ? { type: 'create:cutting', ingredients: [{ item: T }], processing_time: 50, results: [{ id: T }] }
        : s === 'press' ? { type: 'create:pressing', ingredients: [{ item: T }], results: [{ id: T }] }
        : { type: 'create:deploying', ingredients: [{ item: T }, s.startsWith('#') ? { tag: s.substring(1) } : { item: s }], results: [{ id: T }] }) })
  }
  line('engine_assembly', 2, ['cut', 'press'], 'simulated:engine_assembly')
  line('gyroscopic_mechanism', 2, ['create:cogwheel', 'create:shaft', '#c:nuggets/brass'], 'simulated:gyroscopic_mechanism')

  // chapter 2: one Andesite Core makes the pair of engines a ship needs
  rm(['simulated:red_portable_engine'])
  event.shaped('2x simulated:red_portable_engine', ['GKG', 'EBE'], { G: '#c:plates/iron', K: CORE + 'andesite_core', E: 'simulated:engine_assembly', B: 'minecraft:blast_furnace' }).id('bottledsun:air/portable_engine')
  // and after the car, roads it drives by itself. The mod makes all of this from gold and lapis, so it needed a Core too
  let ROAD = 'createvehiclepath:'
  rm([ROAD + 'path_planner', ROAD + 'vehicle_station', ROAD + 'cargo_hatch_interface'])
  event.shaped(ROAD + 'path_planner', ['GGL', 'SKR'], { G: '#c:plates/gold', L: '#c:gems/lapis', S: '#c:rods/wooden', K: CORE + 'andesite_core', R: '#c:dusts/redstone' }).id('bottledsun:air/path_planner')
  event.shaped('4x ' + ROAD + 'vehicle_station', ['GNG', 'CKC'], { G: '#c:plates/gold', N: 'minecraft:compass', C: 'create:andesite_casing', K: CORE + 'andesite_core' }).id('bottledsun:air/vehicle_station')
  event.shapeless('2x ' + ROAD + 'cargo_hatch_interface', ['create:portable_storage_interface', 'create:portable_fluid_interface', '#c:plates/brass', '#c:dusts/redstone']).id('bottledsun:air/cargo_hatch_interface')
  // chapter 3
  rm(['offroad:borehead_bearing'])
  event.shaped('offroad:borehead_bearing', [' S ', 'BKB', ' I '], { S: '#minecraft:wooden_slabs', B: 'create:gearbox', K: CORE + 'brass_core', I: 'create:industrial_iron_block' }).id('bottledsun:air/borehead_bearing')
  // chapter 4
  rm(['aeronautics:gyroscopic_propeller_bearing'])
  event.shaped('aeronautics:gyroscopic_propeller_bearing', ['S', 'G', 'C'], { S: '#minecraft:wooden_slabs', G: 'simulated:gyroscopic_mechanism', C: 'tfmg:heavy_machinery_casing' }).id('bottledsun:air/gyroscopic_propeller_bearing')
  rm(['aeronautics:smart_propeller'])
  event.shaped('2x aeronautics:smart_propeller', ['P', 'G', 'C'], { P: 'create:propeller', G: 'simulated:gyroscopic_mechanism', C: 'tfmg:heavy_machinery_casing' }).id('bottledsun:air/smart_propeller')
  // chapter 8
  rm(['aeronautics:mixing/levitite_blend'])
  add('mixing/levitite_blend', { type: 'create:mixing', ingredients: [{ item: 'aeronautics:end_stone_powder' }, { item: 'aeronautics:end_stone_powder' }, { item: 'aeronautics:end_stone_powder' }, { item: 'aeronautics:end_stone_powder' }, { item: 'mekanism:alloy_infused' }, { type: 'neoforge:single', fluid: 'minecraft:water', amount: 500 }], results: [{ id: 'aeronautics:levitite_blend', amount: 500 }] })
})
// our own heavy machines weigh something
ServerEvents.tags('block', event => {
  event.add('sable:heavy', ['tfmg:heavy_machinery_casing', 'sta:steel_casing', 'sta:steel_vat', 'mekanism:steel_casing', 'bottledsun:intake'])
})
