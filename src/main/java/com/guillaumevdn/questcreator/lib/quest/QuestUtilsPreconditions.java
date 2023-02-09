package com.guillaumevdn.questcreator.lib.quest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.condition.element.ConditionsCheckResult;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsCheckResult.Result;

/**
 * @author GuillaumeVDN
 */
public final class QuestUtilsPreconditions {

	public static PreconditionsCheckResult check(PreconditionsContext context, ElementModel model, Party party) {
		// invalid model
		if (!model.getLoadErrors().isEmpty()) {
			return PreconditionsCheckResult.of(context, model, party, Result.INVALID_MODEL, (Player) null);
		}

		// one of the users isn't loaded
		Map<Player, UserQC> users = new HashMap<>(party.getAllPlayers().size(), 1f);
		for (Player player : party.getAllPlayers()) {
			UserQC user = UserQC.cachedOrNull(player);
			if (user == null) {
				return PreconditionsCheckResult.of(context, model, party, Result.USER_NOT_LOADED, (Player) null);
			}
			users.put(player, user);
		}

		// max instances
		boolean tooManyInstances = false;
		if (context.checkQuestMaxInstances()) {
			int max = model.getMaxConcurrentInstances().parse(party).orElse(-1);
			if (max > 0 && BoardQuests.inst().getCacheValuesWithModel(model.getId()).size() >= max) {
				if (context.allowQueue()) {
					tooManyInstances = true;
				} else {
					return PreconditionsCheckResult.of(context, model, party, Result.QUEST_TOO_MANY_INSTANCES, (Player) null);
				}
			}
		}

		// already active
		if (context.checkPlayerAlreadyActive()) {
			for (Player player : party.getAllPlayers()) {
				if (users.get(player).getActiveQuest(model.getId()) != null) {
					return PreconditionsCheckResult.of(context, model, party, Result.PLAYER_ALREADY_ACTIVE, player);
				}
			}
		}

		// max completions
		if (context.checkPlayerMaxCompletions()) {
			int max = model.getMaxCompletions().parse(party).orElse(-1);
			if (max > 0) {
				for (Player player : party.getAllPlayers()) {
					if (users.get(player).getQuestHistory().getElements(model.getId(), CollectionUtils.asList(QuestEndType.SUCCESS), -1L).size() >= max) {
						return PreconditionsCheckResult.of(context, model, party, Result.PLAYER_MAX_COMPLETIONS, player);
					}
				}
			}
		}

		// max player quests
		if (context.checkPlayerMaxQuests() && !model.getBypassMaxConcurrentQuestsPerPlayer().directParseOrElse(party, false)) {
			for (Player player : party.getAllPlayers()) {
				if (!ConfigQC.canHaveMaxConcurrentQuests(player,
						(int) (users.get(player)
								.getCachedActiveQuests()
								.stream()
								.filter(q -> !q.getModel().getBypassMaxConcurrentQuestsPerPlayer().directParseOrElse(party, false))
								.count() + 1))) {
					return PreconditionsCheckResult.of(context, model, party, Result.PLAYER_TOO_MANY_QUESTS, player);
				}
			}
		}

		// player cooldown
		if (context.checkPlayerCooldown()) {
			Pair<Player, Long> fault = model.getCooldown().mustWaitUntil(model, party.getAllPlayers(), party);
			if (fault != null) {
				return PreconditionsCheckResult.of(context, model, party, Result.PLAYER_COOLDOWN, fault.getA(), fault.getB() - System.currentTimeMillis());
			}
		}

		// group max instances
		Set<ElementGroup> groups = WorkerQC.inst().getModelsGroupsCache(party.getLeader()).get(model);
		if (context.checkGroupMaxInstances() && groups != null) {
			for (ElementGroup group : groups) {
				int max = group.getMaxConcurrent().parse(party).orElse(-1);
				if (max > 0) {
					for (Player player : party.getAllPlayers()) {
						if (users.get(player).getActiveQuestsWithGroup(group.getId()).size() >= max) {
							return PreconditionsCheckResult.of(context, model, party, Result.PLAYER_GROUP_TOO_MANY_QUESTS, player);
						}
					}
				}
			}
		}

		// group execution order
		if (context.checkGroupExecutionOrder() && groups != null) {
			for (ElementGroup group : groups) {
				if (group.getExecutionOrder().parse(party).orElse(false)) {
					List<ElementModel> groupModels = group.getQuests().parse(party).orEmptyList();
					int modelIndex = groupModels.indexOf(model);
					if (modelIndex > 0) {
						ElementModel previous = groupModels.get(modelIndex - 1);
						for (Player player : party.getAllPlayers()) {
							if (!users.get(player).getQuestHistory().hasElement(previous.getId(), CollectionUtils.asList(QuestEndType.SUCCESS))) {
								return PreconditionsCheckResult.of(context, model, party, Result.PLAYER_GROUP_PREVIOUS_QUEST_NOT_COMPLETED, player);
							}
						}
					}
				}
			}
		}

		// player count
		if (context.checkPlayerCount()) {
			if (party.size() < model.getMinPlayers().parse(party).orElse(1)) {
				return PreconditionsCheckResult.of(context, model, party, Result.QUEST_NOT_ENOUGH_PLAYERS, (Player) null);
			}
			if (party.size() > model.getMaxPlayers().parse(party).orElse(1)) {
				return PreconditionsCheckResult.of(context, model, party, Result.QUEST_TOO_MANY_PLAYERS, (Player) null);
			}
		}

		// tokens
		if (context.checkPlayerTokens()) {
			for (Player player : party.getAllPlayers()) {
				int tokens = users.get(player).getQuestPools().getTokens(model, player);
				if (tokens <= 0) {
					return PreconditionsCheckResult.of(context, model, party, Result.PLAYER_NO_TOKENS, player);
				}
			}
		}

		// permission
		if (context.checkPlayerPermission()) {
			Permission permission = model.getPermissionStartRestriction().parse(party).orNull();
			if (permission != null) {
				for (Player player : party.getAllPlayers()) {
					if (!permission.has(player)) {
						return PreconditionsCheckResult.of(context, model, party, Result.PLAYER_NO_PERMISSION, player);
					}
				}
			}
		}

		// world
		if (context.checkPlayerWorld()) {
			for (Player player : party.getAllPlayers()) {
				if (!model.isWorldAllowed(player.getWorld(), party)) {
					return PreconditionsCheckResult.of(context, model, party, Result.PLAYER_DISALLOWED_WORLD, player);
				}
			}
		}

		// group start conditions
		if (context.checkGroupStartConditions() && groups != null) {
			for (ElementGroup group : groups) {
				for (Player player : party.getAllPlayers()) {
					ConditionsCheckResult result = group.getConditionsStartRestriction().match(player, null, party, true);
					if (!result.isValid()) {
						return PreconditionsCheckResult.of(context, model, party, Result.GROUP_START_CONDITIONS_DONT_MATCH, player, result.getErrors());
					}
				}
			}
		}

		// start conditions
		if (context.checkStartConditions()) {
			ConditionsCheckResult result = model.getConditionsStartRestriction().match(party.getAllPlayers(), null, party, true);
			if (!result.isValid()) {
				return PreconditionsCheckResult.of(context, model, party, Result.START_CONDITIONS_DONT_MATCH, result.getAtFault(), result.getErrors());
			}
		}

		// done
		return PreconditionsCheckResult.of(context, model, party, tooManyInstances ? Result.VALID_FOR_QUEUE : Result.VALID, (Player) null);
	}

}
