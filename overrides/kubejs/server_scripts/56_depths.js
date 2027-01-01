// Bottled Sun: the Deep, the Underworks and the Crater. How you get there, what each place does to you, and the machines that keep you alive.
// Everything runs on a slow clock: players in these worlds are checked every 2 seconds, machines every 10.
const BD = {
  deep: 'bottledsun:deep', under: 'bottledsun:underworks', crater: 'bottledsun:crater', home: 'minecraft:overworld', sea: 300,
  gate: { 'bottledsun:dive_bell': 'bottledsun:deep', 'bottledsun:pit_cage': 'bottledsun:underworks', 'bottledsun:crater_gate': 'bottledsun:crater' },
  back: { 'bottledsun:deep': 'bottledsun:dive_bell', 'bottledsun:underworks': 'bottledsun:pit_cage', 'bottledsun:crater': 'bottledsun:crater_gate' },
  // how deep a suit is rated, best match wins
  suits: [[/mekasuit_helmet/, 320], [/martian_steel_space_suit_helmet/, 240], [/netherite_diving_helmet/, 190], [/scuba_mask|iron_space_suit_helmet/, 130], [/diving_helmet/, 80]],
  cool: { 'bottledsun:coolant_cell': 18, 'minecraft:blue_ice': 30, 'minecraft:packed_ice': 12, 'minecraft:ice': 3, 'minecraft:snow_block': 2 },   // rounds of 10 seconds
  // how deep a block can go as part of a submarine, in blocks. Everything that isn't here stops at hullCap, and Create: Deep Seas' own machines at hullOwn.
  // The sea finds the weakest block, so things that go through a wall hold as much as the best plating
  hullCap: 80, hullOwn: 400,
  hulls: {
    180: ['bottledsun:hull_plating', 'bottledsun:hull_glass', 'bottledsun:hull_light'],
    400: ['bottledsun:alloy_plating', 'bottledsun:alloy_glass', 'minecraft:iron_door', 'minecraft:iron_trapdoor', 'create:shaft', 'create:cogwheel', 'create:large_cogwheel', 'create:andesite_encased_shaft', 'create:brass_encased_shaft',
      'create:andesite_encased_cogwheel', 'create:brass_encased_cogwheel', 'create:andesite_encased_large_cogwheel', 'create:brass_encased_large_cogwheel', 'create:gearbox', 'create:fluid_pipe', 'create:encased_fluid_pipe', 'create:glass_fluid_pipe',
      'create:mechanical_pump', 'create:fluid_valve', 'simulated:docking_connector'],
    80: ['create_submarine:iron_pressurizer', 'create_submarine:copper_pressurizer']   // their own pressurised glass would hold 700. Hull Glass does that job here
  },
  plate: { 'create:iron_sheet': 1, 'sta:steel_sheet': 3, 'cgs:steel_sheet': 3, 'tfmg:heavy_plate': 4, 'bottledsun:pressure_alloy': 12 },
  hello: {
    'bottledsun:deep': ['THE DEEP', 'Revision Five was built down here, where the sea could cool it.', ['Pressure crushes you past your suit\'s rating. Watch the depth line in the corner.', 'Stay near the bell to breathe. A Habitat Core makes a dry place of your own.', 'The good ore is further down.']],
    'bottledsun:underworks': ['THE UNDERWORKS', 'Halden sealed these levels. Revision Three is still warm.', ['The heat builds up. Water, Coolant Cells and Coolant Posts bring it down.', 'The lower you go, the faster it climbs, and the better the ore.', 'Lost Machines come apart into useful bits.']],
    'bottledsun:crater': ['THE CRATER', 'Revision Eight worked for eleven seconds.', ['Hazmat gear or a MekaSuit, all four pieces, or the glow gets in.', 'You weigh very little here. Now and then you weigh nothing.', 'If you fall off, something throws you back to the gate.']]
  }
}
let bdRec = null, bdHeat = {}, bdRad = {}, bdFight = null, bdLast = {}
const bdGet = server => { if (!bdRec) { try { bdRec = JSON.parse(String(server.persistentData.getString('bsdepth') || '{}')) } catch (x) { bdRec = {} } ;['m', 'homes', 'pads', 'seen', 'maps'].forEach(k => { if (!bdRec[k]) bdRec[k] = {} }); if (!bdRec.notes) bdRec.notes = [] } return bdRec }
// submarines people build. Create: Deep Seas keeps them dry and breaks them; our own jar asks it about that (DeepSeas.java), and looks at the hulls it doesn't look after (DryHull.java)
const bdLoad = name => { try { return Java.loadClass('works.halden.sub.' + name) } catch (x) { console.warn('Bottled Sun: no ' + name + ', ' + x); return null } }
const bdShip = bdLoad('DryHull'), bdSea = bdLoad('DeepSeas')
// dry: in a room with a running Oxygen Diffuser. core: shut in, with a Habitat Core on board. old: shut in, and nothing keeps the sea out, like a submarine from before 2.5
const bdHull = p => bdSea && bdSea.dry(p) ? 'dry' : !bdShip || !bdShip.dry(p) ? '' : bdShip.carries(p, 'bottledsun:habitat_core', 8) ? 'core' : bdSea && bdSea.here() ? 'old' : ''
const bdRateHulls = () => {
  if (!bdSea || !bdSea.here() || bdSea.rated('minecraft:netherite_block') <= BD.hullCap && bdSea.rated('bottledsun:alloy_plating') === 400) return   // already done
  let list = []; for (let d in BD.hulls) BD.hulls[d].forEach(id => list.push(id + '=' + d))
  console.info('Bottled Sun: rated ' + bdSea.rateHulls(BD.hullCap, BD.hullOwn, list.join(',')) + ' blocks for submarine hulls')
}
ServerEvents.loaded(e => { bdOut = {}; bdWarn = {}; bdRateHulls() })
// time to get out. Says its piece once, counts down in the corner, and doesn't start again until `rest` seconds later. Gives the seconds left
let bdOut = {}, bdWarn = {}
const bdTime = (p, key, t, secs, rest, lines) => {
  let k = key + p.uuid, w = bdWarn[k]
  if (!w || t >= w.again) { w = bdWarn[k] = { until: t + secs * 20, again: t + (secs + rest) * 20 }; lines.forEach((s, i) => p.tell(i ? Text.of(s).gold() : Text.of(s).red())) }
  return Math.max(0, Math.ceil((w.until - t) / 20))
}
const bdSave = server => { if (bdRec) server.persistentData.putString('bsdepth', JSON.stringify(bdRec)) }
ServerEvents.loaded(e => { bdRec = null; bdHeat = {}; bdRad = {}; bdFight = null; bdLast = {} })
const bdDim = p => String(p.level.dimension)
const bdBlk = (level, x, y, z) => String(BIR.BLOCK.getKey(level.getBlockState(new BPos(x, y, z)).getBlock()))
const bdSet = (level, x, y, z, id) => level.getBlock(new BPos(x, y, z)).set(id)
const bdCmd = (server, dim, s) => server.runCommandSilent('execute in ' + dim + ' run ' + s)

