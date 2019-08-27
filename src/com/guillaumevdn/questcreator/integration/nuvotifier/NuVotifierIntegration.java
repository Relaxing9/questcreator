package com.guillaumevdn.questcreator.integration.nuvotifier;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;
import com.vexsoftware.votifier.model.VotifierEvent;

public class NuVotifierIntegration extends PluginIntegration implements Listener {

	// base
	public QObjectType OBJECT_PLAYER_NUVOTIFIER_VOTE = null;

	public NuVotifierIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// object types
		OBJECT_PLAYER_NUVOTIFIER_VOTE = QObjectType.registerType("PLAYER_NUVOTIFIER_VOTE", ObjectPlayerNuvotifierVote.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "NuVotifier");
		// register
		QuestCreator.inst().setIntegrationNuVotifier(this);
		// events
		Bukkit.getPluginManager().registerEvents(this, QuestCreator.inst());
	}

	@Override
	public void disable() {
		// object types
		OBJECT_PLAYER_NUVOTIFIER_VOTE = OBJECT_PLAYER_NUVOTIFIER_VOTE.unregister();
		// unregister
		QuestCreator.inst().setIntegrationNuVotifier(null);
		// events
		HandlerList.unregisterAll(this);
	}

	// quit event, restore toggle
	@EventHandler
	public void event(VotifierEvent event) {
		Player player = Utils.getPlayer(event.getVote().getUsername());
		if (player != null) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, player, null);
		}
	}

}
