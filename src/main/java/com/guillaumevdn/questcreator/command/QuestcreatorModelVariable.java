package com.guillaumevdn.questcreator.command;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentPairEnumInfinite;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentString;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.object.Operation;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.bungeecord.BungeeHandler;
import com.guillaumevdn.questcreator.lib.command.ArgumentModel;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorModelVariable extends AbstractUserManipulationCommand {

	private ArgumentModel argumentModel = addArgument(new ArgumentModel(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageModel));
	private ArgumentString argumentVariable = addArgumentString(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsageVariable);
	private ArgumentPairEnumInfinite<Operation> argumentOperation = addArgument(
			new ArgumentPairEnumInfinite<>(NeedType.OPTIONAL, false, null, TextGeneric.commandParameterUsageOperation, Operation.class));
	private Parameter parameterNumber = addParameter(false, null, "number", "nb");
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorModelVariable() {
		super(PermissionQC.inst().questcreatorCommandVariable, null, TextQC.commandDescriptionQuestcreatorVariable, ConfigQC.commandsAliasesModelVariable,
				false);
		setDependant(parameterNumber, argumentOperation);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		boolean silent = parameterSilent.has(call);

		// quest is not active
		ElementModel model = argumentModel.get(call);
		Quest quest = user.getCachedActiveQuest(model.getId());
		if (quest == null) {
			TextQC.messageCommandQuestcreatorModelVariableNoQuest.send(target, call.getSender(), silent);
			return;
		}

		// has variable
		Pair<Operation, String> operation = argumentOperation.get(call);
		boolean number = parameterNumber.has(call);
		String variable = argumentVariable.get(call);

		if (variable != null) {
			// operate
			if (operation != null) {
				if (number && !operation.getA().equals(Operation.SET)) {
					Double value = NumberUtils.doubleOrNull(quest.getModelVariable(variable));
					Double param = NumberUtils
							.doubleOrNull(NumberUtils.calculateExpression(Replacer.ofPlayer(() -> target.getPlayer()).parse(operation.getB())));
					quest.setModelVariable(variable,
							NumberUtils.roundString(operation.getA().apply(value != null ? value : 0d, param != null ? param : 0d), 3));
				} else {
					quest.setModelVariable(variable, operation.getA().apply(quest.getModelVariable(variable), operation.getB()));
				}
				TextQC.messageCommandQuestcreatorVariableOperate.replace("{value}", () -> quest.getModelVariable(variable))
						.replace("{variable}", () -> variable).send(target, call.getSender(), silent);
				// bungee ; update instances that might be cached on another server
				BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserVariable(target.getUniqueId(), variable, quest.getModelVariable(variable)));
			}
			// display
			else {
				display(variable, quest, call);
			}
		}
		// no variable
		else {
			// display all variables
			quest.iterateModelVariables((var, value) -> display(var, quest, call));
		}
	}

	private static void display(String variable, Quest quest, CommandCall call) {
		TextQC.messageCommandQuestcreatorVariable.replace("{value}", () -> quest.getModelVariable(variable)).replace("{variable}", () -> variable)
				.send(call.getSender());
	}

}
