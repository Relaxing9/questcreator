package com.guillaumevdn.questcreator.commands;

import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.editor.EditorMainGUI;

import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.util.Utils;

public class ArgEdit extends CommandArgument {

	public ArgEdit() {
		super(QuestCreator.inst(), Utils.asList("edit", "editor", "create", "new", "modify", "change", "admin"), "edit quests and categories", QCPerm.QUESTCREATOR_COMMAND_EDIT, true);
	}

	@Override
	public void perform(CommandCall call) {
		new EditorMainGUI().open(call.getSenderAsPlayer());
	}

}
