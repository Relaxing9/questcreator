package be.pyrrh4.questcreator.integration.phatloots;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import com.codisimus.plugins.phatloots.events.PlayerLootEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerPhatlootsLoot extends AbstractEventQuestObject<PlayerLootEvent> {

	// base
	public ObjectPlayerPhatlootsLoot(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationPhatLoots().OBJECT_PLAYER_PHATLOOTS_LOOT, PlayerLootEvent.class);
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerLootEvent event, Player player) {
		Block block = event.getChest().getBlock();
		LocationSetting loc = getLoadSetting("location");
		if (loc.isValid(player, block.getLocation())) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
