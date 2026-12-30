// Bottled Sun: space life. Distress calls, meteor showers, solar flares, dust, lightning, the jobs board and the survey log.
// One look per second, only at people who are in space. Building is queued, a few blocks per tick. Everything is saved as JSON under 'bsspace'.
const BL = {
  dims: {
    'northstar:earth_orbit': { k: 'orbit', n: 'orbit', at: 'in orbit', extra: 0 },
    'northstar:moon': { k: 'moon', n: 'the Moon', at: 'on the Moon', extra: 0, soil: 'northstar:moon_sand', rock: 'northstar:moon_deep_stone' },
    'northstar:mars': { k: 'mars', n: 'Mars', at: 'on Mars', extra: 2, soil: 'northstar:mars_sand', rock: 'northstar:mars_deep_stone' },
    'northstar:venus': { k: 'venus', n: 'Venus', at: 'on Venus', extra: 3, soil: 'northstar:venus_gravel', rock: 'northstar:venus_deep_stone' },
    'northstar:mercury': { k: 'mercury', n: 'Mercury', at: 'on Mercury', extra: 3, soil: 'northstar:mercury_stone', rock: 'northstar:mercury_deep_stone' }
  },
  // what the script may replace. Anything else belongs to somebody
  natural: /^(minecraft:(air|cave_air|void_air|andesite|granite|diorite|tuff|basalt|smooth_basalt|blackstone|gravel|calcite|ice|packed_ice|magma_block)|create:(crimsite|asurine|scoria|scorchia|ochrum)|northstar:((moon|mars|venus|mercury)_(deep_)?(stone|sand|soil|gravel|roots|[a-z]+_ore)|glowing_mars_roots|volcanic_ash|volcanic_rock|venus_plume|frost|icicle|tall_venus_mycelium|mercury_shelf_fungus|mercury_cactus|martian_grass|martian_tall_grass))$/,
  // survey log: key, structure, dimension, name, what it was
  sites: [
    ['orbital_station', 'bottledsun:orbital_station', 'northstar:earth_orbit', 'Revision Seven', 'The station itself. Worked for nine seconds.'],
    ['orbit_freighter', 'bottledsun:space_orbit_freighter', 'northstar:earth_orbit', 'HFV Second Shift', 'Forty tonnes of cooling fins and some tea.'],
    ['orbit_yard', 'bottledsun:space_orbit_yard', 'northstar:earth_orbit', 'The Breaker\'s Yard', 'Cash for hulls. No questions. No refunds.'],
    ['orbit_ring', 'bottledsun:space_orbit_ring', 'northstar:earth_orbit', 'Ring Road', 'One way street. Both ways.'],
    ['moon_outpost', 'bottledsun:space_moon_outpost', 'northstar:moon', 'Outpost Three', 'Helium and teas.'],
    ['moon_observatory', 'bottledsun:space_moon_observatory', 'northstar:moon', 'The Buried Observatory', 'Told to stop looking up.'],
    ['moon_freighter', 'bottledsun:space_moon_freighter', 'northstar:moon', 'HFV This Way Up', 'Followed the arrow.'],
    ['lunar_base', 'northstar:lunar_base', 'northstar:moon', 'The Lunar Base', 'Not one of ours. Better carpets.'],
    ['mars_greenhouse', 'bottledsun:space_mars_greenhouse', 'northstar:mars', 'New Hope Gardens', 'Population: strawberries.'],
    ['mars_relay', 'bottledsun:space_mars_relay', 'northstar:mars', 'Relay One', 'Last message: kettle on.'],
    ['mars_convoy', 'bottledsun:space_mars_convoy', 'northstar:mars', 'The Lost Convoy', 'Found their own tracks. Followed them.'],
    ['martian_base', 'northstar:martian_base', 'northstar:mars', 'The Martian Base', 'Somebody else\'s bad idea, for once.'],
    ['venus_refinery', 'bottledsun:space_venus_refinery', 'northstar:venus', 'The Acid-Proof Refinery', 'Except the door.'],
    ['venus_airship', 'bottledsun:space_venus_airship', 'northstar:venus', 'HMS Buoyant', 'Somebody opened a window.'],
    ['mercury_foundry', 'bottledsun:space_mercury_foundry', 'northstar:mercury', 'The Solar Foundry', 'Mind your eyebrows.'],
    ['mercury_vault', 'bottledsun:space_mercury_vault', 'northstar:mercury', 'The Shadow Vault', 'File under LATER.']
  ],
  chart: {   // what a finished planet gives you, for good
    orbit: 'Solar flares no longer burn you.', moon: 'Micrometeorites miss you, and you dig faster still on the Moon.', mars: 'Dust storms no longer blind you.',
    venus: 'The acid leaves you and your armour alone.', mercury: 'The daylight on Mercury no longer sets you on fire.'
  },
  shout: ['Mayday, mayday. Also we are out of milk.', 'This is not a drill. The drill is what we hit.', 'Help. We have been here nine days and Colin has a guitar.', 'Engine out. Morale out. Biscuits out.', 'To whoever is listening: please be listening.', 'We appear to have parked. Permanently.', 'Is this thing on? Good. Nothing else is.', 'Low on air. Plenty of leaflets. Send air.', 'We followed the sat nav. It says we have arrived.', 'Any ship, any ship. Fine, any wheelbarrow.', 'Our pilot was an optimist. Please hurry.', 'Requesting rescue, or failing that, a large blanket.'],
  crew: ['Pilot Threlfall, who hums', 'Engineer Birtwistle, no relation to the other one', 'Terry (a different Terry)', 'Cook Balogun, armed with a ladle', 'Navigator Pym, who gets lost', 'Dr. Achterberg, doctor of chairs', 'Stoker Mags', 'Cadet Flynn, very sorry', 'Purser Oduya', 'Quartermaster Voss', 'Second Mate Lund', 'Colin, who is always fine', 'Colin\'s guitar, and Colin', 'Chemist Bao', 'Driver Moss, facing the wrong way', 'Joan, who was right', 'Signaller Teague', 'Welder Ines, still welding', 'The Captain. He will not say of what', 'Botanist Ruiz and a fern', 'Kev, no eyebrows', 'Trainee Inspector Hobb', 'Big Maureen\'s nephew', 'Somebody\'s nan, on holiday'],
  perks: { 2: 'The cook has opinions about wages: every job pays 2 more tokens.', 5: 'The dispatcher has found another clipboard: a fourth job on the board.', 8: 'The quartermaster argues them down: jobs ask for a quarter fewer goods.', 12: 'The navigator can read a map now: /survey charts are free.' },
  boxes: [
    'Recorder: "...and that is why you never let the captain press things." (click)', 'Recorder: "Altitude good. Speed good. Direction... Janet, what is that?" "That is the Moon." (click)',
    'Recorder: "Revision 7, this is freighter two, we can see your light. It is lovely. It is getting... it is getting bigger." (click)', 'Recorder: forty minutes of somebody eating crisps. Then: "We should have turned left." (click)',
    'Recorder: "Nine seconds! We had it for NINE SECONDS!" Cheering. Then the other thing. (click)', 'Recorder: "Has anyone tried turning the airlock off and on again?" (long pause) (click)',
    'Recorder: "Mr. Halden says to tell nobody about number eight. Number eight of WHAT, sir?" (click)', 'Recorder: "The tea is floating. I repeat, the tea is floating. This is the worst day of my life." (click)',
    'Recorder: "He says the next one should go round the whole sun, not in a jar. I said, sir, lunch." (click)', 'Recorder: "Ship is unsinkable." "We are in space." "Then I am twice as confident." (click)',
    'Recorder: "If anybody finds this, the good biscuits are behind the bad biscuits." (click)', 'Recorder: "They look like stars, but dark. Seven of them. I counted twice, then I stopped wanting to." (click)'
  ],
  who: ['Lunar Parish Council', 'The Red Rover Owners Club', 'Head Office (out to lunch)', 'Orbital Lost Property', 'Venusian Weather Desk', 'The Museum of Almost, space wing', 'A Mrs. Pugh, of Tranquility', 'Big Maureen, Breaker', 'Society for the Protection of Beryl', 'Interplanetary Post', 'Terry, Relay One', 'The Kettle Fund'],
  // goods to bring TO a planet: [item, name, how many, needs stage]
  bring: {
    orbit: [['create:iron_sheet', 'Iron Sheets', 96, 0], ['create:builders_tea', 'Builder\'s Tea', 12, 0], ['minecraft:firework_rocket', 'Firework Rockets', 48, 0], ['tfmg:plastic_sheet', 'Plastic', 64, 4]],
    moon: [['minecraft:bread', 'Bread', 48, 0], ['create:electron_tube', 'Electron Tubes', 24, 0], ['minecraft:cake', 'Cake (it is somebody\'s birthday)', 1, 0], ['tfmg:steel_mechanism', 'Steel Mechanisms', 8, 3]],
    mars: [['minecraft:bone_meal', 'Bone Meal', 96, 0], ['minecraft:cookie', 'Cookies', 64, 0], ['create:andesite_alloy', 'Andesite Alloy', 192, 0], ['ae2:engineering_processor', 'Engineering Processors', 32, 4]],
    venus: [['create:copper_sheet', 'Copper Sheets', 96, 0], ['mekanism:ingot_lead', 'Lead', 64, 0], ['minecraft:orange_dye', 'Orange Paint', 32, 0], ['mekanism:ingot_steel', 'Steel', 128, 3]],
    mercury: [['minecraft:packed_ice', 'Packed Ice', 32, 0], ['create:precision_mechanism', 'Precision Mechanisms', 8, 0], ['minecraft:tinted_glass', 'Tinted Glass', 16, 0], ['tfmg:circuit_board', 'Circuit Boards', 8, 4]]
  },
  // samples to bring FROM a planet
  samples: {
    orbit: [['mekanism:raw_osmium', 'Raw Osmium from an asteroid', 32], ['minecraft:blue_ice', 'Blue Ice from an asteroid', 8], ['bottledsun:helium3', 'Helium-3', 4]],
    moon: [['northstar:lunar_sapphire_shard', 'Lunar Sapphire Shards (crush the blue blocks from a Moon geode)', 12], ['northstar:titanium_ingot', 'Titanium, smelted from Moon ore', 40], ['bottledsun:meteor_ore', 'Meteorite', 10]],
    mars: [['northstar:raw_martian_iron_ore', 'Raw Martian Iron', 40], ['northstar:martian_steel_ingot', 'Martian Steel', 24]],
    venus: [['northstar:volcanic_ash_item', 'Volcanic Ash', 40], ['northstar:raw_glowstone_ore', 'Raw Glowstone', 16]],
    mercury: [['northstar:raw_tungsten_ore', 'Raw Tungsten', 24], ['northstar:tungsten_ingot', 'Tungsten', 24], ['bottledsun:flare_flask_full', 'Bottled Flares', 2]]
  },
  miles: { 4: 'long_ear', 9: 'meteor_net', 15: 'flare_sail' },   // jobs done: fitting earned
  upSay: { long_ear: 'Distress calls now come twice as often, and pods pay more.', meteor_net: 'Meteorites are now twice the size. Stand well back. Then stand well forward.', flare_sail: 'Masts now catch double, and every flare gives the Intake a free boost.' }
}
const BL_REG = Java.loadClass('net.minecraft.core.registries.Registries')
const BL_RL = Java.loadClass('net.minecraft.resources.ResourceLocation')
const BL_TAG = Java.loadClass('net.minecraft.tags.TagKey')
let blS = null, blQ = [], blDirty = false, blGang = null, blLast = {}, blRain = 0, blFlare = 0, blCaught = 0, blStorm = 0, blDust = false, blUsed = 0, blFlew = {}

