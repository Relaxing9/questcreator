package com.guillaumevdn.questcreator.lib.object.type;

import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemsNeeded;
import com.guillaumevdn.gcore.lib.exception.CalculationError;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.time.TimeUnit;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.condition.element.ConditionsCheckResult;
import com.guillaumevdn.questcreator.lib.condition.element.ElementConditions;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.AllowWaitAfterMatchFail;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.element.ElementDynamicProgressionList;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCall;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCall.QuestCallType;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallResultObject;

/**
 * @author GuillaumeVDN
 */
public abstract class QuestObjectTypeTimer extends QuestObjectType {

	private final boolean allowWaitAfterMatchFail;
	private final ProgressionThread progressionThread;
	private final long ticksModulo;

	public QuestObjectTypeTimer(String id, Mat icon, PositionNeed positionNeed, AllowDynamicProgression allowDynamicProgression,
			AllowItemsNeeded allowItemsNeeded, AllowProgressConditions allowProgressConditions, AllowWaitAfterMatchFail allowWaitAfterMatchFail,
			ProgressionThread progressionThread) {
		this(id, icon, positionNeed, allowDynamicProgression, allowItemsNeeded, allowProgressConditions, allowWaitAfterMatchFail, progressionThread, 1L);
	}

	public QuestObjectTypeTimer(String id, Mat icon, PositionNeed positionNeed, AllowDynamicProgression allowDynamicProgression,
			AllowItemsNeeded allowItemsNeeded, AllowProgressConditions allowProgressConditions, AllowWaitAfterMatchFail allowWaitAfterMatchFail,
			ProgressionThread progressionThread, long ticksModulo) {
		super(id, icon, positionNeed, allowDynamicProgression, allowItemsNeeded, allowProgressConditions);
		this.allowWaitAfterMatchFail = allowWaitAfterMatchFail.equals(AllowWaitAfterMatchFail.YES);
		this.progressionThread = progressionThread;
		if (ticksModulo <= 0L) { // happens somewhere for some reason but I'm too lazy to check where
			ticksModulo = 1L;
		}
		this.ticksModulo = ticksModulo;
	}

	// ----- get
	public final boolean allowWaitAfterMatchFail() {
		return allowWaitAfterMatchFail;
	}

	public final ProgressionThread progressionThread() {
		return progressionThread;
	}

	public final long getTicksModulo() {
		return ticksModulo;
	}

	// ----- elements
	@Override
	protected final void doFillTypeSpecificElements(AbstractElementQuestObject object) {
		super.doFillTypeSpecificElements(object);
		if (allowWaitAfterMatchFail()) {
			object.addDuration("wait_after_match_fail", Need.optional(), 20, TimeUnit.TICK, TextEditorQC.descriptionQuestObjectWaitAfterMatchFail);
		}
		doFillSettingsElements(object);
		// make it so type-specific elements will be on the next row
		/*
		 * LowerCaseArrayList previousIds = CollectionUtils.asLowercaseList(object.keys()); doFillSettingsElements(object);
		 * String firstExtra = CollectionUtils.findNew(previousIds,
		 * CollectionUtils.asLowercaseList(object.keys())).stream().findFirst().orElse(null); if (firstExtra != null) {
		 * object.getStartRowSlots().add(firstExtra); }
		 */
	}

	protected void doFillSettingsElements(AbstractElementQuestObject object) {
	}

	// ----- call
	private RWWeakHashMap<ObjectProgression, Long> lastMatchFail = new RWWeakHashMap<>(1, 1f);

