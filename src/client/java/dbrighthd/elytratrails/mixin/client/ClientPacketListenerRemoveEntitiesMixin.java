package dbrighthd.elytratrails.mixin.client;

import dbrighthd.elytratrails.handler.ArrowHandler;
import dbrighthd.elytratrails.rendering.TrailManager;
import dbrighthd.elytratrails.rendering.TrailSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static dbrighthd.elytratrails.config.ConfigManager.getConfig;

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

        ClientLevel level = Minecraft.getInstance().level;
        if(level == null)
        {
            return;
        }
        TrailManager trailManager = TrailSystem.getTrailManager();
        for (int id : packet.entityIds()) {
            Entity entity = level.getEntity(id);
            if(!(entity instanceof AbstractArrow && getConfig().arrowOvershoot))
            {
                trailManager.stopTrail(id);
            }
        }
    }
    @Inject(method= "handleDamageEvent", at = @At("HEAD"))
    private void getHurtedEntity(ClientboundDamageEventPacket packet, CallbackInfo ci){
        Level level = Minecraft.getInstance().level;
        if(level != null)
        {
            if(level.getEntity(packet.sourceDirectId()) instanceof Projectile arrow && !ArrowHandler.isArrowInList(arrow))
            {
                ArrowHandler.addAndCalcFakeArrow(arrow, level.getEntity(packet.entityId()));
            }
        }
    }
}