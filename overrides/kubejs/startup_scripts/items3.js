// Bottled Sun 2.0: items and blocks for the Long Dark (chapter 13). Textures come from tex_dark.py
StartupEvents.registry('item', e => {
  let it = (id, name, tip, rarity) => { let b = e.create('bottledsun:' + id).displayName(name); if (tip) b.tooltip(Text.gray(tip)); if (rarity) b.rarity(rarity); return b }
  it('swarm_heart', 'Swarm Heart', 'A full swarm, humming in one key. Crafting never uses it up.', 'epic').maxStackSize(1).glow(true)
  it('star_jar', 'Empty Star Jar', 'Put it under a Tesla Coil. Allow several minutes and a cup of tea.', 'rare').maxStackSize(16)
  it('bottled_star', 'Bottled Star', 'Warm, and heavier than it looks. Use it by hand on the dock of a sun that is full.', 'epic').maxStackSize(16).glow(true)
  // one keepsake for each sun. The stamped words read in order
  let keep = (n, name, tip, perk, word) => e.create('bottledsun:keep_' + n).displayName(name).maxStackSize(1).rarity('epic').texture('bottledsun:item/keep_' + n).tooltip(Text.gray(tip)).tooltip(Text.aqua(perk)).tooltip(Text.gold('Stamped on the back: ' + word))
  keep(1, 'The First Rivet', 'It held for forty years after everything around it let go.', 'The Anchor: five more hearts, and nothing knocks you over.', 'LEAVE')
  keep(2, 'A Petrol Cap', 'From the only car that ever made it to Halden and back.', 'The Slick: fire and lava do not hurt you.', 'THE')
  keep(3, 'One Mitten', 'Knitted. The other one is still down there, being brave.', 'The Cold Furnace: you never go hungry and never freeze.', 'LIGHT')
  keep(4, 'A Punched Card', 'It asked WHY four hundred times. Then, once, THANK YOU.', 'The Clerk: you break blocks twice as fast and reach further.', 'ON')
  keep(5, 'A Tide Glass', 'Turn it over. The sand goes up.', 'The Tide: you breathe water and move through it freely.', 'FOR')
  keep(6, 'A Pendulum', 'It has not lost a second since it stopped.', 'The Metronome: you choose the hour. Try /stars noon.', 'WHOEVER')
  keep(7, 'A Postcard', 'Wish you were here. Never sent. Now delivered.', 'The Lonely One: fly in the Long Dark, and /stars go anywhere.', 'COMES')
  keep(8, 'An Unfinished Time Card', 'Clocked in, but never clocked out.', 'The Almost: once every ten minutes, you survive something that should have killed you.', 'NEXT')
  it('keep_9', 'The Pen', 'It works first time. Sign anywhere.', 'epic').maxStackSize(1).glow(true)
})
StartupEvents.registry('block', e => {
  let base = (id, name, tip, sound, hard) => { let b = e.create('bottledsun:' + id).displayName(name).soundType(sound || 'stone').hardness(hard || 3).resistance(1200); if (tip) b.item(i => i.tooltip(Text.gray(tip))); return b }
  let tool = b => b.requiresTool(true).tagBlock('minecraft:mineable/pickaxe')
  let mach = (id, name, tip) => tool(base(id, name, tip, 'metal', 3)).modelGenerator(m => m.parent('bottledsun:block/' + id + '_base'))
  // machines
  mach('star_gate', 'Star Gate', 'Put it down with room for a ring 9 wide and 9 tall. Walk through. Bring a torch.')
  mach('ignition_dock', 'Ignition Dock', 'Fit it onto a Broken Dock at a dead sun. Feeds stars.')
  mach('star_uplink', 'Star Uplink', 'Sits on a barrel, uses the 3x3 around it, and wants a lot of power. Sends goods to the dead suns.')
    .blockEntity(info => { info.energyStorage('battery', [], 2000000000, 2000000000, 0, 0) })
  // gate parts. They belong to the gate, so they drop nothing
  base('gate_ring', 'Gate Ring', null, 'netherite_block', 4).lightLevel(0.4).noDrops()
  base('gate_veil', 'Gate Veil', null, 'glass', -1).unbreakable().lightLevel(0.7).noDrops().noCollision().notSolid().renderType('translucent').defaultTranslucent()
  // the islands
  tool(base('dark_stone', 'Dark Stone', 'From the islands of the Long Dark.', 'deepslate', 2))
  tool(base('dark_tile', 'Dark Tile', null, 'deepslate_tiles', 2))
  tool(base('dark_pylon', 'Dead Pylon', null, 'metal', 3)); tool(base('pylon_light', 'Tired Lamp', 'Still trying.', 'metal', 2)).lightLevel(0.55)
  base('dead_dock', 'Broken Dock', null, 'metal').unbreakable().noDrops(); base('sling_pad', 'Sling Pad', null, 'metal').unbreakable().noDrops().lightLevel(0.8); base('old_log', 'Old Terminal', null, 'metal').unbreakable().noDrops().lightLevel(0.5)
  // dead suns
  let CR = ['Anchor Crust', 'Slick Crust', 'Frozen Crust', 'Clerk Crust', 'Tidal Crust', 'Leaden Crust', 'Lonely Crust', 'Almost Crust']
  CR.forEach((n, i) => { base('crust_' + (i + 1), n, null, i === 2 ? 'glass' : i === 1 ? 'honey_block' : 'netherrack', 2).noDrops() })
  base('dead_ember', 'Dying Ember', null, 'netherrack', 2).lightLevel(0.35).noDrops()
  // living suns, and the thin fire around them
  let SU = ['Anchor Light', 'Slick Light', 'Furnace Light', 'Clerk Light', 'Tide Light', 'Metronome Light', 'Lonely Light', 'Almost Light', 'Your Light']
  SU.forEach((n, i) => {
    base('sun_' + (i + 1), n, i === 8 ? 'The ninth. The one that stayed on.' : 'A piece of a star you relit. Safe to touch now.', 'glass', 0.6).lightLevel(1)
    base('corona_' + (i + 1), n + ' Corona', null, 'wool', 0.2).lightLevel(0.8).noDrops().noCollision().notSolid().renderType('translucent').defaultTranslucent()
  })
  // working parts of the eight rules
  let part = (id, name, light) => { let b = base(id, name, null, 'metal').unbreakable().noDrops(); if (light) b.lightLevel(light); return b }
  part('vent_valve', 'Pressure Vent'); part('vent_valve_hot', 'Pressure Vent', 0.8); part('tide_valve', 'Tide Valve', 0.6)
  part('logic_lamp', 'Thought, Off', 0.1); part('logic_lamp_on', 'Thought, On', 0.9); part('pulse_lamp', 'Beat Lamp', 0.1); part('pulse_lamp_on', 'Beat Lamp', 1)
  for (let i = 1; i <= 4; i++) part('echo_pad_' + i, 'Echo Pad', 0.3)
})
