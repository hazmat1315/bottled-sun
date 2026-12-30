// Bottled Sun: space is an optional route. It opens after plastics and circuits, and pays you back with an easier fusion fuel.
ServerEvents.recipes(event => {
  const RID = id => 'bottledsun:space/' + id, I = i => ({ item: i }), T = t => ({ tag: t })
  event.remove({ id: 'northstar:mechanical_crafting/rocket_controls' })
  event.custom({ type: 'create:mechanical_crafting', accept_mirrored: true, pattern: ['L L', 'TKT', 'CCC', 'III'], key: { L: I('minecraft:lever'), T: T('c:plates/titanium'), K: I('bottledsun:logic_core'), C: I('northstar:circuit'), I: I('create:industrial_iron_block') }, result: { id: 'northstar:rocket_controls', count: 1 } }).id(RID('rocket_controls'))
  // moon dust holds a little helium-3; ice caves and asteroids hold the rest
  event.custom({ type: 'create:crushing', ingredients: [I('northstar:moon_sand')], processing_time: 200, results: [{ id: 'northstar:moon_sand', chance: 0.6 }, { id: 'bottledsun:helium3', chance: BSD.n >= 2 ? 0.04 : 0.08 }] }).id(RID('helium3_from_regolith'))
  event.custom({ type: 'create:crushing', ingredients: [I('northstar:lunar_sapphire_shard')], processing_time: 200, results: [{ id: 'bottledsun:helium3', chance: 0.5 }] }).id(RID('helium3_from_sapphire'))
  // the shortcut: helium-3 straight to tritium, skipping the lithium route
  event.custom({ type: 'mekanism:oxidizing', input: { item: 'bottledsun:helium3', count: 1 }, output: { id: 'mekanismgenerators:tritium', amount: 2000 } }).id(RID('helium3_to_tritium'))
})
// Ore merging makes the Moon and Mars ore recipes accept ordinary ore, which handed out Moon rock at home. The normal crushing recipes already cover these ores.
ServerEvents.recipes(event => {
  event.remove({ id: /^northstar:crushing\/(moon|mars|venus|mercury)_(deep_)?(coal|iron|copper|gold|zinc|lapis|redstone|diamond|emerald|quartz)_ore$/ })
})
