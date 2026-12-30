// Bottled Sun: raider camps. The night shift has to sleep somewhere, and somewhere has coordinates.
// Camps are only numbers until a player or a missile gets close. Then they are built over a couple of seconds.
// Everything is saved as JSON in bsData ('bscamps'). One look per second, block placing spread over ticks.
const BC = {
  quietSites: true,          // combat off: empty condemned sites to demolish instead of camps. false = nothing at all
  heart: 'bottledsun:camp_heart', shield: 'bottledsun:camp_shield', banner: 'bottledsun:camp_banner',
  // how hard a warhead hits: [damage on the spot, reach in blocks, family, kind (c conventional, n nuclear, a antimatter, d dark matter)]
  war: {
    condensive: [45, 12, 'blunt', 'c'], obsidian: [55, 15, 'blunt', 'c'], attractive: [25, 9, 'blunt', 'c'], repulsive: [25, 9, 'blunt', 'c'], antigravity: [20, 20, 'blunt', 'c'], landmine: [20, 5, 'blunt', 'c'],
    incendiary: [30, 12, 'soft', 'c'], shrapnel: [32, 14, 'soft', 'c'], chemical: [30, 14, 'soft', 'c'], anvil: [20, 10, 'soft', 'c'], infestive: [10, 10, 'soft', 'c'], debilitation: [10, 10, 'soft', 'c'],
    fragmentation: [60, 18, 'soft', 'c'], contagious: [45, 16, 'soft', 'c'], exothermic: [140, 40, 'soft', 'c'], ender: [70, 12, 'soft', 'c'],
    breaching: [70, 14, 'crack', 'c'], thermobaric: [180, 30, 'crack', 'c'],
    sonic: [45, 16, 'shake', 'c'], hypersonic: [160, 24, 'shake', 'c'],
    endothermic: [120, 30, 'big', 'c'], emp: [0, 45, 'blunt', 'c'],
    nuclear: [500, 50, 'big', 'n'], antimatter: [800, 45, 'big', 'a'], largeantimatter: [2000, 100, 'big', 'a'], darkmatter: [3000, 50, 'big', 'd']
  },
  // m: how much each family counts. lean: extra reach because the place falls over by itself. tok: tokens. gw: guard waves, gm: guard size
  types: {
    shanty:   { name: 'Shanty', st: 2, w: 5, hp: 40, R: 12, lean: 14, tok: 4, gw: 2, gm: 1, m: { blunt: 1, soft: 1.2, crack: 1, shake: 1.2, big: 1 }, beat: 'anything that goes bang' },
    hive:     { name: 'Hive', st: 3, w: 3, hp: 60, R: 12, lean: 6, tok: 5, gw: 4, gm: 1.6, m: { blunt: 0.6, soft: 2.5, crack: 0.5, shake: 0.8, big: 1 }, beat: 'fragmentation, incendiary, chemical or a cluster' },
    bunker:   { name: 'Bunker', st: 4, w: 3, hp: 140, R: 11, lean: 0, tok: 6, gw: 2, gm: 0.8, m: { blunt: 0.15, soft: 0.08, crack: 2.2, shake: 0.5, big: 1 }, beat: 'breaching or thermobaric' },
    shielded: { name: 'Shielded Camp', st: 5, w: 3, hp: 80, R: 12, lean: 4, tok: 7, gw: 3, gm: 1, sh: true, m: { blunt: 0.8, soft: 0.8, crack: 1, shake: 1, big: 1 }, beat: 'an EMP, then anything' },
    launch:   { name: 'Launch Site', st: 6, w: 3, hp: 110, R: 13, lean: 4, tok: 9, gw: 3, gm: 1, fire: 1, m: { blunt: 0.7, soft: 0.8, crack: 1.2, shake: 1.2, big: 1 }, beat: 'a few of anything, quickly' },
    burrow:   { name: 'Burrow', st: 9, w: 3, hp: 240, R: 11, lean: 0, tok: 10, gw: 3, gm: 1, m: { blunt: 0.05, soft: 0.02, crack: 1, shake: 3, big: 0.8 }, beat: 'sonic or hypersonic, to shake it shut' },
    rail:     { name: 'Railhead', st: 9, w: 3, hp: 260, R: 14, lean: 0, tok: 12, gw: 3, gm: 1.2, fire: 3, m: { blunt: 0.25, soft: 0.2, crack: 1.2, shake: 1.5, big: 1 }, beat: 'hypersonic, thermobaric or nuclear' },
    citadel:  { name: 'Citadel', st: 10, w: 3, hp: 900, R: 15, lean: 0, tok: 16, gw: 4, gm: 1.4, sh: true, m: { blunt: 0.05, soft: 0.02, crack: 0.5, shake: 1, big: 1 }, beat: 'EMP then nuclear, or antimatter for both' },
    eclipse:  { name: 'Eclipse Shrine', st: 12, w: 4, hp: 2000, R: 15, lean: 0, tok: 24, gw: 5, gm: 1.5, sh: true, fire: 3, m: { blunt: 0.02, soft: 0.01, crack: 0.3, shake: 1, big: 1 }, beat: 'large antimatter, dark matter, or a very long day' }
  },
  raid: [0.35, 0.75, 1, 1.2], count: [0.6, 0.85, 1, 1.1],     // threat gain and raid size by number of living camps
  back: [90, 65, 50, 40],                                     // minutes until a replacement moves in, by difficulty
  fire: [0, 40, 25, 15],                                      // minutes between launches, by difficulty (Easy never)
  natural: /^(minecraft|biomesoplenty):.*(grass|dirt|podzol|mud|sand|gravel|stone|terracotta|snow|ice|clay|moss|mycelium|deepslate|granite|diorite|andesite|tuff|calcite|basalt|leaves|log|roots|fern|flower|bush)/,
  made: /brick|cobble|polished|chiseled|slab|stairs|wall|planks|smooth|path|farmland|stripped|glazed|cut_|pot/,
  soft: /log$|leaves|wood$|bamboo|vine|mushroom|cactus|sugar_cane|snow$|cocoa|bee_nest|_stem$/
}
// for 50_world's bsRoster: stage: [[entity id, weight], ...], added on top of everything earlier. Every one is a real monster in our mods.
const BC_ROSTER_LATE = {
  9: [['minecraft:blaze', 1], ['northstar:venus_scorpion', 1.2], ['mutantmonsters:mutant_creeper', 0.25]],
  10: [['northstar:mercury_raptor', 1.5], ['minecraft:evoker', 0.5], ['mutantmonsters:mutant_enderman', 0.2]],
  11: [['northstar:venus_stone_bull', 0.8], ['minecraft:breeze', 1], ['northstar:moon_lunargrade', 1]],
  12: [['minecraft:illusioner', 0.6], ['northstar:mars_cobra', 1.2], ['mutantmonsters:mutant_skeleton', 0.4]],
  13: [['mutantmonsters:mutant_zombie', 0.6], ['mutantmonsters:mutant_creeper', 0.35], ['mutantmonsters:mutant_enderman', 0.3]]
}
// Ballistix keeps missiles as numbers too. If a future version renames these, camps still work, only without missile details
const BCX = (() => {
  try {
    return {
      M: Java.loadClass('ballistix.api.missile.MissileManager'), V: Java.loadClass('ballistix.api.missile.virtual.VirtualMissile'), F: Java.loadClass('ballistix.api.missile.virtual.FlightPath'),
      S: Java.loadClass('ballistix.common.block.subtype.SubtypeBlast'), W: Java.loadClass('net.minecraft.world.level.Level').OVERWORLD, P: Java.loadClass('net.minecraft.world.phys.Vec3')
    }
  } catch (e) { console.warn('camps: Ballistix not readable, using plain explosions: ' + e); return null }
})()
let bcS = null, bcQ = null, bcHits = [], bcLand = {}, bcDirty = false, bcMobs = []
const BCB = Java.loadClass('net.minecraft.world.level.block.Block')

const bcGet = server => {
  if (bcS) return bcS
  let s = String(bsData(server).getString('bscamps') || ''), o = {}
  try { if (s) o = JSON.parse(s) } catch (e) { console.error('camps: could not read saved camps: ' + e) }
  let def = { n: 1, list: [], due: [], wr: [], fall: 0, calm: 0, kills: 0, radio: 0, hold: [] }
  for (let k in def) if (o[k] === undefined || o[k] === null) o[k] = def[k]
  o.list.forEach(c => { if (c.fl && c.fx === undefined) { c.fx = c.x; c.fz = c.z } })
  bcS = o
  return bcS
}
const bcSave = server => { bcDirty = false; if (bcS) bsData(server).putString('bscamps', JSON.stringify(bcS)) }
ServerEvents.loaded(e => { bcS = null; bcQ = null; bcHits = []; bcLand = {}; bcMobs = []; bcGet(e.server) })

