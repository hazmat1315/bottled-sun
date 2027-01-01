// Bottled Sun: the Long Dark (chapter 13). Eight dead suns, one for each revision that failed, and room for one more.
// Everything is saved as one JSON string under 'bsdark'. Suns burn on a 10 second clock and need no loaded chunks. Only the tricks near a player run faster than that.
const BK = {
  dim: 'bottledsun:long_dark', far: 118, floor: 96,
  // sun states: 0 dead, 1 dock fitted and eating, 2 full and waiting for a star, 3 lighting up, 4 burning, 5 the last shift (ninth only)
  mult: [0.5, 1, 1.25, 1.5], fe: [100, 250, 400, 600],   // million FE per unit
  heat: { 'bottledsun:cinder': 10, 'create:blaze_cake': 8, 'tfmg:coal_coke': 1 },
  words: ['', 'LEAVE', 'THE', 'LIGHT', 'ON', 'FOR', 'WHOEVER', 'COMES', 'NEXT'],
  suns: [null,
    { name: 'The Anchor', rev: 'Revision One', col: 'red', rgb: '1.0 0.42 0.18', alt: 2, r: 14, y: 108, u: 200, kind: 'metals', tune: 0.5,
      parts: [['mekanism:ingot_steel|tfmg:steel_ingot|sta:steel_ingot', 12, 'Steel'], ['create:brass_sheet', 10, 'Brass Sheets'], ['mekanism:ingot_osmium', 8, 'Osmium'], ['tfmg:nickel_ingot', 6, 'Nickel'], ['create:sturdy_sheet', 4, 'Sturdy Sheets']],
      rule: 'It pulls, once every heartbeat. Sneak to hold on. Anything it wants that you throw off the edge counts one and a half times.',
      log: ['REVISION ONE. They tried to burn iron.', 'Iron is where stars go to die. Nobody had told them.', 'It got heavier and heavier, and then it was only heavy.', 'Last entry: "Lads have gone home. I will just sit with it a while."'],
      gift: 'Five more hearts, and nothing knocks you over.' },
    { name: 'The Slick', rev: 'Revision Two', col: 'gold', rgb: '1.0 0.68 0.12', alt: 6, r: 15, y: 122, u: 130, kind: 'oil and plastic', tune: 0.6,
      parts: [['tfmg:plastic_sheet', 4, 'Plastic'], ['tfmg:rubber_sheet', 3, 'Rubber'], ['tfmg:synthetic_string', 4, 'Synthetic String'], ['mekanism:hdpe_sheet', 1, 'HDPE']],
      rule: 'It is greedy. Click the dock to feed it faster. Every bite adds pressure, and at 100 it burps. Open the vents to let it out.',
      log: ['REVISION TWO. A sun made of petrol.', 'It started first time. That was the problem.', 'They had one speed, and the speed was more.', 'Last entry: "Has anyone seen the off switch? Has anyone seen Brian?"'],
      gift: 'Fire and lava do not hurt you.' },
    { name: 'The Cold Furnace', rev: 'Revision Three', col: 'aqua', rgb: '0.62 0.92 1.0', alt: 5, r: 13, y: 94, u: 180, kind: 'chemistry', tune: 0.75,
      parts: [['sta:fluoride', 6, 'Fluoride'], ['mekanism:dust_sulfur|tfmg:sulfur_dust', 6, 'Sulfur Dust'], ['tfmg:copper_sulfate', 3, 'Copper Sulfate'], ['tfmg:thermite_powder', 3, 'Thermite'], ['tfmg:lithium_ingot', 4, 'Lithium']],
      rule: 'It is frozen solid. Send it Cinder, Blaze Cakes or Coal Coke to warm it up. It eats nothing when cold and three times as fast when hot.',
      log: ['REVISION THREE. All its heat went into the ground, and the ground kept it.', 'You have been down there. You have felt it. It was this one, still trying to get back.', 'They passed the last blanket along the line. It went to the newest starter.', 'Last entry: "Not cold really. Not if you keep talking."'],
      gift: 'You never go hungry and never freeze.' },
    { name: 'The Clerk', rev: 'Revision Four', col: 'green', rgb: '0.35 1.0 0.5', alt: 3, r: 14, y: 126, u: 160, kind: 'electronics', tune: 0.9,
      parts: [['tfmg:circuit_board', 1, 'Circuit Boards'], ['mekanism:elite_control_circuit', 1, 'Elite Circuits'], ['ae2:engineering_processor', 3, 'Engineering Processors'], ['create:precision_mechanism', 2, 'Precision Mechanisms'], ['create:electron_tube', 4, 'Electron Tubes']],
      rule: 'It thinks too much and crashes. Light all nine floor lamps to restart it: each lamp also flips its neighbours. Left alone, it restarts in five minutes.',
      log: ['REVISION FOUR. They let a computer run it.', 'It ran beautifully for a week. Then it asked what the light was for.', 'There was a meeting. There was a second meeting. It put itself out during the minutes.', 'Last entry, typed: "PLEASE SEND SOMEONE WHO KNOWS."'],
      gift: 'You break blocks twice as fast and reach further.' },
    { name: 'The Tide', rev: 'Revision Five', col: 'dark_aqua', rgb: '0.15 0.6 1.0', alt: 3, r: 15, y: 98, u: 120, kind: 'deep sea goods', tune: 1.05,
      parts: [['bottledsun:pressure_alloy', 1, 'Pressure Alloy'], ['bottledsun:abyssal_nodule', 4, 'Abyssal Nodules'], ['minecraft:dried_kelp_block', 4, 'Dried Kelp Blocks'], ['create:copper_sheet', 8, 'Copper Sheets']],
      rule: 'Down is up every other minute. After each turn, open the valve at the end you landed on and it eats four times as fast until the next one.',
      log: ['REVISION FIVE. The sea was meant to cool it.', 'The sea had its own plans. The sea is very big and does not do meetings.', 'They wrote the last page in grease pencil so that it would survive. It did.', 'Last entry: "Water at the second step. Tell Maureen the good scissors are in the blue tin."'],
      gift: 'You breathe water and move through it freely.' },
    { name: 'The Metronome', rev: 'Revision Six', col: 'yellow', rgb: '0.82 1.0 0.2', alt: 4, r: 12, y: 118, u: 160, kind: 'nuclear goods', tune: 1.2,
      parts: [['sta:fuel_pellet', 6, 'Fuel Pellets'], ['sta:zirconium_ingot', 10, 'Zirconium'], ['sta:steel_casing', 6, 'Steel Casings'], ['sta:nuclear_waste', 2, 'Nuclear Waste'], ['sta:yellowcake', 3, 'Yellowcake']],
      rule: 'Three ticks and a thump. Click the dock on the thump, or power it with redstone. Every hit in a row feeds more, up to five. The lamp blinks in time, and an observer can see it.',
      log: ['REVISION SIX. It pulsed. Once every eight seconds, for eleven years.', 'They set the canteen clock by it. They set everything by it.', 'One night it missed a beat. Everyone in the building woke up.', 'Last entry: "We are all just standing here. Listening."'],
      gift: 'You keep the time now. /stars dawn, noon, dusk, midnight or clear.' },
    { name: 'The Lonely One', rev: 'Revision Seven', col: 'light_purple', rgb: '0.72 0.4 1.0', alt: 8, r: 14, y: 102, u: 100, kind: 'space goods', tune: 1.35,
      parts: [['northstar:titanium_sheet', 6, 'Titanium Sheets'], ['northstar:martian_steel_ingot', 3, 'Martian Steel'], ['northstar:tungsten_ingot', 3, 'Tungsten'], ['northstar:circuit', 2, 'Space Circuits'], ['bottledsun:helium3', 0.5, 'Helium-3']],
      rule: 'It will not eat alone. It eats while other suns are eating, faster with more of them. Burning suns are half company each. You count too.',
      log: ['REVISION SEVEN. One person, one window, four hundred days.', 'The sun was fine. The radio was fine. There was just nobody on the other end by then.', 'It went out an hour after the crew left. Nothing was wrong with it.', 'Last entry: "If anyone hears this, you do not have to answer. It is just nice to think you might."'],
      gift: 'You can fly in the Long Dark, and /stars go takes you to any sun, or home.' },
    { name: 'The Almost', rev: 'Revision Eight', col: 'white', rgb: '1.0 0.72 0.95', alt: 9, r: 14, y: 112, u: 100, kind: 'antimatter', tune: 1.5,
      parts: [['mekanism:pellet_plutonium', 0.5, 'Plutonium Pellets'], ['mekanism:pellet_polonium', 0.5, 'Polonium Pellets'], ['mekanism:alloy_atomic', 3, 'Atomic Alloy'], ['mekanism:ingot_refined_obsidian', 2, 'Refined Obsidian'], ['mekanism:pellet_antimatter', 0.04, 'Antimatter Pellets']],
      rule: 'The last shift never quite left. At every quarter they come back.',
      log: ['REVISION EIGHT. Eleven seconds.', 'For eleven seconds it was the best thing anyone at Halden had ever done, and everyone there knew it.', 'There is a photograph. They are all looking at the light and not one of them is looking at the dials.', 'Last entry: "it was working"'],
      gift: 'Once in ten minutes, dying does not take.' },
    { name: 'Yours', rev: 'The Ninth', col: 'gold', rgb: '1.0 0.86 0.45', alt: 2, r: 13, y: 131, u: 120, kind: 'a bit of everything', tune: 1,
      parts: [['mekanism:ingot_steel|tfmg:steel_ingot|sta:steel_ingot', 6, 'Steel'], ['tfmg:plastic_sheet', 2, 'Plastic'], ['tfmg:thermite_powder', 1, 'Thermite'], ['ae2:engineering_processor', 2, 'Engineering Processors'], ['bottledsun:pressure_alloy', 0.5, 'Pressure Alloy'], ['sta:fuel_pellet', 2, 'Fuel Pellets'], ['northstar:titanium_sheet', 2, 'Titanium Sheets'], ['mekanism:alloy_atomic', 1, 'Atomic Alloy'], ['mekanism:pellet_antimatter', 0.0125, 'Antimatter Pellets']],
      rule: 'No tricks. It just wants a bit of everything you ever built.',
      log: ['NO REVISION NUMBER.', 'The page is blank, apart from a line at the bottom for a name.', 'There is a pen.'],
      gift: 'The Long Dark is not dark any more.' }
  ],
  hello: ['THE LONG DARK', 'Every revision lit something. When it went out, it went here.'],
  ranks: [[1, 'Lamplighter'], [3, 'Stoker'], [5, 'Chief Stoker'], [10, 'Foreman of the Sky'], [15, 'Night Manager, Days'], [20, 'Astronomer Royal (disputed)'], [30, 'Weather'], [40, 'A Known Hazard to Moths'], [50, 'Halden']],
  credits: [
    ['gold', 'Nine suns. The first eight were lit by people who did not get to see this.'],
    ['gray', 'Revision One, who sat with it a while.'], ['gray', 'Revision Two, and Brian, who was found, and was fine.'], ['gray', 'Revision Three, who kept talking.'],
    ['gray', 'Revision Four, who asked a good question.'], ['gray', 'Revision Five. Maureen got the scissors.'], ['gray', 'Revision Six, still listening.'],
    ['gray', 'Revision Seven. We heard you.'], ['gray', 'Revision Eight. It was working.'],
    ['yellow', 'Turn the keepsakes over and read the backs in order.'], ['gold', 'LEAVE THE LIGHT ON FOR WHOEVER COMES NEXT.'],
    ['gray', 'Produced by a loaf, a pickaxe and one very stubborn person.'], ['gray', 'Smog by you. Lighting also by you.'], ['gray', 'No sheep were harmed. Several were startled.'],
    ['white', 'That is the end. There is no Revision Eleven. There does not need to be.'],
    ['gold', 'The page with no number had a line at the bottom for a name.'], ['name', ''],
    ['aqua', 'The ninth dock still takes orders, for as long as you like: /stars. Or go home. The kettle is on.']
  ],
  calm: ['Something drifts out of the dark and bumps against the island. It is a lunchbox. Somebody packed it with care.']
}
let bkRec = null, bkJobs = [], bkNear = [], bkLast = {}, bkRide = {}, bkCool = {}, bkMobs = [], bkMobEnd = null, bkMobAge = 0, bkSim = null, bkTideOn = {}, bkSig = false, bkMiss = [], bkSt = {}
const bkRun = 'r' + Math.floor(Math.random() * 1e9)
const bkGet = server => {
  if (bkRec) return bkRec
  try { bkRec = JSON.parse(String(server.persistentData.getString('bsdark') || '{}')) } catch (x) { console.error('Long Dark record: ' + x); bkRec = {} }
  let def = { hub: 0, fe: 0, links: [], gates: [], end: 0, cr: 0, en: null, best: 0, fin: null, t0: 0, s: [] }
  for (let k in def) if (bkRec[k] === undefined) bkRec[k] = def[k]
  for (let n = 1; n <= 9; n++) if (!bkRec.s[n]) bkRec.s[n] = { st: 0, u: 0, b: [], laid: 0 }
  return bkRec
}
const bkSave = server => { if (bkRec) server.persistentData.putString('bsdark', JSON.stringify(bkRec)) }
const bkLevel = server => server.getLevel(BK.dim)
const bkCmd = (server, s) => server.runCommandSilent('execute in ' + BK.dim + ' run ' + s)
const bkNow = server => Number(server.getLevel('minecraft:overworld').getLevelData().getGameTime())
const bkIn = p => String(p.level.dimension) === BK.dim
const bkCalm = server => BSD.combat === false || bsPeace(server.getLevel('minecraft:overworld'))
const bkLitCount = S => { let c = 0; for (let n = 1; n <= 8; n++) if (S.s[n].st === 4) c++; return c }
const bkSound = (server, id, x, y, z, vol, pitch) => bkCmd(server, 'playsound minecraft:' + id + ' master @a ' + x + ' ' + y + ' ' + z + ' ' + vol + ' ' + pitch)
const bkDust = (server, rgb, size, x, y, z, spread, n) => bkCmd(server, 'particle dust{color:[' + rgb.split(' ').join(',') + '],scale:' + size + '} ' + x + ' ' + y + ' ' + z + ' ' + spread + ' ' + spread + ' ' + spread + ' 0 ' + n + ' force')
const bkTimes = (n, f) => { for (let i = 0; i < n; i++) f(i) }

