package com.lance5057.mixin;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.lance5057.ExampleMod;
import com.lance5057.mixin.accessors.GameEntityAccessor;
import com.lance5057.mixin.accessors.GameEntityScriptAccessor;
import com.lance5057.mixin.accessors.InventoryItemAccessor;
import com.lance5057.mixin.accessors.InventoryItemFactoryAccessor;
import com.lance5057.mixin.accessors.WorldDictionaryAccessor;

import se.krka.kahlua.vm.KahluaTable;
import zombie.GameWindow;
import zombie.characterTextures.BloodClothingType;
import zombie.characters.IsoGameCharacter;
import zombie.characters.IsoPlayer;
import zombie.characters.animals.AnimalTracks;
import zombie.core.Color;
import zombie.core.Core;
import zombie.core.Translator;
import zombie.core.logger.ExceptionLogger;
import zombie.core.skinnedmodel.model.WorldItemAtlas;
import zombie.core.skinnedmodel.visual.ItemVisual;
import zombie.core.textures.Texture;
import zombie.core.utils.Bits;
import zombie.debug.DebugLog;
import zombie.inventory.InventoryItem;
import zombie.inventory.ItemContainer;
import zombie.iso.IsoDirections;
import zombie.iso.IsoObject;
import zombie.iso.objects.IsoDeadBody;
import zombie.iso.objects.IsoWorldInventoryObject;
import zombie.scripting.entity.GameEntityScript;
import zombie.scripting.objects.AmmoType;
import zombie.scripting.objects.Item;
import zombie.scripting.objects.ItemType;
import zombie.util.io.BitHeader;
import zombie.util.io.BitHeaderWrite;
import zombie.world.WorldDictionary;

