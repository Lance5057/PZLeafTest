package com.lance5057.mixin;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.lance5057.ExampleMod;
import com.lance5057.mixin.accessors.DictionaryDataAccessor;
import com.lance5057.mixin.accessors.DictionaryInfoAccessor;
import com.lance5057.mixin.accessors.GameEntityScriptAccessor;
import com.lance5057.mixin.accessors.ItemInfoAccessor;
import com.lance5057.mixin.accessors.ScriptsDictionaryAccessor;
import com.lance5057.mixin.accessors.StringDictionaryAccessor;

import zombie.GameWindow;
import zombie.core.Core;
import zombie.debug.DebugLog;
import zombie.scripting.ScriptManager;
import zombie.scripting.entity.GameEntityScript;
import zombie.world.DictionaryData;
import zombie.world.DictionaryInfo;
import zombie.world.EntityInfo;
import zombie.world.ItemInfo;
import zombie.world.WorldDictionaryException;
import zombie.world.logger.Log;
import zombie.world.logger.WorldDictionaryLogger;

@Mixin(DictionaryData.class)
public abstract class DictionaryDataMixin {
//	@Shadow
//	protected int nextInfoId;

	@Shadow
	protected byte mextObjectNameId;

	@Shadow
	protected int nextSpriteNameId;

	@Shadow
	protected Map<Integer, ItemInfo> itemIdToInfoMap;
	@Shadow
	protected Map<String, ItemInfo> itemTypeToInfoMap;
	@Shadow
	protected Map<Integer, EntityInfo> entityIdToInfoMap;
	@Shadow
	protected Map<String, EntityInfo> entityTypeToInfoMap;
	@Shadow
	protected Map<String, Integer> spriteNameToIdMap;
	@Shadow
	protected Map<Integer, String> spriteIdToNameMap;
	@Shadow
	protected Map<String, Byte> objectNameToIdMap;
	@Shadow
	protected Map<Byte, String> objectIdToNameMap;

	@Inject(method = "getItemRegistryID", at = @At("HEAD"), cancellable = true)
	protected final void getItemRegistryID(String fullType, CallbackInfoReturnable<Integer> ci) {
		ItemInfo info = this.itemTypeToInfoMap.get(fullType);
		if (info != null) {
			ci.setReturnValue(((DictionaryInfoAccessor) info).getRegistryIdAccessor());
			return;
		}

		if (Core.debug) {
			DebugLog.log("WARNING: Cannot get registry id for item: " + fullType);
		}

		ci.setReturnValue(-1);
	}

	@Inject(method = "getDictionaryMods", at = @At("HEAD"), cancellable = true)
	protected final void getDictionaryMods(List<String> list, CallbackInfo ci) {
//		ExampleMod.LOGGER.println("DictionaryData$getDictionaryMods!");
		list.clear();

		for (Entry<Integer, ItemInfo> entry : this.itemIdToInfoMap.entrySet()) {
			if (!list.contains(entry.getValue().getModID())) {
				list.add(entry.getValue().getModID());
//				ExampleMod.LOGGER.println(entry.getValue().getModID());
			}

			if (entry.getValue().getModOverrides() != null) {
				List<String> s = entry.getValue().getModOverrides();
//				ExampleMod.LOGGER.println(entry.getValue().getModOverrides());

				for (int i = 0; i < s.size(); i++) {
					if (!list.contains(s.get(i))) {
						list.add(s.get(i));
//						ExampleMod.LOGGER.println(s.get(i));
					}
				}
			}
		}

		for (Entry<Integer, EntityInfo> entry : this.entityIdToInfoMap.entrySet()) {
			if (!list.contains(entry.getValue().getModID())) {
				list.add(entry.getValue().getModID());
			}

			if (entry.getValue().getModOverrides() != null) {
				List<String> s = entry.getValue().getModOverrides();

				for (int i = 0; i < s.size(); i++) {
					if (!list.contains(s.get(i))) {
						list.add(s.get(i));
					}
				}
			}
		}

		ci.cancel();
	}

