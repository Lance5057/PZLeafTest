package com.lance5057.mixin.accessors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import zombie.scripting.objects.Item;
import zombie.world.ItemInfo;

@Mixin(ItemInfo.class)
public interface ItemInfoAccessor {
	@Accessor("scriptItem")
	Item getScriptItemAccessor();
	
	@Accessor("scriptItem")
	void setScriptItemAccessor(Item scriptItem);
}
