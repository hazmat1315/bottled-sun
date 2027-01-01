// Bottled Sun: title screen difficulty switch and the air quality display
const BSC = { ids: ['easy', 'medium', 'hard', 'impossible'], names: ['Easy', 'Medium', 'Hard', 'Impossible'], cols: [0x7CE38B, 0xFFD25A, 0xFF8A3D, 0xFF4B4B],
  tips: ['Cheaper parts, extra Cores. Attacks are rare and never touch your walls.', 'The pack as designed. Your smog brings a fair fight.', 'Pricier parts, some failures. Raiders are bigger and dig through walls.', 'Extra assembly steps, late storage, no lazy routes, no natural healing. Revision 9 was built on this.'] }
const BSButton = Java.loadClass('net.minecraft.client.gui.components.Button')
const BSTitle = Java.loadClass('net.minecraft.client.gui.screens.TitleScreen')
const BSComp = Java.loadClass('net.minecraft.network.chat.Component')
const BSTip = Java.loadClass('net.minecraft.client.gui.components.Tooltip')
let bsHud = null, bsHudAt = 0
const bsRead = () => { try { let f = JsonIO.read('config/bottledsun_difficulty.json'); let i = BSC.ids.indexOf(String(f.difficulty)); return i < 0 ? 1 : i } catch (e) { return 1 } }
let bsDiff = bsRead()
const bsReadC = () => { try { let f = JsonIO.read('config/bottledsun_difficulty.json'); return String(f.combat) !== 'false' } catch (e) { return true } }
let bsCombat = bsReadC(), bsMeter = null, bsMeterAt = 0
const bsWrite = () => JsonIO.write('config/bottledsun_difficulty.json', { difficulty: BSC.ids[bsDiff], combat: bsCombat })

NativeEvents.onEvent('net.neoforged.neoforge.client.event.ScreenEvent$Init$Post', ev => {
  let sc = ev.getScreen()
  if (!(sc instanceof BSTitle)) return
  let w = 200, h = 20, x = sc.width / 2 - 100, y = sc.height - 34, realms = null
  ev.getListenersList().forEach(l => { try { if (/realms/i.test(l.getMessage().getString())) realms = l } catch (e) { } })
  if (realms) { x = realms.getX(); y = realms.getY(); w = realms.getWidth(); h = realms.getHeight(); ev.removeListener(realms) }
  let label = () => BSComp.literal('Difficulty: ').append(BSComp.literal(BSC.names[bsDiff]).withColor(BSC.cols[bsDiff]))
  let b = BSButton.builder(label(), btn => {
    bsDiff = (bsDiff + 1) % 4
    bsWrite()
    btn.setMessage(label()); btn.setTooltip(BSTip.create(BSComp.literal(BSC.tips[bsDiff])))
  }).bounds(x, y, Math.floor(w * 0.6) - 2, h).tooltip(BSTip.create(BSComp.literal(BSC.tips[bsDiff]))).build()
  ev.addListener(b)
  let cl = () => BSComp.literal('Combat: ').append(BSComp.literal(bsCombat ? 'On' : 'Off').withColor(bsCombat ? 0xFF8A3D : 0x7CE38B))
  let ct = () => BSTip.create(BSComp.literal(bsCombat ? 'Raids, camps and monsters. The pack as designed.' : 'No raids, no camps, no monsters, ever. Anything monsters used to drop can be made in the factory. Same story, same chapters.'))
  let c = BSButton.builder(cl(), btn => { bsCombat = !bsCombat; bsWrite(); btn.setMessage(cl()); btn.setTooltip(ct()) }).bounds(x + Math.floor(w * 0.6) + 2, y, w - Math.floor(w * 0.6) - 2, h).tooltip(ct()).build()
  ev.addListener(c)
})

