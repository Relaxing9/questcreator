package com.guillaumevdn.questcreator.data.user;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import com.guillaumevdn.gcore.lib.concurrency.RWArrayList;
import com.guillaumevdn.gcore.lib.serialization.data.DataIO;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.wrapper.WrapperInteger;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestPathObject;

/**
 * @author GuillaumeVDN
 */
public class QuestHistory {

	private final RWArrayList<QuestHistoryElement> elements;  // first element is always the latest

	public QuestHistory() {
		this(new RWArrayList<>(5));
	}

	public QuestHistory(RWArrayList<QuestHistoryElement> elements) {
		this.elements = elements;
	}

	// ----- queries caches
	private transient Map<Integer, List<QuestHistoryElement>> cacheGetElements = new HashMap<>();
	private void clearQueriesCaches() {
		cacheGetElements.clear();
	}

	// ----- get
	public boolean isEmpty() {
		return elements.isEmpty();
	}

	public void iterateElements(Consumer<QuestHistoryElement> consumer) {
		elements.forEach(consumer);
	}

	public List<ElementModel> getModels() {
		return elements.streamResult(s -> s.map(elem -> elem.getModelId()).distinct().map(modelId -> ConfigQC.models.getElement(modelId).orNull()).filter(elem -> elem != null).collect(Collectors.toList()));
	}

	public List<QuestHistoryElement> getElements(String modelId, Collection<QuestEndType> endTypes, long underMillis) {
		int hash = Objects.hash(modelId, endTypes, underMillis);
		List<QuestHistoryElement> cache = cacheGetElements.get(hash);
		if (cache == null) {
			cache = elements.streamResult(s -> s
					.filter(element -> (modelId == null || element.getModelId().equalsIgnoreCase(modelId)) && (endTypes == null || endTypes.isEmpty() || endTypes.contains(element.getEndType())) && (underMillis <= 0L || System.currentTimeMillis() - element.getEnded() <= underMillis))
					.collect(Collectors.toList())
					);
		}
		return cache;
	}

	public int countElements(String modelId, Collection<QuestEndType> endTypes) {
		return countElements(modelId, endTypes, -1L);
	}

	public int countElements(String modelId, Collection<QuestEndType> endTypes, long underMillis) {
		return getElements(modelId, endTypes, underMillis).size();  // since we use a cache, it's fine to call getElements instead of counting a stream
	}

	public boolean hasElement(String modelId, Collection<QuestEndType> endTypes) {
		return hasElement(modelId, endTypes, -1L);
	}

	public boolean hasElement(String modelId, Collection<QuestEndType> endTypes, long underMillis) {
		return !getElements(modelId, endTypes, underMillis).isEmpty();  // since we use a cache, it's fine to call getElements instead of using a stream
	}

	public QuestHistoryElement getLatestElement(String modelId, Collection<QuestEndType> endTypes) {
		return getLatestElement(modelId, endTypes, -1L);
	}

	public QuestHistoryElement getLatestElement(String modelId, Collection<QuestEndType> endTypes, long underMillis) {
		List<QuestHistoryElement> elements = getElements(modelId, endTypes, underMillis);  // since we use a cache, it's fine to call getElements instead of using a stream
		return elements.isEmpty() ? null : elements.get(0);
	}

	// ----- set
	public void addElement(UserQC user, QuestHistoryElement element) {
		elements.add(0, element);
		user.setToSave();
		clearQueriesCaches();
	}

	public int removeElements(UserQC user, String modelId) {
		return removeElements(user, modelId, null, -1L, Integer.MAX_VALUE);
	}

	public int removeElements(UserQC user, String modelId, Collection<QuestEndType> endTypes, long underMillis, int amount) {
		WrapperInteger removedCount = WrapperInteger.of(0);
		WrapperInteger remaining = WrapperInteger.of(amount);
		elements.iterate((element, it) -> {
			if ((modelId == null || element.getModelId().equalsIgnoreCase(modelId)) && (endTypes == null || endTypes.isEmpty() || endTypes.contains(element.getEndType())) && (underMillis <= 0L || System.currentTimeMillis() - element.getEnded() <= underMillis)) {
				it.remove();
				removedCount.alter(1);
				if (remaining.alter(-1) <= 0) {
					it.stop();
				}
			}
		});
		if (removedCount.get() != 0) {
			user.setToSave();
		}
		clearQueriesCaches();
		return removedCount.get();
	}

	public void clear(UserQC user) {
		if (!elements.isEmpty()) {
			elements.clear();
			user.setToSave();
			clearQueriesCaches();
		}
	}

	// ----- write
	public void write(DataIO writer) {
		writer.writeSerializedList("elements", elements.streamResult(s -> s
				.map(element -> {
					String serializedPath = element.getFollowedPath().isEmpty() ? "null" : "";
					for (int i = 0; i < element.getFollowedPath().size(); ++i) {
						QuestPathObject pathObject = element.getFollowedPath().get(i);
						serializedPath += pathObject.toString();
						if (i + 1 < element.getFollowedPath().size()) serializedPath += "-";
					}
					return element.getModelId()
							+ "@" + (element.getPlayers().size() <= 1 ? "null" : StringUtils.toTextString(",", element.getPlayers()))
							+ "@" + element.getStarted()
							+ "@" + element.getEnded()
							+ "@" + element.getPauseTime()
							+ "@" + element.getStartCause()
							+ "@" + element.getStopCause()
							+ "@" + element.getEndType()
							+ "@" + serializedPath;
				}).collect(Collectors.toList())
				));
	}

}
