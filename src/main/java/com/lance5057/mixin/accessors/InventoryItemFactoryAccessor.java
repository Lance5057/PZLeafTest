package com.lance5057.mixin.accessors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.inventory.InventoryItem;
import zombie.inventory.InventoryItemFactory;

@Mixin(InventoryItemFactory.class)
public interface InventoryItemFactoryAccessor {
	@Invoker("CreateItem")
	public static InventoryItem CreateItemInvoker(int registryID) {
		throw new AssertionError();
	}

	@Mutable
	@Invoker("createItemInternal")
	public static InventoryItem createItemInternalInvoker(String itemType, float useDelta, boolean moduleDefaultsToBase,
			boolean isFirstTimeCreated) {
		throw new AssertionError();
	}
}
