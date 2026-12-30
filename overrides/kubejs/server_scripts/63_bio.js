// Bottled Sun: living computers. Cultures live in tanks, tanks that touch make a brain, and a brain works out solutions or runs something at home.
//
// THE RULES, as the player sees them (nothing else is going on underneath)
//  1. Five traits from 1 to 10. Speed and Memory make it think. Hardiness lets it cope in the wrong place. Appetite is what it eats. Temper makes young ones change more, and makes it sulk.
//  2. Nine kinds. Each likes one warmth and one light, and gets on best with one other kind.
//  3. Every different kind touching a tank makes it think 20% faster, a friend 40%, up to 80%. An exact copy touching it costs 10%. Every extra kind in the brain adds 5% to all of it.
//  4. A Nursery touching two awake tanks breeds them. Each trait comes from one parent, and sometimes moves by one.
//  5. Nothing dies. No food means asleep, and food wakes it up. The Seed Bank remembers the best of each kind without being asked.
// The big packs make this sort of thing hard with blind luck, exact fill levels and lost samples. Here the odds are kind, near enough is good enough, and a sample never leaves you with less than you had.
//
// Everything runs on one look every 10 seconds, only where the chunk is already loaded. Works in every dimension. Saved as JSON in persistentData.bsbio
const BI = {
  tank: 'bottledsun:culture_tank', nurs: 'bottledsun:culture_nursery', bank: 'bottledsun:seed_bank', crun: 'bottledsun:number_cruncher',
  jar: 'bottledsun:culture_jar', cult: 'bottledsun:culture', sol: 'bottledsun:solution', waste: 'bottledsun:spent_jelly', supper: 'bottledsun:culture_supper',
  // kind: name, warmth (0 cold, 1 mild, 2 warm), light (0 dark, 1 dim, 2 bright), friend, wild traits [speed, memory, hardiness, appetite, temper] or parents, where from
  kinds: [null,
    { n: 'Canteen Mould', w: 1, l: 1, f: 8, wild: [3, 3, 4, 4, 3], from: 'on a composter or a brown mushroom, at home' },
    { n: 'Lamp Ooze', w: 0, l: 0, f: 4, wild: [3, 5, 3, 5, 2], from: 'on Spore Lamps and Ooze Beds, in the Deep' },
    { n: 'Rust Slime', w: 2, l: 0, f: 5, wild: [3, 2, 6, 6, 5], from: 'on Scrap Heaps and Slag Crust, in the Underworks' },
    { n: 'Glass Spore', w: 1, l: 2, f: 2, wild: [6, 3, 2, 5, 7], from: 'on Glass Bloom, in the Crater' },
    { n: 'Star Frost', w: 0, l: 2, f: 3, wild: [3, 4, 4, 2, 3], from: 'on frost, fungus and vines, on any planet' },
    { n: 'Clerk', w: 1, l: 0, f: 7, of: [1, 2] },
    { n: 'Ember Jelly', w: 2, l: 1, f: 6, of: [3, 4] },
    { n: 'Choir', w: 0, l: 1, f: 1, of: [2, 5] },
    { n: 'Little Sun', w: 2, l: 2, f: 0, of: [0, 0] }],   // any two different bred kinds. Friends with everybody
  warmth: ['Cold', 'Mild', 'Warm'], light: ['Dark', 'Dim', 'Bright'],
  heat: { 'minecraft:lava': 2, 'minecraft:lava_cauldron': 2, 'minecraft:magma_block': 1, 'minecraft:campfire': 2, 'minecraft:soul_campfire': 1, 'minecraft:fire': 1, 'create:blaze_burner': 2, 'bottledsun:smoker_vent': 2, 'minecraft:furnace': 1, 'minecraft:ice': -1, 'minecraft:snow_block': -1, 'minecraft:powder_snow': -1, 'minecraft:packed_ice': -1, 'minecraft:blue_ice': -2 },
  food: { 'bottledsun:culture_supper': 6, 'minecraft:sugar': 1, 'minecraft:bone_meal': 1, 'mekanism:bio_fuel': 1 },
  wild: {
    'minecraft:composter': 1, 'minecraft:brown_mushroom': 1, 'minecraft:brown_mushroom_block': 1, 'minecraft:mycelium': 1,
    'bottledsun:spore_lamp': 2, 'bottledsun:ooze_bed': 2, 'bottledsun:scrap_heap': 3, 'bottledsun:slag_crust': 3, 'bottledsun:glass_bloom': 4, 'bottledsun:bloom_bed': 4,
    'northstar:frost': 5, 'northstar:methane_ice': 5, 'northstar:bloom_fungus': 5, 'northstar:plate_fungus': 5, 'northstar:spike_fungus': 5, 'northstar:tower_fungus': 5, 'northstar:mercury_shelf_fungus': 5, 'northstar:coiler_vines': 5, 'northstar:glowing_venus_vines': 5, 'northstar:mars_sprout': 5, 'northstar:mars_sprout_big': 5
  },
  need: [80, 100, 130, 160], ease: [0.3, 0.45, 0.6, 0.8],   // thoughts for one solution. The first four are easier
  grow: [6, 9, 12, 15], birth: 4,                           // rounds of 10 seconds in the nursery, and what it eats
  most: 12, full: 100,                                      // tanks that count in one brain, and thoughts a minute that run a home job at full strength
  chips: [['bottledsun:chip_c', 1], ['bottledsun:chip_b', 2], ['bottledsun:chip_a', 4], ['bottledsun:chip_s', 10]], points: [12, 24, 32, 40], crunch: 12,
  jobs: {
    print: ['Print solutions', 'Worked Solutions land in the barrel.'],
    foreman: ['Run the Works', 'The Works Intake, and later the dead suns, get up to twice as fast.'],
    dispatch: ['Fly the drones', 'Prospector Drones get home in down to half the time.'],
    lookout: ['Watch the sky', 'Meteor showers, flares, storms and distress calls turn up to twice as often, with three minutes of warning. Raids take longer to build up.']
  },
  names: ['Doris', 'Nigel', 'Pudding', 'Mavis', 'Barry', 'Crumpet', 'Gladys', 'Trevor', 'Blob', 'Ethel', 'Keith', 'Dumpling', 'Maureen', 'Sprout', 'Clive', 'Biscuit', 'Hilda', 'Wobble', 'Norman', 'Pickle', 'Brenda', 'Colin', 'Marmalade', 'Agnes', 'Derek', 'Custard', 'Beryl', 'Gordon', 'Button', 'Winifred', 'Roger', 'Turnip', 'Edna', 'Malcolm', 'Noodle', 'Joyce', 'Graham', 'Trifle', 'Olive', 'Kevin', 'Bubble', 'Irene', 'Stanley', 'Crouton', 'Pearl', 'Geoff', 'Muffin', 'Vera', 'Dennis', 'Jelly', 'Rita', 'Alan', 'Parsnip', 'Iris', 'Brian', 'Scone', 'Peggy', 'Ron', 'Squeak', 'Enid']
}
const BI_SIDES = [[1, 0, 0], [-1, 0, 0], [0, 0, 1], [0, 0, -1], [0, 1, 0], [0, -1, 0]]
let biRec = null, biAsk = {}, biLast = {}, biEnvs = {}, biSaid = {}, biLive = {}