	@Override
	public final Pair<QuestCallResultObject, Goto> call(AbstractElementQuestObject object, QuestCall questCall) {
		// invalid thread, call or ticks
		if (progressionThread.equals(ProgressionThread.SYNC) && !Bukkit.isPrimaryThread()) {
			return Pair.of(QuestCallResultObject.INVALID_TIMER_THREAD, null);
		}
		QuestCallBranchProgress call = ObjectUtils.castOrNull(questCall, QuestCallBranchProgress.class);
		ObjectProgression progression = call.getBranch().getObjectProgression(object.getId());
		if (call == null || !call.getType().equals(QuestCallType.PROGRESS_TIMER)) {
			return Pair.of(QuestCallResultObject.INVALID_CALL_NOT_TIMER, null);
		}
		if (call.getTimerTicks() % ticksModulo != 0 && (call.getTimerTicks() + 1 % ticksModulo != 0) /* seems to happen sometimes */) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(),
					() -> ">>>> invalid ticks, " + call.getTimerTicks() + " % " + ticksModulo + " = " + (call.getTimerTicks() % ticksModulo));
			return Pair.of(QuestCallResultObject.INVALID_TIMER_TICKS, null);
		}

		// wait after match fail
		Long waitAfterMatchFail = allowWaitAfterMatchFail() ? object.directParseOrNull("wait_after_match_fail", call) : null;
		if (waitAfterMatchFail != null && System.currentTimeMillis() - lastMatchFail.computeIfAbsent(progression, __ -> 0L) < waitAfterMatchFail) {
			return Pair.of(QuestCallResultObject.INVALID_MUST_WAIT_AFTER_MATCH_FAIL, null);
		}

		// get players
		List<UUID> players = object.getMatchingActors(call.getQuest(), call.getBranch());
		List<Player> playersOnline = PlayerUtils.getOnline(players);

		// no match
		if (!match(object, call, progression, players, playersOnline)) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> no match");
			if (waitAfterMatchFail != null)
				lastMatchFail.put(progression, System.currentTimeMillis());
			return Pair.of(QuestCallResultObject.NO_MATCH, object.directParseOrNull("no_match_fail_goto", call));
		}

		// no matching progress items
		ElementItemsNeeded itemsNeeded = allowItemsNeeded() ? object.getElementAs("items_needed") : null;
		if (itemsNeeded != null && !itemsNeeded.match(call, call, players, playersOnline)) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> no match needed items");
			if (waitAfterMatchFail != null)
				lastMatchFail.put(progression, System.currentTimeMillis());
			return Pair.of(QuestCallResultObject.NO_MATCH_NEEDED_ITEMS, object.directParseOrNull("items_needed_fail_goto", call));
		}

		// no matching progress conditions
		ElementConditions progressConditions = allowProgressConditions() ? object.getElementAs("progress_conditions") : null;
		if (progressConditions != null) {
			ConditionsCheckResult conditionsResult = progressConditions.match(playersOnline, call.getQuest(), call, true);
			if (!conditionsResult.isValid()) {
				conditionsResult.getErrors().forEach(text -> text.send(playersOnline));
				WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> no match progress conditions");
				if (waitAfterMatchFail != null)
					lastMatchFail.put(progression, System.currentTimeMillis());
				return Pair.of(QuestCallResultObject.NO_MATCH_PROGRESS_CONDITIONS, object.directParseOrNull("progress_conditions_fail_goto", call));
			}
		}

		// no progress chance
		Double progressChance = object.getProgressChance().parse(call).orNull();
		if (progressChance != null && NumberUtils.random(0d, 100d) > progressChance) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> no match progress chance");
			if (waitAfterMatchFail != null)
				lastMatchFail.put(progression, System.currentTimeMillis());
			return Pair.of(QuestCallResultObject.NO_MATCH_PROGRESS_CHANCE, object.getProgressChanceFailGoto().parse(call).orNull());
		}

		// save initial progression if dynamic, to eventually return MATCH_NOT_PROGRESSED_DYNAMIC if no progress was made
		ElementDynamicProgressionList dynamic = allowDynamicProgression() ? object.getElementAs("dynamic_progression") : null;
		final int initialDynamicOrDistanceProgression = (dynamic != null && !dynamic.values().isEmpty()) || object.getType() instanceof ObjectTypeDistance
				? progression.toString().hashCode()
				: Integer.MAX_VALUE;

		// progress
		performEffectsAndAlterProgression(object, call, progression, players, playersOnline);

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
				progressConditions.takeIfNeededAndSupported(playersOnline, call.getQuest(), call);
			});
		}

		// take needed items
		if (itemsNeeded != null) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">>>> taking needed items");
			itemsNeeded.takeIfNeeded(call, call, playersOnline);
		}

		// done
		QuestCallResultObject result;
		if (progression.isComplete()) {
			result = QuestCallResultObject.COMPLETED;
		} else if (initialDynamicOrDistanceProgression != Integer.MAX_VALUE) {
			if (progression.toString().hashCode() == initialDynamicOrDistanceProgression) {
				result = QuestCallResultObject.MATCH_NOT_PROGRESSED_DYNAMIC_OR_DISTANCE;
			} else {
				result = QuestCallResultObject.PROGRESSED_DYNAMIC;
			}
		} else {
			result = QuestCallResultObject.PROGRESSED;
		}

		return Pair.of(result, getCustomGoto(object, call, progression, players, playersOnline));
	}

	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, List<UUID> players,
			List<Player> playersOnline) {
		return true;
	}

	protected abstract void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline);

	protected Goto getCustomGoto(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, List<UUID> players,
			List<Player> playersOnline) {
		return null;
	}

	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> playersOnline) {
		throw new UnsupportedOperationException();
	}

}
