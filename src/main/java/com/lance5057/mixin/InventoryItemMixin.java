package com.lance5057.mixin;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Objects;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

import com.lance5057.ExampleMod;
import com.lance5057.mixin.accessors.DictionaryInfoAccessor;
import com.lance5057.mixin.accessors.InventoryItemAccessor;
import com.lance5057.mixin.accessors.InventoryItemFactoryAccessor;
import com.lance5057.mixin.accessors.WorldDictionaryAccessor;

import zombie.GameWindow;
import zombie.core.Core;
import zombie.core.logger.ExceptionLogger;
import zombie.core.textures.Texture;
import zombie.core.utils.Bits;
import zombie.debug.DebugLog;
import zombie.inventory.InventoryItem;
import zombie.util.io.BitHeader;
import zombie.util.io.BitHeaderWrite;
import zombie.world.DictionaryInfo;
import zombie.world.WorldDictionary;

@Mixin(InventoryItem.class)
public class InventoryItemMixin {
//	@Inject(method = "loadItem(Ljava/nio/ByteBuffer;IZLzombie/inventory/InventoryItem;)Lzombie/inventory/InventoryItem;", at = @At("HEAD"), cancellable = true)
	@Overwrite
	public static InventoryItem loadItem(ByteBuffer input, int worldVersion, boolean doSaveTypeCheck, InventoryItem i)
			throws IOException {
		ExampleMod.LOGGER.println("LoadItem");
		int dataLen = input.getInt();
		if (dataLen > 0 && dataLen <= input.remaining()) {
			int position = input.position();
			int registryID = input.getInt();
			byte saveType = input.get();
			InventoryItem item = i;
			if (item == null) {
				item = InventoryItemFactoryAccessor.CreateItemInvoker(registryID);
				ExampleMod.LOGGER.println("Created an Item - " + registryID);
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

				return item;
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
				return null;
			}
		} else {
			throw new IOException("InventoryItem.loadItem() invalid item data length: " + dataLen);
		}
	}

