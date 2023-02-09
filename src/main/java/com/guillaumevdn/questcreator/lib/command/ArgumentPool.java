package com.guillaumevdn.questcreator.lib.command;

import com.guillaumevdn.gcore.lib.command.argument.SuperElementArgument;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;
import com.guillaumevdn.questcreator.lib.pool.PoolsContainer;

/**
 * @author GuillaumeVDN
 */
public class ArgumentPool extends SuperElementArgument<ElementPool, PoolsContainer> {

	public ArgumentPool(NeedType need, boolean playerOnly, Permission permission, Text usage) {
		super(ConfigQC.pools, need, playerOnly, permission, usage);
	}

}
