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

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorVariable extends AbstractUserManipulationCommand {

	private ArgumentString argumentVariable = addArgumentString(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsageVariable);
	private ArgumentPairEnumInfinite<Operation> argumentOperation = addArgument(
			new ArgumentPairEnumInfinite<>(NeedType.OPTIONAL, false, null, TextGeneric.commandParameterUsageOperation, Operation.class));
	private Parameter parameterNumber = addParameter(false, null, "number", "nb");
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorVariable() {
		super(PermissionQC.inst().questcreatorCommandVariable, null, TextQC.commandDescriptionQuestcreatorVariable, ConfigQC.commandsAliasesVariable, false);
		setDependant(parameterNumber, argumentOperation);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		Pair<Operation, String> operation = argumentOperation.get(call);
		boolean number = parameterNumber.has(call);
		boolean silent = parameterSilent.has(call);
		String variable = argumentVariable.get(call);
		// has variable
		if (variable != null) {
			// operate
			if (operation != null) {
				if (number && !operation.getA().equals(Operation.SET)) {
					Double value = NumberUtils.doubleOrNull(user.getVariable(variable));
					Double param = NumberUtils
							.doubleOrNull(NumberUtils.calculateExpression(Replacer.ofPlayer(() -> target.getPlayer()).parse(operation.getB())));
					user.setVariable(variable, NumberUtils.roundString(operation.getA().apply(value != null ? value : 0d, param != null ? param : 0d), 3));
				} else {
					user.setVariable(variable, operation.getA().apply(user.getVariable(variable), operation.getB()));
				}
				TextQC.messageCommandQuestcreatorVariableOperate.replace("{value}", () -> user.getVariable(variable)).replace("{variable}", () -> variable)
						.send(target, call.getSender(), silent);
				// bungee ; update instances that might be cached on another server
				BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserVariable(target.getUniqueId(), variable, user.getVariable(variable)));
			}
			// display
			else {
				display(variable, user, call);
			}
		}
		// no variable
		else {
			// display all variables
			user.iterateVariables((var, value) -> display(var, user, call));
		}
	}

	private static void display(String variable, UserQC user, CommandCall call) {
		TextQC.messageCommandQuestcreatorVariable.replace("{value}", () -> user.getVariable(variable)).replace("{variable}", () -> variable)
				.send(call.getSender());
	}

}