const bcHold = (server, x, z, on) => server.runCommandSilent('execute in minecraft:overworld run forceload ' + (on ? 'add ' : 'remove ') + (x - 32) + ' ' + (z - 32) + ' ' + (x + 32) + ' ' + (z + 32))
const bcNow = over => Number(over.getLevelData().getGameTime())
const bcQuiet = over => BSD.combat === false || bsPeace(over)
const bcOff = over => bcQuiet(over) && !BC.quietSites
const bcId = (over, pos) => String(BIR.BLOCK.getKey(over.getBlockState(pos).getBlock()))
const bcDir = (dx, dz) => ['east', 'south east', 'south', 'south west', 'west', 'north west', 'north', 'north east'][((Math.round(Math.atan2(dz, dx) / (Math.PI / 4)) % 8) + 8) % 8]
const bcHub = (server, over) => {
  let d = bsData(server)
  if (d.getBoolean('hub')) return { x: d.getInt('hx'), z: d.getInt('hz') }
  let s = over.getSharedSpawnPos(); return { x: s.getX(), z: s.getZ() }
}
const bcLoaded = (over, x, z, r) => { let ok = true; for (let i = -1; i <= 1; i++) for (let j = -1; j <= 1; j++) if (!over.hasChunk((x + i * r) >> 4, (z + j * r) >> 4)) ok = false; return ok }
const bcFind = i => { let r = null; if (bcS) bcS.list.forEach(c => { if (c.i === i) r = c }); return r }
const bcHeart = c => new BPos(c.x + (c.h ? c.h[0] : 0), c.y + (c.h ? c.h[1] : 1), c.z + (c.h ? c.h[2] : 0))
const bcReal = (server, p) => { let r = null; if (p) server.players.forEach(q => { if (String(q.uuid) === String(p.uuid)) r = q }); return r }

// ------------------------------------------------------------------ what the rest of the pack asks
// multiplier for how fast raids build up
const bcRaidFactor = server => {
  let over = server.getLevel('minecraft:overworld'), S = bcGet(server)
  if (bcQuiet(over) || bsData(server).getInt('stage') < 2) return 1
  if (!S.list.length && !S.kills) return 1   // nobody has moved in yet
  return BC.raid[Math.min(3, S.list.length)] * (bcNow(over) < S.calm ? 0.5 : 1)
}
// multiplier for how many turn up
const bcCountFactor = server => {
  let S = bcGet(server)
  if (bsData(server).getInt('stage') < 2 || !S.list.length && !S.kills) return 1
  return BC.count[Math.min(3, S.list.length)]
}
// fallout from your own nukes, in the same units as stored waste. Fades by half a drum a minute
const bcFallout = server => bcGet(server).fall

// ------------------------------------------------------------------ choosing a place, without loading a single chunk
const bcGround = (over, x, z) => {   // height the world generator would give here: [surface, sea floor]
  let src = over.getChunkSource(), g = src.getGenerator(), rs = src.randomState()
  return [g.getBaseHeight(x, z, HMap.WORLD_SURFACE_WG, over, rs), g.getBaseHeight(x, z, HMap.OCEAN_FLOOR_WG, over, rs)]
}
const bcDry = (over, x, z) => {      // surface height if it is dry and fairly flat, otherwise null
  try {
    let a = bcGround(over, x, z); if (a[0] !== a[1] || a[0] < 62) return null
    let lo = a[0], hi = a[0], pts = [[-9, -9], [9, -9], [-9, 9], [9, 9]]
    for (let i = 0; i < 4; i++) { let b = bcGround(over, x + pts[i][0], z + pts[i][1]); if (b[0] !== b[1]) return null; lo = Math.min(lo, b[0]); hi = Math.max(hi, b[0]) }
    return hi - lo <= 7 ? a[0] - 1 : null
  } catch (e) { return 70 }          // odd world type: accept it, the closer look later decides
}
const bcSpot = (server, over) => {
  let S = bcGet(server), H = bcHub(server, over), st = bsData(server).getInt('stage')
  let lo = Math.min(1400, 350 + (st - 2) * 100), hi = Math.min(2500, 900 + (st - 2) * 160), near = false
  S.list.forEach(c => { if (Math.hypot(c.x - H.x, c.z - H.z) <= 490) near = true })
  if (!near && st <= 8) { lo = 350; hi = 480 }   // one always sits inside the range of the cheapest silo
  for (let k = 0; k < 10; k++) {
    let a = Math.random() * Math.PI * 2, r = lo + Math.random() * (hi - lo), x = Math.floor(H.x + Math.cos(a) * r), z = Math.floor(H.z + Math.sin(a) * r), ok = true
    S.list.forEach(c => { if (Math.hypot(c.x - x, c.z - z) < 220) ok = false })
    if (!ok) continue
    let y = bcDry(over, x, z); if (y !== null) return { x: x, y: y, z: z }
  }
  return null
}
const bcPickType = (server, quiet) => {
  let st = bsData(server).getInt('stage'), have = {}, pool = [], sum = 0
  bcGet(server).list.forEach(c => { have[c.t] = true })
  for (let k in BC.types) {
    let T = BC.types[k]; if (st < T.st) continue
    let w = T.w * Math.max(0.12, 1 - (st - T.st) * 0.15)
    if (have[k]) w *= 0.15
    if (T.fire === 1 && !quiet) w *= [0, 0.35, 1, 1.4][BSD.n]
    if (w > 0) { pool.push([k, w]); sum += w }
  }
  let n = Math.random() * sum
  for (let i = 0; i < pool.length; i++) { n -= pool[i][1]; if (n <= 0) return pool[i][0] }
  return 'shanty'
}
const bcNew = (server, over, type, at) => {
  let S = bcGet(server), quiet = bcQuiet(over), t = type || bcPickType(server, quiet), T = BC.types[t], st = Math.max(2, bsData(server).getInt('stage')), p = at || bcSpot(server, over)
  if (!p) return null
  let hp = Math.round(T.hp * (1 + 0.15 * Math.max(0, st - T.st)) * [0.8, 1, 1.2, 1.4][BSD.n])
  let c = { i: S.n++, t: t, x: p.x, y: p.y, z: p.z, st: st, hp: hp, mx: hp, b: 0, k: quiet ? 1 : 0, kt: quiet ? 1 : 0, sh: T.sh ? 1 : 0, r: Math.floor(Math.random() * 4), g: T.gw, gt: 0, tr: 0, ml: [], fl: 0 }
  if (T.fire) c.nx = bcNow(over) + Math.round(14400 + Math.random() * 9600)
  S.list.push(c)
  let H = bcHub(server, over), first = S.n === 2
  if (first) { c.k = 1 }
  if (quiet) bsSay(server, 'Council notice: a condemned ' + T.name + ' at ' + c.x + ', ' + c.z + '. Demolition by any means. They mean any. (/camps)', 'aqua')
  else if (first) { bsSay(server, 'Smoke on the horizon, about ' + (Math.round(Math.hypot(c.x - H.x, c.z - H.z) / 10) * 10) + ' blocks ' + bcDir(c.x - H.x, c.z - H.z) + ' of the Works. So that is where the night shift lives.', 'gold'); bsSay(server, 'Type /camps for coordinates. While a camp stands, attacks keep coming. Knock them all down and it goes quiet.', 'gray') }
  else bsSay(server, 'New lights in the hills somewhere ' + bcDir(c.x - H.x, c.z - H.z) + ' of the Works. Somebody has moved in.', 'gray')
  bcSave(server)
  return c
}

