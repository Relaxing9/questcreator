package com.guillaumevdn.questcreator.lib.object;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;

import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.gcore.lib.tuple.BooleanPair;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsProgress;

/**
 * @author GuillaumeVDN
 */
public final class QuestObjectEvent<E extends Event> {

	// ----- base
	private Class<E> eventClass;
	private EventPriority priority;
	private boolean cancellable;
	private List<String> getPlayerMethods;
	private Function<E, Player> getPlayerOverride = null;
	private BiFunction<E, Player, Boolean> preProcessor; // returns true if quest progression should be checked
	private TriConsumer<E, Player, Boolean> postProcessor = null;
	private boolean postProcessorNeedsSync = false;

	QuestObjectEvent(Class<E> eventClass, EventPriority priority, List<String> getPlayerMethods, BiFunction<E, Player, Boolean> preHandler) {
		this.eventClass = eventClass;
		this.priority = priority;
		this.cancellable = ObjectUtils.instanceOf(eventClass, Cancellable.class);
		this.getPlayerMethods = getPlayerMethods;
		this.preProcessor = preHandler;
	}

	// ----- get
	public Class<E> getEventClass() {
		return eventClass;
	}

	public EventPriority getPriority() {
		return priority;
	}

	public boolean isCancellable() {
		return cancellable;
	}

	public Player getPlayer(E event) {
		if (getPlayerOverride != null) {
			return getPlayerOverride.apply(event);
		}
		return getPlayerMethods == null || getPlayerMethods.isEmpty() ? null : cascadeMethods(event, getPlayerMethods, Player.class, "couldn't get player");
	}

	private <T> T cascadeMethods(E event, List<String> methods, Class<T> finalClass, String errorMessage) {
		ReflectionObject obj;
		try {
			obj = ReflectionObject.of(event);
			for (String method : methods) {
				obj = obj.invokeMethod(method);
				if (obj.justGet() == null) {
					break; // #2809, if null then the event data is whack, just ignore it
				}
			}
		} catch (Throwable exception) {
			throw new Error(errorMessage + " for event " + eventClass, exception);
		}
		return obj == null ? null : ObjectUtils.castOrNull(obj.get(), finalClass);
	}

	// ----- set
	public void setPreProcessor(BiFunction<E, Player, Boolean> preProcessor) {
		this.preProcessor = (event, player) -> {
			return !QuestCreator.inst().isReloading() && preProcessor.apply(event, player);
		};
	}

	public void setPostProcessor(TriConsumer<E, Player, Boolean> postProcessor, boolean postProcessorNeedsSync) {
		this.postProcessor = postProcessor;
		this.postProcessorNeedsSync = postProcessor != null && postProcessorNeedsSync;
	}

	public void setGetPlayerOverride(Function<E, Player> getPlayerOverride) {
		this.getPlayerOverride = getPlayerOverride;
	}

	// ----- listener
	private Listener listener = null;

	public void registerListener() {
		unregisterListener();
		listener = new Listener() {
		};
		Bukkit.getPluginManager().registerEvent(eventClass, listener, priority, new EventExecutor() {

			@Override
			public void execute(Listener listener, Event evt) throws EventException {
				if (QuestCreator.inst().isReloading()) {
					return;
				}
				E event = ObjectUtils.castOrNull(evt, eventClass);
				if (event == null) { // might happen (events subclasses or something)
					return;
				}
				onEvent(event);
			}

		}, QuestCreator.inst(), true /* ignoreCancelled */);
	}

	public void onEvent(E event) {
		onEvent(event, null);
	}

	public void onEvent(E event, Runnable finallyDo) {
		Player player = getPlayer(event);

		if (preProcessor != null && !preProcessor.apply(event, player)) {
			WorkerQC.inst().logSpam(null, event, player, () -> "Triggered event was discarded by preprocessor");
			if (finallyDo != null)
				finallyDo.run();
			return;
		}

		onEventAfterPreprocessor(event, player, finallyDo);
	}