const biGet = server => {
  if (biRec) return biRec
  try { biRec = JSON.parse(String(server.persistentData.getString('bsbio') || '{}')) } catch (x) { console.error('Living computers record: ' + x); biRec = {} }
  const def = { m: {}, n: 0, p: 0, best: {}, shelf: [], seen: {}, job: 'print', at: '' }
  for (let k in def) if (biRec[k] === undefined) biRec[k] = def[k]
  return biRec
}
const biSave = server => { if (biRec) server.persistentData.putString('bsbio', JSON.stringify(biRec)) }
let biFore = 0, biForeAt = -9999   // how hard the brain is running the Works, and when it last did
ServerEvents.loaded(e => { biFore = 0; biForeAt = -9999; biRec = null; biAsk = {}; biLast = {}; biEnvs = {}; biSaid = {}; biLive = {} })
const biAdv = (server, k) => server.players.forEach(p => { try { p.unlockAdvancement('bottledsun:bio/' + k) } catch (x) { console.warn('advancement ' + k + ': ' + x) } })

// ------------------------------------------------------------------ cultures. One is a plain list: [kind, speed, memory, hardiness, appetite, temper, generation, name, parents]
const biClamp = v => Math.max(1, Math.min(10, v))
const biName = () => BI.names[Math.floor(Math.random() * BI.names.length)]
const biWild = k => { let w = BI.kinds[k].wild; return [k].concat(w.map(v => biClamp(v + Math.floor(Math.random() * 3) - 1)), [1, biName(), 'wild']) }
const biScore = c => c[1] + c[2] + c[3] + 11 - c[4]          // out of 40. Temper is a matter of taste, so it does not count
const biThink = c => c[1] * (c[2] + 4) / 10                  // thoughts a minute, alone and comfortable
const biEats = c => 0.4 + c[4] * 0.15                       // food a minute
const biSame = (a, b) => { for (let i = 0; i < 6; i++) if (a[i] !== b[i]) return false; return true }
const biFit = (c, env) => Math.max(0.15, 1 - (Math.abs(BI.kinds[c[0]].w - env[0]) + Math.abs(BI.kinds[c[0]].l - env[1])) * 0.025 * (11 - c[3]))
const biFriend = (a, b) => a !== b && (a === 9 || b === 9 || BI.kinds[a].f === b)
// what the neighbours are worth. near is a list of cultures
const biCompany = (c, near) => {
  let seen = {}, up = 0, twin = 0
  near.forEach(o => { if (biSame(c, o)) twin++; else if (o[0] !== c[0] && !seen[o[0]]) { seen[o[0]] = true; up += biFriend(c[0], o[0]) ? 0.4 : 0.2 } })
  return Math.max(0.5, 1 + Math.min(0.8, up) - twin * 0.1)
}
// a wild temper makes for lively children: more changes, good and bad. Memory of who the parents were is kept, because people like to know
const biBreed = (a, b) => {
  let wild = 0.12 + 0.015 * (a[5] + b[5]), c = [Math.random() < 0.5 ? a[0] : b[0]]
  for (let i = 1; i <= 5; i++) {
    let v = Math.random() < 0.5 ? a[i] : b[i]
    if (Math.random() < wild) v += (Math.random() < 0.5 ? 1 : -1) * (Math.random() < 0.1 ? 2 : 1)
    c.push(biClamp(v))
  }
  if (a[0] !== b[0]) {
    let made = 0
    for (let k = 6; k <= 8; k++) { let o = BI.kinds[k].of; if (o[0] === a[0] && o[1] === b[0] || o[0] === b[0] && o[1] === a[0]) made = k }
    if (made && Math.random() < 0.3) c[0] = made
    else if (a[0] >= 6 && b[0] >= 6 && a[0] < 9 && b[0] < 9 && Math.random() < 0.2) { c[0] = made = 9 }
    else made = 0
    if (made) { c[1] = biClamp(c[1] + 1); c[2] = biClamp(c[2] + 1) }   // a new kind starts with a small present
  }
  return c.concat([Math.max(a[6], b[6]) + 1, biName(), a[7] + ' and ' + b[7]])
}
const biBest = (B, c) => { let o = B.best[c[0]]; return !o || biScore(c) > biScore(o) }
const biNote = (server, c) => {
  let B = biGet(server)
  if (biBest(B, c)) B.best[c[0]] = c
  if (B.seen[c[0]]) return
  B.seen[c[0]] = true
  let n = Object.keys(B.seen).length
  bsSay(server, 'New kind: ' + BI.kinds[c[0]].n + '. That is ' + n + ' of 9. It likes it ' + BI.warmth[BI.kinds[c[0]].w].toLowerCase() + ' and ' + BI.light[BI.kinds[c[0]].l].toLowerCase() + '.', 'aqua')
  if (n >= 5) biAdv(server, 'kinds5'); if (n >= 9) biAdv(server, 'kinds9'); if (c[0] >= 6) biAdv(server, 'newkind')
}

