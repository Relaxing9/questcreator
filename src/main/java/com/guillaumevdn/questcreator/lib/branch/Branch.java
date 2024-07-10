package com.guillaumevdn.questcreator.lib.branch;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.google.common.base.Objects;
import com.guillaumevdn.gcore.lib.concurrency.AtomicRef;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseLinkedHashMap;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.lib.functional.FunctionalQuest;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.goto_.GotoType;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeDelegate;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.DivergenceState;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public final class Branch implements Cloneable {

	// ----- Each field here is immutable and is either synchronized (list) or atomic

	private final String branchId;
	private final UUID individual;

	private final AtomicRef<String> objectId;
	private final RWLowerCaseHashMap<ObjectProgression> objectProgression;
	private final RWLowerCaseLinkedHashMap<DivergenceState> divergeChoices;

	private final AtomicRef<Boolean> hideChat;
	private final AtomicRef<Integer> waitTicks;
	private final AtomicRef<Integer> timeLimitTicks;
	private final AtomicRef<Long> lastObjectProgression;

	private final RWLowerCaseHashMap<UUID> randomPlayerCache;

	public Branch(String branchId, UUID individual) {
		this(branchId, null, individual, false, -1, -1, System.currentTimeMillis(), new RWLowerCaseLinkedHashMap<>(5, 1f), new RWLowerCaseHashMap<>(5, 1f),
				new RWLowerCaseHashMap<>(5, 1f));
	}

	public Branch(String branchId, String objectId, UUID individual, boolean hideChat, int waitTicks, int timeLimitTicks, long lastObjectProgression,
			RWLowerCaseLinkedHashMap<DivergenceState> divergeChoices, RWLowerCaseHashMap<ObjectProgression> objectProgression,
			RWLowerCaseHashMap<UUID> randomPlayerCache) {
		this.branchId = branchId;
		this.objectId = AtomicRef.of(objectId);
		this.individual = individual;
		this.hideChat = AtomicRef.of(hideChat);
		this.waitTicks = AtomicRef.of(waitTicks);
		this.timeLimitTicks = AtomicRef.of(timeLimitTicks);
		this.lastObjectProgression = AtomicRef.of(lastObjectProgression);
		this.divergeChoices = divergeChoices;
		this.objectProgression = objectProgression;
		this.randomPlayerCache = randomPlayerCache;
	}

	// ----- get
	public String getBranchId() {
		return branchId;
	}

	public String getObjectId() {
		return objectId.get();
	}

	public AbstractElementQuestObject getObject(AbstractQuest quest) {
		Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);
		if (regularQuest != null) {
			return regularQuest.getModelBranchObject(branchId, objectId.get()).getActualValue();
		}
		return ((FunctionalQuest) quest).getModelBranchObject(branchId, objectId.get());
	}

	public List<AbstractElementQuestObject> getObjects(AbstractQuest quest) {
		List<AbstractElementQuestObject> objects = new ArrayList<>();
		AbstractElementQuestObject mainObject = getObject(quest);
		QuestObjectTypeDelegate delegate = ObjectUtils.castOrNull(mainObject.getType(), QuestObjectTypeDelegate.class);
		if (delegate != null) {
			// is delegate but shouldn't be in a functional quest
			if (delegate != null && quest instanceof FunctionalQuest) {
				QuestCreator.inst().getMainLogger()
						.error("object of type " + mainObject.getType() + " isn't allowed in functional quests but is present in model " + quest.getModelId());
				quest.removeBranch(this);
				return null;
			}
			// get objects
			for (AbstractElementQuestObject delegateObject : delegate.parseDelegates((ElementQuestObject) mainObject, quest)) {
				objects.add(delegateObject);
				// hide chat in delegate ?
				ElementQuestObject regularDelegateObject = ObjectUtils.castOrNull(delegateObject, ElementQuestObject.class);
				if (!hideChat.get() && regularDelegateObject != null && regularDelegateObject.getHideChat().parse(quest).orElse(false)) {
					hideChat.set(true);
				}
			}
		} else {
			objects.add(mainObject);
		}
		return objects;
	}

	public UUID getIndividual() {
		return individual;
	}

	public Player getOnlineIndividual() {
		return Bukkit.getPlayer(individual);
	}

	public boolean isIndividual() {
		return individual != null;
	}

	public boolean mustHideChat() {
		return hideChat.get();
	}

	public int getWaitTicks() {
		return waitTicks.get();
	}

	public int getTimeLimitTicks() {
		return timeLimitTicks.get();
	}

	public long getLastObjectProgression() {
		return lastObjectProgression.get();
	}

	public RWLowerCaseLinkedHashMap<DivergenceState> getDivergeChoices() {
		return divergeChoices;
	}

	public RWLowerCaseHashMap<ObjectProgression> getObjectProgression() {
		return objectProgression;
	}

	public ObjectProgression getObjectProgression(String id) {
		return objectProgression.get(id);
	}

	public ObjectProgression createMergedProgression() {
		ObjectProgression merged = new ObjectProgression(0d);
		objectProgression.forEach((__, prog) -> prog.iterateParts((part, pair) -> {
			RWDoublePair mergedPair = merged.getPart(part);
			if (mergedPair != null) {
				mergedPair.alterA(pair.getA());
				mergedPair.alterB(pair.getB());
			} else {
				merged.setPart(part, pair.getA(), pair.getB());
			}
		}));
		return merged;
	}

	public RWLowerCaseHashMap<UUID> getRandomPlayerCache() {
		return randomPlayerCache;
	}

	public Goto parseGoto(AbstractQuest quest) {
		Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);
		if (regularQuest != null) {
			return regularQuest.getModelBranchObject(branchId, objectId.get()).getActualGoto().parse(quest).orElse(new Goto(GotoType.NONE));
		}
		return ((FunctionalQuest) quest).getModelBranchObject(branchId, objectId.get()).getGoto().parse(quest).orElse(new Goto(GotoType.NONE));
	}

	// ----- set
	public void setObjectId(String objectId) {
		this.objectId.set(objectId);
	}

	public void setHideChat(boolean hideChat) {
		this.hideChat.set(hideChat);
	}

	public void setWaitTicks(int waitTicks) {
		this.waitTicks.set(waitTicks);
	}

	public void setTimeLimitTicks(int timeLimitTicks) {
		this.timeLimitTicks.set(timeLimitTicks);
	}

	public void setLastObjectProgression(long lastObjectProgression) {
		this.lastObjectProgression.set(lastObjectProgression);
	}

	// ----- object
	@Override
	public int hashCode() {
		return Objects.hashCode(branchId);
	}

	@Override
	public Branch clone() {
		Branch clone = new Branch(branchId, individual);
		clone.objectId.set(objectId.get());
		clone.waitTicks.set(waitTicks.get());
		clone.timeLimitTicks.set(timeLimitTicks.get());
		;
		clone.divergeChoices.putAll(divergeChoices);
		objectProgression.forEach((id, prog) -> clone.objectProgression.put(id, prog.clone()));
		randomPlayerCache.forEach((id, uuid) -> clone.randomPlayerCache.put(id, uuid));
		return clone;
	}

	@Override
	public String toString() {
		return branchId + "/" + objectId.get();
	}

}