	public void onEventAfterPreprocessor(E event, Player p, Runnable callback) {
		final Player player = p != null ? p : getPlayer(event);
		if (player == null) {
			if (callback != null)
				callback.run();
			return;
		}
		WorkerQC.inst().logSpam(null, event, player, () -> "-- Triggered event");

		// get quest to process
		Set<AbstractQuest> quests = WorkerQC.inst().copyQuestsToProcess(event, player);

		// no quests
		if (quests.isEmpty()) {
			WorkerQC.inst().logSpam(null, event, player, () -> "-- No quests to process but post-processor");
			if (postProcessor != null)
				postProcessor.accept(event, player, false);
			if (callback != null)
				callback.run();
			return;
		}

		Set<AbstractQuest> sync = quests.stream().filter(qu -> qu.nextProgressSync.get()).collect(Collectors.toSet());
		Set<AbstractQuest> async = quests.stream().filter(qu -> !qu.nextProgressSync.get()).collect(Collectors.toSet());

		// full sync
		if (postProcessorNeedsSync || async.isEmpty()) {
			WorkerQC.inst().logSpam(null, event, player, () -> "-- Progressing on current thread (" + (Bukkit.isPrimaryThread() ? "main thread" : "?") + ")");
			boolean progressed = batchProcess(event, player, quests, null, callback, true);
			if (postProcessor != null)
				postProcessor.accept(event, player, progressed);
			if (callback != null)
				callback.run();
		}
		// full async (with sync errors fallback)
		else if (sync.isEmpty()) {
			WorkerQC.inst().logSpam(null, event, player, () -> "-- Progressing asynchronously");
			QuestCreator.inst().operateAsync(() -> {
				batchProcessAsyncWithFallback(event, player, quests, callback, false);
			});
		}
		// there are both sync and async quests ; process all sync directly, then async and callbacks (with sync errors
		// fallback)
		else {
			WorkerQC.inst().logSpam(null, event, player, () -> "-- Progressing synchronously");
			boolean progressedSync = batchProcess(event, player, sync, null, callback, true);
			QuestCreator.inst().operateAsync(() -> {
				batchProcessAsyncWithFallback(event, player, async, callback, progressedSync);
			});
		}
	}

	private void batchProcessAsyncWithFallback(E event, Player player, Set<AbstractQuest> quests, Runnable callback, boolean progressedSync) {
		Set<AbstractQuest> fallbackSync = new HashSet<>();
		boolean progressedAsync = batchProcess(event, player, quests, fallbackSync, callback, false);
		if (fallbackSync.isEmpty()) {
			post(event, player, callback, progressedAsync);
		} else {
			WorkerQC.inst().logSpam(null, event, player, () -> "-- Progressing asynchronously failed for some quests, retrying synchronously");
			boolean progressedSyncFallback = batchProcess(event, player, quests, null, callback, true);
			post(event, player, callback, progressedSync || progressedSyncFallback || progressedAsync);
		}
	}

	private boolean batchProcess(E event, Player player, Set<AbstractQuest> quests, Set<AbstractQuest> fallbackSync, Runnable callback, boolean isSync) {
		boolean progressed = false;
		for (AbstractQuest quest : quests) {
			WorkerQC.inst().logSpam(quest, event, player, () -> "-- Processing quest with event, "
					+ (isSync ? "on current thread (" + (Bukkit.isPrimaryThread() ? "main thread" : "?") + ")" : "asynchronously"));
			BooleanPair result = QuestUtilsProgress.progressAttemptQuest(quest, QuestObjectEvent.this, event, player);
			if ((result == QuestUtilsProgress.ERROR_SYNC || result == QuestUtilsProgress.ERROR_LOCK) && fallbackSync != null) {
				fallbackSync.add(quest);
			} else {
				progressed = progressed || result.getB();
				if (result.getA()) {
					break;
				}
			}
		}
		return progressed;
	}

	private void post(E event, Player player, Runnable callback, boolean progressed) {
		if (postProcessor != null) {
			postProcessor.accept(event, player, progressed);
		}
		if (callback != null) {
			callback.run();
		}
	}

	public void unregisterListener() {
		if (listener != null) {
			HandlerList.unregisterAll(listener);
			listener = null;
		}
	}

}
