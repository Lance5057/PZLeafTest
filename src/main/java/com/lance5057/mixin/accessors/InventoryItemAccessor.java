package com.lance5057.mixin.accessors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import zombie.core.Color;
import zombie.core.skinnedmodel.visual.ItemVisual;
import zombie.inventory.InventoryItem;

@Mixin(InventoryItem.class)
public interface InventoryItemAccessor {

//	IsoGameCharacter previousOwner;
//	Item scriptItem;
//	ItemType itemType;
//	ItemContainer container;
//	int containerX;
//	int containerY;
//	String name;
//	String replaceOnUse;
//	String replaceOnUseFullType;
	
	@Accessor("conditionMax")
	public int getConditionMaxAccessor();
//	int conditionMax = 10;
//	ItemContainer rightClickContainer;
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
//	int haveBeenRepaired;
//	boolean broken;
//	final String originalName;

	@Accessor("id")
	public int getIdAccessor();

//	int id;
//	boolean requiresEquippedBothHands;
//	ByteBuffer byteData;
//	ArrayList<String> extraItems = new ArrayList<>();
//	boolean customName;
//	String breakSound;
//	boolean alcoholic;
//	float alcoholPower;
//	float bandagePower;
//	float reduceInfectionPower;
//	boolean customWeight;
//	boolean customColor;
//	int keyId = -1;
//	boolean remoteController;
//	boolean canBeRemote;
//	int remoteControlId = -1;
//	int remoteRange;
//	float colorRed = 1.0F;
//	float colorGreen = 1.0F;
//	float colorBlue = 1.0F;
//	String countDownSound;
//	String explosionSound;
//	IsoGameCharacter equipParent;
//	String evolvedRecipeName;
//	float metalValue;
//	float itemHeat = 1.0F;
//	float meltingTime;
//	String worker;
//	boolean isWet;
//	float wetCooldown = -1.0F;
//	String itemWhenDry;
//	boolean favorite;
//	ArrayList<String> requireInHandOrInventory;
//	String stashMap;
//	boolean zombieInfected;
//	float itemCapacity = -1.0F;
//	int maxCapacity = -1;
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
//	int currentAmmoCount;
//	ArrayList<String> gunType;
//	final List<String> gunTypeDisplayName = new ArrayList<>();
//	String attachmentType;
//	ArrayList<String> attachmentsProvided;
//	int attachedSlot = -1;
//	String attachedSlotType;
//	String attachmentReplacement;
//	String attachedToModel;
//	final String alternateModelName = null;
	@Accessor("registryId")
	public int getRegistryIdAccessor();

//	float worldScale = 1.0F;
//	float worldXRotation;
//	float worldYRotation;
//	float worldZRotation = -1.0F;
//	float worldAlpha = 1.0F;
//	short recordedMediaIndex = -1;
//	byte mediaType = -1;
//	boolean isInitialised;
//	WorldItemAtlas.ItemTexture atlasTexture;
//	Texture textureColorMask;
//	Texture textureFluidMask;
//	AnimalTracks animalTracks;
//	ArrayList<String> staticModelsByIndex;
//	ArrayList<String> worldStaticModelsByIndex;
//	boolean doingExtendedPlacement;
//	int modelIndex = -1;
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

}
