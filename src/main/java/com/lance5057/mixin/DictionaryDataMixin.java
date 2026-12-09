package com.lance5057.mixin;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.lance5057.ExampleMod;
import com.lance5057.mixin.accessors.DictionaryDataAccessor;
import com.lance5057.mixin.accessors.DictionaryInfoAccessor;
import com.lance5057.mixin.accessors.GameEntityScriptAccessor;
import com.lance5057.mixin.accessors.ItemInfoAccessor;
import com.lance5057.mixin.accessors.ScriptsDictionaryAccessor;
import com.lance5057.mixin.accessors.StringDictionaryAccessor;

import zombie.GameWindow;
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
public class DictionaryDataMixin {

//	@Inject(method = "getItemInfoFromID", at = @At("RETURN"), cancellable = true)
//	protected void getItemInfoFromID(int registeryID, CallbackInfoReturnable<ItemInfo> cir) {
//		ExampleMod.LOGGER.println("DictionaryData$getItemInfoFromID - " + registeryID);
	////		cir.setReturnValue(null);
//	}
//
//	@Inject(method = "getItemInfoFromType", at = @At("RETURN"))
//	protected void getItemInfoFromType(String fulltype, CallbackInfoReturnable<ItemInfo> cir) {
//		ExampleMod.LOGGER.println("DictionaryData$getItemInfoFromType - " + fulltype);
//		System.out.println("getItemInfoFromType - " + fulltype);
	////		cir.setReturnValue(null);
//	}

	@Inject(method = "getDictionaryMods", at = @At("HEAD"), cancellable = true)
	protected final void getDictionaryMods(List<String> list, CallbackInfo ci) {
		ExampleMod.LOGGER.println("DictionaryData$getDictionaryMods!");
		list.clear();

		for (Entry<Integer, ItemInfo> entry : ((DictionaryDataAccessor) ((DictionaryData) (Object) this))
				.getItemIdToInfoMap().entrySet()) {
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

		for (Entry<Integer, EntityInfo> entry : ((DictionaryDataAccessor) ((DictionaryData) (Object) this))
				.getEntityIdToInfoMap().entrySet()) {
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
		ExampleMod.LOGGER.println("loadFromByteBuffer!");
		int version = bb.getInt();
		((DictionaryDataAccessor) ((DictionaryData) (Object) this)).setNextInfoId(bb.getInt());
		((DictionaryDataAccessor) ((DictionaryData) (Object) this)).setMextObjectNameId(bb.get());
		((DictionaryDataAccessor) ((DictionaryData) (Object) this)).setNextSpriteNameId(bb.getInt());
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
			((DictionaryInfoAccessor) info).invokeLoad(bb, version, modIDs, modules);
			((DictionaryDataAccessor) ((DictionaryData) (Object) this)).getItemIdToInfoMap()
					.put((int) info.getRegistryID(), info);
			((DictionaryDataAccessor) ((DictionaryData) (Object) this)).getItemTypeToInfoMap().put(info.getFullType(),
					info);
		}

		int entityLen = bb.getInt();

		for (int i = 0; i < entityLen; i++) {
			EntityInfo info = new EntityInfo();
			((DictionaryInfoAccessor) info).invokeLoad(bb, version, modIDs, modules);
			((DictionaryDataAccessor) ((DictionaryData) (Object) this)).getEntityIdToInfoMap()
					.put((int) info.getRegistryID(), info);
			((DictionaryDataAccessor) ((DictionaryData) (Object) this)).getEntityTypeToInfoMap().put(info.getFullType(),
					info);
		}

		int objLen = bb.getInt();

		for (int i = 0; i < objLen; i++) {
			byte id = bb.get();
			String name = GameWindow.ReadString(bb);
			((DictionaryDataAccessor) ((DictionaryData) (Object) this)).getObjectIdToNameMap().put(id, name);
			((DictionaryDataAccessor) ((DictionaryData) (Object) this)).getObjectNameToIdMap().put(name, id);
		}

		int sprLen = bb.getInt();

		for (int i = 0; i < sprLen; i++) {
			int id = bb.getInt();
			String name = GameWindow.ReadString(bb);
			((DictionaryDataAccessor) ((DictionaryData) (Object) this)).getSpriteIdToNameMap().put(id, name);
			((DictionaryDataAccessor) ((DictionaryData) (Object) this)).getSpriteNameToIdMap().put(name, id);
		}

		StringDictionaryAccessor.invokeLoadFromByteBuffer(bb, version);
		ScriptsDictionaryAccessor.invokeLoadFromByteBuffer(bb, version);

		ci.cancel();
	}

	@Inject(method = "parseInfoLoadList", at = @At("HEAD"), cancellable = true)
	protected <T extends DictionaryInfo<?>> void parseInfoLoadList(Map<String, T> infoLoadList, CallbackInfo ci)
			throws WorldDictionaryException {
		ExampleMod.LOGGER.println("parseInfoLoadList");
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
		ExampleMod.LOGGER.println("parseCurrentInfoSet");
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
		ExampleMod.LOGGER.println("saveToByteBuffer");
		DictionaryDataAccessor accessor = ((DictionaryDataAccessor) ((DictionaryData) (Object) this));

		bb.putInt(1);
		bb.putInt(accessor.getNextInfoId());
		bb.put(accessor.getMextObjectNameId());
		bb.putInt(accessor.getNextSpriteNameId());
		List<String> modIDs = new ArrayList<>();
		accessor.invokeGetDictionaryMods(modIDs);
		bb.putInt(modIDs.size());

		for (String modid : modIDs) {
			GameWindow.WriteString(bb, modid);
		}

		List<String> modules = new ArrayList<>();
		accessor.invokeGetModuleList(modules);
		bb.putInt(modules.size());

		for (String module : modules) {
			GameWindow.WriteString(bb, module);
		}

		bb.putInt(accessor.getItemIdToInfoMap().size());

		for (Entry<Integer, ItemInfo> entry : accessor.getItemIdToInfoMap().entrySet()) {
			ItemInfo info = entry.getValue();
			((DictionaryInfoAccessor) ((DictionaryInfo<?>) (Object) info)).invokeSave(bb, modIDs, modules);
		}

		bb.putInt(accessor.getEntityIdToInfoMap().size());

		for (Entry<Integer, EntityInfo> entry : accessor.getEntityIdToInfoMap().entrySet()) {
			EntityInfo info = entry.getValue();
			((DictionaryInfoAccessor) ((DictionaryInfo<?>) (Object) info)).invokeSave(bb, modIDs, modules);
		}

		bb.putInt(accessor.getObjectIdToNameMap().size());

		for (Entry<Byte, String> entry : accessor.getObjectIdToNameMap().entrySet()) {
			bb.put(entry.getKey());
			GameWindow.WriteString(bb, entry.getValue());
		}

		bb.putInt(accessor.getSpriteIdToNameMap().size());

		for (Entry<Integer, String> entry : accessor.getSpriteIdToNameMap().entrySet()) {
			bb.putInt(entry.getKey());
			GameWindow.WriteString(bb, entry.getValue());
		}

		StringDictionaryAccessor.invokeSaveToByteBuffer(bb);
		ScriptsDictionaryAccessor.invokeSaveToByteBuffer(bb);

		ci.cancel();
	}

}