const blGet = server => {
  if (blS) return blS
  let s = String(server.persistentData.getString('bsspace') || ''), o = {}
  try { if (s) o = JSON.parse(s) } catch (x) { console.error('space: could not read the save: ' + x) }
  const def = { cd: {}, calls: {}, jobs: [], done: 0, crew: [], sites: {}, claim: {}, chart: {}, all: false, masts: [], crates: [], up: {}, boost: 0, box: 0, id: 1, track: null, day: -1, swaps: 0, met: {}, suns: 0 }
  for (let k in def) if (o[k] === undefined) o[k] = def[k]
  if (!o.track || o.track.d) o.track = {}
  for (let k in o.calls) if (o.calls[k].built === 1) o.calls[k].built = 0
  blS = o
  return blS
}
const blSave = server => { blDirty = false; if (blS) server.persistentData.putString('bsspace', JSON.stringify(blS)) }
ServerEvents.loaded(e => { blS = null; blQ = []; blGang = null; blLast = {}; blRain = 0; blFlare = 0; blStorm = 0; blDust = false; blFlew = {}; blGet(e.server) })

// ------------------------------------------------------------------ small helpers
const blRnd = (a, b) => a + Math.floor(Math.random() * (b - a + 1))
const blOne = a => a[Math.floor(Math.random() * a.length)]
const blDim = p => String(p.level.dimension)
const blOver = server => server.getLevel('minecraft:overworld')
const blCalm = server => BSD.combat === false || bsPeace(blOver(server))
const blStage = server => bsData(server).getInt('stage')
const blCrew = n => blS.crew.length >= n
const blId = (level, pos) => String(BIR.BLOCK.getKey(level.getBlockState(pos).getBlock()))
const blHas = (level, x, z) => level.hasChunk(Math.floor(x) >> 4, Math.floor(z) >> 4)
const blIn = (server, dim, fn) => server.players.forEach(p => { if (blDim(p) === dim && !p.isSpectator()) fn(p) })
const blTell = (server, dim, text, colour) => blIn(server, dim, p => p.tell(Text.of(text).color(colour || 'aqua')))
const blTitle = (server, dim, a, b, c) => blIn(server, dim, p => {
  let n = p.username
  server.runCommandSilent('title ' + n + ' times 10 60 20')
  server.runCommandSilent('title ' + n + ' subtitle ' + JSON.stringify({ text: b, color: 'gray' }))
  server.runCommandSilent('title ' + n + ' title ' + JSON.stringify({ text: a, color: c, bold: true }))
})
const blSound = (server, dim, s, pitch) => blIn(server, dim, p => server.runCommandSilent('execute as ' + p.username + ' at @s run playsound ' + s + ' master @s ~ ~ ~ 0.8 ' + pitch))
const blFx = (server, dim, what, x, y, z, spread, n) => server.runCommandSilent('execute in ' + dim + ' run particle ' + what + ' ' + x + ' ' + y + ' ' + z + ' ' + spread + ' 0.02 ' + n + ' force')
const blHurt = (server, p, n) => { if (!p.isCreative() && p.getHealth() > 6) server.runCommandSilent('damage ' + p.username + ' ' + n + ' minecraft:generic') }
const blOpen = p => !bfIndoors(p) && p.level.canSeeSky(p.blockPosition().above())
const blWay = (dx, dz) => ['east', 'south east', 'south', 'south west', 'west', 'north west', 'north', 'north east'][((Math.round(Math.atan2(dz, dx) / (Math.PI / 4)) % 8) + 8) % 8]
const blHave = (p, id) => { let v = p.inventory, n = 0; for (let i = 0; i < v.getContainerSize(); i++) { let q = v.getItem(i); if (!q.isEmpty() && bfId(q) === id) n += q.getCount() } return n }
const blGive = (server, p, id, n) => { let q = p || server.players[0]; while (n > 0 && q) { let k = Math.min(n, Item.of(id).getMaxStackSize()); q.give(Item.of(id, k)); n -= k } }
const blAdv = (p, k) => { try { if (p) p.unlockAdvancement('bottledsun:space/' + k) } catch (x) { console.warn('advancement ' + k + ': ' + x) } }
// true once a planet is fully surveyed. 55_factory asks this before it lets Venus dissolve you
const blCharted = (server, dim) => { let D = BL.dims[String(dim)]; return !!(D && blGet(server).chart[D.k]) }

// first free height over natural ground, or null. Never says yes near machines, chests or anything built
const blSpot = (level, x, z, r) => {
  let lo = 999, hi = -999
  for (let i = -1; i <= 1; i++) for (let j = -1; j <= 1; j++) {
    let a = x + i * r, b = z + j * r
    if (!blHas(level, a, b) || level.getChunk(a >> 4, b >> 4).getBlockEntities().size() > 0) return null
    let y = level.getHeight(HMap.MOTION_BLOCKING_NO_LEAVES, a, b)
    if (y < -50 || !BL.natural.test(blId(level, new BPos(a, y - 1, b)))) return null
    lo = Math.min(lo, y); hi = Math.max(hi, y)
  }
  return hi - lo > 6 ? null : level.getHeight(HMap.MOTION_BLOCKING_NO_LEAVES, x, z)
}
// ring search round a player
const blNear = (level, p, a, b, r, tries) => {
  for (let i = 0; i < tries; i++) {
    let g = Math.random() * Math.PI * 2, d = a + Math.random() * (b - a), x = Math.floor(p.x + Math.cos(g) * d), z = Math.floor(p.z + Math.sin(g) * d), y = blSpot(level, x, z, r)
    if (y !== null) return { x: x, y: y, z: z }
  }
  return null
}

