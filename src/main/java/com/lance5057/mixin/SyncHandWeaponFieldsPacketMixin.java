package com.lance5057.mixin;

import java.io.IOException;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.lance5057.mixin.accessors.InventoryItemFactoryAccessor;
import com.lance5057.mixin.accessors.SyncHandWeaponFieldsPacketAccessor;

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
		SyncHandWeaponFieldsPacketAccessor orig = ((SyncHandWeaponFieldsPacketAccessor) ((SyncHandWeaponFieldsPacket) (Object) this));

		orig.getPlayerAccessor().parse(b, connection);
		orig.getContainerIdAccessor().parse(b, connection);
		orig.setItemIdAccessor(b.getInt());
		orig.setCurrentAmmoCountAccessor(b.getInt());
		orig.setRoundChamberedAccessor(b.getBoolean());
		orig.setContainsClipAccessor(b.getBoolean());
		orig.setSpentRoundCountAccessor(b.getInt());
		orig.setSpentRoundChamberedAccessor(b.getBoolean());
		orig.setIsJammedAccessor(b.getBoolean());
		orig.setMaxRangeAccessor(b.getFloat());
		orig.setMinRangeRangedAccessor(b.getFloat());
		orig.setClipSizeAccessor(b.getInt());
		orig.setReloadTimeAccessor(b.getInt());
		orig.setRecoilDelayAccessor(b.getInt());
		orig.setAimingTimeAccessor(b.getInt());
		orig.setHitChanceAccessor(b.getInt());
		orig.setMinAngleAccessor(b.getFloat());
		orig.setMinDamageAccessor(b.getFloat());
		orig.setMaxDamageAccessor(b.getFloat());

		try {
			byte count = b.getByte();
			orig.getAttachmentsAccessor().clear();

			for (byte i = 0; i < count; i++) {
				WeaponPart part = (WeaponPart) InventoryItemFactoryAccessor.CreateItemInvoker(b.getInt());
				b.getByte();
				if (part != null) {
					orig.getAttachmentsAccessor().add(part);
					part.load(b.bb, 251);
				}
			}
		} catch (IOException e) {
			DebugType.General.printException(e, LogSeverity.Error);
			throw new RuntimeException(e.getMessage());
		}

		byte hasModData = b.getByte();
		if (hasModData > 0) {
			orig.setModdataAccessor(LuaManager.platform.newTable());

			try {
				orig.getModdataAccessor().load(b.bb, 251);
			} catch (IOException e) {
				DebugType.General.printException(e, LogSeverity.Error);
			}
		}
	}
}
