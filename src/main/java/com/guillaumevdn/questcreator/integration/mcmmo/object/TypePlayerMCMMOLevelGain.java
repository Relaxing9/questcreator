package com.guillaumevdn.questcreator.integration.mcmmo.object;

import org.bukkit.entity.Player;

import com.gmail.nossr50.datatypes.skills.SkillType;
import com.gmail.nossr50.events.experience.McMMOPlayerLevelUpEvent;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.mcmmo.element.ElementMCMMOSkill;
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
public class TypePlayerMCMMOLevelGain extends QuestObjectTypeEventGoalCustom<McMMOPlayerLevelUpEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(McMMOPlayerLevelUpEvent.class, "getPlayer");

	public TypePlayerMCMMOLevelGain(String id) {
		super(id, CommonMats.EXPERIENCE_BOTTLE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementMCMMOSkill(object, "skill", Need.optional(), TextEditorQC.descriptionIntegrationMCMMOSkill));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, McMMOPlayerLevelUpEvent event,
			Player eventPlayer) {
		SkillType skill = object.directParseOrNull("skill", call);
		if (skill != null && !skill.equals(event.getSkill())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected skill " + skill.getName() + " but found " + event.getSkill().getName());
			return false;
		}
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			McMMOPlayerLevelUpEvent event, Player eventPlayer) {
		progression.alterDefault((double) event.getLevelsGained());
	}

}
