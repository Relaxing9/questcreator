package com.guillaumevdn.questcreator.integration.heroes;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import com.gmail.nossr50.util.scoreboards.ScoreboardManager;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;

public class HeroesIntegration extends PluginIntegration implements Listener {

	// base
	public ConditionType CONDITION_HEROES_CLASS_LEVEL = null;
	public ConditionType CONDITION_HEROES_SKILL_LEVEL = null;
	public QObjectType OBJECT_SERVER_HEROES_XP_CHANGE = null;

	public HeroesIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// condition types
		CONDITION_HEROES_CLASS_LEVEL = ConditionType.registerType("HEROES_CLASS_LEVEL", ConditionHeroesClassLevel.class, false, "Heroes");
		CONDITION_HEROES_SKILL_LEVEL = ConditionType.registerType("HEROES_SKILL_LEVEL", ConditionHeroesSkill.class, false, "Heroes");
		// object types
		OBJECT_SERVER_HEROES_XP_CHANGE = QObjectType.registerType("SERVER_HEROES_XP_CHANGE", ObjectServerHeroesXpChange.class, Category.SERVER, CPLocation.Need.USELESS, "Heroes");
		// register
		QuestCreator.inst().setIntegrationHeroes(this);
		// events
		Bukkit.getPluginManager().registerEvents(this, QuestCreator.inst());
	}

	@Override
	public void disable() {
		// condition types
		CONDITION_HEROES_CLASS_LEVEL = CONDITION_HEROES_CLASS_LEVEL.unregister();
		CONDITION_HEROES_SKILL_LEVEL = CONDITION_HEROES_SKILL_LEVEL.unregister();
		// object types
		OBJECT_SERVER_HEROES_XP_CHANGE = OBJECT_SERVER_HEROES_XP_CHANGE.unregister();
		// unregister
		QuestCreator.inst().setIntegrationHeroes(null);
		// events
		HandlerList.unregisterAll(this);
	}

	// quit event, restore toggle
	@EventHandler
	public void event(PlayerQuitEvent event) {
		restore(event.getPlayer());
	}

	// methods
	private Map<Player, Boolean> toggle = new HashMap<Player, Boolean>();

	public void saveClose(Player player) {
		boolean toggled = ScoreboardManager.isBoardShown(player.getName());
		toggle.put(player, toggled);
		if (toggled) {
			ScoreboardManager.clearBoard(player.getName());
		}
	}

	public void restore(Player player) {
		if (toggle.containsKey(player)) {
			if (toggle.remove(player) && !ScoreboardManager.isBoardShown(player.getName())) {
				ScoreboardManager.enablePlayerStatsScoreboard(player);
			}
		}
	}

}
