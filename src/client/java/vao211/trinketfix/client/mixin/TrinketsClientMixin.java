package vao211.trinketfix.client.mixin;

import dev.emi.trinkets.TrinketPlayerScreenHandler;
import dev.emi.trinkets.TrinketScreen;
import dev.emi.trinkets.TrinketsClient;
import dev.emi.trinkets.TrinketsNetwork;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vao211.trinketfix.TrinketSyncHelper;

import java.util.Map;

@Environment(EnvType.CLIENT)
@Mixin(value = TrinketsClient.class, remap = false)
public abstract class TrinketsClientMixin {

    @Inject(method = "onInitializeClient", at = @At("TAIL"))
    private void trinketfix$replaceSyncInventoryReceiver(CallbackInfo ci) {
        ClientPlayNetworking.unregisterGlobalReceiver(TrinketsNetwork.SYNC_INVENTORY.id());
        ClientPlayNetworking.registerGlobalReceiver(TrinketsNetwork.SYNC_INVENTORY, (payload, context) -> {
            Minecraft client = context.client();
            if (client.level == null) {
                return;
            }
            Entity entity = client.level.getEntity(payload.entityId());
            if (!(entity instanceof LivingEntity living)) {
                return;
            }

            TrinketsApi.getTrinketComponent(living).ifPresent(trinkets -> {
                boolean hasInventoryUpdates = !payload.inventoryUpdates().isEmpty();

                for (Map.Entry<String, CompoundTag> entry : payload.inventoryUpdates().entrySet()) {
                    String[] split = entry.getKey().split("/");
                    if (split.length < 2) continue;
                    Map<String, TrinketInventory> slots = trinkets.getInventory().get(split[0]);
                    if (slots != null) {
                        TrinketInventory inv = slots.get(split[1]);
                        if (inv != null) {
                            inv.applySyncTag(entry.getValue());
                        }
                    }
                }

                if (hasInventoryUpdates
                        && entity instanceof Player player
                        && player.inventoryMenu instanceof TrinketPlayerScreenHandler screenHandler) {
                    screenHandler.trinkets$updateTrinketSlots(false);
                    if (client.screen instanceof TrinketScreen trinketScreen) {
                        trinketScreen.trinkets$updateTrinketSlots();
                    }
                }

                for (Map.Entry<String, ItemStack> entry : payload.contentUpdates().entrySet()) {
                    String[] split = entry.getKey().split("/");
                    if (split.length < 3) continue;
                    Map<String, TrinketInventory> slots = trinkets.getInventory().get(split[0]);
                    if (slots != null) {
                        TrinketInventory inv = slots.get(split[1]);
                        int index = Integer.parseInt(split[2]);
                        if (inv != null && index >= 0 && index < inv.getContainerSize()) {
                            inv.setItem(index, entry.getValue());
                        }
                    }
                }

                if (entity instanceof Player player) {
                    if (hasInventoryUpdates) {
                        TrinketSyncHelper.syncAllTrinketLastSlots(player.inventoryMenu);
                    } else {
                        TrinketSyncHelper.syncUpdatedTrinketLastSlots(player.inventoryMenu, payload.contentUpdates());
                    }
                }
            });
        });
    }
}