// two parts of Create Factory Logistics that are not finished: no name and no picture. Not craftable either (65_addons.js)
RecipeViewerEvents.removeEntries('item', e => e.remove(['create_factory_logistics:barrel_packager', 'create_factory_logistics:factory_chemical_gauge']))

// Create: Deep Seas. What we don't use (22_depths.js says why), its creative-only block, and our own two old submarines, which can't be made any more
RecipeViewerEvents.removeEntries('item', e => e.remove(['create_high_seas:seaglide', 'create_submarine:diving_chestplate', 'create_submarine:diving_leggings', 'create_submarine:iron_pressurizer', 'create_submarine:copper_pressurizer', 'create_submarine:creative_oxygenator', 'haldensub:submarine_steel', 'haldensub:submarine_alloy']))
