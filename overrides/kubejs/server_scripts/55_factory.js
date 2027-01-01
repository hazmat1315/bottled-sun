// Bottled Sun: factory orders, the Bottle, town orders, surplus, patents, drones, planets.
// Machines sit on barrels, so belts, hoppers, funnels, pipes and AE2 can all feed them. Each is checked once every 10 seconds, never every tick.
const BSF = {
  // one unit of each order. 'a|b' means either
  orders: [
    { units: 45, parts: [['create:iron_sheet', 3, 'Iron Sheets'], ['create:copper_sheet', 2, 'Copper Sheets'], ['create:andesite_alloy', 4, 'Andesite Alloy']] },
    { units: 70, parts: [['create:brass_sheet', 3, 'Brass Sheets'], ['create:electron_tube', 2, 'Electron Tubes'], ['create:andesite_alloy', 4, 'Andesite Alloy']] },
    { units: 90, parts: [['create:crushed_raw_iron', 6, 'Crushed Iron'], ['create:crushed_raw_copper', 4, 'Crushed Copper'], ['bottledsun:core_sample', 1, 'Core Samples'], ['create:brass_sheet', 2, 'Brass Sheets']] },
    { units: 100, parts: [['mekanism:ingot_steel|tfmg:steel_ingot|sta:steel_ingot', 4, 'Steel'], ['tfmg:cast_iron_ingot|createbigcannons:cast_iron_ingot', 2, 'Cast Iron'], ['create:electron_tube', 1, 'Electron Tubes'], ['create:copper_sheet', 3, 'Copper Sheets']] },
    { units: 110, parts: [['tfmg:plastic_sheet', 2, 'Plastic'], ['mekanism:ingot_steel|tfmg:steel_ingot|sta:steel_ingot', 3, 'Steel'], ['create:precision_mechanism', 1, 'Precision Mechanisms'], ['create:brass_sheet', 2, 'Brass Sheets']] },
    { units: 120, parts: [['sta:yellowcake', 2, 'Yellowcake'], ['sta:zirconium_ingot', 2, 'Zirconium'], ['tfmg:plastic_sheet', 2, 'Plastic'], ['mekanism:ingot_steel|tfmg:steel_ingot|sta:steel_ingot', 2, 'Steel']] },
    { units: 120, parts: [['sta:steel_casing', 2, 'Steel Casings'], ['ae2:engineering_processor|bottledsun:chip_a', 1, 'Engineering Processors or Grade A Chips'], ['mekanism:ingot_steel|tfmg:steel_ingot|sta:steel_ingot', 4, 'Steel'], ['tfmg:plastic_sheet', 1, 'Plastic']] },
    { units: 120, parts: [['create:iron_sheet', 8, 'Iron Sheets'], ['create:brass_sheet', 4, 'Brass Sheets'], ['bottledsun:core_sample', 1, 'Core Samples'], ['mekanism:ingot_steel|tfmg:steel_ingot|sta:steel_ingot', 6, 'Steel'], ['tfmg:plastic_sheet', 3, 'Plastic'], ['sta:yellowcake', 2, 'Yellowcake'], ['sta:steel_casing', 2, 'Steel Casings'], ['mekanism:basic_control_circuit|bottledsun:chip_b|bottledsun:chip_a', 1, 'Basic Circuits or Chips']] },
    { units: 130, parts: [['mekanism:hdpe_sheet', 1, 'HDPE'], ['mekanism:alloy_atomic', 1, 'Atomic Alloy'], ['mekanism:ingot_steel|tfmg:steel_ingot|sta:steel_ingot', 6, 'Steel'], ['create:precision_mechanism', 2, 'Precision Mechanisms'], ['sta:zirconium_ingot', 3, 'Zirconium'], ['create:electron_tube', 2, 'Electron Tubes']] },
    { units: 140, parts: [['tfmg:aluminum_sheet', 6, 'Aluminium Sheets'], ['ae2:silicon|tfmg:silicon_ingot', 6, 'Silicon'], ['northstar:titanium_ingot', 2, 'Titanium'], ['tfmg:plastic_sheet', 3, 'Plastic'], ['mekanism:ingot_steel|tfmg:steel_ingot|sta:steel_ingot', 8, 'Steel'], ['mekanism:advanced_control_circuit', 1, 'Advanced Circuits']] }
  ],
  mult: [0.5, 1, 1.25, 1.5], free: [4, 2, 2, 2],
  names: ['The First Order', 'The Brass Order', 'The Deep Order', 'The Steel Order', 'The Plastics Order', 'The Yellow Order', 'The Casing Order', 'First Light', 'The Quiet Order', 'The Sky Order'],
  coreNames: ['Andesite Core', 'Brass Core', 'Deep Core', 'Pressure Core', 'Logic Core', 'Fissile Core', 'Critical Core', 'Plasma Core', 'Bottled Sun', 'Revision 10'],
  perks: ['The Fitting Jig: pipes, funnels and belts, lots at a time.', 'The Stamping Die: 8 ingots become 8 sheets by hand.', 'Long arms: you can build and reach 3 blocks further.', 'The Heavy Mould: heavy plate, steel sheet and pipe in bulk.', 'Site boots: you step up full blocks and falling no longer hurts much.', 'Flight: you can fly freely within 160 blocks of the Bottle.', 'Site radio: you run faster, and prospector drones can fly.', 'First Light: you can fly anywhere in the Overworld, and the fusion controller can be built.', 'Quiet Hands: everything breaks half again as fast.', 'Sky Legs: you jump over full blocks and a bit. Seal X builds railguns.'],
  gifts: ['bottledsun:pipe_jig', 'bottledsun:stamping_die', null, 'bottledsun:casting_mould', null, null, null, null, null, null],
  // surplus: points per item. 100 points make a token
  worth: { 'create:andesite_alloy': 0.2, 'create:iron_sheet': 1.5, 'create:copper_sheet': 1.5, 'create:golden_sheet': 2, 'minecraft:iron_ingot': 1, 'minecraft:copper_ingot': 1, 'minecraft:gold_ingot': 1.5, 'create:zinc_ingot': 1, 'create:brass_ingot': 2, 'create:brass_sheet': 2, 'create:electron_tube': 5, 'create:precision_mechanism': 12, 'create:crushed_raw_iron': 0.8, 'create:crushed_raw_copper': 0.8, 'create:crushed_raw_zinc': 0.8, 'create:crushed_raw_gold': 1, 'mekanism:ingot_steel': 3, 'tfmg:steel_ingot': 3, 'sta:steel_ingot': 3, 'tfmg:cast_iron_ingot': 1.5, 'tfmg:coal_coke': 1.5, 'tfmg:slag': 0.5, 'tfmg:plastic_sheet': 6, 'tfmg:circuit_board': 20, 'bottledsun:hotwork_ingot': 8, 'bottledsun:refractory_tile': 3, 'bottledsun:slag_wool': 0.5, 'bottledsun:manganese_dust': 2, 'bottledsun:platinum_nugget': 3, 'bottledsun:platinum_ingot': 27, 'bottledsun:benthium_nugget': 5, 'bottledsun:benthium_ingot': 45, 'bottledsun:chip_a': 16, 'bottledsun:chip_b': 8, 'bottledsun:chip_c': 3, 'bottledsun:supermagnet': 12, 'bottledsun:quasicrystal': 40, 'bottledsun:mirror_film': 2, 'bottledsun:exotic_matter': 150, 'tfmg:steel_mechanism': 15, 'sta:yellowcake': 5, 'sta:zirconium_ingot': 3, 'sta:steel_casing': 4, 'ae2:engineering_processor': 6, 'ae2:logic_processor': 5, 'ae2:calculation_processor': 5, 'mekanism:basic_control_circuit': 8, 'mekanism:hdpe_sheet': 10, 'bottledsun:salvage': 6, 'mekanism:ingot_osmium': 1.5, 'mekanism:ingot_tin': 1, 'mekanism:ingot_lead': 1, 'tfmg:nickel_ingot': 1.5, 'minecraft:quartz': 0.8, 'minecraft:redstone': 0.3, 'minecraft:lapis_lazuli': 0.2 },
  // town orders: [needs stage, item, name, amount, tokens]
  town: [[4, 'bottledsun:hotwork_ingot', 'Hotwork Steel', 48, 10], [4, 'bottledsun:refractory_tile', 'Refractory Tiles', 64, 7], [4, 'bottledsun:slag_wool', 'Slag Wool', 128, 4], [4, 'tfmg:nickel_ingot', 'Nickel', 96, 6], [4, 'bottledsun:manganese_dust', 'Manganese Dust', 64, 5], [4, 'bottledsun:platinum_nugget', 'Platinum Nuggets', 48, 8], [4, 'bottledsun:benthium_ingot', 'Benthium', 4, 10], [4, 'bottledsun:chip_c', 'Grade C Chips', 128, 6], [5, 'bottledsun:chip_a', 'Grade A Chips', 48, 14], [5, 'bottledsun:supermagnet', 'Supermagnets', 16, 10], [10, 'bottledsun:quasicrystal', 'Quasicrystals', 24, 16], [10, 'bottledsun:mirror_film', 'Mirror Film', 192, 14], [10, 'bottledsun:exotic_matter', 'Exotic Matter', 8, 20], [4, 'bottledsun:abyssal_nodule', 'Abyssal Nodules', 128, 8], [3, 'bottledsun:cinder', 'Cinder', 64, 7], [9, 'mekanism:hdpe_sheet', 'HDPE', 96, 14], [9, 'tfmg:aluminum_sheet', 'Aluminium Sheets', 512, 12], [10, 'bottledsun:pressure_alloy', 'Pressure Alloy', 24, 16], [0, 'create:andesite_alloy', 'Andesite Alloy', 64, 2], [0, 'create:iron_sheet', 'Iron Sheets', 96, 3], [0, 'create:copper_sheet', 'Copper Sheets', 96, 3], [0, 'minecraft:bread', 'Bread', 64, 2], [0, 'create:shaft', 'Shafts', 128, 2], [0, 'create:cogwheel', 'Cogwheels', 128, 3], [0, 'aeronautics:white_envelope', 'Balloon Envelope', 128, 3], [0, 'offroad:tire', 'Tires', 24, 3], [1, 'simulated:docking_connector', 'Docking Connectors', 8, 6], [1, 'simulated:red_portable_engine', 'Portable Engines', 4, 7], [1, 'create:brass_ingot', 'Brass', 128, 4], [1, 'create:electron_tube', 'Electron Tubes', 48, 5], [1, 'create:precision_mechanism', 'Precision Mechanisms', 24, 6], [1, 'create:brass_casing', 'Brass Casings', 96, 4], [2, 'create:crushed_raw_iron', 'Crushed Iron', 384, 5], [2, 'minecraft:redstone', 'Redstone', 256, 4], [2, 'create:sturdy_sheet', 'Sturdy Sheets', 24, 5], [3, 'mekanism:ingot_steel', 'Steel Ingots', 256, 8], [3, 'tfmg:coal_coke', 'Coal Coke', 256, 6], [3, 'tfmg:steel_mechanism', 'Steel Mechanisms', 16, 8], [4, 'tfmg:plastic_sheet', 'Plastic', 192, 10], [4, 'ae2:engineering_processor', 'Engineering Processors', 64, 8], [4, 'tfmg:circuit_board', 'Circuit Boards', 16, 12], [5, 'sta:yellowcake', 'Yellowcake (they say it is for a school)', 96, 10], [5, 'sta:zirconium_ingot', 'Zirconium', 96, 8], [6, 'sta:steel_casing', 'Steel Casings', 96, 12], [7, 'mekanism:basic_control_circuit', 'Basic Circuits', 96, 12], [7, 'mekanism:hdpe_sheet', 'HDPE', 64, 14]],
  who: ['Lower Halden Parish Council', 'The Greasy Sprocket (est. 1911)', 'A Mr. Pugh, of Wallsend', 'Upper Cinder Bowls Club', 'The Museum of Almost', 'Nether Wick Post Office', 'Widow Harrow and her nine sons', 'Coldpress Cricket Club', 'The Ministry (which one? yes)', 'Crater Lane Residents Association', 'St. Gasket\'s Primary School', 'A man called Terry'],
  // patents: [id, name, needs stage, what it does]
  patents: [['cold_alloy', 'Cold Alloy', 0, 'Andesite straight into andesite alloy. No iron.'], ['tube', 'Tube Stamping', 1, 'One polished rose quartz makes two electron tubes.'], ['one_pass', 'One-Pass Mechanism', 1, 'One gold sheet, one hit, a precision mechanism two times in three.'], ['assay', 'Deep Assay', 2, 'Core samples crack open into gold, some nickel and the odd diamond.'], ['direct_steel', 'Direct Reduction', 3, 'Cast iron into steel, one time in two. No coke, no smog.'], ['dry_coke', 'Dry Coking', 3, 'Coal into coke on a belt. No ovens, no creosote, no smog.'], ['bioplastic', 'Kelp Plastic', 4, 'Dried kelp blocks into plastic. No oil at all.'], ['printed', 'Printed Circuits', 4, 'An engineering processor becomes a circuit board, half the time.'], ['rich_ore', 'Rich Leach', 5, 'Crushed uranium straight into yellowcake, one and a bit each.'], ['fluor', 'Fluoride Bloom', 5, 'Raw fluorite into three fluoride.'], ['cast_vessel', 'Cast Vessel', 6, 'One steel casing makes two reactor vat blocks.'], ['cold_infuse', 'Cold Infusion', 7, 'Copper into infused alloy without redstone or an infuser.'], ['seeding', 'Polonium Seeding', 7, 'Nuclear waste becomes a polonium pellet, one time in eight.']],
  drones: { 'northstar:moon': ['The Moon', [['northstar:raw_titanium_ore', 24], ['northstar:raw_glowstone_ore', 12], ['bottledsun:helium3', 2]]], 'northstar:earth_orbit': ['The Asteroids', [['minecraft:raw_iron', 48], ['mekanism:raw_osmium', 32], ['bottledsun:helium3', 1], ['minecraft:diamond', 3]]], 'northstar:mars': ['Mars', [['northstar:raw_martian_iron_ore', 32], ['northstar:volcanic_ash_item', 24], ['minecraft:raw_gold', 24], ['minecraft:redstone', 48]]], 'northstar:venus': ['Venus', [['northstar:volcanic_ash_item', 32], ['minecraft:quartz', 48], ['northstar:raw_titanium_ore', 24]]], 'northstar:mercury': ['Mercury', [['northstar:raw_tungsten_ore', 24], ['minecraft:lapis_lazuli', 48], ['minecraft:raw_copper', 48]]] }
}
const BSF_MACH = ['bottledsun:intake', 'bottledsun:surplus_bin', 'bottledsun:dispatch_hatch', 'bottledsun:drone_pad']
let bsMachRead = false, bsMach = {}, bsFac = null, bsWait = '', bsRate = 0

