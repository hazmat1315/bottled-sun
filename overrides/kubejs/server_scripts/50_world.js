// Bottled Sun: smog, waste, raids. The factory changes the world and the world answers back.
const BSW = {
  // smog per minute from a running block
  emit: {
    'create:blaze_burner': 1, 'minecraft:furnace': 0.3, 'minecraft:blast_furnace': 0.4, 'minecraft:smoker': 0.2, 'ae2:vibration_chamber': 0.8,
    'tfmg:coke_oven': 0.5, 'tfmg:blast_furnace_output': 6, 'tfmg:blast_stove': 0.5, 'tfmg:steel_distillation_controller': 4, 'tfmg:firebox': 1, 'tfmg:exhaust': 1.5, 'tfmg:flarestack': 3,
    'tfmg:regular_engine': 2, 'tfmg:turbine_engine': 3, 'tfmg:large_engine': 4, 'tfmg:simple_large_engine': 4,
    'createdieselgenerators:diesel_engine': 1.5, 'createdieselgenerators:large_diesel_engine': 2, 'createdieselgenerators:huge_diesel_engine': 4, 'createdieselgenerators:distillation_tank': 0.5, 'createdieselgenerators:burner': 1,
    'mekanismgenerators:heat_generator': 1.5, 'mekanismgenerators:gas_burning_generator': 1.5, 'northstar:combustion_engine': 2, 'create:steam_engine': 0
  },
  // radioactivity that draws irradiated attackers
  waste: { 'sta:nuclear_waste_drum': 1, 'sta:corium': 30, 'mekanism:radioactive_waste_barrel': 2 },
  levels: [0, 40, 110, 240, 450],
  names: ['Clear skies', 'Hazy', 'Smoggy', 'Choking', 'Pea Souper'],
  colours: ['green', 'yellow', 'gold', 'red', 'dark_red'],
  radius: 4,
  masks: ['createbigcannons:gas_mask', 'sta:hazmat_hood', 'create:copper_diving_helmet', 'create:netherite_diving_helmet', 'mekanism:scuba_mask', 'mekanism:hazmat_mask', 'mekanism:mekasuit_helmet', 'northstar:iron_space_suit_helmet', 'northstar:martian_steel_space_suit_helmet'],
  cores: ['andesite_core', 'brass_core', 'deep_core', 'pressure_core', 'logic_core', 'fissile_core', 'critical_core', 'plasma_core']
}
const BIR = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries')
const BPos = Java.loadClass('net.minecraft.core.BlockPos')
const HMap = Java.loadClass('net.minecraft.world.level.levelgen.Heightmap$Types')
const Attr = Java.loadClass('net.minecraft.world.entity.ai.attributes.Attributes')
let bsChunks = {}   // chunk key -> {e, w, scrub:[pos], x, z, t}
let bsRaiders = []  // live raid entities
let bsStep = 0

const bsData = server => {
  let d = server.persistentData
  if (!d.contains('bs')) d.put('bs', { smog: 0.0, waste: 0.0, threat: 0.0, stage: 0, raids: 0, sun: 0 })
  return d.getCompound('bs')
}
const bsLevel = smog => { let l = 0; for (let i = 0; i < 5; i++) if (smog >= BSW.levels[i]) l = i; return l }
const bsSay = (server, text, colour) => server.players.forEach(p => p.tell(Text.of(text).color(colour || 'gray')))
// drawn by title_and_hud.js, because the game's own titles run off the screen when they are long
const bsTitleTo = (p, a, b, c) => p.sendData('bottledsun_title', { a: String(a), b: String(b || ''), c: String(c || 'gold') })
const bsTitle = (server, a, b, c) => {
  server.players.forEach(p => bsTitleTo(p, a, b, c))
}

// ------------------------------------------------------------------ scanning (one chunk per player per tick, so it costs next to nothing)
const bsScan = (level, cx, cz, tick) => {
  if (!level.hasChunk(cx, cz)) return
  let e = 0, w = 0, scrub = [], by = {}
  level.getChunk(cx, cz).getBlockEntities().forEach((pos, be) => {
    let st = be.getBlockState(), id = String(BIR.BLOCK.getKey(st.getBlock()))
    let v = BSW.emit[id]
    if (id === 'minecraft:barrel') {
      let up = String(BIR.BLOCK.getKey(level.getBlockState(pos.above()).getBlock()))
      if (up === 'bottledsun:smog_scrubber') scrub.push(pos.immutable())
      else if (BSF_MACH.indexOf(up) >= 0) bsMach[pos.getX() + ',' + pos.getY() + ',' + pos.getZ()] = { id: up, pos: pos.immutable() }
    } else if (v) {
      let on = true, s = String(st)
      if (s.indexOf('lit=false') >= 0 || s.indexOf('blaze=none') >= 0 || s.indexOf('blaze=smouldering') >= 0) on = false
      if (on && be.getSpeed) { try { on = Math.abs(be.getSpeed()) > 0 } catch (x) { } }
      if (on) { let q = s.indexOf('blaze=seething') >= 0 ? v * 1.5 : v; e += q; by[id] = (by[id] || 0) + q }
    } else if (BSW.waste[id]) w += BSW.waste[id]
    else if (id === 'mekanismgenerators:fusion_reactor_controller') {
      try { if (be.getMultiblock().isBurning()) level.server.players.forEach(p => { if (p.level === level && p.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()) < 16384) p.unlockAdvancement('bottledsun:small_sun') }) } catch (x) { if (tick % 200 === 0) console.warn('fusion check: ' + x) }
    }
  })
  if (e || w || scrub.length) bsChunks[cx + ',' + cz] = { e: e, w: w, by: by, scrub: scrub, x: cx * 16 + 8, z: cz * 16 + 8, t: tick }
  else delete bsChunks[cx + ',' + cz]
}

