package vao211.trinketfix;

import dev.emi.trinkets.SurvivalTrinketSlot;
import dev.emi.trinkets.TrinketPlayerScreenHandler;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import vao211.trinketfix.mixin.AbstractContainerMenuLastSlotsAccessor;

import java.util.Map;

public final class TrinketSyncHelper {
    private TrinketSyncHelper() {
    }

    public static void syncAllTrinketLastSlots(InventoryMenu menu) {
        if (!(menu instanceof TrinketPlayerScreenHandler trinketMenu)) {
            return;
        }
        NonNullList<ItemStack> lastSlots = ((AbstractContainerMenuLastSlotsAccessor) menu).trinketfix$getLastSlots();
        int start = trinketMenu.trinkets$getTrinketSlotStart();
        int end = Math.min(
                trinketMenu.trinkets$getTrinketSlotEnd(),
                Math.min(menu.slots.size(), lastSlots.size())
        );
        for (int i = start; i < end; i++) {
            Slot slot = menu.slots.get(i);
            lastSlots.set(i, slot.getItem().copy());
        }
    }


    public static void syncUpdatedTrinketLastSlots(InventoryMenu menu, Map<String, ItemStack> contentUpdates) {
        if (!(menu instanceof TrinketPlayerScreenHandler trinketMenu) || contentUpdates.isEmpty()) {
            return;
        }
        NonNullList<ItemStack> lastSlots = ((AbstractContainerMenuLastSlotsAccessor) menu).trinketfix$getLastSlots();
        int start = trinketMenu.trinkets$getTrinketSlotStart();
        int end = Math.min(
                trinketMenu.trinkets$getTrinketSlotEnd(),
                Math.min(menu.slots.size(), lastSlots.size())
        );
        for (int i = start; i < end; i++) {
            Slot slot = menu.slots.get(i);
            if (slot instanceof SurvivalTrinketSlot ts) {
                String key = ts.getType().getId() + "/" + ts.getContainerSlot();
                ItemStack updated = contentUpdates.get(key);
                if (updated != null) {
                    lastSlots.set(i, updated.copy());
                }
            }
        }
    }
}