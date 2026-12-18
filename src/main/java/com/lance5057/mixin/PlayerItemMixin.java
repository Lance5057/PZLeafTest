package com.lance5057.mixin;

import java.io.IOException;
import java.nio.BufferUnderflowException;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

import zombie.core.network.ByteBufferReader;
import zombie.debug.DebugType;
import zombie.debug.LogSeverity;
import zombie.inventory.InventoryItem;
import zombie.inventory.InventoryItemFactory;
import zombie.network.IConnection;
import zombie.network.fields.PlayerItem;
import zombie.scripting.objects.ItemKey;

@Mixin(PlayerItem.class)
public abstract class PlayerItemMixin {
	@Shadow
	private InventoryItem item;

	@Inject(method = "parse", at = @At("HEAD"), cancellable = true)
	public void parse(ByteBufferReader b, IConnection connection) {
		boolean hasItem = b.getBoolean();
		if (hasItem) {
			this.setID(b.getShort());
			b.getByte();

			try {
				this.item = InventoryItemFactory.CreateItem(this.getID());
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
	}

	@Shadow
	public abstract void setID(short short1);

	@Shadow
	public abstract ItemKey getID();
}
