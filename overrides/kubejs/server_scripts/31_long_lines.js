// Bottled Sun 2.0: the long lines. Parts live in startup_scripts/items5.js
//
// The rules, after a good look at how the big GregTech lines work:
//  1. A step is only here if it asks you something: a by-product to route, a ratio, heat or cooling, a loop to balance, a better option from somewhere else.
//  2. There is always a lazy version first. It uses machines you own and gives about a third of the metal.
//  3. Reagents come back. Acid, salt, kerosene and coolant go round, so you top up instead of refilling.
//  4. Getting it wrong costs speed or yield. It never eats the machine and never strands a barrel: every recipe finishes on every difficulty.
//  5. The places feed each other. Always a better option, never a wall:
//       the Deep        gives manganese (steel, Hotwork), Smoker Brine (etches chips 3 times faster, no acid), platinum (acid, film), ooze (the acid loop)
//       the Underworks  gives Cinder (pulls boules without superheat), Flue Dust (dopes twice the wafers), bad air (acid and nitrate), tiles (arc vats for bauxite and Trinity)
//       space           gives helium-3 (cold probes on the Clean Bench, faster quasicrystals)
//       the Crater      gives Trinity Frit (crucible lining: a third more silicon) and Hot Fines (rare mud)
//       home            gives acid, coolant, kerosene, aluminium, steel and plastic to all of them
//
// Rates are for Medium. A mixer batch is about 3.5 s at 128 RPM. A vat batch is its processing_time in ticks (100 = 5 s).
//
// THE NODULE LINE, 16 nodules a minute
//   step                     in per minute                         machines             out per minute
//   1 crush                  16 nodules                            1 pair of wheels     24 fines, 16 copper nuggets
//   2 leach                  24 fines, 3,000 mB acid               1 mixer vat          3,000 mB liquor, 18 residue
//   3 electrowin             3,000 mB liquor                       1 electrode vat      12 nickel, 36 copper nuggets, 4.5 manganese, 2,700 mB spent acid
//   4 acid loop              3,420 mB spent acid, 6.8 sulfur       1 heated mixer       3,078 mB acid. The line uses 3,450, so 89% comes back
//   5 split                  18 residue                            1 fan over water     14.4 rutile, 7.2 noble sand, 6.3 rare mud
//   6 chlorinate             14.4 rutile, 14.4 salt, 7.2 coke      1 superheated mixer  7,200 mB titanium tetrachloride
//   7 reduce                 7,200 mB, 43 aluminium nuggets        1 heated mixer       14.4 titanium, 14.4 salt (all of it back)
//   8 Royal Water            450 mB acid, 1.8 nitrate, 3.6 salt    1 mixer vat          900 mB
//   9 dissolve               7.2 noble sand, 900 mB                1 mixer vat          900 mB noble liquor, 1.8 benthic residue
//  10 drop                   900 mB, 1.8 zinc                      1 mixer              10.8 platinum nuggets, 720 mB spent acid
//  11 squeeze                1.8 residue, 90 mB coolant            1 superheated press  5.4 benthium nuggets, 81 mB warm coolant
//   the lazy version (crush, melt, crush) of the same 16: 36 nickel, 42 titanium, 3.6 platinum and 1.8 benthium nuggets
//   the full line: 108, 130, 10.8 and 5.4, so 3.0 times as much per nodule
//   elsewhere: raw nickel is 1 ingot smelted, about 3 leached. Four sand crush to one rutile, so titanium is slow at home, not locked
//
// THE CINDER AND SLAG LINE, 10 lost machines a minute, or 40 scrap from a Buried Works drill
//   1 crush 10 machines          1 pair of wheels      40 scrap
//   2 wash 40 scrap              1 fan over water      14 shards, 72 iron nuggets, 40 copper nuggets
//   3 fume 3 slag + 1 cinder     1 superheated mixer   4 wool, 70% flue dust. Or spin 250 mB of molten slag straight from the furnace: 2 wool
//                                                      250 mB cast into blocks and crushed is 3 slag, so spinning is half the wool and no Cinder
//   4 tile: 2 wool, 2 fireclay   1 superheated press   2 tiles, for 100 mB coolant
//   5 melt 3 shards + 3 steel    1 superheated mixer   432 mB, or 576 with manganese
//   6 quench 144 mB              1 mixer               1 ingot, for 50 mB coolant. A casting basin needs no coolant, and one pour in three comes out as nothing
//   7 chill 250 warm + 1 ice     1 mixer               240 mB. Round trip: 86% of the coolant. A bucket of water does it too, for 200 mB: 72%
//   10 machines give 14 ingots, or 18.7 with manganese. The lazy version (melt the scrap unsorted, then quench) gives 5, so 2.8 to 3.7 times
//
// THE TRINITY LINE, per quasicrystal: 0.7 crater glass, 0.67 crater rock, 0.47 copper, 14 mB coolant. The lazy way: 2, 1.33 and 1. So 2 to 2.9 times
//   1 crystal makes 24 mirror film, or goes one for one into exotic matter with 10 mB of antimatter
//
// THE CHIP FAB, per boule (8 wafers, 32 chips): 432 mB liquid silicon, 400 mB acid (320 back), 1 gallium, a third of a carbon filter
//   a bench with 4 of its 5 points: 19 grade A, 9 grade B, 4 grade C = 47 circuit boards and 8 tubes. Helium-3 is the fifth: 22, 8 and 2 = 52 boards
//   the saw instead:                3 grade A, 16 grade B, 13 grade C = 22 circuit boards and 26 tubes
//   a board costs about 77 raw the old way, about 40 from a grade B chip and about 20 from a grade A (most of that is the plastic, so it still needs oil)
//
// The tag bottledsun:good_chips stands for "a grade A chip or better". Boards, elite and ultimate circuits ask for the tag, so a chip from anywhere else can take its place
//
// Gates: nothing here makes brass, plastic, a Core, a Seal or a patent, and nothing Mekanism before its chapter. Checked with solver.py on all four difficulties
ServerEvents.recipes(event => {
  const N = BSD.n, B = 'bottledsun:', RID = id => B + 'long/' + id
  const by = (e, m, h, i) => [e, m, h, i][N]
  const I = i => ({ item: i }), T = t => ({ tag: t }), F = (f, a) => ({ type: 'neoforge:single', fluid: f, amount: a }), L = (id, a) => ({ id: id, amount: a })
  const rep = (x, n) => { let o = []; for (let k = 0; k < n; k++) o.push(x); return o }
  // an average amount: 2.5 becomes 2 for certain and 1 more half the time
  const av = (id, x) => { let w = Math.floor(x + 0.001), c = Math.round((x - w) * 100) / 100, o = []; if (w > 0) o.push({ id: id, count: w }); if (c > 0.005) o.push({ id: id, count: 1, chance: c }); return o }
  const ch = (id, count, chance) => ({ id: id, count: count, chance: Math.min(1, chance) })
  const go = (id, j) => event.custom(j).id(RID(id))
  const basin = (type, id, ins, outs, heat, time) => { let j = { type: 'create:' + type, ingredients: ins, results: outs }; if (heat) j.heat_requirement = heat; if (time) j.processing_time = time; go(id, j) }
  const mix = (id, ins, outs, heat, time) => basin('mixing', id, ins, outs, heat, time), press = (id, ins, outs, heat, time) => basin('compacting', id, ins, outs, heat, time)
  const crush = (id, inp, outs, time) => go(id, { type: 'create:crushing', ingredients: [inp], results: outs, processing_time: time || 200 })
  const wash = (id, inp, outs) => go(id, { type: 'create:splashing', ingredients: [inp], results: outs })
  const saw = (id, inp, outs, time) => go(id, { type: 'create:cutting', ingredients: [inp], results: outs, processing_time: time || 100 })
  const ANYVAT = ['tfmg:cast_iron_vat', 'tfmg:steel_vat', 'tfmg:firebrick_lined_vat'], HARDVAT = ['tfmg:steel_vat', 'tfmg:firebrick_lined_vat'], ARCVAT = ['tfmg:firebrick_lined_vat']
  const MIXER = ['tfmg:mixing'], SPIN = ['tfmg:centrifuge'], ELEC = ['tfmg:electrode', 'tfmg:electrode'], ARC = ['tfmg:graphite_electrode', 'tfmg:graphite_electrode', 'tfmg:graphite_electrode']
  const vat = (id, machines, types, ins, outs, heat, time, size) => { let j = { type: 'tfmg:vat_machine_recipe', machines: machines, allowed_vat_types: types, ingredients: ins, results: outs, processing_time: time || 100, min_size: size || 1 }; if (heat) j.heat_level = heat; go(id, j) }
  const ACID = 'tfmg:sulfuric_acid', COOL = 'tfmg:cooling_fluid', SPENT = B + 'spent_acid', WARM = B + 'warm_coolant', WATER = 'minecraft:water', CINDER = I(B + 'cinder')
  const COKE = I('tfmg:coal_coke_dust'), SULFUR = T('c:dusts/sulfur'), SALT = T('c:dusts/salt'), STEEL = T('c:ingots/steel'), MANG = T('c:dusts/manganese'), ICE = [I('minecraft:ice'), I('minecraft:snow_block')]

  // ================================================================ loops every line shares
  // acid: sulfur is easy, ooze from the Deep is better, bad air from the Underworks brings its own
  mix('acid_again', [F(SPENT, 500), SULFUR], [L(ACID, by(475, 450, 400, 350))], 'heated')
  mix('acid_again_ooze', [F(SPENT, 500), F(B + 'living_ooze', 100)], [L(ACID, by(500, 475, 450, 425))])
  mix('bad_air', [F(B + 'foul_condensate', 500)], [L(SPENT, 250), { id: 'mekanism:dust_sulfur' }, ch('tfmg:nitrate_dust', 1, by(0.5, 0.35, 0.3, 0.25))], 'heated')
  // platinum makes the acid itself: twice as much, and no dirt was harmed for nitrate
  vat('acid_platinum', MIXER, ANYVAT, rep(SULFUR, 3).concat([T('c:nuggets/platinum'), F(WATER, 1000)]), [L(ACID, 1000), ch(B + 'platinum_nugget', 1, by(1, 0.95, 0.9, 0.85))], 2)
  mix('chill', [F(WARM, 250), ICE], [L(COOL, by(250, 240, 230, 220))])
  // machines get nothing from a layer of snow, so without this the coolant loop would need a person with a shovel
  mix('chill_water', [F(WARM, 250), F(WATER, 1000)], [L(COOL, by(225, 200, 185, 170))])

  // ================================================================ 1. THE NODULE LINE
  // Easy 7 steps, Medium 11 and the shared chiller, Hard and Impossible 12 with a third loop and thinner returns
  crush('nodule', I(B + 'abyssal_nodule'), av(B + 'nodule_fines', by(2, 1.5, 1.3, 1.2)).concat([ch('create:copper_nugget', 2, 0.5)]), 250)
  // the lazy version: crush, melt, crush
  mix('nodule_melt', rep(I(B + 'nodule_fines'), 4).concat([COKE]), [{ id: B + 'nodule_matte' }, { id: 'tfmg:slag' }], 'heated', 150)
  crush('nodule_matte', I(B + 'nodule_matte'), [{ id: 'tfmg:nickel_nugget', count: by(8, 6, 5, 4) }, { id: 'northstar:titanium_nugget', count: by(9, 7, 6, 5) }, { id: 'create:copper_nugget', count: 3 }].concat(av(B + 'platinum_nugget', by(1.2, 0.6, 0.4, 0.25)), av(B + 'benthium_nugget', by(0.6, 0.3, 0.2, 0.12))), 250)
  // the full version
  vat('nodule_leach', MIXER, ANYVAT, rep(I(B + 'nodule_fines'), 4).concat([F(ACID, by(250, 500, 500, 500))]), [L(B + 'nodule_liquor', 500)].concat(av(B + 'leach_residue', by(4, 3, 2.5, 2))), 2)
  // Hard and up: the liquor is full of iron, and iron ruins everything. It leaves as red mud, which the chip fab wants
  if (N >= 2) mix('liquor_clean', [F(B + 'nodule_liquor', 500), I('tfmg:limesand')], [L(B + 'clean_liquor', 500), ch(B + 'red_mud', 1, 0.75)])
  const win = (id, liquor) => vat(id, ELEC, HARDVAT, [F(B + liquor, 500)], av('tfmg:nickel_ingot', by(2.5, 2, 1.75, 1.5)).concat([{ id: 'create:copper_nugget', count: by(8, 6, 5, 4) }, ch(B + 'manganese_dust', 1, by(1, 0.75, 0.6, 0.5)), L(SPENT, by(450, 450, 400, 400))]))
  if (N < 2) win('nodule_electrowin', 'nodule_liquor')
  win('nodule_electrowin_clean', 'clean_liquor')
  wash('leach_residue', I(B + 'leach_residue'), [ch('northstar:rutile_concentrate', 1, by(1, 0.8, 0.7, 0.65)), ch(B + 'noble_sand', 1, by(0.5, 0.4, 0.35, 0.3)), ch(B + 'rare_mud', 1, by(0.4, 0.35, 0.3, 0.3))])
  // titanium. The salt goes in here and comes out of the next step. Hard and up: the second step runs hot and wants cooling
  if (N === 0) mix('titanium_easy', [I('northstar:rutile_concentrate'), COKE], [{ id: 'northstar:titanium_ingot' }], 'heated', 200)
  mix('titanium_chlorinate', rep(I('northstar:rutile_concentrate'), 2).concat([SALT, SALT, COKE]), [L('northstar:titanium_tetrachloride', by(1000, 1000, 900, 800))], 'superheated', 200)
  mix('titanium_reduce', rep(T('c:nuggets/aluminum'), by(3, 3, 4, 5)).concat([F('northstar:titanium_tetrachloride', 500)], N >= 2 ? [F(COOL, 100)] : []), [{ id: 'northstar:titanium_ingot' }].concat(av('mekanism:salt', by(1, 1, 0.8, 0.7)), N >= 2 ? [L(WARM, by(0, 0, 90, 80))] : []), 'heated', 200)
  // the posh metals
  if (N === 0) mix('noble_easy', rep(I(B + 'noble_sand'), 4).concat([F(ACID, 250)]), [{ id: B + 'platinum_nugget', count: 8 }, { id: B + 'benthium_nugget', count: 4 }, L(SPENT, 200)], 'heated')
  vat('royal_water', MIXER, ANYVAT, [I('tfmg:nitrate_dust'), SALT, SALT, F(ACID, 250)], [L(B + 'royal_water', by(500, 500, 400, 400))])
  vat('noble_dissolve', MIXER, HARDVAT, rep(I(B + 'noble_sand'), 4).concat([F(B + 'royal_water', 500)]), [L(B + 'noble_liquor', 500), { id: B + 'benthic_residue' }], 2)
  mix('platinum_drop', [F(B + 'noble_liquor', 500), T('c:ingots/zinc')], [{ id: B + 'platinum_nugget', count: by(8, 6, 5, 4) }, L(SPENT, by(400, 400, 375, 350))])
  press('benthium_squeeze', [I(B + 'benthic_residue'), F(COOL, 50)], av(B + 'benthium_nugget', by(4, 3, 2.5, 2)).concat([L(WARM, by(50, 45, 40, 35))]), 'superheated', 200)
  // manganese pays rent in the steelworks: one more ingot from every three
  mix('manganese_steel', [F('tfmg:molten_steel', 432), MANG], [L('tfmg:molten_steel', 576)], 'superheated')

  // ================================================================ 2. THE CINDER AND SLAG LINE
  // Easy 4 steps, Medium and up 7
  crush('lost_machine', I(B + 'lost_machine'), (N === 0 ? av(B + 'hotwork_shard', 2) : []).concat(av(B + 'machine_scrap', by(2, 4, 3.5, 3)), [ch('tfmg:screw', 2, 0.5), ch('minecraft:redstone', 2, 0.5), ch(B + 'salvage', 1, 0.25)]), 300)
  go('salvage_scrap', { type: 'create:milling', ingredients: [I(B + 'salvage')], results: [{ id: B + 'machine_scrap' }, ch('minecraft:iron_nugget', 2, 0.5)], processing_time: 150 })
  wash('machine_scrap', I(B + 'machine_scrap'), [ch(B + 'hotwork_shard', 1, by(0.5, 0.35, 0.3, 0.25)), ch('minecraft:iron_nugget', 3, 0.6), ch('create:copper_nugget', 2, 0.5)])
  // TFMG: 20 mB of molten slag casts into a block, and the block crushes to 2.3 slag. One steel ingot's slag gave back 17 iron nuggets, so the furnace made more iron than it ate
  event.remove({ id: 'create:crushing/slag_block' })
  crush('slag_block', I('tfmg:slag_block'), [ch('tfmg:slag', 1, by(0.35, 0.25, 0.25, 0.2))], 100)
  // the lazy versions
  mix('hotwork_lazy', rep(I(B + 'machine_scrap'), 4).concat([STEEL, CINDER]), [L(B + 'hotwork_melt', by(288, 72, 64, 48)), { id: 'tfmg:slag' }], 'heated', 200)
  press('tile_lazy', rep(I('tfmg:fireclay_ball'), 4).concat([I('tfmg:slag')]), [{ id: B + 'refractory_tile' }], 'heated', 200)
  // the full version
  mix('slag_fume', rep(I('tfmg:slag'), 3).concat([CINDER]), [{ id: B + 'slag_wool', count: 4 }, { id: 'tfmg:cast_iron_nugget', count: 3 }, ch(B + 'flue_dust', 1, by(0.9, 0.7, 0.6, 0.5))], 'superheated', 200)
  vat('slag_spin', SPIN, ANYVAT, [F('tfmg:molten_slag', 250)], [{ id: B + 'slag_wool', count: 2 }, ch(B + 'flue_dust', 1, 0.15)])
  if (N === 0) press('tile_easy', rep(I('tfmg:slag'), 2).concat(rep(I('tfmg:fireclay_ball'), 2), [CINDER]), [{ id: B + 'refractory_tile', count: 3 }], 'heated', 200)
  press('refractory_tile', rep(I(B + 'slag_wool'), 2).concat(rep(I('tfmg:fireclay_ball'), 2), [F(COOL, 100)]), [{ id: B + 'refractory_tile', count: 2 }, L(WARM, by(100, 90, 80, 70))], 'superheated', 200)
  const HOT = by('heated', 'superheated', 'superheated', 'superheated')
  mix('hotwork_melt', rep(I(B + 'hotwork_shard'), 3).concat(rep(STEEL, 3), [CINDER]), [L(B + 'hotwork_melt', by(576, 432, 432, 360))], HOT, 300)
  mix('hotwork_melt_manganese', rep(I(B + 'hotwork_shard'), 3).concat(rep(STEEL, 3), [CINDER, MANG]), [L(B + 'hotwork_melt', by(720, 576, 576, 504))], HOT, 300)
  mix('hotwork_quench', [F(B + 'hotwork_melt', 144), F(COOL, by(50, 50, 75, 100))], [{ id: B + 'hotwork_ingot' }, L(WARM, by(50, 45, 60, 70))])
  // a casting basin holds exactly 144 mB and empties itself, so the waste has to be a chance, not a bigger pour
  go('hotwork_cast', { type: 'tfmg:casting', ingredients: [F(B + 'hotwork_melt', 144)], results: [ch(B + 'hotwork_ingot', 1, by(1, 0.67, 0.6, 0.5))], processing_time: 400 })
  // what it is for, before anyone asks
  event.shaped('createoreexcavation:netherite_drill', [' H ', 'HDH', ' H '], { H: '#c:ingots/hotwork_steel', D: 'createoreexcavation:diamond_drill' }).id(RID('hot_drill'))
  event.shaped('8x tfmg:blast_furnace_reinforcement', ['STS', 'STS', 'STS'], { S: '#c:ingots/steel', T: B + 'refractory_tile' }).id(RID('hot_reinforcement'))
  event.shaped('2x tfmg:fireproof_chemical_vat', ['TVT', 'THT', 'TVT'], { T: B + 'refractory_tile', V: 'tfmg:steel_chemical_vat', H: '#c:ingots/hotwork_steel' }).id(RID('hot_vat'))
  event.shapeless('2x tfmg:fireproof_bricks', [B + 'refractory_tile']).id(RID('hot_bricks'))

  // ================================================================ 3. THE TRINITY LINE
  // Easy 5 steps, Medium and up 9
  crush('crater_glass', I(B + 'crater_glass'), av(B + 'trinity_frit', by(3, 2, 2, 1.5)).concat([ch(B + 'hot_fines', 1, 0.25)]), 250)
  crush('crater_rock', I(B + 'crater_rock'), av(B + 'shocked_grit', by(2, 1.5, 1.25, 1)).concat([ch(B + 'hot_fines', 1, 0.15), ch('northstar:rutile_concentrate', 1, 0.2)]), 300)
  // the lazy version, which is also the whole of the Easy version
  mix('quasicrystal_lazy', rep(I(B + 'trinity_frit'), by(3, 4, 4, 5)).concat(rep(I(B + 'shocked_grit'), by(1, 2, 2, 3)), [T('c:ingots/copper')]), [{ id: B + 'quasicrystal' }], 'superheated', 400)
  // the full version. The melt has two customers, seeds and growth, and they want it 2 to 5
  vat('trinity_melt', ARC, ARCVAT, rep(I(B + 'trinity_frit'), 3).concat([T('c:ingots/copper')]), [L(B + 'trinity_melt', by(900, 750, 675, 600))], 0, 100, 9)
  go('quasi_seed', { type: 'create:filling', ingredients: [I(B + 'shocked_grit'), F(B + 'trinity_melt', 100)], results: [{ id: B + 'quasi_seed' }] })
  vat('quasi_grow', ELEC, HARDVAT, [I(B + 'quasi_seed'), F(B + 'trinity_melt', 250), F(COOL, 100)], av(B + 'quasicrystal', by(1, 1, 0.85, 0.7)).concat([L(WARM, by(100, 90, 80, 70))]), 0, 200)
  vat('quasi_grow_helium', ELEC, HARDVAT, rep(I(B + 'quasi_seed'), 3).concat([I(B + 'helium3'), F(B + 'trinity_melt', 750)]), [{ id: B + 'quasicrystal', count: 3 }], 0, 200)
  press('mirror_film', [I(B + 'quasicrystal'), T('c:nuggets/platinum'), I('tfmg:plastic_sheet'), I('tfmg:plastic_sheet')], [{ id: B + 'mirror_film', count: by(32, 24, 18, 12) }], 'heated')
  press('mirror_film_osmium', [I(B + 'quasicrystal')].concat(rep(T('c:nuggets/osmium'), 6), [I('tfmg:plastic_sheet'), I('tfmg:plastic_sheet')]), [{ id: B + 'mirror_film', count: by(20, 15, 12, 8) }], 'heated')
  // a better sail: the plain recipe makes 8 from glass and plastic
  event.shaped('16x dysoncubeproject:solar_sail', [' F ', 'FAF', ' F '], { F: B + 'mirror_film', A: '#c:plates/aluminum' }).id(RID('film_sail'))
  event.shapeless(B + 'sunshard', rep(B + 'exotic_matter', 8).concat([B + 'quasicrystal'])).id(RID('sunshard'))
  go('exotic_matter', { type: 'mekanism:nucleosynthesizing', item_input: { item: B + 'quasicrystal', count: 1 }, chemical_input: { chemical: 'mekanism:antimatter', amount: by(5, 10, 15, 20) }, output: { id: B + 'exotic_matter', count: 1 }, duration: 400, per_tick_usage: false })
  mix('hot_fines', rep(I(B + 'hot_fines'), 4).concat([F(ACID, 100)]), [{ id: 'sta:nuclear_waste' }, ch(B + 'rare_mud', 1, 0.5), L(SPENT, 50)], 'heated')

  // ================================================================ 4. THE CHIP FAB
  // Easy 7 steps, Medium 10, Hard and Impossible 10 with a cooled furnace
  // waste first. An arc vat with fluoride smelts aluminium twice as well as the starter cell, and the leftovers are the prize
  vat('hall_cell', ARC, ARCVAT, rep(I('tfmg:bauxite_powder'), 3).concat([I('sta:fluoride')]), av('tfmg:aluminum_ingot', by(3, 2, 2, 1.5)).concat([N === 0 ? ch(B + 'rare_mud', 1, 0.5) : { id: B + 'red_mud' }, L('tfmg:carbon_dioxide', 500)]), 0, 100, 9)
  mix('red_mud', rep(I(B + 'red_mud'), 4).concat([COKE]), av(B + 'rare_mud', by(2, 1.5, 1.25, 1)).concat([{ id: 'minecraft:iron_ingot' }, { id: 'tfmg:slag' }]), 'heated', 200)
  mix('heap_leach', rep(T('sta:crushed_uranium'), 4).concat([F(ACID, 200)]), av('sta:yellowcake', by(6, 5, 5, 4.5)).concat(av(B + 'rare_mud', by(1, 1, 0.8, 0.7)), [L(SPENT, 150)]), 'heated', 200)
  mix('waste_strip', rep(I('sta:nuclear_waste'), 4).concat([F(B + 'royal_water', 250)]), [{ id: 'sta:nuclear_waste', count: 3 }].concat(av(B + 'rare_mud', by(3, 2, 1.6, 1.4)), [L(SPENT, 200)]), 'heated', 200)
  if (N === 0) mix('rare_easy', rep(I(B + 'rare_mud'), 4).concat([F(ACID, 250)]), [{ id: B + 'didymium_dust', count: 3 }, { id: B + 'gallium_dust', count: 3 }, L(SPENT, 150)], 'heated', 200)
  vat('rare_leach', MIXER, HARDVAT, rep(I(B + 'rare_mud'), 4).concat([F(ACID, 250)]), [L(B + 'rare_liquor', 500), { id: 'tfmg:cement' }], 2)
  vat('rare_split', SPIN, HARDVAT, [F(B + 'rare_liquor', 500), F('tfmg:kerosene', 100)], av(B + 'didymium_dust', by(3, 2, 1.75, 1.5)).concat(av(B + 'gallium_dust', by(3, 2, 1.75, 1.5)), [L('tfmg:kerosene', by(95, 90, 80, 70)), L(SPENT, 200)]))
  press('supermagnet', [I(B + 'didymium_dust'), I(B + 'didymium_dust'), T('c:ingots/iron'), T('c:ingots/nickel')], [{ id: B + 'supermagnet' }], 'heated', 200)
  saw('supermagnet_cut', I(B + 'supermagnet'), [{ id: 'tfmg:magnet', count: by(6, 4, 4, 3) }])
  // the furnace: superheat, or a Cinder and ordinary heat at twice the speed, or a crucible lined with Trinity Frit for a third more. Hard and up cools it as it is pulled
  const boule = (id, extra, silicon, n, heat, time) => press(id, extra.concat([F('tfmg:liquid_silicon', silicon)], N >= 2 ? [F(COOL, 100)] : []), [{ id: B + 'silicon_boule', count: n }].concat(N >= 2 ? [L(WARM, by(0, 0, 90, 80))] : []), heat, time)
  boule('boule', [I('minecraft:redstone')], 432, 1, by('heated', 'superheated', 'superheated', 'superheated'), 300)
  boule('boule_cinder', [I('minecraft:redstone'), CINDER], 432, 1, 'heated', 150)
  boule('boule_trinity', [I('minecraft:redstone'), CINDER, I(B + 'trinity_frit')], 648, 2, 'heated', 300)
  saw('boule_cut', I(B + 'silicon_boule'), [{ id: B + 'silicon_wafer', count: by(8, 8, 7, 6) }, ch('tfmg:silicon_ingot', 1, 0.5)], 300)
  // etching: acid is slow and four fifths of it comes back. Brine is fast, and leaves its copper behind
  vat('wafer_etch', MIXER, ANYVAT, rep(I(B + 'silicon_wafer'), 4).concat([F(ACID, 200)]), [{ id: B + 'etched_wafer', count: 4 }, L(SPENT, by(180, 160, 150, 140))], 0, 200)
  vat('wafer_etch_brine', MIXER, ANYVAT, rep(I(B + 'silicon_wafer'), 4).concat([F(B + 'smoker_brine', 250)]), [{ id: B + 'etched_wafer', count: 4 }, { id: 'create:copper_nugget' }], 0, 60)
  if (N === 0) mix('wafer_easy', rep(I(B + 'silicon_wafer'), 8).concat([I(B + 'gallium_dust'), F(ACID, 400)]), [{ id: B + 'doped_wafer', count: 8 }, L(SPENT, 350)], 'heated', 200)
  mix('wafer_dope', rep(I(B + 'etched_wafer'), 8).concat([I(B + 'gallium_dust')]), [{ id: B + 'doped_wafer', count: 8 }], 'heated', 200)
  mix('wafer_dope_flue', rep(I(B + 'etched_wafer'), 16).concat([I(B + 'flue_dust')]), [{ id: B + 'doped_wafer', count: 16 }], 'heated', 200)
  // no bench, no problem: a saw in the open air cuts them up, dust and all. 4 chips a wafer either way
  saw('wafer_chips', I(B + 'doped_wafer'), [ch(B + 'chip_a', 1, by(1, 0.4, 0.2, 0.1)), { id: B + 'chip_b', count: 2 }, { id: B + 'chip_c' }].concat(N ? [ch(B + 'chip_c', 1, by(0, 0.6, 0.8, 0.9))] : []), 150)
  event.shaped(B + 'clean_bench', ['GFG', 'PLP', 'SMS'], { G: '#c:glass_blocks', F: B + 'carbon_filter', P: 'tfmg:plastic_sheet', L: 'create:electron_tube', S: '#c:plates/steel', M: 'create:encased_fan' }).id(RID('clean_bench'))
  // what each grade is for
  const TR = B + 'incomplete_board', put = x => ({ type: 'create:deploying', ingredients: [I(TR), x], results: [{ id: TR }] })
  // anything as good as a grade A chip goes in the tag bottledsun:good_chips and works in all three. Force the product, not the method
  const GOOD = T(B + 'good_chips')
  const board = (id, chip, n) => go(id, { type: 'create:sequenced_assembly', ingredient: I('tfmg:empty_circuit_board'), transitional_item: { id: TR }, loops: 1, results: [{ id: 'tfmg:circuit_board', count: n }], sequence: [put(chip), put(I('tfmg:capacitor_item')), put(T('c:wires/copper'))].concat(N >= 2 ? [put(I('tfmg:resistor'))] : []) })
  board('board_a', GOOD, by(3, 2, 2, 2)); board('board_b', I(B + 'chip_b'), by(2, 1, 1, 1))
  go('tube_c', { type: 'create:deploying', ingredients: [T('c:plates/iron'), I(B + 'chip_c')], results: [{ id: 'create:electron_tube', count: 2 }] })
  saw('print_c', I(B + 'chip_c'), [{ id: 'ae2:printed_silicon' }])
  // chapter 8 and on: a perfect chip skips two circuits. The alloys keep it in its own chapter
  event.shaped('mekanism:elite_control_circuit', ['ACA'], { A: '#mekanism:alloys/reinforced', C: '#bottledsun:good_chips' }).id(RID('elite_a'))
  event.shaped('mekanism:ultimate_control_circuit', [' C ', 'A A', ' C '], { A: '#mekanism:alloys/atomic', C: '#bottledsun:good_chips' }).id(RID('ultimate_a'))

  // ================================================================ 5. one odd resource and one small puzzle per biome
  // Deep, trench: pipe the brine, build on the smoker. Deep, garden: a drill, a funnel and a row of beds make ooze. Deep, slope: manganese crust
  mix('smoker_brine', [F(B + 'smoker_brine', 1000)], [{ id: 'create:copper_nugget', count: by(6, 4, 4, 3) }, { id: 'create:zinc_nugget', count: by(5, 3, 3, 2) }, { id: 'mekanism:dust_sulfur' }, ch('minecraft:gold_nugget', 1, 0.5)])
  press('living_ooze', rep(I(B + 'spore_lamp'), 2), [L(B + 'living_ooze', by(400, 250, 250, 200))])
  mix('ooze_bed', [I('minecraft:mud'), I(B + 'spore_lamp'), F(B + 'living_ooze', 500)], [{ id: B + 'ooze_bed' }])
  mix('ooze_meal', [T('minecraft:sand'), F(B + 'living_ooze', 250)], [{ id: 'minecraft:bone_meal', count: 8 }])
  crush('manganese_crust', I(B + 'manganese_crust'), av(B + 'manganese_dust', by(3, 2, 1.75, 1.5)).concat([ch('tfmg:nickel_nugget', 2, 0.5), ch('minecraft:gravel', 1, 0.4)]))
  // Underworks, gallery: scrap to sort. Slag country: crust. Storm halls: frozen lightning. Everywhere: air you can wring out
  crush('scrap_heap', I(B + 'scrap_heap'), av(B + 'machine_scrap', by(3, 2, 2, 1.5)).concat([ch('minecraft:iron_nugget', 4, 0.5), ch('create:copper_nugget', 2, 0.25)]), 250)
  crush('slag_crust', I(B + 'slag_crust'), [{ id: 'tfmg:slag', count: 3 }, { id: 'tfmg:cast_iron_nugget', count: 2 }, ch(B + 'flue_dust', 1, 0.15), ch(B + 'cinder', 1, 0.05)])
  mix('fulgurite_melt', rep(I(B + 'fulgurite'), 2), [L('tfmg:liquid_silicon', by(576, 432, 432, 288))], 'superheated', 200)
  // Crater, bowl: ash to wash. Shards and bloom: a garden of glass that only grows in the open
  wash('fallout_ash', I(B + 'fallout_ash'), [ch(B + 'hot_fines', 1, 0.5), ch(B + 'shocked_grit', 1, 0.3), ch('minecraft:quartz', 1, 0.2)])
  crush('glass_bloom', I(B + 'glass_bloom'), av(B + 'trinity_frit', by(4, 3, 3, 2)).concat([ch(B + 'hot_fines', 1, 0.1)]), 100)
  mix('bloom_bed', [I(B + 'crater_rock'), I(B + 'glass_bloom'), F(B + 'trinity_melt', 250)], [{ id: B + 'bloom_bed' }])

  // ================================================================ metal, big and small
  ;['platinum', 'benthium'].forEach(m => {
    event.shaped(B + m + '_ingot', ['NNN', 'NNN', 'NNN'], { N: B + m + '_nugget' }).id(RID(m + '_ingot'))
    event.shapeless('9x ' + B + m + '_nugget', [B + m + '_ingot']).id(RID(m + '_nugget'))
  })
})
// veins for the lines. Biome tags bottledsun:deep and bottledsun:underworks, the same ones 22_depths.js uses
ServerEvents.recipes(event => {
  const vein = (id, name, icon, biome, salt, type, output, ticks, stress) => {
    event.custom({ type: 'createoreexcavation:vein', name: JSON.stringify({ text: name }), icon: { id: icon, count: 1 }, finite: 'never', amountMultiplierMin: 10.0, amountMultiplierMax: 30.0, priority: 0, biomeWhitelist: biome, placement: { spacing: 16, separation: 4, salt: salt } }).id('bottledsun:vein/' + id)
    event.custom({ type: 'createoreexcavation:' + type, output: output, ticks: Math.round(ticks * BSD.drill), stress: stress, veinId: 'bottledsun:vein/' + id, drill: { tag: 'createoreexcavation:drills' }, priority: 0 }).id('bottledsun:drilling/' + id)
  }
  vein('smoker_field', 'Smoker Field', 'bottledsun:smoker_brine_bucket', 'bottledsun:deep', 70040001, 'extracting', { id: 'bottledsun:smoker_brine', amount: 250 }, 40, 256)
  vein('bad_air', 'Bad Air Pocket', 'bottledsun:foul_condensate_bucket', 'bottledsun:underworks', 70040002, 'extracting', { id: 'bottledsun:foul_condensate', amount: 125 }, 40, 128)
  vein('buried_works', 'Buried Works', 'bottledsun:machine_scrap', 'bottledsun:underworks', 70040003, 'drilling', [{ id: 'bottledsun:machine_scrap', count: 2 }], 300, 256)
})
ServerEvents.tags('item', e => {
  // the hook for designed chips (the Small) and living computers: add their item here, or to this tag from their own file
  e.add('bottledsun:good_chips', 'bottledsun:chip_a')
  ;['platinum', 'benthium'].forEach(m => { e.add('c:ingots/' + m, 'bottledsun:' + m + '_ingot'); e.add('c:nuggets/' + m, 'bottledsun:' + m + '_nugget'); e.add('c:ingots', 'bottledsun:' + m + '_ingot'); e.add('c:nuggets', 'bottledsun:' + m + '_nugget') })
  e.add('c:ingots/hotwork_steel', 'bottledsun:hotwork_ingot'); e.add('c:ingots', 'bottledsun:hotwork_ingot')
  ;['manganese', 'didymium', 'gallium'].forEach(m => e.add('c:dusts/' + m, 'bottledsun:' + m + '_dust'))
})
// smokers count as a hot fan (free smelting) even if the basin trick ever stops working
ServerEvents.tags('block', e => { e.add('create:fan_processing_catalysts/blasting', 'bottledsun:smoker_vent'); e.add('create:passive_boiler_heaters', 'bottledsun:smoker_vent') })

