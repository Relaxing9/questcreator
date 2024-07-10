package com.guillaumevdn.questcreator.integration.mmocore.object;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.mmocore.element.ElementMMOCoreClass;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

import net.Indyuce.mmocore.api.player.PlayerData;
import net.Indyuce.mmocore.api.player.profess.PlayerClass;
import net.Indyuce.mmocore.api.player.profess.SavedClassInformation;

/**
 * @author GuillaumeVDN
 */
public class TypeServerMMOCoreClassChange extends QuestObjectTypeTimerAction {

	public TypeServerMMOCoreClassChange(String id) {
		super(id, CommonMats.EXPERIENCE_BOTTLE, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementMMOCoreClass(object, "class", Need.required(), TextEditorQC.descriptionIntegrationMMOCoreClass));
	}

	// ----- call
	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("class", replacer, (PlayerClass playerClass) -> {
			players.forEach(player -> {
				PlayerData data = PlayerData.get(player);
				SavedClassInformation classInfo = data.getClassInfo(playerClass);
				if (classInfo == null)
					classInfo = new SavedClassInformation(1, 0, 0, 0, 0);
				classInfo.load(playerClass, data);
				while (data.hasSkillBound(0)) { // clear skill binds since loading of class info does not do that for some reason (thx zemoz)
					data.unbindSkill(0);
				}
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> set player class to " + playerClass.getId());
			});
		});
	}

}
