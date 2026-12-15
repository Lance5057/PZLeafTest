package com.lance5057.mixin.accessors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.inventory.types.HandWeapon;

@Mixin(HandWeapon.class)
public interface HandWeaponAccessor {

	@Invoker("clearAllWeaponParts")
	void clearAllWeaponPartsInvoker();

}
