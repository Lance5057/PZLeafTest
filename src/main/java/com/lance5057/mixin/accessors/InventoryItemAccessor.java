package com.lance5057.mixin.accessors;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import se.krka.kahlua.vm.KahluaTable;
import zombie.characters.animals.AnimalTracks;
import zombie.core.Color;
import zombie.core.skinnedmodel.visual.ItemVisual;
import zombie.core.textures.Texture;
import zombie.inventory.InventoryItem;
import zombie.scripting.objects.Item;

@Mixin(InventoryItem.class)
public interface InventoryItemAccessor {

//	IsoGameCharacter previousOwner;

	@Accessor("scriptItem")
	public Item getScriptItemAccessor();

//	ItemType itemType;
//	ItemContainer container;
//	int containerX;
//	int containerY;

	@Accessor("name")
	public String getNameAccessor();
//	String name;
//	String replaceOnUse;
//	String replaceOnUseFullType;

	@Accessor("conditionMax")
	public int getConditionMaxAccessor();
//	int conditionMax = 10;
//	ItemContainer rightClickContainer;

	@Accessor("texture")
	public Texture getTextureAccessor();
//	Texture texture;
//	Texture texturerotten;
//	Texture textureCooked;
//	Texture textureBurnt;
//	String type;
//	String fullType;
//	int uses = 1;
//	float age;
//	float lastAged = -1.0F;
//	boolean isCookable;
//	float cookingTime;
//	float minutesToCook = 60.0F;
//	float minutesToBurn = 120.0F;
//	boolean cooked;
//	boolean burnt;
//	int offAge = 1000000000;
//	int offAgeMax = 1000000000;
//	float weight = 1.0F;
//	float actualWeight = 1.0F;
//	String worldTexture;
//	String description;

	@Accessor("condition")
	public int getConditionAccessor();
//	int condition = 10;
//	String offString = Translator.getText("Tooltip_food_Rotten");
//	String freshString = Translator.getText("Tooltip_food_Fresh");
//	String staleString = Translator.getText("Tooltip_food_Stale");
//	String cookedString = Translator.getText("Tooltip_food_Cooked");
//	String toastedString = Translator.getText("Tooltip_food_Toasted");
//	String grilledString = Translator.getText("Tooltip_food_Grilled");
//	String unCookedString = Translator.getText("Tooltip_food_Uncooked");
//	String frozenString = Translator.getText("Tooltip_food_Frozen");
//	String burntString = Translator.getText("Tooltip_food_Burnt");
//	String emptyString = Translator.getText("ContextMenu_Empty");
//	String module;
//	float boredomChange;
//	float unhappyChange;
//	float stressChange;
//	int foodSicknessChange;
//	int inverseCoughProbability;
//	int inverseCoughProbabilitySmoker;
//	ArrayList<IsoObject> taken = new ArrayList<>();

	@Accessor("table")
	public KahluaTable getTableAccessor();
//	KahluaTable table;
//	String replaceOnUseOn;

	@Accessor("col")
	public Color getColAccessor();
//	Color col = Color.white;
//	boolean canStack;
//	boolean activated;
//	boolean isTorchCone;
//	int lightDistance;
//	int count = 1;
//	float fatigueChange;
//	IsoWorldInventoryObject worldItem;
//	IsoDeadBody deadBodyObject;
//	String customMenuOption;
//	String tooltip;
//	String displayCategory;

	@Accessor("haveBeenRepaired")
	public int getHaveBeenRepairedAccessor();
//	int haveBeenRepaired;
//	boolean broken;

	@Accessor("originalName")
	public String getOriginalNameAccessor();

	@Accessor("id")
	public int getIdAccessor();

//	boolean requiresEquippedBothHands;

	@Accessor("byteData")
	public ByteBuffer getByteDataAccessor();

	@Accessor("extraItems")
	public ArrayList<String> getExtraItemsAccessor();

//	boolean customName;
//	String breakSound;
//	boolean alcoholic;
//	float alcoholPower;
//	float bandagePower;
//	float reduceInfectionPower;
//	boolean customWeight;
//	boolean customColor;

	@Accessor("keyId")
	public int getKeyIdAccessor();

//	boolean remoteController;
//	boolean canBeRemote;

	@Accessor("remoteControlId")
	public int getRemoteControlIdAccessor();

	@Accessor("remoteRange")
	public int getRemoteRangeAccessor();

	@Accessor("colorRed")
	public float getColorRedAccessor();

	@Accessor("colorGreen")
	public float getColorGreenAccessor();

	@Accessor("colorBlue")
	public float getColorBlueAccessor();

//	String countDownSound;
//	String explosionSound;
//	IsoGameCharacter equipParent;
//	String evolvedRecipeName;
//	float metalValue;
//	float itemHeat = 1.0F;
//	float meltingTime;

