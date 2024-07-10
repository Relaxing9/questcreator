package com.guillaumevdn.questcreator.lib.logging;

import java.util.UUID;
import java.util.function.Function;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.logging.LogLevel;
import com.guillaumevdn.gcore.lib.object.Params;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.wrapper.WrapperBoolean;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.checkpoint.Checkpoint;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsCheckResult;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;

/**
 * @author GuillaumeVDN
 */
public enum LogType {

	// ----- user
	USER_CONNECTED(LogLevel.INFO, params -> "connected"),
	USER_CONNECTED_BOARD_NOT_LOADED(LogLevel.INFO, params -> "data board is currently not loaded, waiting for it"),
	USER_PULLED_AFTER_BOARD_LOADING(LogLevel.INFO, params -> "pulling user after data board load"), USER_DISCONNECTED(LogLevel.INFO, params -> "disconnected"),

	USER_PUSHING(LogLevel.INFO, params -> {
		UserQC user = params.getMandatory(UserQC.class);
		return "pushing user " + user.getUniqueId() + ", active quests : " + user.getActiveQuests().toTextString(", ", "=");
	}),

	USER_QUERY_PUSH(LogLevel.INFO,
			params -> "pushing data ; uuid is " + params.getMandatory(OfflinePlayer.class).getUniqueId().toString() + " ; was part of query :\n"
					+ params.getMandatory(String.class)),
	USER_QUERY_FETCH(LogLevel.INFO,
			params -> "fetching data ; uuid is " + params.getMandatory(OfflinePlayer.class).getUniqueId().toString() + " ; was part of query :\n"
					+ params.getMandatory(String.class)),
	USER_QUERY_FETCH_RESULT(LogLevel.INFO, params -> "fetched data and found : " + params.getMandatory(String.class)),

	USER_FETCHED(LogLevel.INFO, params -> "fetched user data : " + params.getMandatory(String.class)),
	USER_QUESTS_FETCHING(LogLevel.INFO, params -> "fetching user quests : " + params.getMandatory(String.class)),
	USER_QUESTS_FETCHED(LogLevel.INFO, params -> "fetched user quests : " + params.getMandatory(String.class)),
	USER_DISPOSING_QUESTS(LogLevel.INFO, params -> "disposing user quests data : " + params.getMandatory(String.class)),
	USER_DISPOSED_QUESTS(LogLevel.INFO, params -> "disposed user quests data"), USER_DISPOSED(LogLevel.INFO, params -> "disposed user data"),

	USER_PRECONDITIONS_ERROR(LogLevel.INFO, params -> "preconditions error " + params.getMandatory(PreconditionsCheckResult.Result.class).name()),
	USER_QUEST_QUEUE_POSITION(LogLevel.INFO,
			params -> "position in queue : " + params.getMandatory(Integer.class) + "/" + params.getMandatory(Integer.class, 1)),
	USER_LEFT_QUEST(LogLevel.INFO, params -> "user left quest"),

	// ----- quest
	QUEST_PUSHING(LogLevel.INFO, params -> {
		Quest quest = params.getMandatory(Quest.class);
		return "pushing quest " + quest.getModelId() + " = " + quest.getUniqueId().toString();
	}),
	QUEST_QUERY_PUSH(LogLevel.INFO,
			params -> "pushing quest data ; uuid is " + params.getMandatory(UUID.class).toString() + " ; was part of query :\n"
					+ params.getMandatory(String.class)),
	QUEST_QUERY_FETCH(LogLevel.INFO,
			params -> "fetching quest data ; uuid is " + params.getMandatory(UUID.class).toString() + " ; was part of query :\n"
					+ params.getMandatory(String.class)),
	QUEST_FETCHED(LogLevel.INFO, params -> "fetched quest"), QUEST_FUNCTIONAL_STARTED(LogLevel.INFO, params -> "started functional quest"),
	QUEST_STARTED(LogLevel.INFO, params -> "started quest : cause " + params.getMandatory(Quest.class).getStartCause().name()),
	QUEST_PAUSED(LogLevel.INFO, params -> "paused quest"), QUEST_RESUMED(LogLevel.INFO, params -> "resumed quest"),
	QUEST_FUNCTIONAL_STOPPED(LogLevel.INFO, params -> "stopped quest"),
	QUEST_STOPPED(LogLevel.INFO, params -> "stopped quest : cause " + params.getMandatory(QuestStopCause.class).name()),

	BRANCH_START_INVALID_INDIVIDUAL(LogLevel.WARNING, params -> "no individual found to start branch"),
	BRANCH_STARTED(LogLevel.INFO, params -> "started branch"),
	BRANCH_SET_TIME_LIMIT(LogLevel.INFO, params -> "set time limit to " + StringUtils.pluralizeAmountDesc("tick", params.getMandatory(Integer.class))),
	BRANCH_SET_START_DELAY(LogLevel.INFO, params -> "set waiting time to " + StringUtils.pluralizeAmountDesc("tick", params.getMandatory(Integer.class))),
	BRANCH_TIME_LIMIT_REACHED(LogLevel.INFO, params -> "time limit was reached"), BRANCH_START_DELAY_DONE(LogLevel.INFO, params -> "start delay is done"),
	BRANCH_STOPPED(LogLevel.INFO, params -> "stopped branch"),