@Mixin(InventoryItem.class)
public abstract class InventoryItemMixin {

//	private static final ByteBuffer tempBuffer = ByteBuffer.allocate(20000);
//	@Shadow
//	@Final
	//// protected static final int DEFAULT_USES = 1;
//	@Shadow
//	private static final long SERVER_MAX_UPDATE_DELTA_MS = 6000L;
//	@Shadow
//	private static final EnumMap<IsoDirections, String> COMPASS_TOOLTIP = new EnumMap<>(Map.of(IsoDirections.N,
//			"Tooltip_compass_9", IsoDirections.NW, "Tooltip_compass_8", IsoDirections.W, "Tooltip_compass_7",
//			IsoDirections.SW, "Tooltip_compass_4", IsoDirections.S, "Tooltip_compass_1", IsoDirections.SE,
//			"Tooltip_compass_2", IsoDirections.E, "Tooltip_compass_3", IsoDirections.NE, "Tooltip_compass_6"));
//	@Shadow
//	protected IsoGameCharacter previousOwner;
	@Shadow
	protected Item scriptItem;
	@Shadow
	protected ItemType itemType;
	@Shadow
	protected ItemContainer container;
	@Shadow
	protected int containerX;
	@Shadow
	protected int containerY;
	@Shadow
	protected String name;
	@Shadow
	protected String replaceOnUse;
	@Shadow
	protected String replaceOnUseFullType;
	@Shadow
	protected int conditionMax = 10;
	@Shadow
	protected ItemContainer rightClickContainer;
	@Shadow
	protected Texture texture;
	@Shadow
	protected Texture texturerotten;
	@Shadow
	protected Texture textureCooked;
	@Shadow
	protected Texture textureBurnt;
	@Shadow
	protected String type;
	@Shadow
	protected String fullType;
	@Shadow
	protected int uses = 1;
	@Shadow
	protected float age;
	@Shadow
	protected float lastAged = -1.0F;
	@Shadow
	protected boolean isCookable;
	@Shadow
	protected float cookingTime;
	@Shadow
	protected float minutesToCook = 60.0F;
	@Shadow
	protected float minutesToBurn = 120.0F;
	@Shadow
	public boolean cooked;
	@Shadow
	protected boolean burnt;
	@Shadow
	protected int offAge = 1000000000;
	@Shadow
	protected int offAgeMax = 1000000000;
	@Shadow
	protected float weight = 1.0F;
	@Shadow
	protected float actualWeight = 1.0F;
	@Shadow
	protected String worldTexture;
	@Shadow
	protected String description;
	@Shadow
	protected int condition = 10;
	@Shadow
	protected String offString = Translator.getText("Tooltip_food_Rotten");
	@Shadow
	protected String freshString = Translator.getText("Tooltip_food_Fresh");
	@Shadow
	protected String staleString = Translator.getText("Tooltip_food_Stale");
	@Shadow
	protected String cookedString = Translator.getText("Tooltip_food_Cooked");
	@Shadow
	protected String toastedString = Translator.getText("Tooltip_food_Toasted");
	@Shadow
	protected String grilledString = Translator.getText("Tooltip_food_Grilled");
	@Shadow
	protected String unCookedString = Translator.getText("Tooltip_food_Uncooked");
	@Shadow
	protected String frozenString = Translator.getText("Tooltip_food_Frozen");
	@Shadow
	protected String burntString = Translator.getText("Tooltip_food_Burnt");
	@Shadow
	protected String emptyString = Translator.getText("ContextMenu_Empty");
	@Shadow
	protected String module;
	@Shadow
	protected float boredomChange;
	@Shadow
	protected float unhappyChange;
	@Shadow
	protected float stressChange;
	@Shadow
	protected int foodSicknessChange;
	@Shadow
	protected int inverseCoughProbability;
	@Shadow
	protected int inverseCoughProbabilitySmoker;
	@Shadow
	protected ArrayList<IsoObject> taken = new ArrayList<>();
	@Shadow
	private KahluaTable table;
	@Shadow
	public String replaceOnUseOn;
	@Shadow
	public Color col = Color.white;
	@Shadow
	public boolean canStack;
	@Shadow
	private boolean activated;
	@Shadow
	private boolean isTorchCone;
	@Shadow
	private int lightDistance;
	@Shadow
	private int count = 1;
	@Shadow
	public float fatigueChange;
	@Shadow
	public IsoWorldInventoryObject worldItem;
	@Shadow
	public IsoDeadBody deadBodyObject;
	@Shadow
	private String customMenuOption;
	@Shadow
	private String tooltip;
	@Shadow
	private String displayCategory;
	@Shadow
	private int haveBeenRepaired;
	@Shadow
	private boolean broken;
	@Shadow
	@Final
	private String originalName;
	@Shadow
	public int id;
	@Shadow
	public boolean requiresEquippedBothHands;
	@Shadow
	public ByteBuffer byteData;
	@Shadow
	public ArrayList<String> extraItems = new ArrayList<>();
	@Shadow
	private boolean customName;
	@Shadow
	private String breakSound;
	@Shadow
	protected boolean alcoholic;
	@Shadow
	private float alcoholPower;
	@Shadow
	private float bandagePower;
	@Shadow
	private float reduceInfectionPower;
	@Shadow
	private boolean customWeight;
	@Shadow
	private boolean customColor;
	@Shadow
	private int keyId = -1;
	@Shadow
	private boolean remoteController;
	@Shadow
	private boolean canBeRemote;
	@Shadow
	private int remoteControlId = -1;
	@Shadow
	private int remoteRange;
	@Shadow
	private float colorRed = 1.0F;
	@Shadow
	private float colorGreen = 1.0F;
	@Shadow
	private float colorBlue = 1.0F;
	@Shadow
	private String countDownSound;
	@Shadow
	private String explosionSound;
	@Shadow
	private IsoGameCharacter equipParent;
	@Shadow
	private String evolvedRecipeName;
	@Shadow
	private float metalValue;
	@Shadow
	private float itemHeat = 1.0F;
	@Shadow
	private float meltingTime;
	@Shadow
	private String worker;
	@Shadow
	private boolean isWet;
	@Shadow
	private float wetCooldown = -1.0F;
	@Shadow
	private String itemWhenDry;
	@Shadow
	private boolean favorite;
	@Shadow
	protected ArrayList<String> requireInHandOrInventory;
	@Shadow
	private String stashMap;
	@Shadow
	private boolean zombieInfected;
	@Shadow
	private float itemCapacity = -1.0F;
	@Shadow
	private int maxCapacity = -1;
	@Shadow
	private float brakeForce;
	@Shadow
	private float durability;
	@Shadow
	private int chanceToSpawnDamaged;
	@Shadow
	private float conditionLowerNormal;
	@Shadow
	private float conditionLowerOffroad;
	@Shadow
	private float wheelFriction;
	@Shadow
	private float suspensionDamping;
	@Shadow
	private float suspensionCompression;
	@Shadow
	private float engineLoudness;
	@Shadow
	protected ItemVisual visual;
	@Shadow
	protected String staticModel;
	@Shadow
	private ArrayList<String> iconsForTexture;
	@Shadow
	private ArrayList<BloodClothingType> bloodClothingType = new ArrayList<>();
	@Shadow
	private int stashChance = 80;
	@Shadow
	private AmmoType ammoType;
	@Shadow
	private int maxAmmo;
	@Shadow
	private int currentAmmoCount;
	@Shadow
	private ArrayList<String> gunType;
//	@Shadow
//	private final List<String> gunTypeDisplayName = new ArrayList<>();
	@Shadow
	private String attachmentType;
	@Shadow
	private ArrayList<String> attachmentsProvided;
	@Shadow
	private int attachedSlot = -1;
	@Shadow
	private String attachedSlotType;
	@Shadow
	private String attachmentReplacement;
	@Shadow
	private String attachedToModel;
//	@Shadow
//	private final String alternateModelName = null;