// ------------------------------------------------------------------ building, 24 blocks a tick. Only ever replaces air and natural ground
const blPut = (dim, x, y, z, id, props) => blQ.push({ d: dim, x: x, y: y, z: z, i: id, p: props || null })
const blThen = fn => blQ.push({ f: fn })
const blWork = server => {
  for (let n = 0; n < 24 && blQ.length; n++) {
    let q = blQ.shift()
    try {
      if (q.f) { q.f(); continue }
      let level = server.getLevel(q.d); if (!level || !blHas(level, q.x, q.z)) continue
      let b = level.getBlock(new BPos(q.x, q.y, q.z)); if (!BL.natural.test(String(b.id))) continue
      if (q.i.indexOf('{') > 0) server.runCommandSilent('execute in ' + q.d + ' run setblock ' + q.x + ' ' + q.y + ' ' + q.z + ' ' + q.i)
      else if (q.p) b.set(q.i, q.p); else b.set(q.i)
    } catch (x) { console.error('space builder: ' + x) }
  }
}
const blBarrel = table => 'minecraft:barrel[facing=up]{LootTable:"bottledsun:chests/' + table + '"}'
// little wrecks. Each returns where the survival pod sits, relative to the middle
const BL_WRECK = {
  // an upright escape capsule with a scorched skirt and its parachute beside it
  capsule: (dim, x, y, z, D) => {
    for (let h = 0; h <= 6; h++) for (let a = -2; a <= 2; a++) for (let b = -2; b <= 2; b++) {
      let d = Math.hypot(a, b), r = h < 4 ? 2.3 : h === 4 ? 1.9 : h === 5 ? 1.5 : 0.5
      if (d > r) continue
      let door = b === 2 && Math.abs(a) <= 0 && (h === 1 || h === 2), rim = d > r - 1.05 || h === 0 || h >= 5
      if (a === 0 && b === 0 && h === 1) continue
      if (door || !rim) { blPut(dim, x + a, y + h, z + b, 'minecraft:air'); continue }
      blPut(dim, x + a, y + h, z + b, h === 0 ? 'bottledsun:hazard_plating' : h === 6 ? 'bottledsun:hull_light' : h === 3 && (a === 0 || b === 0) ? 'bottledsun:hull_glass' : h === 1 && Math.random() < 0.4 ? 'bottledsun:rust_plating' : 'bottledsun:hull_plating')
    }
    if (D.soil) for (let i = 0; i < 26; i++) { let a = blRnd(4, 8), b = blRnd(-3, 3); if (Math.abs(b) < 9 - a) blPut(dim, x + a, y, z + b, (a + b) % 2 ? 'minecraft:orange_carpet' : 'minecraft:white_carpet') }
    return [0, 1, 0]
  },
  // a two seat skiff that stopped suddenly
  skiff: (dim, x, y, z, D) => {
    for (let a = -5; a <= 5; a++) for (let h = 0; h <= 3; h++) for (let b = -3; b <= 3; b++) {
      let w = a < -3 ? 1.4 : a > 3 ? 1.2 : 2.3, t = a > 2 ? 2 : 3
      if (a >= -3 && a <= 0 && h === 1 && Math.abs(b) === 3 && !(b === 3 && a === -2)) { blPut(dim, x + a, y + h, z + b, a === 0 ? 'bottledsun:hazard_plating' : 'northstar:titanium_plating'); continue }
      if (Math.abs(b) > w || h > t) continue
      if (a === -1 && b === 0 && h === 1) continue
      let skin = h === 0 || h === t || Math.abs(b) + 1 > w || a === -5 || a === 5
      if (a === -2 && b === 2 && (h === 1 || h === 2)) skin = false
      let id = !skin ? 'minecraft:air' : a === -5 ? (h === 1 ? 'minecraft:magma_block' : 'minecraft:copper_block') : a >= 1 && h === 2 ? 'bottledsun:hull_glass' : h === 1 && a !== 5 ? 'bottledsun:works_panel' : Math.random() < 0.2 ? 'bottledsun:rust_plating' : 'northstar:titanium_sheetmetal'
      blPut(dim, x + a, y + h, z + b, id)
    }
    blPut(dim, x + 2, y + 1, z, 'create:orange_seat'); blPut(dim, x - 3, y + 4, z, 'bottledsun:hull_light')
    if (D.soil) for (let i = 0; i < 12; i++) blPut(dim, x + 6 + blRnd(0, 2), y + (i < 8 ? 0 : 1), z + blRnd(-2, 2), D.soil)
    return [-1, 1, 0]
  },
  // two cargo boxes tied together by somebody with rope and hope
  raft: (dim, x, y, z, D) => {
    for (let s = 0; s < 2; s++) for (let a = 0; a < 5; a++) for (let h = 0; h < 4; h++) for (let b = 0; b < 4; b++) {
      let edge = (a === 0 || a === 4 ? 1 : 0) + (h === 0 || h === 3 ? 1 : 0) + (b === 0 || b === 3 ? 1 : 0), px = x - 2 + a, pz = z + (s ? 2 : -5) + b
      if (s && a === 2 && h === 1 && b === 2) continue
      let id = !edge || s && b === 0 && (a === 1 || a === 2) && h > 0 && h < 3 ? 'minecraft:air' : edge > 1 ? 'create:industrial_iron_block' : s ? 'railways:orange_plated_locometal' : 'railways:light_blue_plated_locometal'
      blPut(dim, px, y + h, pz, id)
    }
    for (let a = -1; a <= 1; a += 2) for (let b = -1; b <= 1; b++) blPut(dim, x + a, y, z + b, 'create:metal_girder')
    blPut(dim, x, y + 4, z + 3, 'bottledsun:hull_light'); blPut(dim, x + 1, y + 4, z - 4, 'bottledsun:hazard_plating')
    return [0, 1, 4]
  }
}

// ------------------------------------------------------------------ people who got there first. Never more than six at once, none at all with combat off
const BL_ROST = [[0, 'minecraft:skeleton', 'Deck Hand', 'minecraft:bow'], [0, 'minecraft:zombie', 'Claim Jumper', 'minecraft:iron_axe'], [6, 'minecraft:stray', 'Repo Agent', 'minecraft:bow'], [8, 'minecraft:wither_skeleton', 'Debt Collector', 'minecraft:iron_sword'], [10, 'minecraft:wither_skeleton', 'Asset Stripper', 'minecraft:diamond_axe'], [12, 'minecraft:stray', 'Liquidator', 'minecraft:bow']]
const blAlive = () => { if (!blGang) return 0; blGang.m = blGang.m.filter(m => m.isAlive() && !m.isRemoved()); return blGang.m.length }
const blJump = (server, level, p, at, what, job) => {
  if (blCalm(server) || blAlive() > 0) return 0
  let st = blStage(server), n = Math.min(6, 2 + Math.floor(st / 3) + (BSD.n >= 2 ? 1 : 0)), orbit = blDim(p) === 'northstar:earth_orbit'
  let pool = BL_ROST.filter(r => r[0] <= st && r[0] >= st - 8 && (!orbit || r[3] === 'minecraft:bow')), gang = []
  for (let i = 0; i < n; i++) {
    let R = blOne(pool), a = Math.PI * 2 * i / n + Math.random(), x = Math.floor(at.x + Math.cos(a) * 7), z = Math.floor(at.z + Math.sin(a) * 7), y = at.y + 5
    if (!blHas(level, x, z)) continue
    if (!orbit) y = level.getHeight(HMap.MOTION_BLOCKING_NO_LEAVES, x, z)
    let m = level.createEntity(R[1]); if (!m) continue
    m.setPosition(x + 0.5, y + 0.1, z + 0.5); m.persistentData.putBoolean('blJump', true); m.setCustomName(Text.of(R[2]).gold())
    try {
      let h = m.getAttribute(Attr.MAX_HEALTH); h.setBaseValue(h.getBaseValue() + BSD.hp + Math.max(0, st - 4) * 3); m.setHealth(m.getMaxHealth())
      let f = m.getAttribute(Attr.FOLLOW_RANGE); if (f) f.setBaseValue(40)
      m.setHeadArmorItem(Item.of('northstar:iron_space_suit_helmet')); m.setDropChance('head', 0); m.setMainHandItem(Item.of(R[3])); m.setDropChance('mainhand', 0)
      if (st >= 7) { m.setChestArmorItem(Item.of(st >= 10 ? 'minecraft:diamond_chestplate' : 'minecraft:iron_chestplate')); m.setDropChance('chest', 0) }
      if (st >= 9) m.potionEffects.add('minecraft:resistance', 999999, st >= 12 ? 1 : 0, false, false)
    } catch (x) { console.warn('space crew: ' + x) }
    m.spawn(); gang.push(m); try { m.setTarget(p) } catch (x) { }
  }
  if (!gang.length) return 0
  blGang = { m: gang, d: blDim(p), job: job || 0, tok: 2 + Math.floor(st / 3), t: server.tickCount }
  blTitle(server, blDim(p), what, 'They would like a word about ownership.', 'red')
  return gang.length
}
EntityEvents.death(e => {
  let m = e.entity
  if (!m.persistentData || !m.persistentData.getBoolean('blJump') || !e.server) return
  m.block.popItem(Item.of('bottledsun:salvage', blRnd(1, 3)))
  if (!blGang) return
  let u = String(m.uuid), G = blGang; G.m = G.m.filter(x => String(x.uuid) !== u && x.isAlive() && !x.isRemoved())
  if (G.m.length) return
  blGang = null
  let q = null; blIn(e.server, G.d, p => { q = p }); if (!q) return
  blAdv(q, 'jumpers'); blGive(e.server, q, 'bottledsun:works_token', G.tok); q.tell(Text.of('Ownership settled. ' + G.tok + ' tokens fell out of somebody\'s boots.').green())
  if (G.job) blGet(e.server).jobs.forEach(j => { if (j.id === G.job) blDone(e.server, j, q, null) })
})

