package com.guillaumevdn.questcreator.integration.mmocore.object;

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
import com.guillaumevdn.questcreator.integration.mmocore.element.ElementMMOCoreProfession;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

import net.Indyuce.mmocore.api.player.PlayerData;
import net.Indyuce.mmocore.experience.EXPSource;
import net.Indyuce.mmocore.experience.Profession;

/**
 * @author GuillaumeVDN
 */
public class TypeServerMMOCoreLogicProfessionXP extends QuestObjectTypeTimerAction {

	public TypeServerMMOCoreLogicProfessionXP(String id) {
		super(id, CommonMats.EXPERIENCE_BOTTLE, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementMMOCoreProfession(object, "profession", Need.required(), TextEditorQC.descriptionIntegrationMMOCoreProfession));
		object.addString("value_formula", Need.required(), TextEditorQC.descriptionObjectTypeGenericServerLogicValueFormula);
	}

	// ----- call
	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("profession", "value_formula", replacer, (Profession profession, String formula) -> {
			players.forEach(player -> {
				PlayerData data = PlayerData.get(player);
				double current = data.getCollectionSkills().getExperience(profession);
				String parsedFormula = replacer.cloneReplacer().with("{value}", () -> new BigDecimal(current).toPlainString()).parse(formula);
				try {
					double newValue = NumberUtils.calculateExpression(parsedFormula);
					WorkerQC.inst().logSpam(fromQuest, null, null,
							() -> ">>>> parsed formula is '" + parsedFormula + "', current value is " + current + ", new value is " + newValue);
					if (newValue != current) {
						double delta = newValue - current;
						if (delta < 0) {
							if (-delta > current) {
								delta = -current; // avoid negative values
							}
						}
						final double deltaF = delta;
						WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> delta is is '" + deltaF + "'");
						data.getCollectionSkills().giveExperience(profession, delta, EXPSource.QUEST);
					}
				} catch (CalculationError exception) {
					QuestCreator.inst().getMainLogger().error("Couldn't calculate expression '" + parsedFormula + "' in object " + getId());
				}
			});
		});
	}

}