	@Inject(method = "loadFromByteBuffer", at = @At("HEAD"), cancellable = true)
	protected void loadFromByteBuffer(ByteBuffer bb, CallbackInfo ci) throws IOException {
//		
		int version = bb.getInt();
		ExampleMod.LOGGER.println("loadFromByteBuffer ID: " + bb);
		((DictionaryDataAccessor) this).setNextInfoId(bb.getInt());
		
		this.mextObjectNameId = bb.get();
		this.nextSpriteNameId = bb.getInt();
		List<String> modIDs = new ArrayList<>();
		int modIDsLen = bb.getInt();

		for (int i = 0; i < modIDsLen; i++) {
			modIDs.add(GameWindow.ReadString(bb));
		}

		List<String> modules = new ArrayList<>();
		int modulesLen = bb.getInt();

		for (int i = 0; i < modulesLen; i++) {
			modules.add(GameWindow.ReadString(bb));
		}

		int itemLen = bb.getInt();

		for (int i = 0; i < itemLen; i++) {
			ItemInfo info = new ItemInfo();

			DictionaryInfoAccessor eia = (DictionaryInfoAccessor) info;

			eia.invokeLoad(bb, version, modIDs, modules);
			this.itemIdToInfoMap.put(eia.getRegistryIdAccessor(), info);
			this.itemTypeToInfoMap.put(eia.getFullTypeAccessor(), info);
		}

		int entityLen = bb.getInt();

		for (int i = 0; i < entityLen; i++) {
			EntityInfo info = new EntityInfo();

			DictionaryInfoAccessor eia = (DictionaryInfoAccessor) info;

			eia.invokeLoad(bb, version, modIDs, modules);
			this.entityIdToInfoMap.put(eia.getRegistryIdAccessor(), info);
			this.entityTypeToInfoMap.put(eia.getFullTypeAccessor(), info);
		}

		int objLen = bb.getInt();

		for (int i = 0; i < objLen; i++) {
			byte id = bb.get();
			String name = GameWindow.ReadString(bb);
			this.objectIdToNameMap.put(id, name);
			this.objectNameToIdMap.put(name, id);
		}

		int sprLen = bb.getInt();

		for (int i = 0; i < sprLen; i++) {
			int id = bb.getInt();
			String name = GameWindow.ReadString(bb);
			this.spriteIdToNameMap.put(id, name);
			this.spriteNameToIdMap.put(name, id);
		}

		StringDictionaryAccessor.invokeLoadFromByteBuffer(bb, version);
		ScriptsDictionaryAccessor.invokeLoadFromByteBuffer(bb, version);

		ci.cancel();
	}

