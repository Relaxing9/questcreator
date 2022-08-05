package com.guillaumevdn.questcreator.lib.goto_;

import java.util.List;

import com.guillaumevdn.gcore.lib.element.type.basic.LinearObject;

/**
 * @author GuillaumeVDN
 */
public class Goto extends LinearObject<GotoType> {

	public Goto(GotoType type) {
		this(type, null);
	}

	public Goto(GotoType type, List<String> arguments) {
		super(type, arguments);
	}

}