NetworkEvents.dataReceived('bottledsun_hud', e => { bsHud = { air: e.data.getInt('air'), smog: e.data.getInt('smog'), waste: e.data.getInt('waste'), threat: e.data.getInt('threat'), raid: e.data.getInt('raid'), sun: e.data.getBoolean('sun'), calm: e.data.getBoolean('calm'), goal: e.data.getString('goal'), eta: e.data.getInt('eta') }; bsHudAt = Date.now() })
NetworkEvents.dataReceived('bottledsun_meter', e => { let t = String(e.data.getString('t')); bsMeter = t ? { t: t, v: e.data.getInt('v'), c: e.data.getInt('c') } : null; bsMeterAt = Date.now() })
const BSN = ['Clear skies', 'hazy', 'thick', 'choking', 'pea souper'], BSL = [0x7CE38B, 0xE8E27A, 0xFFB84D, 0xFF6B4A, 0xC23B3B]
// always a Component and always whole numbers, so there is only one drawString it could mean
// long lines shrink until they fit beside the hearts
const bsText = (g, f, t, x, y, c) => {
  let m = BSComp.literal(String(t)), w = f.width(m), room = g.guiWidth() / 2 - 98 - x, k = Math.max(0.55, Math.min(1, room / Math.max(1, w)))
  if (k > 0.99) { g.drawString(f, m, Math.floor(x), Math.floor(y), c | 0); return }
  let q = g.pose(); q.pushPose(); q.translate(x, y + (1 - k) * 4, 0); q.scale(k, k, 1); g.drawString(f, m, 0, 0, c | 0); q.popPose()
}
// big announcements. The game's own do not fit on a small window, so ours shrink until they do
const BSTINT = { gold: 0xFFAA00, red: 0xFF5555, dark_red: 0xE0392F, green: 0x55FF55, aqua: 0x55FFFF, light_purple: 0xFF77FF, dark_purple: 0xC24BE0, yellow: 0xFFFF55, white: 0xFFFFFF, gray: 0xCFCFCF }
let bsBig = null, bsBigAt = 0
NetworkEvents.dataReceived('bottledsun_title', e => { bsBig = { a: String(e.data.getString('a')), b: String(e.data.getString('b')), c: BSTINT[String(e.data.getString('c'))] || 0xFFAA00 }; bsBigAt = Date.now() })
const bsBigLine = (g, f, t, y, size, rgb, alpha, bold) => {
  let m = bold ? Text.of(t).bold() : Text.of(t)
  let w = Math.max(1, f.width(m)), k = Math.min(size, g.guiWidth() * 0.8 / w), q = g.pose()
  q.pushPose(); q.translate(g.guiWidth() / 2, y, 200); q.scale(k, k, 1); g.drawString(f, m, -Math.floor(w / 2), -4, ((alpha << 24) | rgb) | 0); q.popPose()
}
const bsDrawBig = ev => {
  if (!bsBig) return
  let t = Date.now() - bsBigAt; if (t > 5000) { bsBig = null; return }
  let a = Math.floor(255 * Math.min(1, t / 400, (5000 - t) / 900)), g = ev.getGuiGraphics(), f = Client.font; if (a < 12) return
  bsBigLine(g, f, bsBig.a, g.guiHeight() * 0.33, 3, bsBig.c, a, true)
  if (bsBig.b) bsBigLine(g, f, bsBig.b, g.guiHeight() * 0.33 + 24, 1.5, 0xE6E6E6, a, false)
}
let bsHudBad = 0
NativeEvents.onEvent('net.neoforged.neoforge.client.event.RenderGuiEvent$Post', ev => {
  if (bsHudBad > 5) return   // a broken line of text is not worth a crash
  try { bsDrawBig(ev); bsDrawHud(ev) } catch (x) { bsHudBad++; console.error('Bottled Sun display: ' + x) }
})
const bsDrawHud = ev => {
  let mc = Client
  if (!bsHud || !mc.player || mc.options.hideGui || mc.screen || Date.now() - bsHudAt > 30000) return
  let g = ev.getGuiGraphics(), f = mc.font, y = g.guiHeight() - 30
  let home = String(mc.level.dimension).indexOf('overworld') >= 0
  if (bsMeter && Date.now() - bsMeterAt < 8000) {
    bsText(g, f, bsMeter.t, 5, y, bsMeter.c | 0)
    if (bsMeter.v > 0) { g.fill(5, y + 10, 65, y + 13, 0x90000000 | 0); g.fill(5, y + 10, 5 + Math.round(0.6 * bsMeter.v), y + 13, (0xFF000000 | bsMeter.c) | 0) }
    if (bsHud.goal) bsText(g, f, bsHud.goal, 5, y - 11, 0xFFD25A | 0); return
  }
  if (!home || bsHud.sun && bsHud.calm) { if (bsHud.goal) bsText(g, f, bsHud.goal, 5, y, 0xFFD25A | 0); return }
  // clean air is nothing to report. /smog hide, show and auto change it
  let near = !bsHud.calm && (bsHud.threat > 0 || bsHud.raid > 0 || bsHud.eta > 0 && bsHud.eta < 100)   // an empty bar with no name helps nobody
  let air = bsHud.air === 2 || bsHud.air !== 1 && bsHud.smog > 0
  if (near) g.fill(5, y + 10, 65, y + 13, 0x90000000 | 0)
  if (near) g.fill(5, y + 10, 5 + Math.round(60 * Math.min(100, bsHud.threat) / 100), y + 13, (bsHud.raid > 0 ? 0xFFFF3030 : 0xFFFF9A3D) | 0)
  if (bsHud.raid < 1 && bsHud.eta > 0 && bsHud.eta < 100) bsText(g, f, 'raid in ~' + bsHud.eta + ' min', 69, y + 7, 0xBBBBBB | 0)
  if (air) { bsText(g, f, bsHud.smog > 0 ? 'Smog: ' + BSN[bsHud.smog] : BSN[0], 5, y, BSL[bsHud.smog] | 0); y -= 11 }
  let extra = bsHud.raid > 0 ? 'Raiders: ' + bsHud.raid : (bsHud.waste > 0 && bsHud.air !== 1 ? 'Waste: ' + bsHud.waste : '')
  if (extra) { bsText(g, f, extra, 5, y, (bsHud.raid > 0 ? 0xFF6B4A : 0x9BE37C) | 0); y -= 11 }
  if (bsHud.goal) bsText(g, f, bsHud.goal, 5, y, 0xFFD25A | 0)
}

// "New Recipes Unlocked" pops up for every item in a pack this size and covers what you are crafting
NativeEvents.onEvent('net.neoforged.neoforge.client.event.ToastAddEvent', ev => { if (/RecipeToast/.test(String(ev.getToast()))) ev.setCanceled(true) })
