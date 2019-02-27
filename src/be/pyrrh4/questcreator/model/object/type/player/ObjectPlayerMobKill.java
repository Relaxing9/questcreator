package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDeathEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.MobSetting;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

// TODO : add setting must kill by projectile (and check last damage to entities with projectiles)
public class ObjectPlayerMobKill extends AbstractEventQuestObject<EntityDeathEvent> {

	// base
	public ObjectPlayerMobKill(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_MOB_KILL, EntityDeathEvent.class);
		registerSetting(new MobSetting(this, "mob", false, EditorGUI.ICON_MOB, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, EntityDeathEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		MobSetting mob = getLoadSetting("mob");
		if (loc.isValid(player, event.getEntity().getLocation()) && mob.isValid(event.getEntity(), quest.getLeader().getPlayer())) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