// ------------------------------------------------------------------ jars
const biClean = s => String(s).replace(/[^A-Za-z0-9 '.-]/g, '').trim().substring(0, 24)
const biJar = c => Item.of(BI.cult + '[minecraft:custom_data={bio:"' + c.slice(0, 7).concat([biClean(c[7]) || 'Blob', biClean(String(c[8]).substring(0, 60)) || 'wild']).join('|') + '"},minecraft:custom_model_data=' + c[0] + ']')
const biRead = st => {
  let s = String(st.getCustomData().getString('bio') || '').split('|'), c = []
  if (s.length < 9) return null
  for (let i = 0; i < 7; i++) c.push(parseInt(s[i]))
  if (!(c[0] >= 1 && c[0] <= 9)) return null
  for (let i = 1; i <= 5; i++) c[i] = biClamp(c[i] || 1)
  let own = st.getCustomName(), nm = own ? biClean(own.getString()) : ''   // renamed on an anvil? Then that is its name
  return c.concat([nm || s[7], s[8]])
}
// a jar from a loot chest has no label. It turns out to be one of the wild kinds
const biOpen = st => biRead(st) || biWild(1 + Math.floor(Math.random() * 5))
const biHand = (p, st) => p.give(st)

// ------------------------------------------------------------------ places. A machine is known by dimension and position
const biKey = (level, pos) => String(level.dimension) + '|' + pos.getX() + ',' + pos.getY() + ',' + pos.getZ()
const biPos = k => { let q = k.split('|')[1].split(','); return new BPos(parseInt(q[0]), parseInt(q[1]), parseInt(q[2])) }
const biStep = (k, s) => { let a = k.split('|'), q = a[1].split(','); return a[0] + '|' + (parseInt(q[0]) + s[0]) + ',' + (parseInt(q[1]) + s[1]) + ',' + (parseInt(q[2]) + s[2]) }
const biIdAt = (level, pos) => String(BIR.BLOCK.getKey(level.getBlockState(pos).getBlock()))
const biHas = (level, pos) => level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)
const BI_NEW = {}
BI_NEW[BI.tank] = () => ({ t: 'T', c: null, f: 0, a: 0 }); BI_NEW[BI.nurs] = () => ({ t: 'N', c: null, g: 0, k: 'all' }); BI_NEW[BI.bank] = () => ({ t: 'B' }); BI_NEW[BI.crun] = () => ({ t: 'C', p: 0, g: 0 })
const BI_ID = { T: BI.tank, N: BI.nurs, B: BI.bank, C: BI.crun }
const biMeet = (server, level, pos) => { let B = biGet(server), k = biKey(level, pos), id = biIdAt(level, pos); if (!BI_NEW[id]) return null; if (!B.m[k] || BI_ID[B.m[k].t] !== id) B.m[k] = BI_NEW[id](); return B.m[k] }
const biLook = (level, k, r) => {
  let v = r.t === 'N' ? (r.c ? r.c[0] + 1 : r.g > 0 ? 1 : 0) : r.c ? (r.a ? r.c[0] : r.c[0] + 9) : 0
  if (r.l === v) return
  r.l = v; level.getBlock(biPos(k)).set(BI_ID[r.t], { look: String(v) })
}
const biFx = (server, k, what, snd, pitch) => {
  let d = k.split('|')[0], q = biPos(k), c = (q.getX() + 0.5) + ' ' + (q.getY() + 1.1) + ' ' + (q.getZ() + 0.5)
  server.runCommandSilent('execute in ' + d + ' run particle ' + what + ' ' + c + ' 0.3 0.2 0.3 0.02 6')
  if (snd) server.runCommandSilent('execute in ' + d + ' run playsound ' + snd + ' block @a ' + c + ' 0.6 ' + (pitch || 1))
}
// warmth and light where a tank stands. 75 blocks, once a minute for each tank and whenever somebody asks
const biEnv = (level, k, fresh) => {
  let o = biEnvs[k], now = level.server.tickCount
  if (o && !fresh && now - o.t < 1200) return o.v
  let pos = biPos(k), sum = 0
  for (let x = -2; x <= 2; x++) for (let y = -1; y <= 1; y++) for (let z = -2; z <= 2; z++) {
    let q = pos.offset(x, y, z); if (!biHas(level, q)) continue
    let st = level.getBlockState(q), h = BI.heat[String(BIR.BLOCK.getKey(st.getBlock()))]; if (!h) continue
    if (h > 0 && /lit=false|blaze=none|blaze=smouldering/.test(String(st))) continue
    sum += h
  }
  let b = level.getBlock(pos), lum = Math.max(b.getBlockLight(), b.getSkyLight() + level.getSkyDarken())   // the sky counts as bright at night too, so nobody loses sleep over it
  let v = [sum > 0 ? 2 : sum < 0 ? 0 : 1, lum >= 12 ? 2 : lum >= 6 ? 1 : 0]
  biEnvs[k] = { t: now - Math.floor(Math.random() * 200), v: v }
  return v
}

// every tank and nursery that touches this one, however the line bends
const biBrain = (server, level, start) => {
  let B = biGet(server), all = [start], got = {}; got[start] = true
  for (let i = 0; i < all.length && all.length < 64; i++) BI_SIDES.forEach(s => {
    let k = biStep(all[i], s); if (got[k]) return
    let q = biPos(k); if (!biHas(level, q)) return
    let id = biIdAt(level, q); if (id !== BI.tank && id !== BI.nurs) return
    got[k] = true; biMeet(server, level, q); all.push(k)
  })
  all.sort()
  let R = { keys: all, tanks: all.filter(k => B.m[k].t === 'T' && B.m[k].c), nurs: all.filter(k => B.m[k].t === 'N'), boxes: [], at: [] }
  all.forEach(k => { let q = biPos(biStep(k, [0, -1, 0])); if (biHas(level, q) && biIdAt(level, q) === 'minecraft:barrel') { let be = level.getBlockEntity(q); if (be) { R.boxes.push(be); R.at.push(q) } } })
  return R
}
const biNear = (B, k) => { let o = []; BI_SIDES.forEach(s => { let r = B.m[biStep(k, s)]; if (r && r.t === 'T' && r.c && r.a) o.push(r.c) }); return o }
// thoughts a minute from one tank, right now
const biRate = (B, level, k, fresh) => { let r = B.m[k]; if (!r.c || !r.a || r.z > 0) return 0; return biThink(r.c) * biFit(r.c, biEnv(level, k, fresh)) * biCompany(r.c, biNear(B, k)) * (r.s ? 1.2 : 1) }
const biNeed = B => BI.need[BSD.n] * (B.n < BI.ease.length ? BI.ease[B.n] : 1)

// ------------------------------------------------------------------ one brain, one round of 10 seconds
const biWork = (server, level, R) => {
  let B = biGet(server), have = bfCount(R.boxes), eat = {}, first = R.tanks.length ? B.m[R.tanks[0]] : null
  let bite = () => { for (let id in BI.food) if ((have[id] || 0) > 0) { have[id]--; eat[id] = (eat[id] || 0) + 1; return id } return null }
  // the best twelve get a say. Any more wait their turn, and do not eat while they wait
  let turn = R.tanks.slice().sort((a, b) => biThink(B.m[b].c) - biThink(B.m[a].c)), waste = 0
  turn.forEach((k, i) => {
    let r = B.m[k]; if (r.z > 0) r.z--
    if (i >= BI.most) { r.q = 1; return }
    r.q = 0
    if (r.a) r.f -= biEats(r.c) / 6
    if (r.f <= 0) { let id = bite(); if (id) { r.f += BI.food[id]; r.s = id === BI.supper ? 1 : 0; r.a = 1; waste += id === BI.supper ? 1 : 0.5; if (r.s) r.z = 0 } else { r.f = 0; r.a = 0; r.s = 0 } }
    if (r.a && !r.z && Math.random() < r.c[5] * 0.005 / 6) r.z = 6   // a minute of sulking
  })
  let mess = (have[BI.waste] || 0) >= 64, sum = 0
  turn.forEach((k, i) => { if (i < BI.most) sum += biRate(B, level, k) })
  let kinds = {}; turn.forEach((k, i) => { if (i < BI.most && B.m[k].a) kinds[B.m[k].c[0]] = true }); kinds = Math.max(1, Object.keys(kinds).length)
  sum *= 1 + 0.05 * (kinds - 1); if (mess) sum /= 2
  // the nurseries
  R.nurs.forEach(k => biRaise(server, level, k, have, bite))
  for (let id in eat) bfTake(R.boxes, id, eat[id])
  if (first) {
    first.w = (first.w || 0) + waste
    if (first.w >= 1 && R.boxes.length) { let n = Math.floor(first.w); first.w -= n; if ((have[BI.waste] || 0) < 128) bfPut(level, R.boxes[0], R.at[0], BI.waste, n) }
  }
  R.keys.forEach(k => biLook(level, k, B.m[k]))
  let info = { rate: sum, tanks: R.tanks.filter(k => B.m[k].a && !B.m[k].q).length, mess: mess, kinds: kinds, job: R.keys.indexOf(B.at) >= 0 ? B.job : 'print' }
  R.keys.forEach(k => { biLive[k] = info })
  if (info.tanks >= 6) biAdv(server, 'brain6'); if (sum >= BI.full) biAdv(server, 'clever')
  if (sum <= 0) return
  if (info.job !== 'print') { try { biHome(server, info.job, Math.min(1, sum / BI.full)) } catch (x) { console.error('brain at work: ' + x) } return }
  if (!R.boxes.length) return   // nowhere to print
  B.p += sum / 6
  let n = 0; while (B.p >= biNeed(B) && n < 4) { B.p -= biNeed(B); B.n++; n++ }
  if (!n) return
  bfPut(level, R.boxes[0], R.at[0], BI.sol, n)
  biFx(server, R.keys[R.keys.length - 1], 'minecraft:enchant', 'minecraft:block.note_block.chime', 1.4)
  if (B.n === n) bsSay(server, 'Your brain has worked something out. The solution is in the barrel.', 'gold')
  biAdv(server, 'solution')
}
// a record breaker takes over the tank of the weakest neighbour of its own kind
const biSwap = (level, B, k, c) => {
  let at = null
  BI_SIDES.forEach(s => { let x = biStep(k, s), r = B.m[x]; if (r && r.t === 'T' && r.c && r.c[0] === c[0] && biScore(r.c) < biScore(c) && (!at || biScore(r.c) < biScore(B.m[at].c))) at = x })
  if (!at) return false
  let was = B.m[at].c; if (B.shelf.length < 12 && !B.shelf.some(o => biSame(o, was))) B.shelf.push(was)
  B.m[at].c = c; B.m[at].l = -1; biLook(level, at, B.m[at]); return true
}
// a nursery: two awake neighbours, a little food, and patience
const biRaise = (server, level, k, have, bite) => {
  let B = biGet(server), r = B.m[k], near = biNear(B, k)
  if (r.c || near.length < 2) { if (!r.c) r.g = 0; if (r.c) biShelve(server, level, k); return }
  if (!r.g) { let got = 0; while (got < BI.birth) { let id = bite(); if (!id) break; got += BI.food[id] } r.o = (r.o || 0) + got; if (r.o < BI.birth) return; r.o -= BI.birth }
  r.g++
  if (r.g < BI.grow[BSD.n]) return
  let i = Math.floor(Math.random() * near.length), j = Math.floor(Math.random() * (near.length - 1)); if (j >= i) j++
  let c = biBreed(near[i], near[j]), keep = r.k !== 'best' || biBest(B, c)
  r.g = 0; biNote(server, c); biAdv(server, 'young')
  if (!keep) { biFx(server, k, 'minecraft:bubble_pop', null); return }   // let go in the canal, where they do very well
  // better than a parent of its own kind? Then it moves straight in. The parent goes on a Seed Bank shelf if there is room
  if (r.k === 'best' && biSwap(level, B, k, c)) { biFx(server, k, 'minecraft:heart', 'minecraft:entity.frog.lay_spawn', 1.3); return }
  r.c = c; biFx(server, k, 'minecraft:heart', 'minecraft:entity.frog.lay_spawn', 1.3)
  biShelve(server, level, k)
}
// jars in a barrel right under the nursery fill themselves
const biShelve = (server, level, k) => {
  let r = biGet(server).m[k], q = biPos(biStep(k, [0, -1, 0])); if (!biHas(level, q) || biIdAt(level, q) !== 'minecraft:barrel') return
  let box = level.getBlockEntity(q); if (!box || !(bfCount([box])[BI.jar] > 0)) return
  for (let i = 0; i < box.getContainerSize(); i++) if (box.getItem(i).isEmpty()) { box.setItem(i, biJar(r.c)); bfTake([box], BI.jar, 1); r.c = null; return }
}

// ------------------------------------------------------------------ jobs at home. s is how well it is done, 0 to 1
const biHome = (server, job, s) => {
  if (job === 'foreman') { let F = bfGet(server); F.allow = (F.allow || 0) + s; biFore = s; biForeAt = server.tickCount }
  if (job === 'dispatch') { let F = bfGet(server); for (let k in F.pads) if (F.pads[k].back) F.pads[k].back -= Math.round(200 * s) }
  if (job === 'lookout') {
    let d = bsData(server), over = server.getLevel('minecraft:overworld')
    if (!bsPeace(over) && d.getDouble('threat') > 0 && !bsRaiders.length && d.getDouble('threat') < 30) d.putDouble('threat', Math.max(0, d.getDouble('threat') - bsGain(server, d, bsLevel(d.getDouble('smog')), d.getDouble('waste')) * BSD.raid / 6 * 0.4 * s))
    if (typeof blGet === 'undefined') return
    let S = blGet(server), who = {}; server.players.forEach(p => { who[String(p.level.dimension)] = true })
    let watch = (key, dims, what) => {
      let v = S.cd[key]; if (v === undefined || !dims.some(x => who[x])) return
      if (v > 75) v = S.cd[key] = Math.max(70, v - Math.round(10 * s))   // stop short of the last minute: the game's own warnings live there
      if (v > 180) biSaid[key] = false
      else if (!biSaid[key]) { biSaid[key] = true; server.players.forEach(p => { if (dims.indexOf(String(p.level.dimension)) >= 0) p.tell(Text.of('The brain has its eye on the sky: ' + what + ' in ' + (v > 120 ? 'about three minutes.' : 'a minute or two.')).aqua()) }) }
    }
    watch('rain', ['northstar:moon'], 'a meteor shower'); watch('flare', ['northstar:earth_orbit', 'northstar:mercury'], 'a solar flare'); watch('storm', ['northstar:venus'], 'lightning')
    for (let x in who) if (S.cd['call:' + x] > 75) S.cd['call:' + x] = Math.max(70, S.cd['call:' + x] - Math.round(10 * s))
  }
}

// ------------------------------------------------------------------ the Number Cruncher: chips in, answers out, and no conversation
const biCrunch = (server, level, k) => {
  let r = biGet(server).m[k], q = biPos(biStep(k, [0, -1, 0])); if (!biHas(level, q) || biIdAt(level, q) !== 'minecraft:barrel') return
  let box = level.getBlockEntity(q), need = BI.points[BSD.n]; if (!box) return
  if (r.p < need) { let have = bfCount([box]); BI.chips.forEach(c => { let n = Math.min(have[c[0]] || 0, Math.ceil((need - r.p) / c[1])); if (n > 0) { bfTake([box], c[0], n); r.p += n * c[1] } }) }
  if (r.p < need) return
  r.g++; if (r.g < BI.crunch) { if (r.g % 3 === 0) biFx(server, k, 'minecraft:electric_spark', 'minecraft:block.dispenser.fail', 1.6); return }
  r.g = 0; r.p -= need; bfPut(level, box, q, BI.sol, 1); biFx(server, k, 'minecraft:smoke', 'minecraft:block.note_block.bell', 0.8)
}

// ------------------------------------------------------------------ the round
const biRound = server => {
  let B = biGet(server), done = {}, any = false
  Object.keys(B.m).forEach(k => {
    let r = B.m[k]; if (!r || done[k]) return
    let level = server.getLevel(k.split('|')[0]), q = biPos(k); if (!level || !biHas(level, q)) return
    any = true
    try {
      if (biIdAt(level, q) !== BI_ID[r.t]) {   // moved or taken by something that does not say so. Whoever lived here is left on the floor, in a jar
        delete B.m[k]; delete biEnvs[k]; delete biLive[k]; if (r.c) level.getBlock(q).popItem(biJar(r.c)); return
      }
      if (r.t === 'C') { biCrunch(server, level, k); return }
      if (r.t === 'B') return
      let R = biBrain(server, level, k); R.keys.forEach(x => { done[x] = true })
      biWork(server, level, R)
    } catch (x) { console.error('Living computer at ' + k + ': ' + x) }
  })
  if (any) biSave(server)
}
ServerEvents.tick(e => { if (e.server.tickCount % 200 === 60) biRound(e.server) })

// ------------------------------------------------------------------ hands on
;[BI.tank, BI.nurs, BI.bank, BI.crun].forEach(id => {
  BlockEvents.placed(id, e => { if (!e.server) return; let k = biKey(e.level, e.block.pos), o = biGet(e.server).m[k]; if (o && o.c) e.block.popItem(biJar(o.c)); delete biRec.m[k]; delete biEnvs[k]; biMeet(e.server, e.level, e.block.pos); biSave(e.server) })
  BlockEvents.broken(id, e => {
    if (!e.server) return
    let B = biGet(e.server), k = biKey(e.level, e.block.pos), r = B.m[k]; if (!r) return
    delete B.m[k]; delete biEnvs[k]; delete biLive[k]; if (B.at === k) { B.at = ''; B.job = 'print' }
    if (r.c) e.block.popItem(biJar(r.c))
    biSave(e.server)
  })
})
// one click, one answer: main hand only, and the game sometimes sends it twice
const biTwice = e => { let t = e.server.tickCount, w = String(e.player.username); if (t - (biAsk[w] || -99) < 4) return true; biAsk[w] = t; return false }
const biBar = v => { let s = ''; for (let i = 1; i <= 10; i++) s += i <= v ? '\u25A0' : '\u25A1'; return s }
const biTell = (p, s, c) => p.tell(Text.of(s).color(c || 'gray'))
const biNth = n => n + (n % 100 > 10 && n % 100 < 14 ? 'th' : ['th', 'st', 'nd', 'rd'][n % 10] || 'th')
const biCard = (p, c) => { biTell(p, c[7] + ', ' + BI.kinds[c[0]].n + ', ' + biNth(c[6]) + ' generation.', 'gold'); ['Speed', 'Memory', 'Hardiness', 'Appetite', 'Temper'].forEach((n, i) => biTell(p, '  ' + biBar(c[i + 1]) + ' ' + n + ' ' + c[i + 1], ['aqua', 'light_purple', 'green', 'gold', 'red'][i])) }
const biBrainTell = (server, p, k) => {
  let B = biGet(server), L = biLive[k], need = biNeed(B)
  if (!L) { biTell(p, 'It looks round once every ten seconds. Ask again in a moment.'); return }
  biTell(p, 'This brain: ' + L.tanks + (L.tanks === 1 ? ' tank' : ' tanks') + ' awake, ' + L.kinds + (L.kinds === 1 ? ' kind, ' : ' kinds (+' + (L.kinds - 1) * 5 + '%), ') + L.rate.toFixed(1) + ' thoughts a minute.' + (L.tanks >= BI.most ? ' Twelve is as many as can think together. Build another one beside it, with a gap.' : ''), 'aqua')
  if (L.mess) biTell(p, 'There is a stack of Spent Jelly in the barrel, so it is thinking at half speed. Take the jelly out.', 'red')
  if (L.job === 'print') biTell(p, 'Next solution: ' + Math.floor(Math.min(100, B.p * 100 / need)) + '%' + (L.rate > 0 ? ', about ' + Math.max(1, Math.ceil((need - B.p) / L.rate)) + ' min.' : '.'))
  else biTell(p, BI.jobs[L.job][1] + ' Strength ' + Math.round(Math.min(100, L.rate * 100 / BI.full)) + '%.')
  p.tell(Text.of('Its job: ' + BI.jobs[L.job][0] + ' ').white().append(Text.of('[change]').yellow().clickRunCommand('/cultures job').hover(Text.of('Give it something else to do'))))
}
BlockEvents.rightClicked(BI.tank, e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || !e.player) return
  let id = String(e.item.id), p = e.player, s = e.server, level = e.level, k = biKey(level, e.block.pos)
  if (!e.item.isEmpty() && id !== BI.cult && id !== BI.jar && !BI.food[id]) return   // holding a block? Then you are building
  if (biTwice(e)) { e.cancel(); return }
  let r = biMeet(s, level, e.block.pos), c = r.c; biLast[String(p.username)] = k
  if (id === BI.cult) {
    let n = biOpen(e.item); e.item.shrink(1); biHand(p, c ? biJar(c) : Item.of(BI.jar))
    r.c = n; r.a = r.f > 0 ? 1 : 0; r.z = 0; r.l = -1; biNote(s, n); biLook(level, k, r); biSave(s); biFx(s, k, 'minecraft:splash', 'minecraft:item.bottle.empty')
    biTell(p, n[7] + ' moves in' + (c ? ', and ' + c[7] + ' is back in the jar' : '') + '.' + (r.a ? '' : ' It wakes up when it is fed.'), 'aqua')
  } else if (id === BI.jar) {
    if (!c) biTell(p, 'There is nobody in there to sample.')
    else { e.item.shrink(1); biHand(p, biJar(c)); biFx(s, k, 'minecraft:splash', 'minecraft:item.bottle.fill'); biTell(p, 'A sample of ' + c[7] + '. The rest stays in the tank.', 'aqua') }
  } else if (BI.food[id]) {
    if (!c) biTell(p, 'There is nobody in there to feed.')
    else if (r.f >= 6) biTell(p, c[7] + ' is full.')
    else { e.item.shrink(1); r.f += BI.food[id]; r.s = id === BI.supper ? 1 : 0; r.a = 1; r.z = 0; biLook(level, k, r); biSave(s); biFx(s, k, 'minecraft:heart', 'minecraft:entity.generic.eat', 1.4) }
  } else if (!c) biTell(p, 'An empty Culture Tank. Pour a culture into it. To breed two, put a Culture Nursery between them.')
  else {
    let K = BI.kinds[c[0]], v = biEnv(level, k, true), near = biNear(biGet(s), k), fit = biFit(c, v), com = biCompany(c, near), names = {}
    biCard(p, c)
    biTell(p, !r.a ? 'Asleep, because there is no food. Put sugar or bone meal in a barrel under any tank of this brain.' : r.z > 0 ? 'Sulking. It passes in a minute, or at once if you feed it.' : r.q ? 'Waiting its turn. Only twelve can think at once.' : 'Awake and thinking' + (r.s ? ', on a proper supper.' : '.'), r.a && !r.z ? 'green' : 'yellow')
    biTell(p, 'Likes it ' + BI.warmth[K.w].toLowerCase() + ' and ' + BI.light[K.l].toLowerCase() + '. Here it is ' + BI.warmth[v[0]].toLowerCase() + ' and ' + BI.light[v[1]].toLowerCase() + ', so it works at ' + Math.round(fit * 100) + '%.', fit > 0.95 ? 'green' : 'yellow')
    near.forEach(o => { if (biSame(o, c)) names['a copy of itself (-10%)'] = 1; else if (o[0] !== c[0]) names[BI.kinds[o[0]].n + (biFriend(c[0], o[0]) ? ' (friend, +40%)' : ' (+20%)')] = 1 })
    let list = Object.keys(names); biTell(p, 'Company: ' + (list.length ? list.join(', ') + '. Together ' + (com >= 1 ? '+' : '') + Math.round((com - 1) * 100) + '%' + (com >= 1.8 ? ', which is the most it can be.' : '.') : 'nobody different. Another kind next door would help' + (K.f ? ', best of all ' + BI.kinds[K.f].n : '') + '.'))
    biBrainTell(s, p, k)
  }
  e.cancel()
})
BlockEvents.rightClicked(BI.nurs, e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || !e.player) return
  let id = String(e.item.id), p = e.player, s = e.server, k = biKey(e.level, e.block.pos); if (!e.item.isEmpty() && id !== BI.jar) return
  if (biTwice(e)) { e.cancel(); return }
  let r = biMeet(s, e.level, e.block.pos), near = biNear(biGet(s), k)
  if (id === BI.jar) {
    if (!r.c) biTell(p, 'Nothing to collect yet.')
    else { let c = r.c; e.item.shrink(1); biHand(p, biJar(c)); r.c = null; biLook(e.level, k, r); biSave(s); biFx(s, k, 'minecraft:splash', 'minecraft:item.bottle.fill'); biCard(p, c); biTell(p, 'Child of ' + c[8] + '.') }
  } else if (p.isShiftKeyDown()) {
    r.k = r.k === 'best' ? 'all' : 'best'; biSave(s)
    biTell(p, r.k === 'best' ? 'It now keeps only record breakers: new kinds, and anything better than your best of its kind. If a parent of the same kind lives next door, the young one moves straight into its tank. The rest are let go in the canal, where they do very well.' : 'It now keeps every young one.', 'gold')
  } else {
    if (r.c) { biCard(p, r.c); biTell(p, 'Child of ' + r.c[8] + '. Collect it with a Specimen Jar.', 'aqua') }
    else if (near.length < 2) biTell(p, 'It needs to touch two Culture Tanks that are awake. It has ' + near.length + '.', 'yellow')
    else if (!r.g) biTell(p, 'It needs ' + BI.birth + ' food from this brain\'s barrels to start.', 'yellow')
    else biTell(p, 'Something is growing. About ' + Math.max(10, (BI.grow[BSD.n] - r.g) * 10) + ' seconds to go.', 'aqua')
    biTell(p, (r.k === 'best' ? 'Keeps record breakers only.' : 'Keeps every young one.') + ' Sneak and right-click to change that. Specimen Jars in a barrel right underneath fill themselves.')
  }
  e.cancel()
})
BlockEvents.rightClicked(BI.crun, e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || !e.player || !e.item.isEmpty()) return
  if (biTwice(e)) return
  let r = biMeet(e.server, e.level, e.block.pos), need = BI.points[BSD.n], p = e.player
  if (biIdAt(e.level, e.block.pos.below()) !== 'minecraft:barrel') { biTell(p, 'Put a barrel under it. Chips go in the barrel, and solutions come out of the same one.'); return }
  biTell(p, 'Number Cruncher: ' + (r.p < need ? 'waiting for chips, ' + r.p + ' of ' + need + ' points.' : 'working, ' + Math.floor(r.g * 100 / BI.crunch) + '%.'), 'aqua')
  biTell(p, 'A solution takes ' + need + ' points and two minutes. Grade C is 1 point, B is 2, A is 4 and S is 10. It eats the worst ones first.')
})
// samples from the wild. Take as many as you have jars for
Object.keys(BI.wild).forEach(id => BlockEvents.rightClicked(id, e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || !e.player || String(e.item.id) !== BI.jar) return
  if (biTwice(e)) { e.cancel(); return }
  let c = biWild(BI.wild[id]), p = e.player
  e.item.shrink(1); biHand(p, biJar(c)); biNote(e.server, c); biAdv(e.server, 'culture'); biSave(e.server)
  e.server.runCommandSilent('execute as ' + p.username + ' at @s run playsound minecraft:item.bottle.fill player @a ~ ~ ~ 1 1.2')
  biTell(p, 'Something in there waves at you. It is ' + (/^[AEIOU]/.test(BI.kinds[c[0]].n) ? 'an ' : 'a ') + BI.kinds[c[0]].n + ', and the label already says ' + c[7] + '.', 'aqua'); e.cancel()
}))

