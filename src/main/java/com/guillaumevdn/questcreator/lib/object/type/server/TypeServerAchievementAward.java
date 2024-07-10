package com.guillaumevdn.questcreator.lib.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDirectEnum;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class TypeServerAchievementAward extends QuestObjectTypeTimerAction {

	private static final Class classAchievement = ObjectUtils.safeClass("org.bukkit.Achievement");

	public TypeServerAchievementAward(String id) {
		super(id, CommonMats.BOOK, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementDirectEnum(classAchievement, object, "achievement_type", Need.optional(),
				TextEditorQC.descriptionObjectTypeServerAchievementAwardAchievementType));
	}

	// ----- call
	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("achievement_type", replacer, achievementType -> {
			try {
				for (Player player : players) {
					ReflectionObject pl = ReflectionObject.of(player);
					if (!pl.invokeMethod("hasAchievement", achievementType).get(boolean.class)) {
						pl.invokeMethod("awardAchievement", achievementType);
					}
				}
			} catch (Throwable exception) {
				exception.printStackTrace();
			}
		});
	}

}
