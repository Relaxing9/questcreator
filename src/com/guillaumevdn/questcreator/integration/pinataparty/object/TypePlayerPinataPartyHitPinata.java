package com.guillaumevdn.questcreator.integration.pinataparty.object;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;

import me.hexedhero.pp.api.PinataHitEvent;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerPinataPartyHitPinata extends QuestObjectTypeEventGoalCustom<PinataHitEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(PinataHitEvent.class, "getPlayer");

	public TypePlayerPinataPartyHitPinata(String id) {
		super(id, CommonMats.PLAYER_HEAD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

}