// ------------------------------------------------------------------ distress calls
const blCall = (server, dim, p) => {
  let S = blGet(server), g = Math.random() * Math.PI * 2, d = 130 + Math.random() * 130, D = BL.dims[dim]
  let c = { id: S.id++, x: Math.floor(p.x + Math.cos(g) * d), z: Math.floor(p.z + Math.sin(g) * d), y: D.soil ? null : Math.max(20, Math.min(220, Math.floor(p.y) + blRnd(-25, 25))), kind: blOne(['capsule', 'skiff', 'raft']), who: S.crew.length < BL.crew.length ? BL.crew.filter(n => S.crew.indexOf(n) < 0)[0] : 'Somebody new', left: 1500, built: 0, met: 0, lock: 0, tidy: 0 }
  // two in three hatches are jammed when there is nobody to fight, one in three otherwise
  if (Math.random() < (blCalm(server) ? 0.67 : 0.34)) c.tidy = 1
  let rest = BL.crew.filter(n => S.crew.indexOf(n) < 0); if (rest.length) c.who = blOne(rest)
  S.calls[dim] = c; blDirty = true
  blTell(server, dim, 'DISTRESS CALL, ' + Math.round(d / 10) * 10 + ' blocks ' + blWay(c.x - p.x, c.z - p.z) + '.', 'gold')
  blTell(server, dim, '"' + blOne(BL.shout) + '"', 'yellow'); blTell(server, dim, 'Follow the arrow at the bottom of your screen. They can hold on for 25 minutes.', 'gray')
  blSound(server, dim, 'minecraft:block.note_block.bit', 1.6)
}
const blCallStep = (server, dim, c, near, nd, t) => {
  let S = blS, level = server.getLevel(dim), D = BL.dims[dim]
  c.left--
  if (c.left <= 0) {
    if (c.built === 2 && blHas(level, c.px, c.pz) && blId(level, new BPos(c.px, c.py, c.pz)) === 'bottledsun:survival_pod') level.getBlock(new BPos(c.px, c.py, c.pz)).set('bottledsun:works_grille')
    delete S.calls[dim]; blDirty = true; blTell(server, dim, 'The distress call has stopped. Somebody else got there. Probably. Let us say so.', 'gray'); return
  }
  if (!near || nd > 72) return
  if (!c.built && blHas(level, c.x, c.z)) {
    let x = c.x, z = c.z, y = c.y
    if (D.soil) {
      y = null
      for (let i = 0; i < 9 && y === null; i++) { x = c.x + (i ? blRnd(-14, 14) : 0); z = c.z + (i ? blRnd(-14, 14) : 0); y = blSpot(level, x, z, 5) }
      if (y === null) { c.x += blRnd(-20, 20); c.z += blRnd(-20, 20); return }   // bad ground: drift a little and look again next second
    } else {
      let clear = false
      for (let i = 0; i < 6 && !clear; i++) {
        clear = true
        for (let a = -6; a <= 6; a += 3) for (let h = -1; h <= 7; h += 2) for (let b = -6; b <= 6; b += 3) if (!level.getBlockState(new BPos(x + a, y + h, z + b)).isAir()) clear = false
        if (!clear) y += y > 150 ? -14 : 14
      }
      if (!clear) { c.x += blRnd(-20, 20); c.z += blRnd(-20, 20); return }
    }
    c.x = x; c.y = y; c.z = z; c.built = 1; blDirty = true
    let P = BL_WRECK[c.kind](dim, x, y, z, D); c.px = x + P[0]; c.py = y + P[1]; c.pz = z + P[2]
    blPut(dim, c.px, c.py, c.pz, 'bottledsun:survival_pod')
    blThen(() => { c.built = blId(level, new BPos(c.px, c.py, c.pz)) === 'bottledsun:survival_pod' ? 2 : 0; if (!c.built) { c.x += 16; if (!D.soil) c.y += 10 } blDirty = true })
  }
  if (c.built !== 2) return
  if (t % 40 < 20) blFx(server, dim, 'minecraft:end_rod', c.px + 0.5, c.py + 14, c.pz + 0.5, '0.1 7 0.1', 14)
  if (nd < 14 && c.tidy) { let green = (t + 53) % 60 === 0, fx = (w, n) => blFx(server, dim, w, c.px + 0.5, c.py + 0.6, c.pz + 0.5, '0.5 0.5 0.5', n); if (green) for (let i = 0; i < 4; i++) server.scheduleInTicks(1 + i * 5, () => fx('minecraft:composter', 12)); else fx('minecraft:lava', 2) }
  if (nd < 22 && !c.met) {
    c.met = 1; blDirty = true
    let n = Math.random() < 0.6 ? blJump(server, level, near, { x: c.px, y: c.py, z: c.pz }, 'CLAIM JUMPERS', 0) : 0
    if (!n) near.tell(Text.of(c.tidy ? 'The hatch is jammed. It cycles: click it while it sparkles green, three times.' : 'There is a light on inside. Knock. (Right-click the pod.)').aqua())
  }
}
const blPodAt = (S, dim, b) => { let c = S.calls[dim]; return c && c.built === 2 && c.px === b.x && c.py === b.y && c.pz === b.z ? c : null }
BlockEvents.rightClicked('bottledsun:survival_pod', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server) return
  let S = blGet(e.server), dim = String(e.level.dimension), c = blPodAt(S, dim, e.block), p = e.player
  if (!c) { if (BL.dims[dim] && !p.isCreative()) { e.block.set('bottledsun:works_grille'); p.tell(Text.of('Empty. They left a note: "Gone with the other ship. It had snacks."').gray()) } return }
  if (c.tidy && c.lock < 3) {
    if (String(e.item.id) === 'bottledsun:flare_flask_full') { blUsed = e.server.tickCount; e.item.shrink(1); blGive(e.server, p, 'bottledsun:flare_flask', 1); c.lock = 3; p.tell(Text.of('You point a small sunrise at the hinges. The hatch reconsiders.').gold()) }
    else if ((e.server.tickCount + 53) % 60 < 24) { c.lock++; e.server.runCommandSilent('execute as ' + p.username + ' at @s run playsound minecraft:block.note_block.bell master @s ~ ~ ~ 1 ' + (0.8 + c.lock * 0.3)); p.setStatusMessage(Text.of('Clunk. ' + c.lock + ' of 3.').green()) }
    else { c.lock = 0; e.server.runCommandSilent('execute as ' + p.username + ' at @s run playsound minecraft:block.note_block.bass master @s ~ ~ ~ 1 0.5'); p.setStatusMessage(Text.of('Wrong moment. The lock starts again. Wait for green.').red()) }
    blDirty = true
    if (c.lock < 3) return
  }
  p.tell(Text.of(c.who + ' waves through the window. There is room in your ship for the crew or the cargo. Not both.').gold())
  p.tell(Text.of(' [Rescue the crew] ').green().clickRunCommand('/pod crew').hover(Text.of('They work for you from now on. Every few people unlock something.')).append(Text.of('[Take the cargo]').yellow().clickRunCommand('/pod cargo').hover(Text.of('A barrel of goods and a black box. They will wait for the next ship, and say it is fine, a bit coldly.'))))
})
ServerEvents.basicPublicCommand('pod', e => {
  let p = e.player; if (!p) return
  let S = blGet(e.server), dim = blDim(p), c = S.calls[dim], a = String(e.input || '').trim()
  if (!c || c.built !== 2 || Math.hypot(p.x - c.px, p.z - c.pz) > 9 || Math.abs(p.y - c.py) > 9 || c.tidy && c.lock < 3) { p.tell(Text.of('Stand next to an open survival pod first.').red()); return }
  let level = p.level, b = level.getBlock(new BPos(c.px, c.py, c.pz)), st = blStage(e.server)
  if (a === 'crew') {
    b.set('minecraft:air'); let tok = 3 + Math.floor(st / 3) + (S.up.long_ear ? 2 : 0)
    S.crew.push(c.who); blAdv(p, 'rescue'); if (S.crew.length >= 5) blAdv(p, 'crew'); blGive(e.server, p, 'bottledsun:works_token', tok); p.addXP(60)
    blTitle(e.server, dim, 'RESCUED', c.who, 'green'); p.tell(Text.of('That makes ' + S.crew.length + ' in the canteen. ' + tok + ' tokens, collected in a hat.').green())
    if (BL.perks[S.crew.length]) p.tell(Text.of('New for you: ' + BL.perks[S.crew.length]).aqua()); else { let nx = Object.keys(BL.perks).filter(k => Number(k) > S.crew.length)[0]; if (nx) p.tell(Text.of('Next thing at ' + nx + ' people.').gray()) }
  } else if (a === 'cargo') {
    b.set('minecraft:air'); e.server.runCommandSilent('execute in ' + dim + ' run setblock ' + c.px + ' ' + c.py + ' ' + c.pz + ' ' + blBarrel('space_pod'))
    blGive(e.server, p, 'bottledsun:black_box', S.up.long_ear ? 2 : 1); p.tell(Text.of('The barrel is yours, and so is the black box. ' + c.who + ' would like it noted that the other option was people.').gold())
  } else { p.tell(Text.of('/pod crew or /pod cargo').gray()); return }
  delete S.calls[dim]; S.jobs.forEach(j => { if (j.t === 'rescue' && j.d === dim) blDone(e.server, j, p, null) }); blFill(e.server); blSave(e.server)
})

// ------------------------------------------------------------------ the Moon: meteor showers
const blMeteor = (server, level, p) => {
  let q = blNear(level, p, 26, 60, 4, 7); if (!q) return false
  let big = blS.up.meteor_net ? 2.3 : 1.7, dim = 'northstar:moon', R = Math.ceil(big)
  blFx(server, dim, 'minecraft:flame', q.x + 0.5, q.y + 14, q.z + 0.5, '0.2 8 0.2', 60); blFx(server, dim, 'minecraft:large_smoke', q.x + 0.5, q.y + 10, q.z + 0.5, '0.4 6 0.4', 40); blFx(server, dim, 'minecraft:explosion_emitter', q.x + 0.5, q.y + 1, q.z + 0.5, '0 0 0', 1)
  server.runCommandSilent('execute in ' + dim + ' run playsound minecraft:entity.generic.explode ambient @a ' + q.x + ' ' + q.y + ' ' + q.z + ' 5 0.6')
  for (let a = -4; a <= 4; a++) for (let b = -4; b <= 4; b++) { let d = Math.hypot(a, b); if (d > R && d < 4.3 && Math.random() < 0.55) { let y = level.getHeight(HMap.MOTION_BLOCKING_NO_LEAVES, q.x + a, q.z + b) - 1; if (Math.abs(y - q.y) < 4) blPut(dim, q.x + a, y, q.z + b, BL.dims[dim].rock) } }
  for (let a = -R; a <= R; a++) for (let h = -R; h <= R; h++) for (let b = -R; b <= R; b++) if (Math.sqrt(a * a + h * h + b * b) <= big) blPut(dim, q.x + a, q.y + h, q.z + b, Math.random() < 0.6 ? 'bottledsun:meteor_ore' : Math.random() < 0.3 ? 'minecraft:magma_block' : 'minecraft:blackstone')
  return true
}

