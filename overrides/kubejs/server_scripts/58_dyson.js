// Bottled Sun: the Dyson swarm (chapter 12). Reads the swarm of the Dyson Cube Project mod once every 10 seconds and makes the world react to it.
// Saved in bsData: dyson (percent), dysonStep (events already fired), dysonNight (the half-way event), dysonDay (last morning letter)
const BY = {
  sails: [12000, 24000, 36000, 48000],   // how many sails make 100%. Multiples of 48, so packages of 8 sails and 4 beams always come out even
  full: 48000000,                        // FE a tick at 100%, the same on every difficulty
  steps: [0, 10, 25, 50, 100],           // step 1 is the first sail
  grounded: {},                          // dimension id -> true: the swarm does not hold you up there. Other scripts may add to it
  gold: 'bottledsun:bottle_light_gold',  // falls back to froglights if that block is not registered
  letters: [
    'Lower Halden Parish Council: "The mornings are 4% dimmer. We assume this is you. It is usually you."',
    'Coldpress Cricket Club: "Bad light stopped play. Could you leave the sun alone on Saturdays?"',
    'Widow Harrow: "My sunflowers do not know where to look. Kindly pick a side."',
    'A man called Terry: "Is that meant to be there?"',
    'Upper Cinder Bowls Club: "There are hexagons on the sun. We voted. We are against them."',
    'St. Gasket\'s Primary School: "Class 3 drew the sun today. It was blue with lines on. Please advise."',
    'The Ministry: "Form 88b, Obstruction of a Star, is enclosed. Return it in triplicate, by dusk. Dusk is now earlier."',
    'The Museum of Almost: "We would like the sun for our collection when you are done with it."',
    'The Greasy Sprocket: "We have renamed the beer garden the beer shade. Trade is up."',
    'Nether Wick Post Office: "Your swarm is over our roof between ten and eleven. Is it insured?"',
    'Mr. Pugh, of Wallsend: "I have complained to the sun directly. No reply. Your doing, I expect."',
    'Crater Lane Residents Association: "Last time it was the ground. Now it is the sky. What is left?"'
  ],
  thanks: [
    'Lower Halden Parish Council: "The street lamps now stay on all day, for free. Nobody can find the switch."',
    'Widow Harrow: "The sunflowers have settled down. They face your factory. I do not like it, but it is tidy."',
    'The Ministry: "We have reclassified the sun as a utility. Congratulations. Here is your share."',
    'St. Gasket\'s Primary School: "Class 3 wants to be you when they grow up. We have written to their parents."',
    'A man called Terry: "I have got used to it now."',
    'The Museum of Almost: "We are changing our name. You have ruined the theme."'
  ]
}
const byJ = (() => {
  try { return { S: Java.loadClass('com.buuz135.dysoncubeproject.world.DysonSphereProgressSavedData'), C: Java.loadClass('com.buuz135.dysoncubeproject.Config') } }
  catch (e) { console.warn('Dyson classes are not available, using advancements instead: ' + e); return null }
})()
let byLast = null, bySeen = [], byWarned = false

const byScale = () => { if (byJ) try { byJ.C.MAX_SOLAR_PANELS = BY.sails[BSD.n]; byJ.C.POWER_PER_SAIL = Math.round(BY.full / BY.sails[BSD.n]) } catch (e) { if (!byWarned) { byWarned = true; console.warn('Dyson scale: ' + e) } } }
ServerEvents.loaded(e => { byLast = null; bySeen = []; byScale() })

