package com.guillaumevdn.questcreator.lib.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDirectEnum;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerAchievementAward extends QuestObjectTypeEventGoalCustom {

	private static final Class classAchievement = ObjectUtils.safeClass("org.bukkit.Achievement");

	public TypePlayerAchievementAward(String id) {
		super(id, CommonMats.BOOK, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_ACHIEVEMENT_AWARDED);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementDirectEnum(classAchievement, object, "achievement_type", Need.optional(),
				TextEditorQC.descriptionObjectTypePlayerAchievementAwardAchievementType));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, Event event, Player eventPlayer) {
		Object achievementType = object.directParseOrNull("achievement_type", call);
		try {
			if (achievementType != null && achievementType.equals(ReflectionObject.of(event).invokeMethod("getAchievement").get())) {
				WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> expected achievement type " + achievementType + " but found "
						+ achievementType.equals(ReflectionObject.of(event).invokeMethod("getAchievement").get()));
				return false;
			}
			return true;
		} catch (Throwable exception) {
			exception.printStackTrace();
			return false;
		}
	}

}
