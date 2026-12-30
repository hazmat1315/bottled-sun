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

NativeEvents.onEvent('net.neoforged.neoforge.client.event.ScreenEvent$Init$Post', ev => {
  let sc = ev.getScreen()
  if (!(sc instanceof BSTitle)) return
  let w = 200, h = 20, x = sc.width / 2 - 100, y = sc.height - 34, realms = null
  ev.getListenersList().forEach(l => { try { if (/realms/i.test(l.getMessage().getString())) realms = l } catch (e) { } })
  if (realms) { x = realms.getX(); y = realms.getY(); w = realms.getWidth(); h = realms.getHeight(); ev.removeListener(realms) }
  const label = () => BSComp.literal('Difficulty: ').append(BSComp.literal(BSC.names[bsDiff]).withColor(BSC.cols[bsDiff]))
  let b = BSButton.builder(label(), btn => {
    bsDiff = (bsDiff + 1) % 4
    JsonIO.write('config/bottledsun_difficulty.json', { difficulty: BSC.ids[bsDiff] })
    btn.setMessage(label()); btn.setTooltip(BSTip.create(BSComp.literal(BSC.tips[bsDiff])))
  }).bounds(x, y, w, h).tooltip(BSTip.create(BSComp.literal(BSC.tips[bsDiff]))).build()
  ev.addListener(b)
})

NetworkEvents.dataReceived('bottledsun_hud', e => { bsHud = { smog: e.data.getInt('smog'), waste: e.data.getInt('waste'), threat: e.data.getInt('threat'), raid: e.data.getInt('raid'), sun: e.data.getBoolean('sun'), goal: e.data.getString('goal'), eta: e.data.getInt('eta') }; bsHudAt = Date.now() })
const BSN = ['Clear skies', 'Hazy', 'Smoggy', 'Choking', 'Pea Souper'], BSL = [0x7CE38B, 0xE8E27A, 0xFFB84D, 0xFF6B4A, 0xC23B3B]
NativeEvents.onEvent('net.neoforged.neoforge.client.event.RenderGuiEvent$Post', ev => {
  let mc = Client
  if (!bsHud || !mc.player || mc.options.hideGui || mc.screen || Date.now() - bsHudAt > 30000) return
  if (bsHud.sun) return
  let g = ev.getGuiGraphics(), f = mc.font, y = g.guiHeight() - 30
  let home = String(mc.level.dimension).indexOf('overworld') >= 0
  if (!home) { if (bsHud.goal) g.drawString(f, bsHud.goal, 5, y, 0xFFD25A | 0); return }
  g.drawString(f, 'Air: ' + BSN[bsHud.smog], 5, y, BSL[bsHud.smog] | 0)
  g.fill(5, y + 10, 65, y + 13, 0x90000000 | 0)
  g.fill(5, y + 10, 5 + Math.round(60 * Math.min(100, bsHud.threat) / 100), y + 13, (bsHud.raid > 0 ? 0xFFFF3030 : 0xFFFF9A3D) | 0)
  let extra = bsHud.raid > 0 ? 'Raiders: ' + bsHud.raid : (bsHud.waste > 0 ? 'Waste: ' + bsHud.waste : '')
  if (bsHud.raid < 1 && bsHud.eta > 0 && bsHud.eta < 100) g.drawString(f, '~' + bsHud.eta + 'm', 69, y + 7, 0xBBBBBB | 0)
  if (extra) g.drawString(f, extra, 5, y - 11, (bsHud.raid > 0 ? 0xFF6B4A : 0x9BE37C) | 0)
  if (bsHud.goal) g.drawString(f, bsHud.goal, 5, y - (extra ? 22 : 11), 0xFFD25A | 0)
})