// the biggest swarm in the world counts. Costs a few field reads
const byRead = server => {
  let r = { sails: 0, beams: 0, max: BY.sails[BSD.n], maxBeams: Math.ceil(BY.sails[BSD.n] / 6), used: 0, pct: 0, sure: false }
  if (byJ) try {
    byScale()
    let data = byJ.S.get(server.getLevel('minecraft:overworld')), best = null, subs = data.getSubscribedPlayers()
    data.getSpheres().values().forEach(s => { if (!best || s.getSolarPanels() > best.getSolarPanels() || s.getSolarPanels() === best.getSolarPanels() && s.getBeams() > best.getBeams()) best = s })
    // the mod only hands out its own advancements to players on this list, and only its GUI button ever adds anyone
    // one swarm for the whole world: everybody feeds, and gets credit for, the same one
    let own = '', D0 = bsData(server), top = -1
    data.getSpheres().keySet().forEach(k => { let n = data.getSpheres().get(k).getSolarPanels(); if (n > top) { top = n; own = String(k) } })
    if (!own) own = String(D0.getString('dysonOwner') || '')
    if (!own && server.players.size()) own = String(server.players[0].uuid)
    if (own && String(D0.getString('dysonOwner')) !== own) D0.putString('dysonOwner', own)
    if (own) server.players.forEach(p => { let u = String(p.uuid); if (String(subs.get(u)) !== own) { subs.put(u, own); data.setDirty() } })
    if (best) {
      r.max = byJ.C.MAX_SOLAR_PANELS; r.maxBeams = best.getMaxBeams()
      // loose sails can leave a gap smaller than one package. The last few find their own way
      if (best.getSolarPanels() < r.max && best.getSolarPanels() > r.max - 8 && best.getBeams() >= r.maxBeams) { best.setSolarPanels(r.max); data.setDirty() }
      r.sails = best.getSolarPanels(); r.beams = best.getBeams(); r.used = best.getLastConsumedPower()
      r.pct = Math.min(100, r.sails * 100 / r.max)
    }
    r.sure = true
    return r
  } catch (e) { r.sails = r.beams = r.pct = 0; if (!byWarned) { byWarned = true; console.error('Dyson progress: ' + e) } }
  server.players.forEach(p => [5, 15, 25, 50, 75, 100].forEach(n => { try { if (n > r.pct && p.isAdvancementDone('dysoncubeproject:main/em_railejector_controller/' + n)) r.pct = n } catch (e) { } }))
  r.sails = Math.round(r.max * r.pct / 100); r.beams = Math.ceil(r.sails / 6)
  return r
}
const byProgress = server => bsData(server).getDouble('dyson')
const byDone = server => bsData(server).getInt('dysonStep') >= 5
const byFlies = p => bsData(p.server).getInt('dysonStep') >= 3 && !BY.grounded[String(p.level.dimension)]
const byShow = n => n >= 99.995 ? '100' : n >= 10 ? n.toFixed(1) : n.toFixed(2)
const byBig = n => n >= 1000000 ? (n / 1000000).toFixed(1) + ' million' : n >= 1000 ? Math.round(n / 1000) + ' thousand' : String(Math.round(n))
const byTime = over => over.getLevelData().getDayTime() % 24000
// why the railguns are quiet: they need daylight, a dry sky, and a sun that is not straight overhead
const byWhy = over => {
  let t = byTime(over)
  if (over.isRaining()) return 'rain'
  if (t >= 12540 && t < 23460) return 'night'
  return t > 5000 && t < 7000 ? 'noon' : ''
}
const byShort = r => r.sails < r.max && r.beams < r.maxBeams && r.sails + 8 > Math.min(r.max, r.beams * 6)
// one line for the screen
const byGoal = server => {
  let d = bsData(server), n = d.getInt('dysonNight')
  if (d.getInt('sun') < 1 || d.getInt('stage') < 11 && d.getInt('dysonStep') < 1 || byDone(server)) return ''
  if (n === 2 || n === 3) return 'The Long Night: man the guns'
  if (n === 5) return 'Sky parts are falling: go and catch them'
  let r = byLast; if (!r) return ''
  if (d.getInt('dysonStep') < 1) return r.beams > 0 ? 'Swarm: now launch some sails' : 'Next: build a railgun and launch beams'
  let w = byWhy(server.getLevel('minecraft:overworld'))
  return 'Swarm ' + byShow(r.pct) + '%' + (byShort(r) ? ': needs beams' : w ? ' (guns resting: ' + w + ')' : n === 1 ? (byCalm(server) ? ': spare parts fall at dusk' : ': something is coming at dusk') : '')
}

