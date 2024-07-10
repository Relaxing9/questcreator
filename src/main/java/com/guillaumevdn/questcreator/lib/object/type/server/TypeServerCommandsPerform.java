package com.guillaumevdn.questcreator.lib.object.type.server;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypeServerCommandsPerform extends QuestObjectTypeTimerAction {

	public TypeServerCommandsPerform(String id) {
		super(id, CommonMats.COMMAND_BLOCK, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addStringList("commands", Need.required(), TextEditorQC.descriptionObjectTypeServerCommandsPerformCommands);
		object.addBoolean("as_player", Need.optional(false), TextEditorQC.descriptionObjectTypeServerCommandsPerformAsPlayer);
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		object.directParseAndIfPresentDo("as_player", "commands", call, (Boolean asPlayer, List<String> commands) -> {
			perform(call.getQuest(), commands, asPlayer, call, players.stream().map(uuid -> Bukkit.getOfflinePlayer(uuid)).collect(Collectors.toList()));
		});
		progression.completeDefault();
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("as_player", "commands", replacer, (Boolean asPlayer, List<String> commands) -> {
			perform(fromQuest, commands, asPlayer, replacer, players);
		});
	}

	public static void perform(AbstractQuest fromQuest, List<String> commands, boolean asPlayer, Replacer replacer, List<? extends OfflinePlayer> players) {
		if (replacer == null) {
			replacer = Replacer.empty();
		}
		String playerPlaceholder = replacer.parse("{player}"); // players might already have been parsed
		WorkerQC.inst().logSpam(fromQuest, null, fromQuest != null ? null : players.get(0).getPlayer(),
				() -> ">>>> playerPlaceholder '" + playerPlaceholder + "'");
		for (String rawCommand : commands) {
			String command = replacer.parse(rawCommand);
			if (command.contains(playerPlaceholder)) {
				for (OfflinePlayer player : players) {
					dispatch(fromQuest, asPlayer && player.isOnline() ? player.getPlayer() : Bukkit.getConsoleSender(),
							command.replace(playerPlaceholder, player.getName()));
				}
			} else if (asPlayer) {
				for (OfflinePlayer player : players) {
					if (player.isOnline()) {
						dispatch(fromQuest, player.getPlayer(), command.replace(playerPlaceholder, player.getName()));
					}
				}
			} else {
				dispatch(fromQuest, Bukkit.getConsoleSender(), command);
			}

			WorkerQC.inst().logSpam(fromQuest, null, fromQuest != null ? null : players.get(0).getPlayer(), () -> ">>>> command '" + rawCommand + "'");
			WorkerQC.inst().logSpam(fromQuest, null, fromQuest != null ? null : players.get(0).getPlayer(), () -> ">>>> -parsed '" + command + "'");
		}
	}

	private static void dispatch(AbstractQuest fromQuest, CommandSender sender, String command) {
		for (String forbidden : ConfigQC.disallowedObjectCommands) {
			if (command.toLowerCase().startsWith(forbidden.toLowerCase())) {
				QuestCreator.inst().getMainLogger().warning("Tried to perform disallowed command '" + command + "', denied");
				return;
			}
		}
		WorkerQC.inst().logSpam(fromQuest, null, fromQuest != null ? null : (sender instanceof Player ? (Player) sender : null),
				() -> ">>>> -dispatching command '" + command + "' as " + sender);
		try {
			Bukkit.dispatchCommand(sender, command);
		} catch (Throwable exception) {
			QuestCreator.inst().getMainLogger().error("Couldn't perform command '" + command + "'", exception);
		}

		// log
		QuestCreator.inst().getMainLogger().debug("Dispatching command as " + sender.getName() + " : /" + command);
		LogUtils.log(LogType.OBJECT_COMMANDS_PERFORM, fromQuest, sender, command);
	}

}
