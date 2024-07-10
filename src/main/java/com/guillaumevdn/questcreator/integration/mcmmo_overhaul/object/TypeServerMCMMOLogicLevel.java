package com.guillaumevdn.questcreator.integration.mcmmo_overhaul.object;

import java.math.BigDecimal;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDirectEnum;
import com.guillaumevdn.gcore.lib.exception.CalculationError;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.reflection.Reflection;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.mcmmo_overhaul.IntegrationInstanceMCMMOOverhaul;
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
public class TypeServerMCMMOLogicLevel extends QuestObjectTypeTimerAction {

	public TypeServerMCMMOLogicLevel(String id) {
		super(id, CommonMats.EXPERIENCE_BOTTLE, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementDirectEnum(IntegrationInstanceMCMMOOverhaul.skillClass, object, "skill", Need.optional(),
				TextEditorQC.descriptionIntegrationMCMMOSkill));
		object.addString("value_formula", Need.required(), TextEditorQC.descriptionObjectTypeGenericServerLogicValueFormula);
	}

	// ----- call
	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("skill", replacer, (Object skill) -> {
			object.directParseAndIfPresentDo("value_formula", replacer, (String formula) -> {
				players.forEach(player -> {
					try {
						String skillName = ReflectionObject.of(skill).invokeMethod("name").get(); // needed in the API methods :CringeHarold:
						int current = Reflection.invokeMethod("com.gmail.nossr50.api.ExperienceAPI", "getLevel", null, player, skillName).get();
						String parsedFormula = replacer.cloneReplacer().with("{value}", () -> new BigDecimal(current).toPlainString()).parse(formula);
						try {
							double newValue = NumberUtils.round(NumberUtils.calculateExpression(parsedFormula), 3);
							Reflection.invokeMethod("com.gmail.nossr50.api.ExperienceAPI", "setLevel", null, player, skillName, (int) newValue);
							WorkerQC.inst().logSpam(fromQuest, null, null,
									() -> ">>>> parsed formula is '" + parsedFormula + "', current value is " + current + ", new value is " + newValue);
						} catch (CalculationError exception) {
							QuestCreator.inst().getMainLogger().error("Couldn't calculate expression '" + parsedFormula + "' in object " + getId());
						}
					} catch (Throwable exception) {
						QuestCreator.inst().getMainLogger().error("Couldn't affect mcMMO overhaul", exception);
					}
				});
			});
		});
	}

}
