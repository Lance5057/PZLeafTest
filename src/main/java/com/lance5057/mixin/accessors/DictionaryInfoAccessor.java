package com.lance5057.mixin.accessors;

import java.nio.ByteBuffer;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.scripting.entity.GameEntityScript;
import zombie.world.DictionaryInfo;

@Mixin({ DictionaryInfo.class })
public interface DictionaryInfoAccessor {
	@Accessor("name")
	String getNameAccessor();

	@Accessor("name")
	void setNameAccessor(String name);

	@Accessor("moduleName")
	String getModuleNameAccessor();

	@Accessor("moduleName")
	void setModuleNameAccessor(String moduleName);

	@Accessor("fullType")
	String getFullTypeAccessor();

	@Accessor("fullType")
	void setFullTypeAccessor(String fullType);

	@Accessor("registryId")
	int getRegistryIdAccessor();

	@Accessor("registryId")
	void setRegistryIdAccessor(int registryId);

	@Accessor("existsAsVanilla")
	boolean getExistsAsVanillaAccessor();

	@Accessor("existsAsVanilla")
	void setExistsAsVanillaAccessor(boolean existsAsVanilla);

	@Accessor("isModded")
	boolean getIsModdedAccessor();

	@Accessor("isModded")
	void setIsModdedAccessor(boolean isModded);

	@Accessor("modId")
	String getModIdAccessor();

	@Accessor("modId")
	void setModIdAccessor(String modId);

	@Accessor("obsolete")
	boolean getObsoleteAccessor();

	@Accessor("obsolete")
	void setObsoleteAccessor(boolean obsolete);

	@Accessor("removed")
	boolean getRemovedAccessor();

	@Accessor("removed")
	void setRemovedAccessor(boolean removed);

	@Accessor("isLoaded")
	boolean getIsLoadedAccessor();

	@Accessor("isLoaded")
	void setIsLoadedAccessor(boolean isLoaded);

	@Accessor("modOverrides")
	List<String> getModOverridesAccessor();

	@Accessor("modOverrides")
	void setModOverridesAccessor(List<String> modOverrides);

	@Accessor("entityScript")
	GameEntityScript getEntityScriptAccessor();

	@Accessor("entityScript")
	void setEntityScriptAccessor(GameEntityScript entityScript);

	@Invoker("load")
	public void invokeLoad(ByteBuffer bb, int version, List<String> modIDs, List<String> modules);

	@Invoker("save")
	public void invokeSave(ByteBuffer bb, List<String> modIDs, List<String> modules);
}