// ------------------------------------------------------------------ staged events
const byGive = (server, list) => server.players.forEach(p => list.forEach(x => p.give(Item.of(x[0], x[1]))))
const byRing = server => server.runCommandSilent('execute as @a at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 0.8 1')
const byRockets = (server, n, gap) => { for (let i = 0; i < n; i++) { let shape = ['large_ball', 'star', 'burst'][i % 3], hue = ['16766720,16755200', '7855591,16777215', '16737894,16766720', '12092939,8439583'][i % 4]; server.scheduleInTicks(20 + i * gap, () => server.runCommandSilent('execute at @a run summon minecraft:firework_rocket ~' + (Math.floor(Math.random() * 24) - 12) + ' ~1 ~' + (Math.floor(Math.random() * 24) - 12) + ' {LifeTime:28,FireworksItem:{id:"minecraft:firework_rocket",count:1,components:{"minecraft:fireworks":{explosions:[{shape:"' + shape + '",colors:[I;' + hue + '],fade_colors:[I;16777215],has_trail:true,has_twinkle:true}]}}}}')) } }
const byEvent = (server, step) => {
  let d = bsData(server)
  if (step === 1) {
    bsTitle(server, 'FIRST LIGHT, AGAIN', 'One batch of sails, one very large star.', 'gold')
    bsSay(server, 'The swarm has begun. Look at the sun: a thin blue line will grow across it. Type /swarm for the numbers.', 'gold')
  } else if (step === 2) {
    bsTitle(server, 'TEN PERCENT', 'The sun has been notified.', 'gold'); byRing(server)
    bsSay(server, 'You can see it from the ground now. A Ray Receiver already gives ' + byBig(BY.full / 10) + ' FE a tick by day. The swarm can pay for its own railguns.', 'gold')
    byGive(server, [['bottledsun:works_token', 15], ['bottledsun:sunshard', 1]])
  } else if (step === 3) {
    bsTitle(server, 'A QUARTER OF THE SUN', 'The Parish Council has bought stamps.', 'gold'); byRing(server)
    bsSay(server, 'Mornings will be a little dim from now on, and there will be letters. /swarm letters stops both.', 'gold')
    bsSay(server, 'Yours for good: the swarm holds you up, so you can fly in every world it reaches.', 'aqua')
    byGive(server, [['bottledsun:works_token', 20], ['bottledsun:sealed_patent', 1]])
  } else if (step === 4) {
    bsTitle(server, 'HALF THE SKY', 'The other half has noticed.', 'dark_purple'); byRing(server)
    bsSay(server, byCalm(server) ? 'The swarm is shedding spare parts. Be outside at dusk and bring empty pockets.' : 'Somewhere in the hills the old night shift still remembers the dark. They come at dusk, once, in two waves. Get ready.', 'light_purple')
    d.putInt('dysonNight', 1); d.putInt('dysonWave', 0)
  } else if (step === 5) {
    bsTitle(server, 'THE OTHER SUN', 'Every sail in place. Halden Works lights the valley.', 'gold'); byRing(server)
    server.runCommandSilent('weather clear 24000')
    byRockets(server, 24, 12)
    byGive(server, [['bottledsun:works_token', 64], ['bottledsun:sunshard', 2]])
    server.scheduleInTicks(100, () => {
      bsSay(server, 'Nine revisions tried to make a sun. The tenth just asked nicely for the one we had.', 'gold')
      bsSay(server, 'Yours for good: the Bottle turns gold, and the sun pays you 5 tokens and 8 helium-3 every morning.', 'aqua')
    })
    server.scheduleInTicks(260, () => {
      bsTitle(server, 'ONE MORE THING', 'All that light has shown you where it is darkest.', 'dark_purple')
      bsSay(server, 'The swarm makes enough power to hold a gate open to the Long Dark. Eight dead suns hang there, one for each revision that failed. Someone should put the lights back on.', 'light_purple')
    })
    bsStage(server, 12)
  }
}