// ------------------------------------------------------------------ getting there and back
const bdPad = (server, dim, px, pz) => {
  let D = bdGet(server), level = server.getLevel(dim), list = D.pads[dim] || (D.pads[dim] = []), best = null, bd = 80
  list.forEach(q => { let d = Math.hypot(q[0] - px, q[2] - pz); if (d < bd && bdBlk(level, q[0], q[1], q[2]) === BD.back[dim]) { bd = d; best = q } })
  if (best) return best
  let x = px, z = pz, y = 0
  if (dim === BD.crater) { x = 150; z = 0; for (let r = 0; r < 12 && !y; r++) { let cx = 150 - r * 6; level.getChunk(cx >> 4, 0); for (let h = 150; h > 20; h--) if (bdBlk(level, cx, h, 0) !== 'minecraft:air') { y = h + 1; x = cx; break } } if (!y) y = 90 }
  else if (dim === BD.deep) { level.getChunk(x >> 4, z >> 4); let h = BD.sea - 14; while (h > BD.sea - 42 && /water|kelp|seagrass|^minecraft:air$/.test(bdBlk(level, x, h, z))) h--; y = h + 1 }
  else {
    // look for a proper cavern to arrive in, not a cupboard: a dry floor with twelve blocks of air over it
    for (let r = 0; r <= 5 && !y; r++) for (let i = -r; i <= r && !y; i++) for (let j = -r; j <= r && !y; j++) {
      if (Math.max(Math.abs(i), Math.abs(j)) !== r) continue
      let cx = px + i * 16, cz = pz + j * 16, air = 0; level.getChunk(cx >> 4, cz >> 4)
      for (let h = 150; h > 44 && !y; h--) { let id = bdBlk(level, cx, h, cz); if (id === 'minecraft:air' || id === 'minecraft:cave_air') air++; else { if (air >= 12 && !/lava|water|magma/.test(id)) { y = h + 1; x = cx; z = cz } air = 0 } }
    }
    if (!y) y = 80
  }
  // the pad: 7 wide, lit, with the way home in the middle
  let F = dim === BD.deep ? 'bottledsun:hull_plating' : dim === BD.under ? 'bottledsun:rust_plating' : 'bottledsun:works_plating', L = dim === BD.deep ? 'bottledsun:hull_light' : 'bottledsun:works_lamp'
  for (let a = -3; a <= 3; a++) for (let b = -3; b <= 3; b++) {
    if (Math.abs(a) === 3 && Math.abs(b) === 3) continue
    bdSet(level, x + a, y - 1, z + b, Math.abs(a) === 2 && Math.abs(b) === 2 ? L : (a + b) % 2 ? F : dim === BD.under ? 'bottledsun:rust_grille' : F)
    for (let c = 0; c < 4; c++) { let id = bdBlk(level, x + a, y + c, z + b); if (id !== 'minecraft:air' && id !== 'minecraft:water') bdSet(level, x + a, y + c, z + b, dim === BD.deep ? 'minecraft:water' : 'minecraft:air') }
  }
  bdSet(level, x, y, z, BD.back[dim]); let q = [x, y, z]; list.push(q); bdSave(server); return q
}
const bdNear = (server, dim, p) => { let best = null, bd = 1e9; (bdGet(server).pads[dim] || []).forEach(q => { let d = Math.hypot(q[0] - p.x, q[2] - p.z); if (d < bd) { bd = d; best = q } }); return best }
const bdGo = (server, p, dim, x, y, z) => { bdHeat[p.uuid] = 0; bdRad[p.uuid] = 0; p.stopRiding(); bdCmd(server, dim, 'tp ' + p.username + ' ' + (x + 0.5) + ' ' + y + ' ' + (z + 1.5)); bdCmd(server, dim, 'playsound minecraft:block.respawn_anchor.deplete master ' + p.username + ' ' + x + ' ' + y + ' ' + z + ' 1 0.6') }
const bdHome = (server, p) => {
  let h = bdGet(server).homes[p.uuid], s = server.getLevel(BD.home).getSharedSpawnPos()
  if (h) bdGo(server, p, BD.home, h[0], h[1], h[2]); else bdGo(server, p, BD.home, s.getX(), s.getY() + 1, s.getZ())
}
const bdArrive = (server, p, dim) => {
  let D = bdGet(server), H = BD.hello[dim]; if (D.seen[dim + p.uuid]) return
  D.seen[dim + p.uuid] = true; bdSave(server)
  server.scheduleInTicks(30, () => {
    bsTitleTo(p, H[0], H[1], 'aqua')
    H[2].forEach(s => p.tell(Text.of(s).aqua())); if (BD_MAP[dim]) bdMap(server, p, dim)
  })
}
const BD_MAP = { 'bottledsun:deep': 'map_deep', 'bottledsun:underworks': 'map_underworks' }
const bdMap = (server, p, dim) => { server.runCommandSilent('execute as ' + p.username + ' at @s run loot give @s loot bottledsun:gameplay/' + BD_MAP[dim]); p.tell(Text.of('You find a chart pinned to the frame. Something large is marked on it. (Sneak and right-click here for a new one: 1 token.)').gold()) }
for (let k in BD.gate) {
  let id = k, dim = BD.gate[k]
  BlockEvents.rightClicked(id, e => {
    if (String(e.hand) !== 'MAIN_HAND' || !e.server) return
    let p = e.player, s = e.server, here = String(e.level.dimension), D = bdGet(s), b = e.block
    if (here === dim) {
      if (p.isShiftKeyDown() && BD_MAP[dim]) { if (p.inventory.count('bottledsun:works_token') < 1) { p.tell(Text.of('Charts cost 1 Works Token. The printer is coin operated.').red()); return } bfPay(p, 'bottledsun:works_token', 1); bdMap(s, p, dim); return }
      bdHome(s, p); e.cancel(); return
    }
    if (here !== BD.home) { p.tell(Text.of('This only works from the Overworld.').gray()); return }
    if (dim === BD.deep) {
      let wet = false; [[1, 0, 0], [-1, 0, 0], [0, 0, 1], [0, 0, -1], [0, -1, 0], [0, 1, 0]].forEach(o => { if (/water/.test(bdBlk(e.level, b.x + o[0], b.y + o[1], b.z + o[2]))) wet = true })
      if (!wet) { p.tell(Text.of('A diving bell needs water. Put it next to some.').red()); return }
      if (!bdRate(p)) { p.tell(Text.of('Your hat will not keep the sea out. Wear a diving helmet or any sealed suit first.').red()); return }
    }
    if (dim === BD.under && b.y > 0) { p.tell(Text.of('The cable is not that long. Put the cage below Y 0.').red()); return }
    D.homes[p.uuid] = [Math.floor(p.x), Math.floor(p.y), Math.floor(p.z) - 1]; bdSave(s)
    let q = bdPad(s, dim, b.x, b.z); bdGo(s, p, dim, q[0], q[1], q[2]); bdArrive(s, p, dim); e.cancel()
  })
  BlockEvents.broken(id, e => { if (String(e.level.dimension) !== BD.home && !(e.player && e.player.isCreative())) { if (e.player) e.player.setStatusMessage(Text.of('Bolted down. It is your way home, so that is probably for the best.').gold()); e.cancel() } })
}

