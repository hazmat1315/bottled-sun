// Bottled Sun: take the grind out of the first hours
ServerEvents.recipes(event => {
  const I = i => ({ item: i }), T = t => ({ tag: t })
  const RID = id => 'bottledsun:easy/' + id
  const rm = ids => ids.forEach(id => event.remove({ id: id }))
  const mix = (id, type, ins, res, heat) => { let j = { type: 'create:' + type, ingredients: ins, results: res }; if (heat) j.heat_requirement = heat; event.custom(j).id(RID(id)) }

  // cheaper andesite alloy
  rm(['create:crafting/materials/andesite_alloy', 'create:crafting/materials/andesite_alloy_from_zinc', 'create:mixing/andesite_alloy', 'create:mixing/andesite_alloy_from_zinc'])
  event.shaped(BSD.alloy + 'x create:andesite_alloy', ['NA', 'AN'], { N: '#c:nuggets/iron', A: 'minecraft:andesite' }).id(RID('andesite_alloy'))
  event.shaped(BSD.alloy + 'x create:andesite_alloy', ['NA', 'AN'], { N: '#c:nuggets/zinc', A: 'minecraft:andesite' }).id(RID('andesite_alloy_zinc'))
  mix('andesite_alloy_mixing', 'mixing', [I('minecraft:andesite'), [T('c:nuggets/iron'), T('c:nuggets/zinc')]], [{ id: 'create:andesite_alloy', count: BSD.alloy }])
  // andesite without hunting for it
  event.shapeless('4x minecraft:andesite', ['minecraft:cobblestone', 'minecraft:cobblestone', 'minecraft:cobblestone', 'minecraft:gravel']).id(RID('andesite'))

  // precision mechanisms: two passes, never fails
  rm(['create:sequenced_assembly/precision_mechanism'])
  const PM = 'create:incomplete_precision_mechanism'
  const dep = x => ({ type: 'create:deploying', ingredients: [I(PM), x], results: [{ id: PM }] })
  event.custom({ type: 'create:sequenced_assembly', ingredient: T('c:plates/gold'), loops: BSD.pmLoops, transitional_item: { id: PM }, results: BSD.pmChance >= 1 ? [{ id: 'create:precision_mechanism', count: BSD.n === 0 ? 2 : 1 }] : [{ id: 'create:precision_mechanism', chance: BSD.pmChance * 100 }, { id: 'create:golden_sheet', chance: (1 - BSD.pmChance) * 100 }], sequence: [dep(I('create:cogwheel')), dep(I('create:large_cogwheel')), dep(T('c:nuggets/iron'))] }).id(RID('precision_mechanism'))

  // rose quartz: 3 redstone instead of 8. Shaped on purpose, so basins never make it by accident
  rm(['create:crafting/materials/rose_quartz'])
  event.shaped('create:rose_quartz', [' R ', 'RQR'], { R: '#c:dusts/redstone', Q: '#c:gems/quartz' }).id(RID('rose_quartz'))
  // crushing raw ore actually doubles it (nearly)
  ;['iron', 'copper', 'zinc', 'gold', 'osmium', 'tin', 'lead', 'nickel', 'uranium'].forEach(m => {
    event.remove({ id: 'create:crushing/raw_' + m })
    event.custom({ type: 'create:crushing', ingredients: [T('c:raw_materials/' + m)], processing_time: 400, results: [{ id: m === 'uranium' ? 'sta:crushed_uranium_ore' : 'create:crushed_raw_' + m }, { id: m === 'uranium' ? 'sta:crushed_uranium_ore' : 'create:crushed_raw_' + m, chance: BSD.n >= 3 ? 0.4 : 0.75 }, { id: 'create:experience_nugget', chance: 0.75 }] }).id(RID('crushing_raw_' + m))
  })
  event.remove({ id: 'sta:crushing/raw_uranium' })
  mix('fireclay', 'mixing', [I('minecraft:clay_ball'), I('minecraft:clay_ball'), T('c:sands')], [{ id: 'tfmg:fireclay_ball', count: 4 }])
  // first magnet without waiting for a thunderstorm
  mix('magnet', 'compacting', [I('tfmg:magnetic_alloy_ingot'), T('c:storage_blocks/redstone')], [{ id: 'tfmg:magnet' }], 'heated')

  // quartz in the Overworld
  mix('quartz', 'mixing', [T('c:sands'), T('c:gems/amethyst'), T('c:gems/amethyst')], [{ id: 'minecraft:quartz', count: 2 }])

  // vein finder without an ender pearl
  rm(['createoreexcavation:vein_finder'])
  event.shaped('createoreexcavation:vein_finder', [' AC', ' RA', 'S  '], { A: '#c:gems/amethyst', C: '#c:plates/copper', R: '#c:dusts/redstone', S: '#c:rods/wooden' }).id(RID('vein_finder'))
  // leather and string shortcuts for backpacks and belts
  event.smelting('minecraft:leather', 'minecraft:rotten_flesh').id(RID('leather'))
  mix('dried_kelp_belt', 'compacting', [T('minecraft:leaves'), T('minecraft:leaves'), T('minecraft:leaves'), T('minecraft:leaves')], [{ id: 'minecraft:dried_kelp', count: 2 }])

  // sulfur chunks are worth crushing; fluorite works in Mekanism machines
  event.custom({ type: 'create:crushing', ingredients: [I('tfmg:sulfur')], processing_time: 150, results: [{ id: 'mekanism:dust_sulfur' }, { id: 'mekanism:dust_sulfur', chance: 0.5 }] }).id(RID('sulfur'))
  rm(['create:crushing/sulfur'])
  event.custom({ type: 'mekanism:crushing', input: { item: 'sta:crushed_fluorite', count: 1 }, output: { id: 'mekanism:dust_fluorite', count: 2 } }).id(RID('fluorite_dust'))
  event.custom({ type: 'mekanism:enriching', input: { item: 'sta:raw_fluorite', count: 1 }, output: { id: 'mekanism:fluorite_gem', count: 2 } }).id(RID('fluorite_gem'))

  // chunk loader without a respawn anchor
  rm(['create_power_loader:empty_andesite_chunk_loader'])
  event.shaped('create_power_loader:empty_andesite_chunk_loader', ['GGG', 'GKG', 'CSC'], { G: '#c:glass_blocks', K: 'bottledsun:brass_core', S: 'create:shaft', C: 'create:andesite_casing' }).id(RID('chunk_loader'))

  // ---- storage network, no meteorites
  mix('certus_quartz', 'mixing', [T('c:gems/quartz'), T('c:gems/amethyst'), T('c:dusts/redstone')], [{ id: 'ae2:certus_quartz_crystal', count: 2 }], 'heated')
  mix('sky_stone', 'compacting', [I('minecraft:deepslate'), I('minecraft:deepslate'), I('minecraft:deepslate'), I('minecraft:deepslate'), I('minecraft:blaze_powder')], [{ id: 'ae2:sky_stone_block', count: 4 }], 'heated')
  const press = (n, x) => mix(n + '_press', 'mixing', [T('c:plates/iron')].concat(x), [{ id: 'ae2:' + n + '_press' }])
  press('silicon', [I('ae2:silicon'), I('ae2:silicon')])
  press('logic_processor', [T('c:ingots/gold'), T('c:ingots/gold')])
  press('calculation_processor', [I('ae2:certus_quartz_crystal'), I('ae2:certus_quartz_crystal')])
  press('engineering_processor', [T('c:gems/diamond')])
  // gate the network behind brass (chapter 2), not behind a later core
  rm(['ae2:network/blocks/inscribers', 'ae2:network/blocks/crystal_processing_charger'])
  event.shaped('ae2:inscriber', ['BPB', 'E B', 'BPB'], { B: BSD.n >= 3 ? 'create:brass_casing' : '#c:plates/brass', P: 'create:mechanical_piston', E: 'create:electron_tube' }).id(RID('inscriber'))
  event.shaped('ae2:charger', ['BCB', 'B  ', 'BCB'], { B: '#c:plates/brass', C: '#c:plates/copper' }).id(RID('charger'))
  // inscriber jobs a Create press line can do too
  const pmix = (n, x) => mix('processor_' + n, 'mixing', [x, I('ae2:silicon'), T('c:dusts/redstone')], [{ id: 'ae2:' + n + '_processor' }], 'heated')
  pmix('logic', T('c:ingots/gold')); pmix('calculation', I('ae2:certus_quartz_crystal')); pmix('engineering', T('c:gems/diamond'))
  mix('fluix', 'mixing', [I('ae2:charged_certus_quartz_crystal'), T('c:gems/quartz'), T('c:dusts/redstone')], [{ id: 'ae2:fluix_crystal', count: 2 }])
})
