package com.guillaumevdn.questcreator.lib.object;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.string.StringUtils;

/**
 * @author GuillaumeVDN
 */
public final class ObjectProgression implements Cloneable {

	private final RWLowerCaseHashMap<RWDoublePair> parts;

	public ObjectProgression(double defaultGoal) {
		this(0d, defaultGoal);
	}

	public ObjectProgression(double defaultCurrent, double defaultGoal) {
		parts = new RWLowerCaseHashMap<>(5, 1f);
		setDefault(defaultCurrent, defaultGoal);
	}

	public ObjectProgression(Map<String, Double> goals) {
		parts = new RWLowerCaseHashMap<>(5, 1f);
		goals.forEach((id, goal) -> setPart(id, 0d, goal));
	}

	public ObjectProgression(RWLowerCaseHashMap<RWDoublePair> parts) {
		this.parts = parts;
	}

	// ----- get
	public Set<String> copyKeys() {
		return parts.copyKeys();
	}

	public void iterateParts(BiConsumer<String, RWDoublePair> consumer) {
		parts.forEach(consumer);
	}

	public String serializeParts() {
		List<String> parts = new ArrayList<>();
		iterateParts((partId, value) -> parts.add(partId + "/" + value.getA() + "/" + value.getB()));
		return StringUtils.toTextString(",", parts);
	}

	public RWDoublePair getDefault() {
		RWDoublePair pair = getPart("default");
		if (pair != null) {
			return pair;
		}
		// reset and create default
		// can happen when we change the type of an object while saved ; this is planned to just avoid console spamming and
		// errors, but the object will most likely either be skipped or stuck because of invalid progression
		parts.clear();
		setDefault(0d, 1d);
		throw new Error("didn't find default part, most likely due to object configuration change ; reset to default 0/1 ; object might loop !");
	}

	public RWDoublePair getPart(String id) {
		RWDoublePair part = parts.get(id);
		if (part == null && id.equalsIgnoreCase("a")) { // if part 'a' is unknown, attempt to convert it from the default one if present ; might happen after
														// data conversion (for BLOCKS objects for instance who previously had no part but just default)
			RWDoublePair def = parts.get("default");
			if (def != null) {
				parts.put("a", def);
				parts.remove("default");
				return def;
			}
		}
		return part;
	}

	public RWDoublePair createMergedPart() {
		return RWDoublePair.of(parts.streamResultValues(s -> s.mapToDouble(RWDoublePair::getA).sum()),
				parts.streamResultValues(s -> s.mapToDouble(RWDoublePair::getB).sum()));
	}

	public boolean isComplete() {
		return parts.streamResultValues(s -> s.allMatch(RWDoublePair::aAtLeastB));
	}

	public boolean isComplete(String partId) {
		RWDoublePair part = getPart(partId);
		return part != null && part.aAtLeastB();
	}

	public double getCurrentTotal() {
		return parts.streamResultValues(s -> s.mapToDouble(part -> part.getA()).sum());
	}

	public double getGoalTotal() {
		return parts.streamResultValues(s -> s.mapToDouble(part -> part.getB()).sum());
	}

	public double getTotalRatio() {
		double current = getCurrentTotal();
		double goal = getGoalTotal();
		return goal == 0d ? 0d : current / goal;
	}

	// ----- set
	public void setPart(String id, double current, double goal) {
		parts.put(id, RWDoublePair.of(current, goal));
	}

	public void setDefault(double current, double goal) {
		setPart("default", current, goal);
	}

	public void removePart(String id) {
		parts.remove(id);
	}

	public void alterPart(String id, double delta) {
		getPart(id).alterA(delta, true);
	}

	public void completePart(String id) {
		getPart(id).equalizeToB();
	}

	public void alterDefault(double delta) {
		getDefault().alterA(delta, true);
	}

	public void completeDefault() {
		getDefault().equalizeToB();
	}

	public void completeAll() {
		parts.forEach((__, part) -> part.equalizeToB());
	}

	// ----- object
	private ObjectProgression() {
		this.parts = new RWLowerCaseHashMap<>(5, 1f);
	}

	@Override
	public ObjectProgression clone() {
		ObjectProgression clone = new ObjectProgression();
		parts.forEach((id, pair) -> clone.parts.put(id, RWDoublePair.of(pair.getA(), pair.getB())));
		return clone;
	}

	@Override
	public String toString() {
		return parts.toString();
	}

}
