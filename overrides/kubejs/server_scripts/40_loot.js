// Bottled Sun: chests pay out factory goods, never someone else's chapter
LootJS.modifiers(event => {
  let LATE = [/^create:(brass|precision|electron|blaze_|deployer|mechanical_arm|crushing|railway|sturdy|steam_engine|rotation_speed)/, /^(tfmg|sta|mekanism|mekanismgenerators|ballistix|northstar|createbigcannons|cgs|tacz):/, /^ae2:.*(processor|press|drive|terminal|cell|sky_stone)/, /^minecraft:(netherite_(?!upgrade)|ancient_debris)/]
  let late = ItemFilter.custom(s => { let id = String(s.id); return LATE.some(r => r.test(id)) })
  let chests = event.addTableModifier(LootType.CHEST)
  chests.removeLoot(late)
  chests.randomChance(0.55).addLoot(LootEntry.of('create:andesite_alloy').setCount([4, 12]))
  let more = (c, id, n) => event.addTableModifier(LootType.CHEST).randomChance(c).addLoot(LootEntry.of(id).setCount(n))
  more(0.18, 'bottledsun:sealed_patent', [1, 1]); more(0.02, 'bottledsun:sunshard', [1, 1])
  more(0.45, 'bottledsun:salvage', [2, 6]); more(0.35, 'bottledsun:works_token', [1, 3]); more(0.3, 'minecraft:amethyst_shard', [3, 8]); more(0.3, 'create:raw_zinc', [4, 12]); more(0.25, 'minecraft:quartz', [4, 10]); more(0.12, 'minecraft:diamond', [1, 2])
  more(0.06, 'simulated:engine_assembly', [1, 2]); more(0.1, 'aeronautics:white_envelope', [8, 24]); more(0.03, 'aeronautics:aviators_goggles', [1, 1])
  // bunkers were stocked by people who knew something
  let bunk = (c, id, n) => event.addTableModifier(/.*bunker.*/).randomChance(c).addLoot(LootEntry.of(id).setCount(n))
  bunk(0.7, 'minecraft:gunpowder', [4, 12]); bunk(0.5, 'sta:potassium_iodide', [1, 4]); bunk(0.35, 'sta:geiger_counter', [1, 1]); bunk(0.5, 'bottledsun:carbon_filter', [4, 12]); bunk(0.4, 'cgs:paper_cartridge', [8, 24])
  // something alive, in the places where nobody has cleaned
  ;['deep_lab', 'under_hall', 'crater_cache', 'space_mars_greenhouse', 'orbital_station'].forEach(t => event.addTableModifier('bottledsun:chests/' + t).randomChance(0.3).addLoot(LootEntry.of('bottledsun:culture')))
  // the seventh set of notes turns up on the old station
  event.addTableModifier('bottledsun:chests/orbital_station').randomChance(0.5).addLoot(LootEntry.of('bottledsun:notes_7'))
})
