package com.guillaumevdn.questcreator.integration.magic.object;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.elmakers.mine.bukkit.api.entity.EntityData;
import com.elmakers.mine.bukkit.api.event.MagicMobDeathEvent;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.magic.element.ElementMagicMob;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerMagicMobKill extends QuestObjectTypeEventGoalCustom<MagicMobDeathEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(MagicMobDeathEvent.class, "getPlayer");

	public TypePlayerMagicMobKill(String id) {
		super(id, CommonMats.DIAMOND_SWORD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementMagicMob(object, "mob", Need.optional(), TextEditorQC.descriptionIntegrationMagicMob));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, MagicMobDeathEvent event,
			Player eventPlayer) {
		EntityData mob = object.directParseOrNull("mob", call);
		if (mob != null && !mob.getKey().equals(event.getEntityData().getKey())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected mob " + mob.getKey() + " but found " + event.getEntityData().getKey());
			return false;
		}
		return true;
	}

	// ----- match
	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, MagicMobDeathEvent event, Player eventPlayer) {
		return event.getDeathEvent().getEntity().getLocation();
	}

}
