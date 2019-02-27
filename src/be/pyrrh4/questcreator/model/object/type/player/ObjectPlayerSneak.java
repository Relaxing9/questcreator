package be.pyrrh4.questcreator.model.object.type.player;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerSneak extends AbstractEventQuestObject<PlayerToggleSneakEvent> {

	// base
	public ObjectPlayerSneak(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_SNEAK, PlayerToggleSneakEvent.class);
		registerSetting(new SettingInteger("time", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMESNEAKLORE.getLines()));
	}

	// settings
	private transient BukkitTask currentTask = null;
	private transient List<Quest> currentQuests = new ArrayList<Quest>();

	// methods
	@Override
	public void initialize(Quest quest, final BranchProgression initializedBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("time").getParsed(quest.getLeader().getPlayer()));
		// initialize task
		if (currentTask == null) {
			final LocationSetting loc = getLoadSetting("location");
			this.currentTask = new BukkitRunnable() {
				@Override
				public void run() {
					for (Quest quest : Utils.asList(currentQuests)) {
						// check if all sneaking
						boolean allOk = true;
						for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
							if (!pl.isSneaking() || !loc.isValid(pl, pl.getLocation())) {
								allOk = false;
								break;
							}
						}
						// not sneaking
						ObjectProgression progress = initializedBranch.getObjectProgression(getId());
						if (!allOk) {
							progress.setCurrent(0D);
							currentQuests.remove(quest);
							continue;
						}
						// add progress
						progress.alterCurrent(1D);// so if it's complete, on the next call of quest.check(), this object will be considered as completed
					}
				}
			}.runTaskTimerAsynchronously(QuestCreator.inst(), 20L, 20L);
		}
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerToggleSneakEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		if (loc.isValid(player, player.getLocation())) {
			if (!currentQuests.contains(quest)) {
				currentQuests.add(quest);
			}
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