ServerEvents.tick(ev => {
  let server = ev.server, t = server.tickCount
  let over = server.getLevel('minecraft:overworld')
  bsStep++
  server.players.forEach(p => {
    if (p.level !== over || p.isSpectator()) return
    let R = BSW.radius, W = R * 2 + 1, i = bsStep % (W * W)
    bsScan(over, (p.blockPosition().getX() >> 4) + (i % W) - R, (p.blockPosition().getZ() >> 4) + Math.floor(i / W) - R, t)
  })
  if (t % 200 === 0) bsMinute(server, over, t, 200 / 1200)
  if (t % 40 === 0) bsHerd(server, over, t)
  if (t % 200 === 100) bsEnding(server)
  if (t % 200 === 0) bfRound(server, over, 200 / 1200)
  if (t % 100 === 0) { bsBreathe(server, over); bfWorlds(server, t); let F = bfGet(server); server.players.forEach(p => bfFly(p, F)) }
})

// how fast the next attack builds. Before the first ending it is your smoke; after it, they can see the light
const BS_FASTEST = 3   // threat a minute. A raid needs 30, so there are always ten minutes to build something
const bsGain = (server, d, lvl, w) => {
  let st = d.getInt('stage'), g = d.getInt('sun') > 0 ? 1 + 0.2 * Math.max(0, st - 9) + Math.min(1, w * 0.02) : [0, 1, 1.7, 2.6, 3.8][lvl] + Math.min(1.5, w * 0.03)
  if (typeof bcRaidFactor !== 'undefined') { try { g *= bcRaidFactor(server) } catch (x) { } }
  return g
}
const bsMinute = (server, over, t, dt) => {
  let d = bsData(server), e = 0, w = 0, hub = null, best = 0
  for (let k in bsChunks) {
    let c = bsChunks[k]
    if (t - c.t > 2400) { delete bsChunks[k]; continue }
    e += c.e; w += c.w
    if (c.e + c.w > best) { best = c.e + c.w; hub = c }
    // scrubbers: a barrel of carbon filters under each one
    c.scrub.forEach(pos => {
      if (!over.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) return
      let box = over.getBlockEntity(pos)
      if (!box || !box.getContainerSize) return
      for (let i = 0; i < box.getContainerSize(); i++) {
        if (String(BIR.ITEM.getKey(box.getItem(i).getItem())) === 'bottledsun:carbon_filter') {
          e -= bfGet(server).up.moon ? 12 : 6
          if (Math.random() < dt / 5) box.removeItem(i, 1)   // one filter lasts about five minutes
          over.spawnParticles('minecraft:cloud', true, pos.getX() + 0.5, pos.getY() + 2.2, pos.getZ() + 0.5, 0.2, 0.3, 0.2, 6, 0.02)
          break
        }
      }
    })
  }
  if (typeof bcFallout !== 'undefined') w += bcFallout(server)
  if (hub) { d.putInt('hx', hub.x); d.putInt('hz', hub.z); d.putBoolean('hub', true) }
  let sun = d.getInt('sun') > 0
  let smog = d.getDouble('smog'), before = bsLevel(smog)
  smog = Math.max(0, smog + (Math.max(-6, e) * BSD.smog - smog * 0.05) * dt)
  if (sun) smog = Math.max(0, smog - 60 * dt)   // the Bottle keeps the sky clean for good
  d.putDouble('smog', smog); d.putDouble('waste', w)
  let lvl = bsLevel(smog)
  if (lvl !== before) bsSay(server, lvl > before ? (bsPeace(over) ? ['', 'The air has a taste now. That is probably you.', 'Your factory has weather. The hills have shut their windows.', 'You cannot see the hills. They have rung to ask if you are all right.', 'Visibility: no. The post is being delivered by smell.'] : ['', 'The air has a taste now. That is probably you.', 'Your factory has weather. People in the hills are starting to notice.', 'You cannot see the hills. The hills can see you.', 'Visibility: no. Every angry thing for miles knows exactly where you live.'])[lvl] : 'The air is clearing: ' + BSW.names[lvl] + '.', BSW.colours[lvl])
  // combat off: nobody attacks a smoky factory, so a clean one is thanked instead
  let day = Math.floor(over.getLevelData().getDayTime() / 24000)
  if (d.getInt('clearDay') !== day) {
    d.putInt('clearDay', day)
    if (!BSD.combat && !sun && d.getInt('stage') >= 1 && lvl === 0) { let n = 1 + Math.floor(d.getInt('stage') / 3); server.players.forEach(p => p.give(Item.of('bottledsun:works_token', n))); bsSay(server, 'The Parish Council thanks you for a clear morning. ' + n + (n > 1 ? ' tokens.' : ' token.'), 'green') }
  }
  // who is watching
  let stage0 = d.getInt('stage'), gain0 = stage0 < 1 || bsPeace(over) || (!sun && d.getBoolean('siege')) || (sun && !d.getBoolean('siege')) ? 0 : Math.min(BS_FASTEST, bsGain(server, d, lvl, w) * BSD.raid), goal = bfGoal(server)
  let eta = gain0 > 0 ? Math.ceil((30 - d.getDouble('threat')) / gain0) : -1
  server.players.forEach(p => {
    let tag = { air: p.persistentData.getInt('bsAir'), goal: p.persistentData.getBoolean('bsNoGoal') ? '' : goal, eta: eta, smog: lvl, waste: Math.round(w), threat: Math.round(Math.min(100, d.getDouble('threat') * 100 / 30)), raid: bsRaiders.length, sun: sun, calm: bsPeace(over) || sun && !d.getBoolean('siege'), diff: BSD.name }
    p.sendData('bottledsun_hud', tag)
  })
  if (sun && !d.getBoolean('siege')) return
  // the finale: three waves on a saved clock, so quitting or changing world never skips one
  if (!sun && d.getBoolean('siege')) {
    if (d.getInt('wave') >= 3 || bsPeace(over)) return
    let q = null; server.players.forEach(x => { if (x.level === over && !x.isSpectator()) q = x })
    if (!q) return
    let left = d.getDouble('waveIn') - dt * 60
    if (left <= 0) { let n = d.getInt('wave'); bsWave(server, over, q, 0.8 + n * 0.35); d.putInt('wave', n + 1); left = 120 }
    d.putDouble('waveIn', left); return
  }
  if (bsPeace(over)) return
  let stage = d.getInt('stage')
  if (stage < 1 || server.players.size() === 0) return
  let gain = bsGain(server, d, lvl, w)
  if (gain <= 0 || bsRaiders.length > 0) return
  let threat = d.getDouble('threat') + Math.min(BS_FASTEST, gain * BSD.raid) * dt
  let p0 = server.players[0]
  if (threat >= 30) {
    threat = 30
    let p = null; server.players.forEach(q => { if (q.level === over && !q.isSpectator() && !q.isCreative() && (!d.getBoolean('hub') || Math.hypot(d.getInt('hx') - q.x, d.getInt('hz') - q.z) < 160)) p = q })
    if (p && !bsHorn) bsWarn(server, over, p)
  }
  d.putDouble('threat', threat)
}

