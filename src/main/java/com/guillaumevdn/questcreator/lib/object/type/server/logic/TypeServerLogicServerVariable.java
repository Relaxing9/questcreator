package com.guillaumevdn.questcreator.lib.object.type.server.logic;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.exception.CalculationError;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.BoardLocalQC;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypeServerLogicServerVariable extends QuestObjectTypeTimerAction {

	public TypeServerLogicServerVariable(String id) {
		super(id, CommonMats.COMMAND_BLOCK, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.ASYNC);
	}

	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addString("variable", Need.required(), TextEditorQC.descriptionObjectTypeServerLogicServerVariableVariable);
		object.addString("value_formula", Need.required(), TextEditorQC.descriptionObjectTypeGenericServerLogicValueFormula);
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		performInstantEffects(object, call.getQuest().getModel(), call.getQuest(), call, playersOnline);
		progression.completeDefault();
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		if (fromQuest != null) { // from a regular object or for instance when calling from a PERFORM_OBJECT in SERVER_ACTIONS
			object.directParseAndIfPresentDo("value_formula", "variable", replacer, (String formula, String variable) -> {
				double current = BoardLocalQC.inst().getServerVariableAsDouble(variable);
				String parsedFormula = replacer.cloneReplacer().with("{value}", () -> new BigDecimal(current).toPlainString()).parse(formula);
				try {
					String newValue = NumberUtils.roundString(NumberUtils.calculateExpression(parsedFormula), 3);
					WorkerQC.inst().logSpam(fromQuest, null, null,
							() -> ">>>> parsed formula is '" + parsedFormula + "', current value is " + current + ", new value is " + newValue);
					BoardLocalQC.inst().setServerVariable(variable, newValue);
				} catch (CalculationError exception) {
					BoardLocalQC.inst().setServerVariable(variable, parsedFormula);
					// QuestCreator.inst().getMainLogger().warning("Couldn't calculate expression '" + parsedFormula + "' in object " +
					// getId() + " - set value to plain string");
				}
			});
		} else {
			throw new UnsupportedOperationException("Can't use SERVER_LOGIC_SERVER_VARIABLE in this context");
		}
	}

}
