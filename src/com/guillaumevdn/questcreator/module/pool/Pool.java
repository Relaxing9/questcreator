package com.guillaumevdn.questcreator.module.pool;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.StopCause;
import com.guillaumevdn.questcreator.module.group.Group;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.pool.timeframe.Period;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrame;
import com.guillaumevdn.questcreator.quest.QuestManager.StartStatus;
import com.guillaumevdn.questcreator.util.parseable.list.LPTimeFrame;

// TODO : for quest models list, do a PPModelList, and in the selection GUI, add both single models and groups
public class Pool extends ContainerParseable {

	// base
	private LPTimeFrame timeFrames = addComponent(new LPTimeFrame("time_frames", this, false, 0, EditorGUI.ICON_TIME, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_TIMEFRAMESLORE.getLines()));
	private PPStringList stopQuests = addComponent(new PPStringList("stop_quests", this, null, false, 1, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STOPQUESTSLORE.getLines()));
	private PPStringList resetQuests = addComponent(new PPStringList("reset_quests", this, null, false, 2, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_RESETQUESTSLORE.getLines()));
	private PPEnum<StartType> startType = addComponent(new PPEnum<StartType>("start_type", this, StartType.IN_ORDER.name(), StartType.class, "pool start type", false, 3, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STARTTYPELORE.getLines()));
	private PPInteger activeAmount = addComponent(new PPInteger("active_amount", this, "1", 1, Integer.MAX_VALUE, false, 4, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_ACTIVEAMOUNTLORE.getLines()));
	private PPStringList startQuests = addComponent(new PPStringList("start_quests", this, null, false, 5, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STARTQUESTSLORE.getLines()));

