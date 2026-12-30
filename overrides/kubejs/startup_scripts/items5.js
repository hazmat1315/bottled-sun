// Bottled Sun 2.0: parts, fluids and blocks for the long processing lines (recipes: server_scripts/31_long_lines.js, textures: tex_lines.py)
// Every tooltip says where the thing goes next, because nobody remembers what "residue" was for.
StartupEvents.registry('item', e => {
  const it = (id, name, tip, next, rarity) => { let b = e.create('bottledsun:' + id).displayName(name); if (tip) b.tooltip(Text.gray(tip)); if (next) b.tooltip(Text.darkAqua(next)); if (rarity) b.rarity(rarity); return b }
  // ---- the Nodule Line (the Deep)
  it('nodule_fines', 'Nodule Fines', 'Ten million years of patience, crushed in four seconds.', 'Next: a mixer vat with sulfuric acid. In a hurry? Mix 4 with coke dust, heated.')
  it('nodule_matte', 'Nodule Matte', 'The lazy version, and none the worse for it.', 'Next: crushing wheels. A third of the metal, a quarter of the plumbing.')
  it('leach_residue', 'Leach Residue', 'Everything the acid was not interested in. More fool the acid.', 'Next: wash it under a fan. It splits three ways, so bring filters.')
  it('noble_sand', 'Noble Sand', 'Metals too posh to react with ordinary acid.', 'Next: a mixer vat with Royal Water. On Easy, plain acid in a heated basin.')
  it('benthic_residue', 'Benthic Residue', 'Black, dense and still cold from the bottom of the sea.', 'Next: a superheated press with Cooling Fluid. It ignores anything gentler.')
  it('platinum_nugget', 'Platinum Nugget', 'A pinch makes acid without nitrate, and you get most of the pinch back.', 'For acid, mirror film and showing off.', 'uncommon')
  it('platinum_ingot', 'Platinum Ingot', 'Does nothing, extremely well.', null, 'uncommon')
  it('benthium_nugget', 'Benthium Nugget', 'Only found where the light is not.', null, 'rare')
  it('benthium_ingot', 'Benthium Ingot', 'The harder you squeeze it, the stronger it gets.', 'The thing that makes Pressure Alloy hold.', 'rare')
  it('manganese_dust', 'Manganese Dust', 'What steel takes for confidence.', 'Next: molten steel or a Hotwork melt, for more metal from the same batch.')
  // ---- the Cinder and Slag Line (the Underworks)
  it('machine_scrap', 'Machine Scrap', 'Somebody maintained this once.', 'Next: wash it under a fan for the good bits, or melt 4 with steel and a Cinder.')
  it('hotwork_shard', 'Hotwork Shard', 'A piece of a tool that was used to make tools.', 'Next: a superheated mixer with steel and a Cinder.')
  it('slag_wool', 'Slag Wool', 'Spun from rubbish. Excellent insulation, terrible jumper.', 'Next: a superheated press with fireclay and Cooling Fluid.')
  it('flue_dust', 'Flue Dust', 'The interesting part of the smoke.', 'Next: the chip fab. Dopes twice as many wafers as Gallium.')
  it('refractory_tile', 'Refractory Tile', 'You could store a small argument with the Sun in this.', 'For arc vats, furnace linings and anything that must not melt.')
  it('hotwork_ingot', 'Hotwork Steel Ingot', 'Stays hard when it glows. Halden made his boots from it.', 'For netherite-grade drills, linings and anything hot.', 'uncommon')
  // ---- the Trinity Line (the Crater)
  it('trinity_frit', 'Trinity Frit', 'A desert that had one very bad morning.', 'Next: a 3x3 arc vat with copper. Also lines the crucible for silicon boules.')
  it('shocked_grit', 'Shocked Grit', 'Sand that was standing too close.', 'Next: fill it with Trinity Melt to make a seed.')
  it('hot_fines', 'Hot Fines', 'Still warm, and not from the furnace.', 'Next: heated mixer with acid. Gives nuclear waste and rare mud, both useful.')
  it('quasi_seed', 'Quasicrystal Seed', 'It is deciding what shape to be. It keeps picking ones that do not exist.', 'Next: grow it in an electrode vat with Trinity Melt, kept cold.')
  it('quasicrystal', 'Quasicrystal', 'Five-fold symmetry, which is not allowed. Real ones were found in the glass from the first bomb.', 'Next: mirror film, or antimatter if you are feeling brave.', 'rare')
  it('mirror_film', 'Mirror Film', 'So thin it only has one side.', 'For things that float next to stars.', 'rare')
  it('exotic_matter', 'Exotic Matter', 'Do not look at the corner of the box. There are five.', 'For places where ordinary matter gives up.', 'epic').glow(true)
  // ---- the Chip Fab
  it('red_mud', 'Red Mud', 'What is left when aluminium leaves. Every smelter has a lake of it and a lawyer.', 'Next: heated mixer with coke dust. Gives iron, slag and rare mud.')
  it('rare_mud', 'Rare Mud', 'Looks like mud. Priced like perfume.', 'Next: a mixer vat with acid, heat level 2. On Easy, a heated basin.')
  it('didymium_dust', 'Didymium Dust', 'Two elements pretending to be one. It fooled chemists for forty years.', 'Next: magnets. Alarming magnets.')
  it('gallium_dust', 'Gallium', 'Melts in your hand, which is awkward for both of you.', 'Next: dopes 8 etched wafers in a heated mixer.')
  it('supermagnet', 'Supermagnet', 'Keep away from belts, buttons and other supermagnets.', 'Saw it into ordinary magnets, or save it for a railgun.', 'uncommon')
  it('silicon_boule', 'Silicon Boule', 'One crystal, no mistakes. Drop it and we will hear it from here.', 'Next: a mechanical saw. The offcuts are worth keeping.')
  it('silicon_wafer', 'Silicon Wafer', 'You can see your face in it.', 'Next: etch 4 in a mixer vat with acid, or with Smoker Brine for speed.')
  it('etched_wafer', 'Etched Wafer', 'A city, if you squint.', 'Next: dope it. Gallium is fine. Flue Dust goes twice as far.')
  it('doped_wafer', 'Doped Wafer', 'Four chips on it. Some of them even work.', 'Next: a Clean Bench for good chips, or a mechanical saw if you do not mind duds.')
  it('chip_a', 'Grade A Chip', 'Not a mark on it.', 'One board blank makes two circuit boards. Also Mekanism elite and ultimate circuits.', 'rare')
  it('chip_b', 'Grade B Chip', 'Does the job.', 'One circuit board each.', 'uncommon')
  it('chip_c', 'Grade C Chip', 'Counts to three, usually.', 'Fine for electron tubes and printed silicon. Nothing is wasted here.')
  it('incomplete_board', 'Unfinished Chip Board', null, 'Still on the assembly line.')
})
StartupEvents.registry('fluid', e => {
  // tinted from the KubeJS base textures. Thin ones pour like water, thick ones like regret
  const fl = (id, name, tint, tip, thick) => { let f = thick ? e.create('bottledsun:' + id, 'thick') : e.create('bottledsun:' + id); f.displayName(name); f.tint(tint); if (tip) f.bucketItem.tooltip(Text.darkAqua(tip)); return f }
  fl('nodule_liquor', 'Nodule Liquor', 0x3F8F5A, 'Nickel, copper and manganese in acid. Next: a steel vat with 2 copper electrodes.')
  fl('clean_liquor', 'Clean Liquor', 0x4FD08A, 'The iron is out. Next: a steel vat with 2 copper electrodes.')
  fl('spent_acid', 'Spent Acid', 0xA8A060, 'Tired, not dead. Heat it with sulfur dust, or feed it to Living Ooze, and it is acid again.')
  fl('royal_water', 'Royal Water', 0xE8902C, 'Dissolves platinum, gold and warranties. Next: Noble Sand.')
  fl('noble_liquor', 'Noble Liquor', 0xD8501E, 'Platinum, dissolved. Drop zinc in it and it changes its mind.')
  fl('smoker_brine', 'Smoker Brine', 0x4A4036, 'Arrives at 400 degrees with metal in it. Mix it for nuggets, or send it to the chip fab to etch wafers.')
  fl('living_ooze', 'Living Ooze', 0x52E0B4, 'Eats spent acid, sweats good acid. Also makes bone meal.', true)
  fl('foul_condensate', 'Foul Condensate', 0x7C7A30, 'Bad air, bottled. Heat it for sulfur, nitrate and spent acid.')
  fl('hotwork_melt', 'Hotwork Melt', 0xFF7A1E, 'Next: a mixer with Cooling Fluid. A casting basin also works, but wastes a third.', true)
  fl('warm_coolant', 'Warm Coolant', 0xC87FA0, 'It did its job. Mix with ice or snow and it is Cooling Fluid again.')
  fl('trinity_melt', 'Trinity Melt', 0x9CFFB8, 'Next: spout it into Shocked Grit for seeds, then pipe more in to grow them.', true)
  fl('rare_liquor', 'Rare Liquor', 0xC86AE0, 'Next: a centrifuge vat with kerosene. Most of the kerosene comes back.')
})
StartupEvents.registry('block', e => {
  const bl = (id, name, tip, sound, hard, tool) => { let b = e.create('bottledsun:' + id).displayName(name).soundType(sound).hardness(hard).resistance(8).requiresTool(true).tagBlock(tool === 'shovel' ? 'minecraft:mineable/shovel' : 'minecraft:mineable/pickaxe'); if (tip) b.item(i => i.tooltip(Text.gray(tip))); return b }
  // ---- the chip fab. It looks at its barrel once every ten seconds and at nothing in between
  bl('clean_bench', 'Clean Bench', 'Sits on a barrel of Doped Wafers. Wants a roof, a Carbon Filter, clean air and nobody breathing on it.', 'metal', 3).resistance(1200).modelGenerator(m => m.parent('bottledsun:block/clean_bench_base')).blockEntity(b => { b.serverTicking(); b.tickFrequency(200) })
  // ---- the Deep
  // a Black Smoker really does count as a lit Blaze Burner, for basins, vats and boilers. If Create ever moves that class, it is still a free hot fan
  let heat = null
  try { heat = Java.loadClass('com.simibubi.create.content.processing.burner.BlazeBurnerBlock').HEAT_LEVEL } catch (err) { console.warn('Bottled Sun: smokers will not heat basins: ' + err) }
  let sv = bl('smoker_vent', 'Black Smoker', 'Hot for ever, and bolted to the planet. Build on top of it. It breaks if you try to take it home.', 'basalt', 4).lightLevel(0.6).noDrops()
  if (heat) sv.property(heat).defaultState(s => { try { s.set(heat, 'kindled') } catch (err) { console.warn('Bottled Sun: smoker heat: ' + err) } })
  bl('manganese_crust', 'Manganese Crust', 'The sea floor, but rusting on purpose.', 'stone', 3)
  // grows a lamp on top, if there is still water above it. A bed averages one lamp every two and a half minutes
  bl('ooze_bed', 'Ooze Bed', 'Grows a Spore Lamp on top while it is under water. Break the lamp, keep the bed.', 'slime_block', 1, 'shovel').lightLevel(0.3).randomTick(t => {
    if (t.random.nextInt(10) >= 5) return
    let up = t.block.up
    if (String(up.id) === 'minecraft:water') up.set('bottledsun:spore_lamp', { waterlogged: 'true' })
  })
  bl('spore_lamp', 'Spore Lamp', 'Glows because it is hungry. Press 2 in a basin for Living Ooze.', 'fungus', 0.3).requiresTool(false).lightLevel(0.8).box(3, 0, 3, 13, 13, 13, true).notSolid().defaultCutout().waterlogged().modelGenerator(m => m.parent('bottledsun:block/spore_lamp_base'))
  // ---- the Underworks
  bl('scrap_heap', 'Scrap Heap', 'Forty years of "I will sort that out later".', 'chain', 2)
  bl('slag_crust', 'Slag Crust', 'It was a river on Tuesday.', 'nether_bricks', 2).lightLevel(0.2)
  bl('fulgurite', 'Frozen Lightning', 'It hit the rock and stayed. Two of them melt straight into liquid silicon.', 'amethyst', 2).lightLevel(0.7)
  // ---- the Crater
  bl('fallout_ash', 'Fallout Drift', 'Snow, but with a half-life. Wash it.', 'sand', 0.5, 'shovel').lightLevel(0.15)
  bl('bloom_bed', 'Seeded Rock', 'Grows Glass Bloom on top, in the Crater, under open sky.', 'basalt', 2).lightLevel(0.3).randomTick(t => {
    if (t.random.nextInt(10) >= 5 || String(t.block.dimension) !== 'bottledsun:crater') return
    let up = t.block.up
    if (String(up.id) === 'minecraft:air' && up.canSeeSky) up.set('bottledsun:glass_bloom')
  })
  bl('glass_bloom', 'Glass Bloom', 'It chimes when the storms come through. Crush it for frit.', 'amethyst_cluster', 0.4).requiresTool(false).lightLevel(0.6).box(2, 0, 2, 14, 14, 14, true).notSolid().defaultCutout().modelGenerator(m => m.parent('bottledsun:block/glass_bloom_base'))
})
// the smoker also heats boilers and TFMG vats, one heat each, like a fed Blaze Burner
StartupEvents.postInit(e => {
  // no const or let in here: KubeJS runs this more than once and calls the second one a redeclaration
  try {
    llHeatBoilers(Java.loadClass('com.simibubi.create.api.boiler.BoilerHeater'), Java.loadClass('net.minecraft.core.registries.BuiltInRegistries').BLOCK.get(Java.loadClass('net.minecraft.resources.ResourceLocation').parse('bottledsun:smoker_vent')), Java.loadClass('com.simibubi.create.content.processing.burner.BlazeBurnerBlock').HEAT_LEVEL)
  } catch (err) { console.warn('Bottled Sun: smokers will not heat boilers: ' + err) }
})
function llHeatBoilers(heater, block, heat) { if (block.defaultBlockState().hasProperty(heat) && !heater.REGISTRY.get(block)) heater.REGISTRY.register(block, heater.BLAZE_BURNER) }
