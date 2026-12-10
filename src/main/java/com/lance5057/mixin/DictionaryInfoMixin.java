package com.lance5057.mixin;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.lance5057.ExampleMod;
import com.lance5057.mixin.accessors.DictionaryInfoAccessor;

import zombie.GameWindow;
import zombie.core.utils.Bits;
import zombie.world.DictionaryInfo;

@Mixin(DictionaryInfo.class)
public class DictionaryInfoMixin {
	@Inject(method = "save", at = @At("HEAD"), cancellable = true)
	protected void save(ByteBuffer bb, List<String> modIDs, List<String> modules, CallbackInfo ci) {
//		ExampleMod.LOGGER.println("save");
		DictionaryInfoAccessor accessor = ((DictionaryInfoAccessor) ((DictionaryInfo<?>) (Object) this));

//		ExampleMod.LOGGER.println(accessor.getRegistryIdAccessor());
		bb.putInt(accessor.getRegistryIdAccessor());
		if (modules.size() > 127) {
			bb.putShort((short) modules.indexOf(accessor.getModuleNameAccessor()));
		} else {
			bb.put((byte) modules.indexOf(accessor.getModuleNameAccessor()));
		}

		GameWindow.WriteString(bb, accessor.getNameAccessor());
		byte bits = 0;
		int positionBits = bb.position();
		bb.put((byte) 0);
		if (accessor.getIsModdedAccessor()) {
			bits = Bits.addFlags(bits, 1);
			if (modIDs.size() > 127) {
				bb.putShort((short) modIDs.indexOf(accessor.getModIdAccessor()));
			} else {
				bb.put((byte) modIDs.indexOf(accessor.getModIdAccessor()));
			}
		}

		if (accessor.getExistsAsVanillaAccessor()) {
			bits = Bits.addFlags(bits, 2);
		}

		if (accessor.getObsoleteAccessor()) {
			bits = Bits.addFlags(bits, 4);
		}

		if (accessor.getRemovedAccessor()) {
			bits = Bits.addFlags(bits, 8);
		}

		if (accessor.getModOverridesAccessor() != null) {
			bits = Bits.addFlags(bits, 16);
			if (accessor.getModOverridesAccessor().size() == 1) {
				if (modIDs.size() > 127) {
					bb.putShort((short) modIDs.indexOf(accessor.getModOverridesAccessor().get(0)));
				} else {
					bb.put((byte) modIDs.indexOf(accessor.getModOverridesAccessor().get(0)));
				}
			} else {
				bits = Bits.addFlags(bits, 32);
				bb.put((byte) accessor.getModOverridesAccessor().size());

				for (int i = 0; i < accessor.getModOverridesAccessor().size(); i++) {
					if (modIDs.size() > 127) {
						bb.putShort((short) modIDs.indexOf(accessor.getModOverridesAccessor().get(i)));
					} else {
						bb.put((byte) modIDs.indexOf(accessor.getModOverridesAccessor().get(i)));
					}
				}
			}
		}

		int positionEnd = bb.position();
		bb.position(positionBits);
		bb.put(bits);
		bb.position(positionEnd);

		ci.cancel();
	}

	@Inject(method = "load", at = @At("HEAD"), cancellable = true)
	protected void load(ByteBuffer bb, int version, List<String> modIDs, List<String> modules, CallbackInfo ci) {
//		ExampleMod.LOGGER.println("load");
		DictionaryInfoAccessor accessor = ((DictionaryInfoAccessor) ((DictionaryInfo<?>) (Object) this));

		accessor.setRegistryIdAccessor(bb.getInt());
		accessor.setModuleNameAccessor(modules.get(modules.size() > 127 ? bb.getShort() : bb.get()));
		accessor.setModuleNameAccessor(GameWindow.ReadString(bb));
		accessor.setFullTypeAccessor(accessor.getModuleNameAccessor() + "." + accessor.getNameAccessor());
		byte bits = bb.get();
		if (Bits.hasFlags(bits, 1)) {
			accessor.setModIdAccessor(modIDs.get(modIDs.size() > 127 ? bb.getShort() : bb.get()));
			accessor.setIsModdedAccessor(true);
		} else {
			accessor.setModIdAccessor("pz-vanilla");
			accessor.setIsModdedAccessor(false);
		}

		accessor.setExistsAsVanillaAccessor(Bits.hasFlags(bits, 2));
		accessor.setObsoleteAccessor(Bits.hasFlags(bits, 4));
		accessor.setRemovedAccessor(Bits.hasFlags(bits, 8));
		if (Bits.hasFlags(bits, 16)) {
			if (accessor.getModOverridesAccessor() == null) {
				accessor.setModOverridesAccessor(new ArrayList<>());
			}

			accessor.getModOverridesAccessor().clear();
			if (!Bits.hasFlags(bits, 32)) {
				accessor.getModOverridesAccessor().add(modIDs.get(modIDs.size() > 127 ? bb.getShort() : bb.get()));
			} else {
				int count = bb.get();

				for (int i = 0; i < count; i++) {
					accessor.getModOverridesAccessor().add(modIDs.get(modIDs.size() > 127 ? bb.getShort() : bb.get()));
				}
			}
		}

		ci.cancel();
	}
}
