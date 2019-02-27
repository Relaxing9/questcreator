package be.pyrrh4.questcreator.integration.dungeonsxl;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.MobSetting;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import de.erethon.dungeonsxl.event.dmob.DMobDeathEvent;

public class ObjectPlayerDungeonsXLMobKill extends AbstractEventQuestObject<DMobDeathEvent> {

	// base
	public ObjectPlayerDungeonsXLMobKill(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationDungeonsXL().OBJECT_PLAYER_DUNGEONSXL_MOB_KILL, DMobDeathEvent.class);
		registerSetting(new MobSetting(this, "mob_type", false, EditorGUI.ICON_MOB, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, DMobDeathEvent event, Player player) {
		MobSetting mob = getLoadSetting("mob_type", MobSetting.class);
		if (mob.isValid(event.getDMob().getEntity(), quest.getLeader().getPlayer())) {
			progress.alterCurrent(1d);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
