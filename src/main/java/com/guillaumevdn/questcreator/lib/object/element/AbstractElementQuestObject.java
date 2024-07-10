package com.guillaumevdn.questcreator.lib.object.element;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.ElementTypableElementType;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementChancePercentage;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.time.duration.ElementDuration;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.user.QuestHistoryElement;
import com.guillaumevdn.questcreator.lib.actor.ActorRestriction;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.checkpoint.element.ElementCheckpoint;
import com.guillaumevdn.questcreator.lib.condition.element.ConditionsCheckResult;
import com.guillaumevdn.questcreator.lib.condition.element.ElementConditions;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectType;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimer;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypes;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.time.ElementTimeLimitGoto;

/**
 * @author GuillaumeVDN
 */
public abstract class AbstractElementQuestObject extends TypableContainerElement<QuestObjectType> {

	public AbstractElementQuestObject(Element parent, String id, Need need, Text editorDescription) {
		super(QuestObjectTypes.inst(), parent, id, need, editorDescription);
	}

	@Override
	protected final ElementTypableElementType<QuestObjectType> addType() {
		return add(new ElementQuestObjectType(this, "type", TextEditorQC.descriptionQuestObjectType));
	}

	// ----- get
	public abstract ElementDuration getStartDelay();

	public abstract ElementTimeLimitGoto getTimeLimit();

	public abstract ElementChancePercentage getExecutionChance();

	public abstract ElementGoto getExecutionChanceFailGoto();

	public abstract ElementCheckpoint getCheckpoint();

	public abstract ElementChancePercentage getProgressChance();

	public abstract ElementGoto getProgressChanceFailGoto();

	public abstract ElementGoto getGoto();

	public abstract ElementNotifyQC getStartNotify();

	public abstract ElementNotifyQC getCompleteNotify();

	public abstract ElementBoolean getAddToHistory();

	// ----- actors
	public final List<Player> getMatchingActorsOnline(AbstractQuest quest, Branch branch) {
		if (branch.getIndividual() != null) {
			Player player = Bukkit.getPlayer(branch.getIndividual());
			return player == null ? null : CollectionUtils.asList(player);
		}
		Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);
		if (regularQuest != null) {
			ElementQuestObject regularObject = (ElementQuestObject) this;
			ActorRestriction restriction = regularObject.getProgressActorRestriction().parse(quest).orNull();
			if (restriction != null) {
				return restriction.getMatchingOnline(regularQuest, branch, regularObject);
			}
		}
		return quest.getOnlinePlayers();
	}

	public final List<UUID> getMatchingActors(AbstractQuest quest, Branch branch) {
		if (branch.getIndividual() != null) {
			return CollectionUtils.asList(branch.getIndividual());
		}
		Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);
		if (regularQuest != null) {
			ElementQuestObject regularObject = (ElementQuestObject) this;
			ActorRestriction restriction = regularObject.getProgressActorRestriction().parse(quest).orNull();
			if (restriction != null) {
				return restriction.getMatching(regularQuest, branch, regularObject);
			}
		}
		return quest.getPlayers();
	}

	public final boolean actorMatch(UUID player, AbstractQuest quest) {
		Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);
		if (regularQuest != null) {
			ElementQuestObject regularObject = (ElementQuestObject) this;
			ActorRestriction restriction = regularObject.getProgressActorRestriction().parse(quest).orNull();
			if (restriction != null) {
				return restriction.match(player, regularQuest);
			}
		}
		return true;
	}

	public final boolean actorMatch(UUID player, AbstractQuest quest, Branch branch) {
		if (branch.getIndividual() != null) {
			return branch.getIndividual().equals(player);
		}
		Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);
		if (regularQuest != null) {
			ElementQuestObject regularObject = (ElementQuestObject) this;
			ActorRestriction restriction = regularObject.getProgressActorRestriction().parse(quest).orNull();
			if (restriction != null) {
				return restriction.match(player, regularQuest, branch, regularObject);
			}
		}
		return true;
	}

	public final boolean actorMatch(UUID player, QuestHistoryElement element, Replacer replacer) {
		ElementQuestObject regularObject = (ElementQuestObject) this;
		ActorRestriction restriction = regularObject.getProgressActorRestriction().parse(replacer).orNull();
		if (restriction != null) {
			return restriction.match(player, element);
		}
		return true;
	}

	// ----- instant effects
	public final void attemptToPerformInstantEffects(List<Player> players, Replacer replacer, AbstractElementModel model, AbstractQuest fromQuest,
			QuestHistoryElement fromHistory, QuestEndType endType, ElementPool pool) {
		// invalid object type
		QuestObjectTypeTimer timer = ObjectUtils.castOrNull(getType(), QuestObjectTypeTimer.class);
		if (timer == null) {
			LogUtils.log(LogType.OBJECT_INSTANT_EFFECTS_UNSUPPORTED, endType, this, fromQuest, model, pool);
		} else {
			// filter players
			final List<Player> filtered;
			if (fromQuest != null) {
				filtered = players.stream().filter(pl -> actorMatch(pl.getUniqueId(), fromQuest)).collect(Collectors.toList());
			} else if (fromHistory != null) {
				filtered = players.stream().filter(pl -> actorMatch(pl.getUniqueId(), fromHistory, replacer)).collect(Collectors.toList());
			} else {
				filtered = players;
			}
			// perform effects
			if (!filtered.isEmpty()) {
				timer.progressionThread().toBukkitThread().operate(QuestCreator.inst(), () -> {
					try {
						// check progress conditions to see if we should actually perform it
						ElementConditions progressConditions = timer.allowProgressConditions() ? getElementAs("progress_conditions") : null;
						if (progressConditions != null) {
							ConditionsCheckResult result = progressConditions.match(filtered, fromQuest,
									fromQuest != null ? fromQuest : Replacer.justPlayer(filtered.get(0)), false);
							if (!result.isValid()) {
								WorkerQC.inst().logSpam(fromQuest, null, null,
										() -> "> no match progress conditions for instant object " + getId() + " (" + getType() + ")");
								return;
							}
						}
						// perform
						performInstantEffectsBefore(filtered, replacer, model, fromQuest, endType, pool);
						timer.performInstantEffects(AbstractElementQuestObject.this, model, fromQuest, replacer, filtered);
						performInstantEffectsAfter(filtered, replacer, model, fromQuest, endType, pool);
					} catch (Throwable exception) {
						if (exception instanceof UnsupportedOperationException) {
							LogUtils.log(LogType.OBJECT_INSTANT_EFFECTS_UNSUPPORTED, endType, this, fromQuest, model, pool);
						} else {
							LogUtils.log(LogType.OBJECT_INSTANT_EFFECTS_EXCEPTION, endType, this, fromQuest, model, pool, exception);
						}
					}
				});
			}
		}
	}

	protected void performInstantEffectsBefore(List<Player> players, Replacer replacer, AbstractElementModel model, AbstractQuest fromQuest,
			QuestEndType endType, ElementPool pool) {
	}

	protected void performInstantEffectsAfter(List<Player> players, Replacer replacer, AbstractElementModel model, AbstractQuest fromQuest,
			QuestEndType endType, ElementPool pool) {
	}

}
