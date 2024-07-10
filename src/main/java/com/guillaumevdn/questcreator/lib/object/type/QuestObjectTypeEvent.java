package com.guillaumevdn.questcreator.lib.object.type;

import java.util.stream.Collectors;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemsNeeded;
import com.guillaumevdn.gcore.lib.exception.CalculationError;
import com.guillaumevdn.gcore.lib.location.position.ElementPosition;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.condition.element.ConditionsCheckResult;
import com.guillaumevdn.questcreator.lib.condition.element.ElementConditions;
import com.guillaumevdn.questcreator.lib.element.container.ElementPositionStay;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.element.ElementDynamicProgressionList;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCall;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCall.QuestCallType;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallResultObject;

/**
 * @author GuillaumeVDN
 */
public abstract class QuestObjectTypeEvent<T extends Event> extends QuestObjectType {

	private QuestObjectEvent<T> event;

	public QuestObjectTypeEvent(String id, Mat icon, PositionNeed positionNeed, AllowDynamicProgression allowDynamicProgression,
			AllowItemsNeeded allowItemsNeeded, AllowProgressConditions allowProgressConditions, QuestObjectEvent<T> event) {
		super(id, icon, positionNeed, allowDynamicProgression, allowItemsNeeded, allowProgressConditions);
		this.event = event;
	}

	// ----- get
	public final QuestObjectEvent<T> getEvent() {
		return event;
	}

	// ----- set
	public final void setEvent(QuestObjectEvent<T> event) {
		this.event = event;
	}

	// ----- elements
	@Override
	protected final void doFillTypeSpecificElements(AbstractElementQuestObject object) {
		super.doFillTypeSpecificElements(object);
		if (event == null) {
			throw new Error("Type " + getId() + " (" + getClass().getSimpleName() + ") has no event set");
		}
		if (event.isCancellable()) {
			object.addBoolean("no_match_cancel_event", Need.optional(false), TextEditorQC.descriptionQuestObjectMatchFailCancelEvent);
			object.addBoolean("progress_cancel_event", Need.optional(false), TextEditorQC.descriptionQuestObjectProgressCancelEvent);
			object.addBoolean("progress_chance_fail_cancel_event", Need.optional(false), TextEditorQC.descriptionQuestObjectProgressChanceFailCancelEvent);
			if (allowProgressConditions()) {
				object.addBoolean("progress_conditions_fail_cancel_event", Need.optional(false),
						TextEditorQC.descriptionQuestObjectProgressConditionsFailCancelEvent);
			}
		}
		doFillSettingsElements(object);
		/*
		 * // make it so type-specific elements will be on the next row LowerCaseArrayList previousIds =
		 * CollectionUtils.asLowercaseList(object.keys()); doFillSettingsElements(object); String firstExtra =
		 * CollectionUtils.findNew(previousIds,
		 * CollectionUtils.asLowercaseList(object.keys())).stream().findFirst().orElse(null); if (firstExtra != null) {
		 * object.getStartRowSlots().add(firstExtra); }
		 */
	}

	public boolean hasOneCancelEvent(AbstractElementQuestObject object) { // used to see if we should progress this object synchronously
		if (!event.isCancellable()) {
			return false;
		}
		return object.directParseOrElse("no_match_cancel_event", Replacer.GENERIC, true)
				|| object.directParseOrElse("progress_cancel_event", Replacer.GENERIC, true)
				|| object.directParseOrElse("progress_chance_fail_cancel_event", Replacer.GENERIC, true)
				|| (allowProgressConditions() && object.directParseOrElse("progress_conditions_fail_cancel_event", Replacer.GENERIC, true));
	}

	@Override
	protected void onFilledPosition(AbstractElementQuestObject object) { // called right after the position is filled in superclass
		object.add(new ElementPositionStay(object, "position_stay", Need.optional(), TextEditorQC.descriptionQuestObjectPositionStay));
	}

	protected abstract void doFillSettingsElements(AbstractElementQuestObject object);

	@Override
	public final Pair<QuestCallResultObject, Goto> call(AbstractElementQuestObject object, QuestCall questCall) {
		// invalid call or event
		QuestCallBranchProgress call = ObjectUtils.castOrNull(questCall, QuestCallBranchProgress.class);
		if (call == null || !questCall.getType().equals(QuestCallType.PROGRESS_EVENT)) {
			return Pair.of(QuestCallResultObject.INVALID_CALL_NOT_EVENT, null);
		}
		if (!ObjectUtils.instanceOf(call.getEvent(), event.getEventClass())) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> invalid event, expected " + event.getEventClass());
			return Pair.of(QuestCallResultObject.INVALID_EVENT, null);
		}