// ------------------------------------------------------------------ half way: the Long Night, or a shower of sky parts when combat is off
// dysonNight: 0 nothing, 1 waiting for dusk, 2 counting down, 3 fighting, 4 finished, 5 parts are falling
const byCalm = server => BSD.combat === false || bsPeace(server.getLevel('minecraft:overworld'))
const byPick = (server, over) => { let q = null; server.players.forEach(p => { if (p.level === over && !p.isSpectator() && p.isAlive()) q = p }); return q }
const byPaid = (server, calm) => {
  bsData(server).putInt('dysonNight', 4)
  bsTitle(server, calm ? 'SKY SWEPT' : 'THE DARK CLOCKS OUT', calm ? 'Finders keepers. That is the law, probably.' : 'They have handed in their notice. In crayon.', 'green')
  byGive(server, [['bottledsun:works_token', 30], ['bottledsun:sunshard', 1]])
}
const byDrop = (server, over, p) => {
  let gifts = [['dysoncubeproject:solar_sail', 16], ['dysoncubeproject:beam', 8], ['bottledsun:works_token', 3], ['bottledsun:salvage', 6], ['minecraft:diamond', 2], ['northstar:titanium_ingot', 6]]
  let a = Math.random() * Math.PI * 2, n = 8 + Math.floor(Math.random() * 14), x = Math.floor(p.x + Math.cos(a) * n), z = Math.floor(p.z + Math.sin(a) * n)
  if (!over.hasChunk(x >> 4, z >> 4)) return
  let y = over.getHeight(HMap.MOTION_BLOCKING_NO_LEAVES, x, z), g = gifts[Math.floor(Math.random() * gifts.length)]
  over.getBlock(new BPos(x, y, z)).popItem(Item.of(g[0], g[1]))
  server.runCommandSilent('particle minecraft:end_rod ' + x + ' ' + (y + 8) + ' ' + z + ' 0.1 5 0.1 0.01 50 force')
  server.runCommandSilent('playsound minecraft:entity.firework_rocket.twinkle_far master @a ' + x + ' ' + y + ' ' + z + ' 3 0.8')
  p.setStatusMessage(Text.of('Something landed ' + n + ' blocks ' + (Math.abs(x - p.x) > Math.abs(z - p.z) ? (x > p.x ? 'east' : 'west') : (z > p.z ? 'south' : 'north')) + ' of you.').gold())
}
const byNight = (server, over) => {
  let d = bsData(server), n = d.getInt('dysonNight'); if (n < 1 || n === 4) return
  let p = byPick(server, over); if (!p) return
  let calm = byCalm(server), t = byTime(over)
  if (n < 4 && calm && n !== 1) n = 1   // combat was switched off half way through
  if (n === 1) {
    if (t < 12000 || t > 22500 || bsHorn || bsRaiders.length) return
    if (calm) {
      d.putInt('dysonNight', 5); d.putInt('dysonLeft', 15)
      bsTitle(server, 'FALLING STARS', 'Spare sails, loose bolts, one lunchbox.', 'light_purple'); bsSay(server, 'Parts are coming down all around you for the next few minutes. Follow the bright trails.', 'light_purple'); return
    }
    d.putInt('dysonNight', 2); d.putDouble('dysonIn', 40)
    bsTitle(server, 'THE LONG NIGHT', 'They liked the sun the way it was.', 'dark_purple'); bsSay(server, 'First wave in 40 seconds. Two waves tonight, and then never again.', 'red')
    server.runCommandSilent('execute as @a at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 64 0.7'); return
  }
  if (n === 5) {
    let left = d.getInt('dysonLeft')
    if (left <= 0) { byPaid(server, true); return }
    d.putInt('dysonLeft', left - 1); byDrop(server, over, p); return
  }
  if (n === 2) {
    let left = d.getDouble('dysonIn') - 10; d.putDouble('dysonIn', left)
    if (left > 0 || bsHorn || bsRaiders.length) return
    let w = d.getInt('dysonWave'); bsWave(server, over, p, 1.2 + w * 0.3)
    if (bsRaiders.length) { d.putInt('dysonWave', w + 1); d.putInt('dysonNight', 3) }
    else if (left < -120) { bsSay(server, 'They got lost on the way. You are paid anyway.', 'gray'); byPaid(server, false) }
    return
  }
  if (n === 3 && !bsRaiders.length) {
    if (d.getInt('dysonWave') >= 2) { byPaid(server, false); return }
    d.putInt('dysonNight', 2); d.putDouble('dysonIn', 40); bsSay(server, 'That was the first half. Second wave in 40 seconds.', 'red')
  }
}

