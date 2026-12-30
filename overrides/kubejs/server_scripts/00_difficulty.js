// priority: 10000
// Bottled Sun: difficulty. The title screen writes config/bottledsun_difficulty.json; it applies when a world is opened or /reload is run.
const BSD = (() => {
  let f = null
  try { f = JsonIO.read('config/bottledsun_difficulty.json') } catch (e) { }
  let lvl = f && f.difficulty ? String(f.difficulty) : 'medium'
  const T = {
    //         alloy  core output  assembly   drill    raids                          smog
    easy:       { n: 0, name: 'Easy',       alloy: 4, core: 2,   pmLoops: 1, pmChance: 1,    drill: 0.7, raid: 0.6, count: 0.6, hp: 0,  breakHard: 0, smog: 0.7, regen: true },
    medium:     { n: 1, name: 'Medium',     alloy: 3, core: 1,   pmLoops: 2, pmChance: 1,    drill: 1,   raid: 1,   count: 1,   hp: 0,  breakHard: 0, smog: 1,   regen: true },
    hard:       { n: 2, name: 'Hard',       alloy: 2, core: 0.5, pmLoops: 3, pmChance: 0.85, drill: 1.5, raid: 1.35,count: 1.5, hp: 6,  breakHard: 3, smog: 1.3, regen: true },
    impossible: { n: 3, name: 'Impossible', alloy: 1, core: 0.5, pmLoops: 5, pmChance: 0.7,  drill: 2,   raid: 1.7, count: 2,   hp: 14, breakHard: 6, smog: 1.6, regen: false }
  }
  let d = T[lvl] || T.medium
  d.id = T[lvl] ? lvl : 'medium'
  d.combat = !(f && f.combat === false)
  console.info('Bottled Sun difficulty: ' + d.name + (d.combat ? '' : ', combat off'))
  return d
})()
// how many of a core one assembly run makes on this difficulty
const bsOut = n => Math.max(1, Math.round(n * BSD.core))
