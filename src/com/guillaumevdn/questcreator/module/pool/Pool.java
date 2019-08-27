package com.guillaumevdn.questcreator.module.pool;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.util.Pair;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.PoolData;
import com.guillaumevdn.questcreator.data.PoolDataFrame;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.StopCause;
import com.guillaumevdn.questcreator.module.pool.timeframe.Period;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrame;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.parseable.list.LPPoolQuest;
import com.guillaumevdn.questcreator.util.parseable.list.LPTimeFrame;

public class Pool extends ContainerParseable {

	// base
	private LPTimeFrame timeFrames = addComponent(new LPTimeFrame("time_frames", this, false, 0, EditorGUI.ICON_TIME, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_TIMEFRAMESLORE.getLines()));
	private PPEnum<StartType> startType = addComponent(new PPEnum<StartType>("start_type", this, StartType.IN_ORDER.name(), StartType.class, "pool start type", false, 1, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STARTTYPELORE.getLines()));
	private PPInteger activeAmount = addComponent(new PPInteger("active_amount", this, "1", 1, Integer.MAX_VALUE, false, 4, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_ACTIVEAMOUNTLORE.getLines()));
	private LPPoolQuest quests = addComponent(new LPPoolQuest("quests", this, true, 3, EditorGUI.ICON_QUEST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTSLORE.getLines()));

	public Pool(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "pool", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public LPTimeFrame getTimeFrames() {
		return timeFrames;
	}

	public PPEnum<StartType> getStartType() {
		return startType;
	}

	public StartType getStartType(Player parser) {
		return startType.getParsedValue(parser);
	}

	public PPInteger getActiveAmount() {
		return activeAmount;
	}

	public Integer getActiveAmount(Player parser) {
		return activeAmount.getParsedValue(parser);
	}

	public LPPoolQuest getQuests() {
		return quests;
	}

	// methods
	public Pair<TimeFrame, Period> getFirstCurrentPeriod(Player parser) {
		for (TimeFrame frame : timeFrames.getElements().values()) {
			Period period = frame.getPeriod(parser);
			if (period != null) {
				return new Pair<TimeFrame, Period>(frame, period);
			}
		}
		return null;
	}

	public static enum AttemptResult {
		SUCCESS, NO_TIME_FRAME, ALREADY_DONE_FOR_TIME_FRAME, INVALID
	}

	/**
	 * Attempt to process the pool for a player, for the current time frame
	 * @param player the player to attempt starting
	 * @return a result depending on the attempt
	 */
	public AttemptResult attemptProcess(Player player) {
		// user isn't loaded
		QCUser user = QCUser.get(player);
		if (user == null) {
			return AttemptResult.INVALID;
		}
		// try to parse everything
		Integer activeAmount = getActiveAmount(player);
		StartType startType = getStartType(player);
		if (activeAmount == null || startType == null) {
			return AttemptResult.INVALID;
		}
		// get the current time frame and period
		Pair<TimeFrame, Period> currentPeriod = getFirstCurrentPeriod(player);
		if (currentPeriod == null) {
			return AttemptResult.NO_TIME_FRAME;
		}
		// we already tried with this pool successfully before in this period
		PoolData poolData = user.getPoolData(getId());
		if (poolData == null) poolData = new PoolData(getId());
		PoolDataFrame poolDataFrame = poolData.getFrame(currentPeriod.getA().getId());
		if (poolDataFrame != null && poolDataFrame.getLastPeriod() != null && poolDataFrame.getLastPeriod().isStartClose(currentPeriod.getB())) {
			return AttemptResult.ALREADY_DONE_FOR_TIME_FRAME;
		}
		// update time frame in data
		if (poolDataFrame == null) {
			poolData.setFrame(currentPeriod.getA().getId(), poolDataFrame = new PoolDataFrame(currentPeriod.getA().getId(), currentPeriod.getB()));
		} else {
			poolDataFrame.setLastPeriod(currentPeriod.getB());
		}
		// force stop and reset quests
		for (PoolQuest poolQuest : quests.getElements().values()) {
			if (poolQuest.getForceStop(player)) {
				Quest q = QuestCreator.inst().getData().getQuests().getElement(user.getInfo(), poolQuest.getId());
				if (q != null) {
					q.stop(StopCause.POOL_CANCEL, false, false, true);
				}
			}
			if (poolQuest.getForceReset(player)) {
				user.removeQuestHistory(poolQuest.getId(), false);// will be pushed below, don't push here
			}
		}
		//Bukkit.getLogger().info("Checking pool " + getId());
		//Bukkit.getLogger().info("-Active amount " + activeAmount);
		// find quests in progress
		List<String> remaining = Utils.asList(quests.getElements().keySet());
		QuestCreator.inst().getModuleManager().sortByRegistrationOrder(remaining);
		List<String> active = new ArrayList<String>();
		UserInfo info = new UserInfo(player);
		for (String modelId : remaining) {
			if (QuestCreator.inst().getData().getQuests().getElement(info, modelId) != null) {
				active.add(modelId);
			}
		}
		//Bukkit.getLogger().info("-In progress : " + active);
		// select quests
		//Bukkit.getLogger().info("-Starting loop");
		while (!remaining.isEmpty() && active.size() < activeAmount) {
			//Bukkit.getLogger().info("--Remaining " + remaining);
			//Bukkit.getLogger().info("--Active " + active);
			//Bukkit.getLogger().info("--Active size " + active.size() + " < " + activeAmount);
			// select quest
			String questId = startType.equals(StartType.IN_ORDER) ? remaining.remove(0) : remaining.remove(Utils.random(remaining.size()));
			PoolQuest quest = quests.getElements().get(questId);
			//Bukkit.getLogger().info("--Quest " + questId + " was selected");
			if (quest == null) continue;
			//Bukkit.getLogger().info("--Quest exists");
			// stop
			if (quest.getStop(player)) {
				Quest q = QuestCreator.inst().getData().getQuests().getElement(info, questId);
				if (q != null) {
					//Bukkit.getLogger().info("--Already active, stopping it");
					q.stop(StopCause.POOL_CANCEL, false, false, true);
				}
			}
			// reset
			if (quest.getReset(player)) {
				//Bukkit.getLogger().info("--Resetting it");
				user.removeQuestHistory(questId, false);// will be pushed below, don't push here
			}
			// set tokens
			Integer tokens = quest.getTokens(player);
			//Bukkit.getLogger().info("--Add tokens");
			if (tokens != null) {
				active.add(questId);
				poolDataFrame.setTokens(questId, tokens);
			}
		}
		// update history (so also push the user data)
		user.updatePoolData(getId(), poolData);
		// log
		QuestCreator.inst().pluginLog(null, "player " + player.getName(), null, null, getId(), "Processed pool tokens = " + poolDataFrame.getTokens());
		// done
		return AttemptResult.SUCCESS;
	}

	// clone
	protected Pool() {
	}

	@Override
	public Pool clone() {
		return (Pool) super.clone();
	}

}
