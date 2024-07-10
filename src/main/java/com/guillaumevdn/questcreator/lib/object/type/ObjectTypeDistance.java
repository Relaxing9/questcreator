package com.guillaumevdn.questcreator.lib.object.type;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public interface ObjectTypeDistance {

	public double getRemainingDistance(Quest quest, Branch branch, ElementQuestObject object, RWDoublePair progression, List<UUID> players,
			List<Player> playersOnline);

}
