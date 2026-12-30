// test-only: dumps final game state
ServerEvents.loaded(event => {
  const Recipe = Java.loadClass('net.minecraft.world.item.crafting.Recipe')
  const JsonOps = Java.loadClass('com.mojang.serialization.JsonOps')
  const BIR = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries')
  const JsonObject = Java.loadClass('com.google.gson.JsonObject')
  const JsonArray = Java.loadClass('com.google.gson.JsonArray')
  let ops = event.server.registryAccess().createSerializationContext(JsonOps.INSTANCE)
  let out = new JsonObject(), bad = new JsonArray(), n = 0
  event.server.recipeManager.getRecipes().forEach(h => {
    try {
      let r = Recipe.CODEC.encodeStart(ops, h.value())
      if (r.result().isPresent()) { out.add(h.id().toString(), r.result().get()); n++ }
      else bad.add(h.id().toString() + ' :: ' + r.error().get().message())
    } catch (e) { bad.add(h.id().toString() + ' !! ' + e) }
  })
  JsonIO.write('kubejs/dump_recipes.json', out)
  JsonIO.write('kubejs/dump_bad.json', bad)
  let regs = {item: BIR.ITEM, fluid: BIR.FLUID, block: BIR.BLOCK}
  let ids = new JsonObject(), tags = new JsonObject()
  for (let k in regs) {
    let a = new JsonArray(); regs[k].keySet().forEach(i => a.add(i.toString())); ids.add(k, a)
    let t = new JsonObject()
    regs[k].getTags().forEach(p => { let l = new JsonArray(); p.getSecond().forEach(h => l.add(h.getRegisteredName())); t.add(p.getFirst().location().toString(), l) })
    tags.add(k, t)
  }
  JsonIO.write('kubejs/dump_ids.json', ids); JsonIO.write('kubejs/dump_tags.json', tags)
  console.info('DUMP OK recipes=' + n + ' bad=' + bad.size())
})