// everything lives in one saved record
const bfGet = server => {
  if (bsFac) return bsFac
  let s = server.persistentData.getString('bsfactory')
  bsFac = s ? JSON.parse(s) : {}
  let def = { done: 0, prog: 0, stand: 0, standProg: 0, seal: 0, plinth: null, built: 0, up: {}, patents: [], offer: null, pts: 0, day: -1, dayTok: 0, towns: [], townDone: 0, seen: {}, pads: {}, t0: 0, times: [] }
  if (s && !bsFac.v) bsFac.oldGifts = bsFac.done >= 1
  bsFac.v = 2
  for (let k in def) if (bsFac[k] === undefined || bsFac[k] === null && def[k] !== null) bsFac[k] = def[k]
  return bsFac
}
const bfSave = server => server.persistentData.putString('bsfactory', JSON.stringify(bsFac))
ServerEvents.loaded(e => { bsFac = null; bfBook = null; bsMach = {}; bsMachRead = false; bfGet(e.server) })

// how many orders are open at this stage: one per Core, the ninth after the first ending, the tenth with the plans for Revision 10
const bfCap = stage => Math.min(BSF.orders.length, stage < 9 ? Math.min(8, stage) : stage < 11 ? 9 : 10)
const bfUnits = g => Math.max(1, Math.round(BSF.orders[g - 1].units * BSF.mult[BSD.n]))
const bfId = st => String(BIR.ITEM.getKey(st.getItem()))
const bfBoxes = (over, pos, wide) => {
  let r = []
  for (let dx = wide ? -1 : 0; dx <= (wide ? 1 : 0); dx++) for (let dz = wide ? -1 : 0; dz <= (wide ? 1 : 0); dz++) {
    let q = pos.offset(dx, 0, dz)
    if (!over.hasChunk(q.getX() >> 4, q.getZ() >> 4)) continue
    if (String(BIR.BLOCK.getKey(over.getBlockState(q).getBlock())) !== 'minecraft:barrel') continue
    let b = over.getBlockEntity(q); if (b) r.push(b)
  }
  return r
}
const bfCount = boxes => { let c = {}; boxes.forEach(b => { for (let i = 0; i < b.getContainerSize(); i++) { let s = b.getItem(i); if (!s.isEmpty()) { let k = bfId(s); c[k] = (c[k] || 0) + s.getCount() } } }); return c }
const bfTake = (boxes, id, n) => { for (let j = 0; j < boxes.length && n > 0; j++) { let b = boxes[j]; for (let i = 0; i < b.getContainerSize() && n > 0; i++) { let s = b.getItem(i); if (!s.isEmpty() && bfId(s) === id) { let k = Math.min(n, s.getCount()); b.removeItem(i, k); n -= k } } b.setChanged() } return n }
const bfPut = (over, box, pos, id, n) => {
  while (n > 0) {
    let max = Item.of(id).getMaxStackSize(), k = Math.min(max, n), st = Item.of(id, k), left = k
    for (let i = 0; i < box.getContainerSize() && left > 0; i++) { let s = box.getItem(i); if (!s.isEmpty() && bfId(s) === id && s.getCount() < max) { let a = Math.min(left, max - s.getCount()); s.grow(a); left -= a } }
    for (let i = 0; i < box.getContainerSize() && left > 0; i++) if (box.getItem(i).isEmpty()) { box.setItem(i, Item.of(id, left)); left = 0 }
    if (left > 0) over.getBlock(pos.above(2)).popItem(Item.of(id, left))
    box.setChanged(); n -= k
  }
}
const bfFx = (server, pos, what, snd) => {
  let c = (pos.getX() + 0.5) + ' ' + (pos.getY() + 2.1) + ' ' + (pos.getZ() + 0.5)
  server.runCommandSilent('particle ' + what + ' ' + c + ' 0.25 0.2 0.25 0.02 8'); if (snd) server.runCommandSilent('playsound ' + snd + ' block @a ' + c + ' 0.6 1')
}

