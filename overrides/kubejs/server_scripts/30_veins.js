// Bottled Sun: every important ore exists as an endless drillable vein
ServerEvents.recipes(event => {
  const vein = (id, name, item, o) => {
    o = o || {}
    event.custom({ type: 'createoreexcavation:vein', name: JSON.stringify({ text: name }), icon: { id: item, count: 1 }, finite: 'never', amountMultiplierMin: 10.0, amountMultiplierMax: 30.0, priority: 0, biomeWhitelist: 'minecraft:is_overworld', placement: { spacing: o.spacing || 40, separation: 6, salt: o.salt } }).id('bottledsun:vein/' + id)
    event.custom({ type: 'createoreexcavation:drilling', output: (o.out || [{ id: item }]), ticks: Math.round((o.ticks || 400) * BSD.drill), stress: o.stress || 128, veinId: 'bottledsun:vein/' + id, drill: o.drill ? { tag: o.drill } : { tag: 'createoreexcavation:drills' }, priority: 0 }).id('bottledsun:drilling/' + id)
  }
  vein('deep', 'Deep Vein', 'bottledsun:core_sample', { salt: 70010001, spacing: 24, ticks: 600, stress: 64 })
  vein('certus', 'Certus Quartz', 'ae2:certus_quartz_crystal', { salt: 70010002 })
  vein('tin', 'Tin', 'mekanism:raw_tin', { salt: 70010003 })
  vein('osmium', 'Osmium', 'mekanism:raw_osmium', { salt: 70010004 })
  vein('lead', 'Lead', 'mekanism:raw_lead', { salt: 70010005 })
  vein('nickel', 'Nickel', 'tfmg:raw_nickel', { salt: 70010006 })
  vein('lithium', 'Lithium', 'tfmg:raw_lithium', { salt: 70010007, spacing: 48 })
  vein('bauxite', 'Bauxite', 'tfmg:bauxite', { salt: 70010008 })
  vein('quartz', 'Quartz', 'minecraft:quartz', { salt: 70010009, spacing: 48 })
  vein('sulfur', 'Sulfur', 'tfmg:sulfur', { salt: 70010010 })
  const D = 'bottledsun:hard_drills'
  vein('uranium', 'Uranium', 'sta:raw_uranium', { salt: 70010011, spacing: 48, drill: D, stress: 256 })
  vein('fluorite', 'Fluorite', 'sta:raw_fluorite', { salt: 70010012, spacing: 48, drill: D, stress: 256 })
  vein('zirconium', 'Zirconium', 'sta:raw_zirconium', { salt: 70010013, spacing: 48, drill: D, stress: 256 })
  // the mod's own veins, closer together and never empty
  ;[['iron', 'minecraft:raw_iron', 400, 70020001], ['copper', 'minecraft:raw_copper', 400, 70020002], ['zinc', 'create:raw_zinc', 400, 70020003], ['coal', 'minecraft:coal', 200, 70020004], ['gold', 'minecraft:raw_gold', 500, 70020005], ['redstone', 'createoreexcavation:raw_redstone', 500, 70020006], ['lapis', 'minecraft:lapis_lazuli', 400, 70020007], ['diamond', 'createoreexcavation:raw_diamond', 1200, 70020008]].forEach(v => {
    event.remove({ id: 'createoreexcavation:ore_vein_type/' + v[0] }); event.remove({ id: 'createoreexcavation:drilling/' + v[0] })
    let nm = v[0].charAt(0).toUpperCase() + v[0].substring(1)
    vein(v[0], nm, v[1], { salt: v[3], ticks: v[2], spacing: v[0] === 'diamond' ? 64 : 40, stress: v[0] === 'diamond' ? 256 : 128 })
  })
})
ServerEvents.tags('item', e => {
  e.add('bottledsun:hard_drills', ['createoreexcavation:diamond_drill', 'createoreexcavation:netherite_drill'])
  e.add('tfmg:blast_furnace_fuel', 'tfmg:coal_coke')
})
