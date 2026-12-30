// Bottled Sun: the factory feeds the guns, and the guns feed the factory
ServerEvents.recipes(event => {
  const RID = id => 'bottledsun:combat/' + id, I = i => ({ item: i }), T = t => ({ tag: t })
  // salvage comes back as useful bits
  event.custom({ type: 'create:crushing', ingredients: [I('bottledsun:salvage')], processing_time: 150, results: [{ id: 'minecraft:iron_nugget', count: 5 }, { id: 'create:copper_nugget', count: 3 }, { id: 'create:zinc_nugget', count: 3, chance: 0.6 }, { id: 'create:andesite_alloy', chance: 0.4 }, { id: 'minecraft:gunpowder', chance: 0.35 }] }).id(RID('salvage'))
  // clean air
  event.shaped('bottledsun:smog_scrubber', ['PBP', 'FCF', 'PBP'], { P: '#c:plates/iron', B: 'minecraft:iron_bars', F: 'create:encased_fan', C: 'create:copper_casing' }).id(RID('scrubber'))
  event.shapeless('4x bottledsun:carbon_filter', ['minecraft:charcoal', 'minecraft:charcoal', 'minecraft:paper', 'minecraft:paper', '#c:strings']).id(RID('filter'))
  event.custom({ type: 'create:compacting', ingredients: [T('minecraft:coals'), T('minecraft:coals'), I('create:cardboard')], results: [{ id: 'bottledsun:carbon_filter', count: 8 }] }).id(RID('filter_press'))
  // ballistix defences want steel and salvage, not a chest of iron
  const gate = (id, pat, key) => { event.remove({ output: id }); event.shaped(id, pat, key).id(RID(id.split(':')[1])) }
  gate('ballistix:ciwsturret', ['SSC', ' M ', 'SCS'], { S: '#c:plates/steel', C: 'bottledsun:salvage', M: 'tfmg:steel_mechanism' })
  gate('ballistix:laserturret', ['GDG', ' M ', 'SCS'], { G: '#c:glass_blocks', D: '#c:gems/diamond', M: 'bottledsun:logic_core', S: '#c:plates/steel', C: 'tfmg:circuit_board' })
  gate('ballistix:railgunturret', ['OOH', ' MT', 'SCS'], { O: '#c:ingots/copper', H: '#c:chests', M: 'bottledsun:logic_core', T: 'tfmg:electromagnetic_coil', S: '#c:plates/steel', C: 'tfmg:circuit_board' })
  gate('ballistix:rocketlauncher', ['  G', 'SSC', '  B'], { G: '#c:glass_blocks', S: '#c:plates/steel', C: 'tfmg:steel_mechanism', B: 'bottledsun:salvage' })
  gate('ballistix:missiletier1', [' P ', 'PGP', 'PGP'], { P: '#c:plates/steel', G: '#c:gunpowders' })
  // factory blocks
  event.shaped('16x bottledsun:works_plating', ['II', 'II'], { I: '#c:plates/iron' }).id(RID('works_plating'))
  event.shaped('8x bottledsun:hazard_plating', ['PPP', 'PYP', 'PPP'], { P: 'bottledsun:works_plating', Y: '#c:dyes/yellow' }).id(RID('hazard'))
  event.shaped('8x bottledsun:works_lamp', ['PGP', 'GLG', 'PGP'], { P: 'bottledsun:works_plating', G: '#c:glass_panes', L: 'minecraft:glowstone' }).id(RID('lamp'))
  event.shaped('8x bottledsun:works_brick', ['BBB', 'BCB', 'BBB'], { B: 'minecraft:bricks', C: '#minecraft:coals' }).id(RID('brick'))
  ;['works_panel', 'works_grille'].forEach(b => event.stonecutting('bottledsun:' + b, 'bottledsun:works_plating').id(RID('cut_' + b)))
  event.stonecutting('bottledsun:hazard_corner', 'bottledsun:hazard_plating').id(RID('cut_hazard'))
  event.shaped('4x bottledsun:works_sign_nine', ['PPP', 'PIP', 'PPP'], { P: 'bottledsun:works_plating', I: '#c:dyes/orange' }).id(RID('sign'))
  // modern guns: the gunsmith table needs the steel age, and every gun is made of factory parts
  event.remove({ id: 'tacz:gun_smith_table' })
  event.shaped('tacz:gun_smith_table', ['SSS', 'MKM', 'S S'], { S: '#c:plates/steel', M: 'tfmg:steel_mechanism', K: 'bottledsun:deep_core' }).id('tacz:gun_smith_table')
  const G = { pistol: [[T('c:ingots/steel'), 8], [T('c:plates/brass'), 4], [I('create:precision_mechanism'), 1]], smg: [[T('c:ingots/steel'), 14], [I('create:precision_mechanism'), 2], [I('bottledsun:salvage'), 8]], shotgun: [[T('c:ingots/steel'), 16], [T('minecraft:logs'), 4], [I('tfmg:steel_mechanism'), 1], [I('bottledsun:salvage'), 8]], rifle: [[T('c:ingots/steel'), 20], [I('tfmg:plastic_sheet'), 6], [I('tfmg:steel_mechanism'), 2], [I('bottledsun:salvage'), 12]], dmr: [[T('c:ingots/steel'), 24], [I('tfmg:plastic_sheet'), 6], [I('tfmg:steel_mechanism'), 3], [I('bottledsun:salvage'), 16]], sniper: [[T('c:ingots/steel'), 32], [I('tfmg:plastic_sheet'), 8], [I('tfmg:steel_mechanism'), 4], [T('c:gems/diamond'), 2], [I('bottledsun:salvage'), 24]], mg: [[T('c:ingots/steel'), 48], [I('tfmg:plastic_sheet'), 8], [I('tfmg:steel_mechanism'), 6], [I('bottledsun:pressure_core'), 1], [I('bottledsun:salvage'), 32]], rpg: [[T('c:ingots/steel'), 40], [I('tfmg:steel_mechanism'), 4], [I('bottledsun:pressure_core'), 1], [I('bottledsun:salvage'), 24]] }
  const K = {"sniper": ["ai_awp", "hm50b", "kar98", "m107", "m700", "m95", "mrad", "springfield1873", "svd"], "rifle": ["ak12", "ak47", "ak74m", "aug", "fn_fal", "g36k", "hcar", "hk416d", "hk_g3", "m16a1", "m16a4", "m4a1", "mcx_spear_lt", "mk18", "qbz_191", "qbz_95", "qr_24", "scar_h", "scar_l", "type_81", "urgi"], "dmr": ["m1866", "mk14", "scar_mk20", "sks_tactical", "spr15hb"], "pistol": ["b93r", "cz75", "deagle", "deagle_golden", "glock_17", "hk_mk23", "lonetrail", "m1911", "m9a4", "p320", "rhino357", "taurus500", "taurus943", "tec_9", "timeless50"], "shotgun": ["aa12", "db_long", "db_short", "m1014", "m1897", "m870", "spas_12"], "smg": ["hk_mp5a5", "hk_mp7a1", "p90", "ump45", "uzi", "vector45"], "mg": ["fn_evolys", "m249", "minigun", "pkm", "rpk"], "rpg": ["m320", "rpg7"]}
  for (let k in K) K[k].forEach(g => {
    event.remove({ id: 'tacz:gun/' + g })
    event.custom({ type: 'tacz:gun_smith_table_crafting', materials: G[k].map(m => ({ item: m[0], count: m[1] })), result: { type: 'gun', id: 'tacz:' + g } }).id('tacz:gun/' + g)
  })
  // Halden Works originals
  const own = (id, mats) => event.custom({ type: 'tacz:gun_smith_table_crafting', materials: mats.map(m => ({ item: m[0], count: m[1] })), result: { type: 'gun', id: 'bottledsun:' + id } }).id(RID('gun_' + id))
  own('rivet', [[T('c:ingots/steel'), 12], [I('tfmg:screw'), 16], [I('create:precision_mechanism'), 2], [I('bottledsun:salvage'), 8]])
  own('overtime', [[T('c:ingots/steel'), 32], [I('tfmg:plastic_sheet'), 8], [I('bottledsun:logic_core'), 1], [I('bottledsun:salvage'), 24]])
  own('small_sun', [[T('c:ingots/steel'), 48], [I('mekanism:alloy_atomic'), 4], [I('mekanism:laser'), 1], [I('bottledsun:critical_core'), 1], [I('bottledsun:salvage'), 48]])
})
