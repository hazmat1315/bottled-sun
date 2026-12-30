// Bottled Sun: deeper processing lines with useful by-products
ServerEvents.recipes(event => {
  const RID = id => 'bottledsun:line/' + id, I = i => ({ item: i }), T = t => ({ tag: t }), F = (f, a) => ({ type: 'neoforge:single', fluid: f, amount: a })
  // acid leaching: crushed ore + sulfuric acid gives finished metal plus a trace of something else. Never outputs crushed ore, so it cannot loop
  const leach = (m, ingot, nugget, by, chance) => event.custom({ type: 'create:mixing', heat_requirement: 'heated', ingredients: [I('create:crushed_raw_' + m), F('tfmg:sulfuric_acid', 50)], results: [{ id: ingot, count: 1 }, { id: nugget, count: BSD.n >= 2 ? 5 : 7 }, { id: by, chance: chance }] }).id(RID('leach_' + m))
  leach('iron', 'minecraft:iron_ingot', 'minecraft:iron_nugget', 'tfmg:nickel_nugget', 0.4)
  leach('copper', 'minecraft:copper_ingot', 'create:copper_nugget', 'minecraft:gold_nugget', 0.35)
  leach('zinc', 'create:zinc_ingot', 'create:zinc_nugget', 'mekanism:nugget_lead', 0.35)
  leach('gold', 'minecraft:gold_ingot', 'minecraft:gold_nugget', 'create:copper_nugget', 0.6)
  leach('lead', 'mekanism:ingot_lead', 'mekanism:nugget_lead', 'create:zinc_nugget', 0.35)
  leach('nickel', 'tfmg:nickel_ingot', 'tfmg:nickel_nugget', 'mekanism:nugget_osmium', 0.3)
  leach('osmium', 'mekanism:ingot_osmium', 'mekanism:nugget_osmium', 'tfmg:nickel_nugget', 0.35)
  leach('tin', 'mekanism:ingot_tin', 'mekanism:nugget_tin', 'mekanism:nugget_lead', 0.3)
  // slag is not rubbish
  event.custom({ type: 'create:crushing', ingredients: [I('tfmg:slag')], processing_time: 150, results: [{ id: 'tfmg:limesand', chance: 0.5 }, { id: 'minecraft:iron_nugget', count: 2, chance: 0.5 }, { id: 'minecraft:gravel', chance: 0.4 }] }).id(RID('slag'))
  // fuel reprocessing: some of what you threw away was still good
  event.custom({ type: 'create:mixing', heat_requirement: 'heated', ingredients: [I('sta:nuclear_waste'), I('sta:nuclear_waste'), I('sta:nuclear_waste'), I('sta:nuclear_waste'), F('tfmg:sulfuric_acid', 250)], results: [{ id: 'sta:nuclear_waste', count: 3 }, { id: 'sta:yellowcake', chance: 0.35 }] }).id(RID('reprocessing'))
  // computers belong to the brass age
  event.remove({ id: 'computercraft:computer_normal' })
  event.shaped('computercraft:computer_normal', ['SSS', 'STS', 'SGS'], { S: '#c:stones', T: 'create:electron_tube', G: '#c:glass_panes' }).id('computercraft:computer_normal')
})
