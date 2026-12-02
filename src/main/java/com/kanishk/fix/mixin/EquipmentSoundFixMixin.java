package com.kanishk.fix.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class EquipmentSoundFixMixin {

    @Inject(method = "onEquipmentUpdate", at = @At("HEAD"), cancellable = true)
    private void preventSameItemSoundSpam(EntityEquipmentUpdateS2CPacket packet, CallbackInfo ci) {
        ClientPlayNetworkHandler handler = (ClientPlayNetworkHandler) (Object) this;
        if (handler.getWorld() == null) return;

        Entity entity = handler.getWorld().getEntityById(packet.getId());
        if (entity instanceof LivingEntity) {
            LivingEntity living = (LivingEntity) entity;
            boolean allSameItemType = true;

            for (Pair<EquipmentSlot, ItemStack> pair : packet.getEquipmentList()) {
                ItemStack current = living.getEquippedStack(pair.getFirst());
                ItemStack incoming = pair.getSecond();

                if (current.getItem() != incoming.getItem()) {
                    allSameItemType = false;
                    break;
                }
            }

            if (allSameItemType) {
                for (Pair<EquipmentSlot, ItemStack> pair : packet.getEquipmentList()) {
                    living.equipStack(pair.getFirst(), pair.getSecond());
                }
                ci.cancel();
            }
        }
    }
}
