package com.lance5057.mixin;

import java.io.IOException;
import java.nio.ByteBuffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.lance5057.mixin.accessors.HandWeaponAccessor;
import com.lance5057.mixin.accessors.InventoryItemAccessor;
import com.lance5057.mixin.accessors.InventoryItemFactoryAccessor;

import zombie.GameWindow;
import zombie.inventory.InventoryItem;
import zombie.inventory.types.HandWeapon;
import zombie.inventory.types.WeaponPart;
import zombie.util.StringUtils;
import zombie.util.io.BitHeader;
import zombie.util.io.BitHeaderRead;

@Mixin(HandWeapon.class)
public class HandWeaponMixin {
	@Inject(method = "load", at = @At("HEAD"), cancellable = true)
	public void load(ByteBuffer input, int worldVersion, CallbackInfo ci) throws IOException {
		HandWeaponAccessor orig = ((HandWeaponAccessor) ((HandWeapon) (Object) this));
		InventoryItemAccessor sup = ((InventoryItemAccessor) ((HandWeapon) (Object) this));
		
		orig.clearAllWeaponPartsInvoker();
		sup.getloadInvoker(input, worldVersion);
		orig.maxRange = 1.0F;
		orig.minRangeRanged = 0.0F;
		orig.clipSize = 0;
		orig.minDamage = 0.4F;
		orig.maxDamage = 1.5F;
		orig.recoilDelay = 0;
		orig.aimingTime = 0;
		orig.reloadTime = 0;
		orig.hitChance = 0;
		orig.minAngle = 0.5F;
		orig.explosionTimer = 0;
		orig.maxAngle = 1.0F;
		orig.bloodLevel = 0.0F;
		orig.containsClip = false;
		orig.roundChambered = false;
		orig.isJammed = false;
		orig.weaponSprite = orig.getScriptItem().getWeaponSprite();
		orig.isMelee = !orig.weaponCategories.isEmpty();
		orig.isExplosive = "Explosives".equals(orig.scriptItem.displayCategory);
		BitHeaderRead bits = BitHeader.allocRead(BitHeader.HeaderSize.Integer, input);
		if (!bits.equals(0)) {
			if (bits.hasFlags(1)) {
				orig.setMaxRange(input.getFloat());
			}

			if (bits.hasFlags(2)) {
				orig.setMinRangeRanged(input.getFloat());
			}

			if (bits.hasFlags(4)) {
				orig.setClipSize(input.getInt());
			}

			if (bits.hasFlags(8)) {
				orig.setMinDamage(input.getFloat());
			}

			if (bits.hasFlags(16)) {
				orig.setMaxDamage(input.getFloat());
			}

			if (bits.hasFlags(32)) {
				orig.setRecoilDelay(input.getInt());
			}

			if (bits.hasFlags(64)) {
				orig.setAimingTime(input.getInt());
			}

			if (bits.hasFlags(128)) {
				orig.setReloadTime(input.getInt());
			}

			if (bits.hasFlags(256)) {
				orig.setHitChance(input.getInt());
			}

			if (bits.hasFlags(512)) {
				orig.setMinAngle(input.getFloat());
			}

			if (bits.hasFlags(1024)) {
				byte count = input.get();

				for (byte b = 0; b < count; b++) {
					InventoryItem item = InventoryItemFactoryAccessor.CreateItemInvoker(input.getInt());
					input.get();
					item.load(input, worldVersion);
					if (item instanceof WeaponPart weaponPart) {
						orig.attachWeaponPart(null, weaponPart, false);
					}
				}
			}

			if (bits.hasFlags(2048)) {
				orig.setFireMode(GameWindow.ReadString(input));
			}

			if (bits.hasFlags(4096)) {
				orig.setCyclicRateMultiplier(input.getFloat());
			}

			if (bits.hasFlags(65536)) {
				orig.setExplosionTimer(input.getInt());
			}

			if (bits.hasFlags(131072)) {
				orig.setMaxAngle(input.getFloat());
			}

			if (bits.hasFlags(262144)) {
				orig.setBloodLevel(input.getFloat());
			}

			orig.setContainsClip(bits.hasFlags(524288));
			if (StringUtils.isNullOrWhitespace(orig.magazineType)) {
				orig.setContainsClip(false);
			}

			orig.setRoundChambered(bits.hasFlags(1048576));
			orig.setJammed(bits.hasFlags(2097152));
			if (bits.hasFlags(4194304)) {
				orig.setWeaponSprite(GameWindow.ReadString(input));
			}

			if (bits.hasFlags(8388608)) {
				orig.setMinSightRange(input.getFloat());
			}

			if (bits.hasFlags(16777216)) {
				orig.setMaxSightRange(input.getFloat());
			}

			if (bits.hasFlags(33554432)) {
				byte count = input.get();

				for (byte b = 0; b < count; b++) {
					if (InventoryItemFactoryAccessor
							.CreateItemInvoker(input.getInt()) instanceof WeaponPart weaponPart) {
						orig.attachWeaponPart(null, weaponPart, false);
					}
				}
			}
		}

		bits.release();
		ci.cancel();
	}
}
