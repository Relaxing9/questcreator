package com.guillaumevdn.questcreator.lib.object.type.server.logic;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.exception.CalculationError;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.bungeecord.BungeeHandler;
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
public class TypeServerLogicVariable extends QuestObjectTypeTimerAction {

	public TypeServerLogicVariable(String id) {
		super(id, CommonMats.COMMAND_BLOCK, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.ASYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addString("variable", Need.required(), TextEditorQC.descriptionObjectTypeServerLogicVariableVariable);
		object.addString("value_formula", Need.required(), TextEditorQC.descriptionObjectTypeGenericServerLogicValueFormula);
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		object.directParseAndIfPresentDo("value_formula", "variable", call, (String formula, String variable) -> {
			logic(players, formula, variable, call.getQuest(), call);
		});
		progression.completeDefault();
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("value_formula", "variable", replacer, (String formula, String variable) -> {
			logic(players.stream().map(Player::getUniqueId).collect(Collectors.toList()), formula, variable, fromQuest, replacer);
		});
	}

	private void logic(List<UUID> players, String formula, String variable, AbstractQuest fromQuest, Replacer replacer) {
		players.forEach(player -> {
			UserQC.process(player, user -> {
				double current = user.getVariableAsDouble(variable);
				String parsedFormula = replacer.cloneReplacer().with("{value}", () -> new BigDecimal(current).toPlainString()).parse(formula);
				String setResult;
				try {
					setResult = NumberUtils.roundString(NumberUtils.calculateExpression(parsedFormula), 3);

					final String setResultF = setResult; // come on
					WorkerQC.inst().logSpam(fromQuest, null, null,
							() -> ">>>> parsed formula is '" + parsedFormula + "', current value is " + current + ", new value is " + setResultF);
				} catch (CalculationError exception) {
					setResult = parsedFormula;
					// QuestCreator.inst().getMainLogger().warning("Couldn't calculate expression '" + parsedFormula + "' in object " +
					// getId() + ", set value to plain string");
				}

				// set variable
				user.setVariable(variable, setResult);

				// bungee ; update instances that might be cached on another server
				final String setResultF = setResult;
				BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserVariable(player, variable, setResultF));
			});
		});
	}

}
