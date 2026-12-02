package com.lance5057.mixin.accessors;

import java.nio.ByteBuffer;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.world.EntityInfo;

@Mixin(EntityInfo.class)
public interface EntityInfoAccessor {
//	@Invoker("load")
//	public void load(ByteBuffer bb, int version, List<String> modIDs, List<String> modules);
}