// ------------------------------------------------------------------ mornings: letters and a dim start from 25%, thanks and a small wage at 100%
const byMorning = (server, over) => {
  let d = bsData(server), step = d.getInt('dysonStep'); if (step < 3) return
  let day = Math.floor(over.getLevelData().getDayTime() / 24000), t = byTime(over)
  if (t > 2000 || d.getInt('dysonDay') === day + 1 || !server.players.size()) return
  d.putInt('dysonDay', day + 1)
  if (step >= 5) byGive(server, [['bottledsun:works_token', 5], ['bottledsun:helium3', 8]])
  if (d.getBoolean('dysonHush')) return
  let pool = step >= 5 ? BY.thanks : BY.letters, i = d.getInt('dysonPost'); d.putInt('dysonPost', i + 1)
  if (step >= 5) bsSay(server, 'Sunrise wage: 5 tokens and 8 helium-3.', 'gold')
  bsSay(server, pool[i % pool.length], step >= 5 ? 'green' : 'yellow')
  if (step < 5) server.players.forEach(p => { if (p.level === over && !p.isSpectator() && over.canSeeSky(p.blockPosition().above())) p.potionEffects.add('minecraft:darkness', 100, 0, true, false) })
}

// ------------------------------------------------------------------ the permanent rewards
const byWings = server => {
  if (bsData(server).getInt('dysonStep') < 3) return
  server.players.forEach(p => {
    let want = byFlies(p); if (want === !!p.persistentData.getBoolean('bySwarmFly')) return
    p.persistentData.putBoolean('bySwarmFly', want)
    server.runCommandSilent('attribute ' + p.username + ' neoforge:creative_flight modifier remove bottledsun:swarm')
    if (want) server.runCommandSilent('attribute ' + p.username + ' neoforge:creative_flight modifier add bottledsun:swarm 1 add_value')
    else p.potionEffects.add('minecraft:slow_falling', 200, 0, true, false)
  })
}
PlayerEvents.loggedIn(e => e.player.persistentData.putBoolean('bySwarmFly', false))
PlayerEvents.respawned(e => e.player.persistentData.putBoolean('bySwarmFly', false))
// the little sun in the Bottle turns gold. bfSun() lists its blocks, 50_world and 55_factory place them
const byGild = (server, over) => {
  if (!byDone(server)) return
  let F = bfGet(server), P = F.plinth; if (!P || !F.sunIn) return
  let key = P.x + ',' + P.y + ',' + P.z; if (F.gold === key || !over.hasChunk(P.x >> 4, P.z >> 4)) return
  if (String(over.getBlock(new BPos(P.x, P.y + 7, P.z)).id) !== 'bottledsun:bottle_light') return
  let to = Item.exists(BY.gold) ? BY.gold : 'minecraft:ochre_froglight'
  bfSun().forEach(b => { let q = over.getBlock(new BPos(P.x + b[0], P.y + b[1], P.z + b[2])); if (String(q.id) === 'bottledsun:bottle_light') q.set(to) })
  F.gold = key; bfSave(server)
  server.runCommandSilent('playsound minecraft:block.beacon.activate block @a ' + P.x + ' ' + (P.y + 7) + ' ' + P.z + ' 3 1.2')
}

