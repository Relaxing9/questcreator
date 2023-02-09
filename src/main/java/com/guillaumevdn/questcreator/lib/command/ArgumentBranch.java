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
import com.guillaumevdn.questcreator.lib.model.ElementModel;

/**
 * @author GuillaumeVDN
 */
public class ArgumentBranch extends PartialArgument<ElementBranch> {

	private ArgumentModel argumentModel;

	public ArgumentBranch(NeedType need, boolean playerOnly, Permission permission, Text usage, ArgumentModel argumentModel) {
		super(need, playerOnly, permission, usage);
		this.argumentModel = argumentModel;
	}

	// ----- get
	public ArgumentModel getArgumentModel() {
		return argumentModel;
	}

	@Override
	protected ElementBranch exactMatch(CommandCall call, String arg) {
		ElementModel model = call.getArgumentValue(call.getSubcommand().getArguments().indexOf(argumentModel));
		if (model != null) {
			return model.getBranches().getActualValue(arg).orNull();
		}
		return null;
	}

	@Override
	protected Stream<ElementBranch> partialMatches(CommandCall call, String arg) {
		ElementModel model = call.getArgumentValue(call.getSubcommand().getArguments().indexOf(argumentModel));
		if (model != null) {
			return model.getBranches().getActualValues().stream().filter(br -> br.getId().startsWith(arg));
		}
		return Stream.empty();
	}

	@Override
	public List<String> tabComplete(CommandCall call) {
		ElementModel model = call.getArgumentValue(call.getSubcommand().getArguments().indexOf(argumentModel));
		return model == null ? null : model.getBranches().getActualValues().stream().map(branch -> branch.getId()).collect(Collectors.toList());
	}

}
