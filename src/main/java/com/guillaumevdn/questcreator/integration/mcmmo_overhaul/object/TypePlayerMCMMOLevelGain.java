package com.guillaumevdn.questcreator.integration.mcmmo_overhaul.object;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDirectEnum;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.mcmmo_overhaul.IntegrationInstanceMCMMOOverhaul;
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
public class TypePlayerMCMMOLevelGain extends QuestObjectTypeEventGoalCustom {

	private static final Class classEvent = ObjectUtils.safeClass("com.gmail.nossr50.events.experience.McMMOPlayerLevelUpEvent");
	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(classEvent, "getPlayer");

	public TypePlayerMCMMOLevelGain(String id) {
		super(id, CommonMats.EXPERIENCE_BOTTLE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementDirectEnum(IntegrationInstanceMCMMOOverhaul.skillClass, object, "skill", Need.optional(),
				TextEditorQC.descriptionIntegrationMCMMOSkill));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, Event event, Player eventPlayer) {
		try {
			Object skill = object.directParseOrNull("skill", call);
			Object eventSkill = ReflectionObject.of(event).invokeMethod("getSkill").justGet();
			if (skill != null && !skill.equals(eventSkill)) {
				WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> expected skill " + skill + " but found " + eventSkill);
				return false;
			}
			return true;
		} catch (Throwable exception) {
			QuestCreator.inst().getMainLogger().error("Couldn't process mcMMO overhaul event", exception);
			return false;
		}
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			Event event, Player eventPlayer) {
		try {
			progression.alterDefault(((Integer) ReflectionObject.of(event).invokeMethod("getLevelsGained").get()).doubleValue());
		} catch (Throwable exception) {
			QuestCreator.inst().getMainLogger().error("Couldn't process mcMMO overhaul event", exception);
		}
	}

}
