// Bottled Sun: recipes for living computers and the Number Cruncher. What they do is in 63_bio.js
// The jar from the first ending is needed for the tank and the cruncher, and it is never used up. So nothing here opens before chapter 10
ServerEvents.recipes(event => {
  const N = BSD.n, B = 'bottledsun:', JAR = B + 'bottled_sun', RID = id => B + 'bio/' + id
  const by = (e, m, h, i) => [e, m, h, i][N], I = i => ({ item: i }), T = t => ({ tag: t }), F = (f, a) => ({ type: 'neoforge:single', fluid: f, amount: a })
  const rep = (x, n) => { let o = []; for (let k = 0; k < n; k++) o.push(x); return o }
  const basin = (type, id, ins, outs, heat, time) => { let j = { type: 'create:' + type, ingredients: ins, results: outs }; if (heat) j.heat_requirement = heat; if (time) j.processing_time = time; event.custom(j).id(RID(id)) }

  // ---------------------------------------------------------------- the machines
  event.shaped('8x ' + B + 'culture_jar', [' P ', 'G G', 'GGG'], { P: 'tfmg:plastic_sheet', G: '#c:glass_blocks/colorless' }).id(RID('jar'))
  event.shaped(by(4, 3, 3, 2) + 'x ' + B + 'culture_tank', ['SES', 'GJG', 'SHS'], { S: '#c:plates/steel', E: '#c:circuits/elite', G: '#c:glass_blocks/colorless', J: JAR, H: 'mekanism:hdpe_sheet' }).keepIngredient(JAR).id(RID('tank'))
  event.shaped(B + 'culture_nursery', ['WWW', 'WTW', ' C '], { W: '#minecraft:wool', T: B + 'culture_tank', C: 'minecraft:clock' }).id(RID('nursery'))
  event.shaped(B + 'seed_bank', ['SVS', 'VCV', 'SVS'], { S: '#c:plates/steel', V: B + 'culture_jar', C: '#c:circuits/elite' }).id(RID('seed_bank'))
  event.shaped(B + 'number_cruncher', ['SPS', 'CJC', 'SUS'], { S: '#c:plates/steel', P: 'create:precision_mechanism', C: '#' + B + 'good_chips', J: JAR, U: '#c:circuits/ultimate' }).keepIngredient(JAR).id(RID('number_cruncher'))

  // ---------------------------------------------------------------- supper. The honey version is for anybody who has not been to the Deep
  const plate = [I('minecraft:sugar'), I('minecraft:sugar'), I('minecraft:bone_meal'), I('minecraft:bone_meal')], out = [{ id: B + 'culture_supper', count: 2 }]
  basin('mixing', 'supper', plate.concat([F(B + 'living_ooze', 100)]), out)
  basin('mixing', 'supper_honey', plate.concat([F('create:honey', 250)]), out, 'heated')

  // ---------------------------------------------------------------- what the leftovers are for. Always worth less than the food was, so nothing goes round for ever
  basin('mixing', 'jelly_meal', rep(I(B + 'spent_jelly'), 2).concat([T('minecraft:sand')]), [{ id: 'minecraft:bone_meal', count: 2 }])
  basin('compacting', 'jelly_slime', rep(I(B + 'spent_jelly'), 4), [{ id: 'minecraft:slime_ball', count: 2 }])
  basin('mixing', 'jelly_acid', rep(I(B + 'spent_jelly'), 2).concat([F(B + 'spent_acid', 500)]), [{ id: 'tfmg:sulfuric_acid', amount: by(475, 450, 400, 350) }])
  basin('mixing', 'jelly_mud', rep(I(B + 'spent_jelly'), 8).concat([F('tfmg:sulfuric_acid', 250)]), [{ id: B + 'rare_mud' }, { id: B + 'spent_acid', amount: 200 }], 'heated', 200)

  // ---------------------------------------------------------------- the book is what other recipes ask for. Its size is the only thing that changes with difficulty
  basin('compacting', 'answer_book', rep(I(B + 'solution'), by(4, 8, 12, 16)).concat([I('minecraft:paper')]), [{ id: B + 'answer_book' }])
  // a book works out a much better way to cut foil
  event.shaped('16x dysoncubeproject:solar_sail_package', ['APA', 'PWP', 'APA'], { A: '#c:plates/aluminum', P: 'tfmg:plastic_sheet', W: B + 'answer_book' }).id(RID('sails'))
  // spare answers: work out what a lost page must have said
  event.shapeless(B + 'sealed_patent', [B + 'answer_book', B + 'answer_book', 'minecraft:paper']).id(RID('patent'))
})
