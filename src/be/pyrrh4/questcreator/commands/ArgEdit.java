package be.pyrrh4.questcreator.commands;

import be.pyrrh4.pyrcore.lib.command.CommandArgument;
import be.pyrrh4.pyrcore.lib.command.CommandCall;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.loadable.editor.MainEditorGUI;

public class ArgEdit extends CommandArgument {

	public ArgEdit() {
		super(QuestCreator.inst(), Utils.asList("edit", "editor", "create", "new", "modify", "change", "admin"), "edit quests and categories", QCPerm.QUESTCREATOR_COMMAND_EDIT, true);
	}

	@Override
	public void perform(CommandCall call) {
		new MainEditorGUI().open(call.getSenderAsPlayer());
	}

}
