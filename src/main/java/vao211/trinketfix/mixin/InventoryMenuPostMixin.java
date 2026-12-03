package vao211.trinketfix.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vao211.trinketfix.TrinketSyncHelper;

@Mixin(value = InventoryMenu.class, priority = 1500)
public abstract class InventoryMenuPostMixin {
    @Shadow
    @Final
    private Player owner;

    @Inject(method = "trinkets$updateTrinketSlots", at = @At("TAIL"), remap = false)
    private void trinketfix$preserveLastSlotsOnClient(boolean slotsChanged, CallbackInfo ci) {
        if (this.owner != null && this.owner.level().isClientSide) {
            TrinketSyncHelper.syncAllTrinketLastSlots((InventoryMenu) (Object) this);
        }
    }
}