// ------------------------------------------------------------------ once every 10 seconds
const byRound = server => {
  let over = server.getLevel('minecraft:overworld'), d = bsData(server), r = byLast = byRead(server)
  // never let a hiccup wipe the record. A smaller number is only believed when it comes from the mod itself
  if (r.sure || r.pct > d.getDouble('dyson')) d.putDouble('dyson', r.pct)
  bySeen.push(r.sails); if (bySeen.length > 31) bySeen.shift()
  let step = d.getInt('dysonStep')
  if (step < 5 && (step === 0 ? r.sails > 0 : r.pct >= BY.steps[step] - 0.0001)) { d.putInt('dysonStep', step + 1); byEvent(server, step + 1) }   // one a round, so titles never pile up
  byNight(server, over); byMorning(server, over); byWings(server); byGild(server, over)
}
ServerEvents.tick(e => { if (e.server.tickCount % 200 === 140) try { byRound(e.server) } catch (x) { console.error('Dyson round: ' + x) } })

ServerEvents.basicPublicCommand('swarm', e => {
  let s = e.server, d = bsData(s), a = String(e.input || '').trim(), say = (t, c) => e.respond(Text.of(t).color(c || 'gray'))
  if (a === 'letters') { let v = !d.getBoolean('dysonHush'); d.putBoolean('dysonHush', v); say(v ? 'The letters and the dim mornings have stopped. The Council is composing something longer.' : 'The post is running again.', 'yellow'); return }
  if (a === 'jar') {   // the shifter recipes need the jar in hand, and there is only one
    let p = e.player; if (!p) return
    if (d.getInt('sun') < 1) say('You have not filled the first one yet.', 'red')
    else if (p.inventory.count('bottledsun:bottled_sun') > 0) say('You are holding a perfectly good jar.')
    else if (p.inventory.count('bottledsun:works_token') < 10) say('A replacement Bottled Sun costs 10 Works Tokens.', 'red')
    else { bfPay(p, 'bottledsun:works_token', 10); p.give('bottledsun:bottled_sun'); say('One replacement sun. Try to look after this one.', 'gold') }
    return
  }
  let over = s.getLevel('minecraft:overworld'), r = byLast = byRead(s), w = byWhy(over)
  if (!r.sails && !r.beams) { say('No swarm yet. Build an EM Rail Ejector, then launch beams first and sails second.', 'gold'); return }
  say('Swarm: ' + byShow(r.pct) + '%', 'gold')
  say('Sails: ' + r.sails + ' of ' + r.max + '. Beams: ' + r.beams + ' of ' + r.maxBeams + ' (each beam holds 6 sails).')
  say('By day it makes ' + byBig(r.sails * Math.round(BY.full / r.max)) + ' FE a tick. Receivers are taking ' + byBig(r.used) + '.')
  if (byDone(s)) { say('It is finished. Go outside and look at it.', 'green'); return }
  if (byShort(r)) say('It is out of room. Launch beams before any more sails.', 'red')
  let k = bySeen.length - 1, rate = k > 0 ? (bySeen[k] - bySeen[0]) * 6 / k : 0   // sails a minute over the last five minutes
  if (rate > 0) { let m = Math.ceil((r.max - r.sails) / rate); say('Lately: ' + Math.round(rate) + ' sails a minute. At this rate, ' + (m > 90 ? 'about ' + (m / 60).toFixed(1) + ' hours' : m + ' minutes') + ' to go.') }
  if (w) say({ rain: 'The railguns are waiting for the rain to stop.', night: 'The railguns are waiting for morning. A bed helps.', noon: 'The sun is straight overhead, so the railguns are pausing for about a minute and a half.' }[w], 'yellow')
})
