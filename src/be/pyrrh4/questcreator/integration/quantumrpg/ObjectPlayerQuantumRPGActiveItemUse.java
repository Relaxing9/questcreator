package be.pyrrh4.questcreator.integration.quantumrpg;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import su.nightexpress.quantumrpg.modules.active_items.events.QuantumPlayerActiveItemUseEvent;

public class ObjectPlayerQuantumRPGActiveItemUse extends AbstractEventQuestObject<QuantumPlayerActiveItemUseEvent> {

	// base
	public ObjectPlayerQuantumRPGActiveItemUse(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationQuantumRPG().OBJECT_PLAYER_QUANTUMRPG_ACTIVE_ITEM_USE, QuantumPlayerActiveItemUseEvent .class);
		registerSetting(new SettingString("item_id", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMIDLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, QuantumPlayerActiveItemUseEvent  event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		String itemId = getSettingString("item_id").getParsed(leader);
		if (itemId != null ? event.getActiveItem().getId().equals(itemId) : true) {
			progress.alterCurrent(event.getItem().getAmount());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
