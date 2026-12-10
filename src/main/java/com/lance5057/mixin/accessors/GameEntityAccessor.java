package com.lance5057.mixin.accessors;

import java.io.IOException;
import java.nio.ByteBuffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.entity.GameEntity;

@Mixin(GameEntity.class)
public interface GameEntityAccessor {
	@Invoker("requiresEntitySave")
	public boolean requiresEntitySaveInvoker();
	
	@Invoker("saveEntity")
	public void saveEntityInvoker(ByteBuffer output) throws IOException;
}