// ------------------------------------------------------------------ raids
const bsRoster = stage => {
  let r = [['minecraft:zombie', 5], ['minecraft:spider', 2]]
  if (stage >= 2) r.push(['minecraft:skeleton', 3], ['minecraft:husk', 2])
  if (stage >= 3) r.push(['minecraft:creeper', 2], ['minecraft:pillager', 3])
  if (stage >= 4) r.push(['minecraft:vindicator', 2], ['minecraft:cave_spider', 2])
  if (stage >= 5) r.push(['minecraft:ravager', 0.6], ['minecraft:stray', 2])
  if (stage >= 6) r.push(['mutantmonsters:mutant_zombie', 0.35], ['minecraft:witch', 1])
  if (stage >= 7) r.push(['mutantmonsters:mutant_skeleton', 0.35], ['minecraft:wither_skeleton', 2])
  if (stage >= 9 && typeof BC_ROSTER_LATE !== 'undefined') for (let n = 9; n <= stage; n++) (BC_ROSTER_LATE[n] || []).forEach(x => r.push(x))
  return r
}
const bsPick = r => { let s = 0; r.forEach(x => s += x[1]); let n = Math.random() * s; for (let i = 0; i < r.length; i++) { n -= r[i][1]; if (n <= 0) return r[i][0] } return r[0][0] }
const BS_TAUNT = ['The previous shift is coming back. HR sent them.', 'Surprise inspection. They did not bring clipboards.', 'A delegation has concerns about your air quality.', 'Someone left the gate open. It was you. In 1987.', 'The neighbours have formed a committee.', 'Somebody has brought a petition. And axes.']
let bsHorn = false
const bsPeace = over => !BSD.combat || String(over.getDifficulty()) === 'PEACEFUL'
const bsWarn = (server, over, p) => {
  bsHorn = true
  let d = bsData(server), n = d.getInt('raids') + 1
  d.putInt('raids', n)
  bsTitle(server, 'SHIFT CHANGE', BS_TAUNT[Math.floor(Math.random() * BS_TAUNT.length)], 'red')
  server.runCommandSilent('execute as @a at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 64 1')
  let mars = bfGet(server).up.mars
  bsSay(server, 'Attack ' + n + ' in ' + (mars ? 90 : 30) + ' seconds. Man the guns.', 'red')
  let id = p.uuid
  server.scheduleInTicks(mars ? 1800 : 600, () => {
    bsHorn = false; let D = bsData(server), sn = D.getInt('sun'), q = null
    server.players.forEach(x => { if (String(x.uuid) === String(id)) q = x })
    if (!q || q.level !== over || bsPeace(over) || sn === 1 || (sn < 1 && D.getBoolean('siege'))) return
    if (D.getBoolean('hub') && Math.hypot(D.getInt('hx') - q.x, D.getInt('hz') - q.z) >= 160) return
    D.putDouble('threat', 0); bsWave(server, over, q, 1)
  })
}
const bsTrack = (server, m, hx, hz) => {
  let u = String(m.uuid), r = null; bsRaiders.forEach(x => { if (x.u === u) r = x })
  if (r) { r.m = m; r.hx = hx; r.hz = hz } else bsRaiders.push({ u: u, m: m, x: m.x, z: m.z, n: 0, born: server.tickCount, hx: hx, hz: hz })
}
// raiders saved with the world are picked up again when it loads
EntityEvents.spawned(e => { let m = e.entity; if (m.persistentData && m.persistentData.getBoolean('bsRaid') && e.server) bsTrack(e.server, m, Math.floor(m.x), Math.floor(m.z)) })
ServerEvents.loaded(e => { bsRaiders = []; bsChunks = {}; bsHorn = false; e.server.runCommandSilent('bossbar remove bottledsun:raid') })
const bsWave = (server, over, p, scale) => {
  let d = bsData(server), stage = d.getInt('stage'), lvl = bsLevel(d.getDouble('smog'))
  let bx = p.x, bz = p.z
  if (d.getBoolean('hub') && Math.hypot(d.getInt('hx') - p.x, d.getInt('hz') - p.z) < 96) { bx = d.getInt('hx'); bz = d.getInt('hz') }
  let count = Math.min(40, Math.round((3 + Math.min(stage, 9) * 1.6 + lvl * 1.2) * BSD.count * scale * (bfGet(server).up.mars ? 0.75 : 1) * (typeof bcCountFactor !== 'undefined' ? bcCountFactor(server) : 1))), roster = bsRoster(stage)
  let ang = Math.random() * Math.PI * 2
  for (let k = 0; k < 24 && Math.hypot(bx + Math.cos(ang) * 50 - p.x, bz + Math.sin(ang) * 50 - p.z) > 80; k++) ang = Math.random() * Math.PI * 2
  let hot = Math.min(0.6, d.getDouble('waste') * 0.04)
  for (let i = 0; i < count; i++) {
    // look for a loaded spot, creeping closer and wider if the edge of the world is not there yet
    let x = 0, z = 0, found = false
    for (let tr = 0; tr < 10 && !found; tr++) {
      let a = ang + (Math.random() - 0.5) * (0.9 + tr * 0.3), dist = Math.max(24, 38 - tr * 2) + Math.random() * 12
      x = Math.floor(bx + Math.cos(a) * dist); z = Math.floor(bz + Math.sin(a) * dist); found = over.hasChunk(x >> 4, z >> 4)
    }
    if (!found) continue
    let y = over.getHeight(HMap.MOTION_BLOCKING_NO_LEAVES, x, z)
    let id = bsPick(roster), m = over.createEntity(id)
    if (!m) continue
    m.setPosition(x + 0.5, y + 0.2, z + 0.5)
    m.persistentData.putBoolean('bsRaid', true)
    m.setPersistenceRequired()
    try {
      let fr = m.getAttribute(Attr.FOLLOW_RANGE); if (fr) fr.setBaseValue(96)
      let more = BSD.hp + Math.max(0, stage - 8) * [4, 7, 10, 14][BSD.n]; if (more > 0) { let h = m.getAttribute(Attr.MAX_HEALTH); h.setBaseValue(h.getBaseValue() + more); m.setHealth(m.getMaxHealth()) }
    } catch (x) { }
    if (/zombie|skeleton|husk|stray|pillager/.test(id) && id.indexOf('mutant') < 0) {
      let tier = stage >= 10 ? 'netherite' : stage >= 6 ? 'diamond' : stage >= 4 ? 'iron' : stage >= 2 ? 'chainmail' : 'leather'
      m.setHeadArmorItem(Item.of('minecraft:' + tier + '_helmet')); m.setDropChance('head', 0)
      if (stage >= 3 && Math.random() < 0.5) { m.setChestArmorItem(Item.of('minecraft:' + tier + '_chestplate')); m.setDropChance('chest', 0) }
      if (/zombie|husk/.test(id) && Math.random() < 0.6) { m.setMainHandItem(Item.of(stage >= 5 ? 'minecraft:diamond_axe' : stage >= 3 ? 'minecraft:iron_axe' : 'minecraft:stone_pickaxe')); m.setDropChance('mainhand', 0) }
      if (id === 'minecraft:pillager') m.setMainHandItem(Item.of('minecraft:crossbow'))
      if (id === 'minecraft:skeleton' || id === 'minecraft:stray') m.setMainHandItem(Item.of('minecraft:bow'))
    }
    if (id === 'minecraft:vindicator') m.setMainHandItem(Item.of('minecraft:iron_axe'))
    if (id === 'minecraft:illusioner') m.setMainHandItem(Item.of('minecraft:bow'))
    if (id === 'minecraft:wither_skeleton') { m.setMainHandItem(Item.of('minecraft:stone_sword')); m.setDropChance('mainhand', 0) }
    if (Math.random() < hot) {   // your waste made these
      m.persistentData.putBoolean('bsHot', true); m.setCustomName(Text.of('Irradiated').green())
      m.potionEffects.add('minecraft:glowing', 999999, 0, false, false); m.potionEffects.add('minecraft:strength', 999999, 0, false, false); m.potionEffects.add('minecraft:regeneration', 999999, 0, false, false)
    }
    m.spawn(); bsTrack(server, m, bx, bz)
    try { m.setTarget(p) } catch (x) { }
  }
  if (!bsRaiders.length) return
  d.putInt('kills', 0); d.putInt('due', bsRaiders.length)
  server.runCommandSilent('bossbar add bottledsun:raid "The Night Shift"'); server.runCommandSilent('bossbar set bottledsun:raid color red')
  server.runCommandSilent('bossbar set bottledsun:raid max ' + Math.max(1, bsRaiders.length)); server.runCommandSilent('bossbar set bottledsun:raid players @a')
}
let bsSwept = false
const bsHerd = (server, over, t) => {
  if (!bsSwept) { bsSwept = true; try { over.getEntities().forEach(m => { if (m.persistentData && m.persistentData.getBoolean('bsRaid')) bsTrack(server, m, Math.floor(m.x), Math.floor(m.z)) }) } catch (x) { console.warn('raid sweep: ' + x) } }
  if (!bsRaiders.length) return
  bsRaiders.forEach(r => { if (t - r.born >= 9600 && r.m.isAlive()) r.m.discard() })
  bsRaiders = bsRaiders.filter(r => r.m.isAlive() && !r.m.isRemoved() && t - r.born < 9600)
  server.runCommandSilent('bossbar set bottledsun:raid value ' + bsRaiders.length)
  bsRaiders.forEach(r => {
    let m = r.m, tgt = null
    try { tgt = m.getTarget() } catch (x) { }
    if (!tgt || !tgt.isAlive()) {
      let near = null, nd = 4096
      server.players.forEach(p => { if (p.level === over && !p.isCreative() && !p.isSpectator()) { let q = p.distanceToSqr(m); if (q < nd) { nd = q; near = p } } })
      if (near) m.setTarget(near)
      else { try { m.getNavigation().moveTo(r.hx, over.getHeight(HMap.MOTION_BLOCKING_NO_LEAVES, r.hx, r.hz), r.hz, 1.1) } catch (x) { } }
    }
    let moved = Math.hypot(m.x - r.x, m.z - r.z); r.x = m.x; r.z = m.z
    r.n = moved < 0.6 ? r.n + 1 : 0
    // Hard and above: stuck raiders go through the wall. They never break machines or anything that holds items.
    if (BSD.breakHard > 0 && r.n >= 2 && tgt && !/skeleton|pillager|creeper|spider|witch/.test(String(m.type))) {
      let dx = tgt.x - m.x, dz = tgt.z - m.z, l = Math.max(0.01, Math.hypot(dx, dz))
      let fx = Math.floor(m.x + dx / l), fz = Math.floor(m.z + dz / l), fy = Math.floor(m.y)
      for (let h = 0; h < 2; h++) {
        let bp = new BPos(fx, fy + h, fz), st = over.getBlockState(bp), hard = st.getDestroySpeed(over, bp)
        if (!st.isAir() && hard >= 0 && hard <= BSD.breakHard && !over.getBlockEntity(bp)) { over.destroyBlock(bp, true); break }
      }
      r.n = 0
    }
  })
  if (!bsRaiders.length) {
    server.runCommandSilent('bossbar remove bottledsun:raid')
    let d = bsData(server), due = d.getInt('due'), won = due > 0 && d.getInt('kills') * 2 >= due
    d.putInt('due', 0)
    if (!won) { if (due > 0) bsSay(server, 'They got bored and went home. No bonus for that.', 'gray'); return }
    bsTitle(server, 'SHIFT OVER', 'Clock out. Mop up. Count the sheep.', 'green')
    let tok = 2 + Math.floor(d.getInt('stage') / 2) + BSD.n + Math.max(0, d.getInt('stage') - 8)
    server.players.forEach(p => { if (p.level === over) p.give(Item.of('bottledsun:works_token', tok)) })
  }
}
EntityEvents.death(e => {
  let m = e.entity
  if (!m.persistentData || !m.persistentData.getBoolean('bsRaid') || !e.server) return
  let D = bsData(e.server); D.putInt('kills', D.getInt('kills') + 1)
  m.block.popItem(Item.of('bottledsun:salvage', 1 + Math.floor(Math.random() * 3)))
  if (m.persistentData.getBoolean('bsHot') && Math.random() < 0.4) m.block.popItem(Item.of('sta:nuclear_waste', 1 + Math.floor(Math.random() * 3)))
})
// raid creepers hurt people, not machines. Hard and above may still open a wall
LevelEvents.afterExplosion(e => {
  let m = e.exploder
  if (!m || !m.persistentData || !m.persistentData.getBoolean('bsRaid')) return
  if (BSD.breakHard <= 0) { e.removeAllAffectedBlocks(); return }
  e.getAffectedBlocks().forEach(b => { let h = e.level.getBlockState(b.pos).getDestroySpeed(e.level, b.pos); if (e.level.getBlockEntity(b.pos) || h > BSD.breakHard) e.removeAffectedBlock(b) })
})

