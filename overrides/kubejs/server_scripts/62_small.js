// priority: 5
// Bottled Sun: the Small. A machine shrinks you onto a chip, you lay the chip out by hand, and your design makes every wafer at home better, for ever.
// priority 5: the Clean Bench listener at the bottom has to be asked before the one in 31_long_lines.js. Nothing up here may use another file until a player does something.
//
// THE RULES OF THE PUZZLE
//   A brief gives you pads, gates and a list of wires. Wires join anything they touch, so two signals must never sit side by side.
//   Speed: the slowest journey in the brief. A trace is 1 step, a via 3, a gate 3. GHz = 100 / steps.
//   Heat:  the hottest gate. Gates less than 7 cells apart warm each other. A sink takes 8 degrees off every gate it touches, twice at most.
//   Area:  the rectangle round everything. Pads must be on its edge.
//   Each number is worth 1 to 3 stars. A tenth star is for beating all three of Halden's own numbers in one design.
// Nothing here ticks unless somebody is on the die, except one look at the player list every 2 seconds.
const SM = {
  dim: 'bottledsun:small', home: 'minecraft:overworld', x: -12, y: 64, z: -12, ver: 1, edge: 120, tile: 48,
  desk: { 'bottledsun:sm_test': 'test', 'bottledsun:sm_brief': 'brief', 'bottledsun:sm_tray': 'tray', 'bottledsun:sm_save': 'save', 'bottledsun:sm_print': 'print', 'bottledsun:sm_wipe': 'wipe', 'bottledsun:sm_exit': 'exit', 'bottledsun:sm_note': 'note' },
  free: ['bottledsun:sm_trace', 'bottledsun:sm_via', 'bottledsun:sm_sink'], tools: ['bottledsun:sm_snips', 'bottledsun:sm_probe'],
  // for each brief: [two stars, three stars, Halden] for steps, heat and area. All three stars at once has been checked with a solver, and so has Halden
  par: [null, [[9, 6, 5], [60, 55, 36], [16, 9, 9]], [[16, 11, 9], [75, 66, 56], [36, 20, 12]], [[30, 19, 15], [82, 68, 66], [130, 80, 58]], [[38, 27, 22], [105, 82, 74], [140, 88, 66]], [[66, 54, 46], [105, 85, 75], [240, 150, 120]]],
  loose: [1.3, 1, 1, 1],                         // Easy gives you a third more of everything
  grade: [0, 4, 10, 17, 25, 34],                 // percent of chips that come out Grade S with three speed stars, by brief
  say: ['', 'Join pad A to the Amp and the Amp to pad Q. Then move them closer and test it again.',
    'The Latch has to tell the Adder what it just counted, so its signal goes two ways.',
    'Two numbers go in, and the bigger one comes out at Q. A wire has to cross another wire, unless you move the pads.',
    'The Clock keeps the Driver and the Amp in step. Both cells listen to pad A and to the Driver.',
    'Pad A is an eye and pad B is an ear. Pad Q is a hand and pad R is a mouth. Worry runs very hot, so give it room.'],
  hello: ['THE SMALL', 'You are standing on a silicon chip.', ['You can fly here. Double-tap jump, and look down at your die from above.', 'The parts are already on it. Join them with Trace, following the list on the board, then right-click the air with the Probe to test.', 'Parts are free and cannot leave. The Way Home is at the end of the desk, and /small home always works.']],
  notes: [
    [-34, 65, 27, 'LAID OUT BY HAND, NIGHT SHIFT. The engraving is four microns tall. Whoever did it had very steady hands and nobody to show.'],
    [38, 65, -30, 'This is the chip that ran Revision Four. It asked what the light was for. We checked the wiring, and the wiring was fine.'],
    [-44, 65, -38, 'Chip designers used to hide small drawings on their chips, where nobody would ever look. This one is a teapot. You have to fly up to see it.'],
    [50, 65, 36, 'CRUMB. Reported Tuesday. Too big to move from down here and too small to see from up there. Cheese and pickle.'],
    [4, 65, 58, 'The clock on a real chip ticks four thousand million times a second. This one was slowed down so the apprentices could keep up.']]
}
const SM_TOK = {}, SM_ID = /^bottledsun:sm_/