// ------------------------------------------------------------------ factory orders
const bfIntake = (server, over, pos, dt) => {
  let F = bfGet(server), stage = bsData(server).getInt('stage')
  let g = F.done < bfCap(stage) ? F.done + 1 : 0, stand = false
  if (!g) { if (!F.stand || F.stand > F.done) return; g = F.stand; stand = true }
  let boxes = bfBoxes(over, pos, true), have = bfCount(boxes), parts = BSF.orders[g - 1].parts
  let made = 0, miss = null
  while (F.allow >= 1) {
    miss = null
    let take = []
    for (let i = 0; i < parts.length; i++) {
      let need = parts[i][1], ids = parts[i][0].split('|')
      for (let j = 0; j < ids.length && need > 0; j++) { let k = Math.min(need, have[ids[j]] || 0); if (k > 0) { take.push([ids[j], k]); need -= k } }
      if (need > 0 && !miss) miss = parts[i][2]
    }
    if (miss) break
    take.forEach(t => { bfTake(boxes, t[0], t[1]); have[t[0]] -= t[1] })
    F.allow--; made++
    if (stand) { F.standProg++; if (F.standProg >= 5) { F.standProg = 0; bfPut(over, over.getBlockEntity(pos), pos, 'bottledsun:seal_' + g, 1) } }
    else {
      if (F.prog === 0) F.t0 = over.getLevelData().getGameTime()
      F.prog++
      if (F.prog >= bfUnits(g)) { bfDone(server, over, pos, over.getBlockEntity(pos), g); break }
    }
  }
  if (made || !bsWait) bsWait = miss || ''; else if (miss) bsWait = miss
  bsRate = bsRate * 0.8 + made * 6 * 0.2
  if (made) bfFx(server, pos, 'minecraft:electric_spark', 'minecraft:block.piston.contract')
}
const bfDone = (server, over, pos, box, g) => {
  let F = bfGet(server); F.done = g; F.prog = 0; F.stand = g; F.standProg = 0
  let free = g === 8 ? 1 : g === 9 ? 2 : BSF.free[BSD.n]
  bfPut(over, box, pos, 'bottledsun:seal_' + g, free)
  let mins = Math.max(1, Math.round((over.getLevelData().getGameTime() - F.t0) / 1200)), last = F.times.length ? F.times[F.times.length - 1] : 0
  F.times.push(mins)
  bsTitle(server, 'ORDER FILLED', BSF.names[g - 1] + '. The Bottle grows.', 'gold')
  server.runCommandSilent('execute as @a at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 0.8 1')
  bsSay(server, free + (free === 1 ? ' Works Seal is' : ' Works Seals are') + ' in the middle barrel. Right-click the Intake to take ' + (free === 1 ? 'it' : 'them') + '. ' + (g < 8 ? 'The ' + BSF.coreNames[g] + ' needs one per run.' : ['The fusion controller needs one.', 'The Crater Gate needs one.', 'Every railgun needs one.'][g - 8]), 'gold')
  bsSay(server, 'New perk. ' + BSF.perks[g - 1], 'aqua')
  bsSay(server, 'Run time ' + mins + ' min' + (last ? ' (last order: ' + last + ')' : '') + '. Air: ' + BSW.names[bsLevel(bsData(server).getDouble('smog'))] + '. The Intake now makes extra seals, one per 5 units. Right-click it to choose which, or stop it.', 'gray')
  let gift = g === 2 && F.oldGifts ? 'bottledsun:pipe_jig' : BSF.gifts[g - 1]   // worlds from 2.0.0 got these two the other way round
  if (gift) server.players.forEach(p => p.give(gift))
  server.players.forEach(p => bfPerks(p, F))
  bfGrow(server, over); bfSave(server)
}

