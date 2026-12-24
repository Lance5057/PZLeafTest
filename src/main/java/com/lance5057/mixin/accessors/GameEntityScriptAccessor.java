package com.lance5057.mixin.accessors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.scripting.entity.GameEntityScript;

@Mixin(GameEntityScript.class)
public interface GameEntityScriptAccessor {
	@Invoker("setRegistry_id")
	public void invokeSetRegistry_id(int id);
	
	@Invoker("getRegistry_id")
	public int invokeGetRegistry_id();
}