// ------------------------------------------------------------------ suits
const bdRate = p => {
  let id = String(p.headArmorItem.id), r = 0
  for (let i = 0; i < BD.suits.length && !r; i++) if (BD.suits[i][0].test(id)) r = BD.suits[i][1]
  return r ? r + (p.inventory.count('bottledsun:pressure_liner') > 0 ? 140 : 0) : 0
}
const bdHaz = p => { let n = 0; ['head', 'chest', 'legs', 'feet'].forEach(s => { let a = p.getItemBySlot(s); if (a && /hazmat|mekasuit/.test(String(a.id))) n++ }); return n }
const bdMeter = (p, t, v, c) => p.sendData('bottledsun_meter', { t: t, v: Math.round(v), c: c })
const bdHurt = (server, p, n, why) => { if (!BSD.combat) n += 2;   // peaceful worlds heal you as you go
  server.runCommandSilent('damage ' + p.username + ' ' + n + ' minecraft:' + why) }
const bdFx = (p, id, s, a) => p.potionEffects.add('minecraft:' + id, s * 20, a || 0, true, false)
const bdSafe = (server, dim, id, x, y, z, r) => { let D = bdGet(server); for (let k in D.m) { let m = D.m[k]; if (m.id === id && m.dim === dim && m.hp > 0 && Math.hypot(m.x - x, m.y + 1 - y, m.z - z) <= r) return m } return null }

