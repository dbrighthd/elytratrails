package dbrighthd.elytratrails.mixin.client;

import dbrighthd.elytratrails.rendering.TrailManager;
import dbrighthd.elytratrails.rendering.TrailSystem;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Removes entities when they unload
 */
@Mixin(ClientPacketListener.class)
public class ClientPacketListenerRemoveEntitiesMixin {

    @Inject(
            method = "handleRemoveEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void elytraTrails$onRemoveEntities(ClientboundRemoveEntitiesPacket packet, CallbackInfo ci) {
        TrailManager trailManager = TrailSystem.getTrailManager();
        for (int id : packet.getEntityIds()) {
            trailManager.stopTrail(id);
        }
    }
}
