package com.lance5057.mixin.accessors;

import java.io.IOException;
import java.nio.ByteBuffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.world.ScriptsDictionary;

@Mixin(ScriptsDictionary.class)
public interface ScriptsDictionaryAccessor {
	@Invoker("loadFromByteBuffer")
	public static void invokeLoadFromByteBuffer(ByteBuffer bb, int version) throws IOException {
		throw new AssertionError();
	}

	@Invoker("saveToByteBuffer")
	public static void invokeSaveToByteBuffer(ByteBuffer bb) {
		throw new AssertionError();
	}
}
