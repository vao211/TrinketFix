package vao211.trinketfix.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vao211.trinketfix.TrinketSyncHelper;

@Environment(EnvType.CLIENT)
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenFixMixin {

    @Inject(method = "init", at = @At("HEAD"))
    private void trinketfix$syncTrinketLastSlotsOnOpen(CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            TrinketSyncHelper.syncAllTrinketLastSlots(client.player.inventoryMenu);
        }
    }
}