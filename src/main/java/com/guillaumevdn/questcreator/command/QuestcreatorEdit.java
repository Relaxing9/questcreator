package com.guillaumevdn.questcreator.command;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentEnum;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentFixed;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.lib.gui.editor.Editor;
import com.guillaumevdn.questcreator.lib.gui.editor.EditorGlobalVariablesGUI;
import com.guillaumevdn.questcreator.lib.gui.editor.EditorMainGUI;

public class QuestcreatorEdit extends Subcommand {

	private ArgumentFixed specificGlobalVariables = addArgumentFixed(NeedType.OPTIONAL, false, null, "variables", "var");
	private ArgumentEnum<Editor> specific = addArgumentEnum(NeedType.OPTIONAL, false, null, TextGeneric.commandParameterUsageSpecificEditor, Editor.class);

	public QuestcreatorEdit() {
		super(true, PermissionQC.inst().questcreatorCommandEdit, TextQC.commandDescriptionQuestcreatorEdit, ConfigQC.commandsAliasesEdit);
	}
	
	@Override
	public void perform(CommandCall call) {
		if (specificGlobalVariables.has(call)) {
			new EditorGlobalVariablesGUI(null).openFor(call.getSenderPlayer(), null);
		} else {
			Editor spec = specific.get(call);
			if (spec != null) {
				spec.open(new ClickCall(call.getSenderPlayer(), ClickType.LEFT, null, -1, -1));
			} else {
				new EditorMainGUI().openFor(call.getSenderPlayer(), null);
			}
		}
	}

}