// a click on a working part: main hand only, and it never also places the block you are holding
const bkClick = (id, f) => BlockEvents.rightClicked('bottledsun:' + id, e => { if (String(e.hand) !== 'MAIN_HAND' || !e.server || !e.player) return; f(e); e.cancel() })

// ------------------------------------------------------------------ geometry. Plain numbers only, so it can be drawn and tested outside the game
const BKG = {
  dir: n => { let a = (n - 1) * Math.PI / 4; return [Math.cos(a), Math.sin(a)] },
  sun: n => { if (n === 9) return [0, BK.suns[9].y, 0]; let d = BKG.dir(n); return [Math.round(d[0] * BK.far), BK.suns[n].y, Math.round(d[1] * BK.far)] },
  isle: n => { if (n === 0 || n === 9) return [0, BK.floor, 0]; let d = BKG.dir(n), k = BK.far - BK.suns[n].r - 13; return [Math.round(d[0] * k), BK.suns[n].y - 7, Math.round(d[1] * k)] },
  // a point on an island: a = towards the sun, b = sideways, h = above the floor block
  at: (n, a, b, h) => { let i = BKG.isle(n), d = n === 0 || n === 9 ? [1, 0] : BKG.dir(n); return [Math.round(i[0] + d[0] * a - d[1] * b), i[1] + h, Math.round(i[2] + d[1] * a + d[0] * b)] },
  bed: n => n === 9 || n === 0 ? [0, BK.floor + 1, 0] : BKG.at(n, 3, 0, 1),
  hash: (x, y, z) => { let s = Math.sin(x * 12.9898 + y * 78.233 + z * 37.719) * 43758.5453; return s - Math.floor(s) },
  wave: (x, y, z, s) => Math.sin(x * 0.41 + s * 1.7 + Math.sin(z * 0.23 + s)) + Math.sin(y * 0.37 + s * 2.3 + Math.sin(x * 0.19)) + Math.sin(z * 0.43 + s * 3.1 + Math.sin(y * 0.21)),
  pad: [3, 3, 9, 7, 4, 4, 10, 9, 7, 4],
  live: (n, x, y, z) => {
    let R = BK.suns[n].r, d = Math.sqrt(x * x + y * y + z * z)
    if (n === 7) { let rr = Math.sqrt(x * x + z * z); if (Math.abs(y - 0.35 * x) < 0.8 && rr > R + 3.5 && rr < R + 8 && BKG.hash(x, y, z) > 0.4) return BKG.hash(z, x, y) > 0.7 ? 'sun_7' : 'corona_7' }
    if (n === 6) { let q = Math.abs(y) - R; if (q > 0 && q < 10 && x * x + z * z < Math.pow(2.6 - q / 5, 2)) return q > 6 ? 'corona_6' : 'sun_6' }
    if (d > R + 2.7 || d <= R - 1.6) return null
    let w = BKG.wave(x * 1.3, y * 1.3, z * 1.3, n)
    if (d <= R + 0.4) return Math.abs(w) < 0.3 ? 'sun_' + BK.suns[n].alt : w > 2.1 ? 'sun_9' : 'sun_' + n
    return w > 1.1 + (d - R) * 0.3 && BKG.hash(x, y, z) > 0.25 ? 'corona_' + n : null
  },
  dead: (n, x, y, z) => {
    let R = BK.suns[n].r, c = 'crust_' + n, d = Math.sqrt(x * x + y * y + z * z), w
    if (n === 1 && d > R + 0.4 && (Math.abs(y) < 1.5 && d < R + 2.3 || Math.abs(z) < 1 && d < R + 1.4)) return 'dark_pylon'
    if (n === 2 && y < 0) { let q = R * R - x * x - z * z; if (q > 14 && BKG.hash(x, 7, z) > 0.82) { let e = -Math.sqrt(q); if (y < e && y > e - 1 - 8 * BKG.hash(z, 3, x)) return c } }
    if (n === 3 && d > R + 0.4) { let k = R / d, q = BKG.wave(Math.round(x * k) * 2.3, Math.round(y * k) * 2.3, Math.round(z * k) * 2.3, 3); return q > 1.75 && d < R + (q - 1.7) * 7 ? 'minecraft:packed_ice' : null }
    if (n === 4) d = 0.5 * d + 0.62 * Math.max(Math.abs(x), Math.abs(y), Math.abs(z))
    if (n === 5) { if (Math.abs(y) < 2) return x * x + y * y + z * z < 14 ? 'dead_ember' : null; y = y > 0 ? y - 2 : y + 2; d = Math.sqrt(x * x + y * y + z * z); if (y === 0 && d < R) return d < 5 ? 'dead_ember' : c }
    if (n === 6) { let q = Math.abs(y) - R; if (q > 0 && q < 10 && x * x + z * z < Math.pow(3.2 - q / 4, 2)) return BKG.hash(x, y, z) > 0.8 ? 'dead_ember' : 'dark_pylon' }
    if (n === 7) { let rr = Math.sqrt(x * x + z * z); if (Math.abs(y - 0.35 * x) < 0.8 && rr > R + 3.5 && rr < R + 8 && BKG.hash(x, y, z) > 0.4) return BKG.hash(z, x, y) > 0.6 ? c : 'dark_stone' }
    if (n === 8) {
      let u = BKG.dir(8), q = -(x * u[0] + z * u[1])
      if (d < 3.6) return d > 2.4 ? 'bottledsun:crater_glass' : 'dead_ember'
      if (q > R * 0.2 && y > -R * 0.35) return d > R + 1.5 && d < R + 5.5 && BKG.wave(x * 1.9, y * 1.9, z * 1.9, 8) > 1.55 ? c : null
    }
    if (n === 9) return null
    if (d > R + 0.4 || d <= R - 1.6) return null
    w = BKG.wave(x, y, z, n)
    if (n === 4) return (x % 4 === 0 ? 1 : 0) + (y % 4 === 0 ? 1 : 0) + (z % 4 === 0 ? 1 : 0) >= 2 ? 'dead_ember' : c
    if (n !== 7 && w > 2.15 && d > R - 0.6) return null   // craters
    return Math.abs(w) < 0.13 ? 'dead_ember' : c
  },
  slice: (n, f, k) => { let P = BK.suns[n].r + BKG.pad[n], x = k - P, o = []; if (x > P) return null; for (let y = -P; y <= P; y++) for (let z = -P; z <= P; z++) { if (x * x + y * y + z * z > P * P * 1.35) continue; let id = f(n, x, y, z); if (id) o.push([x, y, z, id]) } return o },
  ring: (x, y, z, alongX) => { let o = []; for (let a = -4; a <= 4; a++) for (let h = 0; h <= 8; h++) { if (!a && !h) continue; let d = Math.hypot(a, h - 4); if (d < 4.5) o.push([x + (alongX ? a : 0), y + h, z + (alongX ? 0 : a), d >= 3.5 ? 'gate_ring' : 'gate_veil']) } return o },
  // an island as a list of blocks. 0 is the arrival island
  land: n => {
    let M = {}, I = BKG.isle(n), Y = I[1], R = n ? 10 : 14, dep = n ? 9 : 12
    let put = (q, id) => { M[q[0] + ',' + q[1] + ',' + q[2]] = [q[0], q[1], q[2], id] }, at = (a, b, h) => BKG.at(n, a, b, h)
    let slab = (y0, sgn, r0, dp) => { for (let k = 0; k < dp; k++) for (let x = -r0 - 1; x <= r0 + 1; x++) for (let z = -r0 - 1; z <= r0 + 1; z++) {
      let d = Math.hypot(x, z), r = r0 * (1 - Math.pow(k / dp, 1.6)) + 0.45 * BKG.wave(x * 1.7, k, z * 1.7, n + 2) * (k ? 1 : 0.4)
      if (d <= r) put([I[0] + x, y0 + k * sgn, I[2] + z], k === 0 ? (Math.abs(d - r0 * 0.55) < 0.6 || (x === 0 || z === 0) && d < r0 * 0.5 ? 'dark_tile' : 'dark_stone') : n && BKG.hash(x, k, z) > 0.75 ? 'crust_' + n : BKG.hash(z, k, x) > 0.96 ? 'dead_ember' : 'dark_stone')
    } }
    slab(Y, -1, R, dep)
    if (n === 0) {
      for (let i = 1; i <= 8; i++) {
        let d = BKG.dir(i); put([Math.round(d[0] * 11), Y, Math.round(d[1] * 11)], 'sling_pad')
        let a = (i - 0.5) * Math.PI / 4, x = Math.round(Math.cos(a) * 12), z = Math.round(Math.sin(a) * 12), h = 2 + Math.floor(BKG.hash(i, 1, 2) * 4)
        for (let k = 1; k <= h; k++) put([x, Y + k, z], 'dark_pylon'); put([x, Y + h + 1, z], 'pylon_light')
      }
      BKG.ring(0, Y + 1, -7, true).forEach(b => put(b, b[3])); put([0, Y + 1, -7], 'star_gate')
      put([4, Y + 1, 3], 'dark_pylon'); put([4, Y + 2, 3], 'old_log')
      return Object.keys(M).map(k => M[k])
    }
    ;[[5, 7], [5, -7], [-5, 7], [-5, -7]].forEach((p, i) => { let h = 2 + Math.floor(BKG.hash(n, i, 5) * 6); for (let k = 1; k <= h; k++) put(at(p[0] - (k > 4 ? 1 : 0), p[1], k), 'dark_pylon'); if (h > 3 || i === 2) put(at(p[0] - (h > 3 ? 1 : 0), p[1], h + 1), 'pylon_light') })
    let B = BKG.bed(n); for (let x = -1; x <= 1; x++) for (let z = -1; z <= 1; z++) { put([B[0] + x, B[1] - 1, B[2] + z], 'dark_tile'); put([B[0] + x, B[1], B[2] + z], 'minecraft:barrel') }
    put([B[0], B[1] + 1, B[2]], 'dead_dock')
    put(at(-1, 5, 1), 'dark_pylon'); put(at(-1, 5, 2), 'old_log'); put(at(-1, -5, 1), 'minecraft:barrel'); put(at(-8, 0, 0), 'sling_pad')
    BKG.gear(n).forEach(g => { if (g[4]) put([g[0], g[1] - 1, g[2]], 'dark_pylon'); put(g, g[3]) })
    if (n === 5) { slab(Y + 15, 1, 9, 6); let v = BKG.gear(5)[1]; put(v, v[3]) }
    return Object.keys(M).map(k => M[k])
  },
  // the working parts, in a fixed order: [x, y, z, block, on a post]
  gear: n => {
    let o = [], p = (a, b, h, id, post) => { let q = BKG.at(n, a, b, h); o.push([q[0], q[1], q[2], id, post]) }
    if (n === 2) { p(4, 5, 2, 'vent_valve', true); p(4, -5, 2, 'vent_valve', true); p(-4, 0, 2, 'vent_valve', true) }
    if (n === 4) { let c = BKG.at(4, -4, 0, 0); for (let z = -1; z <= 1; z++) for (let x = -1; x <= 1; x++) o.push([c[0] + x, c[1], c[2] + z, 'logic_lamp', false]) }
    if (n === 5) { p(-4, 0, 2, 'tide_valve', true); p(-2, -3, 14, 'tide_valve', false) }
    if (n === 6) p(-4, 0, 2, 'pulse_lamp', true)
    if (n === 8) [[-3, 2], [-3, -2], [-6, 2], [-6, -2]].forEach((q, i) => p(q[0], q[1], 0, 'echo_pad_' + (i + 1), false))
    return o
  },
  which: (x, z) => { let b = 0, bd = 24 * 24; for (let n = 1; n <= 8; n++) { let i = BKG.isle(n), d = (x - i[0]) * (x - i[0]) + (z - i[2]) * (z - i[2]); if (d < bd) { bd = d; b = n } } return b }
}
const bkId = id => id.indexOf(':') < 0 ? 'bottledsun:' + id : id
const bkState = id => bkSt[id] || (bkSt[id] = Block.getBlock(bkId(id)).defaultBlockState())
const bkSet = (level, x, y, z, id, loud) => level.setBlock(new BPos(x, y, z), bkState(id), loud ? 3 : 18)
const bkIs = (level, x, y, z) => String(BIR.BLOCK.getKey(level.getBlockState(new BPos(x, y, z)).getBlock()))

