package com.lance5057.mixin.accessors;

import org.spongepowered.asm.mixin.Mixin;

import zombie.world.EntityInfo;

@Mixin(EntityInfo.class)
public interface EntityInfoAccessor {
//	@Invoker("load")
//	public void load(ByteBuffer bb, int version, List<String> modIDs, List<String> modules);
}