// ------------------------------------------------------------------ breathing it in
const bsBreathe = (server, over) => {
  let d = bsData(server), lvl = bsLevel(d.getDouble('smog'))
  if (BSD.n === 0 || lvl < (BSD.n >= 2 ? 3 : 4)) return
  server.players.forEach(p => {
    if (p.level !== over || p.isCreative() || p.isSpectator() || !over.canSeeSky(p.blockPosition().above())) return
    if (BSW.masks.indexOf(String(p.headArmorItem.id)) >= 0) return
    p.potionEffects.add('minecraft:weakness', 160, 0, true, false)
    if (lvl >= 4 && BSD.n >= 2) p.potionEffects.add('minecraft:slowness', 160, 0, true, false)
    if (lvl >= 4 && BSD.n >= 3) p.potionEffects.add('minecraft:poison', 60, 0, true, false)
  })
}

// ------------------------------------------------------------------ progress: holding a core is proof you made it
const bsStage = (server, n) => {
  let d = bsData(server)
  if (n > d.getInt('stage')) {
    d.putInt('stage', n)
    if (!BSD.combat) bsCalmQuests(server)
    if (n <= 8) { bsTitle(server, 'CHAPTER ' + n + ' DONE', 'The ' + BSF.coreNames[n - 1] + ' works.', 'gold'); server.runCommandSilent('execute as @a at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 0.7 1') }
    if (n > 1) bsSay(server, BSD.combat ? 'The valley noticed your progress. Expect better dressed visitors.' : 'The valley noticed your progress. Somebody clapped.', 'gold')
  }
}
PlayerEvents.inventoryChanged('bottledsun:seal_9', e => { if (e.player.server && bsData(e.player.server).getInt('sun') > 0) { let s = e.player.server; bsStage(s, 10); let d = bsData(s); if (d.getInt('sun') === 1 && !d.getBoolean('noencore') && !bsPeace(s.getLevel('minecraft:overworld'))) { d.putInt('sun', 2); d.putBoolean('siege', true); d.putDouble('threat', 0); bsSay(s, 'The night shift has unionised, retrained and bought better boots. They are back. (/encore sends them home.)', 'red') } } })
PlayerEvents.inventoryChanged('bottledsun:rev10_plan', e => { if (e.player.server && bdGet(e.player.server).plan) bsStage(e.player.server, 11) })
BSW.cores.forEach((c, i) => PlayerEvents.inventoryChanged('bottledsun:' + c, e => { if (e.player.server) bsStage(e.player.server, i + 1) }))

