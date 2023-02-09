package com.guillaumevdn.questcreator.lib.command;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.PartialArgument;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.object.element.QuestObjectNode;

/**
 * @author GuillaumeVDN
 */
public class ArgumentObject extends PartialArgument<QuestObjectNode> {

	private ArgumentBranch argumentBranch;

	public ArgumentObject(NeedType need, boolean playerOnly, Permission permission, Text usage, ArgumentBranch argumentBranch) {
		super(need, playerOnly, permission, usage);
		this.argumentBranch = argumentBranch;
	}

	// ----- get
	public ArgumentBranch getArgumentBranch() {
		return argumentBranch;
	}

	// ----- do
	@Override
	protected QuestObjectNode exactMatch(CommandCall call, String arg) {
		ElementBranch branch = call.getArgumentValue(call.getSubcommand().getArguments().indexOf(argumentBranch));
		if (branch != null) {
			return branch.getObjects().getElement(arg).orNull();
		}
		return null;
	}

	@Override
	protected Stream<QuestObjectNode> partialMatches(CommandCall call, String arg) {
		ElementBranch branch = call.getArgumentValue(call.getSubcommand().getArguments().indexOf(argumentBranch));
		if (branch != null) {
			return branch.getObjects().values().stream().filter(br -> br.getId().startsWith(arg));
		}
		return Stream.empty();
	}

	@Override
	public List<String> tabComplete(CommandCall call) {
		ElementBranch branch = call.getArgumentValue(call.getSubcommand().getArguments().indexOf(argumentBranch));
		return branch == null ? null : branch.getObjects().values().stream().map(object -> object.getId()).collect(Collectors.toList());
	}

}
