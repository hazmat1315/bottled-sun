// Bottled Sun: things for space life (61_space_life.js). Textures and models come from tex_space.py
StartupEvents.registry('block', e => {
  e.create('bottledsun:survey_beacon').displayName('Survey Beacon').soundType('metal').hardness(0.5).resistance(6).lightLevel(0.7).notSolid().renderType('cutout').box(3, 0, 3, 13, 15, 13, true)
    .item(i => i.tooltip(Text.gray('Plant one inside an abandoned place in space. It pays you to have been there. /survey')))
    .modelGenerator(m => m.parent('bottledsun:block/survey_beacon_base'))
  e.create('bottledsun:relay_mast').displayName('Relay Mast').soundType('metal').hardness(2).resistance(1200).lightLevel(0.4).notSolid().renderType('cutout').box(2, 0, 2, 14, 16, 14, true).tagBlock('minecraft:mineable/pickaxe')
    .item(i => i.tooltip(Text.gray('Right-click for the jobs board. On a barrel it takes deliveries,')).tooltip(Text.gray('and catches flares and lightning in any empty flasks inside.')))
    .modelGenerator(m => m.parent('bottledsun:block/relay_mast_base'))
  e.create('bottledsun:meteor_ore').displayName('Meteorite').soundType('stone').hardness(4).resistance(12).requiresTool(true).lightLevel(0.35).tagBlock('minecraft:mineable/pickaxe')
    .item(i => i.tooltip(Text.gray('Still warm. Crush it for titanium, osmium, gold and the odd surprise.')))
  // built by distress calls only. Cannot be broken, because there is somebody in it
  e.create('bottledsun:survival_pod').displayName('Survival Pod').soundType('metal').unbreakable().resistance(1200).lightLevel(0.6).noDrops()
    .modelGenerator(m => m.parent('bottledsun:block/survival_pod_base'))
})
StartupEvents.registry('item', e => {
  e.create('bottledsun:black_box').displayName('Black Box').maxStackSize(16).rarity('uncommon').tooltip(Text.gray('It is orange. Right-click to hear the last thing they said, and where to go next.'))
  e.create('bottledsun:flare_flask').displayName('Empty Flare Flask').maxStackSize(16).tooltip(Text.gray('Fill it at a Relay Mast during a solar flare or a Venus storm. Or hold it, and be brave.'))
  e.create('bottledsun:flare_flask_full').displayName('Bottled Flare').maxStackSize(16).rarity('rare').glow(true).tooltip(Text.gold('Use on a Works Intake: double speed for 3 minutes.')).tooltip(Text.gold('Use on a Drone Pad: the drone comes home now.')).tooltip(Text.gold('Use on a Survival Pod: opens the hatch.'))
  // three fittings for the Bottle Plinth, earned from the jobs board
  e.create('bottledsun:long_ear').displayName('The Long Ear').maxStackSize(1).rarity('rare').tooltip(Text.aqua('Use on the Bottle Plinth: distress calls come twice as often, and pods pay more.'))
  e.create('bottledsun:meteor_net').displayName('Meteor Net').maxStackSize(1).rarity('rare').tooltip(Text.aqua('Use on the Bottle Plinth: meteorites are twice as big.'))
  e.create('bottledsun:flare_sail').displayName('Flare Sail').maxStackSize(1).rarity('rare').tooltip(Text.aqua('Use on the Bottle Plinth: masts catch double, and every flare gives the Intake a free boost.'))
})
