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
import su.nightexpress.quantumrpg.modules.identify.events.QuantumPlayerIdentifyItemEvent;

public class ObjectPlayerQuantumRPGItemIdentify extends AbstractEventQuestObject<QuantumPlayerIdentifyItemEvent> {

	// base
	public ObjectPlayerQuantumRPGItemIdentify(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationQuantumRPG().OBJECT_PLAYER_QUANTUMRPG_ITEM_IDENTIFY, QuantumPlayerIdentifyItemEvent.class);
		registerSetting(new SettingString("tome_id", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGTOMEIDLORE.getLines()));
		registerSetting(new SettingString("item_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, QuantumPlayerIdentifyItemEvent event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		String tomeId = getSettingString("tome_id").getParsed(leader);
		String itemName = getSettingString("item_name").getParsed(leader);
		if ((tomeId != null ? tomeId.equals(event.getTome().getId()) : true)) {
			if (itemName != null) {
				if (event.getResult().getItemMeta().getDisplayName().equals(itemName)) {
					progress.alterCurrent(event.getResult().getAmount());
				}
			} else {
				progress.alterCurrent(event.getResult().getAmount());
			}
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