// ------------------------------------------------------------------ the puzzle itself. Plain numbers and letters only, so it can be tested outside the game
// One letter a cell: . empty, - trace, ^ > v < a via (the arrow is the way it dives), * heat sink, capitals are pads, small letters are gates
const SMG = {
  N: 24, D: [[0, -1], [1, 0], [0, 1], [-1, 0]], V: '^>v<', reach: 6,
  parts: {   // name, block, how hot it runs
    A: ['Pad A', 'sm_pad_a', 0], B: ['Pad B', 'sm_pad_b', 0], Q: ['Pad Q', 'sm_pad_q', 0], R: ['Pad R', 'sm_pad_r', 0],
    m: ['Amp', 'sm_gate_amp', 9], a: ['Adder', 'sm_gate_adder', 9], l: ['Latch', 'sm_gate_latch', 4], c: ['Compare', 'sm_gate_compare', 8], h: ['High', 'sm_gate_high', 6], o: ['Low', 'sm_gate_low', 6],
    k: ['Clock', 'sm_gate_clock', 12], d: ['Driver', 'sm_gate_driver', 8], x: ['Cell 1', 'sm_gate_cell1', 4], y: ['Cell 2', 'sm_gate_cell2', 4],
    n: ['Notice', 'sm_gate_notice', 8], w: ['Worry', 'sm_gate_worry', 15], e: ['Decide', 'sm_gate_decide', 10], b: ['Habit', 'sm_gate_habit', 4]
  },
  cost: { trace: 1, via: 3, gate: 3 },
  // wires: who drives, who listens. trips: every journey that is timed. start: where the parts lie on a fresh die
  briefs: [null,
    { name: 'Doorbell', wires: [['A', 'm'], ['m', 'Q']], trips: ['AmQ'], start: { A: [5, 11], m: [11, 11], Q: [17, 11] } },
    { name: 'Counter', wires: [['A', 'a'], ['a', 'l'], ['l', 'Qa']], back: 'la', trips: ['AalQ', 'lal'], start: { A: [3, 10], a: [8, 10], l: [15, 10], Q: [20, 10] } },
    { name: 'Sorter', wires: [['A', 'cho'], ['B', 'cho'], ['c', 'ho'], ['h', 'Q'], ['o', 'R']], trips: ['AchQ', 'AcoR', 'BchQ', 'BcoR', 'AhQ', 'AoR', 'BhQ', 'BoR'], start: { A: [2, 6], B: [2, 17], c: [8, 11], h: [15, 6], o: [15, 17], Q: [21, 6], R: [21, 17] } },
    { name: 'Memory', wires: [['A', 'xy'], ['B', 'd'], ['k', 'dm'], ['d', 'xy'], ['x', 'm'], ['y', 'm'], ['m', 'Q']], trips: ['BdxmQ', 'BdymQ', 'AxmQ', 'AymQ', 'kdxmQ', 'kdymQ', 'kmQ'], start: { A: [2, 5], B: [2, 17], d: [7, 17], x: [12, 7], y: [12, 13], k: [12, 20], m: [18, 10], Q: [22, 10] } },
    { name: 'Mind', wires: [['A', 'n'], ['B', 'n'], ['k', 'neb'], ['n', 'lc'], ['l', 'cw'], ['c', 'e'], ['w', 'e'], ['e', 'Qbl'], ['b', 'R']], back: 'el', trips: ['AnlweQ', 'BnlweQ', 'AnlwebR', 'BnlwebR', 'AnlceQ', 'BnlcebR', 'AnceQ', 'knlwebR', 'elwe', 'elce'], start: { A: [1, 7], B: [1, 15], n: [5, 11], l: [10, 6], c: [10, 14], w: [16, 5], e: [17, 12], b: [18, 18], k: [8, 21], Q: [22, 12], R: [22, 18] } }
  ],
  at: (g, x, y) => x < 0 || y < 0 || x > 23 || y > 23 ? '#' : g[y * 24 + x],
  isPart: c => SMG.parts[c] !== undefined, isVia: c => c === '^' || c === '>' || c === 'v' || c === '<',
  name: c => SMG.parts[c][0],
  start: b => { let g = []; for (let i = 0; i < 576; i++) g.push('.'); let s = SMG.briefs[b].start; for (let k in s) g[s[k][1] * 24 + s[k][0]] = k; return g },
  pack: g => { let o = '', i = 0; while (i < 576) { let n = 1; while (i + n < 576 && g[i + n] === g[i]) n++; o += (n > 1 ? n : '') + g[i]; i += n } return o },
  unpack: s => { let g = [], n = ''; for (let i = 0; i < s.length; i++) { let c = s.charAt(i); if (c >= '0' && c <= '9') { n += c; continue } let k = n ? parseInt(n) : 1; for (let j = 0; j < k; j++) g.push(c); n = '' } while (g.length < 576) g.push('.'); return g },
  // the other end of a tunnel: the first via on the same line within reach, if it points back
  far: (g, x, y, d) => { let D = SMG.D[d]; for (let k = 1; k <= SMG.reach; k++) { let c = SMG.at(g, x + D[0] * k, y + D[1] * k), v = SMG.V.indexOf(c); if (c === '#') return 0; if (v >= 0 && v % 2 === d % 2) return v === (d + 2) % 4 ? k : 0 } return 0 },
  // does the thing at x,y have an open end on side d?
  open: (g, x, y, d) => { let c = SMG.at(g, x, y); return c === '-' || SMG.isPart(c) || SMG.isVia(c) && SMG.V.indexOf(c) === (d + 2) % 4 },
  // [neighbour index, extra steps] for one piece of wire
  next: (g, i) => {
    let x = i % 24, y = (i - x) / 24, c = g[i], o = [], v = SMG.V.indexOf(c)
    for (let d = 0; d < 4; d++) { if (v >= 0 && d !== (v + 2) % 4) continue; let D = SMG.D[d]; if (SMG.open(g, x + D[0], y + D[1], (d + 2) % 4)) o.push([(y + D[1]) * 24 + x + D[0], 0]) }
    if (v >= 0) { let k = SMG.far(g, x, y, v); if (k) o.push([(y + SMG.D[v][1] * k) * 24 + x + SMG.D[v][0] * k, k - 1]) }
    return o
  },
  // every separate wire, with the parts it touches
  nets: g => {
    let seen = [], out = []
    for (let i = 0; i < 576; i++) {
      if (seen[i] || g[i] !== '-' && !SMG.isVia(g[i])) continue
      let net = { cells: [], touch: {} }, q = [i]; seen[i] = 1
      while (q.length) { let j = q.pop(); net.cells.push(j); SMG.next(g, j).forEach(n => { let c = g[n[0]]; if (SMG.isPart(c)) (net.touch[c] || (net.touch[c] = [])).push(j); else if (!seen[n[0]]) { seen[n[0]] = 1; q.push(n[0]) } }) }
      net.who = Object.keys(net.touch).sort().join(''); out.push(net)
    }
    return out
  },
  // steps from one part to every cell of its wire
  walk: (g, net, from) => {
    let dist = {}, prev = {}, q = []
    const cost = j => g[j] === '-' ? SMG.cost.trace : SMG.cost.via
    ;(net.touch[from] || []).forEach(j => { if (dist[j] === undefined) { dist[j] = cost(j); prev[j] = -1; q.push(j) } })
    while (q.length) { let j = q.shift(); SMG.next(g, j).forEach(n => { let k = n[0]; if (SMG.isPart(g[k])) return; let t = dist[j] + n[1] + cost(k); if (dist[k] === undefined || t < dist[k]) { dist[k] = t; prev[k] = j; q.push(k) } }) }
    return { dist: dist, prev: prev }
  },
  heat: (g, pos, b) => {
    let o = {}, sinks = [], ks = Object.keys(pos)
    for (let i = 0; i < 576; i++) if (g[i] === '*') sinks.push([i % 24, Math.floor(i / 24)])
    ks.forEach(k => {
      let h = SMG.parts[k][2]; if (!h) return
      let t = 25 + 3 * h, p = pos[k]
      ks.forEach(j => { let r = SMG.parts[j][2]; if (j === k || !r) return; let d = Math.abs(pos[j][0] - p[0]) + Math.abs(pos[j][1] - p[1]); if (d < 7) t += r * (7 - d) * 0.6 })
      let near = sinks.filter(s => Math.abs(s[0] - p[0]) <= 1 && Math.abs(s[1] - p[1]) <= 1).length
      o[k] = Math.round(t - 8 * Math.min(2, near))
    })
    return o
  },
  // the whole judgement
  run: (g, b, limits) => {
    let B = SMG.briefs[b], pos = {}, errs = [], box = [99, 99, -1, -1], want = {}
    B.wires.forEach(w => (w[0] + w[1]).split('').forEach(c => { want[c] = true }))
    for (let i = 0; i < 576; i++) {
      let c = g[i]; if (c === '.') continue
      let x = i % 24, y = (i - x) / 24; box = [Math.min(box[0], x), Math.min(box[1], y), Math.max(box[2], x), Math.max(box[3], y)]
      if (SMG.isPart(c)) { if (!want[c]) errs.push(['This chip does not need the ' + SMG.name(c) + '. Take it off.', [i]]); else if (pos[c]) errs.push(['There are two of ' + SMG.name(c) + '.', [i]]); else pos[c] = [x, y] }
    }
    for (let c in want) if (!pos[c]) errs.push([SMG.name(c) + ' is not on the die. The Parts Tray has it.', []])
    for (let c in pos) if (SMG.parts[c][2] === 0) { let p = pos[c]; if (p[0] > box[0] && p[0] < box[2] && p[1] > box[1] && p[1] < box[3]) errs.push([SMG.name(c) + ' is boxed in. Pads have to sit on the outside edge of your chip, where the wires come in.', [p[1] * 24 + p[0]]]) }
    // which signal is each wire carrying? Two wires may share one job, as long as each starts at the part that drives it
    let nets = SMG.nets(g).filter(n => n.who.length > 1), links = [], cand = []
    B.wires.forEach((w, wi) => w[1].split('').forEach(t => links.push({ w: wi, from: w[0], to: t, done: false, steps: 0 })))
    nets.forEach(n => {
      let ok = []
      B.wires.forEach((w, wi) => { if (n.who.indexOf(w[0]) >= 0 && n.who.split('').every(c => c === w[0] || w[1].indexOf(c) >= 0)) ok.push(wi) })
      if (ok.length) { n.ok = ok; cand.push(n); return }
      let best = null; B.wires.forEach(w => { if (n.who.indexOf(w[0]) < 0) return; let bad = n.who.split('').filter(c => c !== w[0] && w[1].indexOf(c) < 0); if (bad.length < n.who.length - 1 && (!best || bad.length < best[1].length)) best = [w[0], bad] })
      if (best) errs.push(['The wire from ' + SMG.name(best[0]) + ' also touches ' + best[1].map(SMG.name).join(' and ') + '. Wires join anything they touch.', best[1].map(c => n.touch[c][0])])
      else errs.push(['A wire joins ' + n.who.split('').map(SMG.name).join(' and ') + ', and they have no business together.', n.cells.slice(0, 12)])
    })
    let use = [], best = null
    const time = () => {
      let L = {}; links.forEach(l => { L[l.from + l.to] = 1e6 })
      cand.forEach((n, i) => { let w = B.wires[use[i]]; if (!n.walks) n.walks = {}; let k = n.walks[w[0]] || (n.walks[w[0]] = SMG.walk(g, n, w[0])); w[1].split('').forEach(t => { (n.touch[t] || []).forEach(j => { if (k.dist[j] < L[w[0] + t]) L[w[0] + t] = k.dist[j] }) }) })
      let miss = 0; for (let k in L) if (L[k] >= 1e6) miss++
      let worst = 0, trip = ''; B.trips.forEach(t => { let s = 0; for (let i = 1; i < t.length; i++) { s += L[t.charAt(i - 1) + t.charAt(i)]; if (SMG.parts[t.charAt(i)][2]) s += SMG.cost.gate } if (s > worst) { worst = s; trip = t } })
      if (!best || miss < best.miss || miss === best.miss && worst < best.steps) best = { miss: miss, steps: worst, trip: trip, L: L, use: use.slice() }
    }
    let left = 3000   // plenty for any sane chip, and a stop for the other kind
    const pick = i => { if (i >= cand.length) { left--; time(); return } cand[i].ok.forEach((w, k) => { if (k && left < 0) return; use[i] = w; pick(i + 1) }) }
    pick(0)
    links.forEach(l => { let s = best.L[l.from + l.to]; l.done = s < 1e6; l.steps = s })
    let R = { errs: errs, links: links, box: box, pos: pos, cand: cand, use: best.use, ok: false }
    links.forEach(l => { if (!l.done && pos[l.from] && pos[l.to]) errs.push([SMG.name(l.from) + ' does not reach ' + SMG.name(l.to) + '.', []]) })
    if (errs.length) return R
    let H = SMG.heat(g, pos, b), hot = 0, hk = ''; for (let k in H) if (H[k] > hot) { hot = H[k]; hk = k }
    R.steps = best.steps; R.trip = best.trip; R.heats = H; R.heat = hot; R.hot = hk; R.w = box[2] - box[0] + 1; R.h = box[3] - box[1] + 1; R.area = R.w * R.h; R.ok = true
    if (limits) R.stars = [R.steps, R.heat, R.area].map((v, i) => v <= limits[i][1] ? 3 : v <= limits[i][0] ? 2 : 1)
    return R
  }
}

