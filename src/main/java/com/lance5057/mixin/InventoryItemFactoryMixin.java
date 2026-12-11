package com.lance5057.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.lance5057.ExampleMod;
import com.lance5057.mixin.accessors.InventoryItemFactoryAccessor;
import com.lance5057.mixin.accessors.WorldDictionaryAccessor;

import zombie.debug.DebugLog;
import zombie.inventory.InventoryItem;
import zombie.inventory.InventoryItemFactory;
import zombie.world.ItemInfo;

@Mixin(InventoryItemFactory.class)
public class InventoryItemFactoryMixin {
	@Inject(method = "CreateItem(I)Lzombie/inventory/InventoryItem;", at = @At("HEAD"), cancellable = true)
	private static void CreateItem(int registryID, CallbackInfoReturnable<InventoryItem> ci) {
		ExampleMod.LOGGER.println("InventoryItemFactory:CreateItem: "+registryID);
		ItemInfo info = WorldDictionaryAccessor.getItemInfoFromIDInvoker(registryID);
		if (info != null && info.isValid()) {
			String itemType = info.getFullType();
			if (itemType != null) {
				InventoryItem item = InventoryItemFactoryAccessor.createItemInternalInvoker(itemType, 1.0F, false, false);
				if (item != null) {
					ci.setReturnValue(item);
					ci.cancel();
				}

				DebugLog.log("InventoryItemFactory.CreateItem() unknown item type \""
						+ (itemType != null ? itemType : "unknown") + "\", registry id = \"" + registryID
						+ "\". Make sure all mods used in save are installed.");
			} else {
				DebugLog.log("InventoryItemFactory.CreateItem() unknown item (full type=null) with registry ID \""
						+ registryID + "\". Make sure all mods used in save are installed.");
			}
		} else if (info == null) {
			DebugLog.log("InventoryItemFactory.CreateItem() unknown item with registry ID \"" + registryID
					+ "\". Make sure all mods used in save are installed.");
		} else {
			DebugLog.log("InventoryItemFactory.CreateItem() cannot create item: " + info.ToString());
		}

		ci.setReturnValue(null);
		ci.cancel();
	}
}