// ------------------------------------------------------------------ catching light: empty flasks in the barrel under a Relay Mast
const blMastBox = (server, m) => {
  let level = server.getLevel(m[0]); if (!level || !blHas(level, m[1], m[3])) return null
  let q = new BPos(m[1], m[2] - 1, m[3]); if (blId(level, q) !== 'minecraft:barrel') return null
  let box = level.getBlockEntity(q); return box && box.getContainerSize ? { level: level, box: box, pos: q } : null
}
const blCatch = (server, m, n) => {
  let B = blMastBox(server, m); if (!B || !B.level.canSeeSky(B.pos.above(2))) return 0
  let k = Math.min(n * (blS.up.flare_sail ? 2 : 1), bfCount([B.box])['bottledsun:flare_flask'] || 0); if (k <= 0) return 0
  bfTake([B.box], 'bottledsun:flare_flask', k); bfPut(B.level, B.box, B.pos, 'bottledsun:flare_flask_full', k)
  blIn(server, m[0], p => blAdv(p, 'flare'))
  blFx(server, m[0], 'minecraft:electric_spark', m[1] + 0.5, m[2] + 1.2, m[3] + 0.5, '0.3 0.5 0.3', 20)
  return k
}
const blHandCatch = (server, p) => {
  if (String(p.mainHandItem.id) !== 'bottledsun:flare_flask') return false
  p.mainHandItem.shrink(1); blGive(server, p, 'bottledsun:flare_flask_full', 1); blAdv(p, 'flare'); return true
}
const blStrike = (server, level, vs) => {
  let dim = 'northstar:venus', p = blOne(vs)
  let near = blS.masts.filter(m => m[0] === dim && blHas(level, m[1], m[3]) && Math.hypot(m[1] - p.x, m[3] - p.z) < 80)
  if (near.length && Math.random() < 0.75) { let m = blOne(near); level.spawnLightning(m[1] + 0.5, m[2] + 1, m[3] + 0.5, true); blCaught += blCatch(server, m, 1); return }
  if (blOpen(p) && String(p.mainHandItem.id) === 'bottledsun:flare_flask' && Math.random() < 0.4) { level.spawnLightning(p.x, p.y, p.z, true); if (blHandCatch(server, p)) { blCaught++; blHurt(server, p, 2); p.setStatusMessage(Text.of('Got it! Ow. Got it!').gold()) } return }
  let q = blNear(level, p, 10, 40, 2, 5); if (!q) return
  level.spawnLightning(q.x + 0.5, q.y, q.z + 0.5, true)
  let ore = blOne(['titanium', 'titanium', 'glowstone', 'glowstone', 'quartz', 'gold', 'diamond'])
  for (let i = 1; i <= blRnd(1, 3); i++) blPut(dim, q.x, q.y - i, q.z, 'northstar:venus_' + ore + '_ore')
}

// ------------------------------------------------------------------ Mars: what the storm uncovers
const blDig = (server, level, p) => {
  let S = blS, n = 0, dim = 'northstar:mars'
  while (S.crates.length > 5) S.crates.shift()
  for (let i = 0; i < blRnd(1, 2); i++) {
    let q = blNear(level, p, 16, 44, 3, 8); if (!q) continue
    let y = q.y - 1; n++; S.crates.push([q.x, y, q.z])
    // the crate goes in where the top block of sand was
    blPut(dim, q.x, y, q.z, blBarrel('space_crate')); blPut(dim, q.x + 1, y, q.z, 'bottledsun:hazard_corner'); blPut(dim, q.x - 1, y, q.z, 'bottledsun:rust_plating'); blPut(dim, q.x, y, q.z + 1, 'bottledsun:rust_plating'); blPut(dim, q.x, y, q.z - 1, 'bottledsun:hazard_corner')
    blPut(dim, q.x + 2, y + 1, q.z + 1, 'northstar:mars_sand'); blPut(dim, q.x + 1, y + 1, q.z + 2, 'northstar:mars_sand'); blPut(dim, q.x - 2, y + 1, q.z, 'northstar:mars_sand')
  }
  if (n) { blDirty = true; p.tell(Text.of('The storm has moved a few hundred tonnes of sand. Something square is sticking out nearby. It glitters.').gold()) }
}
const blOpenCrate = e => { if (!e.server || !blS || !blS.crates.length || String(e.level.dimension) !== 'northstar:mars') return; let b = e.block, n = blS.crates.length; blS.crates = blS.crates.filter(c => c[0] !== b.x || c[1] !== b.y || c[2] !== b.z); if (blS.crates.length !== n) { blDirty = true; blAdv(e.player, 'crate') } }
BlockEvents.rightClicked('minecraft:barrel', blOpenCrate); BlockEvents.rightClicked('lootr:lootr_barrel', blOpenCrate)

// ------------------------------------------------------------------ survey: which place is this?
const blSiteAt = (server, level, pos) => {
  // the chunk already knows which structures touch it, so this is one small lookup
  let dim = String(level.dimension), man = level.structureManager(), reg = null, hit = null
  man.getAllStructuresAt(pos).forEach((o, refs) => {
    if (hit) return
    if (!reg) reg = server.registryAccess().registryOrThrow(BL_REG.STRUCTURE)
    let id = String(reg.getKey(o)), s = BL.sites.filter(x => x[1] === id && x[2] === (/_orbit$/.test(dim) ? 'northstar:earth_orbit' : dim))[0]; if (!s) return
    let st = man.getStructureAt(pos, o)
    if (st && st.isValid()) { let c = st.getChunkPos(); hit = { s: s, key: s[0] + '@' + c.x + ',' + c.z + (dim === s[2] ? '' : '/' + dim) } }
  })
  return hit
}
const blLook = (server, p) => {
  let f = null; try { f = blSiteAt(server, p.level, p.blockPosition()) } catch (x) { console.warn('survey look: ' + x); return }
  let u = String(p.uuid), key = f ? f.key : ''
  if (blLast[u] === key) return
  blLast[u] = key; if (!f) return
  let S = blS, n = p.username, claimed = S.claim[f.key]
  server.runCommandSilent('title ' + n + ' times 10 50 20'); server.runCommandSilent('title ' + n + ' subtitle ' + JSON.stringify({ text: f.s[4], color: 'gray' })); server.runCommandSilent('title ' + n + ' title ' + JSON.stringify({ text: f.s[3], color: 'gold' }))
  let T0 = S.track[u]; if (T0 && T0.s === f.s[0]) { delete S.track[u]; blDirty = true }
  if (claimed) return
  p.setStatusMessage(Text.of('Not surveyed yet. Plant a Survey Beacon anywhere inside.').aqua())
  if (claimed === undefined) { S.claim[f.key] = 0; blDirty = true; if (Math.random() < 0.45) blJump(server, p.level, p, { x: p.x, y: p.y, z: p.z }, 'STOWAWAYS', 0) }
}
BlockEvents.placed('bottledsun:survey_beacon', e => {
  let p = e.entity; if (!e.server || !p || !p.isPlayer()) return
  let S = blGet(e.server), f = null; try { f = blSiteAt(e.server, e.level, e.block.pos) } catch (x) { console.warn('survey plant: ' + x) }
  if (!f) { p.tell(Text.of(/^northstar:/.test(String(e.level.dimension)) ? 'Nothing here worth surveying. It makes a nice lamp, though.' : 'This is a tool for space. Down here everybody already knows where they are.').gray()); return }
  if (S.claim[f.key]) { p.tell(Text.of('You have already surveyed this place.').gray()); return }
  let first = !S.sites[f.s[0]], tok = first ? 6 + BL.dims[f.s[2]].extra : 3
  blAdv(p, 'survey'); S.claim[f.key] = 1; S.sites[f.s[0]] = (S.sites[f.s[0]] || 0) + 1
  blGive(e.server, p, 'bottledsun:works_token', tok); p.addXP(first ? 80 : 30)
  e.server.runCommandSilent('execute as ' + p.username + ' at @s run playsound minecraft:block.beacon.power_select master @s ~ ~ ~ 1 1.3'); blFx(e.server, f.s[2], 'minecraft:end_rod', e.block.x + 0.5, e.block.y + 6, e.block.z + 0.5, '0.1 5 0.1', 40)
  p.tell(Text.of('Surveyed: ' + f.s[3] + '. ' + tok + ' tokens. (' + Object.keys(S.sites).length + ' of ' + BL.sites.length + ' kinds of place)').green())
  if (first && f.s[0] === 'orbital_station') { try { if (Item.exists('bottledsun:notes_7')) { p.give('bottledsun:notes_7'); p.tell(Text.of('Wedged under a console: the notes for Revision 7. Slightly toasted.').gold()) } } catch (x) { } }
  S.jobs.forEach(j => { if (j.t === 'survey' && j.d === f.s[2]) blDone(e.server, j, p, null) })
  for (let k in S.track) if (S.track[k].s === f.s[0]) delete S.track[k]
  blChart(e.server, p); blFill(e.server); blSave(e.server)
})
const blLeft = (S, dim) => BL.sites.filter(s => (!dim || s[2] === dim) && !S.sites[s[0]])
const blChart = (server, p) => {
  let S = blS
  for (let dim in BL.dims) {
    let D = BL.dims[dim]; if (S.chart[D.k] || blLeft(S, dim).length) continue
    S.chart[D.k] = true; blAdv(p, 'charted_' + D.k)
    blTitle(server, blDim(p), 'FULLY CHARTED', D.n, 'gold'); server.runCommandSilent('execute as ' + p.username + ' at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 0.8 1')
    blGive(server, p, 'bottledsun:works_token', 10); blGive(server, p, 'bottledsun:sealed_patent', 1)
    p.tell(Text.of('10 tokens, a Lost Patent, and something permanent: ' + BL.chart[D.k]).aqua())
  }
  if (!S.all && !blLeft(S, null).length) {
    S.all = true; blAdv(p, 'charted_all'); blGive(server, p, 'bottledsun:sunshard', 1); blGive(server, p, 'bottledsun:works_token', 30)
    bsTitle(server, 'CARTOGRAPHER', 'You have been everywhere Halden went wrong. So far.', 'gold')
    bsSay(server, 'Every place is on the map. 30 tokens, a Sunshard, and free flight on every planet and in orbit. Double-tap jump.', 'gold')
    bsSay(server, 'The observatory counted seven dark suns. The map has room for one more.', 'dark_aqua')
  }
}
// where is the nearest one? Only runs when somebody pays for it or opens a black box
const blFind = (server, p, key, fresh) => {
  let level = p.level, tag = BL_TAG.create(BL_REG.STRUCTURE, BL_RL.parse('bottledsun:site/' + key)), q = null
  try { q = level.findNearestMapStructure(tag, p.blockPosition(), 14, !!fresh) } catch (x) { console.warn('survey chart: ' + x) }
  if (!q) return null
  let s = BL.sites.filter(x => x[0] === key)[0]
  blS.track[String(p.uuid)] = { d: blDim(p), x: q.getX() + 8, z: q.getZ() + 8, y: null, l: s[3], s: key }; blDirty = true
  p.tell(Text.of('Marked: ' + s[3] + ', near ' + (q.getX() + 8) + ', ' + (q.getZ() + 8) + '. Follow the arrow.' + (blDim(p) === 'northstar:earth_orbit' ? ' Look between height 60 and 150.' : '')).gold())
  return blS.track[String(p.uuid)]
}
ServerEvents.basicPublicCommand('survey', e => {
  let p = e.player; if (!p) return
  let S = blGet(e.server), a = String(e.input || '').trim().split(/\s+/)
  if (a[0] === 'stop') { delete S.track[String(p.uuid)]; blSave(e.server); p.tell(Text.of('Arrow off.').gray()); return }
  if (a[0] === 'chart') {
    let s = BL.sites.filter(x => x[0] === a[1])[0]; if (!s) { p.tell(Text.of('No such place. Try /survey.').red()); return }
    if (s[2] !== blDim(p)) { p.tell(Text.of('You have to be ' + BL.dims[s[2]].at + ' to look for that.').red()); return }
    let cost = blCrew(12) ? 0 : 3; if (blHave(p, 'bottledsun:works_token') < cost) { p.tell(Text.of('A chart costs 3 Works Tokens. Black boxes give one for free.').red()); return }
    if (blFind(e.server, p, s[0], !!S.sites[s[0]])) { if (cost) bfPay(p, 'bottledsun:works_token', cost); blSave(e.server) } else p.tell(Text.of('No trace of it around here. No charge. Fly a few hundred blocks and try again.').gray())
    return
  }
  p.tell(Text.of('Survey log: ' + Object.keys(S.sites).length + ' of ' + BL.sites.length + ' places. Plant a Survey Beacon inside each one.').gold())
  for (let dim in BL.dims) {
    let D = BL.dims[dim], here = blDim(p) === dim
    p.tell(Text.of(D.n.charAt(0).toUpperCase() + D.n.slice(1) + (S.chart[D.k] ? ': done. ' + BL.chart[D.k] : ':')).color(S.chart[D.k] ? 'green' : 'aqua'))
    BL.sites.forEach(s => { if (s[2] !== dim || S.chart[D.k]) return
      let line = Text.of('  ' + (S.sites[s[0]] ? '[x] ' : '[ ] ') + s[3]).color(S.sites[s[0]] ? 'green' : 'white')
      p.tell(here ? line.append(Text.of('  [find]').gray().clickRunCommand('/survey chart ' + s[0]).hover(Text.of(blCrew(12) ? 'Free. The navigator insists.' : 'Costs 3 Works Tokens'))) : line) })
  }
})
ItemEvents.rightClicked('bottledsun:black_box', e => {
  if (!e.server || String(e.hand) !== 'MAIN_HAND') return
  let S = blGet(e.server), p = e.player, dim = blDim(p), n = blRnd(1, 3)
  e.item.shrink(1); p.tell(Text.of(BL.boxes[S.box % BL.boxes.length]).yellow()); S.box++
  blGive(e.server, p, 'bottledsun:works_token', n)
  let left = blLeft(S, dim), got = null
  if (BL.dims[dim] && left.length) got = blFind(e.server, p, blOne(left)[0], false)
  if (!got) p.tell(Text.of(BL.dims[dim] ? 'No useful coordinates. ' + n + ' tokens for the recording.' : n + ' tokens for the recording. (Open one in space and it also marks a place you have not surveyed.)').gray())
  blSave(e.server)
})

