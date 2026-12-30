// Bottled Sun 2.0: living computers (rules: server_scripts/63_bio.js, recipes: 34_bio_recipes.js, tooltips with traits: client_scripts/bio_tips.js, textures: tex_bio.py)
// The jar a culture lives in keeps its traits in custom_data.bio and its picture in custom_model_data. The models and blockstates are our own files, which win over the ones KubeJS makes
StartupEvents.registry('item', e => {
  const it = (id, name, tip, next, rarity) => { let b = e.create('bottledsun:' + id).displayName(name); if (tip) b.tooltip(Text.gray(tip)); if (next) b.tooltip(Text.darkAqua(next)); if (rarity) b.rarity(rarity); return b }
  it('culture_jar', 'Specimen Jar', 'Holds one culture, comfortably.', 'Right-click something that grows, or a Culture Tank, to take a sample.')
  it('culture', 'Culture', null, null, 'uncommon').maxStackSize(1)
  it('solution', 'Worked Solution', 'The answer, on paper tape, with the working shown.', 'Press a pile of them with paper to make a Book of Answers.', 'rare')
  it('answer_book', 'Book of Answers', 'No questions in it. Somebody else has those.', 'Railguns, the Star Gate and other late machines need these.', 'rare')
  it('culture_supper', 'Culture Supper', 'Ooze, sugar and bone meal, set in a jelly mould.', 'Goes in the barrel under a brain. Lasts six times as long as sugar, and they think a fifth faster on it.')
  it('spent_jelly', 'Spent Jelly', 'What is left of a meal once it has been thought about.', 'Makes bone meal, slimeballs and rare mud, and turns spent acid back into acid.')
})
StartupEvents.registry('block', e => {
  const Int = Java.loadClass('net.minecraft.world.level.block.state.properties.IntegerProperty')
  const mach = (id, name, tips, sound) => e.create('bottledsun:' + id).displayName(name).soundType(sound || 'metal').hardness(2).resistance(1200).requiresTool(true).tagBlock('minecraft:mineable/pickaxe').item(i => tips.forEach(t => i.tooltip(Text.gray(t))))
  // look: 0 empty, 1 to 9 awake, 10 to 18 asleep. 0 comes first, so it is also the default
  mach('culture_tank', 'Culture Tank', ['Pour a culture in. Tanks that touch make one brain and share the barrels underneath it.', 'Put food in the barrel, and solutions come out of the same one.'], 'glass').notSolid().renderType('cutout').property(Int.create('look', 0, 18)).modelGenerator(m => m.parent('bottledsun:block/culture_tank_0'))
  // look: 0 empty, 1 busy, 2 to 10 a new culture of that kind
  mach('culture_nursery', 'Culture Nursery', ['Place it touching two Culture Tanks that are awake. It breeds them.', 'Collect the young one with a Specimen Jar, or leave jars in a barrel underneath.'], 'glass').notSolid().renderType('cutout').property(Int.create('look', 0, 10)).modelGenerator(m => m.parent('bottledsun:block/culture_nursery_0'))
  mach('seed_bank', 'Seed Bank', ['Remembers the best culture of every kind you have had, and twelve more that you choose.', 'Right-click with a culture to store a copy. Copies come out for one Specimen Jar each.']).modelGenerator(m => m.parent('bottledsun:block/seed_bank_base'))
  mach('number_cruncher', 'Number Cruncher', ['Sits on a barrel. Eats chips and prints Worked Solutions, one every two minutes.', 'Better chips count for more.']).modelGenerator(m => m.parent('bottledsun:block/number_cruncher_base'))
})
