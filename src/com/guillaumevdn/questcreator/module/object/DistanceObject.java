package com.guillaumevdn.questcreator.module.object;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.module.quest.Quest;

public interface DistanceObject {

	public double getDistance(Quest quest, List<Player> affected);

}
