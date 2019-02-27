package be.pyrrh4.questcreator.integration.quantumrpg;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;
import su.nightexpress.quantumrpg.api.events.QuantumEntityItemPickupEvent;
import su.nightexpress.quantumrpg.modules.customitems.events.QuantumPlayerCustomItemUseEvent;

public class QuantumRPGEvents implements Listener {

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void event(QuantumEntityItemPickupEvent event) {
		if (Utils.instanceOf(event.getEntity(), Player.class)) {
			QuestCreator.inst().getQuestManager().check(event, (Player) event.getEntity());
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void event(QuantumPlayerCustomItemUseEvent event) {
		QuestCreator.inst().getQuestManager().check(event, event.getPlayer());
	}

}
