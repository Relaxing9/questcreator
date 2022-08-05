package com.guillaumevdn.questcreator.command;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentString;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypes;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorPrompt extends Subcommand {

	private ArgumentString argumentId = addArgumentString(NeedType.REQUIRED, true, null, null);

	public QuestcreatorPrompt() {
		super(true, null, null, CollectionUtils.asList("prompt"));
	}

	@Override
	public void perform(CommandCall call) {
		String id = argumentId.get(call);
		QuestObjectTypes.inst().SERVER_ACTIONS.waitingPrompt.iterate((prog, value, iter) -> {
			if (value.equalsIgnoreCase(id)) {
				WorkerQC.inst().logSpam(null, null, call.getSenderPlayer(), () -> ">>>> confirmed prompt " + id);
				iter.remove();
				iter.stop();
			}
		});
	}

}
