// Bottled Sun 2.0: items and blocks for the Deep, the Underworks, the Crater and the raider camps
StartupEvents.registry('item', e => {
  let it = (id, name, tip, rarity) => { let b = e.create('bottledsun:' + id).displayName(name); if (tip) b.tooltip(Text.gray(tip)); if (rarity) b.rarity(rarity); return b }
  it('abyssal_nodule', 'Abyssal Nodule', 'A potato made of metal. It took ten million years to grow.')
  it('pressure_alloy', 'Pressure Alloy Ingot', 'Titanium, steel and something from very far down. It does not bend.', 'uncommon')
  it('pressure_liner', 'Pressure Liner', 'Carry it. Your suit is rated 140 blocks deeper.', 'uncommon').maxStackSize(1)
  it('cinder', 'Cinder', 'Burns blue-hot for twenty minutes and makes no smoke. Blaze Burners go feral for it.')
  it('coolant_cell', 'Coolant Cell', 'Carry a few in the Underworks. You will use one by yourself when it gets bad.')
  it('sea_scooter', 'Sea Scooter', 'Hold right-click under water. Hold on.', 'uncommon').maxStackSize(1).maxDamage(900)
  it('camp_intel', 'Camp Intel', 'Right-click to read. Mostly a rota, but it may give away a camp.', 'uncommon').maxStackSize(16)
  let note = (n, name, tip) => it('notes_' + n, 'Notes, Revision ' + n + ': ' + name, tip, 'rare').maxStackSize(1).glow(true)
  note(3, 'Too Hot', 'From the Underworks. The margins are scorched. So is the middle.')
  note(5, 'Too Deep', 'From the Deep. Written in grease pencil. The last page is a wave.')
  note(7, 'Too High', 'From orbit. The handwriting floats off the page.')
  note(8, 'Too Close', 'From the Crater. One line: "it was working"')
  it('rev10_plan', 'Revision 10', 'The jar was only the prototype.', 'epic').maxStackSize(1).glow(true)
  it('seal_9', 'Works Seal IX', 'The Quiet Order, filled. The Crater Gate needs one.', 'epic')
  it('seal_10', 'Works Seal X', 'The Sky Order, filled. Every railgun uses one up.', 'epic')
})
StartupEvents.registry('block', e => {
  let base = (id, name, tip, sound, hard, tool) => { let b = e.create('bottledsun:' + id).displayName(name).soundType(sound || 'metal').hardness(hard || 3).resistance(8).requiresTool(true).tagBlock('minecraft:mineable/pickaxe'); if (tool) b.tagBlock('minecraft:needs_' + tool + '_tool'); if (tip) b.item(i => i.tooltip(Text.gray(tip))); return b }
  let mach = (id, name, tip) => base(id, name, tip, 'metal', 3).resistance(1200).modelGenerator(m => m.parent('bottledsun:block/' + id + '_base'))
  // travel. They never drop from the far side (the arrival pad is free)
  mach('dive_bell', 'Dive Bell', 'Put it touching water in the Overworld and right-click. Down.')
  mach('pit_cage', 'Pit Cage', 'Put it below Y 0 in the Overworld and right-click. Further down.')
  mach('crater_gate', 'Crater Gate', 'Right-click. It points at the last place anyone built a sun.')
  mach('habitat_core', 'Habitat Core', 'Sits on a barrel of steel or iron sheets, in the Deep. Builds and mends a dry dome around itself.')
  mach('coolant_post', 'Coolant Post', 'Sits on a barrel of Coolant Cells or ice, in the Underworks. Cool air for 16 blocks all round.')
  // finds
  base('nodule_ore', 'Nodule Bed', null, 'stone', 3, 'iron').lightLevel(0.2)
  base('vent_crystal', 'Vent Crystal', 'Hums in B flat.', 'amethyst_cluster', 1.5).lightLevel(0.8)
  base('cinder_ore', 'Cinder Seam', null, 'deepslate', 3.5, 'iron').lightLevel(0.5)
  base('lost_machine', 'Lost Machine', 'Break it for parts. Nobody has the manual.', 'netherite_block', 3)
  base('crater_rock', 'Shocked Rock', null, 'basalt', 2)
  base('crater_glass', 'Trinity Glass', 'Sand, for about a millisecond.', 'glass', 0.6).lightLevel(0.5).notSolid().renderType('translucent').defaultTranslucent()
  e.create('bottledsun:revision_core').displayName('Revision Eight').soundType('glass').unbreakable().resistance(3600000).lightLevel(1).noDrops()
  e.create('bottledsun:bottle_light_gold').displayName('Captive Daylight, Gold').soundType('glass').hardness(2).resistance(1200).lightLevel(1).noDrops()
  // camps
  base('camp_heart', 'Camp Heart', 'A diesel generator, a radio and a grudge.', 'copper', 6).resistance(9).lightLevel(0.6).noDrops()
  base('camp_shield', 'Shield Emitter', 'Blasts slide off. EMP does not.', 'metal', 8).resistance(1200).lightLevel(0.7)
  base('camp_banner', 'Night Shift Colours', 'They designed it themselves. It shows.', 'wood', 1)
  // building
  base('rust_plating', 'Rusted Plating'); base('rust_grille', 'Rusted Grille')
  base('hull_plating', 'Hull Plating', 'Holds the sea out down to 180 m.'); base('hull_light', 'Hull Lamp', 'Holds the sea out down to 180 m.').lightLevel(1)
  base('hull_glass', 'Hull Glass', 'Holds the sea out down to 180 m.', 'glass', 1).notSolid().renderType('translucent').defaultTranslucent()
  // the deepest hulls. Full blocks, so Create: Deep Seas counts both as airtight. What they hold is set in 56_depths.js
  base('alloy_plating', 'Pressure Alloy Plating', 'Holds the sea out down to 400 m.', 'netherite_block', 5).resistance(1200)
  base('alloy_glass', 'Pressure Alloy Glass', 'Holds the sea out down to 400 m.', 'glass', 3).resistance(1200).notSolid().renderType('translucent').defaultTranslucent()
})
