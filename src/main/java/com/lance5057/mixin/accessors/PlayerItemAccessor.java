package com.lance5057.mixin.accessors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.network.fields.PlayerItem;

@Mixin(PlayerItem.class)
public interface PlayerItemAccessor {
//	@Invoker("setID")
//	public static void setIDInvoker(int id) {
//		throw new AssertionError();
//	}
//	
//	@Invoker("getID")
//	public static int getIDInvoker() {
//		throw new AssertionError();
//	}
}
