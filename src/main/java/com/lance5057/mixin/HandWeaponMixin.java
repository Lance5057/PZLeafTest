package com.lance5057.mixin;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.lance5057.ExampleMod;
import com.lance5057.mixin.accessors.InventoryItemFactoryAccessor;

import zombie.GameWindow;
import zombie.characters.IsoGameCharacter;
import zombie.inventory.InventoryItem;
import zombie.inventory.InventoryItemFactory;
import zombie.inventory.types.HandWeapon;
import zombie.inventory.types.WeaponPart;
import zombie.scripting.objects.Item;
import zombie.scripting.objects.WeaponCategory;
import zombie.util.StringUtils;
import zombie.util.io.BitHeader;
import zombie.util.io.BitHeaderRead;

@Mixin(HandWeapon.class)
public abstract class HandWeaponMixin extends InventoryItem {
	public HandWeaponMixin(String module, String name, String type, Item item) {
		super(module, name, type, item);
		// TODO Auto-generated constructor stub
	}

	@Shadow
	private float maxRange;
	@Shadow
	private float minRangeRanged;
	@Shadow
	private int clipSize;
	@Shadow
	private float minDamage;
	@Shadow
	private float maxDamage;
	@Shadow
	private int recoilDelay;
	@Shadow
	private int aimingTime;
	@Shadow
	private int reloadTime;
	@Shadow
	private int hitChance;
	@Shadow
	private int explosionTimer;
	@Shadow
	private float minAngle;
	@Shadow
	private float maxAngle;
	@Shadow
	private float bloodLevel;
	@Shadow
	private boolean containsClip;
	@Shadow
	private boolean roundChambered;
	@Shadow
	private boolean isJammed;
	@Shadow
	private String weaponSprite;
	@Shadow
	private boolean isMelee;
	@Shadow
	private boolean isExplosive;
	@Shadow
	private Set<WeaponCategory> weaponCategories;
	private String magazineType;

