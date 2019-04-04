package be.guillaumevdn.questcreator.commands;

import be.guillaumevdn.questcreator.QCPerm;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.editor.EditorMainGUI;
import be.guillaumevdn.gcore.lib.command.CommandArgument;
import be.guillaumevdn.gcore.lib.command.CommandCall;
import be.guillaumevdn.gcore.lib.util.Utils;

public class ArgEdit extends CommandArgument {

	public ArgEdit() {
		super(QuestCreator.inst(), Utils.asList("edit", "editor", "create", "new", "modify", "change", "admin"), "edit quests and categories", QCPerm.QUESTCREATOR_COMMAND_EDIT, true);
	}

	@Override
	public void perform(CommandCall call) {
		new EditorMainGUI().open(call.getSenderAsPlayer());
	}

}