// ------------------------------------------------------------------ the Bottle: one stage per order, laid layer by layer so it never stutters
const BF_RAD = [4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 3, 2, 2, 2, 2, 2]
const BF_LAYERS = [[0, 1], [2, 3], [4, 5], [6, 7], [8, 9], [10, 11, 12], [13, 14, 15, 16], [17], [18], [19]]
const bfRing = (r, fill) => { let o = []; for (let x = -r; x <= r; x++) for (let z = -r; z <= r; z++) { let d = Math.sqrt(x * x + z * z); if (d < r + 0.5 && (fill || d >= r - 0.5)) o.push([x, z]) } return o }
const bfLayer = y => {
  let r = BF_RAD[y], o = []
  if (y === 0) { bfRing(r, true).forEach(c => { if (c[0] || c[1]) o.push([c[0], -1, c[1], 'bottle_frame']) }); bfRing(r, false).forEach(c => { if (!(c[1] === r && Math.abs(c[0]) <= 1)) o.push([c[0], 0, c[1], 'bottle_frame']) }); return o }
  if (y === 18) { bfRing(7, false).forEach(c => o.push([c[0], 8, c[1], 'bottle_frame'])); return o }   // after the first ending the Bottle gets rings
  if (y === 19) { bfRing(9, false).forEach((c, i) => o.push([c[0], 12, c[1], i % 3 ? 'bottle_frame' : 'bottle_light_gold'])); return o }
  if (y === 17) { bfRing(r, true).forEach(c => o.push([c[0], y, c[1], 'bottle_frame'])); return o }
  let shelf = y > 0 && BF_RAD[y - 1] > r
  bfRing(shelf ? BF_RAD[y - 1] : r, shelf).forEach(c => {
    let d = Math.sqrt(c[0] * c[0] + c[1] * c[1]); if (shelf && d < r - 0.5) return
    if (y < 3 && c[1] === r && Math.abs(c[0]) <= 1) return   // the door
    let rib = c[0] === 0 || c[1] === 0 || y === 10
    o.push([c[0], y, c[1], rib && !(y < 3 && c[1] === r) ? 'bottle_frame' : 'bottle_glass'])
  })
  return o
}
const bfSun = () => { let o = []; for (let x = -2; x <= 2; x++) for (let y = -2; y <= 2; y++) for (let z = -2; z <= 2; z++) if (x * x + y * y + z * z < 5.6) o.push([x, y + 7, z, 'bottle_light']); return o }
const bfLay = (server, over, list, delay) => {
  let F = bfGet(server), P = F.plinth
  server.scheduleInTicks(delay, () => {
    if (!F.plinth || F.plinth.x !== P.x || F.plinth.z !== P.z) return
    list.forEach(b => {
      let q = new BPos(P.x + b[0], P.y + b[1], P.z + b[2]), st = over.getBlockState(q), id = String(BIR.BLOCK.getKey(st.getBlock()))
      if (st.isAir() || st.canBeReplaced() || b[1] === -1 && /^minecraft:(grass_block|dirt|coarse_dirt|podzol|sand|red_sand|gravel|stone|snow_block)$|^biomesoplenty:.*(grass_block|sand|dirt)$/.test(id)) over.getBlock(q).set('bottledsun:' + b[3])
    })
    server.runCommandSilent('playsound minecraft:block.amethyst_block.chime block @a ' + P.x + ' ' + P.y + ' ' + P.z + ' 2 ' + (0.6 + Math.random() * 0.6))
  })
}
const bfGrow = (server, over) => {
  let F = bfGet(server); if (!F.plinth) return
  let t = 5
  for (let s = 0; s < Math.min(F.done, BF_LAYERS.length); s++) if (s >= F.built) BF_LAYERS[s].forEach(y => { bfLay(server, over, bfLayer(y), t); t += 12 })
  F.built = Math.max(F.built, F.done)
  if (bsData(server).getInt('sun') > 0 && !F.sunIn) { F.sunIn = true; bfLay(server, over, bfSun(), t + 20) }
}
const bfFold = (level, P) => { let all = bfSun(); for (let y = 0; y < 20; y++) all = all.concat(bfLayer(y)); all.forEach(b => { let q = level.getBlock(new BPos(P.x + b[0], P.y + b[1], P.z + b[2])); if (/^bottledsun:bottle_(frame|glass|light|light_gold)$/.test(String(q.id))) q.set(b[1] === -1 ? 'minecraft:dirt' : 'minecraft:air') }) }
BlockEvents.placed('bottledsun:bottle_plinth', e => {
  if (!e.server || String(e.level.dimension) !== 'minecraft:overworld') return
  let F = bfGet(e.server), O = F.plinth
  // a Plinth moved by a machine or a command still counts as gone
  if (O && (O.x === e.block.x && O.y === e.block.y && O.z === e.block.z || String(e.level.getBlock(new BPos(O.x, O.y, O.z)).id) !== 'bottledsun:bottle_plinth')) { bfFold(e.level, O); F.plinth = null }
  if (F.plinth) { if (e.player) e.player.tell(Text.of('There is already a Bottle at ' + F.plinth.x + ', ' + F.plinth.z + '. Break that Plinth first. (This one just looks nice.)').red()); return }
  F.plinth = { x: e.block.x, y: e.block.y, z: e.block.z }; F.built = 0; F.sunIn = false
  if (e.player) e.player.tell(Text.of('The Bottle will grow here: 9 wide, 19 tall. Anything already standing in the way is left alone.').gold())
  bfGrow(e.server, e.level); bfSave(e.server)
})
BlockEvents.broken('bottledsun:bottle_plinth', e => {
  let F = bfGet(e.server), P = F.plinth; if (!P || P.x !== e.block.x || P.z !== e.block.z || P.y !== e.block.y) return
  F.plinth = null; bfFold(e.level, P)
  bfSave(e.server)
})
const bfPlinthAsk = e => {
  let F = bfGet(e.server), id = String(e.item.id)
  if (!F.plinth && String(e.level.dimension) === 'minecraft:overworld') F.plinth = { x: e.block.x, y: e.block.y, z: e.block.z }
  if (id.startsWith('bottledsun:upgrade_')) {
    let k = id.substring(19)
    if (F.up[k]) { e.player.tell(Text.of('That one is already fitted. A second does nothing.').gray()); return }
    F.up[k] = true; e.item.shrink(1); bfSave(e.server); bfFx(e.server, e.block.pos.below(), 'minecraft:end_rod', 'minecraft:block.beacon.activate')
    e.player.tell(Text.of('Fitted. ' + { moon: 'Scrubbers now cancel twice as much smog.', mars: 'You get 90 seconds of warning, and attacks are smaller.', venus: 'The Intake runs twice as fast.', mercury: 'Drones bring back double.' }[k]).aqua()); return
  }
  bfTell(e.server, e.player)
  F.built = 0; F.sunIn = false; bfGrow(e.server, e.level)   // repairs any gaps
}
BlockEvents.rightClicked('bottledsun:bottle_plinth', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server) return
  bfPlinthAsk(e)
  if (!e.player.isShiftKeyDown()) e.cancel()
})
const bfTell = (server, p) => {
  let F = bfGet(server), stage = bsData(server).getInt('stage'), t = s => p.tell(s)
  t(Text.of('The Bottle: ' + F.done + ' of ' + (stage < 9 ? 8 : 10) + ' orders filled.').gold())
  if (F.done < (stage < 9 ? 8 : 10)) {
    let open = F.done < bfCap(stage), o = BSF.orders[F.done], n = bfUnits(F.done + 1)
    t(Text.of(BSF.names[F.done] + (open ? ': ' + Math.floor(F.prog * 100 / n) + '%' + (bsWait ? ', waiting on ' + bsWait : '') : ': opens when you have the ' + BSF.coreNames[F.done])).yellow())
    o.parts.forEach(x => t(Text.of('  ' + x[2] + ': ' + (x[1] * (n - (open ? F.prog : 0))) + ' to go (' + (x[1] * 6 * (F.up.venus ? 2 : 1)) + ' a minute at full speed)').gray()))
  }
}
const bfAsk = e => {
  let F = bfGet(e.server), stage = bsData(e.server).getInt('stage')
  // finished seals sit in the middle barrel, walled in by the other eight. Hand them over
  let mid = e.level.getBlockEntity(e.block.pos.below()), got = 0
  if (mid && mid.getContainerSize) for (let i = 0; i < mid.getContainerSize(); i++) { let s = mid.getItem(i); if (!s.isEmpty() && /^bottledsun:seal_/.test(bfId(s))) { got += s.getCount(); e.player.give(s.copy()); mid.setItem(i, Item.empty); mid.setChanged() } }
  if (got) { e.player.tell(Text.of(got === 1 ? 'One Works Seal.' : got + ' Works Seals.').gold()); return }
  if (F.done < bfCap(stage) || F.done === 0) { bfTell(e.server, e.player); return }
  F.stand = F.stand >= F.done ? 0 : F.stand + 1; F.standProg = 0; bfSave(e.server)
  if (F.stand) { e.player.tell(Text.of('Extra seals: Works Seal ' + ['I', 'II', 'III', 'IV', 'V', 'VI', 'VII', 'VIII', 'IX', 'X'][F.stand - 1] + '. One per 5 units of:').gold()); BSF.orders[F.stand - 1].parts.forEach(x => e.player.tell(Text.of('  ' + x[1] + ' ' + x[2]).gray())) }
  else e.player.tell(Text.of('Extra seals: off. Right-click again to change it.').gold())
}
BlockEvents.rightClicked('bottledsun:intake', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server) return
  bfAsk(e)
  if (!e.player.isShiftKeyDown()) e.cancel()   // or the block in your hand ends up on its side
})

