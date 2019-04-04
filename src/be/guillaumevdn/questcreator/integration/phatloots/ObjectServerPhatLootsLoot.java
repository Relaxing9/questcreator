package be.guillaumevdn.questcreator.integration.phatloots;

import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import com.codisimus.plugins.phatloots.PhatLootsAPI;

import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.TimerObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;

public class ObjectServerPhatLootsLoot extends TimerObject {

	// base
	public ObjectServerPhatLootsLoot(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationPhatLoots().OBJECT_SERVER_PHATLOOTS_LOOT, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().toPlayer();
		Block block = getLocation().getBase(leader).getBlock();
		if (PhatLootsAPI.isPhatLootChest(block)) {
			PhatLootsAPI.loot(block, leader);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
