package com.guillaumevdn.questcreator.task.activator;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.element.type.container.ElementNotify;
import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.integration.citizens.object.TypePlayerCitizensNPCDialog;
import com.guillaumevdn.questcreator.integration.legacy_npc.object.TypePlayerLegacyNPCDialog;
import com.guillaumevdn.questcreator.lib.activator.ActivatorType;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypePhysical;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;
import com.guillaumevdn.questcreator.lib.element.container.ActiveDialog;
import com.guillaumevdn.questcreator.lib.goto_.GotoType;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypes;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlow;

/**
 * @author GuillaumeVDN
 */
public class DialogResetTask implements ThrowableRunnable {

	@Override
	public void run() {
		// citizens NPC dialog object
		if (QuestCreator.inst().getIntegration("Citizens").isActivated()) {
			// objects
			TypePlayerCitizensNPCDialog typeDialog = (TypePlayerCitizensNPCDialog) QuestObjectTypes.inst().valueOf("PLAYER_CITIZENS_NPC_DIALOG");
			typeDialog.current.iterate((prog, dialog, iter) -> {
				List<Player> actors = dialog.getObject().getMatchingActorsOnline(dialog.getQuest(), dialog.getBranch());
				if (!check(dialog, actors)) {
					iter.remove();
					prog.getDefault().setA(-1d);
				}
			});
		}
		// legacy NPC dialog object
		Integration integration = QuestCreator.inst().getIntegration("ProtocolLib");
		if (integration != null && integration.isActivated()) {
			// objects
			TypePlayerLegacyNPCDialog typeDialog = (TypePlayerLegacyNPCDialog) QuestObjectTypes.inst().valueOf("PLAYER_GCORE_NPC_DIALOG");
			typeDialog.current.iterate((prog, dialog, iter) -> {
				List<Player> actors = dialog.getObject().getMatchingActorsOnline(dialog.getQuest(), dialog.getBranch());
				if (!check(dialog, actors)) {
					iter.remove();
					prog.getDefault().setA(-1d);
				}
			});
		}
		// physical activators
		for (ActivatorType type : ActivatorTypes.inst().values()) {
			ObjectUtils.ifCanBeCasted(type, ActivatorTypePhysical.class, physical -> {
				physical.activeDialogs.forEach((player, map) -> {
					List<Player> actors = CollectionUtils.asList(player);
					map.iterate((prog, dialog, iter) -> {
						if (!check(dialog, actors)) {
							iter.remove();
						}
					});
				});
			});
		}
	}

	private boolean check(ActiveDialog dialog, List<Player> actors) {
		if (dialog.isGood(actors)) {
			return true;
		}
		// notify
		ElementNotify notify = dialog.getDialogReset().getResetNotify();
		if (notify.readContains()) {
			notify.sendAll(actors, dialog.getReplacer());
		}
		// apply goto on next attempt
		if (dialog.getQuest() != null && dialog.getResetGoto() != null && !dialog.getResetGoto().getType().equals(GotoType.NONE)) {
			QuestUtilsFlow.applyGoto(dialog.getQuest(), dialog.getBranch(), null, dialog.getResetGoto(), dialog.getBranch().getIndividual(),
					QuestStopCause.DIALOG_RESET);
		}
		// eventually cancel more stuff
		return false;
	}

}