// ------------------------------------------------------------------ the drawings. y 0 is the floor, so 1 is the first block you can stand next to
const bcSeed = n => { let s = (n * 48271 + 11) % 2147483647; return () => { s = s * 16807 % 2147483647; return s / 2147483647 } }
const bcPlan = c => {
  let q = [], rnd = bcSeed(c.i * 97 + 5), T = BC.types[c.t], out = { heart: [0, 1, 0], sh: [], box: [], floor: ['minecraft:coarse_dirt', 'minecraft:gravel', 'minecraft:dirt'] }
  let P = (x, y, z, id, f) => q.push([x, y, z, id, f || null])
  let any = a => a[Math.floor(rnd() * a.length)]
  let fill = (x0, y0, z0, x1, y1, z1, id) => { for (let y = y0; y <= y1; y++) for (let x = x0; x <= x1; x++) for (let z = z0; z <= z1; z++) P(x, y, z, id) }
  let shell = (x0, y0, z0, x1, y1, z1, id) => { for (let y = y0; y <= y1; y++) for (let x = x0; x <= x1; x++) for (let z = z0; z <= z1; z++) if (x === x0 || x === x1 || z === z0 || z === z1 || y === y1) P(x, y, z, id) }
  let fence = (r, h, ids, gap) => { for (let i = -r; i <= r; i++) [[i, -r], [i, r], [-r, i], [r, i]].forEach(e => { if (e[1] === r && Math.abs(e[0]) <= 1 || rnd() < (gap || 0)) return; let k = h + (rnd() < 0.4 ? 1 : 0); for (let y = 1; y <= k; y++) P(e[0], y, e[1], any(ids)) }) }
  let tent = (x, z) => {
    let w = 'minecraft:' + any(['red', 'brown', 'gray', 'orange', 'black', 'green']) + '_wool'
    for (let d = -2; d <= 2; d++) { P(x - 2, 1, z + d, w); P(x + 2, 1, z + d, w); P(x - 1, 2, z + d, w); P(x + 1, 2, z + d, w); P(x, 3, z + d, w) }
    P(x + 1, 1, z - 1, 'minecraft:hay_block'); P(x, 1, z - 2, 'minecraft:lantern'); out.box.push([x - 1, 1, z - 1])
  }
  let tower = (x, z, h, post, deck) => {
    for (let y = 1; y <= h; y++) { [[-1, -1], [1, -1], [-1, 1], [1, 1]].forEach(e => P(x + e[0], y, z + e[1], post)); P(x, y, z, post); P(x, y, z + 1, 'minecraft:ladder', 'south') }
    for (let i = -2; i <= 2; i++) for (let j = -2; j <= 2; j++) if (!(i === 0 && j === 1)) P(x + i, h + 1, z + j, deck)
    P(x, h + 1, z + 1, 'minecraft:ladder', 'south')
    ;[[-2, -2], [2, -2], [-2, 2], [2, 2]].forEach(e => { P(x + e[0], h + 2, z + e[1], post); P(x + e[0], h + 3, z + e[1], post) })
    for (let i = -2; i <= 2; i++) for (let j = -2; j <= 2; j++) P(x + i, h + 4, z + j, deck)
    P(x - 1, h + 2, z - 1, 'minecraft:lantern')
  }
  let ball = (cy, r, id, keep) => { for (let x = -r; x <= r; x++) for (let y = -r; y <= r; y++) for (let z = -r; z <= r; z++) { let d = Math.sqrt(x * x + y * y + z * z); if (d < r + 0.5 && d >= r - 0.5 && cy + y >= 1 && rnd() < keep && !(z > 0 && x === 0 && cy + y <= 2)) P(x, cy + y, z, typeof id === 'string' ? id : any(id)) } }
  let base = id => { for (let x = -1; x <= 1; x++) for (let z = -1; z <= 1; z++) P(x, 0, z, id) }
  let PL = 'bottledsun:works_plating', HZ = 'bottledsun:hazard_plating'

  if (c.t === 'shanty') {
    fence(10, 3, ['minecraft:spruce_log', 'minecraft:spruce_log', 'minecraft:stripped_spruce_log'], 0.03)
    base(PL); tent(-6, -5); tent(6, -5); if (rnd() < 0.7) tent(-6, 5)
    tower(7, 7, 4 + Math.floor(rnd() * 3), 'minecraft:spruce_log', 'minecraft:spruce_planks')
    P(0, 1, 4, 'minecraft:campfire'); P(-2, 1, 0, 'minecraft:hay_block'); P(2, 1, -1, 'minecraft:cauldron'); P(-2, 1, 10, BC.banner); P(2, 1, 10, BC.banner); P(0, 1, -2, BC.banner)
  } else if (c.t === 'hive') {
    out.floor = ['minecraft:packed_mud', 'minecraft:mud', 'minecraft:coarse_dirt', 'minecraft:sculk']
    ball(1, 5, ['minecraft:packed_mud', 'minecraft:mud_bricks', 'minecraft:packed_mud', 'minecraft:bone_block'], 0.86)
    for (let k = 0; k < 5; k++) { let a = k * 1.257 + rnd(), x = Math.round(Math.cos(a) * 8), z = Math.round(Math.sin(a) * 8), h = 2 + Math.floor(rnd() * 3); fill(x - 1, 1, z - 1, x + 1, h, z + 1, 'minecraft:packed_mud'); fill(x, h + 1, z, x, h + 2, z, 'minecraft:mud_bricks'); P(x, 1, z, 'minecraft:shroomlight') }
    for (let k = 0; k < 6; k++) { let a = k * 1.047, x = Math.round(Math.cos(a) * 10), z = Math.round(Math.sin(a) * 10); for (let y = 1; y <= 5; y++) P(Math.round(Math.cos(a) * (11 - y * 0.6)), y, Math.round(Math.sin(a) * (11 - y * 0.6)), 'minecraft:bone_block'); if (rnd() < 0.7) P(Math.round(x * 0.6), 1, Math.round(z * 0.6), 'minecraft:cobweb') }
    base('minecraft:sculk'); out.box.push([2, 1, -1], [-2, 1, -2]); P(0, 1, -3, BC.banner); P(1, 3, 0, 'minecraft:shroomlight')
  } else if (c.t === 'bunker') {
    out.floor = ['minecraft:gravel', 'minecraft:coarse_dirt', 'minecraft:stone']
    fence(9, 1, ['minecraft:packed_mud', 'minecraft:mud_bricks'], 0.15)
    fill(-3, 0, -3, 3, 0, 3, PL); shell(-4, 1, -4, 4, 6, 4, PL); shell(-3, 1, -3, 3, 5, 3, 'minecraft:reinforced_deepslate'); shell(-2, 1, -2, 2, 4, 2, 'minecraft:polished_deepslate')
    for (let i = -4; i <= 4; i += 2) { P(i, 3, 4, HZ); P(i, 3, -4, HZ); P(4, 3, i, HZ); P(-4, 3, i, HZ); P(i, 7, 4, 'minecraft:iron_bars'); P(i, 7, -4, 'minecraft:iron_bars') }
    for (let y = 4; y <= 6; y++) P(0, y, 0, 'bottledsun:works_grille')   // the maintenance hatch. Every villain has one
    P(1, 1, 1, 'bottledsun:works_lamp'); out.box.push([1, 1, -1], [-1, 1, 1], [7, 1, 0]); tent(-7, 1); P(0, 7, 2, BC.banner); P(-2, 1, 9, BC.banner)
  } else if (c.t === 'shielded') {
    fence(10, 1, [PL, 'bottledsun:works_panel'], 0.1); base(HZ)
    ball(1, 4, ['minecraft:light_blue_stained_glass', 'minecraft:cyan_stained_glass'], 0.45)
    ;[[-7, -7], [7, -7], [-7, 7], [7, 7]].forEach(e => { fill(e[0], 1, e[1], e[0], 3, e[1], PL); P(e[0], 4, e[1], BC.shield); out.sh.push([e[0], 4, e[1]]); P(e[0], 5, e[1], 'minecraft:lightning_rod') })
    tent(0, -8); P(-2, 1, 10, BC.banner); P(2, 1, 10, BC.banner); out.box.push([2, 1, -1])
  } else if (c.t === 'launch') {
    out.floor = ['minecraft:gravel', 'minecraft:gray_concrete_powder', 'minecraft:coarse_dirt']
    fence(11, 2, ['minecraft:iron_bars'], 0.05); base(HZ)
    fill(-9, 0, -5, -3, 0, 5, 'minecraft:gray_concrete'); for (let i = -5; i <= 5; i++) { P(-9, 0, i, HZ); P(-3, 0, i, HZ) }
    fill(-6, 2, 0, -6, 7, 0, 'minecraft:white_concrete'); P(-6, 8, 0, 'minecraft:red_concrete'); P(-6, 9, 0, 'minecraft:end_rod'); P(-6, 1, 0, 'minecraft:blast_furnace')
    ;[[-7, 0], [-5, 0], [-6, 1], [-6, -1]].forEach(e => { P(e[0], 1, e[1], 'minecraft:red_concrete'); P(e[0], 2, e[1], 'minecraft:red_concrete') })
    for (let y = 1; y <= 9; y++) { P(-6, y, -4, HZ); P(-6, y, -3, 'minecraft:iron_bars') } P(-6, 6, -2, PL); P(-6, 9, -2, PL)
    shell(5, 1, -3, 9, 3, 1, PL); P(7, 1, 1, 'minecraft:air'); P(7, 2, 1, 'minecraft:air'); P(6, 2, -2, 'bottledsun:works_lamp'); out.box.push([8, 1, -2], [8, 1, 0], [6, 1, -1]); tent(6, 7); P(0, 1, -3, BC.banner)
  } else if (c.t === 'burrow') {
    for (let y = -14; y <= -8; y++) for (let x = -5; x <= 5; x++) for (let z = -5; z <= 5; z++) P(x, y, z, Math.abs(x) === 5 || Math.abs(z) === 5 || y === -14 || y === -8 ? any(['minecraft:deepslate_tiles', 'minecraft:cracked_deepslate_tiles']) : 'minecraft:air')
    for (let y = -8; y <= 0; y++) for (let x = 3; x <= 5; x++) for (let z = -1; z <= 1; z++) P(x, y, z, x === 4 && z === 0 ? 'minecraft:air' : 'minecraft:deepslate_tiles')
    for (let y = -13; y <= 0; y++) { P(4, y, -1, 'minecraft:deepslate_tiles'); P(4, y, 0, 'minecraft:ladder', 'south') }
    for (let y = 1; y <= 8; y++) { let k = Math.max(0, 3 - Math.floor(y / 3)); [[-k, -k], [k, -k], [-k, k], [k, k]].forEach(e => P(4 + e[0], y, e[1], y % 3 === 0 ? HZ : PL)) }
    out.heart = [0, -13, 0]; P(2, -9, 2, 'bottledsun:works_lamp'); P(-2, -9, -2, 'bottledsun:works_lamp'); out.box.push([-4, -13, -4], [-4, -13, 4], [-3, -13, -4]); P(0, -13, -4, BC.banner)
    tent(-6, -4); fill(-7, 1, 4, -5, 2, 6, 'minecraft:gravel'); fill(-6, 3, 5, -6, 3, 5, 'minecraft:gravel')
  } else if (c.t === 'rail') {
    out.floor = ['minecraft:gravel', 'minecraft:gray_concrete_powder', 'minecraft:stone']
    fence(12, 2, ['minecraft:iron_bars', PL], 0.05)
    for (let z = -12; z <= 12; z++) { let y = 2 + Math.floor((z + 12) / 4); P(-6, y, z, 'minecraft:waxed_exposed_cut_copper'); P(-4, y, z, 'minecraft:waxed_exposed_cut_copper'); if (z % 4 === 0) { for (let k = 1; k < y; k++) P(-5, k, z, PL); P(-5, y, z, HZ); P(-7, y, z, HZ); P(-3, y, z, HZ); P(-5, y + 2, z, HZ); P(-7, y + 1, z, HZ); P(-3, y + 1, z, HZ) } }
    base(HZ); shell(-2, 1, -2, 2, 4, 2, 'minecraft:iron_bars'); P(0, 1, 2, 'minecraft:air'); P(0, 2, 2, 'minecraft:air')
    for (let k = -8; k <= 8; k += 4) { fill(7, 1, k, 8, 4, k + 1, PL); fill(7, 5, k, 8, 5, k + 1, 'bottledsun:works_lamp') }
    out.box.push([5, 1, 0], [5, 1, 4], [5, 1, -4]); P(3, 1, 3, BC.banner)
  } else if (c.t === 'citadel') {
    let B = ['minecraft:polished_blackstone_bricks', 'minecraft:polished_blackstone_bricks', 'minecraft:cracked_polished_blackstone_bricks', 'minecraft:crying_obsidian']
    out.floor = ['minecraft:blackstone', 'minecraft:polished_blackstone', 'minecraft:gravel']; fence(12, 5, B, 0)
    ;[[-12, -12], [12, -12], [-12, 12], [12, 12]].forEach(e => { let sx = e[0] > 0 ? -1 : 1, sz = e[1] > 0 ? -1 : 1; for (let y = 1; y <= 8; y++) for (let i = 0; i < 3; i++) for (let j = 0; j < 3; j++) P(e[0] + sx * i, y, e[1] + sz * j, any(B)) ; P(e[0] + sx, 9, e[1] + sz, BC.shield); out.sh.push([e[0] + sx, 9, e[1] + sz]) })
    fill(-3, 1, -3, 3, 1, 3, 'minecraft:polished_blackstone_bricks'); fill(-2, 2, -2, 2, 2, 2, 'minecraft:crying_obsidian'); out.heart = [0, 3, 0]
    ball(3, 5, ['minecraft:purple_stained_glass', 'minecraft:magenta_stained_glass', 'minecraft:tinted_glass'], 0.5)
    ;[[-6, 0], [6, 0]].forEach(e => { fill(e[0], 1, e[1], e[0], 5, e[1], 'minecraft:crying_obsidian'); P(e[0], 6, e[1], BC.shield); out.sh.push([e[0], 6, e[1]]) })
    out.box.push([-9, 1, -9], [9, 1, -9], [-8, 1, -9], [8, 1, -9]); P(-2, 1, 11, BC.banner); P(2, 1, 11, BC.banner); P(0, 1, -6, BC.banner); P(3, 2, 3, 'minecraft:soul_lantern'); P(-3, 2, 3, 'minecraft:soul_lantern')
  } else {
    out.floor = ['minecraft:black_concrete', 'minecraft:black_concrete', 'minecraft:blackstone']
    for (let k = 0; k < 8; k++) { let a = k * Math.PI / 4, x = Math.round(Math.cos(a) * 12), z = Math.round(Math.sin(a) * 12), h = 6 + (k * 5) % 7; fill(x, 1, z, x, h, z, 'bottledsun:crater_rock'); if (k % 2) { P(x, h + 1, z, BC.shield); out.sh.push([x, h + 1, z]) } else P(x, h + 1, z, 'bottledsun:crater_glass') }
    for (let x = -7; x <= 7; x++) for (let z = -7; z <= 7; z++) { let d = Math.sqrt(x * x + z * z); if (d >= 5.5 && d < 6.6) P(x, 0, z, 'minecraft:orange_concrete'); if (d >= 3.5 && d < 4.5) P(x, 6, z, 'bottledsun:crater_glass') }
    out.heart = [0, 6, 0]; for (let y = 1; y <= 3; y++) P(0, y, 0, 'minecraft:crying_obsidian'); P(0, 4, 0, 'minecraft:end_rod')
    out.box.push([3, 1, 3], [-3, 1, 3], [3, 1, -3], [-3, 1, -3]); P(0, 1, -9, BC.banner); P(0, 1, 9, BC.banner)
  }
  // turn the whole thing so no two look alike
  let turn = v => { let x = v[0], z = v[2]; for (let k = 0; k < c.r; k++) { let t = x; x = -z; z = t } return [x, v[1], z] }
  let F = ['south', 'west', 'north', 'east']
  out.list = q.map(b => { let v = turn(b); return [v[0], v[1], v[2], b[3], b[4] ? F[(F.indexOf(b[4]) + c.r) % 4] : null] })
  out.heart = turn(out.heart); out.sh = out.sh.map(turn); out.box = out.box.map(turn)
  return out
}

