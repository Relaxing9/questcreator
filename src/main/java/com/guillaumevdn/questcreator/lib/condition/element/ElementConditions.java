package com.guillaumevdn.questcreator.lib.condition.element;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementText;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class ElementConditions extends ContainerElement {

	protected ElementConditionList conditions = add(
			new ElementConditionList(this, "conditions", Need.required(), TextEditorQC.descriptionConditionsConditions));
	protected ElementInteger matchAmount = addInteger("match_amount", Need.optional(999), TextEditorQC.descriptionConditionsMatchAmount);
	protected ElementInteger noMatchAmount = addInteger("no_match_amount", Need.optional(0), TextEditorQC.descriptionConditionsNoMatchAmount);
	protected ElementBoolean allPlayersMustMatchSame = addBoolean("all_players_must_match_same", Need.optional(true),
			TextEditorQC.descriptionConditionsAllPlayersMustMatchSame);
	protected ElementText errorMessage = addText("error_message", Need.optional(), TextEditorQC.descriptionConditionsErrorMessage);

	public ElementConditions(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementConditionList getConditions() {
		return conditions;
	}

	public ElementInteger getMatchAmount() {
		return matchAmount;
	}

	public ElementInteger getNoMatchAmount() {
		return noMatchAmount;
	}

	public ElementBoolean getAllPlayersMustMatchSame() {
		return allPlayersMustMatchSame;
	}

	public ElementText getErrorMessage() {
		return errorMessage;
	}

	// ----- match
	public ConditionsCheckResult match(Player player, AbstractQuest fromQuest, Replacer replacer, boolean getErrorMessage) {
		// no conditions
		if (conditions.isEmpty()) {
			return ConditionsCheckResult.VALID;
		}

		// parse
		int matchAmount = directParseOrElse("match_amount", replacer, 999);
		int noMatchAmount = directParseOrElse("no_match_amount", replacer, 0);

		// check for match
		Map<Player, List<ElementCondition>> match = new HashMap<>(1, 1.1f);
		Map<Player, List<ElementCondition>> noMatch = new HashMap<>(1, 1.1f);
		List<ElementCondition> m = new ArrayList<>(conditions.size());
		List<ElementCondition> nm = new ArrayList<>(conditions.size());
		match.put(player, m);
		noMatch.put(player, nm);

		for (ElementCondition condition : conditions.getActualValues()) {
			(condition.match(player, fromQuest, replacer, false) ? m : nm).add(condition);
		}

		return matchResult(fromQuest, player, match, noMatch, matchAmount, noMatchAmount, getErrorMessage, true, replacer);
	}

	public ConditionsCheckResult match(AbstractQuest quest, Replacer replacer, boolean getErrorMessage) {
		return match(quest.getOnlinePlayers(), quest, quest, getErrorMessage);
	}

	public ConditionsCheckResult match(Collection<? extends Player> players, AbstractQuest fromQuest, Replacer replacer, boolean getErrorMessage) {
		// no conditions
		if (conditions.isEmpty()) {
			return ConditionsCheckResult.VALID;
		}

		// parse
		int matchAmount = directParseOrElse("match_amount", replacer, 999);
		int noMatchAmount = directParseOrElse("no_match_amount", replacer, 0);
		boolean allPlayersMustMatchSame = directParseOrElse("all_players_must_match_same", replacer, true);

		// check for match
		Map<Player, List<ElementCondition>> match = new HashMap<>(players.size(), 1.1f);
		Map<Player, List<ElementCondition>> noMatch = new HashMap<>(players.size(), 1.1f);

		for (Player player : players) {
			List<ElementCondition> m = new ArrayList<>(conditions.size());
			List<ElementCondition> nm = new ArrayList<>(conditions.size());
			match.put(player, m);
			noMatch.put(player, nm);

			for (ElementCondition condition : conditions.getActualValues()) {
				(condition.match(player, fromQuest, replacer, false) ? m : nm).add(condition);
			}
		}

		return matchResult(fromQuest, players.stream().findFirst().orElse(null), match, noMatch, matchAmount, noMatchAmount, allPlayersMustMatchSame,
				getErrorMessage, replacer);
	}

	private ConditionsCheckResult matchResult(AbstractQuest fromQuest, Player logspamPlayer, Map<Player, List<ElementCondition>> match,
			Map<Player, List<ElementCondition>> noMatch, int matchAmount, int noMatchAmount, boolean allPlayersMustMatchSame, boolean getErrorMessage,
			Replacer replacer) {
		if (matchAmount > conditions.size()) {
			matchAmount = conditions.size();
		}
		if (noMatchAmount > conditions.size()) {
			noMatchAmount = conditions.size();
		}
		final int matchAmountF = matchAmount;
		final int noMatchAmountF = noMatchAmount;

		Supplier<String> logMatching = () -> {
			String log = "requiring match " + matchAmountF + ", requiring no match " + noMatchAmountF;
			log += " | matching : " + match.entrySet().stream()
					.map(pair -> pair.getKey().getName() + " = " + pair.getValue().stream().map(ElementCondition::getId).collect(Collectors.toList()))
					.collect(Collectors.toList());
			log += " | not matching : " + noMatch.entrySet().stream()
					.map(pair -> pair.getKey().getName() + "=" + pair.getValue().stream().map(ElementCondition::getId).collect(Collectors.toList()))
					.collect(Collectors.toList());
			return log;
		};

		Supplier<List<Text>> buildErrors = () -> {
			List<Text> errors = new ArrayList<>();
			if (getErrorMessage) {
				// general error message
				Text general = errorMessage.parse(replacer).orNull();
				if (general != null) {
					errors.add(general);
				}
				// per-condition error message
				else {
					Stream<ElementCondition> errorsToParse;
					if (matchAmountF > 0 && noMatchAmountF <= 0) {
						errorsToParse = noMatch.values().stream().flatMap(l -> l.stream()).distinct();
					} else if (noMatchAmountF > 0 && matchAmountF <= 0) {
						errorsToParse = match.values().stream().flatMap(l -> l.stream()).distinct();
					} else {
						errorsToParse = conditions.getActualValues().stream();
					}
					errorsToParse.forEach(condition -> {
						condition.getErrorMessage().parse(replacer).ifPresentDo(msg -> errors.add(msg));
					});
				}
			}
			return errors;
		};

		// all players don't match the same conditions
		if (allPlayersMustMatchSame) {
			if (!match.isEmpty()) {
				List<ElementCondition> check = null;
				for (Player player : match.keySet()) {
					if (check == null) {
						check = match.get(player);
					} else if (!check.equals(match.get(player))) {
						WorkerQC.inst().logSpam(fromQuest, null, fromQuest != null ? null : logspamPlayer,
								() -> "All players don't match the same conditions | " + player.getName() + " differs for match | " + logMatching.get());
						return new ConditionsCheckResult(player, buildErrors.get());
					}
				}
			}
			if (!noMatch.isEmpty()) {
				List<ElementCondition> check = null;
				for (Player player : noMatch.keySet()) {
					if (check == null) {
						check = noMatch.get(player);
					} else if (!check.equals(noMatch.get(player))) {
						WorkerQC.inst().logSpam(fromQuest, null, fromQuest != null ? null : logspamPlayer,
								() -> "All players don't match the same conditions | " + player.getName() + " differs for noMatch | " + logMatching.get());
						return new ConditionsCheckResult(player, buildErrors.get());
					}
				}
			}
		}

		// some players don't have the required amount
		for (Player player : match.keySet()) {
			int size = match.get(player).size();
			if (size < matchAmountF) {
				WorkerQC.inst().logSpam(fromQuest, null, fromQuest != null ? null : logspamPlayer,
						() -> "All players don't match the same conditions | " + player.getName() + " has " + size + " for match | " + logMatching.get());
				return new ConditionsCheckResult(player, buildErrors.get());
			}
		}
		for (Player player : noMatch.keySet()) {
			int size = noMatch.get(player).size();
			if (size < noMatchAmountF) {
				WorkerQC.inst().logSpam(fromQuest, null, fromQuest != null ? null : logspamPlayer,
						() -> "All players don't match the same conditions | " + player.getName() + " has " + size + " for noMatch | " + logMatching.get());
				return new ConditionsCheckResult(player, buildErrors.get());
			}
		}

		// success
		WorkerQC.inst().logSpam(fromQuest, null, fromQuest != null ? null : logspamPlayer, () -> "Valid conditions | " + logMatching.get());
		return ConditionsCheckResult.VALID;
	}

	// ----- take
	public void takeIfNeededAndSupported(Player player, AbstractQuest fromQuest, Replacer replacer) {
		if (!conditions.isEmpty()) {
			conditions.getActualValues().forEach(condition -> condition.takeIfNeededAndSupported(player, fromQuest, replacer));
		}
	}

	public void takeIfNeededAndSupported(AbstractQuest quest, Replacer replacer) {
		takeIfNeededAndSupported(quest.getOnlinePlayers(), quest, replacer);
	}

	public void takeIfNeededAndSupported(Collection<Player> players, AbstractQuest fromQuest, Replacer replacer) {
		if (!conditions.isEmpty()) {
			conditions.getActualValues().forEach(condition -> condition.takeIfNeededAndSupported(players, fromQuest, replacer));
		}
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.CHEST_MINECART;
	}

	@Override
	public List<String> editorCurrentValue() {
		if (conditions.size() == 0) {
			return null;
		}
		List<String> desc = new ArrayList<>();
		int match = matchAmount.parseGeneric().orElse(999);
		int noMatch = noMatchAmount.parseGeneric().orElse(0);
		if (match >= conditions.size()) {
			desc.add("all must match");
		} else if (noMatch >= conditions.size()) {
			desc.add("all mustn't match");
		} else if (noMatch != 0) {
			desc.add(match + " must match, " + noMatch + " musn't match");
		} else {
			desc.add(match + " must match");
		}
		desc.add(StringUtils.toTextString(", ", conditions.getActualValues().stream().map(ElementCondition::getType)));
		return desc;
	}

}