const bdPlayers = (server, t) => server.players.forEach(p => {
  let dim = bdDim(p), was = bdLast[p.uuid]
  if (was !== dim) { bdLast[p.uuid] = dim; if (was === BD.crater || !was && dim !== BD.crater) server.runCommandSilent('attribute ' + p.username + ' minecraft:generic.gravity modifier remove bottledsun:crater'); if (was && BD.back[was]) bdMeter(p, '', 0, 0) }
  if (!BD.back[dim] || p.isSpectator()) return
  let calm = p.isCreative(), pad = bdNear(server, dim, p), atPad = pad && Math.hypot(pad[0] - p.x, pad[1] - p.y, pad[2] - p.z) < 9
  if (dim === BD.deep) {
    let depth = Math.max(0, Math.round(BD.sea - p.y)), v = p.vehicle, sub = v && String(v.type) === 'haldensub:submarine', dry = bdSafe(server, dim, 'bottledsun:habitat_core', p.x, p.y, p.z, 8.5), R = Math.max(30, bdRate(p))
    // a submarine you built yourself
    let hull = sub || dry ? '' : bdHull(p), left = 0
    if (hull === 'dry') {
      bdOut[p.uuid] = t; let hr = bdSea.rating(p), hk = hr > 0 ? depth / hr : 0
      bdMeter(p, hr > 0 ? 'Hull ' + depth + ' / ' + hr + ' m' : 'Hull holding, ' + depth + ' m', hr > 0 ? Math.min(100, hk * 100) : 100, hk > 1 ? 0xFF4B4B : hk > 0.85 ? 0xFFB84D : 0x7CE3E3); return
    }
    if (hull === 'core') { bdFx(p, 'water_breathing', 12); bdMeter(p, 'Habitat Core holding, ' + depth + ' m', 100, 0x7CE3E3); return }
    if (hull === 'old' && !calm && !atPad && (left = bdTime(p, 'old', t, 90, 1200, ['This submarine has no air supply, so the sea is coming in. You have 90 seconds.', 'Submarines need an Oxygen Diffuser with oxygen in it now. Go up, or put a Habitat Core on board to keep the pressure off.'])) > 0) {
      bdFx(p, 'water_breathing', 12); bdMeter(p, 'No air supply: ' + left + ' s', left / 0.9, 0xFFB84D); return
    }
    if (atPad || dry || sub) { bdFx(p, 'water_breathing', 12); if (!sub) bdMeter(p, dry ? 'Habitat ' + Math.round(dry.hp) + '%' : 'Depth ' + depth + ' m', dry ? dry.hp : 0, 0x7CE3E3); else bdMeter(p, '', 0, 0); return }
    let k = depth / R; bdMeter(p, 'Depth ' + depth + ' / ' + R + ' m', Math.min(100, k * 100), k > 1 ? 0xFF4B4B : k > 0.85 ? 0xFFB84D : 0x7CC8FF)
    if (calm) return
    // out of a dry hull a moment ago and too deep for the suit: a hatch, or a wall that gave way
    if (k > 1 && bdOut[p.uuid] !== undefined && t - bdOut[p.uuid] <= 600 && (left = bdTime(p, 'out', t, 20, 300, ['You are out of the hull at ' + depth + ' m, and your suit is rated to ' + R + ' m. You have 20 seconds.', 'Get back in a dry room or swim up.'])) > 0) {
      bdFx(p, 'water_breathing', 4); bdMeter(p, 'Too deep: ' + left + ' s', left * 5, 0xFF4B4B); return
    }
    if (k > 1) { bdHurt(server, p, Math.min(8, 1 + Math.floor((depth - R) / 20)), 'generic'); bdFx(p, 'mining_fatigue', 4); if (t % 80 === 0) server.runCommandSilent('execute at ' + p.username + ' run playsound minecraft:block.iron_door.close master ' + p.username + ' ~ ~ ~ 1 0.5') }
    else if (k > 0.85 && t % 120 === 0) p.setStatusMessage(Text.of('Your helmet creaks. It is rated to ' + R + ' metres.').gold())
  } else if (dim === BD.under) {
    let h = bdHeat[p.uuid] || 0, post = bdSafe(server, dim, 'bottledsun:coolant_post', p.x, p.y, p.z, 16)
    if (post || atPad) h -= 8
    else if (p.isInWater()) h -= 12
    else { let g = [0.45, 0.7, 0.9, 1.1][BSD.n]; if (p.y < 60) g *= 1.6; if (p.y < 34) g *= 1.6; if (/mekasuit|netherite_diving|space_suit/.test(String(p.headArmorItem.id))) g *= 0.4; if (p.isOnFire()) g += 4; h += g }
    if (h > 80 && !calm && p.inventory.count('bottledsun:coolant_cell') > 0) { bfPay(p, 'bottledsun:coolant_cell', 1); h -= 60; p.setStatusMessage(Text.of('Coolant Cell used. Bliss.').aqua()); server.runCommandSilent('execute at ' + p.username + ' run playsound minecraft:block.fire.extinguish master ' + p.username + ' ~ ~ ~ 0.6 1.4') }
    h = Math.max(0, Math.min(100, h)); bdHeat[p.uuid] = h
    bdMeter(p, h > 70 ? 'Heat: get cool!' : post ? 'Cool air' : 'Heat', h, h > 80 ? 0xFF4B4B : h > 50 ? 0xFF9A3D : 0xFFD25A)
    if (calm) return
    if (h >= 100) { bdHurt(server, p, 2, 'hot_floor'); bdFx(p, 'slowness', 4) } else if (h > 70) bdFx(p, 'weakness', 4)
  } else {
    server.runCommandSilent('attribute ' + p.username + ' minecraft:generic.gravity modifier add bottledsun:crater -0.052 add_value')
    if (p.y < 4) { let q = pad || [150, 90, 0]; bdGo(server, p, dim, q[0], q[1], q[2]); bdFx(p, 'slow_falling', 5); p.tell(Text.of('Something throws you back. Even the hole does not want you.').lightPurple()); return }
    let r = bdRad[p.uuid] || 0, haz = bdHaz(p); r = Math.max(0, Math.min(100, r + (atPad ? -10 : haz >= 4 ? -3 : (4 - haz) * [0.3, 0.5, 0.6, 0.8][BSD.n]))); bdRad[p.uuid] = r
    bdMeter(p, haz >= 4 ? 'Dose: suit sealed' : 'Dose: ' + (4 - haz) + ' gap' + (haz === 3 ? '' : 's') + ' in your suit', r, r > 70 ? 0xFF4BD8 : 0xC79BFF)
    if (calm) return
    if (r >= 100) bdHurt(server, p, 2, 'magic'); else if (r > 60) bdFx(p, 'nausea', 5)
    let swell = t % 3600; if (swell === 3400) p.setStatusMessage(Text.of('The ground lets go in ten seconds. Hold something.').lightPurple()); if (swell < 40 && t > 3600 && !atPad) { bdFx(p, 'levitation', 4, 1); server.scheduleInTicks(85, () => { try { bdFx(p, 'slow_falling', 12) } catch (x) { } }) }
  }
})