for (let k in SMG.parts) SM_TOK['bottledsun:' + SMG.parts[k][1]] = k
SM_TOK['bottledsun:sm_trace'] = '-'; SM_TOK['bottledsun:sm_sink'] = '*'; SM_TOK['bottledsun:sm_via'] = 'via'

// ------------------------------------------------------------------ what a design is worth. A mask is [brief, speed stars, heat stars, area stars, Halden 0 or 1]
const smLim = b => SM.par[b].map((v, i) => v.map(x => Math.round(i === 1 ? 25 + (x - 25) * SM.loose[BSD.n] : x * SM.loose[BSD.n])))
const smHal = (b, R) => { let L = SM.par[b]; return [R.steps, R.heat, R.area].every((v, i) => v <= L[i][2]) ? 1 : 0 }
const smYield = (m, room) => {
  let s = (SM.grade[m[0]] * [0.6, 0.8, 1][m[1] - 1] + (m[4] ? 4 : 0)) * [1.25, 1, 0.9, 0.8][BSD.n] * (3 + room) / 8
  return { s: Math.round(s * 10) / 10, duds: [1, 0.6, 0.25][m[2] - 1], per: 3.5 + m[3] / 2 }
}
const smSum = m => m[1] + m[2] + m[3] + m[4]
const smStars = (n, of) => { let o = ''; for (let i = 0; i < of; i++) o += i < n ? '\u2605' : '\u2606'; return o }
const smGHz = steps => { let g = Math.round(1000 / steps) / 10; return g + (g % 1 ? '' : '.0') + ' GHz' }
const smWay = t => t.split('').map(SMG.name).join(' > ')

// ------------------------------------------------------------------ the record, saved with the world
let smRec = null, smGrid = null, smRun = null, smWork = null, smIn = {}, smAsk = {}, smLast = {}, smCheck = null
const smGet = server => {
  if (smRec) return smRec
  try { smRec = JSON.parse(String(server.persistentData.getString('bssmall') || '{}')) } catch (x) { console.error('Small record: ' + x); smRec = {} }
  const def = { ver: 0, tiles: [], laid: 0, homes: {}, seen: {}, brief: 1, open: 1, best: {}, low: {}, draft: {}, slot: {}, undo: null, notes: [] }
  for (let k in def) if (smRec[k] === undefined) smRec[k] = def[k]
  return smRec
}
const smSave = server => { if (smRec) server.persistentData.putString('bssmall', JSON.stringify(smRec)) }
ServerEvents.loaded(e => {
  let s = e.server; smRec = null; smGrid = null; smRun = null; smWork = null; smIn = {}; smCheck = null
  s.scheduleInTicks(100, () => { let S = smGet(s); if (S.next === SM.ver && S.ver !== SM.ver && smLevel(s)) smBuild(s) })   // stopped half way through the scenery? finish it, and let go of the chunks
})
const smLevel = server => server.getLevel(SM.dim)
const smHere = p => String(p.level.dimension) === SM.dim
const smCmd = (server, s) => server.runCommandSilent('execute in ' + SM.dim + ' run ' + s)
const smSound = (server, id, vol, pitch) => smCmd(server, 'playsound minecraft:' + id + ' master @a 0 ' + (SM.y + 4) + ' 0 ' + vol + ' ' + pitch)
const smAll = server => { let o = []; server.players.forEach(p => { if (smHere(p)) o.push(p) }); return o }
const smAdv = (p, k) => { try { p.unlockAdvancement('bottledsun:small/' + k) } catch (x) { console.warn('advancement ' + k + ': ' + x) } }
const smTell = (server, t) => smAll(server).forEach(p => p.tell(t))

// ------------------------------------------------------------------ blocks and letters
const smPos = i => new BPos(SM.x + i % 24, SM.y, SM.z + Math.floor(i / 24))
const smCell = b => { let x = b.x - SM.x, z = b.z - SM.z; return b.y === SM.y && x >= 0 && z >= 0 && x < 24 && z < 24 ? z * 24 + x : -1 }
const SM_DIR = ['north', 'east', 'south', 'west']
const smTok = (level, i) => { let b = level.getBlock(smPos(i)), t = SM_TOK[String(b.id)]; if (!t) return '.'; return t === 'via' ? SMG.V.charAt(Math.max(0, SM_DIR.indexOf(String(b.properties.get('facing'))))) : t }
const smRead = level => { if (!smGrid) { let g = []; for (let i = 0; i < 576; i++) g.push(smTok(level, i)); smGrid = g } return smGrid }
// put one cell of the grid into the world. sig: 0 dark, 1 to 4 a signal, 5 trouble
const smPut = (level, i, sig) => {
  let c = smGrid[i], b = level.getBlock(smPos(i)), x = i % 24, y = Math.floor(i / 24)
  if (c === '.') { b.set('minecraft:air', {}, 18); return }
  if (c === '*') { b.set('bottledsun:sm_sink', {}, 18); return }
  if (c === '-') { let o = { age: String(sig) }; SM_DIR.forEach((n, d) => { o[n] = String(SMG.open(smGrid, x + SMG.D[d][0], y + SMG.D[d][1], (d + 2) % 4)) }); b.set('bottledsun:sm_trace', o, 18); return }
  let v = SMG.V.indexOf(c); if (v >= 0) { b.set('bottledsun:sm_via', { facing: SM_DIR[v], age: String(sig) }, 18); return }
  b.set('bottledsun:' + SMG.parts[c][1], { lit: String(sig > 0) }, 18)
}
// a cell changed: redraw it and the traces next to it
const smFix = (level, i, self) => { let x = i % 24, y = Math.floor(i / 24); if (self) smPut(level, i, 0); SMG.D.forEach(d => { if (SMG.at(smGrid, x + d[0], y + d[1]) === '-') smPut(level, (y + d[1]) * 24 + x + d[0], 0) }) }
const smStop = server => { let r = smRun; smRun = null; if (r && r.lit) { let level = smLevel(server); for (let i in r.lit) smPut(level, parseInt(i), 0) } }
const smBusy = () => smRun !== null && smRun.kind === 'lay'
// lay a whole design, 40 cells a tick. Everything on it is redrawn, which also puts out any light left on by a restart
const smLay = (server, g, then) => {
  smStop(server); let level = smLevel(server), old = smRead(level), list = []; smGrid = g
  for (let i = 0; i < 576; i++) if (g[i] !== '.' || old[i] !== '.') list.push(i)
  smRun = { kind: 'lay', list: list, i: 0, then: then }; smCheck = null
}
const smKeep = server => { let S = smGet(server); S.undo = [S.brief, SMG.pack(smRead(smLevel(server)))] }
const smDraft = server => { let S = smGet(server); if (smGrid && S.laid) S.draft[S.brief] = SMG.pack(smGrid) }

