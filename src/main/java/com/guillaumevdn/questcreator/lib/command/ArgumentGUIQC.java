package com.guillaumevdn.questcreator.lib.command;

import com.guillaumevdn.gcore.lib.command.argument.SuperElementArgument;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.gui.element.ElementGUIQC;
import com.guillaumevdn.questcreator.lib.gui.element.GUIsContainer;

/**
 * @author GuillaumeVDN
 */
public class ArgumentGUIQC extends SuperElementArgument<ElementGUIQC, GUIsContainer> {

	public ArgumentGUIQC(NeedType need, boolean playerOnly, Permission permission, Text usage) {
		super(ConfigQC.guis, need, playerOnly, permission, usage);
	}

}