	@Inject(method = "save", at = @At("HEAD"), cancellable = true)
	public void save(ByteBuffer output, boolean net) throws IOException {
		InventoryItemAccessor accessor = ((InventoryItemAccessor) ((InventoryItem) (Object) accessor));

		output.putInt(accessor.getRegistryIdAccessor());
		output.put((byte) -1);
		output.putInt(accessor.getIdAccessor());
		BitHeaderWrite header = BitHeader.allocWrite(BitHeader.HeaderSize.Byte, output);
		if (accessor.getCurrentUsesInvoker() != 1) {
			header.addFlags(1);
			output.putInt(accessor.getCurrentUsesInvoker());
		}

		if (accessor.getConditionAccessor() != accessor.getConditionMaxAccessor()) {
			header.addFlags(4);
			output.put((byte) accessor.getConditionInvoker());
		}

		if (accessor.getVisualAccessor() != null) {
			header.addFlags(8);
			accessor.getVisualAccessor().save(output);
		}

		if (accessor.isCustomColorInvoker()
				&& (accessor.getColAccessor().r != 1.0F || accessor.getColAccessor().g != 1.0F
						|| accessor.getColAccessor().b != 1.0F || accessor.getColAccessor().a != 1.0F)) {
			header.addFlags(16);
			output.put(Bits.packFloatUnitToByte(accessor.getColorInvoker().r));
			output.put(Bits.packFloatUnitToByte(accessor.getColorInvoker().g));
			output.put(Bits.packFloatUnitToByte(accessor.getColorInvoker().b));
			output.put(Bits.packFloatUnitToByte(accessor.getColorInvoker().a));
		}

		if (accessor.getItemCapacityAccessor() != -1.0F) {
			header.addFlags(32);
			output.putFloat(accessor.getItemCapacityAccessor());
		}

		BitHeaderWrite bits = BitHeader.allocWrite(BitHeader.HeaderSize.Integer, output);
		if (accessor.getTableAccessor() != null && !accessor.getTableAccessor().isEmpty()) {
			bits.addFlags(1);
			accessor.getTableAccessor().save(output);
		}

		if (accessor.isActivatedInvoker()) {
			bits.addFlags(2);
		}

		if (accessor.getHaveBeenRepairedAccessor() != 0) {
			bits.addFlags(4);
			output.putShort((short) accessor.getHaveBeenRepairedInvoker());
		}

		if (accessor.getNameAccessor() != null
				&& !accessor.getNameAccessor().equals(accessor.getOriginalNameAccessor())) {
			bits.addFlags(8);
			GameWindow.WriteString(output, accessor.getNameAccessor());
		}

		if (accessor.getByteDataAccessor() != null) {
			bits.addFlags(16);
			accessor.getByteDataAccessor().rewind();
			output.putInt(accessor.getByteDataAccessor().limit());
			output.put(accessor.getByteDataAccessor());
			accessor.getByteDataAccessor().flip();
		}

		if (accessor.extraItems != null && !accessor.extraItems.isEmpty()) {
			bits.addFlags(32);
			output.putInt(accessor.extraItems.size());

			for (int i = 0; i < accessor.extraItems.size(); i++) {
				output.putShort(WorldDictionary.getItemRegistryID(accessor.extraItems.get(i)));
			}
		}

		if (accessor.isCustomNameInvoker()) {
			bits.addFlags(64);
		}

		if (accessor.isCustomWeightInvoker()) {
			bits.addFlags(128);
			output.putFloat(accessor.isCustomWeight() ? accessor.getActualWeight() : -1.0F);
		}

		if (accessor.keyId != -1) {
			bits.addFlags(256);
			output.putInt(accessor.getKeyId());
		}

		if (accessor.remoteControlId != -1 || accessor.remoteRange != 0) {
			bits.addFlags(1024);
			output.putInt(accessor.getRemoteControlIDInvoker());
			output.putInt(accessor.getRemoteRangeInvoker());
		}

		if (accessor.colorRed != 1.0F || accessor.colorGreen != 1.0F || accessor.colorBlue != 1.0F) {
			bits.addFlags(2048);
			output.put(Bits.packFloatUnitToByte(accessor.colorRed));
			output.put(Bits.packFloatUnitToByte(accessor.colorGreen));
			output.put(Bits.packFloatUnitToByte(accessor.colorBlue));
		}

		if (accessor.worker != null) {
			bits.addFlags(4096);
			GameWindow.WriteString(output, accessor.getWorkerInvoker());
		}

		if (accessor.wetCooldown != -1.0F) {
			bits.addFlags(8192);
			output.putFloat(accessor.wetCooldown);
		}

		if (accessor.isFavoriteInvoker()) {
			bits.addFlags(16384);
		}

		if (accessor.stashMap != null) {
			bits.addFlags(32768);
			GameWindow.WriteString(output, accessor.stashMap);
		}

		if (accessor.isInfectedInvoker()) {
			bits.addFlags(65536);
		}

		if (accessor.currentAmmoCount != 0) {
			bits.addFlags(131072);
			output.putInt(accessor.currentAmmoCount);
		}

		if (accessor.attachedSlot != -1) {
			bits.addFlags(262144);
			output.putInt(accessor.attachedSlot);
		}

		if (accessor.attachedSlotType != null) {
			bits.addFlags(524288);
			GameWindow.WriteString(output, accessor.attachedSlotType);
		}

		if (accessor.attachedToModel != null) {
			bits.addFlags(1048576);
			GameWindow.WriteString(output, accessor.attachedToModel);
		}

		if (accessor.maxCapacity != -1) {
			bits.addFlags(2097152);
			output.putInt(accessor.maxCapacity);
		}

		if (accessor.isRecordedMediaInvoker()) {
			bits.addFlags(4194304);
			output.putShort(accessor.recordedMediaIndex);
		}

		if (accessor.worldScale != 1.0F) {
			bits.addFlags(16777216);
			output.putFloat(accessor.worldScale);
		}

		if (accessor.isInitialised) {
			bits.addFlags(33554432);
		}

		if (accessor.requiresEntitySaveInvoker()) {
			bits.addFlags(67108864);
			accessor.saveEntity(output);
		}

		if (accessor.animalTracks != null) {
			bits.addFlags(134217728);
			accessor.animalTracks.save(output);
		}

		if (accessor.texture != null && accessor.texture.getName() != null
				&& accessor.texture != Texture.getSharedTexture("media/inventory/Question_On.png")
				&& accessor.scriptItem.getIcon() != null && !Objects.equals(accessor.scriptItem.getIcon(), "None")
				&& !Objects.equals(accessor.scriptItem.getIcon(), "default")) {
			String icon1 = accessor.texture.getName();
			int p = icon1.lastIndexOf(File.separator);
			if (p != -1) {
				icon1 = icon1.substring(p + 1).replace(".png", "");
			}

			String icon2 = "Item_" + accessor.scriptItem.getIcon();
			if (!Objects.equals(icon1, icon2)) {
				bits.addFlags(268435456);
				GameWindow.WriteString(output, accessor.texture.getName());
			}
		}

		if (accessor.modelIndex > -1) {
			bits.addFlags(536870912);
			output.putInt(accessor.modelIndex);
		}

		if (accessor.worldXRotation != 0.0F || accessor.worldYRotation != 0.0F || accessor.worldZRotation != -1.0F) {
			bits.addFlags(1073741824);
			output.putFloat(accessor.worldXRotation);
			output.putFloat(accessor.worldYRotation);
			output.putFloat(accessor.worldZRotation);
		}

		if (!bits.equals(0)) {
			header.addFlags(64);
			bits.write();
		} else {
			output.position(bits.getStartPosition());
		}

		header.write();
		header.release();
		bits.release();
	}
}
