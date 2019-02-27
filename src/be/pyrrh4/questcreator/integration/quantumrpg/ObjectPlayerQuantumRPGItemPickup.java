package be.pyrrh4.questcreator.integration.quantumrpg;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import su.nightexpress.quantumrpg.api.events.QuantumEntityItemPickupEvent;
import su.nightexpress.quantumrpg.modules.EModule;

public class ObjectPlayerQuantumRPGItemPickup extends AbstractEventQuestObject<QuantumEntityItemPickupEvent > {

	// base
	public ObjectPlayerQuantumRPGItemPickup(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationQuantumRPG().OBJECT_PLAYER_QUANTUMRPG_ITEM_PICKUP, QuantumEntityItemPickupEvent.class);
		registerSetting(new SettingEnum<EModule>("module", null, true, EModule.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGMODULELORE.getLines()));
		registerSetting(new SettingString("item_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, QuantumEntityItemPickupEvent event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		EModule module = getSettingEnum("module", EModule.class).getParsed(leader);
		String itemName = getSettingString("item_name").getParsed(leader);
		if ((module != null ? module.equals(event.getModule()) : true)) {
			if (itemName != null) {
				if (event.getItem().getItemMeta().getDisplayName().equals(itemName)) {
					progress.alterCurrent(event.getItem().getAmount());
				}
			} else {
				progress.alterCurrent(event.getItem().getAmount());
			}
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
