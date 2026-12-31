// Bottled Sun: the label on a jar with a culture in it. The traits sit in custom_data.bio, written by server_scripts/63_bio.js
const BIT = {
  kinds: ['', 'Canteen Mould', 'Lamp Ooze', 'Rust Slime', 'Glass Spore', 'Star Frost', 'Clerk', 'Ember Jelly', 'Choir', 'Little Sun'],
  likes: ['', 'mild and dim', 'cold and dark', 'warm and dark', 'mild and bright', 'cold and bright', 'mild and dark', 'warm and dim', 'cold and dim', 'warm and bright'],
  friend: ['', 'Choir', 'Glass Spore', 'Star Frost', 'Lamp Ooze', 'Rust Slime', 'Ember Jelly', 'Clerk', 'Canteen Mould', 'everybody'],
  col: [0xFFFFFF, 0xD8CC8A, 0x5FE8C8, 0xF0894A, 0x9CF08C, 0xA8D8FF, 0x8C9CFF, 0xFF7A9C, 0xD49CFF, 0xFFD25A],
  traits: [
    ['Speed', 0x6FE0F0, ['Slow', 'Steady', 'Quick', 'Very quick', 'Lightning']],
    ['Memory', 0xD49CFF, ['Forgetful', 'Fair', 'Good', 'Excellent', 'Never forgets']],
    ['Hardiness', 0x8CE88C, ['Delicate', 'Careful', 'Sturdy', 'Tough', 'Lives anywhere']],
    ['Appetite', 0xFFC060, ['Nibbles', 'Light', 'Healthy', 'Large', 'Bottomless']],
    ['Temper', 0xFF8C7A, ['Asleep on its feet', 'Calm', 'Lively', 'Stroppy', 'Feral']]]
}
ItemEvents.modifyTooltips(e => e.modify('bottledsun:culture', t => t.dynamic('bottledsun_culture')))
ItemEvents.dynamicTooltips('bottledsun_culture', e => {
  let s = String(e.item.getCustomData().getString('bio') || '').split('|')
  if (s.length < 9) { e.add([Text.of('No label. Pour it into a Culture Tank to see who it is.').gray()]); return }
  let k = parseInt(s[0]), g = parseInt(s[6]), L = []
  L.push(Text.of(s[7]).color(BIT.col[k]).append(Text.of(', ' + BIT.kinds[k] + ', generation ' + g).gray()))
  BIT.traits.forEach((t, i) => {
    let v = parseInt(s[i + 1]), full = '', rest = ''
    for (let j = 1; j <= 10; j++) if (j <= v) full += '\u25A0'; else rest += '\u25A1'
    L.push(Text.of(full).color(t[1]).append(Text.of(rest).darkGray()).append(Text.of(' ' + t[0] + ' ' + v + ' ').white()).append(Text.of(t[2][Math.ceil(v / 2) - 1]).gray()))
  })
  L.push(Text.of('Likes it ' + BIT.likes[k] + '. Friends with ' + BIT.friend[k] + '.').darkAqua())
  if (s[8] !== 'wild') L.push(Text.of('Child of ' + s[8] + '.').darkGray())
  e.add(L)
})
