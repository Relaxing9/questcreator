package com.guillaumevdn.questcreator.integration.mmocore.object;

import java.math.BigDecimal;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.exception.CalculationError;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.QuestCreator;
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
public class TypeServerMMOCoreLogicClassXP extends QuestObjectTypeTimerAction {

	public TypeServerMMOCoreLogicClassXP(String id) {
		super(id, CommonMats.EXPERIENCE_BOTTLE, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementMMOCoreClass(object, "class", Need.optional(), TextEditorQC.descriptionIntegrationMMOCoreClass));
		object.addString("value_formula", Need.required(), TextEditorQC.descriptionObjectTypeGenericServerLogicValueFormula);
	}

	// ----- call
	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("value_formula", replacer, (String formula) -> {
			PlayerClass playerClass = object.directParseOrNull("class", null);
			players.forEach(player -> {
				PlayerData data = PlayerData.get(player);
				SavedClassInformation classInfo = data.getClassInfo(playerClass != null ? playerClass : data.getProfess());
				if (classInfo == null)
					classInfo = new SavedClassInformation(1, 0, 0, 0, 0);
				double current = classInfo.getExperience();
				String parsedFormula = replacer.cloneReplacer().with("{value}", () -> new BigDecimal(current).toPlainString()).parse(formula);
				try {
					double newValue = NumberUtils.calculateExpression(parsedFormula);
					WorkerQC.inst().logSpam(fromQuest, null, null,
							() -> ">>>> parsed formula is '" + parsedFormula + "', current value is " + current + ", new value is " + newValue);
					try {
						ReflectionObject.of(classInfo).setField("experience", newValue); // directly modify level in current class info and reapply the same
																							// object because I have no idea how to do it otherwise
																							// :CringeHarold:
						data.applyClassInfo(playerClass != null ? playerClass : data.getProfess(), classInfo);
					} catch (Throwable exception) {
						QuestCreator.inst().getMainLogger().error("Couldn't set level to '" + newValue + "' in object " + getId(), exception);
					}
				} catch (CalculationError exception) {
					QuestCreator.inst().getMainLogger().error("Couldn't calculate expression '" + parsedFormula + "' in object " + getId());
				}
			});
		});
	}

}
