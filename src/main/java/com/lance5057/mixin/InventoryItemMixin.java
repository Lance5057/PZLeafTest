package com.lance5057.mixin;

import java.io.IOException;
import java.nio.ByteBuffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.lance5057.mixin.accessors.InventoryItemFactoryAccessor;
import com.lance5057.mixin.accessors.WorldDictionaryAccessor;

import zombie.core.Core;
import zombie.core.logger.ExceptionLogger;
import zombie.debug.DebugLog;
import zombie.inventory.InventoryItem;

@Mixin(InventoryItem.class)
public class InventoryItemMixin {
	@Inject(method = "loadItem(Ljava/nio/ByteBuffer;IZLzombie/inventory/InventoryItem;)Lzombie/inventory/InventoryItem;", at = @At("HEAD"), cancellable = true)
	private static void loadItem(ByteBuffer input, int worldVersion, boolean doSaveTypeCheck, InventoryItem i,
			CallbackInfoReturnable<InventoryItem> ci) throws IOException {
		int dataLen = input.getInt();
		if (dataLen > 0 && dataLen <= input.remaining()) {
			int position = input.position();
			int registryID = input.getInt();
			byte saveType = input.get();
			InventoryItem item = i;
			if (item == null) {
				item = InventoryItemFactoryAccessor.CreateItemInvoker(registryID);
			}

			if (item != null) {
				try {
					item.load(input, worldVersion);
				} catch (Exception ex) {
					ExceptionLogger.logException(ex);
					item = null;
				}
			}

			if (item != null) {
				item.loadByteCount = input.position() - position;
				if (dataLen != item.loadByteCount) {
					input.position(position + dataLen);
					DebugLog.log("InventoryItem.loadItem() data length not matching, resetting buffer position to '"
							+ (position + dataLen) + "'. itemtype: "
							+ WorldDictionaryAccessor.getItemTypeDebugStringInvoker(registryID));
					if (Core.debug) {
						throw new IOException("InventoryItem.loadItem() read more data than save() wrote ("
								+ WorldDictionaryAccessor.getItemTypeDebugStringInvoker(registryID) + ")");
					}
				}

				ci.setReturnValue(item);
			} else {
				if (input.position() >= position + dataLen) {
					if (input.position() >= position + dataLen) {
						input.position(position + dataLen);
						DebugLog.log("InventoryItem.loadItem() item == null, resetting buffer position to '"
								+ (position + dataLen) + "'. itemtype: "
								+ WorldDictionaryAccessor.getItemTypeDebugStringInvoker(registryID));
					}
				} else {
					while (input.position() < position + dataLen) {
						input.get();
					}

					DebugLog.log("InventoryItem.loadItem() item == null, skipped bytes. itemtype: "
							+ WorldDictionaryAccessor.getItemTypeDebugStringInvoker(registryID));
				}
				ci.setReturnValue(null);
//				return null;
			}
		} else {
			throw new IOException("InventoryItem.loadItem() invalid item data length: " + dataLen);
		}
	}
}
