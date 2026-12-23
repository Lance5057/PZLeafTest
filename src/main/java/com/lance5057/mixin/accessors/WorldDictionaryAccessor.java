package com.lance5057.mixin.accessors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.world.ItemInfo;
import zombie.world.WorldDictionary;

@Mixin(WorldDictionary.class)
public interface WorldDictionaryAccessor {
	@Invoker("getItemTypeDebugString")
	public static String getItemTypeDebugStringInvoker(int id) {
		throw new AssertionError();
	}

	@Invoker("getItemInfoFromID")
	public static ItemInfo getItemInfoFromIDInvoker(int registryID) {
		throw new AssertionError();
	}
	
	@Invoker("getItemRegistryID")
	public static int getItemRegistryIDInvoker(String fullType) {
		throw new AssertionError();
	}
}
