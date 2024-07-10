package com.guillaumevdn.questcreator.lib.command;

import java.util.List;
import java.util.UUID;

import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.Argument;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public class ArgumentQuest extends Argument<Quest> {

	public ArgumentQuest(NeedType need, boolean playerOnly, Permission permission, Text usage) {
		super(need, playerOnly, permission, usage);
	}

	// ----- do
	@Override
	public Quest consume(CommandCall call) {
		if (call.getArguments().isEmpty()) {
			return null;
		}
		for (int i = 0; i < call.getArguments().size(); ++i) {
			String arg = call.getArguments().get(i).toLowerCase();
			try {
				UUID uuid = UUID.fromString(arg);
				Quest quest = BoardQuests.inst().getCachedValue(uuid);
				if (quest != null) {
					return quest;
				}
			} catch (Throwable ignored) {
			}
		}
		return null;
	}

	@Override
	public List<String> tabComplete(CommandCall call) {
		return null;
	}

}