	@Inject(method = "parseInfoLoadList", at = @At("HEAD"), cancellable = true)
	protected <T extends DictionaryInfo<?>> void parseInfoLoadList(Map<String, T> infoLoadList, CallbackInfo ci)
			throws WorldDictionaryException {
//		ExampleMod.LOGGER.println("parseInfoLoadList");
		DictionaryDataAccessor thisAccessor = ((DictionaryDataAccessor) ((DictionaryData) (Object) this));

		for (Entry<String, T> entry : infoLoadList.entrySet()) {
			DictionaryInfo<?> info = entry.getValue();

			DictionaryInfo<?> stored;
			if (info instanceof ItemInfo) {
				stored = thisAccessor.getItemTypeToInfoMap().get(info.getFullType());
			} else {
				stored = thisAccessor.getEntityTypeToInfoMap().get(info.getFullType());
			}

			DictionaryInfoAccessor infoAccessor = ((DictionaryInfoAccessor) ((DictionaryInfo<?>) (Object) info));

			if (stored == null) {
				if (!info.isObsolete()) {

					if (thisAccessor.getNextInfoId() >= Integer.MAX_VALUE) {
						throw new WorldDictionaryException("Max item ID value reached for WorldDictionary! > "
								+ Integer.MAX_VALUE + " (Impressive!)");
					}

					int i = ((DictionaryDataAccessor) ((DictionaryData) (Object) this)).getNextInfoId() + 1;
					infoAccessor.setRegistryIdAccessor(i);
					((DictionaryDataAccessor) ((DictionaryData) (Object) this)).setNextInfoId(i);

					((DictionaryInfoAccessor) ((DictionaryInfo<?>) (Object) info)).setIsLoadedAccessor(true);
					if (info instanceof ItemInfo itemInfo) {
						thisAccessor.getItemTypeToInfoMap().put(infoAccessor.getFullTypeAccessor(), itemInfo);
						thisAccessor.getItemIdToInfoMap().put(infoAccessor.getRegistryIdAccessor(), itemInfo);
					} else {
						thisAccessor.getEntityTypeToInfoMap().put(infoAccessor.getFullTypeAccessor(),
								(EntityInfo) info);
						thisAccessor.getEntityIdToInfoMap().put(infoAccessor.getRegistryIdAccessor(),
								(EntityInfo) info);
					}

					WorldDictionaryLogger.log(new Log.RegisterItem(info.copy()));
				}
			} else {
				DictionaryInfoAccessor storedAccessor = ((DictionaryInfoAccessor) ((DictionaryInfo<?>) (Object) stored));

				if (storedAccessor.getRemovedAccessor() && !infoAccessor.getObsoleteAccessor()) {
					storedAccessor.setRemovedAccessor(false);
					WorldDictionaryLogger.log(new Log.ReinstateItem(stored.copy()));
				}

				if (!storedAccessor.getModIdAccessor().equals(infoAccessor.getModIdAccessor())) {
					String oldID = storedAccessor.getModIdAccessor();
					storedAccessor.setModIdAccessor(infoAccessor.getModIdAccessor());
					storedAccessor.setIsModdedAccessor(!infoAccessor.getModIdAccessor().equals("pz-vanilla"));
					WorldDictionaryLogger
							.log(new Log.ModIDChangedItem(stored.copy(), oldID, storedAccessor.getModIdAccessor()));
				}

				if (infoAccessor.getObsoleteAccessor()
						&& (!storedAccessor.getObsoleteAccessor() || !storedAccessor.getRemovedAccessor())) {
					storedAccessor.setObsoleteAccessor(true);
					storedAccessor.setRemovedAccessor(true);
					WorldDictionaryLogger.log(new Log.ObsoleteItem(stored.copy()));
				}

				storedAccessor.setIsLoadedAccessor(true);
			}
		}

		ci.cancel();
	}

	@Inject(method = "parseCurrentInfoSet(Ljava/util/Map;)V", at = @At("HEAD"), cancellable = true)
	protected <T extends DictionaryInfo<?>> void parseCurrentInfoSet(Map<String, T> infoLoadList, CallbackInfo ci)
			throws WorldDictionaryException {
//		ExampleMod.LOGGER.println("parseCurrentInfoSet");
		for (Entry<String, T> entry : infoLoadList.entrySet()) {
			DictionaryInfo<?> info = entry.getValue();
			DictionaryInfoAccessor infoAccessor = ((DictionaryInfoAccessor) ((DictionaryInfo<?>) (Object) info));
			boolean loggedRemoved = false;
			if (!infoAccessor.getIsLoadedAccessor()) {
				infoAccessor.setRemovedAccessor(true);
				WorldDictionaryLogger.log(new Log.RemovedItem(info.copy(), false));
				loggedRemoved = true;
			}

			boolean registered = false;
			if (info instanceof ItemInfo itemInfo) {
				ItemInfoAccessor itemInfoAccessor = ((ItemInfoAccessor) ((ItemInfo) (Object) itemInfo));
				if (itemInfoAccessor.getScriptItemAccessor() == null) {
					itemInfoAccessor.setScriptItemAccessor(
							ScriptManager.instance.getSpecificItem(infoAccessor.getFullTypeAccessor()));
					((DictionaryInfoAccessor) ((DictionaryInfo<?>) (Object) itemInfo))
							.setEntityScriptAccessor(itemInfoAccessor.getScriptItemAccessor());
				}

				if (itemInfoAccessor.getScriptItemAccessor() != null) {
					((GameEntityScriptAccessor) ((GameEntityScript) (Object) itemInfoAccessor.getScriptItemAccessor()))
							.invokeSetRegistry_id(infoAccessor.getRegistryIdAccessor());
					registered = true;
				}
			} else {
				EntityInfo entityInfo = (EntityInfo) info;
//				EntityInfoAccessor entityInfoAccessor = ((EntityInfoAccessor) ((EntityInfo) (Object) entityInfo));
				if (infoAccessor.getEntityScriptAccessor() == null) {
					infoAccessor.setEntityScriptAccessor(
							ScriptManager.instance.getSpecificEntity(infoAccessor.getFullTypeAccessor()));
				}

				if (infoAccessor.getEntityScriptAccessor() != null) {
					((GameEntityScriptAccessor) ((GameEntityScript) (Object) info.getGameEntityScript()))
							.invokeSetRegistry_id(infoAccessor.getRegistryIdAccessor());
					registered = true;
				}
			}

			if (!registered) {
				infoAccessor.setRemovedAccessor(true);
				if (!loggedRemoved) {
					WorldDictionaryLogger.log(new Log.RemovedItem(info.copy(), true));
				}
			}
		}

		ci.cancel();
	}

