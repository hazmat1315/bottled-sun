// ============================================================ WHERE YOU START
// The game likes to drop you on a mountain. A factory wants level ground, trees and a river for the water wheel,
// so a brand new world gets one careful look around before anybody joins. Old worlds are never touched.
const STP = {
  nice: ('plains sunflower_plains meadow forest flower_forest birch_forest cherry_grove savanna field forested_field grassland prairie pasture orchard lavender_field ' +
    'mediterranean_forest woodland maple_woods seasonal_forest aspen_glade jacaranda_glade lush_savanna overgrown_greens shrubland redwood_forest rainforest').split(' '),
  step: 80, rings: 14
}
const stpLook = level => {
  let HT = Java.loadClass('net.minecraft.world.level.levelgen.Heightmap$Types').OCEAN_FLOOR_WG, cs = level.getChunkSource(), gen = cs.getGenerator(), rs = cs.randomState()
  if (/Flat/.test(String(gen))) return null
  let at = (x, z) => gen.getBaseHeight(x, z, HT, level, rs), sp = level.getSharedSpawnPos(), best = null, t0 = Date.now()
  for (let r = 0; r <= STP.rings; r++) for (let i = -r; i <= r; i++) for (let j = -r; j <= r; j += Math.abs(i) === r ? 1 : 2 * r) {
    if (best && (best.s >= 3 || r > best.r + 4) || Date.now() - t0 > 12000) return best
    let x = sp.x + i * STP.step, z = sp.z + j * STP.step, y = at(x, z)
    if (y < 63 || y > 100) continue
    let b = String(level.getUncachedNoiseBiome(x >> 2, y >> 2, z >> 2).unwrapKey().get().location()).split(':')
    if (STP.nice.indexOf(b[1]) < 0) continue
    let lo = y, hi = y
    for (let a = -2; a <= 2 && hi - lo <= 6; a++) for (let c = -2; c <= 2 && hi - lo <= 6; c++) { let h = at(x + a * 10, z + c * 10); lo = Math.min(lo, h); hi = Math.max(hi, h) }
    if (lo < 63 || hi - lo > 6) continue
    let wet = 0; for (let k = 0; k < 16 && !wet; k++) if (at(x + Math.round(Math.cos(k * 0.785) * (k < 8 ? 45 : 90)), z + Math.round(Math.sin(k * 0.785) * (k < 8 ? 45 : 90))) < 62) wet = 1
    let s = wet * 2 + (hi - lo <= 4 ? 1 : 0) + (b[0] === 'biomesoplenty' ? 0.5 : 0)
    if (!best || s > best.s) best = { x: x, y: y, z: z, s: s, r: r, b: b.join(':') }
    if (best.s >= 3) return best
    if (r === 0) j = r + 1
  }
  return best
}
ServerEvents.loaded(e => {
  let d = e.server.persistentData, level = e.server.getLevel('minecraft:overworld')
  if (d.contains('bsStart')) return
  d.putInt('bsStart', 1)
  if (level.getLevelData().getGameTime() > 100) return   // a world from before this script
  try {
    let t0 = Date.now(), q = stpLook(level); if (!q) { console.info("Bottled Sun starts where the game says: nothing better close by"); return }
    level.setDefaultSpawnPos(new BlockPos(q.x, q.y + 1, q.z), 0)
    console.info('Bottled Sun starts at ' + q.x + ' ' + q.y + ' ' + q.z + ' in ' + q.b + ", score " + q.s + ", " + (Date.now() - t0) + " ms")
  } catch (x) { console.warn('No better starting place found: ' + x) }
})