// combat off: every quest that asks for a kill is handed over, signed by HR
// each at about the stage where you could have done it, same order as the file
const BS_HR = [1, 1, 1, 3, 4, 2, 5, 6, 7, 6]
const bsCalmQuests = s => {
  let L = []; try { let j = JsonIO.read('kubejs/config/bottledsun_kills.json'); if (j) j.quests.forEach(q => L.push(String(q))) } catch (x) { }
  s.scheduleInTicks(60, () => {
    let st = bsData(s).getInt('stage')
    s.players.forEach(p => L.forEach((q, i) => {
      if (st < (BS_HR[i] || 1) || p.persistentData.getBoolean('bsHR' + i)) return
      p.persistentData.putBoolean('bsHR' + i, true); s.runCommandSilent('ftbquests change_progress ' + p.username + ' complete ' + q)
    }))
  })
}
PlayerEvents.loggedIn(e => {
  let s = e.server, d = bsData(s)
  s.runCommandSilent('gamerule naturalRegeneration ' + BSD.regen)
  if (!BSD.combat) { s.runCommandSilent('difficulty peaceful'); d.putBoolean('calm', true); bsCalmQuests(s) }
  else if (d.getBoolean('calm') || !bsPeace(s.getLevel('minecraft:overworld'))) { s.runCommandSilent('difficulty ' + ['easy', 'normal', 'hard', 'hard'][BSD.n])
    if (d.getBoolean('calm') && d.getInt('stage') >= 10 && d.getInt('sun') === 1 && !d.getBoolean('noencore')) { d.putInt('sun', 2); d.putBoolean('siege', true); d.putDouble('threat', 0); bsSay(s, 'Combat is back on, and so is the night shift. (/encore sends them home.)', 'red') }
    d.putBoolean('calm', false)
  }
  if (!e.player.persistentData.getBoolean('bsMet')) {
    e.player.persistentData.putBoolean('bsMet', true)
    e.player.give('ftbquests:book')
    e.player.tell(Text.of('Halden Works, day one. Open the book. Mind the crater.').gold())
  }
  e.player.tell(Text.of('Difficulty: ' + BSD.name + (BSD.combat ? '' : ', combat off') + '. Change it on the title screen. Type /smog for an air report, or /smog hide to get it off your screen.').gray())
})
ServerEvents.basicPublicCommand('smog', e => {
  let want = String(e.input || '').trim().toLowerCase(), pick = ['auto', 'hide', 'show'].indexOf(want)
  if (want && e.player) {
    if (pick < 0) { e.respond(Text.of('Try /smog hide, /smog show or /smog auto.').gray()); return }
    e.player.persistentData.putInt('bsAir', pick)
    e.respond(Text.of(['The smog line shows up only when there is smog.', 'The smog line is hidden. You still get warned about raids.', 'The smog line is always on.'][pick]).gray()); return
  }
  let d = bsData(e.server), l = bsLevel(d.getDouble('smog'))
  e.respond(Text.of('Air: ' + BSW.names[l] + ' (' + Math.round(d.getDouble('smog')) + ')').color(BSW.colours[l]))
  let em = 0; for (let k in bsChunks) em += bsChunks[k].e
  e.respond(Text.of('Factory output: ' + em.toFixed(1) + ' per minute. Stored waste: ' + Math.round(d.getDouble('waste')) + ' drums or worse.').gray())
  let by = {}; for (let k in bsChunks) for (let i in bsChunks[k].by) by[i] = (by[i] || 0) + bsChunks[k].by[i]
  let top = Object.keys(by).sort((a, b) => by[b] - by[a]).slice(0, 3); if (top.length) e.respond(Text.of('Worst offenders: ' + top.map(i => Block.getBlock(i).getName().getString() + ' ' + by[i].toFixed(1)).join(', ') + '.').gray())
  let g = d.getInt('stage') < 1 || bsPeace(e.server.getLevel('minecraft:overworld')) || d.getInt('sun') === 1 ? 0 : Math.min(BS_FASTEST, bsGain(e.server, d, l, d.getDouble('waste')) * BSD.raid)
  if (g > 0) e.respond(Text.of('At this rate they arrive in about ' + Math.ceil((30 - d.getDouble('threat')) / g) + ' minutes, roughly ' + Math.min(40, Math.round((3 + Math.min(d.getInt('stage'), 9) * 1.6 + l * 1.2) * BSD.count * (bfGet(e.server).up.mars ? 0.75 : 1) * (typeof bcCountFactor !== 'undefined' ? bcCountFactor(e.server) : 1))) + ' of them.').gray())
  if (g > 0) e.respond(Text.of('Next attack: ' + Math.round(Math.min(100, d.getDouble('threat') * 100 / 30)) + '% ready. Attacks so far: ' + d.getInt('raids') + '. Stage ' + d.getInt('stage') + '.').gray())
})

