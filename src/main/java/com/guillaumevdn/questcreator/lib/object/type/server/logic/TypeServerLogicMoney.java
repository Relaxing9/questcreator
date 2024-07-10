package com.guillaumevdn.questcreator.lib.object.type.server.logic;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.economy.Currency;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.exception.CalculationError;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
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
public class TypeServerLogicMoney extends QuestObjectTypeTimerAction {

	public TypeServerLogicMoney(String id) {
		super(id, CommonMats.COMMAND_BLOCK, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addCurrency("currency", Need.optional(Currency.VAULT), TextEditorQC.descriptionObjectTypeServerLogicMoneyCurrency);
		object.addString("value_formula", Need.required(), TextEditorQC.descriptionObjectTypeGenericServerLogicValueFormula);
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		object.directParseAndIfPresentDo("value_formula", "currency", call, (String formula, Currency currency) -> {
			logic(players.stream().map(uuid -> Bukkit.getOfflinePlayer(uuid)).collect(Collectors.toList()), formula, currency, call.getQuest(), call);
		});
		progression.completeDefault();
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("value_formula", "currency", replacer, (String formula, Currency currency) -> {
			logic(players, formula, currency, fromQuest, replacer);
		});
	}

	private void logic(List<? extends OfflinePlayer> players, String formula, Currency currency, AbstractQuest fromQuest, Replacer replacer) {
		players.forEach(player -> {
			double current = currency.get(player);
			String parsedFormula = replacer.cloneReplacer().with("{value}", () -> new BigDecimal(current).toPlainString()).parse(formula);
			try {
				double newValue = NumberUtils.round(NumberUtils.calculateExpression(parsedFormula), 3);
				WorkerQC.inst().logSpam(fromQuest, null, null,
						() -> ">>>> parsed formula is '" + parsedFormula + "', current value is " + current + ", new value is " + newValue);
				currency.set(player, newValue);
			} catch (CalculationError exception) {
				QuestCreator.inst().getMainLogger().error("Couldn't calculate expression '" + parsedFormula + "' in object " + getId());
			}
		});
	}

}
