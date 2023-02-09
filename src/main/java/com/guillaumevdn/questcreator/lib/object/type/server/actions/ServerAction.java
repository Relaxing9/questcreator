package com.guillaumevdn.questcreator.lib.object.type.server.actions;

import java.util.List;

import com.guillaumevdn.gcore.lib.element.type.basic.LinearObject;

/**
 * @author GuillaumeVDN
 */
public class ServerAction extends LinearObject<ServerActionType> {

	public ServerAction(ServerActionType type) {
		this(type, null);
	}

	public ServerAction(ServerActionType type, List<String> arguments) {
		super(type, arguments);
	}

}
