package be.pyrrh4.questcreator.integration.mythicmobs;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import io.lumine.xikage.mythicmobs.api.bukkit.events.MythicMobDeathEvent;

public class ObjectPlayerMythicMobsKill extends AbstractEventQuestObject<MythicMobDeathEvent> {

	// base
	public ObjectPlayerMythicMobsKill(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationMythicMobs().OBJECT_PLAYER_MYTHICMOBS_KILL, MythicMobDeathEvent.class);
		registerSetting(new SettingString("mob_id", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDLORE.getLines()));
		registerSetting(new SettingEnum<IdentificationMethod>("mob_id_method", null, true, IdentificationMethod.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDMETHODLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, MythicMobDeathEvent event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		String mobId = getSettingString("mob_id").getParsed(leader);
		IdentificationMethod mobIdMethod = getSettingEnum("mob_id_method", IdentificationMethod.class).getParsed(leader);
		LocationSetting loc = getLoadSetting("location");
		if ((mobId == null ? true : (mobIdMethod == null ? false : ((mobIdMethod.equals(IdentificationMethod.BY_FACTION) ?
				Utils.equals(event.getMob().getFaction(), mobId)
				: Utils.equals(event.getMob().getType().getInternalName(), mobId)))))
				&& loc.isValid(player, player.getLocation())) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

	// identification method
	public static enum IdentificationMethod {
		BY_NAME, BY_FACTION;
	}

}
