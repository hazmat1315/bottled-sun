// Create add-ons fitted to the chapters: Propulsion (thrusters), Aeroworks (gyroscope, cockpit), Optical (lasers),
// Factory Logistics (jars of fluid), Extra Gauges and Pattern Schematics. Left alone, half of them open in chapter 1.
ServerEvents.recipes(event => {
  let rm = ids => ids.forEach(id => event.remove({ id: id }))
  let add = (id, json) => event.custom(json).id('bottledsun:addons/' + id)
  let P = 'createpropulsion:', HMC = 'tfmg:heavy_machinery_casing', CB = 'tfmg:circuit_board'
  let shaped = (name, out, rows, key) => { rm([P + 'crafting/' + name]); event.shaped(out, rows, key).id('bottledsun:addons/' + name) }

  // a burner that heats mixers on coal would make brass a chapter early
  shaped('solid_burner', '2x ' + P + 'solid_burner', ['CKC', 'IBI'], { C: '#c:plates/copper', K: 'bottledsun:andesite_core', I: '#c:plates/iron', B: 'minecraft:blast_furnace' })
  // chapter 4: rockets that eat coal, and little steering jets
  shaped('solid_fuel_thruster', '2x ' + P + 'solid_fuel_thruster', ['CIC', 'PHP', 'IBI'], { C: '#c:plates/copper', I: '#c:plates/iron', P: 'create:fluid_pipe', H: HMC, B: 'create:chute' })
  shaped('single_rcs_thruster', '2x ' + P + 'single_rcs_thruster', ['ILI', 'PHP', ' B '], { I: '#c:plates/iron', L: 'create:redstone_link', P: '#c:plates/copper', H: HMC, B: 'create:chute' })
  shaped('rcs_thruster', P + 'rcs_thruster', ['ILI', 'BHB', 'PLP'], { I: '#c:plates/iron', L: 'create:redstone_link', P: '#c:plates/copper', H: HMC, B: 'create:chute' })
  shaped('liquid_burner', P + 'liquid_burner', ['IRI', 'CBC', 'PHP'], { I: '#c:plates/iron', R: 'create:propeller', C: '#c:plates/copper', B: 'create:blaze_burner', P: 'create:fluid_pipe', H: HMC })
  // chapter 5: real jets, on whatever your refinery makes
  shaped('thruster', '2x ' + P + 'thruster', ['IFI', 'PTP', 'IKI'], { I: '#c:plates/iron', F: 'create:portable_fluid_interface', P: '#c:plates/copper', T: 'create:fluid_tank', K: CB })
  shaped('coral_generator', P + 'coral_generator', ['PKP', 'SWS', 'PKP'], { P: P + 'platinum_sheet', K: CB, S: P + 'cable_relay', W: P + 'platinum_fluid_tank' })
  // chapter 6: thrust from electricity
  shaped('ion_thruster', '4x ' + P + 'ion_thruster', ['BMB', 'SKS', 'BHB'], { B: '#c:plates/brass', M: 'simulated:redstone_magnet', S: 'create:sturdy_sheet', K: 'bottledsun:logic_core', H: 'create:chute' })

  // lasers. The green board no longer needs an acid bath, and chips come off the wafer with less breakage
  let focus = (id, mode, time, ins, outs) => add('focusing/' + id, { type: 'create_optical:focusing', ingredients: ins, mode: mode, processing_time: time, results: outs })
  focus('etched_circuit_board', 2, 100, [{ item: 'tfmg:coated_circuit_board' }], [{ id: 'tfmg:etched_circuit_board' }])
  // a focuser has two outputs, so no scrap grade comes out of this one
  focus('wafer_chips', 2, 200, [{ item: 'bottledsun:doped_wafer' }], [{ id: 'bottledsun:chip_b', count: 3 }, { id: 'bottledsun:chip_a', chance: 0.8 }])

  // two parts of Factory Logistics that are not finished: no name, no picture
  rm(['create_factory_logistics:barrel_packager', 'create_factory_logistics:factory_chemical_gauge'])
  // a precision mechanism is a lot for a dial that shows a number. The ones that run your factory still need it
  ;['comparator', 'corner', 'counter', 'dial', 'led', 'logic', 'integer', 'nixie', 'pulse', 'string', 'expression'].forEach(g => {
    event.replaceInput({ id: 'extra_gauges:' + g + '_gauge' }, 'create:precision_mechanism', 'create:electron_tube')
  })
})
