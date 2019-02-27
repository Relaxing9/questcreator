package be.pyrrh4.questcreator.model.object.type.server;

import java.util.List;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingStringList;
import be.pyrrh4.pyrcore.lib.messenger.Replacer;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerCommandsPerform extends AbstractTimerQuestObject {

	// base
	public ObjectServerCommandsPerform(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_COMMANDS_PERFORM, LocationSetting.Need.USELESS);
		registerSetting(new SettingEnum<ExecutionType>("execution_type", "AS_SERVER", false, ExecutionType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONTYPELORE.getLines()));
		registerSetting(new SettingStringList("commands", Utils.asList("say PYRRH4 is handsome"), false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_COMMANDSLORE.getLines()));
		registerSetting(new SettingBoolean("leader_only", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE.getLines()));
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
		ExecutionType executionType = getSettingEnum("execution_type", ExecutionType.class).getParsed(leader);
		Boolean leaderOnly = getSettingBoolean("leader_only").getParsed(leader);
		List<String> commands = getSettingStringList("commands").getParsed(leader);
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