// ------------------------------------------------------------------ jobs board
const blFill = server => {
  let S = blS, seen = bfGet(server).seen, dims = Object.keys(BL.dims).filter(d => seen[d]), st = blStage(server), calm = blCalm(server), want = blCrew(5) ? 4 : 3
  // combat was switched off: fights become building work
  S.jobs.forEach(j => { if (j.t === 'clear' && calm) { j.t = 'relay'; j.n = 1 } })
  if (!dims.length) return
  for (let tries = 0; S.jobs.length < want && tries < 40; tries++) {
    let d = blOne(dims), k = BL.dims[d].k, t = blOne(calm ? ['deliver', 'deliver', 'sample', 'sample', 'survey', 'relay', 'rescue'] : ['deliver', 'sample', 'sample', 'survey', 'relay', 'rescue', 'clear']), it = null
    if (t === 'deliver') { let l = BL.bring[k].filter(x => x[3] <= st); it = blOne(l) } else if (t === 'sample') it = blOne(BL.samples[k])
    if (S.jobs.some(j => j.d === d && j.t === t && (!it || j.i === it[0])) || S.jobs.filter(j => j.t === t).length > 1) continue
    let n = it ? it[2] : 1; if (n > 4) n = Math.max(1, Math.round(n * (1 + Math.max(0, st - 5) * 0.12)))
    let j = { id: S.id++, t: t, d: d, n: n, h: 0, w: blOne(BL.who), tok: (it && /ingot$/.test(it[0]) ? 4 : 0) + { deliver: 5, sample: 5, survey: 7, relay: 6, rescue: 7, clear: 8 }[t] + BL.dims[d].extra + Math.floor(st / 3) }
    if (it) { j.i = it[0]; j.m = it[1] }
    let r = Math.random(); if (r < 0.14) j.b = ['bottledsun:sealed_patent', 1, 'a Lost Patent']; else if (r < 0.3) j.b = ['bottledsun:helium3', 6, '6 helium-3']; else if (r < 0.4) j.b = ['bottledsun:flare_flask', 2, '2 flasks']; else if (r < 0.44 && S.done >= 10 && S.suns < 2) { j.b = ['bottledsun:sunshard', 1, 'a Sunshard']; S.suns++ }   // two in a lifetime
    S.jobs.push(j)
  }
  blDirty = true
}
const blNeed = j => j.n > 4 && blCrew(8) ? Math.ceil(j.n * 0.75) : j.n
const blWage = j => j.tok + (blCrew(2) ? 2 : 0)
const blWhat = j => {
  let D = BL.dims[j.d], w = blNeed(j)
  if (j.t === 'deliver') return 'Take ' + w + ' ' + j.m + ' to a Relay Mast ' + D.at + ' (' + j.h + '/' + w + ')'
  if (j.t === 'sample') return 'Bring ' + w + ' ' + j.m + ' to any Relay Mast (' + j.h + '/' + w + ')'
  if (j.t === 'survey') return 'Survey any new place ' + D.at
  if (j.t === 'relay') return 'Put up a Relay Mast at the marked spot ' + D.at
  if (j.t === 'rescue') return 'Answer a distress call ' + D.at
  return 'Clear the claim jumpers off a spot ' + D.at
}
const blDone = (server, j, p, B) => {
  let S = blS; if (S.jobs.indexOf(j) < 0) return
  S.jobs = S.jobs.filter(x => x !== j); S.done++; blDirty = true
  for (let k in S.track) if (S.track[k].j === j.id) delete S.track[k]
  let pay = (id, n) => { if (B) bfPut(B.level, B.box, B.pos, id, n); else blGive(server, p, id, n) }
  pay('bottledsun:works_token', blWage(j)); if (j.b) pay(j.b[0], j.b[1])
  bsSay(server, 'Job done for ' + j.w + ': ' + blWage(j) + ' tokens' + (j.b ? ' and ' + j.b[2] : '') + (B ? ', in the barrel under the mast.' : '.') + ' (' + S.done + ' jobs)', 'green')
  if (p) p.addXP(50)
  let w = p || server.players[0]; blAdv(w, 'job'); if (S.done >= 15) blAdv(w, 'jobs')
  let m = BL.miles[S.done]
  if (m) { pay('bottledsun:' + m, 1); bsSay(server, 'Long service award: ' + Item.of('bottledsun:' + m).getHoverName().getString() + '. Use it on the Bottle Plinth.', 'gold') }
  else if (S.done > 15 && S.done % 10 === 0) { pay('bottledsun:sealed_patent', 1); pay('minecraft:cake', 1); bsSay(server, S.done + ' jobs. Head Office sends a patent and a cake. The cake has your name spelled nearly right.', 'gold') }
}
// hand goods in. have: a function that says how many, take: a function that removes them
const blHand = (server, dim, p, B) => {
  let did = false, have = B ? bfCount([B.box]) : null
  blS.jobs.slice().forEach(j => {
    if (!(j.t === 'sample' || j.t === 'deliver' && j.d === dim)) return
    let k = Math.min(blNeed(j) - j.h, B ? have[j.i] || 0 : blHave(p, j.i)); if (k <= 0 && j.h < blNeed(j)) return
    if (k > 0) { if (B) { bfTake([B.box], j.i, k); have[j.i] -= k } else bfPay(p, j.i, k); j.h += k; did = true; blDirty = true }
    if (j.h >= blNeed(j)) blDone(server, j, p, B)
  })
  if (did) blFill(server)
  return did
}
const blBoard = (server, p) => {
  let S = blGet(server); blFill(server)
  if (!S.jobs.length) { p.tell(Text.of('The board is empty. It fills up once you have been to space.').gray()); return }
  let next = Object.keys(BL.miles).filter(k => Number(k) > S.done)[0]
  p.tell(Text.of('JOBS BOARD. ' + S.done + ' done' + (next ? ', next award at ' + next : '') + '. Crew rescued: ' + S.crew.length + '.').gold())
  S.jobs.forEach((j, i) => {
    p.tell(Text.of(' ' + (i + 1) + '. ' + blWhat(j) + '. ').white().append(Text.of(blWage(j) + ' tokens' + (j.b ? ' + ' + j.b[2] : '') + ' ').gold())
      .append(Text.of('[track]').aqua().clickRunCommand('/jobs track ' + (i + 1)).hover(Text.of('For ' + j.w + '. Points the arrow at it.'))).append(Text.of(' [swap]').gray().clickRunCommand('/jobs swap ' + (i + 1)).hover(Text.of('Get a different job. Three a day.'))))
  })
}
ServerEvents.basicPublicCommand('jobs', e => {
  let p = e.player; if (!p) return
  let S = blGet(e.server), a = String(e.input || '').trim().split(/\s+/), n = parseInt(a[1]), j = S.jobs[n - 1], dim = blDim(p)
  if (a[0] === 'crew') { p.tell(Text.of('In the canteen: ' + (S.crew.length ? S.crew.join('; ') : 'nobody yet. Answer a distress call') + '.').aqua()); for (let k in BL.perks) p.tell(Text.of('  ' + k + ' people: ' + BL.perks[k]).color(S.crew.length >= Number(k) ? 'green' : 'dark_gray')); return }
  if (a[0] === 'swap' && j) {
    let day = Math.floor(blOver(e.server).getLevelData().getDayTime() / 24000); if (S.day !== day) { S.day = day; S.swaps = 0 }
    if (j.h > 0) p.tell(Text.of('You have already handed in part of that one.').red())
    else if (S.swaps >= 3) p.tell(Text.of('Three swaps a day. The clerk has a system. It is the same clerk.').red())
    else { S.swaps++; for (let k in S.track) if (S.track[k].j === j.id) delete S.track[k]; if (j.b && j.b[0] === 'bottledsun:sunshard') S.suns--; S.jobs.splice(n - 1, 1); blFill(e.server) }
  } else if (a[0] === 'track' && j) {
    if (j.t === 'sample' || j.t === 'deliver' && dim === j.d) { p.tell(Text.of('Right-click a Relay Mast with the goods on you, or put them in the barrel under it.').aqua()); return }
    if (dim !== j.d) { p.tell(Text.of('That one is ' + BL.dims[j.d].at + '. Track it again when you get there.').aqua()); return }
    if (j.t === 'survey') { let l = blLeft(S, dim), s = l.length ? blOne(l) : blOne(BL.sites.filter(x => x[2] === dim)); if (!blFind(e.server, p, s[0], !l.length)) p.tell(Text.of('Nothing found nearby. Move on a few hundred blocks and track it again.').gray()) }
    else if (j.t === 'rescue') { if (S.calls[dim]) { delete S.track[String(p.uuid)]; p.tell(Text.of('The arrow already points at the call.').aqua()) } else { S.cd['call:' + dim] = Math.min(S.cd['call:' + dim] || 60, 60); p.tell(Text.of('Nobody is in trouble right now. Give it a minute.').aqua()) } }
    else {
      if (j.x === undefined) { let g = Math.random() * Math.PI * 2, r = 160 + Math.random() * 160; j.x = Math.floor(p.x + Math.cos(g) * r); j.z = Math.floor(p.z + Math.sin(g) * r); if (!BL.dims[dim].soil) j.y = Math.max(40, Math.min(180, Math.floor(p.y) + blRnd(-20, 20))) }
      S.track[String(p.uuid)] = { d: dim, x: j.x, z: j.z, y: j.y === undefined ? null : j.y, l: j.t === 'relay' ? 'Relay spot' : 'Claim jumpers', j: j.id }
      p.tell(Text.of(j.t === 'relay' ? 'Marked. Put a Relay Mast within 12 blocks of it.' + (BL.dims[dim].soil ? '' : ' Bring something to stand it on.') : 'Marked. Bring a friend, or something louder.').aqua())
    }
    blSave(e.server); return
  }
  blBoard(e.server, p); blSave(e.server)
})