// ------------------------------------------------------------------ perks
const bfPerks = (p, F) => {
  let s = p.server, n = p.username, at = (a, v) => s.runCommandSilent('attribute ' + n + ' ' + a + ' base set ' + v)
  at('minecraft:player.block_interaction_range', F.done >= 3 ? 7.5 : 4.5)
  at('minecraft:generic.step_height', F.done >= 5 ? 1.1 : 0.6)
  at('minecraft:generic.safe_fall_distance', F.done >= 5 ? 24 : 3)
  at('minecraft:generic.movement_speed', F.done >= 7 ? 0.115 : 0.1)
  at('minecraft:player.block_break_speed', F.done >= 9 ? 1.5 : 1)
  at('minecraft:generic.jump_strength', F.done >= 10 ? 0.55 : 0.42)
}
const bfFly = (p, F) => {
  if (typeof byFlies !== 'undefined' && byFlies(p)) return
  let near = String(p.level.dimension) === 'minecraft:overworld' && (F.done >= 8 || F.done >= 6 && F.plinth && Math.hypot(p.x - F.plinth.x, p.z - F.plinth.z) < 160)
  if (near === !!p.persistentData.getBoolean('bsFly')) return
  p.persistentData.putBoolean('bsFly', near); p.server.runCommandSilent('attribute ' + p.username + ' neoforge:creative_flight base set ' + (near ? 1 : 0))
  p.setStatusMessage(Text.of(near ? 'The Bottle holds you up. Double-tap jump to fly.' : 'You have left the site. Gravity resumes.').gold())
  if (!near) p.potionEffects.add('minecraft:slow_falling', 200, 0, true, false)
}
PlayerEvents.loggedIn(e => { e.player.persistentData.putBoolean('bsFly', false); bfPerks(e.player, bfGet(e.server)); bfTowns(e.server) })
PlayerEvents.respawned(e => { e.server.runCommandSilent('attribute ' + e.player.username + ' neoforge:creative_flight base set 0'); e.player.persistentData.putBoolean('bsFly', false); bfPerks(e.player, bfGet(e.server)) })