// ------------------------------------------------------------------ what is in your pockets
const smHas = (p, id) => p.inventory.count(id) > 0
const smRoom = p => { let n = 0; for (let i = 0; i < 36; i++) if (p.inventory.getItem(i).isEmpty()) n++; return n }
const smKit = p => { SM.free.forEach(id => { if (!smHas(p, id)) p.give(Item.of(id, 64)) }); SM.tools.forEach(id => { if (!smHas(p, id)) p.give(id) }) }
const smStrip = p => { let v = p.inventory; for (let i = 0; i < v.getContainerSize(); i++) { let q = v.getItem(i); if (!q.isEmpty() && SM_ID.test(String(q.id))) v.removeItem(i, q.getCount()) } }
const smParts = b => { let o = []; SMG.briefs[b].wires.forEach(w => (w[0] + w[1]).split('').forEach(c => { if (o.indexOf(c) < 0) o.push(c) })); return o }
const smTray = (server, p) => {
  let g = smRead(smLevel(server)), n = 0; smKit(p)
  smParts(smGet(server).brief).forEach(c => { let id = 'bottledsun:' + SMG.parts[c][1]; if (g.indexOf(c) < 0 && !smHas(p, id)) { p.give(id); n++ } })
  p.tell(Text.of(n ? 'The tray hands you ' + n + ' missing part' + (n > 1 ? 's' : '') + '.' : 'Every part for this brief is on the die or in your pockets.').aqua())
}
const smFill = (server, p) => server.scheduleInTicks(1, () => { try { [p.mainHandItem, p.offHandItem].forEach(q => { if (!q.isEmpty() && SM.free.indexOf(String(q.id)) >= 0 && q.getCount() < 64) q.setCount(64) }); smKit(p) } catch (x) { } })
const smFly = (server, p, on) => { server.runCommandSilent('attribute ' + p.username + ' neoforge:creative_flight modifier remove bottledsun:small'); if (on) server.runCommandSilent('attribute ' + p.username + ' neoforge:creative_flight modifier add bottledsun:small 1 add_value') }
const smSize = (server, p, k) => { server.runCommandSilent('attribute ' + p.username + ' minecraft:generic.scale modifier remove bottledsun:small'); if (k < 0) server.runCommandSilent('attribute ' + p.username + ' minecraft:generic.scale modifier add bottledsun:small ' + k + ' add_multiplied_total') }
const smMeter = (server, p) => { let S = smGet(server), m = S.best[S.brief]; p.sendData('bottledsun_meter', { t: SMG.briefs[S.brief].name + (m ? ': best ' + smSum(m.m) + ' of 9' : ': not working yet'), v: m ? Math.min(100, Math.round(smSum(m.m) * 100 / 9)) : 0, c: 0xC79BFF }) }

// ------------------------------------------------------------------ the scenery. 25 pieces, laid once, the die first, a piece every few ticks
const smTiles = (() => { let o = []; for (let a = 0; a < 5; a++) for (let b = 0; b < 5; b++) o.push([a, b]); const far = t => Math.abs(t[0] - 2) + Math.abs(t[1] - 2) + Math.max(Math.abs(t[0] - 2), Math.abs(t[1] - 2)); o.sort((p, q) => far(p) - far(q)); return o })()
const smBuild = server => {
  let S = smGet(server); if (S.ver === SM.ver || smWork) return
  if (S.next !== SM.ver) { S.next = SM.ver; S.tiles = [] }
  smCmd(server, 'forceload add ' + (-SM.edge) + ' ' + (-SM.edge) + ' ' + (SM.edge - 1) + ' ' + (SM.edge - 1)); smWork = { i: 0, wait: 0 }
}
const smBuildStep = server => {
  let S = smGet(server), level = smLevel(server), w = smWork
  while (w.i < 25 && S.tiles.indexOf(w.i) >= 0) w.i++
  if (w.i >= 25) { S.ver = SM.ver; smWork = null; smSave(server); smCmd(server, 'forceload remove ' + (-SM.edge) + ' ' + (-SM.edge) + ' ' + (SM.edge - 1) + ' ' + (SM.edge - 1)); return }
  let t = smTiles[w.i], x = -SM.edge + t[0] * SM.tile, z = -SM.edge + t[1] * SM.tile
  for (let a = x >> 4; a <= (x + SM.tile) >> 4; a++) for (let b = z >> 4; b <= (z + SM.tile) >> 4; b++) if (!level.hasChunk(a, b)) { if (++w.wait > 600) { console.error('Small: chunks never loaded at ' + x + ' ' + z); smWork = null } return }
  // lonely pins may have grown where the die goes, so sweep first. If this is an update, the design on the die is kept and laid again
  if (w.i === 0) { if (S.laid) { if (!smGrid) smRead(level); smDraft(server); S.laid = 0 } smStop(server); smGrid = null; smCmd(server, 'fill -20 64 -22 19 79 20 minecraft:air') }
  smCmd(server, 'place template bottledsun:small/t_' + t[0] + '_' + t[1] + ' ' + x + ' 56 ' + z)
  S.tiles.push(w.i); w.i++; w.wait = 0; smSave(server)
}
const smReady = server => { let S = smGet(server); return S.ver === SM.ver || S.next === SM.ver && S.tiles.indexOf(0) >= 0 }

// ------------------------------------------------------------------ there and back
const smShrink = (server, p) => {
  let S = smGet(server), level = smLevel(server), who = p.username, id = String(p.uuid)
  if (!level) { p.tell(Text.of('It hums and nothing happens. The Small is missing from this world. Restart the game once and try again.').red()); return }
  if (smRoom(p) < 6) { p.tell(Text.of('Empty six slots first. The parts need somewhere to go.').red()); return }
  if (smIn[id] === 'going') return
  smIn[id] = 'going'; S.homes[id] = [String(p.level.dimension), p.x, p.y, p.z]; smSave(server); smBuild(server)
  ;[-0.25, -0.5, -0.7, -0.83, -0.9].forEach((k, i) => server.scheduleInTicks(1 + i * 5, () => { smSize(server, p, k); server.runCommandSilent('execute at ' + who + ' run playsound minecraft:block.beacon.power_select master @a[distance=..16] ~ ~ ~ 0.6 ' + (0.8 + i * 0.28)); server.runCommandSilent('execute at ' + who + ' run particle minecraft:reverse_portal ~ ~0.6 ~ 0.4 0.5 0.4 0.05 20') }))
  const go = n => {
    let q = server.getPlayerList().getPlayerByName(who); if (!q) { delete smIn[id]; return }
    if (!smReady(server)) { if (n > 60) { smSize(server, q, 0); delete smIn[id]; q.tell(Text.of('The Reducer gives up and puts you back to full size. Try again in a minute.').red()); return } if (n === 6) q.setStatusMessage(Text.of('Building the Small. The first trip takes a few seconds.').light_purple()); server.scheduleInTicks(10, () => go(n + 1)); return }
    if (String(smLevel(server).getBlock(new BPos(0, SM.y - 1, 0)).id) !== 'bottledsun:sm_die') { smGet(server).ver = 0; smGet(server).tiles = []; smSize(server, q, 0); delete smIn[id]; q.tell(Text.of('The die did not build properly. Try again, and look in the log if it keeps happening.').red()); return }
    q.stopRiding(); smCmd(server, 'tp ' + who + ' 0.5 ' + SM.y + ' 17.5 180 10'); smArrive(server, q)
  }
  server.scheduleInTicks(30, () => go(0))
}
const smArrive = (server, p) => {
  let S = smGet(server), id = String(p.uuid); smIn[id] = 'in'; smSize(server, p, 0); smFly(server, p, true); smKit(p); smAdv(p, 'there')
  if (smAll(server).length <= 1 || !S.laid) { let g = S.laid ? smRead(smLevel(server)).slice() : S.draft[S.brief] ? SMG.unpack(S.draft[S.brief]) : SMG.start(S.brief); S.laid = 1; smSave(server); smLay(server, g, () => smBoard(server)) }
  smMeter(server, p); if (S.seen[id]) return
  S.seen[id] = 1; smSave(server)
  server.scheduleInTicks(20, () => {
    server.runCommandSilent('title ' + p.username + ' subtitle {"text":"' + SM.hello[1] + '","color":"gray"}'); server.runCommandSilent('title ' + p.username + ' title {"text":"' + SM.hello[0] + '","color":"light_purple","bold":true}')
    SM.hello[2].forEach(s => p.tell(Text.of(s).light_purple()))
  })
}
const smTidy = (server, p) => { smStrip(p); smFly(server, p, false); p.sendData('bottledsun_meter', { t: '', v: 0, c: 0 }) }
const smLeave = (server, p) => {
  let S = smGet(server), h = S.homes[String(p.uuid)], lv = h ? server.getLevel(h[0]) : null, x, y, z; smDraft(server); smSave(server)
  if (lv) {   // the spot you left from, or the first gap above it if somebody has built there since
    x = h[1]; z = h[3]; y = null; const gap = a => { let c = lv.getBlockState(new BPos(Math.floor(x), a, Math.floor(z))); return !c.blocksMotion() && c.getFluidState().isEmpty() }
    if (gap(Math.floor(h[2] + 0.01)) && gap(Math.floor(h[2] + 0.01) + 1)) y = h[2]; for (let i = 1; i < 24 && y === null; i++) { let a = Math.floor(h[2]) + i; if (gap(a) && gap(a + 1)) y = a }
  }
  if (!lv || y === null) { lv = server.getLevel(SM.home); let s = lv.getSharedSpawnPos(); x = s.getX() + 0.5; y = s.getY() + 1; z = s.getZ() + 0.5; h = [SM.home] }
  delete smIn[String(p.uuid)]; smTidy(server, p); smSize(server, p, -0.9); p.stopRiding(); server.runCommandSilent('execute in ' + h[0] + ' run tp ' + p.username + ' ' + x + ' ' + y + ' ' + z)
  p.potionEffects.add('minecraft:slow_falling', 60, 0, true, false)
  ;[-0.83, -0.7, -0.5, -0.25, 0].forEach((k, i) => server.scheduleInTicks(4 + i * 5, () => { smSize(server, p, k); server.runCommandSilent('execute at ' + p.username + ' run playsound minecraft:block.beacon.power_select master @a[distance=..16] ~ ~ ~ 0.6 ' + (1.9 - i * 0.28)) }))
}
BlockEvents.rightClicked('bottledsun:reducer', e => { if (String(e.hand) !== 'MAIN_HAND' || !e.server) return; if (!smHere(e.player)) smShrink(e.server, e.player); e.cancel() })
PlayerEvents.loggedIn(e => { let p = e.player, s = e.server; smSize(s, p, 0); delete smIn[String(p.uuid)]; if (smHere(p)) { smBuild(s); s.scheduleInTicks(20, () => { if (smHere(p) && smIn[String(p.uuid)] !== 'in') smArrive(s, p) }) } else { smFly(s, p, false); smStrip(p) } })
PlayerEvents.respawned(e => { smSize(e.server, e.player, 0) })
EntityEvents.death(e => {
  let p = e.entity; if (!p.isPlayer || !p.isPlayer() || !e.server || !smHere(p)) return
  p.setHealth(p.getMaxHealth()); p.setRemainingFireTicks(0); p.removeAllEffects(); e.server.scheduleInTicks(1, () => smLeave(e.server, p)); p.tell(Text.of('The Reducer notices, and brings you back up in one piece.').gold()); e.cancel()
})