// ------------------------------------------------------------------ building it
const bcTop = (over, x, z) => {      // real ground here, looking through trees
  let y = over.getHeight(HMap.MOTION_BLOCKING_NO_LEAVES, x, z) - 1
  for (let k = 0; k < 40; k++) { let q = new BPos(x, y, z), st = over.getBlockState(q); if (st.isAir() || st.canBeReplaced() && st.getFluidState().isEmpty() || BC.soft.test(String(BIR.BLOCK.getKey(st.getBlock())))) y--; else break }
  return y
}
const bcClear = (over, x, z, R, deep) => {   // null if anything here might belong to somebody, otherwise the ground height
  let ys = [], bad = false, y0 = 0
  for (let i = -R - 2; i <= R + 2 && !bad; i += 3) for (let j = -R - 2; j <= R + 2 && !bad; j += 3) {
    let y = bcTop(over, x + i, z + j), q = new BPos(x + i, y, z + j), st = over.getBlockState(q), id = String(BIR.BLOCK.getKey(st.getBlock()))
    if (!st.getFluidState().isEmpty() || !BC.natural.test(id) || BC.made.test(id)) bad = true
    ys.push(y)
  }
  if (bad) return null
  ys.sort((a, b) => a - b); y0 = ys[Math.floor(ys.length / 2)]
  if (ys[ys.length - 1] - ys[0] > 12) return null
  for (let cx = (x - R - 10) >> 4; cx <= (x + R + 10) >> 4; cx++) for (let cz = (z - R - 10) >> 4; cz <= (z + R + 10) >> 4; cz++) {
    if (!over.hasChunk(cx, cz)) return null
    over.getChunk(cx, cz).getBlockEntities().forEach((pos, be) => { if (pos.getY() > y0 - (deep ? 22 : 8) && Math.abs(pos.getX() - x) <= R + 10 && Math.abs(pos.getZ() - z) <= R + 10) bad = true })
  }
  return bad ? null : y0
}
const bcStart = (server, over, c, inbound) => {
  let T = BC.types[c.t]
  if (c.nb && bcNow(over) < c.nb) return
  if (!bcLoaded(over, c.x, c.z, T.R + 12)) return
  if (c.b === 0) {
    let y = bcClear(over, c.x, c.z, T.R, c.t === 'burrow')
    if (y === null) {                 // somebody lives here, or it is a pond. Shuffle along, then give up and move
      if (inbound) { c.nb = bcNow(over) + 1200; return }   // never dodge a missile. The sums settle it instead
      c.tr++
      let H = bcHub(server, over)
      if (c.tr < 14) { for (let k = 0; k < 6; k++) { let x = c.x + Math.floor(Math.random() * 97) - 48, z = c.z + Math.floor(Math.random() * 97) - 48, g = bcDry(over, x, z); if (g !== null && Math.hypot(x - H.x, z - H.z) > 300) { c.x = x; c.z = z; c.y = g; break } } }
      else { let p = bcSpot(server, over); if (p) { c.x = p.x; c.y = p.y; c.z = p.z; c.tr = 0; if (c.k) bsSay(server, 'They have packed up and moved. The new address is in /camps.', 'gray') } }
      bcDirty = true; return
    }
    c.y = y
  }
  let pl = bcPlan(c)
  c.b = 1; c.h = pl.heart; if (c.sh) c.sh = pl.sh; bcDirty = true
  bcQ = { i: c.i, R: T.R, row: -T.R, pl: pl, k: 0, rnd: bcSeed(c.i * 31 + 7), st: {} }
}
const bcState = (Q, id) => { if (!Q.st[id]) { let b = Block.getBlock(id); Q.st[id] = (b && String(BIR.BLOCK.getKey(b)) === id ? b : Block.getBlock('minecraft:blackstone')).defaultBlockState() } return Q.st[id] }
const bcBuild = (server, over) => {
  let Q = bcQ, c = bcFind(Q.i)
  if (!c) { bcQ = null; return }
  if (!bcLoaded(over, c.x, c.z, Q.R + 2)) { bcQ = null; return }   // they walked off. It starts again next time
  let AIR = bcState(Q, 'minecraft:air')
  if (Q.row <= Q.R) {                 // one strip of ground per tick: cut the trees, level it, fill holes
    let i = Q.row++
    for (let j = -Q.R; j <= Q.R; j++) {
      if (i * i + j * j > (Q.R + 0.5) * (Q.R + 0.5) && Math.max(Math.abs(i), Math.abs(j)) > Q.R - 1) continue
      let x = c.x + i, z = c.z + j, h = Math.min(c.y + 34, over.getHeight(HMap.MOTION_BLOCKING, x, z) + 1)
      for (let y = h; y > c.y; y--) { let q = new BPos(x, y, z); if (!over.getBlockState(q).isAir()) over.setBlock(q, AIR, 2) }
      over.setBlock(new BPos(x, c.y, z), bcState(Q, Q.pl.floor[Math.floor(Q.rnd() * Q.pl.floor.length)]), 2)
      for (let y = c.y - 1; y > c.y - 6; y--) { let q = new BPos(x, y, z), s = over.getBlockState(q); if (s.isAir() || s.canBeReplaced()) over.setBlock(q, bcState(Q, 'minecraft:dirt'), 2); else break }
    }
    return
  }
  let n = 0, L = Q.pl.list
  while (Q.k < L.length && n++ < 110) {
    let b = L[Q.k++], q = new BPos(c.x + b[0], c.y + b[1], c.z + b[2])
    if (b[3] === BC.shield && !c.sh) continue
    if (b[4]) over.getBlock(q).set(b[3], { facing: b[4] }); else over.setBlock(q, bcState(Q, b[3]), 2)
  }
  if (Q.k < L.length) return
  L.forEach(b => { if (b[3] === 'minecraft:iron_bars') { let q = new BPos(c.x + b[0], c.y + b[1], c.z + b[2]), st = over.getBlockState(q); over.setBlock(q, BCB.updateFromNeighbourShapes(st, over, q), 2) } })   // join the bars up
  Q.pl.box.forEach(v => { let q = new BPos(c.x + v[0], c.y + v[1], c.z + v[2]); over.setBlock(q, bcState(Q, 'minecraft:barrel'), 3); let be = over.getBlockEntity(q); if (be) bcLoot(c.st, false).forEach(l => bfPut(over, be, q, l[0], l[1])) })
  over.setBlock(bcHeart(c), bcState(Q, BC.heart), 3)
  c.b = 2; c.bx = Q.pl.box; bcQ = null
  bcSave(server)
}