// ------------------------------------------------------------------ machines: Habitat Cores and Coolant Posts
const BD_SHELL = (() => { let o = []; for (let x = -7; x <= 7; x++) for (let y = -3; y <= 7; y++) for (let z = -7; z <= 7; z++) { let d = Math.sqrt(x * x + y * y + z * z); if (y === -3 ? d < 7.5 : d >= 6.5 && d < 7.5) o.push([x, y, z, y < 0 || x === 0 || z === 0 || y === 4 ? 'hull_plating' : 'hull_glass']) } o.sort((a, b) => a[1] - b[1]); return o })()
const BD_IN = (() => { let o = []; for (let y = 6; y >= -2; y--) for (let x = -6; x <= 6; x++) for (let z = -6; z <= 6; z++) if (Math.sqrt(x * x + y * y + z * z) < 6.5) o.push([x, y, z]); return o })()
const bdLamp = (level, m) => [[4, -3, 4], [-4, -3, 4], [4, -3, -4], [-4, -3, -4]].forEach(o => bdSet(level, m.x + o[0], m.y + 1 + o[1], m.z + o[2], 'bottledsun:hull_light'))
const bdHabitat = (server, level, m) => {
  let pos = new BPos(m.x, m.y, m.z), box = level.getBlockEntity(pos); if (!box || !box.getContainerSize) return
  let have = bfCount([box]), depth = Math.max(0, BD.sea - m.y), oy = m.y + 1, spare = 0, sum = () => { let s = 0; for (let id in BD.plate) s += (have[id] || 0) * BD.plate[id]; return s }, eat = n => { if (sum() < n) return false; for (let id in BD.plate) while (n > 0 && have[id] > 0) { bfTake([box], id, 1); have[id]--; n -= BD.plate[id] } spare = -n; return true }
  if (!m.built) {
    let pts = 0; for (let id in BD.plate) pts += (have[id] || 0) * BD.plate[id]
    if (pts < 96) { m.wait = 96 - pts; return }
    eat(96); m.built = 1; m.hp = 100; m.store = 6; m.wait = 0
    BD_SHELL.forEach((c, i) => { if (i % 24 === 0) server.scheduleInTicks(2 + i / 6, () => { for (let j = i; j < Math.min(BD_SHELL.length, i + 24); j++) bdShellAt(level, m, oy, BD_SHELL[j]); if (i % 96 === 0) bdCmd(server, m.dim, 'playsound minecraft:block.anvil.land block @a ' + m.x + ' ' + m.y + ' ' + m.z + ' 0.5 1.6') }) })
    server.scheduleInTicks(20 + Math.ceil(BD_SHELL.length / 6), () => { bdDry(level, m, oy); bdLamp(level, m); bdDoor(server, m, oy) })
    return
  }
  // upkeep: deeper water leans harder
  if (m.hp <= 0) { if (eat(24)) { m.hp = 10; m.store = 1 + spare } else m.store = 0 }
  m.store = (m.store || 0) - (1 + depth / 80) / 6
  if (m.store <= 0) { if (m.hp > 0 && eat(1)) m.store = 1 + spare; else m.store = 0 }
  if (m.store > 0) {
    m.hp = Math.min(100, m.hp + 12); let fixed = 0
    for (let i = 0; i < BD_SHELL.length && fixed < 24; i++) { let c = BD_SHELL[i]; if (/^minecraft:(water|air|bubble_column)$/.test(bdBlk(level, m.x + c[0], oy + c[1], m.z + c[2]))) { bdShellAt(level, m, oy, c); fixed++ } }
    if (fixed) bdDoor(server, m, oy)
    bdDry(level, m, oy)
  } else {
    m.hp = Math.max(0, m.hp - [4, 8, 12, 16][BSD.n])
    if (m.hp < 60) { let c = BD_SHELL[Math.floor(Math.random() * BD_SHELL.length)]; if (c[1] > -3 && bdBlk(level, m.x + c[0], oy + c[1], m.z + c[2]) === 'bottledsun:hull_glass') { bdSet(level, m.x + c[0], oy + c[1], m.z + c[2], 'minecraft:water'); bdCmd(server, m.dim, 'playsound minecraft:block.glass.break block @a ' + m.x + ' ' + m.y + ' ' + m.z + ' 2 0.6') } }
    server.players.forEach(p => { if (bdDim(p) === m.dim && Math.hypot(p.x - m.x, p.z - m.z) < 12) p.setStatusMessage(Text.of(m.hp > 0 ? 'The Habitat Core is out of plate. The walls are at ' + Math.round(m.hp) + '%.' : 'The dome has failed. Feed the core 24 sheets to start it again.').red()) })
  }
}
const bdShellAt = (level, m, oy, c) => {
  if (c[2] === 7 && c[0] === 0 && (c[1] === -2 || c[1] === -1)) return   // the door
  let st = level.getBlockState(new BPos(m.x + c[0], oy + c[1], m.z + c[2])); if (st.isAir() || st.canBeReplaced()) bdSet(level, m.x + c[0], oy + c[1], m.z + c[2], 'bottledsun:' + c[3])
}
const bdDry = (level, m, oy) => BD_IN.forEach(c => { let q = new BPos(m.x + c[0], oy + c[1], m.z + c[2]), id = String(BIR.BLOCK.getKey(level.getBlockState(q).getBlock())); if (/^minecraft:(water|bubble_column|seagrass|tall_seagrass|kelp|kelp_plant)$/.test(id)) level.getBlock(q).set('minecraft:air') })
const bdDoor = (server, m, oy) => { let x = m.x, z = m.z + 7; if (/door/.test(bdBlk(server.getLevel(m.dim), x, oy - 2, z))) return; bdCmd(server, m.dim, 'setblock ' + x + ' ' + (oy - 2) + ' ' + z + ' minecraft:waxed_copper_door[facing=south,half=lower]'); bdCmd(server, m.dim, 'setblock ' + x + ' ' + (oy - 1) + ' ' + z + ' minecraft:waxed_copper_door[facing=south,half=upper]') }
const bdPost = (server, level, m) => {
  let box = level.getBlockEntity(new BPos(m.x, m.y, m.z)); if (!box || !box.getContainerSize) return
  if (m.store > 0) { m.store--; m.hp = 100; if (Math.random() < 0.5) bdCmd(server, m.dim, 'particle minecraft:snowflake ' + (m.x + 0.5) + ' ' + (m.y + 2.4) + ' ' + (m.z + 0.5) + ' 0.6 0.4 0.6 0.03 12'); return }
  let have = bfCount([box]); for (let id in BD.cool) if (have[id] > 0) { bfTake([box], id, 1); m.store = BD.cool[id]; m.hp = 100; return }
  m.hp = 0
}
const bdReg = (server, id, dim, x, y, z) => { let D = bdGet(server), k = dim + '/' + x + ',' + y + ',' + z; if (!D.m[k]) { D.m[k] = { id: id, dim: dim, x: x, y: y, z: z, hp: 0, store: 0, built: 0 }; bdSave(server) } return D.m[k] }
;['bottledsun:habitat_core', 'bottledsun:coolant_post'].forEach(id => {
  let hab = id === 'bottledsun:habitat_core', dim = hab ? BD.deep : BD.under
  let look = e => {
    let p = e.player, b = e.block, d = String(e.level.dimension); if (!p || !e.server) return
    if (d !== dim) { p.tell(Text.of(hab ? 'This belongs in the Deep.' : 'This belongs in the Underworks.').gray()); return }
    if (bdBlk(e.level, b.x, b.y - 1, b.z) !== 'minecraft:barrel') { p.tell(Text.of('It needs a barrel directly underneath.').red()); return }
    let m = bdReg(e.server, id, dim, b.x, b.y - 1, b.z)
    if (hab) p.tell(Text.of(m.built ? 'Dome at ' + Math.round(m.hp) + '%. It eats about ' + Math.max(1, Math.round((1 + Math.max(0, BD.sea - b.y) / 80) * 10)) + ' iron sheets every ten minutes here. Steel lasts three times longer.' : 'Put 96 iron sheets (or 32 steel) in the barrel. The dome is 15 wide and builds itself.').aqua())
    else p.tell(Text.of(m.hp > 0 ? 'Running. Cool air for 16 blocks.' : 'Out of coolant. It takes Coolant Cells, snow blocks or any ice.').aqua())
  }
  BlockEvents.placed(id, look); BlockEvents.rightClicked(id, e => { if (String(e.hand) === 'MAIN_HAND') { look(e); if (e.server && !e.player.isShiftKeyDown()) e.cancel() } })
})
const bdMachines = server => {
  let D = bdGet(server)
  for (let k in D.m) {
    let m = D.m[k], level = server.getLevel(m.dim); if (!level || !level.hasChunk(m.x >> 4, m.z >> 4)) continue
    if (bdBlk(level, m.x, m.y + 1, m.z) !== m.id) { delete D.m[k]; continue }
    try { if (m.id === 'bottledsun:habitat_core') bdHabitat(server, level, m); else bdPost(server, level, m) } catch (x) { console.error('Bottled Sun ' + m.id + ': ' + x) }
  }
  bdSave(server)
}