// ------------------------------------------------------------------ the big board behind the die
const smBoard = server => {
  if (!smAll(server).length) return
  let S = smGet(server), B = SMG.briefs[S.brief], m = S.best[S.brief], lim = smLim(S.brief), done = {}
  if (smCheck && smCheck.links) smCheck.links.forEach(l => { done[l.from + l.to] = l.done })
  let left = [{ text: 'BRIEF ' + S.brief + ': ' + B.name.toUpperCase() + '\n', color: 'light_purple', bold: true }, { text: SM.say[S.brief] + '\n\n', color: 'gray', bold: false }]
  B.wires.forEach(w => { left.push({ text: SMG.name(w[0]) + ' > ', color: 'white', bold: false }); w[1].split('').forEach((c, i) => left.push({ text: (i ? ', ' : '') + SMG.name(c), color: done[w[0] + c] ? 'green' : 'yellow', bold: false })); left.push({ text: '\n', color: 'white' }) })
  let R = smCheck, right = []
  const row = (name, v, i, unit) => { let n = R.stars[i]; right.push({ text: name + ' ', color: 'gray', bold: false }, { text: v + '  ', color: 'white', bold: false }, { text: smStars(n, 3) + '\n', color: 'gold', bold: false }, { text: n < 3 ? '   next star at ' + lim[i][n - 1] + ' ' + unit + '\n' : '   Halden got ' + SM.par[S.brief][i][2] + ' ' + unit + '\n', color: 'dark_gray', bold: false }) }
  if (R && R.ok) { right.push({ text: 'IT WORKS\n', color: 'green', bold: true }); row('Speed', smGHz(R.steps) + ', ' + R.steps + ' steps', 0, 'steps'); row('Heat', R.heat + ' degrees', 1, 'degrees'); row('Area', R.w + ' by ' + R.h + ', ' + R.area + ' cells', 2, 'cells') }
  else right.push({ text: R ? 'NOT YET\n' : 'NOT TESTED\n', color: 'red', bold: true }, { text: R ? 'Green wires on the list are done.\nYellow ones are not.\n' : 'Right-click the air with the Probe,\nor press Test.\n', color: 'gray', bold: false })
  right.push({ text: '\n' + (m ? 'Best so far: ' + smStars(smSum(m.m), m.m[4] ? 10 : 9) : 'No working design yet'), color: 'yellow', bold: false })
  smCmd(server, 'kill @e[type=minecraft:text_display,tag=bssm]')
  const put = (x, a) => smCmd(server, 'summon minecraft:text_display ' + x + ' ' + (SM.y + 2.2) + ' -16.8 {Tags:["bssm"],alignment:"left",line_width:210,background:0,brightness:{sky:15,block:15},view_range:2f,transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[2.2f,2.2f,2.2f]},text:\'' + JSON.stringify([''].concat(a)).split('\\').join('\\\\').split("'").join("\\'") + '\'}')
  put(-7, left); put(7.5, right)
}

