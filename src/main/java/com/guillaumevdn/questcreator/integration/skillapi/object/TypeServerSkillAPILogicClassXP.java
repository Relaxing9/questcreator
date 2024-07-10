package com.guillaumevdn.questcreator.integration.skillapi.object;

import java.math.BigDecimal;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.exception.CalculationError;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.skillapi.element.ElementSkillAPIClass;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.classes.RPGClass;
import com.sucy.skill.api.enums.ExpSource;
import com.sucy.skill.api.player.PlayerClass;

/**
 * @author GuillaumeVDN
 */
public class TypeServerSkillAPILogicClassXP extends QuestObjectTypeTimerAction {

	public TypeServerSkillAPILogicClassXP(String id) {
		super(id, CommonMats.EXPERIENCE_BOTTLE, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementSkillAPIClass(object, "class", Need.required(), TextEditorQC.descriptionIntegrationSkillAPIClass));
		object.addString("value_formula", Need.required(), TextEditorQC.descriptionObjectTypeGenericServerLogicValueFormula);
	}

	// ----- call
	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("class", "value_formula", replacer, (RPGClass rpgClass, String formula) -> {
			players.forEach(player -> {
				PlayerClass data = SkillAPI.getPlayerData(player).getClass(rpgClass.getName());
				double current = data.getExp();
				String parsedFormula = replacer.cloneReplacer().with("{value}", () -> new BigDecimal(current).toPlainString()).parse(formula);
				try {
					double newValue = NumberUtils.round(NumberUtils.calculateExpression(parsedFormula), 3);
					WorkerQC.inst().logSpam(fromQuest, null, null,
							() -> ">>>> parsed formula is '" + parsedFormula + "', current value is " + current + ", new value is " + newValue);
					if (newValue == 0d) {
						data.setExp(0d);
					} else {
						data.giveExp(newValue - current, ExpSource.QUEST);
					}
				} catch (CalculationError exception) {
					QuestCreator.inst().getMainLogger().error("Couldn't calculate expression '" + parsedFormula + "' in object " + getId());
				}
			});
		});
	}

}
