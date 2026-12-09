package com.lance5057.mixin.accessors;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import zombie.world.DictionaryData;
import zombie.world.EntityInfo;
import zombie.world.ItemInfo;

@Mixin(DictionaryData.class)
public interface DictionaryDataAccessor {
	@Accessor("itemIdToInfoMap")
	public Map<Integer, ItemInfo> getItemIdToInfoMap();

	@Mutable
	@Accessor("itemTypeToInfoMap")
	public Map<String, ItemInfo> getItemTypeToInfoMap();

	@Accessor("entityIdToInfoMap")
	public Map<Integer, EntityInfo> getEntityIdToInfoMap();

	@Mutable
	@Accessor("entityTypeToInfoMap")
	public Map<String, EntityInfo> getEntityTypeToInfoMap();

	@Mutable
	@Accessor("spriteNameToIdMap")
	public Map<String, Integer> getSpriteNameToIdMap();

	@Mutable
	@Accessor("spriteIdToNameMap")
	public Map<Integer, String> getSpriteIdToNameMap();

	@Mutable
	@Accessor("objectNameToIdMap")
	public Map<String, Byte> getObjectNameToIdMap();

	@Mutable
	@Accessor("objectIdToNameMap")
	public Map<Byte, String> getObjectIdToNameMap();

	@Mutable
	@Accessor("unsetObject")
	public ArrayList<String> getUnsetObject();

	@Mutable
	@Accessor("unsetSprites")
	public ArrayList<String> getUnsetSprites();

	@Accessor("nextInfoId")
	public int getNextInfoId();

	@Accessor("nextInfoId")
	public void setNextInfoId(int nextInfoId);

	@Accessor("nextSpriteNameId")
	public int getNextSpriteNameId();

	@Accessor("nextSpriteNameId")
	public void setNextSpriteNameId(int priteNameId);

	@Accessor("mextObjectNameId")
	public byte getMextObjectNameId();

	@Accessor("mextObjectNameId")
	public void setMextObjectNameId(byte mextObjectNameId);

	@Invoker("getDictionaryMods")
	public void invokeGetDictionaryMods(List<String> modIDs);

	@Invoker("getModuleList")
	public void invokeGetModuleList(List<String> modules);

//	protected byte[] serverDataCache;

}