// ------------------------------------------------------------------ surplus bin
const bfBin = (server, over, pos) => {
  let F = bfGet(server), box = over.getBlockEntity(pos); if (!box) return
  let day = Math.floor(over.getLevelData().getDayTime() / 24000); if (day !== F.day) { F.day = day; F.dayTok = 0 }
  let pts = 0
  for (let i = 0; i < box.getContainerSize(); i++) { let s = box.getItem(i); if (s.isEmpty()) continue; let w = BSF.worth[bfId(s)]; if (w) { pts += w * s.getCount(); box.setItem(i, Item.empty) } }
  if (!pts) return
  let full = Math.max(0, (40 - F.dayTok) * 100 - F.pts)
  F.pts += pts <= full ? pts : full + (pts - full) / 2
  let n = Math.floor(F.pts / 100); F.pts -= n * 100; F.dayTok += n
  if (n) bfPut(over, box, pos, 'bottledsun:works_token', n)
  bfFx(server, pos, 'minecraft:happy_villager', n ? 'minecraft:entity.experience_orb.pickup' : null)
}
BlockEvents.rightClicked('bottledsun:surplus_bin', e => { if (String(e.hand) === 'MAIN_HAND' && e.server) { let F = bfGet(e.server); e.player.tell(Text.of('Surplus: ' + Math.floor(F.pts) + ' of 100 points to the next token. ' + F.dayTok + ' tokens today' + (F.dayTok >= 40 ? ' (half rate until tomorrow).' : '.')).green()); e.player.tell(Text.of('It eats ingots, sheets, processors, plastic and other factory goods. Anything it does not know, it leaves alone.').gray()) } })

// ------------------------------------------------------------------ town orders: always three, never expire
const bfTowns = (server, skip) => {
  let F = bfGet(server), stage = bsData(server).getInt('stage')
  while (F.towns.length < 3) {
    let pool = BSF.town.filter(o => o[0] <= stage && o[0] >= stage - 4 && o[1] !== skip && !F.towns.some(x => x.i === o[1]))
    if (!pool.length) break
    let o = pool[Math.floor(Math.random() * pool.length)]
    F.towns.push({ i: o[1], n: o[2], a: o[3], h: 0, t: o[4], w: BSF.who[Math.floor(Math.random() * BSF.who.length)] })
  }
}
const bfHatch = (server, over, pos) => {
  let F = bfGet(server), box = over.getBlockEntity(pos); if (!box) return
  let have = bfCount([box]), did = false
  F.towns = F.towns.filter(o => {
    let k = Math.min(o.a - o.h, have[o.i] || 0); if (k <= 0) return true
    bfTake([box], o.i, k); have[o.i] -= k; o.h += k; did = true
    if (o.h < o.a) return true
    F.townDone++; bfPut(over, box, pos, 'bottledsun:works_token', o.t)
    bsSay(server, o.w + ' got their ' + o.n + '. ' + o.t + ' tokens are in the barrel.', 'green')
    return false
  })
  if (did) { bfTowns(server); bfFx(server, pos, 'minecraft:cloud', 'minecraft:block.barrel.close') }
}
const bfTownList = (server, p) => {
  let F = bfGet(server); bfTowns(server)
  p.tell(Text.of('Town orders (' + F.townDone + ' shipped). No rush, they never expire.').gold())
  F.towns.forEach((o, i) => p.tell(Text.of('  ' + o.h + '/' + o.a + ' ' + o.n + ' for ' + o.w + ', ' + o.t + ' tokens ').white().append(Text.of('[swap]').gray().clickRunCommand('/orders ' + (i + 1)).hover(Text.of('Get a different order. Three a day.')))))
}
BlockEvents.rightClicked('bottledsun:dispatch_hatch', e => { if (String(e.hand) === 'MAIN_HAND' && e.server) bfTownList(e.server, e.player) })
ServerEvents.basicPublicCommand('orders', e => {
  if (!e.player) return
  let F = bfGet(e.server), n = parseInt(String(e.input || '').trim())
  if (n >= 1 && n <= F.towns.length) {
    let day = Math.floor(e.level.getLevelData().getDayTime() / 24000); if (F.swapDay !== day) { F.swapDay = day; F.swaps = 0 }
    if (F.towns[n - 1].h > 0) e.player.tell(Text.of('You have already shipped part of that one, so it has to be finished.').red())
    else if (F.swaps >= 3) e.player.tell(Text.of('Three swaps a day. The clerk has a system.').red())
    else { F.swaps++; let old = F.towns.splice(n - 1, 1)[0].i; bfTowns(e.server, old); bfSave(e.server) }
  }
  bfTownList(e.server, e.player)
})

