// Bottled Sun 2.0: the Small. You shrink, you lay out a chip by hand, and every wafer at home is better for it.
// World and shapes: small.py. Textures and models: tex_small.py. Rules: server_scripts/62_small.js. Everything called sm_ only works on the die.
StartupEvents.registry('item', e => {
  e.create('bottledsun:mask').displayName('Chip Mask').maxStackSize(1).rarity('rare').tooltip(Text.gray('Your layout, on a sheet of glass. It never wears out.')).tooltip(Text.darkAqua('Put it in the barrel under a Clean Bench, with the Doped Wafers.'))
  e.create('bottledsun:chip_s').displayName('Grade S Chip').rarity('epic').glow(true).tooltip(Text.gray('You drew this one yourself.')).tooltip(Text.darkAqua('Does the work of four Grade A chips or more. Makes circuit boards, Mekanism circuits and AE2 processors by the handful.'))
  e.create('bottledsun:sm_snips').displayName('Snips').maxStackSize(1).tooltip(Text.gray('Right-click a wire to lift the whole wire. Right-click a gate or a pad to pick it up.'))
  e.create('bottledsun:sm_probe').displayName('Probe').maxStackSize(1).tooltip(Text.gray('Right-click a part to see what it is joined to. Right-click the air to test the chip.'))
})
StartupEvents.registry('block', e => {
  const P = Java.loadClass('net.minecraft.world.level.block.state.properties.BlockStateProperties')
  const own = id => m => m.parent('bottledsun:block/' + id + '_base')
  // ---- at home
  e.create('bottledsun:reducer').displayName('Reducer').soundType('metal').hardness(3).resistance(1200).requiresTool(true).tagBlock('minecraft:mineable/pickaxe').lightLevel(0.5).notSolid().renderType('cutout')
    .item(i => i.tooltip(Text.gray('Right-click to be made very small. Take eight empty slots with you.')).tooltip(Text.gray('It puts you back where you were standing.'))).modelGenerator(own('reducer'))
  // ---- parts for the die. They break at a touch, cost nothing and drop nothing
  const part = (id, name, tip, h) => { let b = e.create('bottledsun:' + id).displayName(name).soundType('copper').hardness(0).resistance(1200).noDrops().notSolid().renderType('cutout').box(0, 0, 0, 16, h, 16, true); b.item(i => i.tooltip(Text.gray(tip))); return b.modelGenerator(own(id)) }
  part('sm_trace', 'Trace', 'Carries a signal. Wires join anything they touch. Sneak to draw a straight line from the last one.', 2).noCollision()
    .property(P.NORTH).property(P.EAST).property(P.SOUTH).property(P.WEST).property(P.AGE_5)
    .defaultState(s => { s.set(P.NORTH, false); s.set(P.EAST, false); s.set(P.SOUTH, false); s.set(P.WEST, false); s.set(P.AGE_5, 0) })
  part('sm_via', 'Via', 'Goes under other wires. Put one down, then another in line, up to six cells away. Right-click to turn it.', 3).noCollision()
    .property(P.HORIZONTAL_FACING).property(P.AGE_5).defaultState(s => { s.set(P.AGE_5, 0) })
  part('sm_sink', 'Heat Sink', 'Cools every gate it touches, corners too, by 8 degrees. Two on one gate is the most that helps.', 9)
  const lit = (id, name, tip, h) => part(id, name, tip, h).property(P.LIT).defaultState(s => { s.set(P.LIT, false) })
  ;[['a', 'Pad A', 'Signals come in here.'], ['b', 'Pad B', 'Signals come in here too.'], ['q', 'Pad Q', 'Signals go out here.'], ['r', 'Pad R', 'Signals go out here too.']].forEach(x => lit('sm_pad_' + x[0], x[1], x[2] + ' Pads sit on the outside edge of your chip.', 3))
  ;[['amp', 'Amp', 'Makes a small signal bigger.'], ['adder', 'Adder', 'Adds one. That is the whole job.'], ['latch', 'Latch', 'Remembers one thing until told otherwise.'], ['compare', 'Compare', 'Says which of two is bigger.'], ['high', 'High', 'Lets the bigger one through.'], ['low', 'Low', 'Lets the smaller one through.'],
    ['clock', 'Clock', 'Tells everything else when. Runs hot.'], ['driver', 'Driver', 'Shouts loud enough for two cells to hear.'], ['cell1', 'Cell 1', 'Holds half the memory.'], ['cell2', 'Cell 2', 'Holds the other half.'],
    ['notice', 'Notice', 'Everything the pads hear goes through here.'], ['worry', 'Worry', 'The hottest gate on the chip.'], ['decide', 'Decide', 'Listens to Compare and Worry, then picks.'], ['habit', 'Habit', 'What it does when it is not thinking.']
  ].forEach(x => lit('sm_gate_' + x[0], x[1] + ' Gate', x[2], 8))
  // ---- the die and its desk. Bolted down
  const fixed = (id, name, sound) => e.create('bottledsun:' + id).displayName(name).soundType(sound || 'metal').unbreakable().resistance(3600000).noDrops().noItem()
  fixed('sm_die', 'Your Die', 'glass'); fixed('sm_rim', 'Die Edge'); fixed('sm_board', 'Results Board', 'glass').lightLevel(0.3)
  ;[['test', 'Test'], ['brief', 'Briefs'], ['tray', 'Parts Tray'], ['save', 'Save and Load'], ['print', 'Mask Printer'], ['wipe', 'Wipe the Die'], ['exit', 'Way Home']].forEach(x => fixed('sm_' + x[0], x[1]).lightLevel(0.5).modelGenerator(own('sm_' + x[0])))
  fixed('sm_note', 'Engraving').lightLevel(0.4)
  // ---- scenery
  fixed('sm_silicon', 'Bare Silicon', 'glass'); fixed('sm_copper', 'Copper Street', 'copper'); fixed('sm_gold', 'Bond Wire', 'chain'); fixed('sm_tin', 'Solder'); fixed('sm_cap', 'Capacitor').modelGenerator(own('sm_cap')); fixed('sm_fin', 'Gate Fin', 'glass')
  fixed('sm_glass', 'Oxide Glass', 'glass').notSolid().renderType('translucent').defaultTranslucent(); fixed('sm_glow', 'Clock Line', 'glass').lightLevel(0.7); fixed('sm_crumb', 'Crumb', 'wool')
})
