package com.guillaumevdn.questcreator.commands;

import java.util.List;
import java.util.Set;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerVariableChange.Operation;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.data.DataManager.Callback;
import com.guillaumevdn.gcore.lib.messenger.Messenger;
import com.guillaumevdn.gcore.lib.messenger.Messenger.Level;
import com.guillaumevdn.gcore.lib.util.Utils;

public class ArgVariable extends CommandArgument {

	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_VARIABLES_OTHERS, false, false);
	private static final Param paramVariable = new Param(Utils.asList("variable", "var", "v"), "name", null, false, false);
	private static final Param paramSet = new Param(Utils.asList("set"), "new value", QCPerm.QUESTCREATOR_COMMAND_VARIABLES_SET, false, false);
	private static final Param paramAdd = new Param(Utils.asList("add", "concat"), "to add", QCPerm.QUESTCREATOR_COMMAND_VARIABLES_SET, false, false);
	private static final Param paramTake = new Param(Utils.asList("take"), "to remove", QCPerm.QUESTCREATOR_COMMAND_VARIABLES_SET, false, false);
	private static final Param paramAddnum = new Param(Utils.asList("addnum", "addnumber"), "to add", QCPerm.QUESTCREATOR_COMMAND_VARIABLES_SET, false, false);
	private static final Param paramTakenum = new Param(Utils.asList("takenum", "takenumber"), "to take", QCPerm.QUESTCREATOR_COMMAND_VARIABLES_SET, false, false);
	private static final Param paramDel = new Param(Utils.asList("delete", "del", "remove", "rem"), null, QCPerm.QUESTCREATOR_COMMAND_VARIABLES_SET, false, false);

	public ArgVariable() {
		super(QuestCreator.inst(), Utils.asList("var", "variable"), "show and modify variables values", QCPerm.QUESTCREATOR_COMMAND_VARIABLES_SEE, false, paramPlayer, paramVariable, paramSet, paramAdd, paramTake, paramAddnum, paramTakenum, paramDel);
	}

	@Override
	public void perform(final CommandCall call) {
		final CommandSender sender = call.getSender();
		final OfflinePlayer target = paramPlayer.getOfflinePlayer(call, true);
		if (target != null) {
			// get user
			QCUser user = QCUser.get(target);
			if (user != null) {
				process(call, sender, target, user);
			} else {
				QuestCreator.inst().getData().getUsers().loadUser(new UserInfo(target), new Callback() {
					@Override
					public void callback() {
						process(call, sender, target, QCUser.get(target));
					}
				});
			}

		}
	}

	private void process(CommandCall call, CommandSender sender, OfflinePlayer target, QCUser user) {
		// operation
		if (paramSet.has(call)) {
			String variable = paramVariable.getString(call);
			String value = paramSet.getString(call);
			if (variable != null && value != null) {
				operateVariable(sender, user, variable, Operation.SET, value);
			}
		} else if (paramAdd.has(call)) {
			String variable = paramVariable.getString(call);
			String value = paramAdd.getString(call);
			if (variable != null && value != null) {
				operateVariable(sender, user, variable, Operation.ADD, value);
			}
		} else if (paramTake.has(call)) {
			String variable = paramVariable.getString(call);
			String value = paramTake.getString(call);
			if (variable != null && value != null) {
				operateVariable(sender, user, variable, Operation.TAKE, value);
			}
		} else if (paramAddnum.has(call)) {
			String variable = paramVariable.getString(call);
			String value = paramAddnum.getString(call);
			if (variable != null && value != null) {
				operateVariable(sender, user, variable, Operation.ADD_NUMBER, value);
			}
		} else if (paramTakenum.has(call)) {
			String variable = paramVariable.getString(call);
			String value = paramTakenum.getString(call);
			if (variable != null && value != null) {
				operateVariable(sender, user, variable, Operation.TAKE_NUMBER, value);
			}
		}
		// delete
		else if (paramDel.has(call)) {
			String variable = paramVariable.getString(call);
			if (variable != null) {
				user.deleteVariable(variable);
				Messenger.send(sender, Level.NORMAL_INFO, QuestCreator.inst().getName(), "Variable <" + variable + "> has been deleted for <" + target.getName() + ">.");
			}
		}
		// see
		else {
			// specific variable
			if (paramVariable.has(call)) {
				String variable = paramVariable.getString(call);
				if (variable != null) {
					Messenger.send(sender, Level.NORMAL_INFO, QuestCreator.inst().getName(), "Variable <" + variable + "> has value <" + user.getVariable(variable) + "> for <" + target.getName() + ">.");
				}
			}
			// all variables
			else {
				// no variables
				Set<String> variables = user.getVariables();
				if (variables.isEmpty()) {
					Messenger.send(sender, Level.NORMAL_INFO, null, "<" + target.getName() + "> has no specific variable values.");
				}
				// has variables
				else {
					List<String> list = Utils.emptyList();
					for (String variable : variables) {
						list.add("Variable <" + variable + "> has value <" + user.getVariable(variable) + ">");
					}
					Messenger.send(sender, Level.NORMAL_INFO, QuestCreator.inst().getName(), "Known variables values for <" + target.getName() + "> :");
					Messenger.send(sender, Level.NORMAL_INFO, " ", list);
				}
			}
		}
	}

	private void operateVariable(CommandSender sender, QCUser user, String variable, Operation operation, String value) {
		// operate
		if (operation.equals(Operation.SET)) {
			user.setVariable(variable, value);
		} else if (operation.equals(Operation.ADD)) {
			user.setVariable(variable, user.getVariables().contains(variable) ? user.getVariable(variable) : "".concat(value));
		} else if (operation.equals(Operation.TAKE)) {
			String current = user.getVariable(variable);
			if (!current.contains(value)) {
				Messenger.send(sender, Messenger.Level.SEVERE_ERROR, "QuestCreator", "Trying to take from variable variable <" + variable + "> but its current value doesn't contain the value (<" + current + "> - <" + value + ">).");
				return;
			}
			user.setVariable(variable, current.replace(value, ""));
		} else if (operation.equals(Operation.ADD_NUMBER)) {
			String current = user.getVariable(variable);
			if (!Utils.isInteger(current)) {
				Messenger.send(sender, Messenger.Level.SEVERE_ERROR, "QuestCreator", "Trying to add number to variable <" + variable + "> but its current value isn't numerical (<" + current + "> + <" + value + ">).");
				return;
			}
			user.setVariable(variable, String.valueOf(Integer.parseInt(current) + Integer.parseInt(value)));
		} else if (operation.equals(Operation.TAKE_NUMBER)) {
			String current = user.getVariable(variable);
			if (!Utils.isInteger(current)) {
				Messenger.send(sender, Messenger.Level.SEVERE_ERROR, "QuestCreator", "Trying to take number to variable <" + variable + "> but its current value isn't numerical (<" + current + "> + <" + value + ">).");
				return;
			}
			user.setVariable(variable, String.valueOf(Integer.parseInt(current) - Integer.parseInt(value)));
		}
		// message
		Messenger.send(sender, Level.NORMAL_INFO, QuestCreator.inst().getName(), "Variable <" + variable + "> has been set to value <" + user.getVariable(variable) + "> for <" + user.getInfo().toOfflinePlayer().getName() + ">.");
	}

}
