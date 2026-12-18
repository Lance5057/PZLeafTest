package com.lance5057.mixin;

import java.io.IOException;
import java.nio.BufferUnderflowException;
import java.util.ArrayList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.lance5057.mixin.accessors.InventoryItemFactoryAccessor;

import zombie.core.network.ByteBufferReader;
import zombie.debug.DebugType;
import zombie.debug.LogSeverity;
import zombie.inventory.InventoryItem;
import zombie.network.IConnection;
import zombie.network.fields.character.ConnectionPlayer;
import zombie.network.packets.AddItemInInventoryPacket;

@Mixin(AddItemInInventoryPacket.class)
public class AddItemInInventoryPacketMixin {

	@Shadow
	private ArrayList<InventoryItem> items;

	@Shadow
	private ConnectionPlayer player;

	@Inject(method = "parse", at = @At("HEAD"), cancellable = true)
	public void parse(ByteBufferReader b, IConnection connection, CallbackInfo ci) {
		this.items.clear();
		this.player.parse(b, connection);
		short size = b.getShort();

		for (int i = 0; i < size; i++) {
			int id = b.getInt();
			b.getByte();

			try {
				InventoryItem item = InventoryItemFactoryAccessor.CreateItemInvoker(id);
				if (item != null) {
					item.load(b.bb, 251);
				}

				this.items.add(item);
			} catch (IOException | BufferUnderflowException e) {
				DebugType.Multiplayer.printException(e, "Item load error", LogSeverity.Error);
			}
		}
	}
}