// ------------------------------------------------------------------ the test: read a row a tick, judge it once, then send the signals down the wires
const smTest = (server, p) => { if (smBusy()) return; if (smRun) smStop(server); smRun = { kind: 'scan', row: 0, g: [], lit: {}, who: p.username, brief: smGet(server).brief } }
const smGlow = (level, r, i, sig) => { if (sig) r.lit[i] = 1; else delete r.lit[i]; smPut(level, i, sig) }
// [tick] -> list of [cell, signal]. A driver starts when everything it waits for has arrived. The wire that goes back is not waited for
const smPulse = (g, R, b) => {
  let B = SMG.briefs[b], back = B.back || '', ready = {}, wait = {}, ev = [], end = 0
  const at = (t, i, s) => { t = Math.round(t); (ev[t] || (ev[t] = [])).push([i, s]) }
  R.links.forEach(l => { if (l.from + l.to !== back) (wait[l.to] || (wait[l.to] = [])).push(l) })
  const when = c => { if (ready[c] !== undefined) return ready[c]; let t = 0; (wait[c] || []).forEach(l => { t = Math.max(t, when(l.from) + l.steps) }); return ready[c] = t + (SMG.parts[c][2] && wait[c] ? SMG.cost.gate : 0) }
  smParts(b).forEach(c => { let i = R.pos[c][1] * 24 + R.pos[c][0]; at(when(c), i, 1); end = Math.max(end, when(c)) })
  R.cand.forEach((n, k) => { let w = R.use[k], d = B.wires[w][0], W = SMG.walk(g, n, d), t0 = when(d); n.cells.forEach(j => { let t = W.dist[j]; if (t === undefined) return; at(t0 + t, j, 1 + w % 4); at(t0 + t + 7, j, 0); end = Math.max(end, t0 + t + 7) }) })
  return { ev: ev, end: end }
}
// the cells of the slowest journey, so it can be shown in red
const smSlow = (g, R, b) => {
  let o = [], B = SMG.briefs[b]
  for (let i = 1; i < R.trip.length; i++) {
    let a = R.trip.charAt(i - 1), c = R.trip.charAt(i), best = null
    R.cand.forEach((n, k) => { if (B.wires[R.use[k]][0] !== a || !n.touch[c]) return; let W = SMG.walk(g, n, a); n.touch[c].forEach(j => { if (W.dist[j] !== undefined && (!best || W.dist[j] < best[0])) best = [W.dist[j], j, W.prev] }) })
    if (best) for (let j = best[1]; j !== undefined && j !== -1; j = best[2][j]) o.push(j)
  }
  return o
}
const smStep = server => {
  let r = smRun, level = smLevel(server); if (!smAll(server).length) { if (r.kind === 'lay') { while (r.i < r.list.length) smPut(level, r.list[r.i++], 0) } smRun = null; return }
  if (r.kind === 'lay') { for (let n = 0; n < 40 && r.i < r.list.length; n++) smPut(level, r.list[r.i++], 0); if (r.i >= r.list.length) { smRun = null; if (r.then) r.then() } return }
  if (r.kind === 'scan') {
    for (let x = 0; x < 24; x++) r.g.push(smTok(level, r.row * 24 + x))
    smCmd(server, 'particle minecraft:end_rod 0 ' + (SM.y + 0.5) + ' ' + (SM.z + r.row + 0.5) + ' 6 0 0 0 10'); if (r.row % 4 === 0) smSound(server, 'block.note_block.hat', 0.6, 0.8 + r.row / 24)
    if (++r.row >= 24) { smGrid = r.g; smJudge(server, r) } return
  }
  // pulses at one step every tick, or every second tick on small chips, then the slowest trip in red
  r.t++; let k = r.slow ? r.t / 2 : r.t
  if (k === Math.floor(k) && k <= r.p.end) { (r.p.ev[k] || []).forEach(q => { smGlow(level, r, q[0], q[1]); if (SMG.isPart(r.g[q[0]])) smSound(server, 'block.note_block.bit', 0.7, 0.7 + (q[0] * 7 % 12) / 12) }) }
  else if (k > r.p.end && !r.red) { r.red = r.t; r.trip.forEach(i => smGlow(level, r, i, 5)); smDone(server, r) }
  else if (r.red && r.t > r.red + 60) smStop(server)
}
const smJudge = (server, r) => {
  let level = smLevel(server), b = r.brief, R = SMG.run(r.g, b, smLim(b)); smCheck = R; r.R = R
  if (R.ok) { r.kind = 'pulse'; r.t = -1; r.p = smPulse(r.g, R, b); r.slow = r.p.end < 45; r.trip = smSlow(r.g, R, b); return }
  let done = R.links.filter(l => l.done).length; smSound(server, 'block.note_block.bass', 1, 0.6); smRun = null; smBoard(server)
  smTell(server, Text.of(done + ' of ' + R.links.length + ' connections made.').yellow())
  R.errs.slice(0, 4).forEach(x => { smTell(server, Text.of('  ' + x[0]).red()); x[1].slice(0, 3).forEach(i => { let q = smPos(i); smCmd(server, 'particle minecraft:dust{color:[1.0,0.2,0.15],scale:1.6} ' + (q.getX() + 0.5) + ' ' + (SM.y + 1.2) + ' ' + (q.getZ() + 0.5) + ' 0.15 0.6 0.15 0 24 force') }) })
  if (R.errs.length > 4) smTell(server, Text.of('  And ' + (R.errs.length - 4) + ' more after those.').red())
}
const smDone = (server, r) => {
  let S = smGet(server), R = r.R, b = r.brief, lim = smLim(b), m = [b, R.stars[0], R.stars[1], R.stars[2], smHal(b, R)], old = S.best[b], B = SMG.briefs[b], sum = smSum(m)
  const worth = (q, v) => smSum(q) * 100 - v[0] / lim[0][0] - v[1] / lim[1][0] - v[2] / lim[2][0]
  let V = [R.steps, R.heat, R.area], better = !old || worth(m, V) > worth(old.m, old.v) + 1e-6, gain = old ? Math.max(0, sum - smSum(old.m)) : sum
  let low = S.low[b] || [999, 999, 999]; S.low[b] = low.map((v, i) => Math.min(v, V[i]))
  const line = (t, i, n) => smTell(server, Text.of('  ' + t + '  ').white().append(Text.of(smStars(R.stars[i], 3)).gold()).append(Text.of(R.stars[i] < 3 ? '  next star at ' + lim[i][R.stars[i] - 1] + n : V[i] < low[i] && low[i] < 999 ? '  your best yet' : '').gray()))
  smTell(server, Text.of(B.name + ' works. ' + Math.min(9, sum) + ' of 9 stars.').green())
  line('Speed: ' + smGHz(R.steps) + '. The slowest trip is ' + smWay(R.trip) + ', ' + R.steps + ' steps', 0, ' steps'); line('Heat: ' + R.heat + ' degrees at ' + SMG.name(R.hot), 1, ''); line('Area: ' + R.w + ' by ' + R.h + ', ' + R.area + ' cells', 2, ' cells')
  if (m[4]) smTell(server, Text.of('  That beats all three of Halden\'s own numbers. Ten stars.').light_purple())
  smSound(server, sum >= 9 ? 'ui.toast.challenge_complete' : 'entity.player.levelup', 0.8, 1); let hot = R.pos[R.hot]; smCmd(server, 'particle minecraft:large_smoke ' + (SM.x + hot[0] + 0.5) + ' ' + (SM.y + 0.8) + ' ' + (SM.z + hot[1] + 0.5) + ' 0.1 0.3 0.1 0.01 12')
  let ps = smAll(server); ps.forEach(p => { smAdv(p, B.name.toLowerCase()); if (sum >= 6) smAdv(p, 'six'); if (sum >= 9) smAdv(p, 'nine'); if (m[4]) smAdv(p, 'halden') })
  if (!old && b < 5) { S.open = Math.max(S.open, b + 1); smTell(server, Text.of('Next brief: ' + SMG.briefs[b + 1].name + '. Press Briefs when you want it.').aqua().clickRunCommand('/small brief ' + (b + 1))) }
  if (!old && b === 5) smTell(server, Text.of('It asks what the light is for. Somebody should have told the last one.').light_purple())
  if (better) { S.best[b] = { m: m, v: V, g: SMG.pack(r.g) }; ps.forEach(p => { if (gain > 0) p.give(Item.of('bottledsun:works_token', gain)) }); let q = server.getPlayerList().getPlayerByName(r.who); if (q) { smOld(q, b); smMask(server, q, b) } smTell(server, Text.of('Saved as your best ' + B.name + '.' + (gain > 0 ? ' ' + gain + ' token' + (gain > 1 ? 's' : '') + ', one for each new star.' : '')).yellow()) }
  smDraft(server); smSave(server); smBoard(server); ps.forEach(p => smMeter(server, p))
}

// ------------------------------------------------------------------ masks
const smMask = (server, p, b) => {
  let S = smGet(server), m = S.best[b]; if (!m) { p.tell(Text.of('Nothing to print yet. Get the ' + SMG.briefs[b].name + ' working first.').red()); return }
  let y = smYield(m.m, 5), L = [[SMG.briefs[b].name + ', ' + smStars(smSum(m.m), m.m[4] ? 10 : 9), 'gold'], ['Clean Bench: ' + y.per + ' chips a wafer, up to ' + y.s + '% of them Grade S', 'aqua']]
  server.runCommandSilent('give ' + p.username + ' bottledsun:mask[custom_data={sm:"' + m.m.join('-') + '"},lore=[' + L.map(x => "'" + JSON.stringify({ text: x[0], color: x[1], italic: false }) + "'").join(',') + ']] 1'); p.tell(Text.of('One ' + SMG.briefs[b].name + ' mask. It goes in the barrel under a Clean Bench.').light_purple())
}
// a new best takes the old mask of the same brief out of your pockets
const smOld = (p, b) => { let v = p.inventory; for (let i = 0; i < v.getContainerSize(); i++) { let q = v.getItem(i); if (!q.isEmpty() && String(q.id) === 'bottledsun:mask') { let d = q.get(SM_CD.CUSTOM_DATA); if (d && String(d.copyTag().getString('sm')).indexOf(b + '-') === 0) v.removeItem(i, 1) } } }
const SM_CD = Java.loadClass('net.minecraft.core.component.DataComponents')
// the best mask in a barrel, as numbers
const smMaskIn = box => {
  let best = null
  for (let i = 0; i < box.getContainerSize(); i++) { let q = box.getItem(i); if (q.isEmpty() || String(q.id) !== 'bottledsun:mask') continue; let d = q.get(SM_CD.CUSTOM_DATA), m = d ? String(d.copyTag().getString('sm')).split('-').map(x => parseInt(x)) : []; if (m.length !== 5 || !(m[0] >= 1 && m[0] <= 5) || !m.every(v => v >= 0)) continue; let y = smYield(m, 5), v = y.s * 6 + y.per * 10 - y.duds * 5; if (!best || v > best[0]) best = [v, m] }
  return best ? best[1] : null
}
// one bench batch with a mask: [A, B, C, S]. odds is the bench's own [A, B, C] in percent
const smBatch = (m, room, odds, wafers, rnd) => {
  let y = smYield(m, room), got = [0, 0, 0, 0], c = odds[2] * y.duds, a = odds[0] + odds[2] - c, n = Math.floor(wafers * y.per + rnd())
  for (let i = 0; i < n; i++) { if (rnd() * 100 < y.s) { got[3]++; continue } let r = rnd() * 100; got[r < a ? 0 : r < 100 - c ? 1 : 2]++ }
  return got
}