// ------------------------------------------------------------------ building work: a queue, a few blocks a tick
const bkForce = (server, n, on) => { let c = BKG.sun(n), r = 30; bkCmd(server, 'forceload ' + (on ? 'add ' : 'remove ') + (c[0] - r) + ' ' + (c[2] - r) + ' ' + (c[0] + r) + ' ' + (c[2] + r)) }
const bkWork = server => {
  let j = bkJobs[0]; if (!j) return
  let level = bkLevel(server); if (!level) { bkJobs = []; return }
  if (!j.on) { j.on = true; j.i = 0; j.k = 0; j.buf = []; j.wait = 0; bkForce(server, j.n, true); if (j.begin) j.begin() }
  if (j.sort) {   // read the whole shape first, a slice a tick, then lay it in order
    if (!j.all) j.all = []
    let s = j.gen(j.k++)
    if (s) { s.forEach(b => { let i = Math.max(0, Math.floor(b[4] * 2) + 120); (j.all[i] || (j.all[i] = [])).push(b) }); return }
    for (let i = 0; i < j.all.length; i++) if (j.all[i]) j.all[i].forEach(b => j.buf.push(b))
    j.all = null; j.sort = false; j.gen = () => null; j.per = Math.max(3, Math.ceil(j.buf.length / j.ticks)); return
  }
  let left = j.per
  while (left > 0) {
    if (j.i >= j.buf.length) { let s = j.gen(j.k++); if (!s) { bkJobs.shift(); bkForce(server, j.n, false); try { j.done() } catch (x) { console.error('Long Dark job: ' + x) } return } j.buf = s; j.i = 0; left -= 10; continue }
    let b = j.buf[j.i], x = b[0] + j.o[0], y = b[1] + j.o[1], z = b[2] + j.o[2]
    if (!level.hasChunk(x >> 4, z >> 4)) { if (++j.wait > 1200) { console.warn('Long Dark: chunk never loaded at ' + x + ' ' + z); bkJobs.shift(); bkForce(server, j.n, false); if (j.fail) j.fail() } return }
    j.wait = 0; bkSet(level, x, y, z, b[3]); j.i++; left--
  }
  if (j.step && server.tickCount % 20 === 0) j.step(j.i / Math.max(1, j.buf.length))
}
const bkHub = server => {   // the arrival island has to be there before anyone is, so it goes down in one go
  let S = bkGet(server), level = bkLevel(server); if (S.hub || !level) return
  for (let cx = -1; cx <= 0; cx++) for (let cz = -1; cz <= 0; cz++) level.getChunk(cx, cz)
  BKG.land(0).forEach(b => bkSet(level, b[0], b[1], b[2], b[3])); S.hub = 1; bkSave(server)
}
const bkQueue = (server, n) => {   // one dead sun and its island
  let S = bkGet(server); if (S.s[n].laid || bkJobs.some(j => j.n === n)) return
  bkJobs.push({ n: n, per: 90, o: BKG.sun(n), gen: k => { if (k === 0) { let c = BKG.sun(n); return BKG.land(n).map(b => [b[0] - c[0], b[1] - c[1], b[2] - c[2], b[3]]) } return BKG.slice(n, BKG.dead, k - 1) },
    done: () => { S.s[n].laid = 1; bkLocker(server, n); bkDock(server, n); if (n === 4) bkLamps(server); bkSave(server) } })
}
const bkLocker = (server, n) => {
  let level = bkLevel(server), q = BKG.at(n, -1, -5, 1), pos = new BPos(q[0], q[1], q[2]), box = level.getBlockEntity(pos); if (!box || !box.getContainerSize) return
  bfPut(level, box, pos, 'bottledsun:works_token', 6 + n); bfPut(level, box, pos, n % 2 ? 'bottledsun:sealed_patent' : 'bottledsun:sunshard', 1); if (n === 3) bfPut(level, box, pos, 'bottledsun:cinder', 8)
}
const bkDock = (server, n) => {   // puts the right dock back, whatever happened to it
  let S = bkGet(server), level = bkLevel(server), B = BKG.bed(n), s = S.s[n]
  if (level && level.hasChunk(B[0] >> 4, B[2] >> 4)) bkSet(level, B[0], B[1] + 1, B[2], s.st === 0 ? 'dead_dock' : 'ignition_dock', true)
}

// ------------------------------------------------------------------ travel
const bkSend = (server, p, dim, x, y, z, yaw) => { bkCool[p.username] = server.tickCount + 60; p.stopRiding(); server.runCommandSilent('execute in ' + dim + ' run tp ' + p.username + ' ' + x + ' ' + y + ' ' + z + ' ' + (yaw || 0) + ' 0'); p.potionEffects.add('minecraft:slow_falling', 60, 0, true, false); server.runCommandSilent('execute at ' + p.username + ' run playsound minecraft:block.portal.travel master ' + p.username + ' ~ ~ ~ 0.25 1.4') }
const bkIsleTp = (server, p, n) => { let q = n ? BKG.at(n, -6, 0, 1) : [0, BK.floor + 1, -4]; bkSend(server, p, BK.dim, q[0] + 0.5, q[1] + 0.1, q[2] + 0.5, n ? (n - 1) * 45 - 90 : 0) }
const bkEnter = (server, p, n, g) => {
  let level = bkLevel(server); if (!level) { p.tell(Text.of('The gate opens on a wall. (The Long Dark dimension is missing: this world needs a restart.)').red()); return }
  let S = bkGet(server); bkHub(server)
  if (!bkIn(p)) {   // remember the way back: in front of the gate, on the side you came from
    let q = g ? [g.x + 0.5 + (g.ax ? 0 : p.x < g.x + 0.5 ? -2.5 : 2.5), g.y, g.z + 0.5 + (g.ax ? p.z < g.z + 0.5 ? -2.5 : 2.5 : 0)] : [p.x, Math.floor(p.y), p.z]
    p.persistentData.putString('bkHome', String(p.level.dimension) + '|' + q[0].toFixed(1) + '|' + q[1] + '|' + q[2].toFixed(1))
  }
  bkIsleTp(server, p, n || 0); bkLast[p.username] = n || 0
  bkTimes(8, i => { if (!S.s[i + 1].laid) bkQueue(server, i + 1) })
  if (!p.persistentData.getBoolean('bkMet')) {
    p.persistentData.putBoolean('bkMet', true)
    if (!S.t0) S.t0 = bkNow(server)
    server.scheduleInTicks(40, () => {
      bsTitleTo(p, BK.hello[0], BK.hello[1], 'light_purple')
      ;['Give your eyes a moment. Eight dead suns are hanging out there.', 'Right-click a Sling Pad at the edge to be thrown at one. It is safer than it sounds.', 'If you fall off, you come back here. /stars shows how far you have got.'].forEach(s => p.tell(Text.of(s).lightPurple()))
    })
  }
}
const bkHome = (server, p) => {
  let h = String(p.persistentData.getString('bkHome') || '').split('|')
  if (h.length === 4 && server.getLevel(h[0])) { bkSend(server, p, h[0], h[1], h[2], h[3], 180); return }
  let g = bkGet(server).gates[0]; if (g) { bkSend(server, p, g.d, g.x + 0.5 + (g.ax ? 0 : 2), g.y, g.z + 0.5 + (g.ax ? 2 : 0), 0); return }
  let s = server.getLevel('minecraft:overworld').getSharedSpawnPos(); bkSend(server, p, 'minecraft:overworld', s.getX() + 0.5, s.getY() + 1, s.getZ() + 0.5, 0)
}
const bkThrough = (server, p, g) => { if ((bkCool[p.username] || 0) > server.tickCount) return; if (!bkIn(p) && bsData(server).getInt('stage') < 12) { p.setStatusMessage(Text.of('It needs a full swarm to hold it open.').lightPurple()); return } if (bkIn(p)) bkHome(server, p); else bkEnter(server, p, 0, g) }
BlockEvents.placed('bottledsun:star_gate', e => {
  if (!e.server) return
  if (String(e.level.dimension) === BK.dim) { if (e.player) e.player.tell(Text.of('One gate at each end is enough. This one is just furniture.').gray()); return }
  let S = bkGet(e.server), b = e.block, f = e.player ? String(e.player.facing) : 'north', ax = f !== 'east' && f !== 'west', bad = 0
  let list = BKG.ring(b.x, b.y, b.z, ax)
  list.forEach(q => { let st = e.level.getBlockState(new BPos(q[0], q[1], q[2])); if (!st.isAir() && !st.canBeReplaced()) bad++ })
  if (bad) { if (e.player) e.player.tell(Text.of('No room: ' + bad + ' blocks are in the way. The ring is 9 wide and 9 tall. Clear it, then break and place the gate again.').red()); return }
  S.gates.push({ d: String(e.level.dimension), x: b.x, y: b.y, z: b.z, ax: ax }); bkSave(e.server); bkHub(e.server)
  let level = e.level, server = e.server
  list.sort((p, q) => p[1] - q[1]).forEach((q, i) => server.scheduleInTicks(5 + i + (q[3] === 'gate_veil' ? 40 : 0), () => { let st = level.getBlockState(new BPos(q[0], q[1], q[2])); if ((st.isAir() || st.canBeReplaced()) && S.gates.some(g => g.x === b.x && g.y === b.y && g.z === b.z)) bkSet(level, q[0], q[1], q[2], q[3], true) }))
  server.runCommandSilent('playsound minecraft:block.end_portal.spawn master @a ' + b.x + ' ' + b.y + ' ' + b.z + ' 0.6 0.7')
  bsSay(server, bsData(server).getInt('stage') < 12 ? 'The ring is up. It opens when the swarm is full.' : 'The swarm leans on a point in the air until it gives way. Walk through when you are ready.', 'light_purple')
})
BlockEvents.broken('bottledsun:star_gate', e => {
  if (!e.server) return
  let b = e.block, here = String(e.level.dimension)
  if (here === BK.dim && b.x === 0 && b.z === -7 && !(e.player && e.player.isCreative())) { if (e.player) e.player.setStatusMessage(Text.of('That is the way home. Leave it.').gold()); e.cancel() }
  let S = bkGet(e.server), g = null; S.gates.forEach(q => { if (q.d === here && q.x === b.x && q.y === b.y && q.z === b.z) g = q }); if (!g) return
  S.gates = S.gates.filter(q => q !== g); bkSave(e.server)
  BKG.ring(g.x, g.y, g.z, g.ax).forEach(q => { if (/^bottledsun:gate_(ring|veil)$/.test(bkIs(e.level, q[0], q[1], q[2]))) bkSet(e.level, q[0], q[1], q[2], 'minecraft:air', true) })
})
BlockEvents.rightClicked('bottledsun:star_gate', e => { if (String(e.hand) === 'MAIN_HAND' && e.server) { let b = e.block, g = bkGet(e.server).gates.filter(q => q.x === b.x && q.y === b.y && q.z === b.z)[0]; if (g || bkIn(e.player)) bkThrough(e.server, e.player, g); else e.player.tell(Text.of('The ring never formed. Break the gate and place it with room for 9 by 9.').red()) } })
let bkWas = {}   // which side of a gate everybody was on at the last look. Five ticks is far enough to run right through
const bkGates = server => {
  let S = bkGet(server), list = S.gates.concat([{ d: BK.dim, x: 0, y: BK.floor + 1, z: -7, ax: true }])
  server.players.forEach(p => {
    if (p.isSpectator() || (bkCool[p.username] || 0) > server.tickCount) { delete bkWas[p.username]; return }
    let d = String(p.level.dimension), was = bkWas[p.username] || {}, now = bkWas[p.username] = {}
    list.forEach((g, i) => {
      if (g.d !== d) return
      let a = (g.ax ? p.x - g.x : p.z - g.z) - 0.5, q = (g.ax ? p.z - g.z : p.x - g.x) - 0.5
      if (Math.abs(q) > 6) return
      now[i] = q
      if ((Math.abs(q) < 0.55 || was[i] !== undefined && was[i] * q < 0) && Math.hypot(a, p.y + 1 - g.y - 4) < 3.8) bkThrough(server, p, g)
    })
  })
}
// the sling: a steered throw from pad to pad
bkClick('sling_pad', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || !bkIn(e.player)) return
  let b = e.block, n = BKG.which(b.x, b.z), S = bkGet(e.server), to = 0
  if (!n) { let bd = 1e9; for (let i = 1; i <= 8; i++) { let d = BKG.dir(i), q = Math.hypot(b.x - d[0] * 11, b.z - d[1] * 11); if (q < bd) { bd = q; to = i } } if (!S.s[to].laid) { e.player.setStatusMessage(Text.of('There is nothing there to land on yet. Give it a few seconds.').gray()); return } }
  let q = to ? BKG.at(to, -6, 0, 1) : [Math.round(BKG.dir(n)[0] * 9), BK.floor + 1, Math.round(BKG.dir(n)[1] * 9)], p = e.player
  p.stopRiding(); bkRide[p.username] = { p: p, a: [p.x, p.y + 0.5, p.z], b: [q[0] + 0.5, q[1] + 0.3, q[2] + 0.5], to: to, t: 0 }
  bkSound(e.server, 'item.trident.riptide_3', b.x, b.y, b.z, 1.5, 0.8)
  p.setStatusMessage(Text.of(to ? BK.suns[to].name + '. Keep your arms in.' : 'Back to the middle.').lightPurple())
})
const bkSling = server => {
  for (let k in bkRide) {
    let r = bkRide[k], p = r.p, len = Math.hypot(r.b[0] - r.a[0], r.b[1] - r.a[1], r.b[2] - r.a[2]), left = Math.hypot(r.b[0] - p.x, r.b[1] - p.y, r.b[2] - p.z); r.t++
    if (!p.isAlive() || p.hasDisconnected() || !bkIn(p)) { delete bkRide[k]; continue }
    p.resetFallDistance()
    if (left < 2.2 || r.t > 240) { if (left >= 2.2) bkIsleTp(server, p, r.to); p.setDeltaMovement(0, 0, 0); p.hurtMarked = true; p.potionEffects.add('minecraft:slow_falling', 60, 0, true, false); bkLast[p.username] = r.to; delete bkRide[k]; continue }
    // aim a little way ahead of the nearest point on a tall arc
    let done = Math.max(0, Math.min(1, 1 - Math.hypot(r.b[0] - p.x, r.b[2] - p.z) / Math.max(1, Math.hypot(r.b[0] - r.a[0], r.b[2] - r.a[2])))), s = Math.min(1, done + 7 / len), up = 14 * Math.sin(Math.PI * s)
    let ax = r.a[0] + (r.b[0] - r.a[0]) * s - p.x, ay = r.a[1] + (r.b[1] - r.a[1]) * s + up - p.y, az = r.a[2] + (r.b[2] - r.a[2]) * s - p.z, l = Math.max(0.01, Math.hypot(ax, ay, az)), v = Math.min(1.5, 0.25 + r.t * 0.06, 0.25 + left * 0.09)
    p.setDeltaMovement(ax / l * v, ay / l * v, az / l * v); p.hurtMarked = true
    if (r.t % 3 === 0) bkCmd(server, 'particle minecraft:end_rod ' + p.x + ' ' + p.y + ' ' + p.z + ' 0.2 0.2 0.2 0.01 2 force')
  }
}
const bkFall = server => server.players.forEach(p => {
  if (!bkIn(p) || p.isSpectator() || bkRide[p.username]) return
  let d = Math.hypot(p.x, p.z)
  if (p.y > 8 && p.y < 235 && d < 230) { if (p.onGround()) { let n = BKG.which(p.x, p.z), I = BKG.isle(n); if (Math.hypot(p.x - I[0], p.z - I[2]) < 15) bkLast[p.username] = n } return }
  let n = bkLast[p.username] || 0; if (!bkGet(server).s[Math.max(1, n)].laid) n = 0
  p.setDeltaMovement(0, 0, 0); p.resetFallDistance(); bkHub(server); bkIsleTp(server, p, n)
  if (BSD.n >= 3 && !p.isCreative()) {
    if (p.inventory.count('bottledsun:works_token') > 0) { bfPay(p, 'bottledsun:works_token', 1); p.tell(Text.of('The dark hands you back and keeps one Works Token for the bother.').gray()) }
    else { p.setHealth(Math.max(2, p.getHealth() - 6)); p.tell(Text.of('The dark hands you back, not gently. (It takes a Works Token instead, if you carry one.)').gray()) }
  } else p.setStatusMessage(Text.of('The dark hands you back.').gray())
})

