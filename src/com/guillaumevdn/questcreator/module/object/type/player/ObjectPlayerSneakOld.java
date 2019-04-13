package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.quest.BranchProgression;
import com.guillaumevdn.questcreator.quest.ObjectProgression;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.util.Utils;

public class ObjectPlayerSneakOld extends EventObject<PlayerToggleSneakEvent> {

	// base
	private PPInteger time = addComponent(new PPInteger("time", this, "1", 1, Integer.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMESNEAKLORE.getLines()));

	public ObjectPlayerSneakOld(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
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
		progress.setGoal(getTime(quest.getLeader().toPlayer()).doubleValue());
		// initialize task
		if (currentTask == null) {
			this.currentTask = new BukkitRunnable() {
				@Override
				public void run() {
					for (Quest quest : Utils.asList(currentQuests)) {
						// check if all sneaking
						boolean allOk = true;
						Player leader = quest.getLeader().toPlayer();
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
		Player leader = quest.getLeader().toPlayer();
		if (getLocation().isValid(player, leader)) {
			if (!currentQuests.contains(quest)) {
				currentQuests.add(quest);
			}
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