// ------------------------------------------------------------------ hands off: only the die can be built on, and only with the parts for it
BlockEvents.placed(e => {
  let b = e.block, id = String(b.id), small = String(b.dimension) === SM.dim, ours = SM_ID.test(id); if (!small && !ours) return
  let p = e.player, s = p ? p.server : null, i = small ? smCell(b) : -1, t = SM_TOK[id]
  if (!s || i < 0 || !t || smBusy()) { if (small && p && !ours && p.isCreative()) return; if (p) p.setStatusMessage(Text.of(!small ? 'That only works on the die, in the Small.' : smBusy() ? 'One moment, it is still laying the last design.' : 'Only on your die, please.').red()); e.cancel(); return }
  let level = b.level; smRead(level); smStop(s); let who = p.username
  if (t === 'via') {   // point back at a waiting partner, or away from the wire that feeds it, or the way you are looking
    let x = i % 24, y = Math.floor(i / 24), v = -1; smGrid[i] = '.'
    for (let d = 0; d < 4 && v < 0; d++) for (let k = 1; k <= SMG.reach; k++) { let c = SMG.at(smGrid, x + SMG.D[d][0] * k, y + SMG.D[d][1] * k), w = SMG.V.indexOf(c); if (w >= 0 && w % 2 === d % 2) { if (w === (d + 2) % 4 && !SMG.far(smGrid, x + SMG.D[d][0] * k, y + SMG.D[d][1] * k, w)) v = d; break } }
    if (v < 0) { let n = []; for (let d = 0; d < 4; d++) { let c = SMG.at(smGrid, x + SMG.D[d][0], y + SMG.D[d][1]); if (c === '-' || SMG.isPart(c)) n.push(d) } if (n.length === 1) v = (n[0] + 2) % 4 }
    if (v < 0) v = Math.max(0, SM_DIR.indexOf(String(p.facing).toLowerCase()))
    t = SMG.V.charAt(v)
  }
  if (SMG.isPart(t)) for (let j = 0; j < 576; j++) if (j !== i && smGrid[j] === t) { smGrid[j] = '.'; smFix(level, j, true) }   // there is only one of each, so this is a move
  smGrid[i] = t; smFix(level, i, true); smCheck = null
  if (t === '-') {
    let q = smLast[who]; smLast[who] = i
    if (p.isShiftKeyDown() && q !== undefined && q !== i && smGrid[q] === '-' && (q % 24 === i % 24 || Math.floor(q / 24) === Math.floor(i / 24))) { let d = q % 24 === i % 24 ? 24 : 1, a = Math.min(q, i); for (let j = a + d; j < Math.max(q, i); j += d) if (smGrid[j] === '.') { smGrid[j] = '-'; smFix(level, j, true) } }
  } else if (SMG.isPart(t)) p.setStatusMessage(Text.of(smWants(smGet(s).brief, t)).light_purple())
  if (!p.isCreative()) smFill(s, p)
})
// what one part has to be joined to, in words
const smWants = (b, c) => { let i = [], o = []; SMG.briefs[b].wires.forEach(w => { if (w[0] === c) w[1].split('').forEach(t => o.push(SMG.name(t))); else if (w[1].indexOf(c) >= 0) i.push(SMG.name(w[0])) }); return SMG.name(c) + ':' + (i.length ? ' hears ' + i.join(' and ') : '') + (i.length && o.length ? ',' : '') + (o.length ? ' tells ' + o.join(' and ') : '') }
const smLift = (s, p, level, i, give) => { let t = smGrid[i]; smGrid[i] = '.'; smFix(level, i, false); smCheck = null; if (give && SMG.isPart(t) && smParts(smGet(s).brief).indexOf(t) >= 0) p.give('bottledsun:' + SMG.parts[t][1]) }
BlockEvents.broken(e => {
  let b = e.block; if (String(b.dimension) !== SM.dim) return
  let p = e.player, i = smCell(b); if (i < 0 || !SM_TOK[String(b.id)]) { if (p && p.isCreative()) return; e.cancel(); return }
  if (smBusy()) { e.cancel(); return }
  smRead(b.level); smStop(p.server); smLift(p.server, p, b.level, i, !p.isCreative())
})
const SM_NO = /bucket|pearl|chorus|spawn_egg|flint_and|fire_charge|tnt|boat|minecart|dynamite|grenade|launcher|wrench|terminator|gadget|staff|configurator|portal|teleport/
ItemEvents.rightClicked(e => {
  let p = e.player; if (!e.server || !smHere(p)) return
  let id = String(e.item.id)
  if (id === 'bottledsun:sm_probe') { if (e.server.tickCount - (smAsk[p.username] || -99) > 6) { smAsk[p.username] = e.server.tickCount; smTest(e.server, p) } return }
  if (SM_NO.test(id) && !p.isCreative()) e.cancel()
})
BlockEvents.rightClicked(e => {
  let b = e.block; if (String(b.dimension) !== SM.dim || !e.server) return
  let p = e.player, s = e.server, main = String(e.hand) === 'MAIN_HAND', id = String(b.id), held = String(e.item.id), act = SM.desk[id], i = smCell(b), t = s.tickCount, soon = t - (smAsk[p.username] || -99) < 4
  if (act) { if (main && !soon) { smAsk[p.username] = t; smDesk(s, p, act, b) } e.cancel(); return }
  if (main && held === 'bottledsun:sm_probe') { if (!soon) { smAsk[p.username] = t; if (i >= 0) smProbe(s, p, i); else smTest(s, p) } e.cancel(); return }
  if (main && held === 'bottledsun:sm_snips') {
    if (i >= 0 && !soon && !smBusy()) { smAsk[p.username] = t; let g = smRead(b.level); smStop(s); if (g[i] === '-' || SMG.isVia(g[i])) { smKeep(s); let n = SMG.nets(g).filter(q => q.cells.indexOf(i) >= 0)[0]; n.cells.forEach(j => { smGrid[j] = '.'; smPut(b.level, j, 0) }); smCheck = null } else if (g[i] !== '.') { let c = g[i]; smLift(s, p, b.level, i, true); smPut(b.level, i, 0) } }
    e.cancel(); return
  }
  if (i >= 0 && main && SMG.isVia(smRead(b.level)[i]) && SM.free.indexOf(held) < 0 && !SM_TOK[held]) { if (!soon && !smBusy()) { smAsk[p.username] = t; smStop(s); smGrid[i] = SMG.V.charAt((SMG.V.indexOf(smGrid[i]) + 1) % 4); smFix(b.level, i, true); smCheck = null } e.cancel(); return }
  if (SM_TOK[held] || p.isCreative()) return
  let food = false; try { food = e.item.has(SM_CD.FOOD) } catch (x) { }
  if (!food) e.cancel()
})
const smProbe = (server, p, i) => {
  let g = smRead(smLevel(server)), S = smGet(server), c = g[i]
  if (c === '.' ) { smTest(server, p); return }
  if (c === '*') { p.setStatusMessage(Text.of('Heat sink. It cools every gate it touches, corners too.').aqua()); return }
  if (SMG.isPart(c)) {
    let R = SMG.run(g, S.brief), L = R.links.filter(l => l.from === c || l.to === c)
    p.tell(Text.of(smWants(S.brief, c) + '.').light_purple()); L.forEach(l => p.tell(Text.of('  ' + SMG.name(l.from) + ' > ' + SMG.name(l.to) + (l.done ? ': joined, ' + l.steps + ' steps' : ': not joined')).color(l.done ? 'green' : 'yellow')))
    if (SMG.parts[c][2] && R.pos[c]) p.tell(Text.of('  Runs at ' + SMG.heat(g, R.pos, S.brief)[c] + ' degrees here.').gray()); return
  }
  let n = SMG.nets(g).filter(q => q.cells.indexOf(i) >= 0)[0]; if (!n) return
  let w = n.who.split('').filter(x => x).map(SMG.name)
  if (SMG.isVia(c) && !SMG.far(g, i % 24, Math.floor(i / 24), SMG.V.indexOf(c))) p.tell(Text.of('This via has no partner. Put another one in line with its arrow, no more than six cells away.').yellow())
  p.tell(Text.of(w.length ? 'This wire touches ' + w.join(', ') + '.' : 'This wire touches nothing yet.').aqua())
}

