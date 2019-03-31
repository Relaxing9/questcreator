package be.pyrrh4.questcreator.module.object.type.player;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.object.EventObject;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerSneak extends EventObject<PlayerToggleSneakEvent> {

	// base
	private PPInteger time = addComponent(new PPInteger("time", this, "1", 1, Integer.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMESNEAKLORE.getLines()));

	public ObjectPlayerSneak(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_SNEAK, PlayerToggleSneakEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getTime() {
		return time;
	}

	public Integer getTime(Player parser) {
		return time.getParsedValue(parser);
	}

	// methods
	private transient BukkitTask currentTask = null;
	private transient List<Quest> currentQuests = new ArrayList<Quest>();

	@Override
	public void initialize(Quest quest, final BranchProgression initializedBranch, ObjectProgression progress) {
		progress.setGoal(getTime(quest.getLeader().getPlayer()).doubleValue());
		// initialize task
		if (currentTask == null) {
			this.currentTask = new BukkitRunnable() {
				@Override
				public void run() {
					for (Quest quest : Utils.asList(currentQuests)) {
						// check if all sneaking
						boolean allOk = true;
						Player leader = quest.getLeader().getPlayer();
						for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
							if (!pl.isSneaking() || !getLocation().isValid(pl, leader)) {
								allOk = false;
								break;
							}
						}
						// not sneaking
						ObjectProgression progress = initializedBranch.getActiveObject().getObjectProgression().get(getId());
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
		Player leader = quest.getLeader().getPlayer();
		if (getLocation().isValid(player, leader)) {
			if (!currentQuests.contains(quest)) {
				currentQuests.add(quest);
			}
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