// ------------------------------------------------------------------ what is in the boxes. Never anything from a chapter you have not reached
const bcLoot = (st, rich) => {
  let o = [], add = (chance, id, a, b) => { if (Math.random() < chance) o.push([id, a + Math.floor(Math.random() * (b - a + 1))]) }
  if (!rich) {
    add(1, 'bottledsun:salvage', 2, 5 + Math.floor(st / 2)); add(0.5, 'minecraft:bread', 2, 6); add(0.5, 'minecraft:gunpowder', 2, 6); add(0.35, 'bottledsun:works_token', 1, 2); add(0.3, 'cgs:paper_cartridge', 8, 16); add(0.12, 'bottledsun:sealed_patent', 1, 1); add(0.12, 'bottledsun:camp_intel', 1, 1)
    if (st >= 5) add(0.3, 'ballistix:condensive', 1, 2)
    return o
  }
  add(1, 'bottledsun:salvage', 8 + st * 2, 14 + st * 3); add(1, 'bottledsun:works_token', 2, 3 + Math.floor(st / 3)); add(1, 'minecraft:gunpowder', 8, 20); add(0.6, 'bottledsun:sealed_patent', 1, 1); add(0.4, 'bottledsun:camp_intel', 1, 1); add(0.05, 'bottledsun:sunshard', 1, 1); add(0.4, 'minecraft:diamond', 1, 3)
  if (st >= 4) add(0.8, 'mekanism:ingot_steel', 12, 28)
  if (st >= 5) { add(0.7, 'tfmg:plastic_sheet', 6, 14); add(0.7, 'ballistix:missiletier1', 1, 3); add(0.7, 'ballistix:condensive', 2, 4) }
  if (st >= 6) { add(0.5, 'tfmg:circuit_board', 1, 3); add(0.5, 'ae2:engineering_processor', 6, 12) }
  if (st >= 7) { add(0.5, 'ballistix:missiletier2', 1, 2); add(0.5, 'ballistix:breaching', 1, 2); add(0.4, 'sta:potassium_iodide', 2, 6) }
  if (st >= 8) { add(0.5, 'mekanism:alloy_reinforced', 4, 8); add(0.35, 'ballistix:missiletier3', 1, 1) }
  if (st >= 9) { add(0.5, 'minecraft:netherite_scrap', 1, 3); add(0.5, 'mekanism:alloy_atomic', 2, 6); add(0.4, 'ballistix:hypersonic', 1, 1) }
  if (st >= 11) add(0.5, 'mekanism:pellet_antimatter', 1, 2)
  if (st >= 12) { add(0.4, 'minecraft:nether_star', 1, 1); add(0.35, 'ballistix:antimatter', 1, 1) }
  return o
}

// ------------------------------------------------------------------ explosions. Every Ballistix blast, cannon shell and TNT passes through here
const bcMissiles = () => {
  let o = []; if (!BCX) return o
  try { BCX.M.getMissilesForLevel(BCX.W).forEach(m => { let p = m.blockPosition(), g = m.targetData.target; o.push({ id: String(m.getId()), u: m.getId(), x: p.getX(), y: p.getY(), z: p.getZ(), tx: g.getX(), tz: g.getZ(), w: String(m.payloadData.blastId).replace('ballistix:', '') }) }) } catch (e) { console.warn('camps: missile list: ' + e) }
  return o
}
const bcEnemy = id => { let r = null; if (bcS) bcS.list.forEach(c => { if (c.ml.indexOf(id) >= 0) r = c }); return r }
LevelEvents.beforeExplosion(e => {
  if (!bcS || !bcS.list.length || String(e.level.dimension) !== 'minecraft:overworld' || !e.level.server) return
  let x = Number(e.x), y = Number(e.y), z = Number(e.z), near = null, nd = 160, t = e.level.server.tickCount, w = null, enemy = false, best = 24, id = null
  bcS.list.forEach(c => { let d = Math.hypot(c.x - x, c.z - z); if (d < nd) { nd = d; near = c } if (c.ml.length) enemy = true })
  if (!near && !enemy) return
  bcMissiles().forEach(m => { let d = Math.hypot(m.x - x, m.z - z); if (d < best && (Math.abs(m.y - y) < 24 || m.y < -50)) { best = d; w = m.w; id = m.id } })
  if (id && bcEnemy(id)) { bcLand[id] = true; return }
  if (!near || bcHits.length > 60) return
  let size = 3; try { size = Number(e.size) } catch (q) { }
  bcHits.push({ c: near.i, x: x, y: y, z: z, w: w, m: !!w, s: size, t: t })
})
// placed warheads, grenades and minecarts: the blast itself says what it was
EntityEvents.spawned('ballistix:blast', e => {
  if (!e.server || !bcHits.length) return
  let b = e.entity, t = e.server.tickCount
  for (let i = bcHits.length - 1; i >= 0; i--) { let h = bcHits[i]; if (h.t !== t) break; if (!h.w && Math.abs(h.x - b.x) < 3 && Math.abs(h.z - b.z) < 3) { h.w = String(b.blastId).replace('ballistix:', ''); return } }
})
const bcShieldUp = (over, c) => {
  if (!c.sh) return false
  if (c.b !== 2 || !bcLoaded(over, c.x, c.z, BC.types[c.t].R)) return true
  let n = 0; c.sh.forEach(v => { if (bcId(over, new BPos(c.x + v[0], c.y + v[1], c.z + v[2])) === BC.shield) n++ })
  if (!n) { c.sh = 0; bcDirty = true }
  return n > 0
}
const bcDrop = (server, over, c) => {   // the shield goes out
  if (c.b === 2 && c.sh && bcLoaded(over, c.x, c.z, BC.types[c.t].R)) c.sh.forEach(v => { let q = new BPos(c.x + v[0], c.y + v[1], c.z + v[2]); if (bcId(over, q) === BC.shield) { over.getBlock(q).set('minecraft:air'); over.spawnParticles('minecraft:electric_spark', true, q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5, 0.4, 0.4, 0.4, 20, 0.3) } })
  c.sh = 0; bcDirty = true
}
const bcJudge = (server, over, c, list) => {
  let T = BC.types[c.t], sum = 0, miss = null, blocked = false, emp = false, dud = false, big = 'c', typed = list.filter(h => h.w), close = 999
  list.forEach(h => {
    if (!h.w) { let echo = false; typed.concat(c.lh || []).forEach(g => { if (Math.abs(g.x - h.x) < 30 && Math.abs(g.z - h.z) < 30 && h.t - g.t < 400 && h.t >= g.t) echo = true }); if (echo) return }   // rumble from a warhead already counted
    let W = h.w ? (BC.war[h.w] || [30, 12, 'blunt', 'c']) : [h.s * 9, h.s * 2 + 3, 'blunt', 'c'], d = Math.hypot(h.x - c.x - (c.h ? c.h[0] : 0), h.z - c.z - (c.h ? c.h[2] : 0)), reach = W[1] + (h.w ? T.lean : 0)
    if (c.b === 2 && c.t !== 'burrow' && Math.abs(h.y - c.y) > W[1] + 16) return
    if (d > reach) { if (h.m && (!miss || d < miss.d)) miss = { d: d, x: h.x, z: h.z }; return }
    if (bcShieldUp(over, c)) {
      if (h.w === 'emp' || W[3] !== 'c' && W[3] !== 'n') { bcDrop(server, over, c); emp = true } else { blocked = true; return }
    }
    if (h.w === 'emp') { dud = true; return }
    close = Math.min(close, d); if (W[3] !== 'c') big = W[3]
    sum += W[0] * (T.m[W[2]] || 1) * (d <= 2 ? 1 : 1 - 0.7 * d / reach)
  })
  if (typed.length) c.lh = typed.map(h => ({ x: h.x, z: h.z, t: h.t }))
  if (sum > 0 || blocked || emp) { if (!c.k) c.k = 1; c.kt = 1; bcDirty = true }
  if (emp) bsSay(server, 'The shield over the ' + T.name + ' just went out. So did their kettle. It is soft now.', 'aqua')
  if (blocked && !emp) bsSay(server, 'Direct hit on the ' + T.name + ', and the shield ate it. It needs an EMP, or someone on foot with a pickaxe.', 'yellow')
  if (dud && !emp && sum < 1) bsSay(server, 'The EMP went off over the ' + T.name + '. Nothing there was plugged in.', 'gray')
  if (sum >= 1) {
    c.hp -= sum; c.lk = big; c.lt = server.tickCount
    if (c.hp <= 0) { bcDown(server, over, c, big, null); return }
    let pct = Math.max(1, Math.round(c.hp * 100 / c.mx))
    if (typed.length || pct < 90) bsSay(server, 'Hit on the ' + T.name + (close < 900 ? ', ' + Math.round(close) + ' blocks from the middle' : '') + '. ' + pct + '% still standing.' + (sum < c.mx * 0.12 ? ' It barely noticed. Try ' + T.beat + '.' : ''), 'yellow')
  } else if (!blocked && !emp && !dud && miss) {
    let dx = c.x - miss.x, dz = c.z - miss.z
    bsSay(server, 'Missed by ' + Math.round(miss.d) + ' blocks. Aim ' + (Math.abs(dx) > 4 ? Math.round(Math.abs(dx)) + ' further ' + (dx > 0 ? 'east' : 'west') : '') + (Math.abs(dx) > 4 && Math.abs(dz) > 4 ? ' and ' : '') + (Math.abs(dz) > 4 ? Math.round(Math.abs(dz)) + ' further ' + (dz > 0 ? 'south' : 'north') : '') + ', or fit a better support frame.', 'gray')
  }
}