// ==================================================================== the Clean Bench
// Four things make a clean room, and helium-3 makes a cold one. One look at each, once every ten seconds. Nothing is ever lost: a dirty room only makes more grade C
const LLB = {
  batch: 8, chips: ['bottledsun:chip_a', 'bottledsun:chip_b', 'bottledsun:chip_c'],
  a: [10, 22, 34, 46, 58, 70], c: [40, 33, 26, 19, 12, 6],   // percent of grade A and grade C at 0 to 5 points
  shift: () => [15, 0, -5, -10][BSD.n]
}
let llAsk = {}
const llAir = level => {
  let d = String(level.dimension)
  if (d === 'bottledsun:underworks') return [false, 'The air down here is mostly rust. It counts against you.']
  if (d !== 'minecraft:overworld') return [true, 'No smog out here.']
  return bsLevel(bsData(level.server).getDouble('smog')) <= 1 ? [true, 'The air is clean enough.'] : [false, 'Too much smog. Scrubbers would help. /smog has the details.']
}
const llRoom = (level, pos, have) => {
  let c = [pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5], near = false
  level.server.players.forEach(p => { if (p.level === level && !p.isSpectator() && Math.abs(p.x - c[0]) < 3.5 && Math.abs(p.y - c[1]) < 3.5 && Math.abs(p.z - c[2]) < 3.5) near = true })
  let air = llAir(level), roof = !level.canSeeSky(pos.above()), filter = (have['bottledsun:carbon_filter'] || 0) > 0, cold = (have['bottledsun:helium3'] || 0) > 0
  return [
    [roof, roof ? 'Roof: yes.' : 'Roof: no. Weather is technically dust.'],
    [filter, filter ? 'Carbon Filter: fitted.' : 'Carbon Filter: none in the barrel.'],
    [air[0], 'Air: ' + air[1]],
    [!near, near ? 'People: you. You are the dust. It scores you again when you step back.' : 'People: none near it.'],
    [cold, cold ? 'Helium-3: probes are cold.' : 'Helium-3: none. Optional, and it is the last point.']
  ]
}
const llScore = room => room.filter(r => r[0]).length
const llOdds = s => { let a = Math.max(2, Math.min(90, LLB.a[s] + LLB.shift())), c = Math.max(2, Math.min(90 - a, LLB.c[s] - LLB.shift())); return [a, 100 - a - c, c] }
BlockEvents.blockEntityTick('bottledsun:clean_bench', e => {
  let level = e.level, pos = e.block.pos, q = pos.below()
  if (String(BIR.BLOCK.getKey(level.getBlockState(q).getBlock())) !== 'minecraft:barrel') return
  let box = level.getBlockEntity(q); if (!box) return
  let have = bfCount([box]), n = Math.min(LLB.batch, have['bottledsun:doped_wafer'] || 0); if (!n) return
  // room for three kinds of chip, or it waits
  let free = 0; for (let i = 0; i < box.getContainerSize(); i++) if (box.getItem(i).isEmpty()) free++
  if (free < 3) return
  let odds = llOdds(llScore(llRoom(level, pos, have))), got = [0, 0, 0]
  for (let i = 0; i < n * 4; i++) { let r = Math.random() * 100; got[r < odds[0] ? 0 : r < odds[0] + odds[1] ? 1 : 2]++ }
  bfTake([box], 'bottledsun:doped_wafer', n)
  if (have['bottledsun:carbon_filter'] > 0 && Math.random() < n / 24) bfTake([box], 'bottledsun:carbon_filter', 1)   // one filter, about 24 wafers
  if (have['bottledsun:helium3'] > 0 && Math.random() < n / 128) bfTake([box], 'bottledsun:helium3', 1)             // one canister, about 128 wafers
  got.forEach((k, i) => { if (k) bfPut(level, box, q, LLB.chips[i], k) })
  level.spawnParticles('minecraft:end_rod', true, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 0.2, 0.1, 0.2, 4, 0.01)
})
BlockEvents.rightClicked('bottledsun:clean_bench', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server) return
  let t = e.server.tickCount, who = String(e.player.username); if (t - (llAsk[who] || -99) < 5) return; llAsk[who] = t
  let q = e.block.pos.below(), box = String(BIR.BLOCK.getKey(e.level.getBlockState(q).getBlock())) === 'minecraft:barrel' ? e.level.getBlockEntity(q) : null
  if (!box) { e.player.tell(Text.of('The bench wants a barrel under it. Doped Wafers go in the barrel, and the chips come out of the same one.').gray()); return }
  let room = llRoom(e.level, e.block.pos, bfCount([box]))
  // you are standing at it, so score the room as if you had already left
  let s = llScore(room) + (room[3][0] ? 0 : 1), o = llOdds(s)
  e.player.tell(Text.of('Clean Bench: ' + s + ' of 5 once you step back. About ' + o[0] + '% grade A, ' + o[1] + '% grade B, ' + o[2] + '% grade C.').aqua())
  room.forEach(r => e.player.tell(Text.of('  ' + r[1]).color(r[0] ? 'green' : 'gray')))
})
