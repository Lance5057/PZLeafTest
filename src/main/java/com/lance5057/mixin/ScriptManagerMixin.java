package com.lance5057.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.lance5057.ExampleMod;

import zombie.scripting.ScriptManager;
import zombie.scripting.objects.Item;

@Mixin(ScriptManager.class)
public class ScriptManagerMixin {

}
