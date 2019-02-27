package be.pyrrh4.questcreator.integration.magic;

import org.bukkit.entity.Player;

import com.elmakers.mine.bukkit.api.event.MagicMobDeathEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerMagicMobKill extends AbstractEventQuestObject<MagicMobDeathEvent> {

	// base
	public ObjectPlayerMagicMobKill(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationMagic().OBJECT_PLAYER_MAGIC_MOB_KILL, MagicMobDeathEvent.class);
		registerSetting(new SettingString("mob_id", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICMOBIDLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, MagicMobDeathEvent event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		String mobId = getSettingString("mob_id").getParsed(leader);
		LocationSetting loc = getLoadSetting("location");
		if ((mobId == null ? true : mobId.equals(event.getEntityData().getKey())) && loc.isValid(player, player.getLocation())) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