// ------------------------------------------------------------------ relics: ruins contain machines you do not understand yet
const BS_RELIC = { 1: ['create:blaze_burner'], 2: ['create:brass_block', 'create:brass_casing', 'create:brass_funnel', 'create:brass_tunnel', 'create:brass_door', 'create:brass_ladder', 'create:brass_bars', 'create:crushing_wheel', 'create:mechanical_arm', 'create:elevator_pulley', 'create:elevator_contact', 'create:clockwork_bearing', 'create:rotation_speed_controller', 'create:sequenced_gearshift', 'create:smart_chute', 'create:stockpile_switch', 'create:mechanical_roller', 'create:flywheel', 'create:deployer', 'create:railway_casing', 'create:peculiar_bell', 'create:placard', 'create:mechanical_crafter', 'create:track', 'create:content_observer', 'create:display_link'] }
for (let need in BS_RELIC) {
  let n = parseInt(need), key = n === 1 ? 1 : 1
  BS_RELIC[need].forEach(id => BlockEvents.broken(id, e => {
    if (!e.player || e.player.isCreative() || !e.player.server) return
    if (bsData(e.player.server).getInt('stage') >= 1) return
    e.level.destroyBlock(e.block.pos, false)
    e.block.popItem(Item.of('bottledsun:salvage', 2))
    e.player.setStatusMessage(Text.of('Rusted solid. You salvage what you can. (Finish chapter 1 to understand these.)').gold())
    e.cancel()
  }))
}

