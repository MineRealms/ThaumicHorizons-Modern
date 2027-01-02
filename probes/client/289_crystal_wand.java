// Run on the integrated server with the bundled parts. Only temporary stacks are changed.
var mc = net.minecraft.client.Minecraft.getInstance();
var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
var access = dev.tc4port.thaumcraft.api.vis.VisAccess.of(player);
var crystal = fr.wind_blade.isorropia.common.wand.CrystalWandParts.chargedWand();
var view = fr.wind_blade.isorropia.common.compat.VisCompat.wandView(crystal).orElseThrow();
var material = dev.tc4port.thaumcraft.api.wand.WandMaterialId.parse("isorropia:crystal");
var runtimeOnly = dev.tc4port.thaumcraft.api.wand.WandPartAssemblyMode.RUNTIME_ONLY;
if (!material.equals(view.rod()) || !material.equals(view.cap())
        || dev.tc4port.thaumcraft.api.wand.WandPartApi.rod(material).orElseThrow().assemblyMode() != runtimeOnly
        || dev.tc4port.thaumcraft.api.wand.WandPartApi.cap(material).orElseThrow().assemblyMode() != runtimeOnly) {
    return "FAILED crystal parts";
}
for (var primal : fr.wind_blade.isorropia.common.compat.VisCompat.PRIMALS) {
    if (view.visCentivis().getOrDefault(primal, 0) != 25000) return "FAILED initial charge " + primal;
}

// Make room first, so the capacity limit cannot hide a missing pipeline binding.
var storage = fr.wind_blade.isorropia.common.compat.VisCompat.wandStorage(crystal).orElseThrow();
var air = dev.tc4port.thaumcraft.api.aspect.BuiltinAspects.AER;
var amount = dev.tc4port.thaumcraft.api.aspect.VisCost.ofCentivis(air, 100);
var spend = dev.tc4port.thaumcraft.api.vis.VisChangeRequest.extract(
        dev.tc4port.thaumcraft.api.wand.pipeline.WandVisStages.PAYMENT, amount);
var execute = dev.tc4port.thaumcraft.api.aspect.VisAction.EXECUTE;
var paid = storage.change(access, spend, execute, true, true, dev.tc4port.thaumcraft.api.vis.VisChangeSettlement.NONE);
var spent = storage.snapshot();
if (!paid.complete() || spent.currentCentivis().get(air) != 24900) return "FAILED payment";
for (boolean raw : new boolean[] {false, true}) {
    var refill = dev.tc4port.thaumcraft.api.vis.VisChangeRequest.insert(raw
            ? dev.tc4port.thaumcraft.api.wand.pipeline.WandVisStages.INSERT
            : dev.tc4port.thaumcraft.api.wand.pipeline.WandVisStages.ADD, amount);
    for (var action : dev.tc4port.thaumcraft.api.aspect.VisAction.values()) {
        var result = storage.change(access, refill, action, raw, false, plan -> {
            throw new AssertionError("Rejected refill charged the source");
        });
        if (result.settled(air) != 0 || result.delta(air) != 0 || !spent.equals(storage.snapshot())) {
            return "FAILED refill " + action + " " + refill.operation();
        }
    }
}
return "CRYSTAL_WAND_OK";