// ------------------------------------------------------------------ orders
const bkU = n => Math.max(8, Math.round(BK.suns[n].u * BK.mult[BSD.n]))
const bkSum = (q, u) => Math.floor(q * u + 0.000001)
const bkNeed = (q, u) => bkSum(q, u + 1) - bkSum(q, u)
const bkWant = (s, n, i) => Math.max(0, bkSum(BK.suns[n].parts[i][1], bkU(n)) - bkSum(BK.suns[n].parts[i][1], s.u) - (s.b[i] || 0))
const bkPct = (s, n) => Math.floor(s.u * 100 / bkU(n))
const bkShut = (s, n) => n === 2 && s.shut > 0 ? 'letting off steam' : n === 3 && (s.heat || 0) < 25 ? 'too cold to eat' : n === 4 && s.crash ? 'crashed' : n === 8 && s.haunt ? 'waiting for the last shift' : ''
// eats up to k units. Everything has to be in the buffer already
const bkEat = (server, n, k) => {
  let S = bkGet(server), s = S.s[n], D = BK.suns[n], U = bkU(n), cost = BK.fe[BSD.n], made = 0, miss = ''
  if (s.st === 1 && s.u >= U) s.u = U - 1   // the difficulty was turned down half way: one last bite finishes it, or it would wait for ever
  while (made < k && s.st === 1 && !bkShut(s, n)) {
    miss = ''
    D.parts.forEach((p, i) => { if (!miss && (s.b[i] || 0) < bkNeed(p[1], s.u)) miss = p[2] })
    if (!miss && S.fe < cost) miss = 'power'
    if (miss) break
    D.parts.forEach((p, i) => { s.b[i] = (s.b[i] || 0) - bkNeed(p[1], s.u) }); S.fe -= cost
    s.u++; made++; s.ate = bkNow(server)
    if (n === 2) { s.press = (s.press || 0) + 4; if (s.press >= 100) bkBurp(server, s) }
    if (n === 4 && s.u < U && Math.floor(s.u * 5 / U) > (s.q || 0)) { s.q = Math.floor(s.u * 5 / U); bkCrash(server, s) }
    if (n === 8 && s.u < U && Math.floor(s.u * 4 / U) > (s.q || 0)) { s.q = Math.floor(s.u * 4 / U); s.haunt = 1; s.brave = 0; bkTell(server, 'The Almost has gone quiet. Someone should go and stand with it.', 'white') }
    if (n < 8 && !s.half && s.u * 2 >= U) { s.half = 1; s.visit = 1 }
    if (s.u >= U) {
      s.st = 2; bkSave(server)
      bkTell(server, D.name + ' is full. It needs one spark: take a Bottled Star to its dock and use it by hand.', D.col)
      server.runCommandSilent('execute as @a at @s run playsound minecraft:block.beacon.power_select master @s ~ ~ ~ 1 0.7')
    }
  }
  bkMiss[n] = miss
  return made
}
const bkTell = (server, text, col) => server.players.forEach(p => p.tell(Text.of(text).color(col)))
const bkPace = (server, S, n, near) => {
  let s = S.s[n]
  if (n === 1) return 2
  if (n === 2) return s.th || 2
  if (n === 3) return (s.heat || 0) < 60 ? 1 : 3
  if (n === 4) return s.fast ? 4 : 2
  if (n === 5) return s.valve === bkTide(server) ? 4 : 1
  if (n === 6) return near ? 0 : 1
  if (n === 7) return Math.min(5, bkFriends(server, S))
  if (n === 8) return s.brave ? 4 : 2
  return 3
}
const bkFriends = (server, S) => { let c = 0, lit = 0, t = bkNow(server); for (let i = 1; i <= 8; i++) if (i !== 7) { if (S.s[i].st === 4) lit++; else if (S.s[i].st === 1 && S.s[i].ate && t - S.s[i].ate < 1200) c++ } return c + Math.floor(lit / 2) + ((bkNear[7] || []).length ? 1 : 0) }
// moves goods out of barrels into the saved buffers. want: 0 for any sun, or a number
const bkPull = (server, level, pos, want) => {
  let S = bkGet(server), boxes = bfBoxes(level, pos, true); if (!boxes.length) return 0
  let have = bfCount(boxes), got = 0
  let grab = (ids, need, add) => ids.split('|').forEach(id => { let k = Math.min(need, have[id] || 0); if (k > 0) { bfTake(boxes, id, k); have[id] -= k; need -= k; got += k; add(k, id) } })
  for (let n = 1; n <= 9; n++) {
    let s = S.s[n]; if (s.st !== 1 || want && want !== n) continue
    BK.suns[n].parts.forEach((p, i) => { let w = bkWant(s, n, i); if (w > 0) grab(p[0], w, k => { s.b[i] = (s.b[i] || 0) + k }) })
    if (n === 3) for (let id in BK.heat) if ((s.hot || 0) < 120) grab(id, Math.ceil((120 - (s.hot || 0)) / BK.heat[id]), k => { s.hot = (s.hot || 0) + k * BK.heat[id] })
  }
  if (S.en && (!want || want === 9)) S.en.parts.forEach(p => { let w = p[1] - p[3]; if (w > 0) grab(p[0], w, k => { p[3] += k }) })
  return got
}
const bkRound = server => {
  let S = bkGet(server), level = bkLevel(server)
  // a full swarm gives everyone at the works a Swarm Heart, once. /stars heart prints another
  if (!S.heart && (bsData(server).getInt('stage') >= 12 || byProgress(server) >= 75) && server.players.size()) { S.heart = 1; server.players.forEach(p => p.give('bottledsun:swarm_heart')); bkTell(server, 'Something the size of a fist drops out of the swarm and lands in your hands. It hums. This is a Swarm Heart, and everything past here is built around it.', 'gold') }
  if (S.end === 2 && !S.back) { let up = false; server.players.forEach(p => { if (String(p.level.dimension) === 'minecraft:overworld') up = true }); if (up) {
    S.back = 1; bkSave(server); let t = byTime(server.getLevel('minecraft:overworld')); server.runCommandSilent('time add ' + ((18000 - t + 24000) % 24000)); server.runCommandSilent('weather clear 24000'); byRockets(server, 40, 10)
    bsTitle(server, 'HOME', 'The whole valley stayed up.', 'gold')
    bkTell(server, 'Lower Halden Parish Council: "Every house has left a lamp on tonight. We did not organise it. We would like that minuted."', 'yellow'); bkTell(server, 'A man called Terry: "I counted nine. Is that right?"', 'yellow')
  } }
  if (!level) return
  // uplinks: goods and power, from any world that is loaded
  let asleep = !S.s.some(s => s && s.st === 1) && !S.en
  if (!asleep) S.links = S.links.filter(k => {
    let L = server.getLevel(k.d); if (!L) return false
    if (!L.hasChunk(k.x >> 4, k.z >> 4)) return true
    if (bkIs(L, k.x, k.y, k.z) !== 'bottledsun:star_uplink') return false
    try {
      let got = bkPull(server, L, new BPos(k.x, k.y - 1, k.z), k.to || 0), room = Math.max(0, BK.fe[BSD.n] * 60 - S.fe), be = L.getBlockEntity(new BPos(k.x, k.y, k.z)), bat = be && be.attachments ? be.attachments.get('battery') : null
      if (!bat) { S.fe += room; if (!S.noBat) { S.noBat = 1; console.warn('Star Uplink has no battery, so power is free') } }
      else { let n = Math.min(room, Math.floor(bat.getEnergyStored() / 1000000)); if (n > 0) { bat.setEnergyStored(bat.getEnergyStored() - n * 1000000); S.fe += n; got++ } }
      if (got) { let c = (k.x + 0.5) + ' ' + (k.y + 1.2) + ' ' + (k.z + 0.5); server.runCommandSilent('execute in ' + k.d + ' run particle minecraft:end_rod ' + c + ' 0.1 0.6 0.1 0.05 10') }
    } catch (x) { console.error('Star Uplink: ' + x) }
    return true
  })
  for (let n = 1; n <= 9; n++) {
    let s = S.s[n], D = BK.suns[n], B = BKG.bed(n), near = (bkNear[n] || []).length > 0
    if (s.st === 1) {
      if (level.hasChunk(B[0] >> 4, B[2] >> 4)) bkPull(server, level, new BPos(B[0], B[1], B[2]), n)
      if (n === 2) { if (s.shut > 0) { s.shut--; if (!s.shut) bkTell(server, 'The Slick has calmed down and is hungry again.', D.col) } s.press = Math.max(0, (s.press || 0) - 8) }
      if (n === 3) { let burn = Math.min(s.hot || 0, 20, 100 - Math.max(0, (s.heat || 0) - 8)); s.hot = (s.hot || 0) - burn; s.heat = Math.max(0, (s.heat || 0) - 8) + burn }
      if (n === 4 && s.crash && ++s.crash > 30) { s.crash = 0; s.fast = 0; bkLamps(server); bkTell(server, 'The Clerk restarted by itself. It is not speaking to you.', D.col) }
      let pace = bkPace(server, S, n, near); if (pace && n !== 2 && server.tickCount - biForeAt < 400 && Math.random() < biFore) pace *= 2   // a brain with nothing better to do
      let made = bkEat(server, n, pace)
      if (n === 7 && !pace) bkMiss[7] = 'company'
      if (made && near) bkFed(server, n)
      if (s.visit && near) { s.visit = 0; bkVisit(server, n) }
    }
  }
  bkNext(server)
  bkSave(server)
}
const bkFed = (server, n) => { let B = BKG.bed(n), c = BKG.sun(n), D = BK.suns[n]; bkDust(server, D.rgb, 2, (B[0] + c[0]) / 2, (B[1] + 2 + c[1]) / 2, (B[2] + c[2]) / 2, 2, 24); bkSound(server, 'block.amethyst_block.chime', B[0], B[1], B[2], 1.5, D.tune) }

