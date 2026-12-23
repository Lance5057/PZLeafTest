package com.lance5057.mixin.accessors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.network.fields.IDInteger;

@Mixin(IDInteger.class)
public interface IDIntegerAccessor {
	@Invoker("setID")
	public void setIDInvoker(int id);

	@Invoker("getID")
	public int getIDInvoker();
}
