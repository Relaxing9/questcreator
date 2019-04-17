package com.guillaumevdn.questcreator.data;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.data.DataManager.BackEnd;
import com.guillaumevdn.gcore.lib.data.DataManager.Callback;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.ActiveBranchObject.Type;

public class _ArgImportPre5Quests extends CommandArgument {

	public static _Pre5DataManager CURRENT_MANAGER = null;
	public static _Pre5QuestBoard CURRENT_BOARD = null;
	private List<CommandSender> confirm = new ArrayList<CommandSender>();

	public _ArgImportPre5Quests() {
		super(QuestCreator.inst(), Utils.asList("importprev5quests"), "import pre-v5 quests from disk/database", QCPerm.QUESTCREATOR_ADMIN, false);
	}

	@Override
	public void perform(CommandCall call) {
		// already importing
		final CommandSender sender = call.getSender();
		if (CURRENT_MANAGER != null) {
			sender.sendMessage("§c[QC] An importation is currently in progress.");
			return;
		}
		// confirm
		if (confirm.contains(sender)) {
			confirm.remove(sender);
		} else {
			confirm.add(sender);
			sender.sendMessage("§6[QC] This will import all the quests that were paused before QuestCreator v5.0.0. This might OVERRIDE and ERASE new progress if you already performed that command. Continue ? (perform the command again to confirm - expiring in 15 seconds).");
			new BukkitRunnable() {
				@Override
				public void run() {
					confirm.remove(sender);
				}
			}.runTaskLater(QuestCreator.inst(), 20L * 15L);
			return;
		}
		// start
		try {
			sender.sendMessage("§6[QC] -- Starting importing active paused pre-v5 quests from disk/database.");
			BackEnd backEnd = QuestCreator.inst().getConfiguration().getEnumValue("data.backend", BackEnd.class, (BackEnd) null);
			backEnd.ordinal();// triggers NPE if null
			CURRENT_MANAGER = new _Pre5DataManager(backEnd);
			CURRENT_BOARD = new _Pre5QuestBoard();
			CURRENT_BOARD.initAsync(new Callback() {
				@Override
				public void callback() {
					sender.sendMessage("§e[QC] ... initialized old data board");
					CURRENT_BOARD.pullAsync(new Callback() {
						@Override
						public void callback() {
							sender.sendMessage("§e[QC] ... successfully pulled " + CURRENT_BOARD.quests.size() + " quests");
							final List<Quest> converted = new ArrayList<Quest>();
							for (_Pre5Quest old : CURRENT_BOARD.quests.values()) {
								Quest neww = new Quest(old.uuid);
								neww.modelId = old.modelId;
								neww.state = old.state;
								neww.started = old.started;
								neww.lastUpdate = old.lastUpdate;
								neww.ended = old.ended;
								neww.startCause = old.startCause;
								neww.stopCause = old.stopCause;
								neww.users = old.users;
								for (String branchId : old.currentBranches.keySet()) {
									_Pre5BranchProgression oldBranch = old.currentBranches.get(branchId);
									BranchProgression newBranch = new BranchProgression(old.uuid, branchId);
									newBranch.activeObject = new ActiveBranchObject();
									newBranch.activeObject.objectId = oldBranch.currentObjectId;
									newBranch.activeObject.type = Type.GROUP;// might glitch a little but it's acceptable
									newBranch.activeObject.objectsIds = Utils.asList(oldBranch.objectProgression.keySet());
									newBranch.activeObject.groupExecutionOrder = false;
									newBranch.activeObject.groupRequiredObjects = newBranch.activeObject.objectsIds.size();
									newBranch.activeObject.waitingTime = -1;
									newBranch.activeObject.timeLimit = -1;
									newBranch.activeObject.customGoto = null;
									newBranch.activeObject.conditionsTaken = true;
									newBranch.activeObject.forbidden = oldBranch.currentForbidden;
									newBranch.activeObject.objectProgression = oldBranch.objectProgression;
									newBranch.latestCheckpointId = oldBranch.latestCheckpointId;
									newBranch.ended = oldBranch.ended;
									neww.currentBranches.put(branchId, newBranch);
								}
								neww.followedPath = old.followedPath;
								neww.lastPlayerObject = old.lastPlayerObject;
								neww.cameraMode = old.cameraMode;
								neww.items = old.items;
								neww.mobs = old.mobs;
								neww.forceSave = true;
								converted.add(neww);
							}
							sender.sendMessage("§e[QC] ... successfully converted quests");
							Bukkit.getLogger().info("converted " + converted);
							QuestCreator.inst().getData().getQuests().pushAsync(converted, new Callback() {
								@Override
								public void callback() {
									CURRENT_MANAGER = null;
									CURRENT_BOARD = null;
									sender.sendMessage("§6[QC] ... successfully pushed quests");
									sender.sendMessage("§6[QC] -- Done !");
								}
							});
						}
					});
				}
			});
		} catch (Throwable exception) {
			CURRENT_MANAGER = null;
			CURRENT_BOARD = null;
			exception.printStackTrace();
			sender.sendMessage("§c[QC] An unknown error occured, check the console.");
		}
	}

}