// ------------------------------------------------------------------ docks and uplinks
bkClick('dead_dock', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server) return
  let S = bkGet(e.server), n = BKG.which(e.block.x, e.block.z) || 9, s = S.s[n], D = BK.suns[n], p = e.player
  if (String(e.item.id) !== 'bottledsun:ignition_dock') { p.tell(Text.of(D.name + '. ' + D.rev + '. The dock is wrecked. Fit a new Ignition Dock here.').color(D.col)); return }
  if (s.st !== 0) { bkDock(e.server, n); return }
  if (!p.isCreative()) e.item.shrink(1)
  s.st = 1; if (n === 3) s.heat = 0
  bkDock(e.server, n); bkSave(e.server)
  bkSound(e.server, 'block.beacon.activate', e.block.x, e.block.y, e.block.z, 2, 0.6)
  bkTell(e.server, D.name + ' has noticed you. It wants ' + D.kind + '.', D.col); bkTell(e.server, D.rule, 'gray'); bkShow(e.server, p, n)
})
BlockEvents.placed('bottledsun:ignition_dock', e => { if (e.player && e.server) e.player.tell(Text.of('It wants a Broken Dock at a dead sun. Right-click that with this in your hand.').gray()) })
BlockEvents.broken('bottledsun:ignition_dock', e => {
  if (!e.server || !e.level || String(e.level.dimension) !== BK.dim) return
  let n = BKG.which(e.block.x, e.block.z) || 9, B = BKG.bed(n)
  if (e.block.x === B[0] && e.block.y === B[1] + 1 && e.block.z === B[2] && !(e.player && e.player.isCreative())) { if (e.player) e.player.setStatusMessage(Text.of('It has bonded with the sun. It is not coming off.').gold()); e.cancel() }
})
BlockEvents.rightClicked('bottledsun:ignition_dock', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || !bkIn(e.player)) return
  let server = e.server, S = bkGet(server), n = BKG.which(e.block.x, e.block.z) || 9, B = BKG.bed(n), s = S.s[n], D = BK.suns[n], p = e.player
  if (e.block.x !== B[0] || e.block.z !== B[2]) return
  if (s.st === 2) {
    if (String(e.item.id) !== 'bottledsun:bottled_star') { p.tell(Text.of(D.name + ' is full and waiting for a Bottled Star. Hold one and click.').color(D.col)); return }
    if (!p.isCreative()) e.item.shrink(1)
    if (n === 9) bkShift(server); else bkLight(server, n)
    return
  }
  if (s.st === 1 && n === 6) { bkHit(server, p, true); return }
  if (s.st === 1 && n === 2 && !p.isShiftKeyDown()) { s.th = s.th === 2 || !s.th ? 4 : s.th === 4 ? 6 : 2; bkSave(server); p.setStatusMessage(Text.of('Feed: ' + { 2: 'polite (2 at a time)', 4: 'keen (4 at a time)', 6: 'reckless (6 at a time)' }[s.th] + '. Sneak and click for the order.').gold()); return }
  bkShow(server, p, n)
})
const bkLinkAt = (S, d, b) => { let r = null; S.links.forEach(k => { if (k.d === d && k.x === b.x && k.y === b.y && k.z === b.z) r = k }); return r }
const bkLinkAdd = e => { let S = bkGet(e.server), d = String(e.level.dimension), k = bkLinkAt(S, d, e.block); if (!k) { k = { d: d, x: e.block.x, y: e.block.y, z: e.block.z, to: 0 }; S.links.push(k); bkSave(e.server) } return k }
BlockEvents.placed('bottledsun:star_uplink', e => { if (e.server) { bkLinkAdd(e); if (e.player) e.player.tell(Text.of('Uplink ready. It empties the 3x3 of barrels under it into whichever sun is short, ' + BK.fe[BSD.n] + ' million FE a bite. Click it to pick one sun.').aqua()) } })
BlockEvents.broken('bottledsun:star_uplink', e => { if (e.server) { let S = bkGet(e.server), k = bkLinkAt(S, String(e.level.dimension), e.block); S.links = S.links.filter(q => q !== k); bkSave(e.server) } })
BlockEvents.rightClicked('bottledsun:star_uplink', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server) return
  let S = bkGet(e.server), k = bkLinkAdd(e), p = e.player
  if (!p.isShiftKeyDown()) { let i = k.to || 0; do { i = (i + 1) % 10 } while (i && S.s[i].st !== 1 && !(i === 9 && S.en)); k.to = i; bkSave(e.server) }
  p.tell(Text.of('Sending to: ' + (k.to ? BK.suns[k.to].name : 'whoever is hungry') + '. Power in store: ' + Math.floor(S.fe / BK.fe[BSD.n]) + ' bites. (Sneak and click to look without changing it.)').aqua())
  if (k.to && S.s[k.to].st === 1) bkShow(e.server, p, k.to)
})
const bkShow = (server, p, n) => {
  let S = bkGet(server), s = S.s[n], D = BK.suns[n], t = (x, c) => p.tell(Text.of(x).color(c || 'gray'))
  if (n === 9 && S.en) { bkShowNext(server, p); return }
  if (s.st === 4) { t(D.name + ' is burning. ' + D.gift, D.col); return }
  if (s.st === 0) { t(D.name + ', ' + D.rev + '. Dead. Fit an Ignition Dock. It will want ' + D.kind + '.', D.col); return }
  if (s.st >= 2) { t(D.name + (s.st === 2 ? ' is full. It needs a Bottled Star, by hand.' : ' is lighting up. Stand back.'), D.col); return }
  let why = bkShut(s, n), U = bkU(n)
  t(D.name + ': ' + bkPct(s, n) + '%' + (why ? ', ' + why : bkMiss[n] ? ', waiting on ' + bkMiss[n] : ''), D.col); t(D.rule)
  D.parts.forEach((q, i) => { let all = bkSum(q[1], U), in_ = bkSum(q[1], s.u) + (s.b[i] || 0); t('  ' + q[2] + ': ' + in_ + ' of ' + all, in_ >= all ? 'green' : 'white') })
  t('  Power: ' + BK.fe[BSD.n] + ' million FE a bite, ' + (U - s.u) + ' bites to go. In store: ' + Math.floor(S.fe / BK.fe[BSD.n]))
}
bkClick('old_log', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server) return
  let S = bkGet(e.server), n = BKG.which(e.block.x, e.block.z), p = e.player
  if (!n && S.s[9].st > 0) n = 9
  if (!n) { ;['HALDEN WORKS, OUTER REGISTER.', 'Every sun we lit went somewhere when it went out. This is somewhere.', 'Fit a dock. Feed it. Give it a spark. That is all any of us ever had.', 'Under that, in a different hand: "Eight pads. Eight of them. Mind the gap."'].forEach((s, i) => p.tell(Text.of(s).color(i ? 'gray' : 'light_purple'))); return }
  BK.suns[n].log.forEach((s, i) => p.tell(Text.of(s).color(i ? 'gray' : BK.suns[n].col)))
  if (S.s[n].st < 4) p.tell(Text.of('Rule: ' + BK.suns[n].rule).yellow())
})