	@Shadow
	public float worldScale = 1.0F;
	@Shadow
	public float worldXRotation;
	@Shadow
	public float worldYRotation;
	@Shadow
	public float worldZRotation = -1.0F;
	@Shadow
	public float worldAlpha = 1.0F;
	@Shadow
	private short recordedMediaIndex = -1;
	@Shadow
	private byte mediaType = -1;
	@Shadow
	private boolean isInitialised;
	@Shadow
	public WorldItemAtlas.ItemTexture atlasTexture;
	@Shadow
	protected Texture textureColorMask;
	@Shadow
	protected Texture textureFluidMask;
	@Shadow
	private AnimalTracks animalTracks;
	@Shadow
	private ArrayList<String> staticModelsByIndex;
	@Shadow
	private ArrayList<String> worldStaticModelsByIndex;
	@Shadow
	private boolean doingExtendedPlacement;
	@Shadow
	private int modelIndex = -1;
//	@Shadow
//	private final int maxTextLength = 256;
	@Shadow
	private IsoPlayer equippedAndActivatedPlayer;
	@Shadow
	private long equippedAndActivatedSound;
	@Shadow
	private boolean isCraftingConsumed;
	@Shadow
	public float jobDelta;
	@Shadow
	public String jobType;
	@Shadow
	public String mainCategory;
	@Shadow
	private boolean canBeActivated;
	@Shadow
	private float lightStrength;
	@Shadow
	public String closeKillMove;
	@Shadow
	private float useDelta = 0.03125F;
	@Shadow
	private long lastUpdateMs = -1L;
	@Shadow
	protected float timeMultiplier;
	@Shadow
	public int loadByteCount;
//	@Shadow
//	private static final float DEFAULT_MAINTENANCE_XP = 2.0F;
	@Shadow
	private boolean beingFilled;

//	@Inject(method = "setRegistry_id", at = @At("HEAD"), cancellable = true)
//	public void setRegistry_id(Item itemscript, CallbackInfo ci) {
//		if (itemscript.getFullName().equals(this.getFullType())) {
//			int id = ((GameEntityScriptAccessor) ((GameEntityScript) (Object) itemscript)).invokeGetRegistry_id();
//			((InventoryItemAccessor) this).setRegistryIdAccessor(id);
//			ExampleMod.LOGGER.println("InventoryItem:setRegistryIdAccessor ID: " + id);
//		} else if (Core.debug) {
//			WorldDictionary.DebugPrintItem(itemscript);
//			throw new RuntimeException("These types should always match");
//		}
//
//		ci.cancel();
//	}

	@Shadow
	protected abstract String getFullType();

	@Inject(method = "loadItem(Ljava/nio/ByteBuffer;IZLzombie/inventory/InventoryItem;)Lzombie/inventory/InventoryItem;", at = @At("HEAD"), cancellable = true)
	private static void loadItem(ByteBuffer input, int worldVersion, boolean doSaveTypeCheck, InventoryItem i,
			CallbackInfoReturnable<InventoryItem> ci) throws IOException {
		ExampleMod.LOGGER.println("InventoryItem:LoadItem");
		int dataLen = input.getInt();
		if (dataLen > 0 && dataLen <= input.remaining()) {
			int position = input.position();
			int registryID = input.getInt();
			byte saveType = input.get();
			InventoryItem item = i;
			if (item == null) {
				item = InventoryItemFactoryAccessor.CreateItemInvoker(registryID);
				ExampleMod.LOGGER.println("Created an Item - " + registryID);
			}

			if (item != null) {
				try {
					item.load(input, worldVersion);
				} catch (Exception ex) {
					ExceptionLogger.logException(ex);
					item = null;
				}
			}

			if (item != null) {
				item.loadByteCount = input.position() - position;
				if (dataLen != item.loadByteCount) {
					input.position(position + dataLen);
					DebugLog.log("InventoryItem.loadItem() data length not matching, resetting buffer position to '"
							+ (position + dataLen) + "'. itemtype: "
							+ WorldDictionaryAccessor.getItemTypeDebugStringInvoker(registryID));
					if (Core.debug) {
						throw new IOException("InventoryItem.loadItem() read more data than save() wrote ("
								+ WorldDictionaryAccessor.getItemTypeDebugStringInvoker(registryID) + ")");
					}
				}

				ci.setReturnValue(item);
				ci.cancel();
			} else {
				if (input.position() >= position + dataLen) {
					if (input.position() >= position + dataLen) {
						input.position(position + dataLen);
						DebugLog.log("InventoryItem.loadItem() item == null, resetting buffer position to '"
								+ (position + dataLen) + "'. itemtype: "
								+ WorldDictionaryAccessor.getItemTypeDebugStringInvoker(registryID));
					}
				} else {
					while (input.position() < position + dataLen) {
						input.get();
					}

					DebugLog.log("InventoryItem.loadItem() item == null, skipped bytes. itemtype: "
							+ WorldDictionaryAccessor.getItemTypeDebugStringInvoker(registryID));
				}
				ci.setReturnValue(null);
				ci.cancel();
			}
		} else {
			throw new IOException("InventoryItem.loadItem() invalid item data length: " + dataLen);
		}

		ci.cancel();
	}

