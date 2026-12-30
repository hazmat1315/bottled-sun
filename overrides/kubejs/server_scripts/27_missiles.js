// Bottled Sun: missiles from factory goods. Conventional warheads are cheap on purpose: bombard things.
// Untouched here: missiletier1, CIWS, laser and railgun turrets, rocket launcher (35_combat), control panels, nuclear and antimatter (10_gates).
ServerEvents.recipes(event => {
  const RID = id => 'bottledsun:missiles/' + id, B = 'ballistix:', K = 'bottledsun:'
  const I = i => ({ item: i }), T = t => ({ tag: t })
  // replace the mod's own recipe with ours
  const swap = (old, out, pat, key) => { event.remove({ id: B + old }); event.shaped(out, pat, key).id(RID(old.replace('_noelectro', ''))) }
  const ST = '#c:plates/steel', GP = '#c:gunpowders', RS = '#c:dusts/redstone'

  // ---------------------------------------------------------------- chapter 4: steel. Tier 1 warheads
  swap('explosive_condensive', '4x ballistix:condensive', ['TRT', ' S '], { T: 'minecraft:tnt', R: RS, S: ST })
  swap('explosive_obsidian', 'ballistix:obsidian', ['OCO', 'CTC', 'OCO'], { O: '#c:obsidians', C: B + 'condensive', T: 'minecraft:tnt' })
  swap('explosive_shrapnel', '2x ballistix:shrapnel', ['NNN', 'RCR', 'NNN'], { N: '#c:nuggets/iron', R: B + 'repulsive', C: B + 'condensive' })
  swap('explosive_incendiary_noelectro', '2x ballistix:incendiary', ['FKF', 'CRC'], { F: 'minecraft:fire_charge', K: 'tfmg:coal_coke', C: B + 'condensive', R: B + 'repulsive' })
  swap('explosive_debilitation_noelectro', '2x ballistix:debilitation', ['EWE', 'RCR'], { E: 'minecraft:spider_eye', W: 'minecraft:glass_bottle', R: B + 'repulsive', C: B + 'condensive' })
  swap('explosive_chemical', '2x ballistix:chemical', ['PPP', 'DWD', 'PPP'], { P: '#c:dusts/poison', D: B + 'debilitation', W: 'minecraft:glass_bottle' })
  // the same thing without hands, for a belt
  event.custom({ type: 'create:compacting', ingredients: [I('minecraft:tnt'), I('minecraft:tnt'), T('c:dusts/redstone'), T('c:plates/steel')], results: [{ id: B + 'condensive', count: 5 }] }).id(RID('condensive_press'))
  event.custom({ type: 'create:compacting', ingredients: [T('c:plates/steel'), T('c:plates/steel'), T('c:plates/steel'), T('c:plates/steel'), T('c:gunpowders'), T('c:gunpowders')], results: [{ id: B + 'missiletier1' }] }).id(RID('missile_press'))
  // interceptors and radar
  swap('sam_mark_1_noelectro', '2x ballistix:aamissile', [' E ', 'SGS', 'SGS'], { E: 'create:electron_tube', S: ST, G: GP })
  swap('radar_noelectro', 'ballistix:radar', ['SRS', ' M ', 'SES'], { S: ST, R: B + 'radargun', M: '#c:storage_blocks/redstone', E: 'create:electron_tube' })
  swap('launchersupportframetier1_noelectro', 'ballistix:launchersupportframetier1', ['S S', 'SSS', 'S S'], { S: '#c:ingots/steel' })
  swap('launcherplatformtier1_noelectro', 'ballistix:launcherplatformtier1', ['S S', 'SRS', 'SSS'], { S: '#c:ingots/steel', R: RS })

  // ---------------------------------------------------------------- chapter 5: plastic. Tier 2 missile and the first bunker buster
  swap('missile_tier2_noelectro', 'ballistix:missiletier2', [' E ', 'SGS', 'SMS'], { E: 'create:electron_tube', S: ST, G: 'tfmg:plastic_sheet', M: B + 'missiletier1' })
  swap('explosive_breaching', '2x ballistix:breaching', ['STS', 'CPC', 'STS'], { S: ST, T: GP, C: B + 'condensive', P: 'tfmg:plastic_sheet' })
  swap('explosive_fragmentation', '2x ballistix:fragmentation', [' S ', 'IPI', ' S '], { S: B + 'shrapnel', I: B + 'incendiary', P: 'tfmg:plastic_sheet' })
  swap('explosive_contagious', '2x ballistix:contagious', [' F ', 'CPC', ' F '], { F: 'minecraft:rotten_flesh', C: B + 'chemical', P: 'tfmg:plastic_sheet' })
  swap('sam_mark_2_noelectro', 'ballistix:aamissilemk2', [' E ', 'SMS', ' G '], { E: 'create:precision_mechanism', S: 'tfmg:plastic_sheet', M: B + 'aamissile', G: GP })

  // ---------------------------------------------------------------- chapter 6: the Logic Core gives you a control panel (10_gates), so this is where silos start
  swap('launchersupportframetier2_noelectro', 'ballistix:launchersupportframetier2', ['S S', 'EFE', 'S S'], { S: '#c:ingots/steel', E: 'create:electron_tube', F: B + 'launchersupportframetier1' })
  swap('launchersupportframetier3_noelectro', 'ballistix:launchersupportframetier3', ['S S', 'EFE', 'S S'], { S: ST, E: 'create:precision_mechanism', F: B + 'launchersupportframetier2' })
  swap('launcherplatformtier2_noelectro', 'ballistix:launcherplatformtier2', ['S S', 'SMS', 'SPS'], { S: ST, M: 'tfmg:steel_mechanism', P: B + 'launcherplatformtier1' })
  swap('fire_control_radar_noelectro', 'ballistix:firecontrolradar', [' G ', 'ERE', 'SMS'], { G: B + 'radargun', E: 'create:electron_tube', R: B + 'radar', S: ST, M: 'tfmg:electromagnetic_coil' })
  swap('turret_sam_noelectro', 'ballistix:samturret', [' P ', 'SMS', 'SCS'], { P: B + 'launchercontrolpaneltier1', S: ST, M: 'tfmg:steel_mechanism', C: K + 'salvage' })

  // ---------------------------------------------------------------- chapter 7: the Fissile Core. Tier 3 missile, EMP and the loud ones
  swap('missile_tier3_noelectro', '2x ballistix:missiletier3', [' F ', 'SGS', 'MSM'], { F: K + 'fissile_core', S: ST, G: GP, M: B + 'missiletier2' })
  swap('launcherplatformtier3_noelectro', 'ballistix:launcherplatformtier3', ['S S', 'SFS', 'SPS'], { S: ST, F: K + 'fissile_core', P: B + 'launcherplatformtier2' })
  swap('explosive_emp_noelectro', '2x ballistix:emp', ['MAM', 'CFC', 'MAM'], { M: 'tfmg:electromagnetic_coil', A: 'sta:accumulator', C: B + 'condensive', F: K + 'fissile_core' })
  swap('explosive_sonic', '4x ballistix:sonic', ['NCN', 'RFR', 'NCN'], { N: 'minecraft:note_block', C: '#c:ingots/copper', R: B + 'repulsive', F: K + 'fissile_core' })
  swap('explosive_thermobaric', '4x ballistix:thermobaric', ['BIB', 'NFN', 'BIB'], { B: B + 'breaching', I: B + 'incendiary', N: 'tfmg:napalm_bucket', F: K + 'fissile_core' })
  swap('explosive_endothermic', '2x ballistix:endothermic', ['ISI', 'SFS', 'ISI'], { I: 'minecraft:packed_ice', S: B + 'sonic', F: K + 'fissile_core' })

  // ---------------------------------------------------------------- chapter 8: the Critical Core
  swap('explosive_hypersonic', '2x ballistix:hypersonic', [' S ', 'SKS', ' S '], { S: B + 'sonic', K: K + 'critical_core' })
  swap('explosive_exothermic', '2x ballistix:exothermic', ['TIT', 'IKI', 'TIT'], { T: 'tfmg:thermite_powder', I: B + 'incendiary', K: K + 'critical_core' })
  swap('explosive_ender', '2x ballistix:ender', ['EPE', 'AKA', 'EPE'], { E: '#c:end_stones', P: '#c:ender_pearls', A: B + 'attractive', K: K + 'critical_core' })
  swap('explosive_antigravity', '2x ballistix:antigravity', [' E ', 'AKA', ' E '], { E: 'minecraft:ender_eye', A: B + 'attractive', K: K + 'critical_core' })
  swap('missile_cluster', '2x ballistix:missilecluster', ['OOO', 'MKM', 'OOO'], { O: B + 'missiletier1', M: B + 'missiletier3', K: K + 'critical_core' })

  // ---------------------------------------------------------------- after chapter 10 and after the swarm: things you should not own
  swap('explosive_antimatterlarge_noelectro', 'ballistix:largeantimatter', ['PAP', 'ASA', 'PAP'], { P: 'mekanism:pellet_antimatter', A: B + 'antimatter', S: K + 'seal_9' })
  swap('explosive_darkmatter_noelectro', 'ballistix:darkmatter', ['PSP', 'PLP', 'PSP'], { P: 'mekanism:pellet_antimatter', S: K + 'seal_10', L: B + 'largeantimatter' })
})