// ------------------------------------------------------------------ the eight rules
const bkBurp = (server, s) => {
  s.press = 0; s.shut = 6; let c = BKG.sun(2), I = BKG.isle(2)
  bkTell(server, 'The Slick burps. It can be heard in three dimensions. No more eating for a minute.', 'gold')
  bkSound(server, 'entity.ender_dragon.growl', I[0], I[1], I[2], 3, 0.5); bkCmd(server, 'particle minecraft:large_smoke ' + c[0] + ' ' + c[1] + ' ' + c[2] + ' 8 8 8 0.2 200 force')
  ;(bkNear[2] || []).forEach(p => { if (!p.isSpectator()) { let d = BKG.dir(2); p.setDeltaMovement(-d[0] * 0.9, 0.9, -d[1] * 0.9); p.hurtMarked = true; p.potionEffects.add('minecraft:slow_falling', 100, 0, true, false) } })
}
const bkVent = e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || !bkIn(e.player)) return
  let S = bkGet(e.server), s = S.s[2], i = -1; BKG.gear(2).forEach((g, k) => { if (g[0] === e.block.x && g[1] === e.block.y && g[2] === e.block.z) i = k }); if (i < 0 || s.st !== 1) return
  let key = 'vent' + i, t = e.server.tickCount
  if ((bkCool[key] || 0) > t) { e.player.setStatusMessage(Text.of('Still hissing. Try another one.').gray()); return }
  bkCool[key] = t + 400; s.press = Math.max(0, (s.press || 0) - 25)
  bkCmd(e.server, 'particle minecraft:cloud ' + (e.block.x + 0.5) + ' ' + (e.block.y + 1) + ' ' + (e.block.z + 0.5) + ' 0.1 0.6 0.1 0.15 30 force'); bkSound(e.server, 'block.fire.extinguish', e.block.x, e.block.y, e.block.z, 1, 0.7)
  e.player.setStatusMessage(Text.of('Pressure ' + Math.round(s.press) + '%').gold())
}
bkClick('vent_valve', bkVent); bkClick('vent_valve_hot', bkVent)
// the Clerk: nine lamps, each flips itself and its neighbours
const bkFlip = (g, i) => { let x = i % 3, z = Math.floor(i / 3); [[0, 0], [1, 0], [-1, 0], [0, 1], [0, -1]].forEach(o => { let a = x + o[0], b = z + o[1]; if (a >= 0 && a < 3 && b >= 0 && b < 3) g ^= 1 << (b * 3 + a) }); return g }
const bkLamps = server => { let s = bkGet(server).s[4], level = bkLevel(server), g = s.crash ? s.grid || 0 : 511; BKG.gear(4).forEach((q, i) => { if (level.hasChunk(q[0] >> 4, q[2] >> 4)) bkSet(level, q[0], q[1], q[2], g & (1 << i) ? 'logic_lamp_on' : 'logic_lamp') }) }
const bkCrash = (server, s) => {
  s.crash = 1; s.fast = 0; s.grid = 511
  let used = []; while (used.length < 3 + Math.min(2, BSD.n)) { let i = Math.floor(Math.random() * 9); if (used.indexOf(i) < 0) { used.push(i); s.grid = bkFlip(s.grid, i) } }
  bkLamps(server); let I = BKG.isle(4); bkSound(server, 'block.beacon.deactivate', I[0], I[1], I[2], 2, 0.6)
  bkTell(server, 'The Clerk has stopped to think about something and crashed. Light all nine lamps to restart it.', 'green')
}
const bkLamp = e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || !bkIn(e.player)) return
  let s = bkGet(e.server).s[4], i = -1; BKG.gear(4).forEach((q, k) => { if (q[0] === e.block.x && q[1] === e.block.y && q[2] === e.block.z) i = k })
  if (i < 0) return
  if (!s.crash) { e.player.setStatusMessage(Text.of('It is thinking. Do not interrupt.').green()); return }
  s.grid = bkFlip(s.grid, i); bkSound(e.server, 'block.note_block.bit', e.block.x, e.block.y, e.block.z, 1, (0.6 + i * 0.12).toFixed(2))
  if (s.grid === 511) { s.crash = 0; s.fast = 1; bkSound(e.server, 'block.beacon.activate', e.block.x, e.block.y, e.block.z, 2, 1.3); bkTell(e.server, 'The Clerk is back. It is working twice as fast to make up for it.', 'green') }
  bkLamps(e.server); bkSave(e.server)
}
bkClick('logic_lamp', bkLamp); bkClick('logic_lamp_on', bkLamp)
// the Tide
const bkTide = server => Math.floor(bkNow(server) / 1200)
const bkTideUp = server => bkTide(server) % 2 === 1
const bkGrav = (server, p, on) => {
  if (!!bkTideOn[p.username] === on) return
  if (on) bkTideOn[p.username] = true; else delete bkTideOn[p.username]
  server.runCommandSilent('attribute ' + p.username + ' minecraft:generic.gravity modifier ' + (on ? 'add bottledsun:tide -0.105 add_value' : 'remove bottledsun:tide'))
  p.resetFallDistance(); if (!on) p.potionEffects.add('minecraft:slow_falling', 60, 0, true, false)
}
bkClick('tide_valve', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || !bkIn(e.player)) return
  let s = bkGet(e.server).s[5], top = e.block.y > BKG.isle(5)[1] + 8, t = bkTide(e.server); if (s.st !== 1) return
  if (top !== bkTideUp(e.server)) { e.player.setStatusMessage(Text.of('Dry. The tide is at the other end.').gray()); return }
  if (s.valve === t) { e.player.setStatusMessage(Text.of('Already open. Enjoy the view.').aqua()); return }
  s.valve = t; bkSave(e.server); bkSound(e.server, 'item.bucket.empty', e.block.x, e.block.y, e.block.z, 2, 0.6); bkSound(e.server, 'block.iron_trapdoor.open', e.block.x, e.block.y, e.block.z, 1, 0.6)
  e.player.setStatusMessage(Text.of('Open. Four times the flow until the tide turns, in ' + Math.ceil((1200 - bkNow(e.server) % 1200) / 20) + ' seconds.').aqua())
})
// the Metronome: beat every 160 ticks
const BK_BEAT = 160
const bkHit = (server, p, hand) => {
  let s = bkGet(server).s[6], t = bkNow(server), beat = Math.round(t / BK_BEAT), off = Math.abs(t - beat * BK_BEAT), I = BKG.bed(6)
  if (off > 14) { if (s.row) bkTell(server, 'Off the beat. Click on the thump.', 'yellow'); s.row = 0; bkSound(server, 'block.note_block.bass', I[0], I[1], I[2], 1.5, 0.5); return }
  if (s.beat === beat) return
  s.beat = beat; s.row = Math.min(5, (s.row || 0) + 1)
  let made = bkEat(server, 6, s.row); if (made) bkFed(server, 6)
  if (p) p.setStatusMessage(Text.of('On the beat. ' + s.row + ' in a row' + (made ? ', ' + made + ' fed.' : ', but it is short of ' + (bkMiss[6] || 'goods') + '.')).yellow())
}
const bkBeat = server => {
  let S = bkGet(server), s = S.s[6]; if (s.st !== 1 || !(bkNear[6] || []).length) return
  let t = bkNow(server), ph = t % BK_BEAT, level = bkLevel(server), g = BKG.gear(6)[0], B = BKG.bed(6)
  if (ph === 40 || ph === 80 || ph === 120) bkSound(server, 'block.note_block.hat', B[0], B[1], B[2], 1.5, 1)
  if (ph === 0) { bkSound(server, 'block.note_block.basedrum', B[0], B[1], B[2], 2.5, 0.6); bkSet(level, g[0], g[1], g[2], 'pulse_lamp_on', true); bkDust(server, BK.suns[6].rgb, 2, B[0] + 0.5, B[1] + 2.5, B[2] + 0.5, 0.6, 14) }
  if (ph === 8) bkSet(level, g[0], g[1], g[2], 'pulse_lamp', true)
  if (ph === 20 && s.row > 0 && s.beat !== Math.round(t / BK_BEAT)) s.row--
  let on = level.hasNeighborSignal(new BPos(B[0], B[1] + 1, B[2])); if (on && !bkSig) bkHit(server, null, false); bkSig = on
}
// the Anchor: it pulls, and it eats what falls in
const bkAnchor = (server, t) => {
  let S = bkGet(server), s = S.s[1], P = bkNear[1] || []; if (!P.length || s.st < 1 || s.st > 2) return
  let c = BKG.sun(1), D = BK.suns[1], level = bkLevel(server), tug = t % 40 === 0, k = 0.24 + 0.36 * s.u / bkU(1)
  if (tug) bkSound(server, 'entity.warden.heartbeat', c[0], c[1], c[2], 4, 0.6)
  P.forEach(p => {
    if (p.isSpectator() || p.isCreative() || bkRide[p.username]) return
    let x = c[0] + 0.5 - p.x, y = c[1] - p.y, z = c[2] + 0.5 - p.z, l = Math.max(1, Math.hypot(x, y, z))
    if (l < D.r + 2.4) { bkIsleTp(server, p, 1); p.setStatusMessage(Text.of('The Anchor considers you, and puts you back.').red()); return }
    if (!tug || p.isShiftKeyDown() || l > 46) return   // one tug every two seconds, stronger as it fills
    p.setDeltaMovement(x / l * k, 0.14 + Math.max(0, y / l * k * 0.4), z / l * k); p.hurtMarked = true
  })
  if (s.st !== 1 || t % 8) return
  level.getEntitiesWithin(AABB.of(c[0] - 34, c[1] - 26, c[2] - 34, c[0] + 34, c[1] + 26, c[2] + 34)).forEach(m => {
    if (String(m.type) !== 'minecraft:item') return
    let it = m.getItem(), id = bfId(it), i = -1; D.parts.forEach((q, a) => { if (q[0].split('|').indexOf(id) >= 0) i = a }); if (i < 0 || bkWant(s, 1, i) <= 0) return
    let x = c[0] - m.x, y = c[1] - m.y, z = c[2] - m.z, l = Math.max(1, Math.hypot(x, y, z))
    if (l < D.r + 3 || m.y < c[1] - 22) { s.b[i] = (s.b[i] || 0) + Math.min(bkWant(s, 1, i), Math.ceil(it.getCount() * 1.5)); bkDust(server, D.rgb, 1.5, m.x, m.y, m.z, 0.4, 8); bkSound(server, 'entity.generic.eat', m.x, m.y, m.z, 1, 0.5); m.discard(); return }
    m.setDeltaMovement(x / l * 0.55, y / l * 0.55 + 0.04, z / l * 0.55); m.hurtMarked = true
  })
}
// the Almost: Echoes when combat is on, a memory game when it is off
const bkVisit = (server, n) => {   // something finds you half way through each of the others
  if (bkCalm(server)) { bkTell(server, BK.calm[0], BK.suns[n].col); bkBox(server, n); return }
  if (bkMobEnd) { bkGet(server).s[n].visit = 1; return }
  bkTell(server, 'The light has drawn a crowd. Get ready to fight.', 'red')
  bkSpawn(server, n, 0.6, () => { bkTell(server, 'Quiet again. They left a lunchbox behind.', 'green'); bkBox(server, n) })
}
const bkBox = (server, n) => { let q = BKG.at(n, 0, 3, 1), level = bkLevel(server); if (!level.hasChunk(q[0] >> 4, q[2] >> 4)) return; [['bottledsun:works_token', 6 + BSD.n * 2], ['minecraft:golden_carrot', 8], [Math.random() < 0.3 ? 'bottledsun:sunshard' : 'minecraft:diamond', 1]].forEach(x => level.getBlock(new BPos(q[0], q[1], q[2])).popItem(Item.of(x[0], x[1]))) }
const bkSpawn = (server, n, scale, end) => {
  let level = bkLevel(server), stage = Math.max(12, bsData(server).getInt('stage')), P = bkNear[n] || [], I = BKG.isle(n), R = n ? 8 : 11
  let count = Math.max(2, Math.min(24, Math.round((4 + (stage - 10) * 2) * BSD.count * scale * (1 + 0.3 * Math.max(0, P.length - 1)))))
  let roster = [['minecraft:zombie', 4], ['minecraft:skeleton', 3], ['minecraft:vindicator', 2], ['minecraft:wither_skeleton', 2]]; if (stage >= 13) roster.push(['mutantmonsters:mutant_zombie', 0.4], ['mutantmonsters:mutant_skeleton', 0.3])
  bkMobs = []; bkMobEnd = end; bkMobAge = 0
  for (let i = 0; i < count; i++) {
    let a = Math.PI * 2 * i / count, r = R * (0.6 + 0.3 * Math.random()), m = level.createEntity(bsPick(roster)); if (!m) continue
    m.setPosition(I[0] + 0.5 + Math.cos(a) * r, I[1] + 1.1, I[2] + 0.5 + Math.sin(a) * r)
    m.persistentData.putString('bkEcho', bkRun); m.setCustomName(Text.of('Echo').color('light_purple'))
    let mut = String(m.type).indexOf('mutant') >= 0
    try {
      let h = m.getAttribute(Attr.MAX_HEALTH); h.setBaseValue((mut ? h.getBaseValue() * 0.6 : h.getBaseValue()) * (1 + 0.2 * (stage - 9)) + BSD.hp); m.setHealth(m.getMaxHealth())
      let d = m.getAttribute(Attr.ATTACK_DAMAGE); if (d) d.setBaseValue(d.getBaseValue() * (1 + 0.12 * (stage - 9)))
      let f = m.getAttribute(Attr.FOLLOW_RANGE); if (f) f.setBaseValue(48)
      let kb = m.getAttribute(Attr.KNOCKBACK_RESISTANCE); if (kb) kb.setBaseValue(0.5)
    } catch (x) { }
    if (!mut) { m.potionEffects.add('minecraft:invisibility', 999999, 0, false, false); m.setHeadArmorItem(Item.of('minecraft:netherite_helmet')); m.setDropChance('head', 0); m.setChestArmorItem(Item.of('minecraft:leather_chestplate')); m.setDropChance('chest', 0) }
    m.potionEffects.add('minecraft:glowing', 999999, 0, false, false)
    let w = { 'minecraft:skeleton': 'bow', 'minecraft:vindicator': 'iron_axe', 'minecraft:wither_skeleton': 'netherite_sword', 'minecraft:zombie': 'diamond_sword' }[String(m.type)]; if (w) { m.setMainHandItem(Item.of('minecraft:' + w)); m.setDropChance('mainhand', 0) }
    m.setPersistenceRequired(); m.spawn(); bkMobs.push(m); try { if (P.length) m.setTarget(P[i % P.length]) } catch (x) { }
  }
  bkSound(server, 'entity.warden.nearby_closest', I[0], I[1], I[2], 3, 0.7)
  if (!bkMobs.length) { bkMobEnd = null; end() }
}
EntityEvents.spawned(e => { let m = e.entity; if (m.persistentData && m.persistentData.contains('bkEcho') && String(m.persistentData.getString('bkEcho')) !== bkRun && e.server) e.server.scheduleInTicks(1, () => m.discard()) })
const bkHerd = server => {   // every 2 seconds
  if (!bkMobEnd) return
  let here = 0; server.players.forEach(p => { if (bkIn(p) && p.isAlive() && !p.isSpectator()) here++ })
  if (!here && !bkCalm(server)) { bkMobs.forEach(m => m.discard()); bkMobs = []; bkMobEnd = null; return }   // nobody left to win it, so it starts again
  bkMobAge += 40; bkMobs = bkMobs.filter(m => m.isAlive() && !m.isRemoved() && m.y > 20)
  if (bkMobAge > 3600 || bkCalm(server)) { bkMobs.forEach(m => m.discard()); bkMobs = [] }
  if (!bkMobs.length) { let f = bkMobEnd; bkMobEnd = null; f() }
}
const bkHaunt = server => {   // every second, while the Almost is waiting
  let S = bkGet(server), s = S.s[8], P = (bkNear[8] || []).filter(p => !p.isSpectator() && p.isAlive()); if (s.st !== 1 || !s.haunt) return
  if (!P.length) { bkSim = null; return }
  let done = brave => { s.haunt = 0; s.brave = brave; bkSim = null; bkSave(server); bkTell(server, 'The last shift clocks off. For a moment, The Almost burns warmer.', 'white') }
  if (!bkCalm(server)) { bkSim = null; if (!bkMobEnd) { bsTitle(server, 'THE LAST SHIFT', 'They think it is still that night.', 'light_purple'); bkSpawn(server, 8, 0.8 + 0.2 * (s.q || 1), () => { if (s.haunt) done(1) }) } return }
  if (bkSim) { if (bkSim.show > 0) return; if (server.tickCount - bkSim.at > 400) bkPlay(server); return }
  let seq = []; bkTimes(3 + (s.q || 1), () => seq.push(1 + Math.floor(Math.random() * 4))); bkSim = { seq: seq, i: 0, show: 0, at: server.tickCount, done: done }
  bsTitle(server, 'THE LAST SHIFT', 'They show you the start-up sequence. Repeat it.', 'light_purple'); server.scheduleInTicks(60, () => bkPlay(server))
}
const BK_NOTE = ['', 0.7, 0.9, 1.2, 1.5], BK_GLOW = ['', 'sun_1', 'sun_5', 'sun_4', 'sun_7']
const bkFlash = (server, i) => { let level = bkLevel(server), g = BKG.gear(8)[i - 1]; if (!level.hasChunk(g[0] >> 4, g[2] >> 4)) return; bkSet(level, g[0], g[1], g[2], BK_GLOW[i]); bkSound(server, 'block.note_block.chime', g[0], g[1], g[2], 2, BK_NOTE[i]); server.scheduleInTicks(9, () => bkSet(level, g[0], g[1], g[2], g[3])) }
const bkPlay = server => { let m = bkSim; if (!m || m.show > 0) return; m.i = 0; m.show = m.seq.length; m.at = server.tickCount + m.seq.length * 16; m.seq.forEach((v, k) => server.scheduleInTicks(10 + k * 16, () => { if (bkSim !== m) return; bkFlash(server, v); m.show-- })) }
const bkPadHit = i => e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || !bkIn(e.player)) return
  let m = bkSim; if (!m) { e.player.setStatusMessage(Text.of('Cold. It hums a little.').gray()); return }
  if (m.show > 0) { e.player.setStatusMessage(Text.of('Watch first.').gray()); return }
  bkFlash(e.server, i); m.at = e.server.tickCount
  if (m.seq[m.i] === i) { m.i++; if (m.i >= m.seq.length) { bkSim = null; m.done(1) } return }
  m.i = 0; e.player.setStatusMessage(Text.of('Not quite. Watch again.').lightPurple()); m.at = e.server.tickCount; e.server.scheduleInTicks(30, () => { if (bkSim === m) bkPlay(e.server) })
}
bkTimes(4, i => bkClick('echo_pad_' + (i + 1), bkPadHit(i + 1)))
// who is near what, once a second. Also the bar at the top, the cold, and the vents
const bkLook = server => {
  let S = bkGet(server), now = bkNow(server), level = bkLevel(server), up = bkTideUp(server); for (let n = 0; n <= 9; n++) bkNear[n] = []
  server.players.forEach(p => {
    if (!bkIn(p)) { if (bkTideOn[p.username]) bkGrav(server, p, false); return }
    let n = BKG.which(p.x, p.z), hub = !n && Math.hypot(p.x, p.z) < 40
    if (!n) for (let i = 1; i <= 8; i++) { let c = BKG.sun(i); if (Math.hypot(p.x - c[0], p.z - c[2]) < BK.suns[i].r + 12) n = i }
    if (n) bkNear[n].push(p); else if (hub) { bkNear[0].push(p); bkNear[9].push(p) }
    let I = BKG.isle(5), wet = n === 5 && up && S.s[5].st >= 1 && S.s[5].st < 3 && p.y < I[1] + 15.5 && Math.hypot(p.x - I[0], p.z - I[2]) < 11 && !p.isSpectator() && !bkRide[p.username]
    bkGrav(server, p, wet)
    if (n === 3 && S.s[3].st < 3 && (S.s[3].heat || 0) < 60 && !p.isCreative() && S.s[3].st > 0) { let B = BKG.bed(3); if (Math.hypot(p.x - B[0], p.z - B[2]) > 6) p.setTicksFrozen(Math.min(200, p.getTicksFrozen() + 60)) }
  })
  for (let n = 1; n <= 9; n++) {
    let s = S.s[n], P = bkNear[n], id = 'bottledsun:dark_' + n, D = BK.suns[n], show = P.length && (s.st === 1 || s.st === 2 || s.st === 5)
    if (!show) { if (bkCool['bar' + n]) { delete bkCool['bar' + n]; server.runCommandSilent('bossbar remove ' + id) } continue }
    if (!bkCool['bar' + n]) { bkCool['bar' + n] = 1; server.runCommandSilent('bossbar add ' + id + ' "' + D.name + '"'); server.runCommandSilent('bossbar set ' + id + ' color ' + ['', 'red', 'yellow', 'white', 'green', 'blue', 'yellow', 'purple', 'pink', 'yellow'][n]) }
    let why = bkShut(s, n), t = s.st === 5 ? 'the last shift' : s.st === 2 ? 'full. Bring a Bottled Star' : bkPct(s, n) + '%' + (why ? ', ' + why : bkMiss[n] ? ', needs ' + bkMiss[n] : ''), v = s.st === 1 ? bkPct(s, n) : 100
    if (s.st === 1) {
      if (n === 2) t += '. Pressure ' + Math.round(s.press || 0)
      if (n === 3) t += '. Warmth ' + Math.round(s.heat || 0)
      if (n === 5) t += '. ' + (up ? 'Up' : 'Down') + ' for ' + Math.ceil((1200 - now % 1200) / 20) + 's' + (s.valve === bkTide(server) ? ', valve open' : '')
      if (n === 6) t += '. In a row: ' + (s.row || 0)
      if (n === 7) t += '. Company: ' + bkFriends(server, S)
    }
    server.runCommandSilent('bossbar set ' + id + ' name {"text":"' + D.name + ': ' + t + '"}'); server.runCommandSilent('bossbar set ' + id + ' value ' + v)
    bkCmd(server, 'bossbar set ' + id + ' players @a[x=' + BKG.isle(n)[0] + ',y=' + BKG.isle(n)[1] + ',z=' + BKG.isle(n)[2] + ',distance=..60]')
  }
  if (bkNear[2].length && S.s[2].st === 1) { let hot = (S.s[2].press || 0) >= 50; if (bkCool.hot !== hot) { bkCool.hot = hot; BKG.gear(2).forEach(g => bkSet(level, g[0], g[1], g[2], hot ? 'vent_valve_hot' : 'vent_valve')) } }
  if (bkNear[5].length && S.s[5].st === 1) { let left = 1200 - now % 1200; if (left <= 60 && left > 40) bkNear[5].forEach(p => p.setStatusMessage(Text.of('The tide is turning. Mind your head.').aqua())) }
}