// ------------------------------------------------------------------ dying far from home: the Recovery Team bills you
const BD_RESCUE = /^(bottledsun:(deep|underworks|crater|long_dark)|northstar:)/
EntityEvents.death(e => {
  let p = e.entity; if (!p.isPlayer || !p.isPlayer() || !e.server || BSD.n >= 3 || !BD_RESCUE.test(bdDim(p))) return
  let fee = Math.min(p.inventory.count('bottledsun:works_token'), [0, 3, 8][BSD.n]); if (fee > 0) bfPay(p, 'bottledsun:works_token', fee)
  p.setHealth(p.getMaxHealth()); p.setRemainingFireTicks(0); p.removeAllEffects(); e.server.scheduleInTicks(1, () => { if (bdDim(p) === 'bottledsun:long_dark') bkHome(e.server, p); else bdHome(e.server, p); bdFx(p, 'weakness', BSD.n >= 2 ? 300 : 60); bdFx(p, 'slow_falling', 10) })
  p.tell(Text.of('The Halden Recovery Team drags you home, pockets and all.' + (fee ? ' They invoice you ' + fee + ' tokens.' : ' This one is on the house.')).gold()); e.cancel()
})

// ------------------------------------------------------------------ small tools
ItemEvents.rightClicked('bottledsun:sea_scooter', e => {
  let p = e.player; if (!e.server) return
  if (!p.isInWater()) { p.setStatusMessage(Text.of('It wants water.').gray()); return }
  let a = p.getLookAngle(), v = p.getDeltaMovement(), s = Math.hypot(v.x(), v.y(), v.z()); if (s < 1.1) p.push(a.x() * 0.55, a.y() * 0.55, a.z() * 0.55)
  p.hurtMarked = true; bdFx(p, 'dolphins_grace', 2)
  if (Math.random() < 0.35) { let d = e.item.getDamageValue() + 1; if (d >= e.item.getMaxDamage()) e.item.shrink(1); else e.item.setDamageValue(d) }
  e.server.runCommandSilent('execute at ' + p.username + ' run particle minecraft:bubble ~ ~0.6 ~ 0.3 0.3 0.3 0.05 6')
})