// ------------------------------------------------------------------ and that is the end of that
const BC_GONE = ['The night shift has been given notice.', 'Their landlord will be furious.', 'Structural review: complete.', 'They left in a hurry. And in several directions.', 'The view from the Works is much improved.']
const bcDown = (server, over, c, kind, who) => {
  let S = bcGet(server); if (S.list.indexOf(c) < 0) return
  let T = BC.types[c.t], quiet = bcQuiet(over), d = bsData(server)
  S.list = S.list.filter(x => x !== c); if (bcQ && bcQ.i === c.i) bcQ = null
  if (c.fl) S.hold.push([c.fx, c.fz, bcNow(over) + 500])   // chunks held for a missile are let go a little later
  S.kills++; S.calm = bcNow(over) + 24000; S.due.push(bcNow(over) + Math.round(BC.back[BSD.n] * 1200 * (0.85 + Math.random() * 0.3)))
  d.putInt('camps', S.kills)
  bcHits = bcHits.filter(h => h.c !== c.i); c.ml.forEach(id => { if (BCX) bcMissiles().forEach(m => { if (m.id === id) BCX.M.removeMissile(BCX.W, m.u) }) })
  let here = c.b === 2 && bcLoaded(over, c.x, c.z, T.R)
  if (here) {
    bcDrop(server, over, c)
    let q = bcHeart(c); if (bcId(over, q) === BC.heart) over.getBlock(q).set('minecraft:air')
    let at = q.getX() + ' ' + q.getY() + ' ' + q.getZ()
    server.runCommandSilent('particle minecraft:explosion_emitter ' + at + ' 1 1 1 0 3 force'); server.runCommandSilent('playsound minecraft:entity.ender_dragon.growl master @a ' + at + ' 3 0.6')
    if (kind !== 'c' && kind !== 'h' && c.bx) c.bx.forEach(v => { let be = over.getBlockEntity(new BPos(c.x + v[0], c.y + v[1], c.z + v[2])); if (be && be.getContainerSize) for (let i = 0; i < be.getContainerSize(); i++) be.setItem(i, Item.empty) })
  }
  let tok = T.tok + Math.floor(c.st / 3) + BSD.n
  server.players.forEach(p => { p.give(Item.of('bottledsun:works_token', tok)); p.give(Item.of(BC.banner)) })
  bsTitle(server, T.name.toUpperCase() + ' DOWN', BC_GONE[Math.floor(Math.random() * BC_GONE.length)], 'gold')
  server.runCommandSilent('execute as @a at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 0.7 1.1')
  let left = S.list.length
  if (kind === 'c' || kind === 'h') {
    S.wr.push({ x: c.x, z: c.z, st: c.st }); if (S.wr.length > 6) S.wr.shift()
    bsSay(server, tok + ' tokens and their banner. The strongbox survived: X ' + c.x + '  Z ' + c.z + '. Go and get it.', 'gold')
  } else {
    S.fall = Math.min(40, S.fall + (kind === 'n' ? 12 : kind === 'a' ? 5 : 0)); d.putDouble('smog', d.getDouble('smog') + (kind === 'n' ? 30 : 10))
    bsSay(server, tok + ' tokens and a banner that was blown clear. The strongbox was not. ' + (kind === 'n' ? 'The fallout is drifting home, and things that glow will follow it.' : kind === 'd' ? 'There is no dust. There is no anything.' : 'The dust still counts as smog.'), 'gold')
  }
  if (!quiet) bsSay(server, left ? left + (left === 1 ? ' camp' : ' camps') + ' left. Attacks are slower for a while.' : 'No camps left. The nights are about to get very quiet, for ' + Math.round((Math.min.apply(null, S.due) - bcNow(over)) / 1200) + ' minutes or so.', 'green')
  bcSave(server)
}
BlockEvents.broken('bottledsun:camp_heart', e => {
  let s = e.level.server; if (!s || !bcS) return
  let c = null; bcS.list.forEach(x => { if (x.b === 2) { let q = bcHeart(x); if (q.getX() === e.block.x && q.getY() === e.block.y && q.getZ() === e.block.z) c = x } })
  if (!c) return
  let p = bcReal(s, e.player)
  if (bcShieldUp(e.level, c)) { if (p) p.setStatusMessage(Text.of('It will not budge. Break the shield blocks first, or bring an EMP.').aqua()); e.cancel() }
  if (!p) e.cancel()              // warheads are settled by bcJudge, so what beats what stays true
  let lv = e.level; s.scheduleInTicks(1, () => { if (bcId(lv, bcHeart(c)) !== BC.heart) bcDown(s, lv, c, 'h', p) })
})
BlockEvents.broken('bottledsun:camp_shield', e => {
  let s = e.level.server; if (!s || !bcS) return
  let c = null; bcS.list.forEach(x => { if (x.b === 2 && x.sh && x.sh.length) x.sh.forEach(v => { if (x.x + v[0] === e.block.x && x.y + v[1] === e.block.y && x.z + v[2] === e.block.z) c = x }) })
  if (!c) return
  let p = bcReal(s, e.player)
  if (!p) e.cancel()              // blasts slide off
  let lv = e.level
  s.scheduleInTicks(1, () => { let n = 0; if (c.sh) c.sh.forEach(v => { if (bcId(lv, new BPos(c.x + v[0], c.y + v[1], c.z + v[2])) === BC.shield) n++ }); if (p) p.setStatusMessage(Text.of(n ? n + ' shield' + (n === 1 ? '' : 's') + ' to go.' : 'The shield is down. Go for the heart.').aqua()); if (!n) { c.sh = 0; bcDirty = true } })
})

// ------------------------------------------------------------------ the locals
const bcGuards = (server, over, c, p) => {
  let T = BC.types[c.t], st = Math.max(c.st, bsData(server).getInt('stage')), n = Math.min(16, Math.max(2, Math.round((3 + st * 0.6) * T.gm * BSD.count))), roster = bsRoster(Math.min(st, 13))
  bcMobs = bcMobs.filter(m => m.isAlive() && !m.isRemoved())
  if (bcMobs.length > 4) return
  c.g--; c.gt = bcNow(over); bcDirty = true
  for (let i = 0; i < n; i++) {
    let a = Math.random() * Math.PI * 2, r = T.R - 4 + Math.random() * 8, x = Math.floor(c.x + Math.cos(a) * r), z = Math.floor(c.z + Math.sin(a) * r)
    if (!over.hasChunk(x >> 4, z >> 4)) continue
    let id = bsPick(roster), m = over.createEntity(id); if (!m) continue
    m.setPosition(x + 0.5, over.getHeight(HMap.MOTION_BLOCKING_NO_LEAVES, x, z) + 0.2, z + 0.5)
    m.persistentData.putBoolean('bcGuard', true)     // not raiders: no salvage, no tokens, no bonus for farming them
    try {
      let hp = BSD.hp + Math.max(0, st - 8) * 5; if (hp > 0) { let h = m.getAttribute(Attr.MAX_HEALTH); h.setBaseValue(h.getBaseValue() + hp); m.setHealth(m.getMaxHealth()) }
      if (/minecraft:(zombie|husk|skeleton|stray|pillager)$/.test(id)) { m.setHeadArmorItem(Item.of('minecraft:' + (st >= 6 ? 'diamond' : st >= 4 ? 'iron' : 'chainmail') + '_helmet')); m.setDropChance('head', 0) }
      if (/skeleton$|stray$/.test(id) && id.indexOf('wither') < 0 && id.indexOf('mutant') < 0) m.setMainHandItem(Item.of('minecraft:bow'))
      if (id === 'minecraft:pillager') m.setMainHandItem(Item.of('minecraft:crossbow'))
      if (id === 'minecraft:vindicator') m.setMainHandItem(Item.of('minecraft:iron_axe'))
      if (id === 'minecraft:illusioner') m.setMainHandItem(Item.of('minecraft:bow'))
      if (id === 'minecraft:wither_skeleton') { m.setMainHandItem(Item.of('minecraft:stone_sword')); m.setDropChance('mainhand', 0) }
    } catch (x2) { }
    m.spawn(); bcMobs.push(m); try { m.setTarget(p) } catch (x2) { }
  }
  bsSay(server, ['They have noticed you.', 'Somebody rang a dinner bell. You are dinner.', 'The camp is awake now.'][Math.floor(Math.random() * 3)], 'red')
}

