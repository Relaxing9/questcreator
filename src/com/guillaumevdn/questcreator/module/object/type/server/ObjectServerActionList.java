package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.Replacer;
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.messenger.Title;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.versioncompat.particle.ParticleManager;
import com.guillaumevdn.gcore.lib.versioncompat.sound.Sound;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.model.Branch;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerCommandsPerform.ExecutionType;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerActionList extends TimerObject {

	// base
	private PPStringList actions = addComponent(new PPStringList("actions", this, Utils.emptyList(), true, SETTINGS_SLOT_START, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ACTIONSLORE.getLines()));

	public ObjectServerActionList(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_ACTION_LIST, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPStringList getActions() {
		return actions;
	}

	public List<String> getActions(Player parser) {
		return actions.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
		List<String> actions = getActions(quest.getLeader().toPlayer());
		int goal = actions.size();
		if (goal != 0) {
			String last = actions.get(goal - 1);
			if (last.toUpperCase().startsWith("WAIT")) {// because we increment the index at the beginning, before starting the actions, and Quest checks if progress is complete before calling progressInner
				++goal;
			}
		}
		progress.setGoal(goal);
	}

	private transient Map<Quest, Long> waitingEnd = new HashMap<Quest, Long>();
	private transient Map<Quest, Object[]> messageReplacers = new HashMap<Quest, Object[]>();

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		// must wait
		if (waitingEnd.containsKey(quest)) {
			if (System.currentTimeMillis() < waitingEnd.get(quest)) {
				return BranchProgressAttemptResult.NONE;
			} else {
				waitingEnd.remove(quest);
			}
		}
		// complete
		Player leader = quest.getLeader().toPlayer();
		List<String> rawActions = getActions(leader);
		int index = (int) progress.getCurrent();
		if (index >= rawActions.size()) {
			progress.setCurrent(progress.getGoal());
			return BranchProgressAttemptResult.COMPLETE;
		}
		// next action
		progress.alterCurrent(1D);// increment index
		String rawAction = rawActions.get(index);
		try {
			// invalid action, skip it
			int spaceIndex = rawAction.indexOf(' ');
			if (spaceIndex == -1) {
				++index;
				QuestCreator.inst().error("Unknown action type for '" + rawAction + "' for object " + getId() + " of branch " + activeBranch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().toPlayer().getName() + ")");
				return BranchProgressAttemptResult.NONE;
			}
			// decode
			String action = rawAction.substring(0, spaceIndex).toUpperCase();
			String parameters = rawAction.substring(spaceIndex + 1);// + 1 for the space separating action and parameters
			// action 'WAIT [seconds]'
			if (action.equals("WAIT")) {
				int waitingSeconds = Integer.parseInt(parameters);
				waitingEnd.put(quest, System.currentTimeMillis() + Utils.getSecondsInMillis(waitingSeconds));
				return BranchProgressAttemptResult.PROGRESS;
			}
			// action 'MESSAGE [message]'
			if (action.equals("MESSAGE")) {
				if (!messageReplacers.containsKey(quest)) messageReplacers.put(quest, quest.getMessageReplacers(true, true));
				new Text("en_US", leader == null ? parameters : Utils.fillPlaceholderAPI(leader, parameters)).send(affected, messageReplacers.get(quest));
				return progressAttempt(quest, activeBranch, progress, affectedUsers, affected).equals(BranchProgressAttemptResult.COMPLETE) ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
			}
			// action 'COMMAND [execution_type] [command]'
			if (action.equals("COMMAND")) {
				// get disallowed commands
				List<String> disallowedCommands = Utils.emptyList();
				for (String command : QuestCreator.inst().getConfiguration().getListFormatted("disallowed_server_commands_perform", disallowedCommands)) {
					disallowedCommands.add(command.toLowerCase());
				}
				// params
				String[] params = parameters.split(" ");
				ExecutionType executionType = Utils.valueOfOrNull(ExecutionType.class, params[0]);
				String command = "";
				for (int i = 1; i < params.length; ++i) command += params[i] + " ";
				// replacers
				if (!messageReplacers.containsKey(quest)) messageReplacers.put(quest, quest.getMessageReplacers(true, true));
				Replacer replacer = new Replacer(messageReplacers.get(quest));
				// perform
				if (executionType != null && command != null && !disallowedCommands.contains(command)) {
					for (Player player : affected) {
						Bukkit.dispatchCommand(executionType.equals(ExecutionType.AS_PLAYER) ? player : Bukkit.getConsoleSender(), replacer.apply(command.replace("{player}", player.getName())));
					}
				}
				// return
				return progressAttempt(quest, activeBranch, progress, affectedUsers, affected).equals(BranchProgressAttemptResult.COMPLETE) ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
			}
			// action 'TITLE [fade_in] [duration] [fade_out] [title],[subtitle]'
			if (action.equals("TITLE")) {
				if (!messageReplacers.containsKey(quest)) messageReplacers.put(quest, quest.getMessageReplacers(true, true));
				String[] params = parameters.split(" ");
				int fadeIn = Integer.parseInt(params[0]);
				int duration = Integer.parseInt(params[1]);
				int fadeOut = Integer.parseInt(params[2]);
				String title = "", subtitle = "";
				boolean next = false;
				for (int i = 3; i < params.length; ++i) {
					String word = params[i];
					if (next) {
						subtitle += word + " ";
					} else {
						if (word.contains(",")) {
							next = true;
							String[] split = word.split(",");
							title += split[0];
							subtitle = split[1] + " ";
						} else {
							title += word + " ";
						}
					}
				}
				new Title(title, subtitle, fadeIn, duration, fadeOut).send(affected, messageReplacers.get(quest));
				return progressAttempt(quest, activeBranch, progress, affectedUsers, affected).equals(BranchProgressAttemptResult.COMPLETE) ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
			}
			// action 'SOUND [type] [volume] [pitch]'
			if (action.equals("SOUND")) {
				String[] params = parameters.split(" ");
				Sound sound = Sound.from(params[0]);
				if (sound == null) {
					QuestCreator.inst().error("Skipping unknown sound " + params[0] + " for action '" + rawAction + "' for object " + getId() + " of branch " + activeBranch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().toPlayer().getName() + ")");
				} else {
					float volume = params.length > 1 ? Float.parseFloat(params[1]) : 1F;
					float pitch = params.length > 1 ? Float.parseFloat(params[2]) : 1F;
					sound.play(affected, volume, pitch);
				}
				return progressAttempt(quest, activeBranch, progress, affectedUsers, affected).equals(BranchProgressAttemptResult.COMPLETE) ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
			}
			// action 'PARTICLES [type] [amount] [quest players only] [world,x,y,z]'
			if (action.equals("PARTICLES")) {
				String[] params = parameters.split(" ");
				ParticleManager.Type particleType = ParticleManager.Type.from(params[0]);
				int amount = Integer.parseInt(params[1]);
				boolean questPlayersOnly = Boolean.parseBoolean(params[2]);
				Location location = Utils.unserializeWXYZLocation(params[3]);
				for (int i = 0; i < amount; i++) {
					ParticleManager.INSTANCE.send(particleType, location, 1.0F, 1, questPlayersOnly ? affected : location.getWorld().getPlayers());
				}
				return progressAttempt(quest, activeBranch, progress, affectedUsers, affected).equals(BranchProgressAttemptResult.COMPLETE) ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
			}
			// action 'EFFECT [type] [level] [ticks]'
			if (action.equals("EFFECT")) {
				String[] params = parameters.split(" ");
				PotionEffectType effectType = Utils.potionEffectTypeOrNull(params[0]);
				int level = Integer.parseInt(params[1]);
				int duration = Integer.parseInt(params[2]);
				PotionEffect effect = new PotionEffect(effectType, duration, level == 0 ? 0 : level - 1);
				for (Player player : affected) {
					player.addPotionEffect(effect);
				}
				return progressAttempt(quest, activeBranch, progress, affectedUsers, affected).equals(BranchProgressAttemptResult.COMPLETE) ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
			}
			// action 'OBJECT [branch id] [object id]'
			if (action.equals("OBJECT")) {
				String[] params = parameters.split(" ");
				Branch branch = quest.getModel().getBranch(params[0]);
				QObject object = branch.getObject(params[1]);
				if (!object.getType().getCategory().equals(Category.SERVER)) {
					QuestCreator.inst().error("Object '" + object.getId() + "' can't be run (not a SERVER object) for action '" + rawAction + "' for object " + getId() + " of branch " + activeBranch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().toPlayer().getName() + ")");
					return progressAttempt(quest, activeBranch, progress, affectedUsers, affected);
				}
				if (object.getType().equals(QObjectType.SERVER_ACTION_LIST)) {
					QuestCreator.inst().error("Object '" + object.getId() + "' can't be run (can't run a SERVER_ACTION_LIST in an object of same type) for action '" + rawAction + "' for object " + getId() + " of branch " + activeBranch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().toPlayer().getName() + ")");
					return progressAttempt(quest, activeBranch, progress, affectedUsers, affected);
				}
				object.progressAttempt(quest, new ActiveBranch(quest, branch, activeBranch.getIndividual()), new ObjectProgression(quest), null, null, false);
				return progressAttempt(quest, activeBranch, progress, affectedUsers, affected).equals(BranchProgressAttemptResult.COMPLETE) ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
			}
			// action 'STARTBRANCH [branch id]'
			if (action.equals("STARTBRANCH")) {
				String branchId = parameters;
				// individual branch
				UserInfo individual = activeBranch.getIndividual();
				if (individual != null) {
					Branch newBranch = quest.getValidBranch(branchId);
					ActiveBranch newBranchProgress = new ActiveBranch(quest, newBranch, individual);
					newBranchProgress.initializeActiveObject(newBranch.getStartsAt(leader));
					quest.setCurrentIndividualBranch(individual, newBranchProgress);
					QuestCreator.inst().pluginLog(quest, "for individual " + individual.toStringName(), newBranchProgress.getBranchId(), null, null, "STARTED BRANCH");
				}
				// general branch
				else {
					Branch newBranch = quest.getValidBranch(branchId);
					ActiveBranch newBranchProgress = new ActiveBranch(quest, newBranch);
					newBranchProgress.initializeActiveObject(newBranch.getStartsAt(leader));
					quest.setCurrentBranch(newBranchProgress);
					QuestCreator.inst().pluginLog(quest, null, newBranchProgress.getBranchId(), null, null, "STARTED BRANCH");
				}
				return progressAttempt(quest, activeBranch, progress, affectedUsers, affected).equals(BranchProgressAttemptResult.COMPLETE) ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
			}
			// action 'STOPBRANCH [branch id]'
			if (action.equals("STOPBRANCH")) {
				String branchId = parameters;
				// individual branch
				UserInfo individual = activeBranch.getIndividual();
				if (individual != null) {
					Map<String, ActiveBranch> userMap = quest.getCurrentIndividualBranches().get(individual);
					if (userMap != null && userMap.containsKey(branchId)) {
						userMap.remove(branchId);
						QuestCreator.inst().pluginLog(quest, "for individual " + individual.toStringName(), branchId, null, null, "STOPPED BRANCH");
						if (userMap.isEmpty()) {
							quest.getCurrentIndividualBranches().remove(individual);
						}
					} else {
						QuestCreator.inst().pluginLog(quest, "for individual " + individual.toStringName(), branchId, null, null, "COULDN'T STOP UNKNOWN BRANCH");
					}
				}
				// general branch
				else {
					if (quest.getCurrentBranches().containsKey(branchId)) {
						quest.getCurrentBranches().remove(branchId);
						QuestCreator.inst().pluginLog(quest, null, branchId, null, null, "STOPPED BRANCH");
					} else {
						QuestCreator.inst().pluginLog(quest, null, branchId, null, null, "COULDN'T STOP UNKNOWN BRANCH");
					}
				}
				return progressAttempt(quest, activeBranch, progress, affectedUsers, affected).equals(BranchProgressAttemptResult.COMPLETE) ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
			}
			// unknown action, skip it
			QuestCreator.inst().error("Unknown action type for '" + rawAction + "' for object " + getId() + " of branch " + activeBranch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().toPlayer().getName() + ")");
			return BranchProgressAttemptResult.NONE;
		}
		// can't decode action
		catch (Throwable exception) {
			exception.printStackTrace();
			QuestCreator.inst().error("Couldn't decode action '" + rawAction + "' for object " + getId() + " of branch " + activeBranch.getBranchId() + " in quest " + quest.getModelId() + " (leader " + leader.getName() + ")");
			return BranchProgressAttemptResult.NONE;
		}
	}

}
