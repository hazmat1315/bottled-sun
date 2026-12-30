// Bottled Sun: combat off. Everything a monster used to drop can be made instead, at about the point in the game you would have met the monster.
ServerEvents.recipes(event => {
  if (BSD.combat) return
  const I = i => ({ item: i }), T = t => ({ tag: t }), ID = i => 'bottledsun:calm/' + i, W = (f, a) => ({ type: 'neoforge:single', fluid: f, amount: a })
  const mk = (id, type, inp, out, heat, time) => { let j = { type: 'create:' + type, ingredients: inp, results: out }; if (heat) j.heat_requirement = heat; if (time) j.processing_time = time; event.custom(j).id(ID(id)) }
  // the overworld shift
  mk('gunpowder', 'mixing', [T('minecraft:coals'), I('minecraft:flint'), I('minecraft:bone_meal')], [{ id: 'minecraft:gunpowder', count: 2 }])
  mk('bone', 'compacting', [I('minecraft:bone_meal'), I('minecraft:bone_meal'), I('minecraft:bone_meal')], [{ id: 'minecraft:bone' }])
  mk('bone_meal', 'crushing', [I('minecraft:calcite')], [{ id: 'minecraft:bone_meal', count: 3 }], null, 100)
  mk('bone_meal_diorite', 'crushing', [I('minecraft:diorite')], [{ id: 'minecraft:bone_meal' }, { id: 'minecraft:quartz', chance: 0.1 }], null, 150)
  event.shapeless('4x minecraft:string', ['#minecraft:wool']).id(ID('string'))
  mk('spider_eye', 'mixing', [I('minecraft:red_mushroom'), I('minecraft:sweet_berries'), I('minecraft:sugar')], [{ id: 'minecraft:spider_eye', count: 2 }])
  mk('rotten_flesh', 'mixing', [I('minecraft:brown_mushroom'), I('minecraft:porkchop')], [{ id: 'minecraft:rotten_flesh', count: 3 }])
  mk('slime', 'mixing', [I('create:dough'), I('minecraft:kelp'), W('minecraft:water', 100)], [{ id: 'minecraft:slime_ball', count: 2 }])
  event.shaped('8x minecraft:arrow', ['F', 'S', 'G'], { F: 'minecraft:flint', S: '#c:rods/wooden', G: '#c:plates/iron' }).id(ID('arrow'))
  // salvage, without the paperwork
  mk('salvage', 'pressing', [I('create:andesite_casing')], [{ id: 'bottledsun:salvage', count: 2 }])
  // the Nether shift: still needs a trip to the Nether, just not a fight
  mk('blaze_powder', 'mixing', [I('minecraft:glowstone_dust'), I('minecraft:glowstone_dust'), I('minecraft:nether_wart'), W('minecraft:lava', 100)], [{ id: 'minecraft:blaze_powder', count: 2 }])
  mk('blaze_powder_soul', 'mixing', [I('minecraft:glowstone_dust'), I('minecraft:glowstone_dust'), I('minecraft:magma_block'), W('minecraft:lava', 100)], [{ id: 'minecraft:blaze_powder', count: 2 }])
  mk('blaze_rod', 'compacting', [I('minecraft:blaze_powder'), I('minecraft:blaze_powder'), I('minecraft:blaze_powder')], [{ id: 'minecraft:blaze_rod', count: 2 }])
  event.shapeless('create:blaze_burner', ['create:empty_blaze_burner', 'minecraft:blaze_powder', 'minecraft:magma_block', 'minecraft:gold_ingot']).id(ID('blaze_burner'))
  mk('magma_cream', 'mixing', [I('minecraft:slime_ball'), I('minecraft:magma_block')], [{ id: 'minecraft:magma_cream', count: 2 }])
  mk('ghast_tear', 'mixing', [I('minecraft:quartz'), I('minecraft:quartz'), I('minecraft:soul_sand'), W('minecraft:water', 250)], [{ id: 'minecraft:ghast_tear', chance: 0.5 }], 'heated')
  mk('wither_skull', 'compacting', [I('minecraft:coal_block'), I('minecraft:bone_block'), I('minecraft:soul_sand')], [{ id: 'minecraft:wither_skeleton_skull', chance: 0.25 }], 'heated')
  // the odd shift
  mk('ender_pearl', 'mixing', [I('minecraft:warped_fungus'), I('minecraft:warped_fungus'), I('minecraft:quartz'), I('minecraft:amethyst_shard')], [{ id: 'minecraft:ender_pearl' }])
  mk('phantom_membrane', 'pressing', [I('minecraft:dried_kelp_block')], [{ id: 'minecraft:phantom_membrane', chance: 0.25 }])
  mk('prismarine', 'crushing', [I('minecraft:sea_pickle')], [{ id: 'minecraft:prismarine_crystals', count: 2 }, { id: 'minecraft:prismarine_shard', count: 2 }], null, 100)
  mk('prismarine_ice', 'compacting', [I('minecraft:quartz'), I('minecraft:kelp'), I('minecraft:kelp'), W('minecraft:water', 250)], [{ id: 'minecraft:prismarine_shard', count: 2 }, { id: 'minecraft:prismarine_crystals', count: 1 }])
  mk('shulker_shell', 'compacting', [I('minecraft:popped_chorus_fruit'), I('minecraft:popped_chorus_fruit'), I('minecraft:ender_pearl')], [{ id: 'minecraft:shulker_shell' }], 'heated')
  mk('echo_shard', 'compacting', [I('minecraft:amethyst_shard'), I('minecraft:amethyst_shard'), I('minecraft:sculk')], [{ id: 'minecraft:echo_shard', chance: 0.5 }], 'superheated')
  // the big ones. No wither was harmed
  mk('nether_star', 'compacting', [I('minecraft:wither_skeleton_skull'), I('minecraft:wither_skeleton_skull'), I('minecraft:wither_skeleton_skull'), I('minecraft:diamond_block'), I('minecraft:glowstone')], [{ id: 'minecraft:nether_star' }], 'superheated')
  mk('dragon_breath', 'mixing', [I('minecraft:glass_bottle'), I('minecraft:chorus_fruit'), I('minecraft:ender_pearl')], [{ id: 'minecraft:dragon_breath' }], 'heated')
  event.shaped('minecraft:breeze_rod', ['Q', 'A', 'Q'], { Q: 'minecraft:quartz', A: 'minecraft:amethyst_shard' }).id(ID('breeze_rod'))
})
// and nobody hostile turns up, even if someone changes the world's difficulty by hand
EntityEvents.checkSpawn(e => { if (String(e.entity.type).startsWith('mekanismadditions:')) { e.cancel(); return } if (!BSD.combat && e.entity.isMonster && e.entity.isMonster()) e.cancel() })
