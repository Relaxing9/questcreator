package com.guillaumevdn.questcreator.lib.command;

import com.guillaumevdn.gcore.lib.command.argument.SuperElementArgument;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.state.ElementState;
import com.guillaumevdn.questcreator.lib.state.StatesContainer;

/**
 * @author GuillaumeVDN
 */
public class ArgumentState extends SuperElementArgument<ElementState, StatesContainer> {

	public ArgumentState(NeedType need, boolean playerOnly, Permission permission, Text usage) {
		super(ConfigQC.states, need, playerOnly, permission, usage);
	}

}
