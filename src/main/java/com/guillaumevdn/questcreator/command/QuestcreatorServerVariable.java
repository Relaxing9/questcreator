package com.guillaumevdn.questcreator.command;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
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
import com.guillaumevdn.questcreator.data.BoardLocalQC;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorServerVariable extends Subcommand {

	private ArgumentString argumentVariable = addArgumentString(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsageVariable);
	private ArgumentPairEnumInfinite<Operation> argumentOperation = addArgument(
			new ArgumentPairEnumInfinite<>(NeedType.OPTIONAL, false, null, TextGeneric.commandParameterUsageOperation, Operation.class));
	private Parameter parameterNumber = addParameter(false, null, "number", "nb");

	public QuestcreatorServerVariable() {
		super(false, PermissionQC.inst().questcreatorCommandServerVariable, TextQC.commandDescriptionQuestcreatorServerVariable,
				ConfigQC.commandsAliasesServerVariable);
		setDependant(parameterNumber, argumentOperation);
	}

	@Override
	public void perform(CommandCall call) {
		Pair<Operation, String> operation = argumentOperation.get(call);
		boolean number = parameterNumber.has(call);
		String variable = argumentVariable.get(call);
		// has variable
		if (variable != null) {
			// operate
			if (operation != null) {
				if (number) {
					Double value = NumberUtils.doubleOrNull(BoardLocalQC.inst().getServerVariable(variable));
					Double param = NumberUtils
							.doubleOrNull(NumberUtils.calculateExpression(Replacer.ofPlayer(() -> call.getSenderPlayer()).parse(operation.getB())));
					BoardLocalQC.inst().setServerVariable(variable,
							NumberUtils.roundString(operation.getA().apply(value != null ? value : 0d, param != null ? param : 0d), 3));
				} else {
					BoardLocalQC.inst().setServerVariable(variable, operation.getA().apply(BoardLocalQC.inst().getServerVariable(variable), operation.getB()));
				}
				TextQC.messageCommandQuestcreatorServerVariableOperate.replace("{value}", () -> BoardLocalQC.inst().getServerVariable(variable))
						.replace("{variable}", () -> variable).send(call.getSender());
			}
			// display
			else {
				display(variable, call);
			}
		}
		// no variable
		else {
			// display all variables
			BoardLocalQC.inst().getServerVariables().forEach(var -> display(var, call));
		}
	}

	private static void display(String variable, CommandCall call) {
		TextQC.messageCommandQuestcreatorServerVariable.replace("{value}", () -> BoardLocalQC.inst().getServerVariable(variable))
				.replace("{variable}", () -> variable).send(call.getSender());
	}

}