// copycats in old ships are made of brass blocks. Same rule: not before you know what brass is
;['create:copycat_panel', 'create:copycat_step'].forEach(id => BlockEvents.broken(id, e => {
  if (!e.player || e.player.isCreative() || !e.player.server || bsData(e.player.server).getInt('stage') >= 1) return
  let be = e.block.entity, tag = be ? String(e.block.entityData) : ''
  if (!/create:brass_block/.test(tag)) return
  e.level.destroyBlock(e.block.pos, false); e.block.popItem(Item.of('bottledsun:salvage', 1))
  e.player.setStatusMessage(Text.of('Rusted solid. You salvage what you can. (Finish chapter 1 to understand these.)').gold())
  e.cancel()
}))

// ------------------------------------------------------------------ the ending
const bsIgnite = s => {   // the ignition quest
  let d = bsData(s)
  if (d.getInt('sun') > 0 || d.getBoolean('siege')) return
  d.putBoolean('siege', true)
  if (bsPeace(s.getLevel('minecraft:overworld'))) { bsTitle(s, 'FIRST LIGHT', 'The whole valley has come out to watch. Fill the jar.', 'gold'); bsSay(s, 'No pressure. Well, about two hundred atmospheres.', 'gold'); s.runCommandSilent('time set night') }
  else { bsTitle(s, 'ALL SHIFTS IN', 'They can see the light from the hills. Fill the jar.', 'gold'); bsSay(s, 'Three waves. Keep the reactor alive and keep pouring.', 'gold') }
  d.putInt('wave', 0); d.putDouble('waveIn', 60)
}
const bsFull = s => {     // the jar is full
  let d = bsData(s)
  if (d.getInt('sun') > 0) return
  d.putInt('sun', 1); d.putBoolean('siege', false); d.putDouble('threat', 0)
  d.putInt('due', 0); bsRaiders.forEach(r => { try { r.m.kill() } catch (x) { } }); bsRaiders = []; s.runCommandSilent('bossbar remove bottledsun:raid')
  s.runCommandSilent('time set day'); s.runCommandSilent('weather clear 24000')
  try { bfGrow(s, s.getLevel('minecraft:overworld')); bfSave(s) } catch (x) { console.error('bottle finale: ' + x) }
  bsTitle(s, 'LIGHTS ON', 'Halden Works, reopened.', 'gold')
  s.runCommandSilent('execute as @a at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 1 1')
  for (let i = 0; i < 12; i++) s.scheduleInTicks(20 + i * 15, () => s.runCommandSilent('execute at @a run summon minecraft:firework_rocket ~' + (Math.floor(Math.random() * 16) - 8) + ' ~1 ~' + (Math.floor(Math.random() * 16) - 8) + ' {LifeTime:25,FireworksItem:{id:"minecraft:firework_rocket",count:1,components:{"minecraft:fireworks":{explosions:[{shape:"large_ball",colors:[I;16755200,16777130],fade_colors:[I;16733440],has_trail:true}]}}}}'))
  bsSay(s, 'The smog lifts for good and the attacks stop, for now. The book has four more chapters. The jar was only the prototype.', 'gold'); bsStage(s, 9)
}
FTBQuestsEvents.completed('1907DAC9B8BBCF06', e => bsIgnite(e.server))
FTBQuestsEvents.completed('1F4B9C5BE92AF27C', e => bsFull(e.server))
// and a slow check, in case an event is ever missed. The ending is not something to miss
const bsEnding = server => {
  let d = bsData(server); if (d.getInt('sun') > 0) return
  server.players.forEach(p => { try {
    let q = FTBQuests.getServerDataFromPlayer(p)
    if (q.isCompleted('1F4B9C5BE92AF27C')) bsFull(server); else if (!d.getBoolean('siege') && q.isCompleted('1907DAC9B8BBCF06')) bsIgnite(server)
  } catch (x) { console.warn('ending check: ' + x) } })
}
ServerEvents.basicPublicCommand('encore', e => {
  let d = bsData(e.server)
  if (d.getInt('sun') < 1) { e.respond(Text.of('Finish the pack first.').red()); return }
  d.putInt('sun', d.getInt('sun') > 1 ? 1 : 2); d.putBoolean('siege', d.getInt('sun') > 1); d.putBoolean('noencore', d.getInt('sun') < 2)
  e.respond(Text.of(d.getInt('sun') > 1 ? 'The night shift has been rehired.' : 'The night shift has been let go. Again.').gold())
})
