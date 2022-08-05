package com.guillaumevdn.questcreator.lib.command;

import com.guillaumevdn.gcore.lib.command.argument.SuperElementArgument;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.model.ModelsContainer;

/**
 * @author GuillaumeVDN
 */
public class ArgumentModel extends SuperElementArgument<ElementModel, ModelsContainer> {

	public ArgumentModel(NeedType need, boolean playerOnly, Permission permission, Text usage) {
		super(ConfigQC.models, need, playerOnly, permission, usage);
	}

}
