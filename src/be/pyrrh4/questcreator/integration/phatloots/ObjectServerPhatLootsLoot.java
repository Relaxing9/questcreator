package be.pyrrh4.questcreator.integration.phatloots;

import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import com.codisimus.plugins.phatloots.PhatLootsAPI;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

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
		Player leader = quest.getLeader().getPlayer();
		Block block = getLocation().getBase(leader).getBlock();
		if (PhatLootsAPI.isPhatLootChest(block)) {
			PhatLootsAPI.loot(block, leader);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
