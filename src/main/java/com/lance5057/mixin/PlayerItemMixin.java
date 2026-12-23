package com.lance5057.mixin;

import java.io.IOException;
import java.nio.BufferUnderflowException;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.lance5057.mixin.accessors.IDIntegerAccessor;
import com.lance5057.mixin.accessors.InventoryItemFactoryAccessor;

import zombie.core.network.ByteBufferReader;
import zombie.debug.DebugType;
import zombie.debug.LogSeverity;
import zombie.inventory.InventoryItem;
import zombie.network.IConnection;
import zombie.network.fields.IDInteger;
import zombie.network.fields.PlayerItem;

@Mixin(PlayerItem.class)
public abstract class PlayerItemMixin {
	@Shadow
	private InventoryItem item;

	@Inject(method = "parse", at = @At("HEAD"), cancellable = true)
	public void parse(ByteBufferReader b, IConnection connection, CallbackInfo ci) {
		IDIntegerAccessor sup = ((IDIntegerAccessor) ((IDInteger) (Object) this));

		boolean hasItem = b.getBoolean();
		if (hasItem) {
			sup.setIDInvoker(b.getInt());
			b.getByte();

			try {
				this.item = InventoryItemFactoryAccessor.CreateItemInvoker(sup.getIDInvoker());
				if (this.item != null) {
					this.item.load(b.bb, 253);
				}
			} catch (IOException | BufferUnderflowException e) {
				DebugType.Multiplayer.printException(e, "Item load error", LogSeverity.Error);
				this.item = null;
			}
		} else {
			this.item = null;
		}
		
		ci.cancel();
	}

}
