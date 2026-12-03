package vao211.trinketfix.mixin;

import dev.emi.trinkets.TrinketPlayerScreenHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = InventoryMenu.class, priority = 900)
public abstract class InventoryMenuQuickMoveMixin extends AbstractContainerMenu {
    private InventoryMenuQuickMoveMixin() {
        super(null, 0);
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void trinketfix$fixTrinketQuickMoveUnequip(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (!(this instanceof TrinketPlayerScreenHandler trinketMenu)) {
            return;
        }
        int start = trinketMenu.trinkets$getTrinketSlotStart();
        int end = trinketMenu.trinkets$getTrinketSlotEnd();
        if (index < start || index >= end || index >= this.slots.size()) {
            return;
        }

        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        if (!slot.mayPickup(player)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (!this.moveItemStackTo(stack, 9, 45, false)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, original);
        cir.setReturnValue(original);
    }
}