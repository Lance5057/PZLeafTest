package com.lance5057.mixin;

import java.io.IOException;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.lance5057.mixin.accessors.InventoryItemFactoryAccessor;

import zombie.Lua.LuaManager;
import zombie.core.network.ByteBufferReader;
import zombie.debug.DebugType;
import zombie.debug.LogSeverity;
import zombie.inventory.types.WeaponPart;
import zombie.network.IConnection;
import zombie.network.packets.SyncHandWeaponFieldsPacket;

@Mixin(SyncHandWeaponFieldsPacket.class)
public class SyncHandWeaponFieldsPacketMixin {

	@Inject(method = "parse", at = @At("HEAD"), cancellable = true)
	public void parse(ByteBufferReader b, IConnection connection, CallbackInfo ci) {
		this.player.parse(b, connection);
		this.containerId.parse(b, connection);
		this.itemId = b.getInt();
		this.currentAmmoCount = b.getInt();
		this.roundChambered = b.getBoolean();
		this.containsClip = b.getBoolean();
		this.spentRoundCount = b.getInt();
		this.spentRoundChambered = b.getBoolean();
		this.isJammed = b.getBoolean();
		this.maxRange = b.getFloat();
		this.minRangeRanged = b.getFloat();
		this.clipSize = b.getInt();
		this.reloadTime = b.getInt();
		this.recoilDelay = b.getInt();
		this.aimingTime = b.getInt();
		this.hitChance = b.getInt();
		this.minAngle = b.getFloat();
		this.minDamage = b.getFloat();
		this.maxDamage = b.getFloat();

		try {
			byte count = b.getByte();
			this.attachments.clear();

			for (byte i = 0; i < count; i++) {
				WeaponPart part = (WeaponPart) InventoryItemFactoryAccessor.CreateItemInvoker(b.getInt());
				b.getByte();
				if (part != null) {
					this.attachments.add(part);
					part.load(b.bb, 251);
				}
			}
		} catch (IOException e) {
			DebugType.General.printException(e, LogSeverity.Error);
			throw new RuntimeException(e.getMessage());
		}

		byte hasModData = b.getByte();
		if (hasModData > 0) {
			this.moddata = LuaManager.platform.newTable();

			try {
				this.moddata.load(b.bb, 251);
			} catch (IOException e) {
				DebugType.General.printException(e, LogSeverity.Error);
			}
		}
	}
}