	@Inject(method = "saveToByteBuffer", at = @At("HEAD"), cancellable = true)
	protected void saveToByteBuffer(ByteBuffer bb, CallbackInfo ci) throws IOException {
//		ExampleMod.LOGGER.println("saveToByteBuffer");
//		DictionaryDataAccessor accessor = ((DictionaryDataAccessor) ((DictionaryData) (Object) this));

		bb.putInt(1);
		bb.putInt(((DictionaryDataAccessor) this).getNextInfoId());
		bb.put(this.mextObjectNameId);
		bb.putInt(this.nextSpriteNameId);
		List<String> modIDs = new ArrayList<>();
		this.getDictionaryMods(modIDs);
		bb.putInt(modIDs.size());

		for (String modid : modIDs) {
			GameWindow.WriteString(bb, modid);
		}

		List<String> modules = new ArrayList<>();
		this.getModuleList(modules);
		bb.putInt(modules.size());

		for (String module : modules) {
			GameWindow.WriteString(bb, module);
		}

		bb.putInt(this.itemIdToInfoMap.size());

		for (Entry<Integer, ItemInfo> entry : this.itemIdToInfoMap.entrySet()) {
			ItemInfo info = entry.getValue();
			((DictionaryInfoAccessor) info).invokeSave(bb, modIDs, modules);
		}

		bb.putInt(this.entityIdToInfoMap.size());

		for (Entry<Integer, EntityInfo> entry : this.entityIdToInfoMap.entrySet()) {
			EntityInfo info = entry.getValue();
			((DictionaryInfoAccessor) info).invokeSave(bb, modIDs, modules);
		}

		bb.putInt(this.objectIdToNameMap.size());

		for (Entry<Byte, String> entry : this.objectIdToNameMap.entrySet()) {
			bb.put(entry.getKey());
			GameWindow.WriteString(bb, entry.getValue());
		}

		bb.putInt(this.spriteIdToNameMap.size());

		for (Entry<Integer, String> entry : this.spriteIdToNameMap.entrySet()) {
			bb.putInt(entry.getKey());
			GameWindow.WriteString(bb, entry.getValue());
		}

		StringDictionaryAccessor.invokeSaveToByteBuffer(bb);
		ScriptsDictionaryAccessor.invokeSaveToByteBuffer(bb);

		ci.cancel();
	}
	
//	@Inject(method = "reset", at = @At("HEAD"), cancellable = true)
//	protected void reset(CallbackInfo ci) {
//		ExampleMod.LOGGER.println("Aw lawd we resettin");
//		((DictionaryDataAccessor)this).setNextInfoId(Short.MAX_VALUE);
//		this.nextSpriteNameId = 0;
//		this.mextObjectNameId = 0;
//		this.itemIdToInfoMap.clear();
//		this.itemTypeToInfoMap.clear();
//		this.entityIdToInfoMap.clear();
//		this.entityTypeToInfoMap.clear();
//		this.objectIdToNameMap.clear();
//		this.objectNameToIdMap.clear();
//		this.spriteIdToNameMap.clear();
//		this.spriteNameToIdMap.clear();
//		ci.cancel();
//	}

	@Shadow
	public abstract void getDictionaryMods(List<String> modIDs);

	@Shadow
	public abstract void getModuleList(List<String> modules);
}
