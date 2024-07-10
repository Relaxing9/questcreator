package com.guillaumevdn.questcreator.integration.skillapi.object;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.skillapi.element.ElementSkillAPIClass;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.sucy.skill.api.classes.RPGClass;
import com.sucy.skill.api.event.PlayerExperienceGainEvent;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerSkillAPIClassGainXP extends QuestObjectTypeEventGoalCustom<PlayerExperienceGainEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(PlayerExperienceGainEvent.class, "getPlayerData", "getPlayer");

	public TypePlayerSkillAPIClassGainXP(String id) {
		super(id, CommonMats.STICK, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementSkillAPIClass(object, "class", Need.optional(), TextEditorQC.descriptionIntegrationSkillAPIClass));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerExperienceGainEvent event,
			Player eventPlayer) {
		RPGClass rpgClass = object.directParseOrNull("class", call);
		if (rpgClass != null && !rpgClass.getName().equals(event.getPlayerClass().getData().getName())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected class " + rpgClass.getName() + " but found " + event.getPlayerClass().getData().getName());
			return false;
		}
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerExperienceGainEvent event, Player eventPlayer) {
		progression.alterDefault(event.getExp());
	}

}
