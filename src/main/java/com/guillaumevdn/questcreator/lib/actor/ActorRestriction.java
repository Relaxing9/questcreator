package com.guillaumevdn.questcreator.lib.actor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.element.type.basic.LinearObject;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.questcreator.data.user.QuestHistoryElement;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestUserRole;

/**
 * @author GuillaumeVDN
 */
public class ActorRestriction extends LinearObject<ActorRestrictionType> {

	public ActorRestriction(ActorRestrictionType type) {
		super(type);
	}

	public ActorRestriction(ActorRestrictionType type, String... arguments) {
		super(type, CollectionUtils.asList(arguments));
	}

	public ActorRestriction(ActorRestrictionType type, List<String> arguments) {
		super(type, arguments);
	}

	// ----- match
	public List<Player> getMatchingOnline(Quest quest, Branch branch, ElementQuestObject object) {
		return getMatching(quest, branch, object).stream().map(uuid -> Bukkit.getPlayer(uuid)).filter(elem -> elem != null).collect(Collectors.toList());
	}

	public List<UUID> getMatching(Quest quest, Branch branch, ElementQuestObject object) {
		// if it's an individual branch, only consider the individual
		if (branch.getIndividual() != null) {
			return CollectionUtils.asList(branch.getIndividual());
		}
		// none
		if (getType().equals(ActorRestrictionType.NONE)) {
			return quest.getPlayers();
		}
		// fixed role
		if (getType().equals(ActorRestrictionType.ROLE)) {
			return quest.getPlayers(ObjectUtils.safeValuesSetOf(getArguments(), QuestUserRole.class));
		}
		// random player
		if (getType().equals(ActorRestrictionType.RANDOM)) {
			UUID random = branch.getRandomPlayerCache().computeIfAbsent(object.getId(), id -> CollectionUtils.random(quest.getPlayers()));
			return CollectionUtils.asList(random);
		}
		// join order
		if (getType().equals(ActorRestrictionType.JOIN_ORDER)) {
			return NumberUtils.streamIntegersIn(getArguments()).map(order -> quest.getPlayerAtJoinOrder(order)).filter(uuid -> uuid != null)
					.collect(Collectors.toList());
		}
		// :huh:
		return new ArrayList<>();
	}

	public boolean match(UUID player, Quest quest) {
		return match(player, quest, null, null);
	}

	public boolean match(UUID player, Quest quest, Branch branch, ElementQuestObject object) {
		if (getType() == null) {
			return true;
		}
		// if it's an individual branch, only consider the individual
		if (branch != null && branch.getIndividual() != null) {
			return branch.getIndividual().equals(player);
		}
		// none
		if (getType().equals(ActorRestrictionType.NONE)) {
			return quest.isPlayer(player);
		}
		// fixed role
		if (getType().equals(ActorRestrictionType.ROLE)) {
			return ObjectUtils.safeValuesOf(getArguments(), QuestUserRole.class).contains(quest.getRole(player));
		}
		// random player
		if (getType().equals(ActorRestrictionType.RANDOM)) {
			if (branch == null || object == null) {
				return NumberUtils.random(1, quest.getPlayers().size()) == 1;
			}
			UUID random = branch.getRandomPlayerCache().computeIfAbsent(object.getId(), id -> CollectionUtils.random(quest.getPlayers()));
			return player.equals(random);
		}
		// join order
		if (getType().equals(ActorRestrictionType.JOIN_ORDER)) {
			for (int order : NumberUtils.integersIn(getArguments())) {
				if (quest.getJoinOrder(player) == order) {
					return true;
				}
			}
			return false;
		}
		// :huh:
		return true;
	}

	public boolean match(UUID player, QuestHistoryElement quest) {
		// none
		if (getType().equals(ActorRestrictionType.NONE)) {
			return quest.getPlayers().contains(player);
		}
		// fixed role
		if (getType().equals(ActorRestrictionType.ROLE)) {
			return ObjectUtils.safeValuesOf(getArguments(), QuestUserRole.class).contains(quest.getRole(player));
		}
		// random player
		if (getType().equals(ActorRestrictionType.RANDOM)) {
			return NumberUtils.random(1, quest.getPlayers().size()) == 1;
		}
		// join order
		if (getType().equals(ActorRestrictionType.JOIN_ORDER)) {
			for (int order : NumberUtils.integersIn(getArguments())) {
				if (quest.getPlayers().indexOf(player) == order) {
					return true;
				}
			}
			return false;
		}
		// :huh:
		return true;
	}

}
