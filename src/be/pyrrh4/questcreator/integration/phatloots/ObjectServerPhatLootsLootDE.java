package be.pyrrh4.questcreator.integration.phatloots;

import org.bukkit.block.Block;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import de.articdive.phatloots.PhatLootsAPI;

public class ObjectServerPhatLootsLootDE extends AbstractTimerQuestObject {

	// base
	public ObjectServerPhatLootsLootDE(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationPhatLoots().OBJECT_SERVER_PHATLOOTS_LOOT);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		LocationSetting loc = getLoadSetting("location");
		Block block = loc.getBase(quest.getLeader().getPlayer()).getBlock();
		if (PhatLootsAPI.isPhatLootChest(block)) {
			PhatLootsAPI.loot(block, quest.getLeader().getPlayer().getPlayer());
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
