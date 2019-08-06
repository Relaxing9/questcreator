package com.guillaumevdn.questcreator.integration.votingplugin;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import com.Ben12345rocks.VotingPlugin.Events.PlayerVoteEvent;
import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

public class VotingPluginIntegration extends PluginIntegration implements Listener {

	// base
	public QObjectType OBJECT_PLAYER_VOTINGPLUGIN_VOTE = null;

	public VotingPluginIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// object types
		OBJECT_PLAYER_VOTINGPLUGIN_VOTE = QObjectType.registerType("PLAYER_VOTINGPLUGIN_VOTE", ObjectPlayerVotingpluginVote.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "VotingPlugin");
		// register
		QuestCreator.inst().setIntegrationVotingPlugin(this);
		// events
		Bukkit.getPluginManager().registerEvents(this, QuestCreator.inst());
	}

	@Override
	public void disable() {
		// object types
		OBJECT_PLAYER_VOTINGPLUGIN_VOTE = OBJECT_PLAYER_VOTINGPLUGIN_VOTE.unregister();
		// unregister
		QuestCreator.inst().setIntegrationVotingPlugin(null);
		// events
		HandlerList.unregisterAll(this);
	}

	// quit event, restore toggle
	@EventHandler
	public void event(PlayerVoteEvent event) {
		Player player = Utils.getPlayer(event.getPlayer());
		if (player != null) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, player, null);
		}
	}

}
