// Bottled Sun: recipes for the Small (rules: 62_small.js). The Reducer is chapter 8. Grade S chips are only ever a better way: every item here also has a recipe without one
ServerEvents.recipes(event => {
  const B = 'bottledsun:', RID = id => B + 'small/' + id, by = (e, m, h, i) => [e, m, h, i][BSD.n]
  const I = i => ({ item: i }), T = t => ({ tag: t }), rep = (x, n) => { let o = []; for (let k = 0; k < n; k++) o.push(x); return o }
  event.shaped(B + 'reducer', ['WLW', 'CTC', 'SKS'], { W: B + 'doped_wafer', L: 'mekanism:laser', C: '#c:circuits/elite', T: 'mekanism:teleportation_core', S: 'sta:steel_casing', K: B + 'critical_core' }).id(RID('reducer'))

  // 1. Mekanism circuits. A Grade A chip makes one elite, and it takes two for an ultimate. The cross shape cannot be mixed up with either of those
  event.shaped(by(5, 4, 3, 3) + 'x mekanism:elite_control_circuit', [' A ', 'ACA', ' A '], { A: '#mekanism:alloys/reinforced', C: B + 'chip_s' }).id(RID('elite'))
  event.shaped(by(5, 4, 3, 3) + 'x mekanism:ultimate_control_circuit', [' A ', 'ACA', ' A '], { A: '#mekanism:alloys/atomic', C: B + 'chip_s' }).id(RID('ultimate'))
  // 2. circuit boards, all at once in a basin. Not on the assembly line: that takes the tag good_chips, and would count this as an ordinary chip
  const press = (id, ins, out, n) => event.custom({ type: 'create:compacting', heat_requirement: 'heated', ingredients: ins, results: [{ id: out, count: n }], processing_time: 200 }).id(RID(id))
  press('boards', [I(B + 'chip_s')].concat(rep(I('tfmg:empty_circuit_board'), 2), rep(I('tfmg:capacitor_item'), 2), rep(T('c:wires/copper'), 2)), 'tfmg:circuit_board', by(10, 8, 7, 6))
  // 3. AE2 processors. No presses and no printed silicon
  const cpu = (n, x) => press(n, [I(B + 'chip_s')].concat(x, rep(T('c:dusts/redstone'), 4)), 'ae2:' + n + '_processor', by(20, 16, 12, 12))
  cpu('logic', rep(T('c:ingots/gold'), 4)); cpu('calculation', rep(I('ae2:certus_quartz_crystal'), 4)); cpu('engineering', rep(T('c:gems/diamond'), 3))
  // 4. later on: sails that steer themselves, and the inside of the Collider's detector
  if (Item.exists('dysoncubeproject:solar_sail')) event.shaped(by(40, 32, 24, 24) + 'x dysoncubeproject:solar_sail', ['GPG', 'ACA', 'GPG'], { G: '#c:glass_panes/colorless', P: 'tfmg:plastic_sheet', A: '#c:plates/aluminum', C: B + 'chip_s' }).id(RID('sails'))
  if (Item.exists('haldencollider:detector_tracker')) event.shaped(by(30, 24, 20, 15) + 'x haldencollider:detector_tracker', ['SWS', 'WCW', 'SWS'], { S: ['ae2:silicon', 'tfmg:silicon_ingot'], W: '#c:wires/copper', C: B + 'chip_s' }).id(RID('tracker'))
})
// anything that asks for a good chip takes one of these too
ServerEvents.tags('item', e => { e.add('bottledsun:good_chips', 'bottledsun:chip_s') })
