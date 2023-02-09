package com.guillaumevdn.questcreator.lib.quest;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.model.ElementModel;

/**
 * @author GuillaumeVDN
 */
public final class PreconditionsCheckResult {

	private PreconditionsContext context;
	private ElementModel model;
	private Party party;
	private Result result;
	private Collection<Player> atFault;
	private List<Text> startConditionsErrors;
	private Long cooldownMillis;

	private PreconditionsCheckResult(PreconditionsContext context, ElementModel model, Party party, Result result, Collection<Player> atFault, List<Text> startConditionsErrors, Long cooldownMillis) {
		this.context = context;
		this.model = model;
		this.party = party;
		this.result = result;
		this.atFault = atFault;
		this.startConditionsErrors = startConditionsErrors;
		this.cooldownMillis = cooldownMillis;
	}

	// ----- get
	public PreconditionsContext getContext() {
		return context;
	}

	public ElementModel getModel() {
		return model;
	}

	public Party getParty() {
		return party;
	}

	public Result getResult() {
		return result;
	}

	public Collection<Player> getAtFault() {
		return atFault;
	}
	
	public Player getFirstAtFault() {
		return atFault.stream().findFirst().orElse(null);
	}

	public List<Text> getStartConditionsErrors() {
		return startConditionsErrors;
	}

	public Long getCooldownMillis() {
		return cooldownMillis;
	}

	public boolean isValid() {
		return result.isValid();
	}

	// ----- do
	public List<String> buildErrors() {
		return result.buildErrors(this);
	}

	public void sendErrors(boolean messagePreconditionsError) {
		result.sendErrors(this, messagePreconditionsError);
	}

	// ----- of
	public static PreconditionsCheckResult of(PreconditionsContext context, ElementModel model, Party party, Result result, Player atFault) {
		return new PreconditionsCheckResult(context, model, party, result, CollectionUtils.asList(atFault), null, null);
	}

	public static PreconditionsCheckResult of(PreconditionsContext context, ElementModel model, Party party, Result result, Collection<Player> atFault) {
		return new PreconditionsCheckResult(context, model, party, result, atFault, null, null);
	}

	public static PreconditionsCheckResult of(PreconditionsContext context, ElementModel model, Party party, Result result, Player atFault, List<Text> startConditionsErrors) {
		return new PreconditionsCheckResult(context, model, party, result, CollectionUtils.asList(atFault), startConditionsErrors, null);
	}

	public static PreconditionsCheckResult of(PreconditionsContext context, ElementModel model, Party party, Result result, Collection<Player> atFault, List<Text> startConditionsErrors) {
		return new PreconditionsCheckResult(context, model, party, result, atFault, startConditionsErrors, null);
	}

	public static PreconditionsCheckResult of(PreconditionsContext context, ElementModel model, Party party, Result result, Player atFault, Long cooldownMillis) {
		return new PreconditionsCheckResult(context, model, party, result, CollectionUtils.asList(atFault), null, cooldownMillis);
	}

	public static PreconditionsCheckResult of(PreconditionsContext context, ElementModel model, Party party, Result result, Collection<Player> atFault, Long cooldownMillis) {
		return new PreconditionsCheckResult(context, model, party, result, atFault, null, cooldownMillis);
	}

	// ----- type
	public static enum Result {

