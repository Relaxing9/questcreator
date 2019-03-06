package be.pyrrh4.questcreator.model.object.type.server;

import java.util.List;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.messenger.Replacer;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPStringList;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerCommandsPerform extends TimerObject {

	// base
	private PPEnum<ExecutionType> executionType = addComponent(new PPEnum<ExecutionType>("execution_type", this, "AS_SERVER", ExecutionType.class, "execution type", false, 18, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONTYPELORE.getLines()));
	private PPStringList commands = addComponent(new PPStringList("commands", this, Utils.asList("say PYRRH4 is handsome"), false, 19, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_COMMANDSLORE.getLines()));
	private PPBoolean leaderOnly = addComponent(new PPBoolean("leader_only", this, "true", false, 20, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE.getLines()));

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

	public PPBoolean getLeaderOnly() {
		return leaderOnly;
	}

	public Boolean getLeaderOnly(Player parser) {
		return leaderOnly.getParsedValue(parser);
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
		Player leader = quest.getLeader().getPlayer();
		ExecutionType executionType = getExecutionType(leader);
		Boolean leaderOnly = getLeaderOnly(leader);
		List<String> commands = getCommands(leader);
		if (executionType != null && leaderOnly != null && commands != null) {
			Set<PCUser> players = quest.getUsers(leaderOnly ? QuestUserRole.LEADER : null);
			for (Player player : PCUser.getOnlinePlayers(players)) {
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