// ------------------------------------------------------------------ the desk and /small, which do the same things
const smOpen = (server, p, b) => {
  let S = smGet(server); if (!(b >= 1 && b <= 5)) return; if (b > S.open) { p.tell(Text.of('Get the ' + SMG.briefs[S.open].name + ' working first.').red()); return } if (b === S.brief) { p.tell(Text.of('That brief is already on the die.').gray()); return }
  smRead(smLevel(server)); smDraft(server); S.brief = b; smSave(server)
  smAll(server).forEach(q => { smStrip(q); smKit(q); smMeter(server, q) }); smLay(server, S.draft[b] ? SMG.unpack(S.draft[b]) : SMG.start(b), () => smBoard(server))
  smTell(server, Text.of('Brief ' + b + ': ' + SMG.briefs[b].name + '. ').light_purple().append(Text.of(SM.say[b]).gray()))
}
const smLoad = (server, p, g, b) => { let S = smGet(server); smKeep(server); if (b !== S.brief) { smDraft(server); S.brief = b; smAll(server).forEach(q => { smStrip(q); smKit(q); smMeter(server, q) }) } smSave(server); smLay(server, SMG.unpack(g), () => smBoard(server)); p.tell(Text.of('Done. /small undo puts the last one back.').aqua()) }
const smMenu = (server, p) => {
  let S = smGet(server), b = S.brief, link = (t, c) => Text.of('[' + t + '] ').aqua().clickRunCommand('/small ' + c)
  p.tell(Text.of(SMG.briefs[b].name + ' designs').light_purple())
  ;[1, 2, 3].forEach(n => p.tell(Text.of('  Slot ' + n + ': ').white().append(link('save', 'save ' + n)).append(S.slot[b + ':' + n] ? link('load', 'load ' + n) : Text.of('empty').gray())))
  let l = Text.of('  ').white(); if (S.best[b]) l = l.append(link('load your best', 'best')); if (S.undo) l = l.append(link('undo', 'undo')); p.tell(l)
}
const smList = (server, p) => {
  let S = smGet(server); p.tell(Text.of('Briefs').light_purple())
  for (let b = 1; b <= 5; b++) { let m = S.best[b], t = Text.of('  ' + b + ' ' + SMG.briefs[b].name + '  ').color(b > S.open ? 'dark_gray' : b === S.brief ? 'white' : 'yellow').append(Text.of(m ? smStars(smSum(m.m), m.m[4] ? 10 : 9) : b > S.open ? 'locked' : 'not done').color(m ? 'gold' : 'gray')); if (b <= S.open && b !== S.brief) t = t.append(Text.of('  [open]').aqua()).clickRunCommand('/small brief ' + b); p.tell(t) }
}
const smWipe = (server, all) => { smKeep(server); let S = smGet(server), g = all ? SMG.start(S.brief) : smRead(smLevel(server)).map(c => SMG.isPart(c) ? c : '.'); smSave(server); if (all) smAll(server).forEach(q => { smStrip(q); smKit(q) }); smLay(server, g, () => smBoard(server)) }
const smDesk = (server, p, act, b) => {
  if (act === 'exit') { smLeave(server, p); return }
  if (act === 'note') {
    let S = smGet(server), k = 0, bd = 1e9; SM.notes.forEach((n, i) => { let d = Math.abs(n[0] - b.x) + Math.abs(n[2] - b.z); if (d < bd) { bd = d; k = i } }); p.tell(Text.of(SM.notes[k][3]).light_purple()); if (S.notes.indexOf(k) >= 0) return
    S.notes.push(k); smSave(server); let all = S.notes.length === SM.notes.length; p.give(Item.of('bottledsun:works_token', 2)); if (all) { p.give('bottledsun:sunshard'); smAll(server).forEach(q => smAdv(q, 'notes')) }
    p.tell(Text.of('Engraving ' + S.notes.length + ' of ' + SM.notes.length + '. 2 tokens' + (all ? ' and a Sunshard.' : '.')).gold()); return
  }
  if (smBusy()) return
  if (act === 'test') smTest(server, p); else if (act === 'brief') smList(server, p); else if (act === 'tray') smTray(server, p); else if (act === 'save') smMenu(server, p); else if (act === 'print') smMask(server, p, smGet(server).brief)
  else if (act === 'wipe') { let all = p.isShiftKeyDown(); smWipe(server, all); p.tell(Text.of(all ? 'Back to a fresh die. /small undo if you did not mean it.' : 'Wires cleared, parts left where they are. Sneak and press it for a completely fresh die. /small undo brings it back.').aqua()) }
}
ServerEvents.basicPublicCommand('small', e => {
  let p = e.player, s = e.server; if (!p) return
  let a = String(e.input || '').trim().split(/\s+/), S = smGet(s), n = parseInt(a[1])
  if (!smHere(p)) { smList(s, p); p.tell(Text.of(S.seen[String(p.uuid)] ? 'Use a Reducer to go down and work on them.' : 'Build a Reducer and right-click it to get there.').gray()); return }
  if (a[0] === 'home') { smLeave(s, p); return }
  if (smBusy()) { p.tell(Text.of('One moment, it is still laying the last design.').gray()); return }
  if (a[0] === 'test') smTest(s, p); else if (a[0] === 'brief') smOpen(s, p, n); else if (a[0] === 'parts') smTray(s, p); else if (a[0] === 'print') smMask(s, p, n >= 1 && n <= 5 ? n : S.brief)
  else if (a[0] === 'save' && n >= 1 && n <= 3) { S.slot[S.brief + ':' + n] = SMG.pack(smRead(smLevel(s))); smSave(s); p.tell(Text.of('Saved in slot ' + n + '.').aqua()) }
  else if (a[0] === 'load' && S.slot[S.brief + ':' + n]) smLoad(s, p, S.slot[S.brief + ':' + n], S.brief)
  else if (a[0] === 'best' && S.best[S.brief]) smLoad(s, p, S.best[S.brief].g, S.brief)
  else if (a[0] === 'undo' && S.undo) smLoad(s, p, S.undo[1], S.undo[0])
  else if (a[0] === 'wipe') smWipe(s, false)
  else { smList(s, p); smMenu(s, p); p.tell(Text.of('Also: /small test, parts, print, wipe, home').gray()) }
})

// ------------------------------------------------------------------ the clock
const smLoop = server => server.players.forEach(p => {
  let id = String(p.uuid), was = smIn[id]
  if (smHere(p)) { if (was !== 'in') { smArrive(server, p); return } smMeter(server, p); return }
  if (was === 'in') { delete smIn[id]; smTidy(server, p) }   // left some other way
})
ServerEvents.tick(ev => {
  let s = ev.server, t = s.tickCount
  if (smRun) { try { smStep(s) } catch (x) { console.error('Small: ' + x); smRun = null } }
  if (smWork && t % 4 === 0) { try { smBuildStep(s) } catch (x) { console.error('Small scenery: ' + x); smWork = null } }
  if (t % 40 === 12) smLoop(s)
})

// ------------------------------------------------------------------ at home: a mask in the barrel under a Clean Bench
// This runs just before the bench's own code in 31_long_lines.js. With a mask it does the batch itself and sets LLB.batch to 0, so the bench finds nothing left to do. Without one it stays out of the way.
BlockEvents.blockEntityTick('bottledsun:clean_bench', e => {
  LLB.batch = 8
  let level = e.level, pos = e.block.pos, q = pos.below(); if (String(BIR.BLOCK.getKey(level.getBlockState(q).getBlock())) !== 'minecraft:barrel') return
  let box = level.getBlockEntity(q); if (!box) return
  let have = bfCount([box]); if (!(have['bottledsun:mask'] > 0)) return
  let n = Math.min(8, have['bottledsun:doped_wafer'] || 0), m = n ? smMaskIn(box) : null; if (!m) return
  LLB.batch = 0
  let free = 0; for (let i = 0; i < box.getContainerSize(); i++) if (box.getItem(i).isEmpty()) free++
  if (free < 4) return
  let room = llScore(llRoom(level, pos, have)), got = smBatch(m, room, llOdds(room), n, Math.random)
  bfTake([box], 'bottledsun:doped_wafer', n)
  if (have['bottledsun:carbon_filter'] > 0 && Math.random() < n / 24) bfTake([box], 'bottledsun:carbon_filter', 1)
  if (have['bottledsun:helium3'] > 0 && Math.random() < n / 128) bfTake([box], 'bottledsun:helium3', 1)
  got.forEach((k, i) => { if (k) bfPut(level, box, q, i === 3 ? 'bottledsun:chip_s' : LLB.chips[i], k) })
  level.spawnParticles('minecraft:end_rod', true, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 0.2, 0.1, 0.2, 8, 0.01)
})
BlockEvents.rightClicked('bottledsun:clean_bench', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server) return
  let q = e.block.pos.below(), box = String(BIR.BLOCK.getKey(e.level.getBlockState(q).getBlock())) === 'minecraft:barrel' ? e.level.getBlockEntity(q) : null, m = box ? smMaskIn(box) : null; if (!m) return
  let room = llRoom(e.level, e.block.pos, bfCount([box])), y = smYield(m, llScore(room) + (room[3][0] ? 0 : 1)), p = e.player
  e.server.scheduleInTicks(1, () => p.tell(Text.of('  Mask: ' + SMG.briefs[m[0]].name + '. ' + y.per + ' chips a wafer, ' + y.s + '% of them Grade S, and ' + (y.duds < 1 ? Math.round(100 - y.duds * 100) + '% fewer duds.' : 'the usual number of duds.')).light_purple()))
})