// ------------------------------------------------------------------ relay masts
BlockEvents.placed('bottledsun:relay_mast', e => {
  if (!e.server) return
  let S = blGet(e.server), b = e.block, dim = String(e.level.dimension), p = e.entity
  S.masts = S.masts.filter(m => m[0] !== dim || m[1] !== b.x || m[2] !== b.y || m[3] !== b.z); S.masts.push([dim, b.x, b.y, b.z]); while (S.masts.length > 60) S.masts.shift()
  S.jobs.slice().forEach(j => { if (j.t === 'relay' && j.d === dim && j.x !== undefined && Math.hypot(j.x - b.x, j.z - b.z) <= 12) { blFx(e.server, dim, 'minecraft:end_rod', b.x + 0.5, b.y + 6, b.z + 0.5, '0.1 5 0.1', 40); blDone(e.server, j, p && p.isPlayer() ? p : null, null); blFill(e.server) } })
  blSave(e.server)
})
BlockEvents.broken('bottledsun:relay_mast', e => { if (!e.server) return; let S = blGet(e.server), b = e.block, dim = String(e.level.dimension); S.masts = S.masts.filter(m => m[0] !== dim || m[1] !== b.x || m[2] !== b.y || m[3] !== b.z); blDirty = true })
BlockEvents.rightClicked('bottledsun:relay_mast', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server) return
  let S = blGet(e.server), b = e.block, dim = String(e.level.dimension)
  if (!S.masts.some(m => m[0] === dim && m[1] === b.x && m[2] === b.y && m[3] === b.z)) S.masts.push([dim, b.x, b.y, b.z])
  blFill(e.server); if (blHand(e.server, dim, e.player, null)) e.player.tell(Text.of('Goods received.').green())
  blBoard(e.server, e.player); blSave(e.server)
})

// ------------------------------------------------------------------ bottled flares at home, and the three fittings
ItemEvents.rightClicked('bottledsun:flare_flask_full', e => {
  if (!e.server || String(e.hand) !== 'MAIN_HAND' || e.server.tickCount - blUsed < 5) return
  let S = blGet(e.server); if (S.boost >= 90) { e.player.tell(Text.of('The Intake is already going as fast as anyone dares.').gray()); return }
  blUsed = e.server.tickCount; e.item.shrink(1); blGive(e.server, e.player, 'bottledsun:flare_flask', 1); S.boost += 18; blSave(e.server)
  e.player.tell(Text.of('You uncork it. Somewhere at home, the Works Intake sits up straight. Double speed for ' + Math.ceil(S.boost / 6) + ' minutes.').gold())
})
BlockEvents.rightClicked('bottledsun:drone_pad', e => {
  if (!e.server || String(e.hand) !== 'MAIN_HAND' || String(e.item.id) !== 'bottledsun:flare_flask_full') return
  let q = e.block.pos.below(), F = bfGet(e.server), P = F.pads[q.getX() + ',' + q.getY() + ',' + q.getZ()], now = Number(blOver(e.server).getLevelData().getGameTime())
  blUsed = e.server.tickCount
  if (!P || !P.back || P.back <= now) { e.player.tell(Text.of('There is no drone out from this pad. Save the flare.').gray()); return }
  P.back = now; bfSave(e.server); e.item.shrink(1); blGive(e.server, e.player, 'bottledsun:flare_flask', 1); e.player.tell(Text.of('A flare up the back end does wonders. It lands in a few seconds.').gold())
})
BlockEvents.rightClicked('bottledsun:bottle_plinth', e => {
  if (!e.server || String(e.hand) !== 'MAIN_HAND') return
  let k = String(e.item.id).replace('bottledsun:', ''), S = blGet(e.server); if (!BL.upSay[k]) return
  if (S.up[k]) { e.player.tell(Text.of('Already fitted. A second one does nothing.').gray()); return }
  S.up[k] = true; blAdv(e.player, 'fitting'); e.item.shrink(1); blSave(e.server); bfFx(e.server, e.block.pos.below(), 'minecraft:end_rod', 'minecraft:block.beacon.activate'); e.player.tell(Text.of('Fitted. ' + BL.upSay[k]).aqua())
})

// ------------------------------------------------------------------ the arrow at the bottom of the screen
const BL_ARROW = ['\u2191', '\u2197', '\u2192', '\u2198', '\u2193', '\u2199', '\u2190', '\u2196']
const blArrow = (p, T, label) => {
  let dx = T.x + 0.5 - p.x, dz = T.z + 0.5 - p.z, d = Math.hypot(dx, dz), turn = Math.atan2(-dx, dz) * 180 / Math.PI - p.getYRot(), up = T.y === null || T.y === undefined ? 0 : Math.round(T.y - p.y)
  p.setStatusMessage(Text.of(label + '  ' + BL_ARROW[((Math.round(turn / 45) % 8) + 8) % 8] + '  ' + Math.round(d) + ' m' + (Math.abs(up) > 5 ? up > 0 ? ', ' + up + ' up' : ', ' + (-up) + ' down' : '')).gold())
  return d
}
const blFlyCheck = (server, p, inSpace) => {
  let on = inSpace && !!blS.all, u = String(p.uuid); if (blFlew[u] === on) return
  blFlew[u] = on; server.runCommandSilent('attribute ' + p.username + ' neoforge:creative_flight modifier ' + (on ? 'add bottledsun:cartographer 1 add_value' : 'remove bottledsun:cartographer'))
}
PlayerEvents.respawned(e => { delete blFlew[String(e.player.uuid)] }); PlayerEvents.loggedIn(e => { delete blFlew[String(e.player.uuid)] })

// counts down in seconds, but only while somebody is there to enjoy it
const blCount = (key, first) => { let S = blS; if (S.cd[key] === undefined) S.cd[key] = first; S.cd[key]--; return S.cd[key] }

