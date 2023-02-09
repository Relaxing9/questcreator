package com.guillaumevdn.questcreator.lib.command;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.PartialArgument;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.points.PointsCategory;

/**
 * @author GuillaumeVDN
 */
public class ArgumentPointsCategory extends PartialArgument<PointsCategory> {

	public ArgumentPointsCategory(NeedType need, boolean playerOnly, Permission permission, Text usage) {
		super(need, playerOnly, permission, usage);
	}

	// ----- do
	@Override
	protected PointsCategory exactMatch(CommandCall call, String arg) {
		return ConfigQC.pointsCategories.get(arg);
	}

	@Override
	protected Stream<PointsCategory> partialMatches(CommandCall call, String arg) {
		return ConfigQC.pointsCategories.values().stream().filter(cat -> cat.getId().startsWith(arg));
	}

	@Override
	public List<String> tabComplete(CommandCall call) {
		return ConfigQC.pointsCategories.keySet().stream().sorted(String::compareTo).collect(Collectors.toList());
	}

}
