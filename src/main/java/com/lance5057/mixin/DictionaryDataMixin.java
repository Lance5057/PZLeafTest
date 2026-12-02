package com.lance5057.mixin;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.lance5057.ExampleMod;
import com.lance5057.mixin.accessors.DictionaryDataAccessor;
import com.lance5057.mixin.accessors.DictionaryInfoAccessor;
import com.lance5057.mixin.accessors.ScriptsDictionaryAccessor;
import com.lance5057.mixin.accessors.StringDictionaryAccessor;

import zombie.GameWindow;
import zombie.world.DictionaryData;
import zombie.world.EntityInfo;
import zombie.world.ItemInfo;

@Mixin(DictionaryData.class)
public class DictionaryDataMixin {

	@Inject(method = "getItemInfoFromID", at = @At("RETURN"), cancellable = true)
	protected void getItemInfoFromID(int registeryID, CallbackInfoReturnable<ItemInfo> cir) {
		ExampleMod.LOGGER.println("DictionaryData$getItemInfoFromID - " + registeryID);
		cir.setReturnValue(null);
	}

	@Inject(method = "getItemInfoFromType", at = @At("RETURN"))
	protected void getItemInfoFromType(String fulltype, CallbackInfoReturnable<ItemInfo> cir) {
		ExampleMod.LOGGER.println("DictionaryData$getItemInfoFromType - " + fulltype);
		System.out.println("getItemInfoFromType - " + fulltype);
		cir.setReturnValue(null);
	}

	@Inject(method = "getDictionaryMods", at = @At("HEAD"), cancellable = true)
	protected final void getDictionaryMods(List<String> list, CallbackInfo ci) {
		ExampleMod.LOGGER.println("DictionaryData$getDictionaryMods!");
		list.clear();

		for (Entry<Integer, ItemInfo> entry : ((DictionaryDataAccessor)((DictionaryData)(Object)this)).getItemIdToInfoMap().entrySet()) {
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

		for (Entry<Integer, EntityInfo> entry : ((DictionaryDataAccessor)((DictionaryData)(Object)this)).getEntityIdToInfoMap().entrySet()) {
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
		((DictionaryDataAccessor)((DictionaryData)(Object)this)).setNextInfoId(bb.getInt());
		((DictionaryDataAccessor)((DictionaryData)(Object)this)).setMextObjectNameId(bb.get());
		((DictionaryDataAccessor)((DictionaryData)(Object)this)).setNextSpriteNameId(bb.getInt());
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
			((DictionaryDataAccessor)((DictionaryData)(Object)this)).getItemIdToInfoMap().put((int)info.getRegistryID(), info);
			((DictionaryDataAccessor)((DictionaryData)(Object)this)).getItemTypeToInfoMap().put(info.getFullType(), info);
		}

		int entityLen = bb.getInt();

		for (int i = 0; i < entityLen; i++) {
			EntityInfo info = new EntityInfo();
			((DictionaryInfoAccessor) info).invokeLoad(bb, version, modIDs, modules);
			((DictionaryDataAccessor)((DictionaryData)(Object)this)).getEntityIdToInfoMap().put((int)info.getRegistryID(), info);
			((DictionaryDataAccessor)((DictionaryData)(Object)this)).getEntityTypeToInfoMap().put( info.getFullType(), info);
		}

		int objLen = bb.getInt();

		for (int i = 0; i < objLen; i++) {
			byte id = bb.get();
			String name = GameWindow.ReadString(bb);
			((DictionaryDataAccessor)((DictionaryData)(Object)this)).getObjectIdToNameMap().put(id, name);
			((DictionaryDataAccessor)((DictionaryData)(Object)this)).getObjectNameToIdMap().put(name, id);
		}

		int sprLen = bb.getInt();

		for (int i = 0; i < sprLen; i++) {
			int id = bb.getInt();
			String name = GameWindow.ReadString(bb);
			((DictionaryDataAccessor)((DictionaryData)(Object)this)).getSpriteIdToNameMap().put(id, name);
			((DictionaryDataAccessor)((DictionaryData)(Object)this)).getSpriteNameToIdMap().put(name, id);
		}

		StringDictionaryAccessor.invokeLoadFromByteBuffer(bb, version);
		ScriptsDictionaryAccessor.invokeLoadFromByteBuffer(bb, version);
//		StringDictionary.loadFromByteBuffer(bb, version);
//		ScriptsDictionary.loadFromByteBuffer(bb, version);
	}
}
