package com.guillaumevdn.questcreator.integration.skillapi.object;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.skillapi.element.ElementSkillAPISkill;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.sucy.skill.api.event.PlayerSkillUpgradeEvent;
import com.sucy.skill.api.skills.Skill;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerSkillAPISkillUpgrade extends QuestObjectTypeEventGoalCustom<PlayerSkillUpgradeEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(PlayerSkillUpgradeEvent.class, "getPlayerData", "getPlayer");

	public TypePlayerSkillAPISkillUpgrade(String id) {
		super(id, CommonMats.STICK, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementSkillAPISkill(object, "skill", Need.optional(), TextEditorQC.descriptionIntegrationSkillAPISkill));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerSkillUpgradeEvent event,
			Player eventPlayer) {
		Skill skill = object.directParseOrNull("skill", call);
		if (skill != null && !skill.getName().equals(event.getUpgradedSkill().getData().getName())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected skill " + skill.getName() + " but found " + event.getUpgradedSkill().getData().getName());
			return false;
		}
		return true;
	}

}