// ------------------------------------------------------------------ lighting one
const bkLight = (server, n) => {
  let S = bkGet(server), s = S.s[n], D = BK.suns[n], c = BKG.sun(n), u = n === 9 ? [0, 0] : BKG.dir(n), B = BKG.bed(n); s.st = 3; bkSave(server)
  bkTell(server, D.name + ' takes the spark. Watch.', D.col)
  bkSound(server, 'block.respawn_anchor.charge', B[0], B[1], B[2], 3, 0.5)
  bkJobs.unshift({ n: n, o: c, sort: true, ticks: 1500, per: 5,
    begin: () => bkTimes(5, i => server.scheduleInTicks(i * 20, () => { bkDust(server, D.rgb, 3, c[0], c[1], c[2], 9 - i * 2, 60); bkSound(server, 'block.note_block.pling', B[0], B[1], B[2], 3, (D.tune * (0.6 + i * 0.1)).toFixed(2)) })),
    gen: k => {   // the fire starts on your side and runs round to the back
      let a = BKG.slice(n, BKG.live, k); if (!a) return null
      let has = {}; a.forEach(b => { has[b[1] + ',' + b[2]] = 1 })
      if (n < 9) BKG.slice(n, BKG.dead, k).forEach(b => { if (!has[b[1] + ',' + b[2]]) a.push([b[0], b[1], b[2], 'minecraft:air']) })
      a.forEach(b => { b[4] = b[0] * u[0] + b[2] * u[1] + (n === 9 ? b[1] : Math.abs(b[1]) * 0.35) + 2.5 * BKG.hash(b[0], b[1], b[2]) + (b[3].indexOf('corona') === 0 ? 6 : 0) })
      return a
    },
    step: f => { bkSound(server, 'block.amethyst_block.resonate', B[0], B[1], B[2], 2.5, (0.5 + f).toFixed(2)); bkDust(server, D.rgb, 3, c[0] - u[0] * D.r * (1 - 2 * f), c[1], c[2] - u[1] * D.r * (1 - 2 * f), 6, 30) },
    done: () => bkLit(server, n) })
}
const bkLit = (server, n) => {
  let S = bkGet(server), s = S.s[n], D = BK.suns[n], c = BKG.sun(n), I = BKG.isle(n); if (s.st === 4) return
  s.st = 4; s.b = []; bkSave(server)
  // colour comes back to this corner of the void
  bkForce(server, n, true)
  bkTimes(8, i => server.scheduleInTicks(5 + i * 8, () => bkCmd(server, 'fillbiome ' + (c[0] - 28) + ' ' + (c[1] - 32 + i * 8) + ' ' + (c[2] - 28) + ' ' + (c[0] + 27) + ' ' + (c[1] - 25 + i * 8) + ' ' + (c[2] + 27) + ' bottledsun:kindled_' + n)))
  server.scheduleInTicks(100, () => { bkForce(server, n, false); if (n < 9) bkBloom(server, n) })
  bsTitle(server, D.name.toUpperCase() + (n === 9 ? '' : ' BURNS'), n === 9 ? 'The ninth. The one that stayed on.' : D.rev + ', finished.', D.col)
  server.runCommandSilent('execute as @a at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 1 ' + (0.7 + D.tune * 0.3).toFixed(2))
  bkRockets(server, I, n === 9 ? 40 : 8)
  if (n < 9) { bkTell(server, 'Yours for good. ' + D.gift, 'aqua'); bkTell(server, 'There is something small on the dock. One word is stamped on the back: ' + BK.words[n] + '.', D.col) }
  server.players.forEach(p => { bkKeeps(p, S); bkPerks(p, S) })
  if (n === 7 && typeof BY !== 'undefined') delete BY.grounded[BK.dim]
  let c8 = bkLitCount(S)
  if (n < 9 && c8 < 8) server.scheduleInTicks(80, () => bkTell(server, c8 + ' of 8. ' + ['', 'One light. You can see your hands.', 'Two. They have seen each other.', 'Three. There are shadows now, which means there is light.', 'Half of them. The dark is getting its coat.', 'Five. It is almost cosy.', 'Six. Somewhere, a moth has set off.', 'Seven. One to go. No pressure.'][c8], 'gray'))
  if (n < 9 && c8 === 8) server.scheduleInTicks(120, () => bkNinth(server))
  if (n === 9) { S.end = 1; S.cr = 0; bkSave(server) }
}
const bkRockets = (server, I, n) => bkTimes(n, i => server.scheduleInTicks(10 + i * 10, () => bkCmd(server, 'summon minecraft:firework_rocket ' + (I[0] + Math.floor(Math.random() * 18) - 9) + ' ' + (I[1] + 4) + ' ' + (I[2] + Math.floor(Math.random() * 18) - 9) + ' {LifeTime:26,FireworksItem:{id:"minecraft:firework_rocket",count:1,components:{"minecraft:fireworks":{explosions:[{shape:"' + ['large_ball', 'star', 'burst'][i % 3] + '",colors:[I;16755200,16777130,11141375],fade_colors:[I;16777215],has_trail:true,has_twinkle:true}]}}}}')))
const bkBloom = (server, n) => {   // something green had been waiting
  let level = bkLevel(server), I = BKG.isle(n), F = ['azalea', 'flowering_azalea', 'allium', 'azure_bluet', 'cornflower', 'orange_tulip', 'white_tulip', 'oxeye_daisy'], L = []
  for (let x = -9; x <= 9; x++) for (let z = -9; z <= 9; z++) if (BKG.hash(x, n, z) > 0.62 && Math.hypot(x, z) < 9.5) L.push([I[0] + x, I[1], I[2] + z])
  L.forEach((q, i) => server.scheduleInTicks(i, () => { if (!level.hasChunk(q[0] >> 4, q[2] >> 4) || bkIs(level, q[0], q[1], q[2]) !== 'bottledsun:dark_stone') return; bkSet(level, q[0], q[1], q[2], 'minecraft:moss_block', true); if (bkIs(level, q[0], q[1] + 1, q[2]) === 'minecraft:air') bkSet(level, q[0], q[1] + 1, q[2], i % 3 ? 'minecraft:moss_carpet' : 'minecraft:' + F[(n + i) % 8], true) }))
  BKG.land(n).forEach(b => { if (b[3] === 'pylon_light' && level.hasChunk(b[0] >> 4, b[2] >> 4)) bkSet(level, b[0], b[1], b[2], 'sun_' + n) })
}

// ------------------------------------------------------------------ the ninth
const bkNinth = server => {
  let S = bkGet(server), level = bkLevel(server); if (S.ninth) return
  S.ninth = 1; bkSave(server); bkForce(server, 9, true); bkHub(server)
  server.scheduleInTicks(40, () => {
    let B = BKG.bed(9), c = BKG.sun(9), R = BK.suns[9].r
    for (let x = -1; x <= 1; x++) for (let z = -1; z <= 1; z++) bkSet(level, B[0] + x, B[1], B[2] + z, 'minecraft:barrel')
    bkDock(server, 9); bkGhost(level, c, R); S.s[9].laid = 1; bkForce(server, 9, false); bkSave(server)
  })
  bsTitle(server, 'EIGHT OF EIGHT', 'In the middle, over the first island, there is a gap.', 'gold')
  bkTell(server, 'All eight are burning. By their light you can see one more place, right in the middle, where a sun would go. It has a dock. Nobody has ever used it.', 'gold')
  bsStage(server, 13)
}
const bkGhost = (level, c, R) => { for (let i = 0; i < 96; i++) { let a = i * Math.PI / 48, s = Math.round(Math.sin(a) * R), k = Math.round(Math.cos(a) * R); bkSet(level, c[0] + s, c[1] + k, c[2], 'corona_9'); bkSet(level, c[0], c[1] + k, c[2] + s, 'corona_9'); bkSet(level, c[0] + s, c[1], c[2] + k, 'corona_9') } }
const bkShift = server => {   // before the ninth lights, one last thing
  let S = bkGet(server); S.s[9].st = 5; S.fin = { i: 0, w: 0, wait: 3, seq: [] }; let L = [1, 2, 3, 4, 5, 6, 7, 8]; while (L.length) S.fin.seq.push(L.splice(Math.floor(Math.random() * L.length), 1)[0])
  bkSave(server)
  if (bkCalm(server)) { bsTitle(server, 'ROLL CALL', 'Eight suns call. Go and answer.', 'gold'); bkTell(server, 'One Sling Pad at a time will shine and ring. Go and stand on it. There is no hurry.', 'gold') }
  else { bsTitle(server, 'THE LAST NIGHT SHIFT', 'Three waves. Then the lights come on.', 'dark_purple'); bkTell(server, 'Every shift that ever worked here has come to see. Not all of them believe it yet.', 'light_purple') }
}
const bkFin = server => {   // every second
  let S = bkGet(server), F = S.fin; if (S.s[9].st !== 5 || !F) return
  let P = (bkNear[0] || []).filter(p => p.isAlive() && !p.isSpectator()); if (!P.length) return
  if (bkCalm(server) || F.w >= 3 && !bkMobEnd) {
    if (!bkCalm(server) || F.i >= 8) { S.fin = null; bkTell(server, bkCalm(server) ? 'All present.' : 'The last of them stops, looks up, and takes off his hat.', 'gold'); bkLight(server, 9); return }
    let n = F.seq[F.i], d = BKG.dir(n), x = Math.round(d[0] * 11) + 0.5, z = Math.round(d[1] * 11) + 0.5
    if (P.some(p => Math.hypot(p.x - x, p.z - z) < 1.8)) { F.i++; bkSave(server); bkSound(server, 'block.bell.use', x, BK.floor, z, 2, BK.suns[n].tune); bkTell(server, BK.suns[n].name + ': here. (' + F.i + ' of 8)', BK.suns[n].col); return }
    for (let h = 1; h < 9; h += 2) bkDust(server, BK.suns[n].rgb, 2.5, x, BK.floor + h, z, 0.3, 10)
    if (server.tickCount % 40 < 20) bkSound(server, 'block.note_block.chime', x, BK.floor + 1, z, 3, BK.suns[n].tune)
    return
  }
  if (bkMobEnd || F.w >= 3) return
  if (F.wait-- > 0) return
  let w = F.w; bkTell(server, ['The early shift.', 'The late shift.', 'The night shift. All of them.'][w], 'red')
  bkSpawn(server, 0, 1 + w * 0.35, () => { F.w = w + 1; F.wait = 12; bkSave(server) })   // progress only counts once a wave is over
}
const bkCredits = server => {   // every 5 seconds until it has all been said. Waits for someone to be there
  let S = bkGet(server); if (S.end !== 1 || !server.players.size()) return
  let c = BK.credits[S.cr++]
  if (!c) { S.end = 2; bkDeal(server); bkSave(server); bsTitle(server, 'LEAVE THE LIGHT ON', 'Halden Works. Nine suns. Open all hours.', 'gold'); return }
  if (c[0] === 'name') { let names = []; server.players.forEach(p => names.push(p.username)); bkTell(server, 'Somebody has written on it: ' + names.join(', ') + '.', 'gold') } else bkTell(server, c[1], c[0])
  server.runCommandSilent('execute as @a at @s run playsound minecraft:block.note_block.harp master @s ~ ~ ~ 0.6 ' + [0.6, 0.75, 0.9, 1.2, 0.9, 1.35][S.cr % 6]); bkSave(server)
}

// ------------------------------------------------------------------ afterwards: open orders, as many as you like
const bkRank = r => { let t = 'Retired'; BK.ranks.forEach(x => { if (r >= x[0]) t = x[1] }); return t }
const bkDeal = server => {
  let S = bkGet(server), r = S.en ? S.en.r + 1 : 0, pool = [], parts = []
  for (let n = 1; n <= 8; n++) BK.suns[n].parts.forEach(p => pool.push(p))
  let side = []; if (biGet(server).n > 0) side.push(['bottledsun:solution', 0.3, 'Worked Solutions']); if (smGet(server).best[1]) side.push(['bottledsun:chip_s', 2, 'Grade S Chips'])
  if (side.length && r % 2) pool = [side[Math.floor(Math.random() * side.length)]].concat(pool)
  while (parts.length < 3) { let p = pool.splice(side.length && r % 2 && !parts.length ? 0 : Math.floor(Math.random() * pool.length), 1)[0]; if (!parts.some(q => q[2] === p[2])) parts.push([p[0], Math.max(1, Math.ceil(p[1] * 20 * Math.pow(1.12, r) * BK.mult[BSD.n])), p[2], 0]) }
  S.en = { r: r, parts: parts, t: bkNow(server) }
}
const bkNext = server => {
  let S = bkGet(server), E = S.en, level = bkLevel(server), B = BKG.bed(9); if (!E) return
  if (level.hasChunk(0, 0)) bkPull(server, level, new BPos(B[0], B[1], B[2]), 9)
  if (!E.parts.every(p => p[3] >= p[1])) return
  let old = bkRank(E.r), r = E.r + 1, now = bkRank(r), mins = Math.max(1, Math.round((bkNow(server) - E.t) / 1200)), tok = 10 + Math.min(40, r * 2), n = 1 + r % 9
  S.best = Math.max(S.best, r); bkDeal(server)
  bkTell(server, 'Open order ' + r + ' filled in ' + mins + ' min. ' + tok + ' tokens and 16 pieces of ' + BK.suns[n].name + '.', 'gold')
  server.players.forEach(p => { p.give(Item.of('bottledsun:works_token', tok)); p.give(Item.of('bottledsun:sun_' + n, 16)) })
  if (now !== old) { bsTitle(server, now.toUpperCase(), 'Open order ' + r + '. A new title. No pay rise.', 'gold') }
  if (r === 1) bkTell(server, 'New: /stars trail 1 to 9 leaves a little starlight behind you. /stars trail off stops it.', 'aqua')
  if (r === 10) bkTell(server, 'New: /stars halo. You have earned it. Sort of.', 'aqua')
}
const bkShowNext = (server, p) => {
  let S = bkGet(server), E = S.en; p.tell(Text.of('Open order ' + (E.r + 1) + '. Rank: ' + bkRank(E.r) + '. Any uplink or the ninth dock will take it.').gold())
  E.parts.forEach(q => p.tell(Text.of('  ' + q[2] + ': ' + q[3] + ' of ' + q[1]).color(q[3] >= q[1] ? 'green' : 'white')))
}
const bkSparkle = server => server.players.forEach(p => {
  let t = p.persistentData.getInt('bkTrail'), S = bkRec; if (!S || !S.en) return
  let D = BK.suns[t], dim = String(p.level.dimension), px = 'execute in ' + dim + ' run particle dust{color:[' + (D || BK.suns[9]).rgb.split(' ').join(',') + '],scale:1} '
  if (D && Math.hypot(p.x - (bkCool['tx' + p.username] || 0), p.z - (bkCool['tz' + p.username] || 0)) > 0.4) server.runCommandSilent(px + p.x.toFixed(2) + ' ' + (p.y + 0.2).toFixed(2) + ' ' + p.z.toFixed(2) + ' 0.2 0.1 0.2 0 3')
  bkCool['tx' + p.username] = p.x; bkCool['tz' + p.username] = p.z
  if (p.persistentData.getBoolean('bkHalo')) { let a = server.tickCount * 0.12; server.runCommandSilent(px + (p.x + Math.cos(a) * 0.45).toFixed(2) + ' ' + (p.y + 2.15).toFixed(2) + ' ' + (p.z + Math.sin(a) * 0.45).toFixed(2) + ' 0 0 0 0 1') }
})

