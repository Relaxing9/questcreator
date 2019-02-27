package be.pyrrh4.questcreator.integration.phatloots;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import de.articdive.phatloots.events.PlayerLootEvent;

public class ObjectPlayerPhatlootsLootDE extends AbstractEventQuestObject<PlayerLootEvent> {

	// base
	public ObjectPlayerPhatlootsLootDE(Loadable<?> parent, String id) {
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
		LocationSetting loc = getLoadSetting("location");
		Block block = event.getChest().getBlock();
		QuestCreator.inst().advancedDebug("PLAYER_PHATLOOTS_LOOT, block " + Utils.serializeWXYZLocation(block.getLocation()) + ", location ok " + loc.isValid(player, block.getLocation()));
		if (loc.isValid(player, block.getLocation())) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