	@Inject(method = "save", at = @At("HEAD"), cancellable = true)
	public void save(ByteBuffer output, boolean net, CallbackInfo ci) throws IOException {
		InventoryItemAccessor accessor = ((InventoryItemAccessor) ((InventoryItem) (Object) this));

		int rid = ((InventoryItemAccessor) this).getRegistryIdAccessor();
		ExampleMod.LOGGER.println("InventoryItem$save Saving: " + rid + "(" + Integer.toHexString(rid) + ") : "
				+ accessor.getNameAccessor());

		output.putInt(rid);
		output.put((byte) -1);
		output.putInt(this.id);
		BitHeaderWrite header = BitHeader.allocWrite(BitHeader.HeaderSize.Byte, output);
		if (this.getCurrentUses() != 1) {
			header.addFlags(1);
			output.putInt(this.getCurrentUses());
		}

		if (this.isCustomColor()) {
			header.addFlags(2);
		}

		if (this.condition != this.conditionMax) {
			header.addFlags(4);
			output.put((byte) this.getCondition());
		}

		if (this.visual != null) {
			header.addFlags(8);
			this.visual.save(output);
		}

		if (this.isCustomColor()
				&& (this.col.r != 1.0F || this.col.g != 1.0F || this.col.b != 1.0F || this.col.a != 1.0F)) {
			header.addFlags(16);
			output.put(Bits.packFloatUnitToByte(this.getColor().r));
			output.put(Bits.packFloatUnitToByte(this.getColor().g));
			output.put(Bits.packFloatUnitToByte(this.getColor().b));
			output.put(Bits.packFloatUnitToByte(this.getColor().a));
		}

		if (this.itemCapacity != -1.0F) {
			header.addFlags(32);
			output.putFloat(this.itemCapacity);
		}

		BitHeaderWrite bits = BitHeader.allocWrite(BitHeader.HeaderSize.Integer, output);
		if (this.table != null && !this.table.isEmpty()) {
			bits.addFlags(1);
			this.table.save(output);
		}

		if (this.isActivated()) {
			bits.addFlags(2);
		}

		if (this.haveBeenRepaired != 0) {
			bits.addFlags(4);
			output.putShort((short) this.getHaveBeenRepaired());
		}

		if (this.name != null && !this.name.equals(this.originalName)) {
			bits.addFlags(8);
			GameWindow.WriteString(output, this.name);
		}

		if (this.byteData != null) {
			bits.addFlags(16);
			this.byteData.rewind();
			output.putInt(this.byteData.limit());
			output.put(this.byteData);
			this.byteData.flip();
		}

		if (this.extraItems != null && !this.extraItems.isEmpty()) {
			bits.addFlags(32);
			output.putInt(this.extraItems.size());

			for (int i = 0; i < this.extraItems.size(); i++) {
				output.putInt(WorldDictionaryAccessor.getItemRegistryIDInvoker(this.extraItems.get(i)));
			}
		}

		if (this.isCustomName()) {
			bits.addFlags(64);
		}

		if (this.isCustomWeight()) {
			bits.addFlags(128);
			output.putFloat(this.isCustomWeight() ? this.getActualWeight() : -1.0F);
		}

		if (this.keyId != -1) {
			bits.addFlags(256);
			output.putInt(this.getKeyId());
		}

		if (this.remoteControlId != -1 || this.remoteRange != 0) {
			bits.addFlags(1024);
			output.putInt(this.getRemoteControlID());
			output.putInt(this.getRemoteRange());
		}

		if (this.colorRed != 1.0F || this.colorGreen != 1.0F || this.colorBlue != 1.0F) {
			bits.addFlags(2048);
			output.put(Bits.packFloatUnitToByte(this.colorRed));
			output.put(Bits.packFloatUnitToByte(this.colorGreen));
			output.put(Bits.packFloatUnitToByte(this.colorBlue));
		}

		if (this.worker != null) {
			bits.addFlags(4096);
			GameWindow.WriteString(output, this.getWorker());
		}

		if (this.wetCooldown != -1.0F) {
			bits.addFlags(8192);
			output.putFloat(this.wetCooldown);
		}

		if (this.isFavorite()) {
			bits.addFlags(16384);
		}

		if (this.stashMap != null) {
			bits.addFlags(32768);
			GameWindow.WriteString(output, this.stashMap);
		}

		if (this.isInfected()) {
			bits.addFlags(65536);
		}

		if (this.currentAmmoCount != 0) {
			bits.addFlags(131072);
			output.putInt(this.currentAmmoCount);
		}

		if (this.attachedSlot != -1) {
			bits.addFlags(262144);
			output.putInt(this.attachedSlot);
		}

		if (this.attachedSlotType != null) {
			bits.addFlags(524288);
			GameWindow.WriteString(output, this.attachedSlotType);
		}

		if (this.attachedToModel != null) {
			bits.addFlags(1048576);
			GameWindow.WriteString(output, this.attachedToModel);
		}

		if (this.maxCapacity != -1) {
			bits.addFlags(2097152);
			output.putInt(this.maxCapacity);
		}

		if (this.isRecordedMedia()) {
			bits.addFlags(4194304);
			output.putShort(this.recordedMediaIndex);
		}

		if (this.worldScale != 1.0F) {
			bits.addFlags(16777216);
			output.putFloat(this.worldScale);
		}

		if (this.isInitialised) {
			bits.addFlags(33554432);
		}

		if (((GameEntityAccessor) this).requiresEntitySaveInvoker()) {
			bits.addFlags(67108864);
			((GameEntityAccessor) this).saveEntityInvoker(output);
		}

		if (this.animalTracks != null) {
			bits.addFlags(134217728);
			this.animalTracks.save(output);
		}

		if (this.texture != null && this.texture.getName() != null
				&& this.texture != Texture.getSharedTexture("media/inventory/Question_On.png")
				&& this.scriptItem.getIcon() != null && !Objects.equals(this.scriptItem.getIcon(), "None")
				&& !Objects.equals(this.scriptItem.getIcon(), "default")) {
			String icon1 = this.texture.getName();
			int p = icon1.lastIndexOf(File.separator);
			if (p != -1) {
				icon1 = icon1.substring(p + 1).replace(".png", "");
			}

			String icon2 = "Item_" + this.scriptItem.getIcon();
			if (!Objects.equals(icon1, icon2)) {
				bits.addFlags(268435456);
				GameWindow.WriteString(output, this.texture.getName());
			}
		}

		if (this.modelIndex > -1) {
			bits.addFlags(536870912);
			output.putInt(this.modelIndex);
		}

		if (this.worldXRotation != 0.0F || this.worldYRotation != 0.0F || this.worldZRotation != -1.0F) {
			bits.addFlags(1073741824);
			output.putFloat(this.worldXRotation);
			output.putFloat(this.worldYRotation);
			output.putFloat(this.worldZRotation);
		}

		if (!bits.equals(0)) {
			header.addFlags(64);
			bits.write();
		} else {
			output.position(bits.getStartPosition());
		}

		header.write();
		header.release();
		bits.release();

		ci.cancel();
	}

	@Shadow
	protected abstract boolean isRecordedMedia();

	@Shadow
	public abstract boolean isInfected();

	@Shadow
	public abstract boolean isFavorite();

	@Shadow
	public abstract String getWorker();

	@Shadow
	public abstract int getRemoteRange();

	@Shadow
	public abstract int getRemoteControlID();

	@Shadow
	public abstract int getKeyId();

	@Shadow
	public abstract float getActualWeight();

	@Shadow
	public abstract boolean isCustomWeight();

	@Shadow
	public abstract boolean isCustomName();

	@Shadow
	public abstract int getHaveBeenRepaired();

	@Shadow
	public abstract boolean isActivated();

	@Shadow
	public abstract Color getColor();

	@Shadow
	public abstract int getCondition();

	@Shadow
	public abstract boolean isCustomColor();

	@Shadow
	public abstract int getCurrentUses();

}