// ------------------------------------------------------------------ incoming. Real missiles, so real defences stop them
const bcTarget = (server, over, n) => {      // open ground near the hub, never within 6 blocks of a machine or a chest
  let H = bcHub(server, over), be = [], out = []
  for (let cx = (H.x >> 4) - 4; cx <= (H.x >> 4) + 4; cx++) for (let cz = (H.z >> 4) - 4; cz <= (H.z >> 4) + 4; cz++) if (over.hasChunk(cx, cz)) over.getChunk(cx, cz).getBlockEntities().forEach((pos, b) => { be.push([pos.getX(), pos.getZ()]) })
  for (let k = 0; k < 60 && out.length < n; k++) {
    let a = Math.random() * Math.PI * 2, r = 16 + Math.random() * 34, x = Math.floor(H.x + Math.cos(a) * r), z = Math.floor(H.z + Math.sin(a) * r), ok = over.hasChunk(x >> 4, z >> 4)
    if (!ok) continue
    let y = over.getHeight(HMap.MOTION_BLOCKING, x, z) - 1, id = bcId(over, new BPos(x, y, z))
    if (!BC.natural.test(id) || BC.made.test(id)) continue
    for (let i = 0; i < be.length && ok; i++) if (Math.abs(be[i][0] - x) <= 6 && Math.abs(be[i][1] - z) <= 6) ok = false
    server.players.forEach(p => { if (Math.hypot(p.x - x, p.z - z) < 9) ok = false })
    if (ok) out.push([x, y, z])
  }
  return out
}
const bcSiren = server => server.runCommandSilent('execute as @a at @s run playsound ballistix:airraidsiren master @s ~ ~ ~ 1 1')
const bcLaunch = (server, over, c, now, all) => {
  let T = BC.types[c.t], H = bcHub(server, over), d = bsData(server), home = null
  if (c.ml.length) {                          // something of theirs is in the air
    let up = {}; all.forEach(m => { up[m.id] = m })
    if (!over.hasChunk(H.x >> 4, H.z >> 4)) { c.ml.forEach(id => { if (up[id]) BCX.M.removeMissile(BCX.W, up[id].u) }); c.ml = []; bcDirty = true; return }   // nobody home, no harm done
    let hit = 0, shot = 0, still = []
    c.ml.forEach(id => { if (up[id]) still.push(id); else if (bcLand[id]) { hit++; delete bcLand[id] } else shot++ })
    if (hit || shot) {
      c.ml = still; bcDirty = true
      if (shot) { bsSay(server, (shot > 1 ? shot + ' missiles' : 'Missile') + ' shot down. Somebody in the hills owes somebody else a lot of money.', 'green'); server.players.forEach(p => p.give(Item.of('bottledsun:works_token', 2 * shot))) }
      if (hit) bsSay(server, 'Impact. It hit the garden, mostly. A Fire Control Radar with a SAM or CIWS turret linked to it would have stopped that.', 'gold')
    }
    return
  }
  if (!BCX || !BC.fire[BSD.n] || now < c.nx) return
  if (d.getInt('sun') === 1) return   // an ending bought some peace. Same rule as the raids
  server.players.forEach(p => { if (p.level === over && !p.isSpectator() && !p.isCreative() && Math.hypot(p.x - H.x, p.z - H.z) < 160) home = p })
  if (!home || bsRaiders.length || d.getInt('sun') === 0 && d.getBoolean('siege')) { c.wn = 0; c.nx = now + 1200; return }
  let warn = (bfGet(server).up.mars ? 150 : 90) * 20
  if (!c.wn) {
    c.wn = now + warn; c.k = 1; c.kt = 1; bcDirty = true
    bsTitle(server, 'FUEL ALERT', 'The ' + T.name + ' to the ' + bcDir(c.x - H.x, c.z - H.z) + ' is fuelling up.', 'red'); bcSiren(server)
    bsSay(server, 'They launch in ' + warn / 20 + ' seconds. Power the defences, or flatten the site first: X ' + c.x + '  Z ' + c.z, 'red'); return
  }
  if (now < c.wn) { let left = Math.round((c.wn - now) / 20); if (left > 0 && left % 15 === 0) { bcSiren(server); bsSay(server, 'Launch in ' + left + '.', 'red') } return }
  c.wn = 0; c.nx = now + Math.round(BC.fire[BSD.n] * 1200 * (0.8 + Math.random() * 0.4)); bcDirty = true
  let n = T.fire === 3 ? 3 : c.st >= 8 ? 2 : 1, aim = bcTarget(server, over, n)
  if (!aim.length) { bsSay(server, 'They argued about the coordinates and went to bed.', 'gray'); c.nx = now + 12000; return }
  let fast = c.t === 'launch' ? 0.5 : 4
  aim.forEach((a, i) => {
    let sx = c.x + i * 3, sz = c.z, m = new BCX.V(new BCX.P(sx + 0.5, c.y + 14, sz + 0.5), new BCX.P(0, 1, 0), fast, BCX.F.SILO, sx + 0.5, sz + 0.5, new BPos(a[0], a[1], a[2]), 0, BCX.S.condensive, -999, false)
    BCX.M.addMissile(BCX.W, m); c.ml.push(String(m.getId()))
  })
  let dist = Math.hypot(c.x - H.x, c.z - H.z)
  bsTitle(server, 'INCOMING', aim.length > 1 ? aim.length + ' missiles from the ' + bcDir(c.x - H.x, c.z - H.z) : 'One missile from the ' + bcDir(c.x - H.x, c.z - H.z), 'dark_red'); bcSiren(server)
  bsSay(server, 'About ' + Math.round((dist + 700) / (fast > 1 ? 4 : 2.6) / 20) + ' seconds. Small warheads, bad aim. Get away from the lawn.', 'red')
}

