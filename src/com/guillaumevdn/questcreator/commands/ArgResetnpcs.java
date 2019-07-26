package com.guillaumevdn.questcreator.commands;

import java.util.Set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.GPerm;
import com.guillaumevdn.gcore.data.GUser;
import com.guillaumevdn.gcore.data.GUserNpcData;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.messenger.Messenger;
import com.guillaumevdn.gcore.lib.npc.Npc;
import com.guillaumevdn.gcore.lib.npc.NpcData;
import com.guillaumevdn.gcore.lib.util.GUserOperator;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.model.Model;

public class ArgResetnpcs extends CommandArgument {

	// base
	private static final Param paramAll = new Param(Utils.asList("all"), null, QCPerm.QUESTCREATOR_COMMAND_RESET_ALL, false, false);
	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("owner", "o"), "NPC 'owner' name", null, false, false);
	private static final Param paramSilent = new Param(Utils.asList("silent", "s"), null, QCPerm.QUESTCREATOR_COMMAND_SILENT, false, false);

	static {
		paramAll.setIncompatibleWith(paramQuest);
		paramQuest.setIncompatibleWith(paramAll);
	}

	public ArgResetnpcs() {
		super(GCore.inst(), Utils.asList("resetnpc"), "reset quest NPC data", GPerm.GCORE_NPC_MANIPULATE, false, paramPlayer, paramQuest, paramAll, paramSilent);
	}

	// perform
	@Override
	public void perform(final CommandCall call) {
		// disabled command
		if (GCore.inst().getNpcManager() == null) {
			Messenger.send(call.getSender(), Messenger.Level.SEVERE_ERROR, GCore.inst().getName(), "This command is disabled (no NPC manager found).");
			return;
		}
		// get target
		final CommandSender sender = call.getSender();
		final Player target = paramPlayer.getPlayer(call, true);
		if (target != null) {
			final boolean silent = paramSilent.has(call);
			final boolean self = sender.getName().equalsIgnoreCase(target.getName());
			// modify user data
			new GUserOperator(new UserInfo(target)) {
				@Override
				protected void process(GUser user) {
					// reset all
					if (paramAll.has(call)) {
						if (!paramAll.ensureAuthorization(call)) {
							return;
						}
						// get npcs
						int count = 0;
						for (Model model : QuestCreator.inst().getModuleManager().getModels().values()) {
							for (Integer npcId : model.getAllReferencedNpcs(target)) {
								resetNpc(target, user, npcId);
								++count;
							}
						}
						if (count != 0) {
							user.pushAsync();
						}
						// clear all
						QCLocale.MSG_QUESTCREATOR_RESETALLNPCS.send(sender, "{player}", target.getName());
						if (!self && !silent) QCLocale.MSG_QUESTCREATOR_RESETALLNPCSBY.send(target, "{player}", sender.getName());
					}
					// reset
					else {
						// specified model
						Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
						if (model != null) {
							// get npcs
							Set<Integer> npcs = model.getAllReferencedNpcs(target);
							for (Integer npcId : npcs) {
								resetNpc(target, user, npcId);
							}
							if (!npcs.isEmpty()) {
								user.pushAsync();
							}
							// reset
							String modelName = model.getName(target.getPlayer());
							QCLocale.MSG_QUESTCREATOR_RESETQUESTNPCS.send(sender, "{player}", target.getName(), "{quest}", modelName);
							if (!self && !silent) QCLocale.MSG_QUESTCREATOR_RESETQUESTNPCSBY.send(target, "{player}", sender.getName(), "{quest}", modelName);
						}
					}

				}
			}.operate();
		}
	}

	private void resetNpc(Player owner, GUser user, int npcId) {
		// npc exists
		final NpcData npcData = GCore.inst().getNpcManager().getNpcData(npcId);
		if (npcData != null) {
			// change data
			GUserNpcData userNpc = user.getUserNpcData(npcId);
			userNpc.replaceValues(npcData, owner, true);
			user.updateNpc(npcId, userNpc);
			GCore.inst().getNpcManager().spawnNpc(owner, npcId, null);
		}
		// npc doesn't exist, remove it
		else {
			user.removeNpc(npcId, true);
			Npc npc = GCore.inst().getNpcManager().getNpc(owner, npcId);
			if (npc != null) {
				GCore.inst().getNpcManager().removeNpc(owner, npc);
			}
		}
	}

}
