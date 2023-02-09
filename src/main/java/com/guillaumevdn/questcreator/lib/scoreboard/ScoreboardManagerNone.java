package com.guillaumevdn.questcreator.lib.scoreboard;

import java.util.function.Consumer;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.scoreboard.ScoreboardBuilder;

/**
 * @author GuillaumeVDN
 */
public final class ScoreboardManagerNone extends ScoreboardManager {

	public ScoreboardManagerNone() {
		super(ScoreboardMode.NONE);
	}

	// ----- do
	@Override
	public void enable() {
	}

	@Override
	public void disable() {
	}

	@Override
	public void start(Player player) {
	}

	@Override
	public void stop(Player player) {
	}

	@Override
	public void update(Player player) {
	}

	@Override
	public Consumer<ScoreboardBuilder> buildUpdater(Player player) {
		return null;
	}

}
