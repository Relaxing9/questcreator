package com.guillaumevdn.questcreator.command;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentFixed;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentOfflinePlayer;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.reflection.Reflection;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.data.user.setting.ToggleSetting;
import com.guillaumevdn.questcreator.integration.bungeecord.BungeeHandler;
import com.guillaumevdn.questcreator.lib.journal.JournalBuilder;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorJournal extends Subcommand {

	private ArgumentFixed argumentOpen = !Version.ATLEAST_1_9 ? null
			: addArgumentFixed(NeedType.OPTIONAL, false, PermissionQC.inst().questcreatorCommandJournalOpen, "open", "view");
	private ArgumentOfflinePlayer argumentTarget = addArgumentOfflinePlayer(NeedType.REQUIRED, false, PermissionQC.inst().questcreatorCommandJournalOthers,
			TextGeneric.commandParameterUsageTarget, true);
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorJournal() {
		super(false, PermissionQC.inst().questcreatorCommandJournal, TextQC.commandDescriptionQuestcreatorJournal, ConfigQC.commandsAliasesJournal);
	}

	@Override
	public void perform(CommandCall call) {
		boolean open = argumentOpen == null ? false : argumentOpen.has(call);
		OfflinePlayer target = argumentTarget.get(call);
		boolean silent = parameterSilent.has(call);
		// open
		if (open) {
			Player onlineTarget = PlayerUtils.getOnline(target);
			if (onlineTarget != null) {
				UserQC.forCached(onlineTarget, user -> {
					// in inventory already
					if (NumberUtils.isInRange(ConfigQC.hotbarJournalSlot, 0, 8)) {
						ItemStack journal = onlineTarget.getInventory().getItem(ConfigQC.hotbarJournalSlot);
						if (JournalBuilder.ITEM_TYPE.equals(Mat.fromItem(journal).orElse(null))) {
							int heldSlot = onlineTarget.getInventory().getHeldItemSlot();
							if (heldSlot != ConfigQC.hotbarJournalSlot)
								onlineTarget.getInventory().setHeldItemSlot(ConfigQC.hotbarJournalSlot);
							sendOpenPacket(onlineTarget, true);
							if (heldSlot != ConfigQC.hotbarJournalSlot)
								onlineTarget.getInventory().setHeldItemSlot(heldSlot);
						}
					}
					// not in inventory
					else {
						try {
							ItemStack journal = new JournalBuilder(onlineTarget, user).buildItem();
							ItemStack offhand = onlineTarget.getInventory().getItemInOffHand();
							onlineTarget.getInventory().setItemInOffHand(journal);
							onlineTarget.updateInventory();
							sendOpenPacket(onlineTarget, false);
							onlineTarget.getInventory().setItemInOffHand(offhand);
							onlineTarget.updateInventory();
						} catch (Throwable exception) {
							QuestCreator.inst().getMainLogger().error("Couldn't create quest journal for " + onlineTarget.getName(), exception);
							return;
						}
					}
				});
			}
		}
		// toggle
		else {
			Runnable perform = () -> {
				UserQC.process(target.getUniqueId(), user -> {
					ToggleSetting.JOURNAL.toggle(user);
					(user.isJournalToggle() ? TextQC.messageCommandQuestcreatorJournalToggleOn : TextQC.messageCommandQuestcreatorJournalToggleOff).send(target,
							call.getSender(), silent);
				});
			};
			if (BungeeHandler.inst() != null && !target.isOnline()) {
				BungeeHandler.inst().makeSurePlayerIsOffline(target.getName(), perform,
						() -> TextQC.messageCommandQuestcreatorBungeePlayerIsntOffline.send(call.getSender()));
			} else {
				perform.run();
			}
		}
	}

	private void sendOpenPacket(Player player, boolean mainHand) {
		try {
			ReflectionObject packet = Reflection.newNmsInstance((Version.REMAPPED ? "network.protocol.game." : "") + "PacketPlayOutOpenBook",
					Reflection.getNmsEnum((Version.REMAPPED ? "world." : "") + "EnumHand").valueOf(mainHand ? "MAIN_HAND" : "OFF_HAND").justGet());
			Reflection.sendNmsPacket(player, packet.justGet());
		} catch (Throwable exception) {
			QuestCreator.inst().getMainLogger().error("Couldn't send book open packet for " + player.getName() + ", in main hand " + mainHand, exception);
		}
	}

}