	@Accessor("worker")
	public String getWorkerAccessor();

//	boolean isWet;

	@Accessor("wetCooldown")
	public float getWetCooldownAccessor();

//	String itemWhenDry;
//	boolean favorite;
//	ArrayList<String> requireInHandOrInventory;

	@Accessor("stashMap")
	public String getStashMapAccessor();

//	boolean zombieInfected;

	@Accessor("itemCapacity")
	public float getItemCapacityAccessor();

	@Accessor("maxCapacity")
	public int getMaxCapacityAccessor();

//	float brakeForce;
//	float durability;
//	int chanceToSpawnDamaged;
//	float conditionLowerNormal;
//	float conditionLowerOffroad;
//	float wheelFriction;
//	float suspensionDamping;
//	float suspensionCompression;
//	float engineLoudness;

	@Accessor("visual")
	public ItemVisual getVisualAccessor();
//	ItemVisual visual;
//	String staticModel;
//	ArrayList<String> iconsForTexture;
//	ArrayList<BloodClothingType> bloodClothingType = new ArrayList<>();
//	int stashChance = 80;
//	AmmoType ammoType;
//	int maxAmmo;

	@Accessor("currentAmmoCount")
	public int getCurrentAmmoCountAccessor();

//	ArrayList<String> gunType;
//	final List<String> gunTypeDisplayName = new ArrayList<>();
//	String attachmentType;
//	ArrayList<String> attachmentsProvided;

	@Accessor("attachedSlot")
	public int getAttachedSlotAccessor();

	@Accessor("attachedSlotType")
	public String getAttachedSlotTypeAccessor();

//	String attachmentReplacement;

	@Accessor("attachedToModel")
	public String getAttachedToModelAccessor();

//	final String alternateModelName = null;
	@Accessor("registryId")
	public int getRegistryIdAccessor();
	
//	@Accessor("registryId")
//	public void setRegistryIdAccessor(int id);

	@Accessor("worldScale")
	public float getWorldScaleAccessor();

	@Accessor("worldXRotation")
	public float getWorldXRotationAccessor();

	@Accessor("worldYRotation")
	public float getWorldYRotationAccessor();

	@Accessor("worldZRotation")
	public float getWorldZRotationAccessor();

//	float worldZRotation = -1.0F;
//	float worldAlpha = 1.0F;

	@Accessor("recordedMediaIndex")
	public short getRecordedMediaIndexAccessor();

//	byte mediaType = -1;

	@Accessor("isInitialised")
	public boolean getIsInitialisedAccessor();

//	WorldItemAtlas.ItemTexture atlasTexture;
//	Texture textureColorMask;
//	Texture textureFluidMask;

	@Accessor("animalTracks")
	public AnimalTracks getAnimalTracksAccessor();

//	ArrayList<String> staticModelsByIndex;
//	ArrayList<String> worldStaticModelsByIndex;
//	boolean doingExtendedPlacement;

	@Accessor("modelIndex")
	public int getModelIndexAccessor();

//	final int maxTextLength = 256;
//	IsoPlayer equippedAndActivatedPlayer;
//	long equippedAndActivatedSound;
//	boolean isCraftingConsumed;
//	float jobDelta;
//	String jobType;
//	String mainCategory;
//	boolean canBeActivated;
//	float lightStrength;
//	String closeKillMove;
//	float useDelta = 0.03125F;
//	long lastUpdateMs = -1L;
//	float timeMultiplier;
//	int loadByteCount;
//	boolean beingFilled;

	@Invoker("getCurrentUses")
	public int getCurrentUsesInvoker();

	@Invoker("getCondition")
	public int getConditionInvoker();

	@Invoker("isCustomColor")
	public boolean isCustomColorInvoker();

	@Invoker("getColor")
	public Color getColorInvoker();

	@Invoker("isActivated")
	public boolean isActivatedInvoker();

	@Invoker("getHaveBeenRepaired")
	public int getHaveBeenRepairedInvoker();

	@Invoker("isCustomName")
	public boolean isCustomNameInvoker();

	@Invoker("isCustomWeight")
	public boolean isCustomWeightInvoker();

	@Invoker("getActualWeight")
	public float getActualWeightInvoker();

	@Invoker("getRemoteControlID")
	public int getRemoteControlIDInvoker();

	@Invoker("getRemoteRange")
	public int getRemoteRangeInvoker();

	@Invoker("getWorker")
	public String getWorkerInvoker();

	@Invoker("isFavorite")
	public boolean isFavoriteInvoker();

	@Invoker("isInfected")
	public boolean isInfectedInvoker();

	@Invoker("isRecordedMedia")
	public boolean isRecordedMediaInvoker();

	@Invoker("load")
	public void getloadInvoker(ByteBuffer input, int worldVersion);

}