	OBJECT_COMMANDS_PERFORM(LogLevel.INFO,
			params -> "dispatching command as " + params.getMandatory(CommandSender.class).getName() + " : /" + params.getMandatory(String.class)),
	OBJECT_SERVER_ACTIONS_INVALID_PARAM(LogLevel.ERROR,
			params -> "invalid param for action " + params.getMandatory(String.class) + " | " + params.getMandatory(String.class, 1)),
	OBJECT_SERVER_ACTIONS_EXCEPTION(LogLevel.ERROR, params -> "exception during SERVER_ACTIONS object"),
	OBJECT_INSTANT_EFFECTS_AWAIT(LogLevel.ERROR, params -> "performing instant object later"),
	OBJECT_INSTANT_EFFECTS_EXCEPTION(LogLevel.ERROR, params -> "exception during object instant effects"),
	OBJECT_INSTANT_EFFECTS_UNSUPPORTED(LogLevel.WARNING,
			params -> "object type " + params.getMandatory(AbstractElementQuestObject.class).getType().getId() + " isn't supported for instant effects"),
	OBJECT_SERVER_LOGIC_POINTS(LogLevel.INFO, params -> "SERVER_LOGIC_POINTS : " + params.getMandatory(String.class)),

	GOTO_INVALID_BRANCH(LogLevel.WARNING, params -> "no branch found for goto"), GOOT_SKIP_CHANCE(LogLevel.INFO, params -> "skipped goto because of chance"),
	GOTO(LogLevel.INFO, params -> "applying goto"),

	CHECKPOINT_RESTORE_ALL(LogLevel.INFO, params -> {
		Checkpoint checkpoint = params.getMandatory(Checkpoint.class);
		return "restored checkpoint of " + checkpoint.getCheckpointBranchId() + "/" + checkpoint.getCheckpointObjectId();
	}), CHECKPOINT_RESTORE_INDIVIDUAL(LogLevel.INFO, params -> {
		Checkpoint checkpoint = params.getMandatory(Checkpoint.class);
		return "restored checkpoint of " + checkpoint.getCheckpointBranchId() + "/" + checkpoint.getCheckpointObjectId() + " for individual";
	}), CAMERA_MODE_TOGGLE(LogLevel.INFO, params -> "set camera mode to " + params.getMandatory(Quest.class).isCameraMode()),

	// ----- quest pool
	POOL_PROCESSED(LogLevel.INFO, params -> {
		UserQC user = UserQC.cachedOrNull(params.getMandatory(Player.class));
		if (user == null)
			return "processed pool (no user)";
		return "processed pool" + (user.getQuestPools().hasTokens() ? "" : " (no tokens)") + ", detailed procedure :\n\n" + params.getMandatory(String.class);
	}), POOL_STREAK(LogLevel.INFO, params -> {
		StringBuilder log = new StringBuilder("new streak : " + params.getMandatory(Integer.class) + " | current tokens : ");
		UserQC user = params.getMandatory(UserQC.class);
		ElementPool pool = params.getMandatory(ElementPool.class);
		WrapperBoolean wroteOneToken = WrapperBoolean.of(false);
		user.getQuestPools().iterateTokens((modelId, count) -> {
			if (pool.containsQuest(modelId, Replacer.justPlayer(user.getPlayer()))) {
				if (wroteOneToken.get())
					log.append(", ");
				else
					wroteOneToken.set(true);
				log.append(modelId + "=" + count);
			}
		});
		return log.toString();
	}), POOL_STREAK_AWAIT_REWARDS(LogLevel.INFO, params -> "set rewards to be given on reconnect for streak : " + params.getMandatory(Integer.class)),
	POOL_STREAK_GIVE_REWARDS(LogLevel.INFO, params -> "give rewards for streak : " + params.getMandatory(Integer.class)),
	POOLS_CLEAR(LogLevel.INFO, params -> "cleared pools"),

	// ----- groups
	GROUP_GIVE_REWARDS(LogLevel.INFO, params -> "give rewards for group : " + params.getMandatory(ElementGroup.class).getId()),
	GROUP_GIVE_REWARDS_DEBUG(LogLevel.INFO, params -> "give rewards for group, debug : " + params.getMandatory(String.class)),
	GROUP_AWAIT_REWARDS(LogLevel.INFO, params -> "set rewards to be given on reconnect for group : " + params.getMandatory(ElementGroup.class).getId()),

	// ----- bungee
	// BUNGEE_SEND_MESSAGE(LogLevel.INFO, params -> "bungeecord message sent : " + StringUtils.toTextString("/",
	// params.getMandatory(List.class))),

	;

	private LogLevel level;
	private Function<Params, String> builder;

	LogType(LogLevel level, Function<Params, String> builder) {
		this.level = level;
		this.builder = builder;
	}

	// ----- get
	public LogLevel getLevel() {
		return level;
	}

	// ----- do
	public String buildMessage(Params params) {
		return builder != null ? builder.apply(params) : null;
	}

}