		// invalid player
		if (call.getEventPlayer() == null) {
			return Pair.of(QuestCallResultObject.INVALID_EVENT_PLAYER, null);
		}
		if (!call.getQuest().isPlayer(call.getEventPlayer())) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(),
					() -> ">>>> invalid player ; player is " + call.getEventPlayer().getName() + " and quest players are "
							+ call.getQuest().getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()));
			return Pair.of(QuestCallResultObject.INVALID_PLAYER_QUEST, null);
		}

		// invalid individual or restriction
		if (call.getBranch().getIndividual() != null) {
			if (!call.getBranch().getIndividual().equals(call.getEventPlayer().getUniqueId())) {
				WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> invalid individual");
				return Pair.of(QuestCallResultObject.INVALID_PLAYER_INDIVIDUAL, null);
			}
		} else if (!object.actorMatch(call.getEventPlayer().getUniqueId(), call.getQuest(), call.getBranch())) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> invalid actor restriction");
			return Pair.of(QuestCallResultObject.INVALID_PLAYER_ROLE, null);
		}

		// no match
		ObjectProgression progression = call.getBranch().getObjectProgression(object.getId());
		if (!match(object, call, progression, (T) call.getEvent(), call.getEventPlayer())) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> no match");

			// error goto
			Goto errorGoto = object.directParseOrNull("no_match_fail_goto", call);

			// cancel event maybe
			if (ObjectUtils.instanceOf(call.getEvent(), Cancellable.class) && object.directParseOrElse("no_match_cancel_event", call, false)) {
				((Cancellable) call.getEvent()).setCancelled(true);
				return Pair.of(QuestCallResultObject.NO_MATCH_CANCELLED_EVENT, errorGoto);
			}

			// don't cancel
			return Pair.of(QuestCallResultObject.NO_MATCH, errorGoto);
		}

		// no matching position
		if (!positionMatch(object, call)) {
			return Pair.of(QuestCallResultObject.NO_MATCH_POSITION, object.directParseOrNull("position_fail_goto", call));
		}

		// no matching needed items
		ElementItemsNeeded itemsNeeded = allowItemsNeeded() ? object.getElementAs("items_needed") : null;
		if (itemsNeeded != null
				&& !itemsNeeded.match(call, call, CollectionUtils.asList(call.getEventPlayer().getUniqueId()), CollectionUtils.asList(call.getEventPlayer()))) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> no match needed items");
			return Pair.of(QuestCallResultObject.NO_MATCH_NEEDED_ITEMS, object.directParseOrNull("items_needed_fail_goto", call));
		}

		// no matching progress conditions
		ElementConditions progressConditions = allowProgressConditions() ? object.getElementAs("progress_conditions") : null;
		if (progressConditions != null) {
			ConditionsCheckResult conditionsResult = progressConditions.match(call.getEventPlayer(), call.getQuest(), call, true);
			if (!conditionsResult.isValid()) {
				conditionsResult.getErrors().forEach(text -> text.send(call.getEventPlayer()));
				WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> no match progress conditions");
				// error goto
				Goto errorGoto = object.directParseOrNull("progress_conditions_fail_goto", call);
				// cancel event maybe
				if (ObjectUtils.instanceOf(call.getEvent(), Cancellable.class)
						&& object.directParseOrElse("progress_conditions_fail_cancel_event", call, false)) {
					((Cancellable) call.getEvent()).setCancelled(true);
					return Pair.of(QuestCallResultObject.PROGRESS_CONDITIONS_FAIL_CANCELLED_EVENT, errorGoto);
				}
				// don't cancel
				return Pair.of(QuestCallResultObject.NO_MATCH_PROGRESS_CONDITIONS, errorGoto);
			}
		}

		// no progress chance
		Double progressChance = object.getProgressChance().parse(call).orNull();
		if (progressChance != null && NumberUtils.random(0d, 100d) > progressChance) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> no match progress chance");
			// error goto
			Goto failGoto = object.getProgressChanceFailGoto().parse(call).orNull();
			// cancel event maybe
			if (ObjectUtils.instanceOf(call.getEvent(), Cancellable.class) && object.directParseOrElse("progress_chance_fail_cancel_event", call, false)) {
				((Cancellable) call.getEvent()).setCancelled(true);
				return Pair.of(QuestCallResultObject.PROGRESS_CHANCE_FAIL_CANCELLED_EVENT, failGoto);
			}
			// don't cancel
			return Pair.of(QuestCallResultObject.NO_MATCH_PROGRESS_CHANCE, failGoto);
		}

		// save initial progression if dynamic, to eventually return MATCH_NOT_PROGRESSED_DYNAMIC if no progress was made
		ElementDynamicProgressionList dynamic = allowDynamicProgression() ? object.getElementAs("dynamic_progression") : null;
		final int initialDynamicOrDistanceProgression = (dynamic != null && !dynamic.values().isEmpty()) || object.getType() instanceof ObjectTypeDistance
				? progression.toString().hashCode()
				: Integer.MAX_VALUE;

		// progress
		boolean cancelled = false;
		if (ObjectUtils.instanceOf(call.getEvent(), Cancellable.class) && object.directParseOrElse("progress_cancel_event", call, false)) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> cancelled event");
			((Cancellable) call.getEvent()).setCancelled(true);
			cancelled = true;
		}

		// progress
		performEffectsAndAlterProgression(object, call, progression, (T) call.getEvent(), call.getEventPlayer());

		// dynamic progression : recalculate (after progress so that it overrides it)
		if (dynamic != null) {
			for (ElementDynamicProgression dyn : dynamic.values()) {
				String partId = dyn.getPartId().parse(call).orNull();
				RWDoublePair part = partId == null ? null : progression.getPart(partId);
				if (part == null) {
					QuestCreator.inst().getMainLogger().error("Could not calculate dynamic_progression_current for object " + call.getBranch().toString()
							+ " in quest " + call.getQuest().getModelId() + ", did not find a progression part with id " + partId);
				} else {
					String formulaCurrent = dyn.getCurrent().parse(call).orNull();
					if (formulaCurrent != null) {
						try {
							part.setA(NumberUtils.calculateExpression(formulaCurrent));
						} catch (CalculationError exception) {
							QuestCreator.inst().getMainLogger().error("Could not calculate dynamic_progression_current for object "
									+ call.getBranch().toString() + " in quest " + call.getQuest().getModelId() + ", " + exception.getMessage());
						}
					}
					String formulaGoal = dyn.getGoal().parse(call).orNull();
					if (formulaGoal != null) {
						try {
							part.setB(NumberUtils.calculateExpression(formulaGoal));
						} catch (CalculationError exception) {
							QuestCreator.inst().getMainLogger().error("Could not calculate dynamic_progression_current for object "
									+ call.getBranch().toString() + " in quest " + call.getQuest().getModelId() + ", " + exception.getMessage());
						}
					}
				}
			}
		}

		// take progress conditions
		if (progressConditions != null) {
			QuestCreator.inst().operateSync(() -> {
				WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> taking progress conditions");
				progressConditions.takeIfNeededAndSupported(call.getEventPlayer(), call.getQuest(), call);
			});
		}

		// take needed items
		if (itemsNeeded != null) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> taking needed items");
			itemsNeeded.takeIfNeeded(call, call, CollectionUtils.asList(call.getEventPlayer()));
		}

		// done
		QuestCallResultObject result;
		if (progression.isComplete()) {
			result = cancelled ? QuestCallResultObject.COMPLETED_CANCELLED_EVENT : QuestCallResultObject.COMPLETED;
		} else if (initialDynamicOrDistanceProgression != Integer.MAX_VALUE) {
			if (progression.toString().hashCode() == initialDynamicOrDistanceProgression) {
				result = cancelled ? QuestCallResultObject.MATCH_NOT_PROGRESSED_DYNAMIC_OR_DISTANCE_CANCELLED_EVENT
						: QuestCallResultObject.MATCH_NOT_PROGRESSED_DYNAMIC_OR_DISTANCE;
			} else {
				result = cancelled ? QuestCallResultObject.PROGRESSED_DYNAMIC_CANCELLED_EVENT : QuestCallResultObject.PROGRESSED_DYNAMIC;
			}
		} else {
			result = cancelled ? QuestCallResultObject.PROGRESSED_CANCELLED_EVENT : QuestCallResultObject.PROGRESSED;
		}

		return Pair.of(result, getCustomGoto(object, call, (T) call.getEvent(), call.getEventPlayer()));
	}

	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, T event, Player eventPlayer) {
		return true;
	}

	public final boolean positionMatch(AbstractElementQuestObject object, QuestCallBranchProgress call) {
		ElementPosition pos = object.getElementAs("position");
		Position position = pos == null ? null : pos.parse(call).orNull();

		if (position != null && !getPositionNeed().equals(PositionNeed.FORBIDDEN)) {
			// find location for match
			Location locationForMatch = null;
			if (call.getEvent() == null) { // might be the case if using position_stay
				Player pl = call.getQuest().getParser();
				if (pl != null) {
					locationForMatch = pl.getLocation();
				}
			} else {
				locationForMatch = findLocationToMatch(object, call, (T) call.getEvent(), call.getEventPlayer());
			}
			// check for match
			if (locationForMatch != null && !position.match(locationForMatch)) {
				WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> no match position");
				return false;
			}
		}
		return true;
	}

	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, T event, Player eventPlayer) {
		return eventPlayer == null ? null : eventPlayer.getLocation();
	}

	protected abstract void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			T event, Player eventPlayer);

	protected Goto getCustomGoto(AbstractElementQuestObject object, QuestCallBranchProgress call, T event, Player eventPlayer) {
		return null;
	}

}
