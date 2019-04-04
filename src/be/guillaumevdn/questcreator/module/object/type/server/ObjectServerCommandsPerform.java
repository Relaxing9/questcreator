package be.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.QuestUserRole;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.module.object.TimerObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.data.UserInfo;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.messenger.Replacer;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import be.guillaumevdn.gcore.lib.util.Utils;

public class ObjectServerCommandsPerform extends TimerObject {

	// base
	private PPEnum<ExecutionType> executionType = addComponent(new PPEnum<ExecutionType>("execution_type", this, "AS_SERVER", ExecutionType.class, "execution type", false, 18, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONTYPELORE.getLines()));
	private PPStringList commands = addComponent(new PPStringList("commands", this, Utils.asList("say GuillaumeVDN is handsome"), false, 19, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_COMMANDSLORE.getLines()));

	public ObjectServerCommandsPerform(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_COMMANDS_PERFORM, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<ExecutionType> getExecutionType() {
		return executionType;
	}

	public ExecutionType getExecutionType(Player parser) {
		return executionType.getParsedValue(parser);
	}

	public PPStringList getCommands() {
		return commands;
	}

	public List<String> getCommands(Player parser) {
		return commands.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		List<String> disallowedCommands = Utils.emptyList();
		for (String command : QuestCreator.inst().getConfiguration().getListFormatted("disallowed_server_commands_perform", disallowedCommands)) {
			disallowedCommands.add(command.toLowerCase());
		}
		Replacer replacer = new Replacer(quest.getMessageReplacers(true, true));
		Player leader = quest.getLeader().toPlayer();
		ExecutionType executionType = getExecutionType(leader);
		Boolean leaderOnly = getForLeaderOnly(leader);
		List<String> commands = getCommands(leader);
		if (executionType != null && leaderOnly != null && commands != null) {
			for (Player player : UserInfo.getOnlinePlayers(quest.getUsers(leaderOnly ? QuestUserRole.LEADER : null))) {
				for (String command : commands) {
					boolean allowed = true;
					for (String disallowed : disallowedCommands) {
						if (command.toLowerCase().startsWith(disallowed)) {
							allowed = false;
							break;
						}
					}
					if (allowed) {
						Bukkit.dispatchCommand(executionType.equals(ExecutionType.AS_PLAYER) ? player : Bukkit.getConsoleSender(), replacer.apply(command.replace("{player}", player.getName())));
					}
				}
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	// type
	public static enum ExecutionType {
		AS_PLAYER,
		AS_SERVER;
	}

}
