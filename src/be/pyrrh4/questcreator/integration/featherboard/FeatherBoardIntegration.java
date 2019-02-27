package be.pyrrh4.questcreator.integration.featherboard;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import be.maximvdw.featherboard.api.FeatherBoardAPI;
import be.pyrrh4.pyrcore.lib.integration.PluginIntegration;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;

public class FeatherBoardIntegration extends PluginIntegration implements Listener {

	// base
	public FeatherBoardIntegration(String pluginName) {
		super(pluginName);
	}

	// overriden
	@Override
	public void enable() {
		// register
		QuestCreator.inst().setIntegrationFeatherBoard(this);
		// events
		Bukkit.getPluginManager().registerEvents(this, QuestCreator.inst());
	}

	@Override
	public void disable() {
		// unregister
		QuestCreator.inst().setIntegrationFeatherBoard(null);
		// events
		HandlerList.unregisterAll(this);
		// restore toggles
		for (Player player : Utils.getOnlinePlayers()) {
			restore(player);
		}
	}

	// quit event, restore toggle
	@EventHandler
	public void event(PlayerQuitEvent event) {
		restore(event.getPlayer());
	}

	// methods
	private Map<Player, Boolean> toggle = new HashMap<Player, Boolean>();

	public void saveClose(Player player) {
		boolean toggled = FeatherBoardAPI.isToggled(player);
		toggle.put(player, toggled);
		if (toggled) {
			FeatherBoardAPI.toggle(player, false);
		}
	}

	public void restore(Player player) {
		if (toggle.containsKey(player)) {
			if (toggle.remove(player) && !FeatherBoardAPI.isToggled(player)) {
				FeatherBoardAPI.toggle(player, true);
			}
		}
	}

}
