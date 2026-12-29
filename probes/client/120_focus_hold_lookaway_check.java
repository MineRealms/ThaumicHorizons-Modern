// Held wand vs. focus, part 4: after looking away the dynamo no longer owns the held use on either side. The key is
// then released and the wand put down, so no fire stream outlives the test.
var mc = net.minecraft.client.Minecraft.getInstance();
var server = mc.getSingleplayerServer();
var player = server.getPlayerList().getPlayer(mc.player.getUUID());
var clientHolding = new java.util.concurrent.CompletableFuture<Boolean>();
mc.execute(() -> clientHolding.complete(
        dev.tc4port.thaumcraft.api.wand.interaction.WandBlockUseApi.isSuppressingFocus(mc.player, 1.0F)));
var sb = new StringBuilder("released=")
        .append(!dev.tc4port.thaumcraft.api.wand.interaction.WandBlockUseApi.isSuppressingFocus(player, 1.0F))
        .append(" clientReleased=").append(!clientHolding.get(10, java.util.concurrent.TimeUnit.SECONDS));
var done = new java.util.concurrent.CompletableFuture<Boolean>();
mc.execute(() -> {
    net.minecraft.client.KeyMapping.set(mc.options.keyUse.getKey(), false);
    mc.player.stopUsingItem();
    done.complete(true);
});
done.get(10, java.util.concurrent.TimeUnit.SECONDS);
player.stopUsingItem();
player.getInventory().clearContent();
System.getProperties().remove("isorropia.focusHold");
return sb.toString();
