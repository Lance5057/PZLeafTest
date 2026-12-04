package com.lance5057.mixin.accessors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.inventory.InventoryItem;
import zombie.inventory.InventoryItemFactory;

@Mixin(InventoryItemFactory.class)
public interface InventoryItemFactoryAccessor {
	@Invoker("CreateItem")
	public static InventoryItem CreateItemInvoker(int registryID) {
		throw new AssertionError();
	}
}