const blSecond = (server, t) => {
  let S = blGet(server), who = {}, any = false
  server.players.forEach(p => {
    let d = blDim(p), D = BL.dims[d]; if (t % 40 === 7) blFlyCheck(server, p, /^northstar:/.test(d))
    if (!D || p.isSpectator()) return
    any = true; (who[d] || (who[d] = [])).push(p)
    if (!S.met[String(p.uuid)]) {
      S.met[String(p.uuid)] = 1; blDirty = true; p.give(Item.of('bottledsun:survey_beacon', 3)); p.give('bottledsun:relay_mast')
      p.tell(Text.of('Space has work for you. /jobs is the board, /survey is the list of places to find. Three beacons and a mast, on the house.').aqua())
    }
    if (t % 100 === 7) blLook(server, p)
    if (S.chart.moon && D.k === 'moon' && t % 200 === 7) p.potionEffects.add('minecraft:haste', 260, 2, true, false)
  })
  // deliveries through barrels, wherever the mast stands
  if (t % 200 === 107 && S.masts.length && S.jobs.length) S.masts.forEach(m => { let B = blMastBox(server, m); if (B) blHand(server, m[0], server.players[0], B) })
  if (blGang && t - blGang.t > 6000) { blGang.m.forEach(m => { try { m.discard() } catch (x) { } }); blGang = null }
  if (any) {
    for (let dim in who) {
      let ps = who[dim], D = BL.dims[dim], level = server.getLevel(dim), c = S.calls[dim], near = null, nd = 1e9
      // calls
      if (c) { ps.forEach(p => { let d = Math.hypot(p.x - c.x, p.z - c.z); if (d < nd) { nd = d; near = p } }); blCallStep(server, dim, c, near, nd, t) }
      else if (blCount('call:' + dim, 240) <= 0) { S.cd['call:' + dim] = Math.round(blRnd(840, 1380) * (S.up.long_ear ? 0.5 : 1)); blCall(server, dim, blOne(ps)) }
      // the arrow: a marked place first, then the call
      if (t % 40 === 7) ps.forEach(p => {
        let T = S.track[String(p.uuid)]; if (T && T.d !== dim) T = null
        if (T) { let d = blArrow(p, T, T.l); if (d < 12 && !T.j) { delete S.track[String(p.uuid)]; blDirty = true } }
        else if (S.calls[dim]) blArrow(p, S.calls[dim], 'Distress call')
      })
      // claim jumpers from the board
      S.jobs.forEach(j => { if (j.t !== 'clear' || j.d !== dim || j.x === undefined || blAlive()) return; ps.forEach(p => { if (Math.hypot(p.x - j.x, p.z - j.z) < 26 && !blAlive()) blJump(server, level, p, { x: j.x, y: j.y === undefined ? 0 : j.y, z: j.z }, 'CLAIM JUMPERS', j.id) }) })
      if (dim === 'northstar:moon') blMoon(server, level, ps, t)
      if (dim === 'northstar:venus') blVenus(server, level, ps, t)
      if (dim === 'northstar:mars') blMars(server, level, ps, t)
    }
    let sunny = (who['northstar:earth_orbit'] || []).concat(who['northstar:mercury'] || []); if (sunny.length) blSun(server, sunny, t)
  }
  if (blDirty || t % 1200 === 7) blSave(server)
}
const blMoon = (server, level, ps, t) => {
  let dim = 'northstar:moon'
  if (blRain > 0) {
    if (t % 60 === 7) { blMeteor(server, level, blOne(ps)); blRain--; if (!blRain) ps.forEach(p => blAdv(p, 'meteor')); if (!blRain) blTell(server, dim, 'All clear. The rocks are still warm. Finders keepers.', 'green') }
    if (t % 80 === 7 && BSD.n > 0 && !blS.chart.moon) ps.forEach(p => { if (blOpen(p)) { blHurt(server, p, 1); p.setStatusMessage(Text.of('Ping. That one was gravel. Get under something.').red()) } })
    return
  }
  let n = blCount('rain', 600)
  if (n === 30) { blTitle(server, dim, 'METEOR SHOWER', 'In 30 seconds. Get a roof. Then get a pickaxe.', 'gold'); blSound(server, dim, 'minecraft:block.bell.use', 0.6) }
  if (n <= 0) { blRain = Math.min(9, 5 + Math.floor(blStage(server) / 3)); blS.cd.rain = blRnd(1300, 2100); blDirty = true }
}
const blSun = (server, ps, t) => {
  let S = blS, say = (a, b, c) => ['northstar:earth_orbit', 'northstar:mercury'].forEach(d => blTitle(server, d, a, b, c))
  if (blFlare > 0) {
    blFlare--
    if (t % 40 === 7) ps.forEach(p => {
      if (!blOpen(p)) return
      if (!S.chart.orbit) { blHurt(server, p, 1); p.setStatusMessage(Text.of('Factor 50 is not enough. Get inside.').red()) }
    })
    if (blFlare % 10 === 0) { ps.forEach(p => { if (blOpen(p) && blHandCatch(server, p)) { blCaught++; p.setStatusMessage(Text.of('Flask full. It is purring.').gold()) } }); S.masts.forEach(m => { if (m[0] === 'northstar:earth_orbit' || m[0] === 'northstar:mercury') blCaught += blCatch(server, m, 1) }) }
    if (!blFlare) { ps.forEach(p => p.tell(Text.of('The flare has passed. ' + (blCaught ? blCaught + ' flasks filled.' : 'Nothing caught. Next time put empty flasks in the barrel under a Relay Mast, out in the open.')).green())) }
    return
  }
  let n = blCount('flare', 500)
  if (n === 45) { say('SOLAR FLARE', 'In 45 seconds. Get a proper roof. Glass does not count.', 'gold'); ps.forEach(p => server.runCommandSilent('execute as ' + p.username + ' at @s run playsound minecraft:block.beacon.ambient master @s ~ ~ ~ 1 2')) }
  if (n <= 0) { blFlare = 60; blCaught = 0; S.cd.flare = blRnd(1100, 1800); blDirty = true; say('FLARE', 'Somebody left the big one on.', 'red'); if (S.up.flare_sail) { S.boost = Math.min(108, S.boost + 18); bsSay(server, 'The Flare Sail hums. Three minutes of double speed for the Intake.', 'gold') } }
}
const blVenus = (server, level, ps, t) => {
  let dim = 'northstar:venus', S = blS
  if (blStorm > 0) {
    blStorm--; if (blStorm % 4 === 0) blStrike(server, level, ps)
    if (!blStorm) blTell(server, dim, 'The storm grumbles off. ' + (blCaught ? blCaught + ' flasks filled.' : 'No flasks filled.') + ' Where it hit bare ground, look for fused ore.', 'green')
    return
  }
  let n = blCount('storm', 400)
  if (n === 20) { blTitle(server, dim, 'LIGHTNING', 'Masts with empty flasks catch it. So do people holding one.', 'yellow'); blSound(server, dim, 'minecraft:entity.lightning_bolt.thunder', 0.6) }
  if (n <= 0) { blStorm = 48; blCaught = 0; S.cd.storm = blRnd(780, 1260); blDirty = true }
}
const blMars = (server, level, ps, t) => {
  if (t % 7200 < 1200) { blDust = true; return }   // the same clock as the dust storms in 55_factory
  if (blDust) { blDust = false; ps.forEach(p => blDig(server, level, p)) }
  if (t % 40 === 7) blS.crates.forEach(c => { if (ps.some(p => Math.hypot(p.x - c[0], p.z - c[2]) < 56)) blFx(server, 'northstar:mars', 'minecraft:wax_on', c[0] + 0.5, c[1] + 2, c[2] + 0.5, '0.4 1 0.4', 6) })
}

// a finished survey switches off that planet's rule, in the same tick 55_factory applied it. Venus needs blCharted() over there, because damage cannot be taken back
const blRelief = server => { let C = blS.chart; if (C.mars || C.mercury) server.players.forEach(p => {
  let d = blDim(p); if (p.isCreative()) return
  if (C.mars && d === 'northstar:mars') { server.runCommandSilent('effect clear ' + p.username + ' minecraft:blindness'); server.runCommandSilent('effect clear ' + p.username + ' minecraft:slowness') }
  if (C.mercury && d === 'northstar:mercury') p.setRemainingFireTicks(0)
}) }
ServerEvents.tick(ev => {
  let server = ev.server, t = server.tickCount
  if (blQ.length) blWork(server)
  if (t % 100 === 0 && blGet(server).chart) blRelief(server)
  if (t % 20 !== 7) return
  // a bottled flare: one extra order unit just before each ten second round
  if (t % 200 === 187 && blGet(server).boost > 0) { let F = bfGet(server); F.allow = (F.allow || 0) + 1; blS.boost--; blDirty = true }
  try { blSecond(server, t) } catch (x) { console.error('space life: ' + x) }
})

// ------------------------------------------------------------------ recipes
ServerEvents.recipes(event => {
  const RID = id => 'bottledsun:space_life/' + id, I = i => ({ item: i })
  event.shaped('4x bottledsun:survey_beacon', [' G ', ' C ', 'T T'], { G: 'minecraft:glowstone', C: 'northstar:circuit', T: 'northstar:titanium_ingot' }).id(RID('survey_beacon'))
  event.shaped('2x bottledsun:relay_mast', [' L ', 'TCT', 'PPP'], { L: 'minecraft:lightning_rod', T: 'northstar:titanium_ingot', C: 'northstar:circuit', P: 'bottledsun:works_plating' }).id(RID('relay_mast'))
  event.shaped('4x bottledsun:flare_flask', ['GTG', 'G G', 'GGG'], { G: 'minecraft:tinted_glass', T: 'northstar:titanium_ingot' }).id(RID('flare_flask'))
  event.custom({ type: 'create:crushing', ingredients: [I('bottledsun:meteor_ore')], processing_time: 250, results: [{ id: 'northstar:raw_titanium_ore', count: 2 }, { id: 'mekanism:raw_osmium', count: 2, chance: 0.75 }, { id: 'minecraft:raw_gold', count: 2, chance: 0.5 }, { id: 'bottledsun:helium3', chance: 0.12 }, { id: 'minecraft:diamond', chance: 0.06 }] }).id(RID('meteorite'))
  // a flare cooks helium straight out of Moon dust
  event.custom({ type: 'create:mixing', ingredients: [I('bottledsun:flare_flask_full'), I('northstar:moon_sand'), I('northstar:moon_sand'), I('northstar:moon_sand'), I('northstar:moon_sand')], results: [{ id: 'bottledsun:helium3', count: 3 }, { id: 'bottledsun:flare_flask' }] }).id(RID('flare_helium'))
})
