package com.lance5057.mixin;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.lance5057.ExampleMod;
import com.lance5057.mixin.accessors.DictionaryInfoAccessor;

import zombie.GameWindow;
import zombie.core.utils.Bits;
import zombie.scripting.entity.GameEntityScript;
import zombie.world.DictionaryInfo;

@Mixin(DictionaryInfo.class)
public class DictionaryInfoMixin {
	@Shadow
	protected String name;
	@Shadow
	protected String moduleName;
	@Shadow
	protected String fullType;
//	@Shadow
//	protected int registryId;
	@Shadow
	protected boolean existsAsVanilla;
	@Shadow
	protected boolean isModded;
	@Shadow
	protected String modId;
	@Shadow
	protected boolean obsolete;
	@Shadow
	protected boolean removed;
	@Shadow
	protected boolean isLoaded;
	@Shadow
	protected List<String> modOverrides;
	@Shadow
	protected GameEntityScript entityScript;

	@Inject(method = "save", at = @At("HEAD"), cancellable = true)
	protected void save(ByteBuffer bb, List<String> modIDs, List<String> modules, CallbackInfo ci) {

		DictionaryInfoAccessor accessor = ((DictionaryInfoAccessor) ((DictionaryInfo<?>) (Object) this));
		int rid = accessor.getRegistryIdAccessor();
		ExampleMod.LOGGER.println("DictionaryInfo$save: Saving ID: " + rid + " - " + this.name);
		bb.putInt(rid);
		if (modules.size() > 127) {
			bb.putShort((short) modules.indexOf(this.moduleName));
		} else {
			bb.put((byte) modules.indexOf(this.moduleName));
		}

		GameWindow.WriteString(bb, this.name);
		byte bits = 0;
		int positionBits = bb.position();
		bb.put((byte) 0);
		if (this.isModded) {
			bits = Bits.addFlags(bits, 1);
			if (modIDs.size() > 127) {
				bb.putShort((short) modIDs.indexOf(this.modId));
			} else {
				bb.put((byte) modIDs.indexOf(this.modId));
			}
		}

		if (this.existsAsVanilla) {
			bits = Bits.addFlags(bits, 2);
		}

		if (this.obsolete) {
			bits = Bits.addFlags(bits, 4);
		}

		if (this.removed) {
			bits = Bits.addFlags(bits, 8);
		}

		if (this.modOverrides != null) {
			bits = Bits.addFlags(bits, 16);
			if (this.modOverrides.size() == 1) {
				if (modIDs.size() > 127) {
					bb.putShort((short) modIDs.indexOf(this.modOverrides.getFirst()));
				} else {
					bb.put((byte) modIDs.indexOf(this.modOverrides.getFirst()));
				}
			} else {
				bits = Bits.addFlags(bits, 32);
				bb.put((byte) this.modOverrides.size());

				for (int i = 0; i < this.modOverrides.size(); i++) {
					if (modIDs.size() > 127) {
						bb.putShort((short) modIDs.indexOf(this.modOverrides.get(i)));
					} else {
						bb.put((byte) modIDs.indexOf(this.modOverrides.get(i)));
					}
				}
			}
		}

		int positionEnd = bb.position();
		bb.position(positionBits);
		bb.put(bits);
		bb.position(positionEnd);

//		ExampleMod.LOGGER.println("Saving - " + ((DictionaryInfo<?>) (Object) this).ToString());
//		ExampleMod.LOGGER.println(bb.toString());

		ci.cancel();
	}

	@Inject(method = "load", at = @At("HEAD"), cancellable = true)
	protected void load(ByteBuffer bb, int version, List<String> modIDs, List<String> modules, CallbackInfo ci) {
//		ExampleMod.LOGGER.println("load");
		DictionaryInfoAccessor accessor = ((DictionaryInfoAccessor) ((DictionaryInfo<?>) (Object) this));

		int rid = bb.getInt();
		accessor.setRegistryIdAccessor(rid);

		ExampleMod.LOGGER.println("DictionaryInfo$save: Loading ID: " + rid);
		this.moduleName = modules.get(modules.size() > 127 ? bb.getShort() : bb.get());
		this.name = GameWindow.ReadString(bb);
		this.fullType = this.moduleName + "." + this.name;
		byte bits = bb.get();
		if (Bits.hasFlags(bits, 1)) {
			this.modId = modIDs.get(modIDs.size() > 127 ? bb.getShort() : bb.get());
			this.isModded = true;
		} else {
			this.modId = "pz-vanilla";
			this.isModded = false;
		}

		this.existsAsVanilla = Bits.hasFlags(bits, 2);
		this.obsolete = Bits.hasFlags(bits, 4);
		this.removed = Bits.hasFlags(bits, 8);
		if (Bits.hasFlags(bits, 16)) {
			if (this.modOverrides == null) {
				this.modOverrides = new ArrayList<>();
			}

			this.modOverrides.clear();
			if (!Bits.hasFlags(bits, 32)) {
				this.modOverrides.add(modIDs.get(modIDs.size() > 127 ? bb.getShort() : bb.get()));
			} else {
				int count = bb.get();

				for (int i = 0; i < count; i++) {
					this.modOverrides.add(modIDs.get(modIDs.size() > 127 ? bb.getShort() : bb.get()));
				}
			}
		}

		ExampleMod.LOGGER.println("Loading - " + ((DictionaryInfo<?>) (Object) this).ToString());
		ExampleMod.LOGGER.println(bb.toString());

		ci.cancel();
	}
}
