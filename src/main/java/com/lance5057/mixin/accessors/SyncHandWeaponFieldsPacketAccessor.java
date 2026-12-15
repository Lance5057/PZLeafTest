package com.lance5057.mixin.accessors;

import java.util.ArrayList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import se.krka.kahlua.vm.KahluaTable;
import zombie.inventory.types.WeaponPart;
import zombie.network.fields.ContainerID;
import zombie.network.fields.character.ConnectionPlayer;
import zombie.network.packets.SyncHandWeaponFieldsPacket;

@Mixin(SyncHandWeaponFieldsPacket.class)
public interface SyncHandWeaponFieldsPacketAccessor {
	@Mutable
	@Accessor("player")
	public ConnectionPlayer getPlayerAccessor();

	@Accessor("containerId")
	public ContainerID getContainerIdAccessor();

	@Accessor("itemId")
	public int getItemIdAccessor();

	@Accessor("currentAmmoCount")
	public int getCurrentAmmoCountAccessor();

	@Accessor("roundChambered")
	public boolean getRoundChamberedAccessor();

	@Accessor("containsClip")
	public boolean getContainsClipAccessor();

	@Accessor("spentRoundCount")
	public int getSpentRoundCountAccessor();

	@Accessor("spentRoundChambered")
	public boolean getSpentRoundChamberedAccessor();

	@Accessor("isJammed")
	public boolean getIsJammedAccessor();

	@Accessor("maxRange")
	public float getMaxRangeAccessor();

	@Accessor("minRangeRanged")
	public float getMinRangeRangedAccessor();

	@Accessor("clipSize")
	public int getClipSizeAccessor();

	@Accessor("reloadTime")
	public int getReloadTimeAccessor();

	@Accessor("recoilDelay")
	public int getRecoilDelayAccessor();

	@Accessor("aimingTime")
	public int getAimingTimeAccessor();

	@Accessor("hitChance")
	public int getHitChanceAccessor();

	@Accessor("minAngle")
	public float getMinAngleAccessor();

	@Accessor("minDamage")
	public float getMinDamageAccessor();

	@Accessor("maxDamage")
	public float getMaxDamageAccessor();

	@Accessor("attachments")
	public ArrayList<WeaponPart> getAttachmentsAccessor();

	@Accessor("moddata")
	public KahluaTable getModdataAccessor();

	@Accessor("itemId")
	public void setItemIdAccessor(int int1);

	@Accessor("currentAmmoCount")
	public void setCurrentAmmoCountAccessor(int int1);

	@Accessor("roundChambered")
	public void setRoundChamberedAccessor(boolean boolean1);

	@Accessor("containsClip")
	public void setContainsClipAccessor(boolean boolean1);

	@Accessor("spentRoundCount")
	public void setSpentRoundCountAccessor(int int1);

	@Accessor("spentRoundChambered")
	public void setSpentRoundChamberedAccessor(boolean boolean1);

	@Accessor("isJammed")
	public void setIsJammedAccessor(boolean boolean1);

	@Accessor("maxRange")
	public void setMaxRangeAccessor(float float1);

	@Accessor("minRangeRanged")
	public void setMinRangeRangedAccessor(float float1);

	@Accessor("clipSize")
	public void setClipSizeAccessor(int int1);

	@Accessor("reloadTime")
	public void setReloadTimeAccessor(int int1);

	@Accessor("recoilDelay")
	public void setRecoilDelayAccessor(int int1);

	@Accessor("aimingTime")
	public void setAimingTimeAccessor(int int1);

	@Accessor("hitChance")
	public void setHitChanceAccessor(int int1);

	@Accessor("minAngle")
	public void setMinAngleAccessor(float float1);

	@Accessor("minDamage")
	public void setMinDamageAccessor(float float1);

	@Accessor("maxDamage")
	public void setMaxDamageAccessor(float float1);

	@Accessor("moddata")
	public void setModdataAccessor(KahluaTable newTable);
}
