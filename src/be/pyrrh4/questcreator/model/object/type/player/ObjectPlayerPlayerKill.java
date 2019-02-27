package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.event.PlayerKillEvent;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

// TODO : add setting must kill by projectile (and check last damage to entities with projectiles) -> for this, create
//  a custom PyrCore event, EntityDamageEvent : getEntity(), getDamager() (can be null) and getDamagerProjectile() (can be null)
public class ObjectPlayerPlayerKill extends AbstractEventQuestObject<PlayerKillEvent> {

	// base
	public ObjectPlayerPlayerKill(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_PLAYER_KILL, PlayerKillEvent.class);
		registerSetting(new SettingString("player_name", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PLAYERNAMELORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerKillEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		String playerName = getSettingString("player_name").getParsed(quest.getLeader().getPlayer());
		if (loc.isValid(player, player.getLocation()) && (playerName == null ? true : event.getKilled().getName().equals(playerName))) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
