package com.lance5057.mixin.accessors;

import java.nio.ByteBuffer;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.world.DictionaryInfo;

@Mixin({ DictionaryInfo.class })
public interface DictionaryInfoAccessor {

	@Invoker("load")
	public void invokeLoad(ByteBuffer bb, int version, List<String> modIDs, List<String> modules);
}