// ------------------------------------------------------------------ the notes, and what they add up to
;[3, 5, 7, 8].forEach(n => PlayerEvents.inventoryChanged('bottledsun:notes_' + n, e => {
  let s = e.player.server; if (!s) return
  let D = bdGet(s); if (D.notes.indexOf(n) >= 0) return
  D.notes.push(n); bdSave(s); bsSay(s, 'Revision ' + n + ' is on file. ' + D.notes.length + ' of 4 found. (/notes prints a copy if you lose it.)', 'gold')
}))
ServerEvents.basicPublicCommand('notes', e => {
  let p = e.player, D = bdGet(e.server), n = parseInt(String(e.input || '').trim()); if (!p) return
  if (D.notes.indexOf(n) >= 0) { if (p.inventory.count('bottledsun:works_token') < 2) { p.tell(Text.of('Copies are 2 Works Tokens.').red()); return } bfPay(p, 'bottledsun:works_token', 2); p.give('bottledsun:notes_' + n); return }
  ;[[3, 'the Underworks, in the boiler room'], [5, 'the Deep, in the big laboratory'], [7, 'the orbital station'], [8, 'the Crater, beside Revision Eight']].forEach(x => { let have = D.notes.indexOf(x[0]) >= 0; p.tell(Text.of('  Revision ' + x[0] + ': ' + (have ? 'on file [copy, 2 tokens]' : 'missing. Last seen in ' + x[1] + '.')).color(have ? 'green' : 'gray').clickRunCommand('/notes ' + x[0])) })
})
// Revision Eight wakes up when you touch it. Stay alive (or just stay calm) through three pulses
// the core hangs in a cage of glass, so touching the glass next to it counts too
BlockEvents.rightClicked('bottledsun:crater_glass', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server || String(e.level.dimension) !== BD.crater) return
  let b = e.block; for (let x = -2; x <= 2; x++) for (let y = -2; y <= 3; y++) for (let z = -2; z <= 2; z++) if (bdBlk(e.level, b.x + x, b.y + y, b.z + z) === 'bottledsun:revision_core') { bdTouch(e.server, e.player, { x: b.x + x, y: b.y + y, z: b.z + z }); e.cancel() }
})
BlockEvents.rightClicked('bottledsun:revision_core', e => { if (String(e.hand) === 'MAIN_HAND' && e.server) bdTouch(e.server, e.player, e.block) })
const bdTouch = (s, p, at) => {
  let D = bdGet(s), miss = [3, 5, 7, 8].filter(n => D.notes.indexOf(n) < 0)
  if (D.plan) { p.tell(Text.of('It is quiet now. It got what it wanted: somebody read it properly.').lightPurple()); if (p.inventory.count('bottledsun:rev10_plan') < 1) p.give('bottledsun:rev10_plan'); return }
  if (miss.length) { p.tell(Text.of('It is still running, just. You cannot tell what went wrong without the notes from Revision ' + miss.join(', ') + '. (/notes)').lightPurple()); return }
  if (bdFight) { p.tell(Text.of('It is already awake.').lightPurple()); return }
  bdFight = { x: at.x, y: at.y, z: at.z, wave: 0, next: s.tickCount + 60, m: [], calm: bsPeace(s.getLevel(BD.home)) }
  bsTitle(s, 'REVISION EIGHT', bdFight.calm ? 'Stay close. Let it finish its sentence.' : 'It remembers the staff.', 'light_purple')
}
const BD_ECHO = ['Echo of the Foreman', 'Echo of Payroll', 'Echo of Dave, Again', 'Echo of the Safety Officer', 'Echo of Whoever Had the Fork', 'Echo of an Apprentice', 'Echo of the Night Watch', 'Echo of Somebody Important']
const bdCore = (server, t) => {
  let f = bdFight; if (!f || t < f.next) return
  let level = server.getLevel(BD.crater), near = null; server.players.forEach(p => { if (bdDim(p) === BD.crater && Math.hypot(p.x - f.x, p.y - f.y, p.z - f.z) < 40) near = p })
  if (!near) { f.m.forEach(m => { try { m.discard() } catch (x) { } }); bdFight = null; bsSay(server, 'Revision Eight goes back to sleep. Touch it again when you are ready.', 'light_purple'); return }
  f.m = f.m.filter(m => { try { return m.isAlive() } catch (x) { return false } })
  if (f.m.length && t < f.next + 1800) return
  if (f.wave >= 3) {
    bdFight = null; let D = bdGet(server); D.plan = true; bdSave(server)
    server.players.forEach(p => { if (bdDim(p) === BD.crater) p.give('bottledsun:rev10_plan') })
    bdCmd(server, BD.crater, 'particle minecraft:end_rod ' + f.x + ' ' + (f.y + 1) + ' ' + f.z + ' 2 3 2 0.2 200'); bsTitle(server, 'REVISION 10', 'The jar was only the prototype.', 'gold')
    server.runCommandSilent('execute as @a at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 1 0.8'); bsSay(server, 'You finally see it. The sun was never going in the jar. The jar has to go round the sun.', 'gold'); return
  }
  f.wave++; f.next = t + (f.calm ? 400 : 200)
  bdCmd(server, BD.crater, 'particle minecraft:sonic_boom ' + f.x + ' ' + (f.y + 1) + ' ' + f.z + ' 1 1 1 0 6'); bdCmd(server, BD.crater, 'playsound minecraft:entity.warden.sonic_boom master @a ' + f.x + ' ' + f.y + ' ' + f.z + ' 3 0.7')
  server.players.forEach(p => { if (bdDim(p) === BD.crater) { bdFx(p, 'levitation', 2, 1); server.scheduleInTicks(45, () => { try { bdFx(p, 'slow_falling', 8) } catch (x) { } }) } })
  if (f.calm) { bsSay(server, ['It says: too hot. We read you, Three.', 'It says: too deep, too high. Noted.', 'It says: too close. And then, quietly: nearly.'][f.wave - 1], 'light_purple'); return }
  let n = Math.min(14, Math.round((3 + f.wave * 2) * BSD.count))
  for (let i = 0; i < n; i++) {
    let a = Math.PI * 2 * i / n, x = f.x + Math.cos(a) * 10, z = f.z + Math.sin(a) * 10, y = f.y + 6; while (y > f.y - 8 && level.getBlockState(new BPos(Math.floor(x), Math.floor(y) - 1, Math.floor(z))).isAir()) y--
    let id = f.wave === 3 && i % 4 === 0 ? 'minecraft:wither_skeleton' : i % 3 === 2 ? 'minecraft:stray' : 'minecraft:husk', m = level.createEntity(id); if (!m) continue
    m.setPosition(x, y, z); m.setCustomName(Text.of(BD_ECHO[Math.floor(Math.random() * BD_ECHO.length)]).lightPurple()); m.setHeadArmorItem(Item.of('minecraft:golden_helmet')); if (id === 'minecraft:stray') m.setMainHandItem(Item.of('minecraft:bow')); else m.setMainHandItem(Item.of('minecraft:golden_axe'))
    try { let h = m.getAttribute(Attr.MAX_HEALTH); h.setBaseValue(24 + f.wave * 8 + BSD.hp * 2); m.setHealth(m.getMaxHealth()); m.getAttribute(Attr.FOLLOW_RANGE).setBaseValue(48) } catch (x) { }
    m.potionEffects.add('minecraft:glowing', 999999, 0, false, false); m.potionEffects.add('minecraft:slow_falling', 999999, 0, false, false); m.setPersistenceRequired(); m.persistentData.putBoolean('bdEcho', true); m.spawn(); try { m.setTarget(near) } catch (x) { } f.m.push(m)
  }
}
EntityEvents.spawned(e => { if (e.entity.persistentData && e.entity.persistentData.getBoolean('bdEcho') && !bdFight) e.entity.discard() })

ServerEvents.tick(ev => {
  let s = ev.server, t = s.tickCount
  if (t % 40 === 20) { bdPlayers(s, t - t % 40); if (bdFight) bdCore(s, t) }
  if (t % 200 === 60) { bdMachines(s); bdRateHulls() }
})
// one line for the HUD between the first ending and the swarm
const bdGoal = server => {
  let D = bdGet(server), st = bsData(server).getInt('stage')
  if (st < 9 || D.plan) return ''
  let miss = [3, 5, 7].filter(n => D.notes.indexOf(n) < 0)
  if (st < 10) return ''
  return miss.length ? 'Find the notes: Revision ' + miss.join(', ') : !Object.keys(D.seen).some(k => k.indexOf(BD.crater) === 0) ? 'Build the Crater Gate' : D.notes.indexOf(8) < 0 ? 'Crater: find the notes beside Revision Eight' : 'Crater: touch Revision Eight'
}