// ------------------------------------------------------------------ the Seed Bank and /cultures
const biList = (server, p) => {
  let B = biGet(server), row = (c, i, own) => {
    let t = Text.of('  ' + c[7] + ', ' + BI.kinds[c[0]].n + ' ').white().append(Text.of(c.slice(1, 6).join(' ') + ' ').gray()).append(Text.of('[copy]').green().clickRunCommand('/cultures copy ' + i).hover(Text.of('Costs one Specimen Jar')))
    if (own) t = t.append(Text.of(' [clear]').red().clickRunCommand('/cultures clear ' + i).hover(Text.of('Empties this shelf')))
    p.tell(t)
  }
  biTell(p, 'Seed Bank. The numbers are Speed, Memory, Hardiness, Appetite and Temper.', 'gold')
  let any = false; for (let k = 1; k <= 9; k++) if (B.best[k]) { if (!any) biTell(p, 'Best of each kind, kept without being asked:'); any = true; row(B.best[k], 'b' + k, false) }
  if (!any) biTell(p, 'Nothing yet. It fills up as you find cultures.')
  if (B.shelf.length) biTell(p, 'Your shelves, ' + B.shelf.length + ' of 12:'); B.shelf.forEach((c, i) => row(c, 's' + i, true))
}
BlockEvents.rightClicked(BI.bank, e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || !e.player) return
  let id = String(e.item.id), p = e.player, B = biGet(e.server); if (!e.item.isEmpty() && id !== BI.cult && id !== BI.jar) return
  if (biTwice(e)) { e.cancel(); return }
  biMeet(e.server, e.level, e.block.pos); biLast['bank ' + p.username] = biKey(e.level, e.block.pos)
  if (id === BI.cult) {
    let c = biRead(e.item)
    if (!c) biTell(p, 'That jar has no label. Pour it into a tank first and see who it is.')
    else if (B.shelf.some(o => biSame(o, c))) biTell(p, 'There is already a copy of ' + c[7] + ' in there.')
    else if (B.shelf.length >= 12) biTell(p, 'All twelve shelves are full. Right-click with an empty hand and clear one.', 'red')
    else { B.shelf.push(c); biNote(e.server, c); biAdv(e.server, 'bank'); biSave(e.server); biTell(p, 'A copy of ' + c[7] + ' is on the shelf. You keep the jar.', 'green') }
  } else biList(e.server, p)
  e.cancel()
})
ServerEvents.basicPublicCommand('cultures', e => {
  let p = e.player, s = e.server; if (!p) return
  let B = biGet(s), a = String(e.input || '').trim().split(' '), w = String(p.username)
  let atBank = () => { let k = biLast['bank ' + w]; if (!k || k.split('|')[0] !== String(p.level.dimension) || !B.m[k]) return false; let q = biPos(k); return Math.abs(p.x - q.getX()) + Math.abs(p.y - q.getY()) + Math.abs(p.z - q.getZ()) < 16 }
  if (a[0] === 'job') {
    let k = biLast[w]; if (!k || !B.m[k]) { biTell(p, 'Right-click a tank in the brain you mean first, with an empty hand.', 'red'); return }
    if (a[1] && BI.jobs[a[1]]) {
      // one home job in the whole world. Giving it to this brain takes it away from any other
      if (a[1] === 'print') { let L = biLive[k]; if (L && L.job !== 'print') { B.job = 'print'; B.at = '' } } else { B.job = a[1]; B.at = k; biAdv(s, 'job') }
      biSave(s); biTell(p, 'Its job is now: ' + BI.jobs[a[1]][0] + '. It starts within ten seconds.', 'green'); return
    }
    biTell(p, 'What should this brain do? Only one brain at a time can have a job at home. ' + BI.full + ' thoughts a minute does it at full strength.', 'gold')
    for (let j in BI.jobs) p.tell(Text.of('  [' + BI.jobs[j][0] + '] ').yellow().append(Text.of(BI.jobs[j][1]).gray()).clickRunCommand('/cultures job ' + j).hover(Text.of('Click to choose')))
    return
  }
  if (a[0] === 'copy' || a[0] === 'clear') {
    if (!atBank()) { biTell(p, 'Stand by a Seed Bank and right-click it first.', 'red'); return }
    let v = String(a[1] || ''), i = parseInt(v.substring(1)), c = v[0] === 'b' ? B.best[i] : B.shelf[i]; if (!c) { biTell(p, 'That shelf is empty.', 'red'); return }
    if (a[0] === 'clear') { if (v[0] !== 's') return; B.shelf.splice(i, 1); biSave(s); biList(s, p); return }
    if (p.inventory.count(BI.jar) < 1) { biTell(p, 'A copy needs an empty Specimen Jar.', 'red'); return }
    bfPay(p, BI.jar, 1); biHand(p, biJar(c)); biTell(p, 'One ' + c[7] + ', freshly copied.', 'green'); return
  }
  // the field guide
  biTell(p, 'Field guide: ' + Object.keys(B.seen).length + ' of 9 kinds. Solutions so far: ' + B.n + '.', 'gold')
  for (let k = 1; k <= 9; k++) {
    let K = BI.kinds[k], how = K.from ? 'Right-click with a Specimen Jar ' + K.from + '.' : k === 9 ? 'Sometimes comes from two different bred kinds.' : 'Sometimes comes from ' + BI.kinds[K.of[0]].n + ' and ' + BI.kinds[K.of[1]].n + '.'
    if (B.seen[k]) biTell(p, '  ' + K.n + ': ' + BI.warmth[K.w].toLowerCase() + ', ' + BI.light[K.l].toLowerCase() + ', ' + (K.f ? 'friends with ' + BI.kinds[K.f].n : 'friends with everybody') + '. ' + how, 'aqua')
    else biTell(p, '  Not found yet. ' + how)
  }
})