// ------------------------------------------------------------------ patents: three to choose from, rejected ones come back later, bought ones are never repeats
const bfPay = (p, id, n) => { let v = p.inventory; for (let i = 0; i < v.getContainerSize() && n > 0; i++) { let q = v.getItem(i); if (!q.isEmpty() && bfId(q) === id) { let k = Math.min(n, q.getCount()); v.removeItem(i, k); n -= k } } }
const bfOffer = (server, p) => {
  let F = bfGet(server), stage = bsData(server).getInt('stage')
  if (!F.offer) {
    let pool = BSF.patents.filter(x => x[2] <= stage && F.patents.indexOf(x[0]) < 0), pick = []
    while (pick.length < 3 && pool.length) pick.push(pool.splice(Math.floor(Math.random() * pool.length), 1)[0][0])
    if (!pick.length) return false
    F.offer = pick; bfSave(server)
  }
  p.tell(Text.of('Three yellowed patents fall out. You may keep one.').gold())
  F.offer.forEach((id, i) => { let x = BSF.patents.filter(y => y[0] === id)[0]; p.tell(Text.of(' [' + (i + 1) + '] ' + x[1] + ': ').yellow().append(Text.of(x[3]).gray()).clickRunCommand('/patent ' + (i + 1)).hover(Text.of('Click to keep this one'))) })
  return true
}
ItemEvents.rightClicked('bottledsun:sealed_patent', e => {
  if (!e.server || String(e.hand) !== 'MAIN_HAND') return
  let G = bfGet(e.server); if (!bfOffer(e.server, e.player)) {
    if (G.patents.length < BSF.patents.length) { e.player.tell(Text.of('Dense stuff. You will understand more of these after the next Core. Keep it safe.').gold()); return }
    e.item.shrink(1); e.player.give(Item.of('bottledsun:works_token', 10)); e.player.tell(Text.of('You own every patent you can read so far. The archive pays 10 tokens for the paper.').gold()) }
})
ServerEvents.basicPublicCommand('patent', e => {
  let p = e.player, F = bfGet(e.server); if (!p) return
  let a = String(e.input || '').trim(), n = parseInt(a)
  if (F.offer && n >= 1 && n <= F.offer.length) {
    if (p.inventory.count('bottledsun:sealed_patent') < 1) { p.tell(Text.of('Hold a Lost Patent first.').red()); return }
    bfPay(p, 'bottledsun:sealed_patent', 1)
    let id = F.offer[n - 1]; F.offer = null; F.patents.push(id); bfSave(e.server); p.give('bottledsun:patent_' + id)
    p.tell(Text.of('Filed. Put it in a deployer over a belt. Lost it? /patent copy').green()); return
  }
  if (a === 'copy') {
    if (!F.patents.length) { p.tell(Text.of('Nothing on file yet. Search some ruins.').gray()); return }
    let miss = F.patents.filter(id => p.inventory.count('bottledsun:patent_' + id) < 1)
    p.tell(Text.of('Reprints cost 3 tokens each:').gold()); miss.forEach(id => p.tell(Text.of('  [' + id + ']').yellow().clickRunCommand('/patent ' + id))); return
  }
  if (F.patents.indexOf(a) >= 0) { if (p.inventory.count('bottledsun:works_token') < 3) { p.tell(Text.of('That is 3 Works Tokens, please.').red()); return } bfPay(p, 'bottledsun:works_token', 3); p.give('bottledsun:patent_' + a); return }
  p.tell(Text.of('Patents on file: ' + (F.patents.length ? F.patents.join(', ') : 'none') + '. Lost Patents turn up in ruins and in the token shop.').gray())
})

// ------------------------------------------------------------------ prospector drones: only a stored time, nothing flies and nothing ticks
const bfPad = (server, over, pos) => {
  let F = bfGet(server), box = over.getBlockEntity(pos), key = pos.getX() + ',' + pos.getY() + ',' + pos.getZ(), P = F.pads[key] || (F.pads[key] = { to: null, back: 0 }), now = over.getLevelData().getGameTime()
  if (!box) return
  if (P.back && now >= P.back) {
    let list = BSF.drones[P.to][1], mul = F.up.mercury ? 2 : 1
    list.forEach(x => bfPut(over, box, pos, x[0], Math.max(1, Math.round(x[1] * mul * (0.8 + Math.random() * 0.4)))))
    bfPut(over, box, pos, 'bottledsun:prospector_drone', 1); P.back = 0
    bfFx(server, pos, 'minecraft:campfire_cosy_smoke', 'minecraft:block.beacon.deactivate')
  }
  if (P.back || F.done < 7) return
  let dests = Object.keys(BSF.drones).filter(d => F.seen[d]); if (!dests.length) return
  if (!P.to || !F.seen[P.to]) P.to = dests[0]
  let have = bfCount([box])
  if (!(have['bottledsun:prospector_drone'] >= 1) || !(have['minecraft:firework_rocket'] >= 4)) return
  bfTake([box], 'bottledsun:prospector_drone', 1); bfTake([box], 'minecraft:firework_rocket', 4)
  P.back = now + 7200   // six minutes there and back
  bfFx(server, pos, 'minecraft:firework', 'minecraft:entity.firework_rocket.launch')
}
BlockEvents.rightClicked('bottledsun:drone_pad', e => {
  if (String(e.hand) !== 'MAIN_HAND' || !e.server) return
  let F = bfGet(e.server), q = e.block.pos.below(), key = q.getX() + ',' + q.getY() + ',' + q.getZ(), P = F.pads[key] || (F.pads[key] = { to: null, back: 0 })
  let dests = Object.keys(BSF.drones).filter(d => F.seen[d])
  if (F.done < 7) { e.player.tell(Text.of('Drones need the site radio. Fill factory order 7 first.').gray()); return }
  if (!dests.length) { e.player.tell(Text.of('Drones only fly to places you have been. Go to space once and come back.').gray()); return }
  if (P.back) { e.player.tell(Text.of('Out at ' + BSF.drones[P.to][0] + '. Back in ' + Math.max(1, Math.ceil((P.back - e.level.getLevelData().getGameTime()) / 1200)) + ' min.').aqua()); return }
  P.to = dests[(dests.indexOf(P.to) + 1) % dests.length]; bfSave(e.server)
  e.player.tell(Text.of('Destination: ' + BSF.drones[P.to][0] + '. Load a drone and 4 firework rockets in the barrel.').aqua())
})

// ------------------------------------------------------------------ every world has a rule
const BF_RULE = { 'northstar:earth_orbit': 'Orbit. There is no smog here, and no floor. Look for ore in the drifting rocks.', 'northstar:moon': 'The Moon. Everything weighs less, so you dig faster here.', 'northstar:mars': 'Mars. Dust storms roll in every few minutes. Get under a roof when the sky goes.', 'northstar:venus': 'Venus. The air eats armour. Do not stand around in the open.', 'northstar:mercury': 'Mercury. Deadly in daylight, quick and rich at night.' }
const bfIndoors = p => { let v = p.vehicle; return !!v && /^haldensub:(shuttle|hauler)$/.test(String(v.type)) }
const bfWorlds = (server, t) => server.players.forEach(p => {
  let d = String(p.level.dimension); if (!BF_RULE[d] || p.isSpectator()) return
  let F = bfGet(server)
  if (!F.seen[d]) { F.seen[d] = true; bfSave(server); bsTitleTo(p, BSF.drones[d][0].toUpperCase(), '', 'aqua'); p.tell(Text.of(BF_RULE[d]).aqua()); p.tell(Text.of('Prospector drones can fly here from now on.').gray()) }
  if (p.isCreative()) return
  let open = !bfIndoors(p) && p.level.canSeeSky(p.blockPosition().above()), fx = (id, s, a) => p.potionEffects.add(id, s * 20, a || 0, true, false)
  if (d === 'northstar:moon') fx('minecraft:haste', 12, 1)
  if (d === 'northstar:mars' && open && t % 7200 < 1200) { fx('minecraft:blindness', 3); fx('minecraft:slowness', 6); if (t % 7200 < 100) p.setStatusMessage(Text.of('Dust storm. Get under cover.').gold()) }
  if (d === 'northstar:venus' && open && !blCharted(server, d)) server.runCommandSilent('damage ' + p.username + ' 1 minecraft:generic'), ['head', 'chest', 'legs', 'feet'].forEach(s => { let a = p.getItemBySlot(s); if (a && !a.isEmpty() && a.isDamageableItem()) a.setDamageValue(Math.min(a.getMaxDamage() - 1, a.getDamageValue() + 2)) })
  if (d === 'northstar:mercury') { if (p.level.isDay()) { if (open && !/space_suit|mekasuit/.test(String(p.headArmorItem.id))) p.setRemainingFireTicks(80) } else { fx('minecraft:haste', 12, 1); fx('minecraft:speed', 12, 0) } }
})