	@Inject(method = "load", at = @At("HEAD"), cancellable = true)
	public void load(ByteBuffer input, int worldVersion, CallbackInfo ci) throws IOException {
//		ExampleMod.LOGGER.println("loadin a handweapon");

		this.clearAllWeaponParts();
		super.load(input, worldVersion);
		this.maxRange = 1.0F;
		this.minRangeRanged = 0.0F;
		this.clipSize = 0;
		this.minDamage = 0.4F;
		this.maxDamage = 1.5F;
		this.recoilDelay = 0;
		this.aimingTime = 0;
		this.reloadTime = 0;
		this.hitChance = 0;
		this.minAngle = 0.5F;
		this.explosionTimer = 0;
		this.maxAngle = 1.0F;
		this.bloodLevel = 0.0F;
		this.containsClip = false;
		this.roundChambered = false;
		this.isJammed = false;
		this.weaponSprite = this.getScriptItem().getWeaponSprite();
		this.isMelee = !this.weaponCategories.isEmpty();
		this.isExplosive = "Explosives".equals(this.scriptItem.displayCategory);
		BitHeaderRead bits = BitHeader.allocRead(BitHeader.HeaderSize.Integer, input);
		if (!bits.equals(0)) {
			if (bits.hasFlags(1)) {
				this.setMaxRange(input.getFloat());
			}

			if (bits.hasFlags(2)) {
				this.setMinRangeRanged(input.getFloat());
			}

			if (bits.hasFlags(4)) {
				this.setClipSize(input.getInt());
			}

			if (bits.hasFlags(8)) {
				this.setMinDamage(input.getFloat());
			}

			if (bits.hasFlags(16)) {
				this.setMaxDamage(input.getFloat());
			}

			if (bits.hasFlags(32)) {
				this.setRecoilDelay(input.getInt());
			}

			if (bits.hasFlags(64)) {
				this.setAimingTime(input.getInt());
			}

			if (bits.hasFlags(128)) {
				this.setReloadTime(input.getInt());
			}

			if (bits.hasFlags(256)) {
				this.setHitChance(input.getInt());
			}

			if (bits.hasFlags(512)) {
				this.setMinAngle(input.getFloat());
			}

			if (bits.hasFlags(1024)) {
				byte count = input.get();

				for (byte b = 0; b < count; b++) {
					InventoryItem item = InventoryItemFactoryAccessor.CreateItemInvoker(input.getInt());
					input.get();
					item.load(input, worldVersion);
					if (item instanceof WeaponPart weaponPart) {
						this.attachWeaponPart(null, weaponPart, false);
					}
				}
			}

			if (bits.hasFlags(2048)) {
				this.setFireMode(GameWindow.ReadString(input));
			}

			if (bits.hasFlags(4096)) {
				this.setCyclicRateMultiplier(input.getFloat());
			}

			if (bits.hasFlags(65536)) {
				this.setExplosionTimer(input.getInt());
			}

			if (bits.hasFlags(131072)) {
				this.setMaxAngle(input.getFloat());
			}

			if (bits.hasFlags(262144)) {
				this.setBloodLevel(input.getFloat());
			}

			this.setContainsClip(bits.hasFlags(524288));
			if (StringUtils.isNullOrWhitespace(this.magazineType)) {
				this.setContainsClip(false);
			}

			this.setRoundChambered(bits.hasFlags(1048576));
			this.setJammed(bits.hasFlags(2097152));
			if (bits.hasFlags(4194304)) {
				this.setWeaponSprite(GameWindow.ReadString(input));
			}

			if (bits.hasFlags(8388608)) {
				this.setMinSightRange(input.getFloat());
			}

			if (bits.hasFlags(16777216)) {
				this.setMaxSightRange(input.getFloat());
			}

			if (bits.hasFlags(33554432)) {
				byte count = input.get();

				for (byte b = 0; b < count; b++) {
					if (InventoryItemFactoryAccessor
							.CreateItemInvoker(input.getInt()) instanceof WeaponPart weaponPart) {
						this.attachWeaponPart(null, weaponPart, false);
					}
				}
			}
		}

		bits.release();
		ci.cancel();
	}

	@Shadow
	protected abstract void setMaxSightRange(float float1);

	@Shadow
	protected abstract void setMinSightRange(float float1);

	@Shadow
	protected abstract void setWeaponSprite(String readString);

	@Shadow
	protected abstract void setJammed(boolean hasFlags);

	@Shadow
	protected abstract void setRoundChambered(boolean hasFlags);

	@Shadow
	protected abstract void setContainsClip(boolean hasFlags);

	@Shadow
	protected abstract void setMaxAngle(float float1);

	@Shadow
	protected abstract void setExplosionTimer(int int1);

	@Shadow
	protected abstract void setCyclicRateMultiplier(float float1);

	@Shadow
	protected abstract void setFireMode(String readString);

	@Shadow
	protected abstract void attachWeaponPart(IsoGameCharacter character, WeaponPart weaponPart, boolean b);

	@Shadow
	protected abstract void setMinAngle(float float1);

	@Shadow
	protected abstract void setHitChance(int int1);

	@Shadow
	protected abstract void setReloadTime(int int1);

	@Shadow
	protected abstract void setAimingTime(int int1);

	@Shadow
	protected abstract void setRecoilDelay(int int1);

	@Shadow
	protected abstract void setMaxDamage(float float1);

	@Shadow
	protected abstract void setMinDamage(float float1);

	@Shadow
	protected abstract void setClipSize(int int1);

	@Shadow
	protected abstract void setMinRangeRanged(float float1);

	@Shadow
	protected abstract void setMaxRange(float float1);

//	@Shadow
//	public abstract Item getScriptItem();

	@Shadow
	public abstract void clearAllWeaponParts();

//	@Shadow
//	public abstract void getloadInvoker(ByteBuffer input, int worldVersion);
//
//	@Shadow
//	public abstract void clearAllWeaponParts();

}