	public Pool(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "quest pool", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public LPTimeFrame getTimeFrames() {
		return timeFrames;
	}

	public PPStringList getStopQuests() {
		return stopQuests;
	}

	public List<Model> getStopQuests(Player parser) {
		List<String> rawList = stopQuests.getParsedValue(parser);
		if (rawList == null) {
			return null;
		}
		List<Model> result = new ArrayList<Model>();
		for (String raw : rawList) {
			if (raw.toLowerCase().startsWith("group:")) {// group
				Group group = QuestCreator.inst().getModuleManager().getGroup(raw.substring("group:".length()));
				if (group != null) {
					List<String> groupQuests = group.getQuests(parser);
					if (groupQuests == null) continue;
					// check group quests
					for (String groupQuest : groupQuests) {
						Model model = QuestCreator.inst().getModuleManager().getModel(groupQuest);
						if (model != null) {
							result.add(model);
						}
					}
				}
			} else {// regular quest
				Model model = QuestCreator.inst().getModuleManager().getModel(raw);
				if (model != null) {
					result.add(model);
				}
			}
		}
		return result;
	}

	public PPStringList getResetQuests() {
		return resetQuests;
	}

	public List<Model> getResetQuests(Player parser) {
		List<String> rawList = resetQuests.getParsedValue(parser);
		if (rawList == null) {
			return null;
		}
		List<Model> result = new ArrayList<Model>();
		for (String raw : rawList) {
			if (raw.toLowerCase().startsWith("group:")) {// group
				Group group = QuestCreator.inst().getModuleManager().getGroup(raw.substring("group:".length()));
				if (group != null) {
					List<String> groupQuests = group.getQuests(parser);
					if (groupQuests == null) continue;
					// check group quests
					for (String groupQuest : groupQuests) {
						Model model = QuestCreator.inst().getModuleManager().getModel(groupQuest);
						if (model != null) {
							result.add(model);
						}
					}
				}
			} else {// regular quest
				Model model = QuestCreator.inst().getModuleManager().getModel(raw);
				if (model != null) {
					result.add(model);
				}
			}
		}
		return result;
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

	public PPStringList getStartQuests() {
		return startQuests;
	}

	public List<Model> getStartQuests(Player parser) {
		List<String> rawList = startQuests.getParsedValue(parser);
		if (rawList == null) {
			return null;
		}
		List<Model> result = new ArrayList<Model>();
		for (String raw : rawList) {
			if (raw.toLowerCase().startsWith("group:")) {// group
				Group group = QuestCreator.inst().getModuleManager().getGroup(raw.substring("group:".length()));
				if (group != null) {
					List<String> groupQuests = group.getQuests(parser);
					if (groupQuests == null) continue;
					// check group quests
					for (String groupQuest : groupQuests) {
						Model model = QuestCreator.inst().getModuleManager().getModel(groupQuest);
						if (model != null) {
							result.add(model);
						}
					}
				}
			} else {// regular quest
				Model model = QuestCreator.inst().getModuleManager().getModel(raw);
				if (model != null) {
					result.add(model);
				}
			}
		}
		return result;
	}

	// methods
	public static enum AttemptResult {
		SUCCESS, NO_TIME_FRAME, ALREADY_DONE_FOR_TIME_FRAME, INVALID
	}

	/**
	 * Attempt to start the pool for a player, for the current time frame
	 * @param player the player to attempt starting
	 * @return a result depending on the attempt
	 */
	public AttemptResult attemptStart(Player player) {
		Bukkit.getLogger().info("Pool " + getId() + " for " + player.getName());
		// try to parse everything
		Integer activeAmount = getActiveAmount(player);
		StartType startType = getStartType(player);
		if (activeAmount == null || startType == null) {
			Bukkit.getLogger().info("-invalid settings");
			return AttemptResult.INVALID;
		}
		// get the current time frame and period
		TimeFrame timeFrame = null;
		Period timeFramePeriod = null;
		for (TimeFrame frame : timeFrames.getElements().values()) {
			Period framePeriod = frame.getPeriod(player);
			if (framePeriod != null) {
				timeFrame = frame;
				timeFramePeriod = framePeriod;
				break;
			}
		}
		// none found
		if (timeFrame == null) {
			Bukkit.getLogger().info("- no time frame");
			return AttemptResult.NO_TIME_FRAME;
		}
		// we already tried with this pool successfully before in this period
		QCUser user = QCUser.get(player);
		PoolHistory history = user.getPoolHistory(getId());
		if (history == null) history = new PoolHistory(getId());
		if (history.isLastPeriod(timeFrame.getId(), timeFramePeriod)) {
			Bukkit.getLogger().info("-already tried this time frame");
			return AttemptResult.ALREADY_DONE_FOR_TIME_FRAME;
		}
		// stop quests
		List<Model> stopQuests = getStopQuests(player);
		if (stopQuests != null) {
			for (Model model : stopQuests) {
				Quest quest = QuestCreator.inst().getData().getQuests().getElement(user.getInfo(), model.getId());
				if (quest != null) {
					quest.stop(StopCause.POOL_CANCEL, false, false, true);
				}
			}
		}
		// reset quests
		List<Model> resetQuests = getResetQuests(player);
		if (resetQuests != null) {
			int count = 0;
			for (Model model : resetQuests) {
				count += user.removeQuestHistory(model.getId(), false);
			}
			if (count > 0) {
				user.pushAsync();
			}
		}
		// get quests already active
		List<Model> remainingStartQuests = getStartQuests(player);
		if (remainingStartQuests == null) remainingStartQuests = new ArrayList<Model>();
		List<Model> active = new ArrayList<Model>();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(user.getInfo())) {
			if (remainingStartQuests.contains(quest.getModel())) {
				active.add(quest.getModel());
				remainingStartQuests.remove(quest.getModel());
			}
		}
		Bukkit.getLogger().info("Stopped " + stopQuests + ", reset " + resetQuests + ", remaining " + remainingStartQuests + ", active " + active);
		// attempt to start more quests
		while (!remainingStartQuests.isEmpty() && active.size() < activeAmount) {
			// get next model to attempt
			Model next = startType.equals(StartType.IN_ORDER) ? remainingStartQuests.remove(0) : remainingStartQuests.remove(Utils.random(remainingStartQuests.size()));
			StartStatus result = QuestCreator.inst().getQuestManager().attemptQuestAwaiting(next, StartCause.POOL_START, player, null);
			Bukkit.getLogger().info("-activeAmount " + activeAmount + ", active " + active.size() + ", remaining " + remainingStartQuests + ", next " + next + ", result " + result + ", qc user completions " + user.getQuestHistorySize(next.getId()));
			if (result.equals(StartStatus.STARTED)) {
				active.add(next);
			}
		}
		// add to history
		history.setLastPeriod(timeFrame.getId(), timeFramePeriod);
		user.updatePoolHistory(getId(), history);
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