// ------------------------------------------------------------------ the 10 second round, called from 50_world
const bfRound = (server, over, dt) => {
  let F = bfGet(server), t = server.tickCount
  F.allow = Math.min(4, (F.allow || 0) + (F.up.venus ? 2 : 1))
  if (F.mach && !bsMachRead) F.mach.forEach(a => { let k = a[1] + ',' + a[2] + ',' + a[3]; if (!bsMach[k]) bsMach[k] = { id: a[0], pos: new BPos(a[1], a[2], a[3]) } })
  bsMachRead = true
  for (let k in bsMach) {
    let m = bsMach[k], q = m.pos
    if (!over.hasChunk(q.getX() >> 4, q.getZ() >> 4)) continue
    if (String(BIR.BLOCK.getKey(over.getBlockState(q.above()).getBlock())) !== m.id || String(BIR.BLOCK.getKey(over.getBlockState(q).getBlock())) !== 'minecraft:barrel') { delete bsMach[k]; continue }
    try {
      if (m.id === 'bottledsun:intake') bfIntake(server, over, q, dt)
      else if (m.id === 'bottledsun:surplus_bin') bfBin(server, over, q)
      else if (m.id === 'bottledsun:dispatch_hatch') bfHatch(server, over, q)
      else bfPad(server, over, q)
    } catch (x) { console.error('Bottled Sun machine ' + m.id + ': ' + x) }
  }
  bfTick(server, F)
  F.mach = Object.keys(bsMach).map(k => [bsMach[k].id, bsMach[k].pos.getX(), bsMach[k].pos.getY(), bsMach[k].pos.getZ()])
  bfSave(server)
}
// quest book: the first delivery of order 1, and the halfway mark of each order
const bfTick = (server, F) => server.players.forEach(p => {
  let half = F.done < BSF.orders.length && F.prog * 2 >= bfUnits(F.done + 1), now = F.done * 4 + (half ? 2 : F.prog > 0 ? 1 : 0)
  if (p.persistentData.getInt('bsOrd') >= now) return
  let give = k => { try { p.unlockAdvancement('bottledsun:order/' + k) } catch (x) { console.warn('advancement ' + k + ': ' + x) } }
  if (now > 0) give('start_1')
  for (let n = 1; n <= F.done + (half ? 1 : 0); n++) give('half_' + n)
  p.persistentData.putInt('bsOrd', now)
})
// the first unfinished quest on the main path. The list comes from book/build.py
let bfBook = null
const bfNext = server => {
  try {
    let p = server.players[0], file = Java.loadClass('dev.ftb.mods.ftbquests.quest.ServerQuestFile').INSTANCE; if (!p || !file) return null
    if (!bfBook) {
      let by = {}; file.forAllQuests(q => { by[String(q.getCodeString())] = q })
      // n: the places in this same list of whatever comes straight after a step
      bfBook = (JsonIO.read('kubejs/config/bottledsun_goal.json') || { list: [] }).list.map(q => ({ id: String(q.id), k: String(q.k), t: String(q.t), step: q.n != null, after: q.n ? String(q.n).split(' ').map(x => parseInt(x)) : [], q: by[String(q.id)] }))
    }
    let team = file.getOrCreateTeamData(p.uuid), did = bfBook.map(q => q.q == null || !!team.isCompleted(q.q)), past = []
    // the book only ticks a quest once everything before it is ticked, so one missed step would hold up the rest. Look at the tasks instead
    let held = i => did[i] || bfBook[i].q != null && !!bfBook[i].q.allTasksCompleted(team)
    // a step is behind you if something that comes after it is done. Worlds from before 2.2 have lots of these, so tick them off
    let isPast = i => {
      if (did[i] || !bfBook[i].step) return did[i]
      if (past[i] === undefined) { past[i] = false; past[i] = bfBook[i].after.some(j => isPast(j) || held(j)) }
      return past[i]
    }
    let next = null
    for (let i = 0; i < bfBook.length; i++) {
      if (did[i]) continue
      // the book forgets to tick a finished quest when what came before it gets ticked this way, so do that too
      if (isPast(i) || held(i) && team.areDependenciesComplete(bfBook[i].q)) server.runCommandSilent('ftbquests change_progress ' + p.username + ' complete ' + bfBook[i].id)
      else if (!next) next = bfBook[i]
    }
    return next
  } catch (x) { if (bfBook !== false) console.warn('Goal line: ' + x) }
  return null
}
// the one line on screen that says what to do next
const bfGoal = server => {
  let F = bfGet(server), stage = bsData(server).getInt('stage')
  if (bsData(server).getInt('sun') > 0) {
    let L = [() => bdGoal(server), () => typeof byGoal === 'undefined' ? '' : byGoal(server), () => typeof bkGoal === 'undefined' ? '' : bkGoal(server)]
    if (F.done < bfCap(stage)) return BSF.names[F.done] + ' ' + Math.floor(F.prog * 100 / bfUnits(F.done + 1)) + '%' + (bsWait ? ': needs ' + bsWait : '')
    for (let i = 0; i < L.length; i++) { let r = ''; try { r = L[i]() } catch (x) { } if (r) return r }
    return ''
  }
  if (bsData(server).getBoolean('siege')) return 'Fill the jar!'
  let q = bfNext(server)
  if (F.done < bfCap(stage) && (F.prog > 0 || !q || /^order/.test(q.k))) return BSF.names[F.done] + ' ' + Math.floor(F.prog * 100 / bfUnits(F.done + 1)) + '%' + (bsWait ? ': needs ' + bsWait : F.prog ? '' : ': build a Works Intake')
  if (q && /^order/.test(q.k)) return 'Take your seals from the Works Intake'
  if (q) return 'Next: ' + q.t + (stage < 1 ? '  (press L)' : '')
  if (stage < 8) return 'Next: ' + BSF.coreNames[stage]
  return 'Next: light the reactor'
}
ServerEvents.basicPublicCommand('goal', e => { if (!e.player) return; let v = !e.player.persistentData.getBoolean('bsNoGoal'); e.player.persistentData.putBoolean('bsNoGoal', v); e.respond(Text.of(v ? 'Goal line hidden. /goal brings it back.' : 'Goal line shown.').gray()); if (!v) bfTell(e.server, e.player) })