// ------------------------------------------------------------------ gifts
const bkKeeps = (p, S) => { let m = p.persistentData.getInt('bkKeep'); for (let n = 1; n <= 9; n++) if (S.s[n].st === 4 && !(m & (1 << n))) { m |= 1 << n; p.give('bottledsun:keep_' + n) } p.persistentData.putInt('bkKeep', m) }
const BK_ATTR = { 1: [['minecraft:generic.max_health', 10, 'add_value'], ['minecraft:generic.knockback_resistance', 1, 'add_value']], 4: [['minecraft:player.block_break_speed', 1, 'add_multiplied_base'], ['minecraft:player.block_interaction_range', 3, 'add_value'], ['minecraft:player.entity_interaction_range', 1, 'add_value']], 5: [['minecraft:generic.water_movement_efficiency', 1, 'add_value'], ['minecraft:player.submerged_mining_speed', 0.8, 'add_value']] }
const bkPerks = (p, S) => { for (let n in BK_ATTR) if (S.s[n].st === 4) BK_ATTR[n].forEach(a => p.server.runCommandSilent('attribute ' + p.username + ' ' + a[0] + ' modifier add bottledsun:star_' + n + ' ' + a[1] + ' ' + a[2])) }
const bkGlow = server => { let S = bkGet(server); server.players.forEach(p => {   // every 5 seconds
  if (p.isSpectator()) return
  if (S.s[2].st === 4) p.potionEffects.add('minecraft:fire_resistance', 300, 0, true, false)
  if (S.s[3].st === 4) { if (p.getFoodLevel() < 20) p.setFoodLevel(20); if (p.getSaturation() < 6) p.setSaturation(6); if (p.getTicksFrozen() > 0) p.setTicksFrozen(0) }
  if (S.s[5].st === 4 && p.isInWater()) p.potionEffects.add('minecraft:water_breathing', 300, 0, true, false)
}) }
EntityEvents.death('minecraft:player', e => {
  let p = e.entity, s = p.server; if (!s || bkGet(s).s[8].st !== 4) return
  let why = String(e.source.getMsgId()), t = bkNow(s), last = p.persistentData.getDouble('bkWind')
  if (why === 'genericKill' || why === 'outOfWorld' || last > 0 && t - last < 12000 && t >= last) return
  p.persistentData.putDouble('bkWind', t); p.setHealth(Math.max(4, p.getMaxHealth() * 0.3)); p.clearFire()
  p.potionEffects.add('minecraft:resistance', 80, 3, false, false); p.potionEffects.add('minecraft:regeneration', 100, 1, false, false)
  p.tell(Text.of('It was working. It still is. (The Almost needs ten minutes before it can do that again.)').lightPurple())
  s.runCommandSilent('execute at ' + p.username + ' run playsound minecraft:item.totem.use master @a ~ ~ ~ 0.6 1.3')
  e.cancel()
})
PlayerEvents.loggedIn(e => { let s = e.server, p = e.player, S = bkGet(s); bkTideOn[p.username] = true; bkGrav(s, p, false); bkKeeps(p, S); bkPerks(p, S) })
PlayerEvents.respawned(e => { bkPerks(e.player, bkGet(e.server)); delete bkTideOn[e.player.username] })
// the suns are not a quarry
for (let i = 1; i <= 9; i++) ['sun_', 'crust_', 'corona_'].forEach(k => { if (k === 'crust_' && i === 9) return; let id = 'bottledsun:' + k + i; BlockEvents.broken(id, e => {
  if (!e.level || String(e.level.dimension) !== BK.dim || !e.player || e.player.isCreative()) return
  let hit = false; for (let n = 1; n <= 9; n++) { let c = BKG.sun(n); if (Math.hypot(e.block.x - c[0], e.block.y - c[1], e.block.z - c[2]) < BK.suns[n].r + 10.5) hit = true }
  if (hit) { e.player.setStatusMessage(Text.of('That is part of a sun. Put it back.').gold()); e.cancel() }
}) })

// ------------------------------------------------------------------ clocks
ServerEvents.loaded(e => {
  bkRec = null; bkJobs = []; bkNear = []; bkLast = {}; bkRide = {}; bkCool = {}; bkMobs = []; bkMobEnd = null; bkSim = null; bkTideOn = {}; bkMiss = []
  let s = e.server, S = bkGet(s); if (typeof BY !== 'undefined') { if (S.s[7].st === 4) delete BY.grounded[BK.dim]; else BY.grounded[BK.dim] = true }
  if (!bkLevel(s)) { console.warn('Long Dark: dimension not found'); return }
  bkCmd(s, 'forceload remove all'); for (let n = 1; n <= 9; n++) s.runCommandSilent('bossbar remove bottledsun:dark_' + n)
  if (S.hub) for (let n = 1; n <= 8; n++) if (!S.s[n].laid) bkQueue(s, n)
  for (let n = 1; n <= 9; n++) if (S.s[n].st === 3) bkLight(s, n)   // the lights went out half way through. Start again
  if (bkLitCount(S) === 8) { if (!S.ninth) bkNinth(s); else if (!S.s[9].laid) { S.ninth = 0; bkNinth(s) } }
})
ServerEvents.tick(e => {
  let s = e.server, t = s.tickCount; if (!bkRec) bkGet(s)
  try {
    if (bkJobs.length) bkWork(s)
    for (let k in bkRide) { bkSling(s); break }
    if (t % 5 === 0 && (bkRec.gates.length || bkRec.hub)) { bkGates(s); if (bkRec.hub) bkFall(s) }
    if (bkRec.hub) { bkBeat(s); if (t % 4 === 0) bkAnchor(s, t); if (t % 20 === 7) { bkLook(s); bkHaunt(s); bkFin(s) } if (t % 40 === 13) bkHerd(s) }
    if (t % 4 === 1 && bkRec.en) bkSparkle(s)
    if (t % 100 === 33) { bkGlow(s); if (bkRec.end === 1) bkCredits(s) }
    if (t % 200 === 60) bkRound(s)
  } catch (x) { if (t % 20 === 0 || t % 200 === 60) console.error('Long Dark: ' + x) }
})
// one line for the screen
const bkGoal = server => {
  let S = bkGet(server), st = bsData(server).getInt('stage'); if (st < 12 && !S.gates.length && !S.hub) return ''
  if (S.end === 2) { let q = S.en && S.en.parts.some(p => p[3] > 0) ? S.en.parts.filter(p => p[3] < p[1])[0] : null; return q ? 'Open order ' + (S.en.r + 1) + ': ' + q[2] + ' ' + q[3] + ' of ' + q[1] : '' }
  if (S.end === 1) return 'Listen'
  if (!S.hub) return 'Next: build a Star Gate'
  let best = 0, lit = bkLitCount(S)
  for (let n = 1; n <= 9; n++) { let s = S.s[n]; if (s.st === 5) return bkCalm(server) ? 'Roll call: answer the suns' : 'The last night shift'; if (s.st === 3) return BK.suns[n].name + ' is waking up'; if (s.st === 2) return BK.suns[n].name + ' needs a Bottled Star'; if (s.st === 1 && (!best || s.u / bkU(n) > S.s[best].u / bkU(best))) best = n }
  if (best) { let w = bkShut(S.s[best], best); return BK.suns[best].name + ' ' + bkPct(S.s[best], best) + '%' + (w ? ': ' + w : bkMiss[best] ? ': needs ' + bkMiss[best] : '') }
  return lit === 8 ? 'Fit a dock under the ninth sun' : lit + ' of 8 suns lit. Fit a dock at another'
}
const BK_TIME = { dawn: 0, noon: 6000, dusk: 12000, midnight: 18000 }
ServerEvents.basicPublicCommand('stars', e => {
  let s = e.server, S = bkGet(s), p = e.player, a = String(e.input || '').trim().toLowerCase().split(' '), say = (t, c) => e.respond(Text.of(t).color(c || 'gray'))
  if (a[0] in BK_TIME || a[0] === 'clear') {
    if (S.s[6].st !== 4) { say('The Metronome keeps the time. Light it first.', 'red'); return }
    if ((bkCool.time || 0) > s.tickCount) { say('Time needs a rest. Try again in ' + Math.ceil((bkCool.time - s.tickCount) / 1200) + ' min.', 'red'); return }
    bkCool.time = s.tickCount + 6000
    if (a[0] === 'clear') s.runCommandSilent('weather clear 24000'); else { let d = Number(s.getLevel('minecraft:overworld').getLevelData().getDayTime()) % 24000; s.runCommandSilent('time add ' + ((BK_TIME[a[0]] - d + 24000) % 24000)) }
    say(a[0] === 'clear' ? 'The rain stops.' : 'Tick. It is ' + a[0] + ' now.', 'yellow'); return
  }
  if (a[0] === 'heart' && p) {
    if (!S.heart) say('The swarm drops the first one at 75%.', 'red'); else if (p.inventory.count('bottledsun:swarm_heart') > 0) say('You are holding one. It is humming.')
    else if (p.inventory.count('bottledsun:works_token') < 10) say('A replacement Swarm Heart costs 10 Works Tokens.', 'red'); else { bfPay(p, 'bottledsun:works_token', 10); p.give('bottledsun:swarm_heart'); say('One heart. Do try to keep hold of it.', 'gold') }
    return
  }
  if (a[0] === 'go' && p) {
    if (S.s[7].st !== 4) { say('The Lonely One knows the way. Light it first.', 'red'); return }
    if (bkMobEnd && bkIn(p)) { say('Not while they are watching.', 'red'); return }
    let n = parseInt(a[1]); if (a[1] === 'home') { if (bkIn(p)) bkHome(s, p); else say('You are already out.'); return }
    if (a[1] === 'hub' || n === 9) n = 0; else if (!(n >= 1 && n <= 8)) { say('Try /stars go 1 to 8, /stars go hub or /stars go home.'); return }
    if (n && !S.s[n].laid) { say('That one has not finished arriving.', 'red'); return }
    bkEnter(s, p, n); return
  }
  if (a[0] === 'trail' && p) { if (!S.en || S.best < 1) { say('Fill one open order first.', 'red'); return } let n = parseInt(a[1]) || 0; p.persistentData.putInt('bkTrail', n >= 1 && n <= 9 ? n : 0); say(n >= 1 && n <= 9 ? 'You now shed light, like a very grand cat.' : 'Trail off.', 'gold'); return }
  if (a[0] === 'halo' && p) { if (S.best < 10) { say('Ten open orders first.', 'red'); return } let v = !p.persistentData.getBoolean('bkHalo'); p.persistentData.putBoolean('bkHalo', v); say(v ? 'Holier than most.' : 'Halo off.', 'gold'); return }
  let n = parseInt(a[0]); if (n >= 1 && n <= 9 && p) { bkShow(s, p, n); return }
  if (!S.hub) { say(bsData(s).getInt('stage') < 12 ? 'It is not dark enough to see any yet. Finish the swarm.' : 'Build a Star Gate and go and look.', 'light_purple'); return }
  say(bkLitCount(S) + ' of 8 suns burning. Click one for its order.', 'gold')
  for (let i = 1; i <= (S.ninth ? 9 : 8); i++) { let q = S.s[i], D = BK.suns[i], t = ['dead', bkPct(q, i) + '%' + (bkShut(q, i) ? ', ' + bkShut(q, i) : bkMiss[i] ? ', needs ' + bkMiss[i] : ''), 'full, needs a Bottled Star', 'waking up', 'burning', 'the last shift'][q.st]; e.respond(Text.of('  ' + i + '. ' + D.name + ': ').color(D.col).append(Text.of(t).gray()).clickRunCommand('/stars ' + i).hover(Text.of('Wants ' + D.kind))) }
  if (S.en) { let m = Math.round((bkNow(s) - S.t0) / 1200); say('Rank: ' + bkRank(S.en.r) + '. Open orders filled: ' + S.en.r + '. First seen the dark ' + (m > 90 ? (m / 60).toFixed(1) + ' hours' : m + ' minutes') + ' ago.', 'gold') }
})