// ------------------------------------------------------------------ once a second
const bcRound = (server, over) => {
  let S = bcGet(server), stage = bsData(server).getInt('stage'), t = server.tickCount, now = bcNow(over), quiet = bcQuiet(over)
  if (S.fall > 0) { S.fall = Math.max(0, S.fall - 1 / 120); if (t % 1200 < 20) bcDirty = true }
  if (stage < 2 || !server.players.size() || bcOff(over)) return
  if (S.hold.length) S.hold = S.hold.filter(h => { if (now < h[2]) return true; bcHold(server, h[0], h[1], false); bcDirty = true; return false })
  let ps = []; server.players.forEach(p => { if (p.level === over && !p.isSpectator()) ps.push(p) })
  let all = bcMissiles()
  // judge explosions once the dust settles
  if (bcHits.length) {
    let ripe = {}, keep = []
    bcHits.forEach(h => { if (t - h.t >= 50) { (ripe[h.c] = ripe[h.c] || []).push(h) } else keep.push(h) })
    bcHits = keep
    for (let k in ripe) { let c = bcFind(parseInt(k)); if (c) try { bcJudge(server, over, c, ripe[k]) } catch (e) { console.error('camps: judge: ' + e) } }
  }
  // someone new moves in
  if (t % 200 < 20 && ps.length) {
    let n = S.due.length; S.due = S.due.filter(x => now < x); if (S.due.length !== n) bcDirty = true
    if (S.list.length + S.due.length < Math.min(3, Math.max(1, stage - 1))) bcNew(server, over, null, null)
  }
  S.list.slice().forEach(c => {
    let T = BC.types[c.t], near = null, nd = 1e9, inbound = false
    if (!T) { S.list = S.list.filter(x => x !== c); return }
    ps.forEach(p => { let d = Math.hypot(p.x - c.x, p.z - c.z); if (d < nd) { nd = d; near = p } })
    all.forEach(m => { if (Math.hypot(m.tx - c.x, m.tz - c.z) < 90 && c.ml.indexOf(m.id) < 0) inbound = true })
    if (quiet && !c.kt) { c.k = 1; c.kt = 1; bcDirty = true }
    // a missile on its way opens the map there, so the crater is real when you go to look
    if (inbound) { if (!c.fl) { c.fx = c.x; c.fz = c.z; bcHold(server, c.fx, c.fz, true) } if (!c.fl || now - c.fl > 100) { c.fl = now; bcDirty = true } }
    else if (c.fl && now - c.fl > 500) { bcHold(server, c.fx, c.fz, false); c.fl = 0; bcDirty = true }
    if (c.b !== 2) { if ((nd < 240 || inbound) && !bcQ && !bcHits.length) bcStart(server, over, c, inbound) }
    else if (over.hasChunk(c.x >> 4, c.z >> 4)) {
      let busy = false; bcHits.forEach(h => { if (h.c === c.i) busy = true })
      if (!busy && bcId(over, bcHeart(c)) !== BC.heart) {
        if (bcShieldUp(over, c)) over.getBlock(bcHeart(c)).set(BC.heart)
        else if (T.st >= 9 && c.hp > c.mx * 0.25) { c.hp -= c.mx * 0.25; bcDirty = true; over.getBlock(bcHeart(c)).set(BC.heart) }   // the big ones do not fall to one lucky shell
        else { bcDown(server, over, c, c.lk && t - c.lt < 1200 ? c.lk : 'c', null); return }
      }
      if (near && nd < 90 && (!c.k || !c.kt)) { c.k = 1; c.kt = 1; bcDirty = true; bsSay(server, 'Found: ' + T.name + '. It falls to ' + T.beat + '.', 'gold') }
      if (!quiet && near && nd < T.R + 26 && Math.abs(near.y - c.y) < 40 && !near.isCreative() && c.g > 0 && now - c.gt > 700) bcGuards(server, over, c, near)
    }
    if (T.fire && !quiet) try { bcLaunch(server, over, c, now, all) } catch (e) { console.error('camps: launch: ' + e); c.nx = now + 12000; c.ml = [] }
  })
  // strongboxes wait until you come to collect
  S.wr = S.wr.filter(w => {
    let close = false; ps.forEach(p => { if (Math.hypot(p.x - w.x, p.z - w.z) < 100) close = true })
    if (!close || !over.hasChunk(w.x >> 4, w.z >> 4) || bcQ) return true
    let y = over.getHeight(HMap.MOTION_BLOCKING_NO_LEAVES, w.x, w.z), q = new BPos(w.x, y, w.z)
    over.getBlock(q).set('minecraft:barrel'); let be = over.getBlockEntity(q); if (be) bcLoot(w.st, true).forEach(l => bfPut(over, be, q, l[0], l[1]))
    over.getBlock(q.above()).set('minecraft:lantern')
    bsSay(server, 'Their strongbox is at ' + w.x + ', ' + y + ', ' + w.z + '. There is a lantern on it. Considerate.', 'gold'); bcDirty = true
    return false
  })
  if (bcDirty) bcSave(server)
}
ServerEvents.tick(ev => {
  let server = ev.server, t = server.tickCount
  if (!bcQ && t % 20 !== 13) return
  let over = server.getLevel('minecraft:overworld')
  if (bcQ) try { bcBuild(server, over) } catch (e) { console.error('camps: build: ' + e); bcQ = null }
  if (t % 20 === 13) try { bcRound(server, over) } catch (e) { console.error('camps: ' + e) }
})

// ------------------------------------------------------------------ finding them
const bcReveal = (server, p, type) => {
  let S = bcGet(server), c = null
  S.list.forEach(x => { if (!c && !x.k) c = x }); if (!c && type) S.list.forEach(x => { if (!c && !x.kt) c = x })
  if (!c) return null
  c.k = 1; if (type) c.kt = 1; bcSave(server)
  return c
}
ItemEvents.rightClicked('bottledsun:camp_intel', e => {
  if (!e.server || String(e.hand) !== 'MAIN_HAND') return
  let over = e.server.getLevel('minecraft:overworld'), c = bcOff(over) ? null : bcReveal(e.server, e.player, true)
  if (!c) { e.player.tell(Text.of(bcQuiet(over) ? 'A rota for a night shift that no longer exists. Nice handwriting.' : 'Nothing here you did not know. Keep it for the next lot.').gray()); return }
  e.item.shrink(1); e.player.tell(Text.of('A hand-drawn map, some gravy, and a camp.').gold()); bcLine(e.server, e.player, c)
})
// a powered search radar also hears their radio: one location every ten minutes
BlockEvents.rightClicked('ballistix:radar', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || !e.player) return
  let over = e.server.getLevel('minecraft:overworld'), S = bcGet(e.server), be = e.level.getBlockEntity(e.block.pos), on = false
  if (bcOff(over) || bsData(e.server).getInt('stage') < 2 || String(e.level.dimension) !== 'minecraft:overworld') return
  try { on = String(be.isRunning.getValue()) === 'true' } catch (x) { }
  if (!on || bcNow(over) < S.radio) return
  let c = bcReveal(e.server, e.player, false); if (!c) return
  S.radio = bcNow(over) + 12000; bcSave(e.server)
  e.player.tell(Text.of('The radar picks up chatter. Mostly about soup, but the bearing is good.').gold()); bcLine(e.server, e.player, c)
})
EntityEvents.death(e => {
  let m = e.entity
  if (!e.server || !m.persistentData || !m.persistentData.getBoolean('bsRaid') || Math.random() > 0.05) return
  m.block.popItem(Item.of('bottledsun:camp_intel'))
})
const bcLine = (server, p, c) => {
  let over = server.getLevel('minecraft:overworld'), H = bcHub(server, over), T = BC.types[c.t], w = Math.round(Math.hypot(c.x - H.x, c.z - H.z)), d = Math.round(Math.hypot(c.x - p.x, c.z - p.z)), here = p.level === over
  if (!c.k) { p.tell(Text.of('  Unknown camp, somewhere ' + bcDir(c.x - H.x, c.z - H.z) + ' of the Works. Intel, a powered radar or a walk will find it.').gray()); return }
  p.tell(Text.of('  ' + (c.kt ? T.name : 'Camp, type unknown') + '  ').yellow().append(Text.of('X ' + c.x + '   Z ' + c.z + '  ').white()).append(Text.of('[copy]').aqua().clickCopy(c.x + ' ' + c.z).hover(Text.of('Copy the coordinates'))))
  p.tell(Text.of('    ' + (here ? d + ' blocks ' + bcDir(c.x - p.x, c.z - p.z) + ' of you, ' : '') + w + ' from the Works (tier ' + (w <= 500 ? '1' : w <= 3000 ? '2' : '3') + ' platform reaches). Ground at about Y ' + c.y + '. ' + (c.hp < c.mx ? Math.max(1, Math.round(c.hp * 100 / c.mx)) + '% standing. ' : '')).gray())
  if (c.kt) p.tell(Text.of('    ' + (c.sh ? 'Shield up. ' : BC.types[c.t].sh ? 'Shield down. ' : '') + 'Weak to ' + T.beat + '.').gray())
}
ServerEvents.basicPublicCommand('camps', e => {
  let p = e.player; if (!p) return
  let over = e.server.getLevel('minecraft:overworld'), S = bcGet(e.server), quiet = bcQuiet(over), stage = bsData(e.server).getInt('stage')
  if (bcOff(over)) { p.tell(Text.of('No camps. Combat is off, so the night shift stayed home, and they say thank you.').green()); return }
  if (stage < 2) { p.tell(Text.of('Nobody out there cares about you yet. Make a Brass Core and that will change.').gray()); return }
  if (quiet) p.tell(Text.of('Combat is off: no camps, no attacks. The night shift took redundancy and left these condemned sites. The Council pays for each one you knock down.').green())
  p.tell(Text.of(S.list.length ? (quiet ? 'Condemned sites: ' : 'Raider camps: ') + S.list.length + '. Flattened so far: ' + S.kills + '.' : 'Nothing standing. Flattened so far: ' + S.kills + '.').gold())
  S.list.forEach(c => bcLine(e.server, p, c))
  if (S.due.length && S.list.length < 3) p.tell(Text.of('  Next arrival in about ' + Math.max(1, Math.round((Math.min.apply(null, S.due) - bcNow(over)) / 1200)) + ' minutes.').gray())
  if (!quiet) p.tell(Text.of('Attack build-up: ' + Math.round(bcRaidFactor(e.server) * 100) + '%. Attack size: ' + Math.round(bcCountFactor(e.server) * 100) + '%.').gray())
  S.wr.forEach(w => p.tell(Text.of('  Uncollected strongbox: X ' + w.x + '   Z ' + w.z).aqua()))
})
// for testing, operators only: /campdev <type>, /campdev fire, /campdev kill, /campdev clear
ServerEvents.basicCommand('campdev', e => {
  let p = e.player, a = String(e.input || '').trim(), over = e.server.getLevel('minecraft:overworld'), S = bcGet(e.server); if (!p || !p.hasPermissions(2)) return
  if (BC.types[a]) { let c = bcNew(e.server, over, a, { x: Math.floor(p.x) + 60, y: Math.floor(p.y) - 1, z: Math.floor(p.z) }); c.k = 1; c.kt = 1; bcSave(e.server); bcLine(e.server, p, c) }
  else if (a === 'fire') { S.list.forEach(c => { if (BC.types[c.t].fire) { c.nx = 0; c.wn = bcNow(over) + 100 } }); e.respond(Text.of('Launch sites fire in five seconds (Medium or harder, stay near the hub).')) }
  else if (a === 'kill' && S.list.length) bcDown(e.server, over, S.list[0], 'c', p)
  else if (a === 'clear') { S.list = []; S.due = []; S.wr = []; bcQ = null; bcSave(e.server); e.respond(Text.of('Camps cleared.')) }
  else e.respond(Text.of('Types: ' + Object.keys(BC.types).join(', ') + '. Or: fire, kill, clear.'))
})