		VALID(null, null),
		VALID_FOR_QUEUE(null, null),
		INVALID_MODEL(
				result -> TextQC.textPreconditionsErrorInvalidModelErrors.replace("{errors}", () -> result.getModel().getLoadErrors()).parseLines(),
				null
				),
		USER_NOT_LOADED(
				result -> TextQC.textPreconditionsErrorAloneUserNotLoader.parseLines(),
				result -> TextQC.textPreconditionsErrorCoopUserNotLoader.replace("{player}", () -> result.getFirstAtFault().getName()).parseLines()
				),
		QUEST_TOO_MANY_INSTANCES(
				result -> TextQC.textPreconditionsErrorQuestTooManyInstances.parseLines(),
				null
				),
		PLAYER_ALREADY_ACTIVE(
				result -> TextQC.textPreconditionsErrorAlonePlayerAlreadyActive.parseLines(),
				result -> TextQC.textPreconditionsErrorCoopPlayerAlreadyActive.replace("{player}", () -> result.getFirstAtFault().getName()).parseLines()
				),
		PLAYER_TOO_MANY_QUESTS(
				result -> TextQC.textPreconditionsErrorAlonePlayerTooManyQuests.parseLines(),
				result -> TextQC.textPreconditionsErrorCoopPlayerTooManyQuests.replace("{player}", () -> result.getFirstAtFault().getName()).parseLines()
				),
		PLAYER_MAX_COMPLETIONS(
				result -> TextQC.textPreconditionsErrorAlonePlayerMaxCompletions.parseLines(),
				result -> TextQC.textPreconditionsErrorCoopPlayerMaxCompletions.replace("{player}", () -> result.getFirstAtFault().getName()).parseLines()
				),
		PLAYER_GROUP_TOO_MANY_QUESTS(
				result -> TextQC.textPreconditionsErrorAlonePlayerGroupTooManyQuests.parseLines(),
				result -> TextQC.textPreconditionsErrorCoopPlayerGroupTooManyQuests.replace("{player}", () -> result.getFirstAtFault().getName()).parseLines()
				),
		PLAYER_GROUP_PREVIOUS_QUEST_NOT_COMPLETED(
				result -> TextQC.textPreconditionsErrorAlonePlayerGroupPreviousQuestNotCompleted.parseLines(),
				result -> TextQC.textPreconditionsErrorCoopPlayerGroupPreviousQuestNotCompleted.replace("{player}", () -> result.getFirstAtFault().getName()).parseLines()
				),
		PLAYER_COOLDOWN(
				result -> TextQC.textPreconditionsErrorAlonePlayerCooldown.replace("{time}", () -> StringUtils.formatDurationMillis(result.getCooldownMillis())).parseLines(),
				result -> TextQC.textPreconditionsErrorCoopPlayerCooldown.replace("{time}", () -> StringUtils.formatDurationMillis(result.getCooldownMillis())).replace("{player}", () -> result.getFirstAtFault().getName()).parseLines()
				),
		PLAYER_NO_TOKENS(
				result -> TextQC.textPreconditionsErrorAlonePlayerNoTokens.parseLines(),
				result -> TextQC.textPreconditionsErrorCoopPlayerNoTokens.replace("{player}", () -> result.getFirstAtFault().getName()).parseLines()
				),
		QUEST_NOT_ENOUGH_PLAYERS(
				result -> {
					int min = result.getModel().getMinPlayers().parseGeneric().orNull();
					return !result.getParty().isCoop() ? TextQC.textPreconditionsErrorQuestCoopQuest.parseLines() : TextQC.textPreconditionsErrorQuestNotEnoughPlayers.replace("{min}", () -> "" + min).replace("{plural}", () -> min > 1 ? "s" : "").parseLines();
				},
				null
				),
		QUEST_TOO_MANY_PLAYERS(
				result -> {
					int max = result.getModel().getMaxPlayers().parseGeneric().orNull();
					return result.getParty().isCoop() && max <= 1 ? TextQC.textPreconditionsErrorQuestNotCoopQuest.parseLines() : TextQC.textPreconditionsErrorQuestTooManyPlayers.replace("{max}", () -> "" + max).parseLines();
				},
				null
				),
		PLAYER_NO_PERMISSION(
				result -> TextQC.textPreconditionsErrorAlonePlayerNoPermission.parseLines(),
				result -> TextQC.textPreconditionsErrorCoopPlayerNoPermission.replace("{player}", () -> result.getFirstAtFault().getName()).parseLines()
				),
		PLAYER_DISALLOWED_WORLD(
				result -> TextQC.textPreconditionsErrorAlonePlayerDisallowedWorld.parseLines(),
				result -> TextQC.textPreconditionsErrorCoopPlayerDisallowedWorld.replace("{player}", () -> result.getFirstAtFault().getName()).parseLines()
				),
		GROUP_START_CONDITIONS_DONT_MATCH(
				result -> TextQC.textPreconditionsErrorGroupStartConditionsDontMatch.parseLines(),  // this is only sent if there are no errors for the conditions
				null
				),
		START_CONDITIONS_DONT_MATCH(
				result -> TextQC.textPreconditionsErrorStartConditionsDontMatch.parseLines(),  // this is only sent if there are no errors for the conditions
				null
				),
		;

		private Function<PreconditionsCheckResult, List<String>> errorBuilderAlone;
		private Function<PreconditionsCheckResult, List<String>> errorBuilderCoop;

		Result(Function<PreconditionsCheckResult, List<String>> errorBuilderAlone, Function<PreconditionsCheckResult, List<String>> errorBuilderCoop) {
			this.errorBuilderAlone = errorBuilderAlone;
			this.errorBuilderCoop = errorBuilderCoop;
		}

		// get
		public boolean isValid() {
			return equals(VALID) || equals(VALID_FOR_QUEUE);
		}

		// do
		public List<String> buildErrors(PreconditionsCheckResult result) {
			if (isValid()) throw new IllegalStateException("can't build error for a valid result");
			if (result.getStartConditionsErrors() != null) {  // show start conditions errors, if any
				List<String> errors = result.getStartConditionsErrors().stream().flatMap(t -> t.parseLines().stream()).collect(Collectors.toList());
				if (!errors.isEmpty()) {
					return errors;
				}
			}
			return result.getParty().isCoop() && errorBuilderCoop != null ? errorBuilderCoop.apply(result) : errorBuilderAlone.apply(result);
		}

		public void sendErrors(PreconditionsCheckResult result, boolean messagePreconditionsError) {
			if (isValid()) throw new IllegalStateException("can't send error for a valid result");
			if (messagePreconditionsError) {
				buildErrors(result).forEach(line -> PlayerUtils.sendMessage(result.getParty().getAllPlayers(), line));
			} else {
				TextQC.messagePreconditionsError.replace("{error}", () -> {
					List<String> errors = buildErrors(result);
					return errors != null ? errors : CollectionUtils.asList(name());
				}).send(result.getParty().getAllPlayers());
			}
		}

	}

}
