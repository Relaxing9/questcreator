package com.guillaumevdn.questcreator.lib.element.container;

import java.util.List;

import com.guillaumevdn.gcore.lib.block.BlockState;
import com.guillaumevdn.gcore.lib.block.ElementBlockStateList;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDouble;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementMatList;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;

/**
 * @author GuillaumeVDN
 */
public class ElementBlockObjective extends ContainerElement {

	private ElementMatList types;
	private ElementBlockStateList states;
	private ElementInteger statesRequiredCount;
	private ElementDouble goal;
	private ElementDouble initialProgression;

	public ElementBlockObjective(Element parent, String id, boolean allowStates, boolean allowInitialProgression, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
		types = addMatList("types", Need.optional(), TextEditorQC.descriptionObjectTypeGenericBlockObjectiveTypes);
		states = !allowStates ? null : addBlockStateList("states", Need.optional(), TextEditorQC.descriptionObjectTypeGenericBlockObjectiveStates);
		statesRequiredCount = !allowStates ? null
				: addInteger("states_required_count", Need.optional(), TextEditorQC.descriptionObjectTypeGenericBlockObjectiveStatesRequiredCount);
		goal = addDouble("goal", Need.optional(1d), 1d, Double.MAX_VALUE, TextEditorQC.descriptionObjectTypeGenericBlockObjectiveGoal);
		initialProgression = !allowInitialProgression ? null
				: addDouble("initial_progression", Need.optional(0d), TextEditorQC.descriptionQuestObjectInitialProgression);
	}

	// ----- get
	public ElementMatList getTypes() {
		return types;
	}

	public ElementBlockStateList getStates() {
		return states;
	}

	public ElementInteger getStatesRequiredCount() {
		return statesRequiredCount;
	}

	public ElementDouble getGoal() {
		return goal;
	}

	public ElementDouble getInitialProgression() {
		return initialProgression;
	}

	// ----- match
	public boolean match(org.bukkit.block.BlockState block, Replacer replacer) {
		List<Mat> types = getTypes().parse(replacer).orEmptyList();
		if (!types.isEmpty() && !types.contains(Mat.fromBlock(block).orElse(null))) {
			// Bukkit.getLogger().info("types " + types + ", matblock " + Mat.fromBlock(block).orElse(null));
			return false;
		}
		if (getStates() != null) {
			List<BlockState> states = getStates().parse(replacer).orEmptyList();
			if (!states.isEmpty()) {
				// Bukkit.getLogger().info("has states " + states);
				Integer requiredCount = getStatesRequiredCount().directParseOrNull(replacer);
				if (requiredCount == null || requiredCount >= states.size()) {
					// require all states
					if (!states.stream().allMatch(state -> state.getType().has(state, block))) {
						return false;
					}
				} else {
					// require a certain amount of states
					if (states.stream().filter(state -> state.getType().has(state, block)).count() < requiredCount) {
						return false;
					}
				}
			}
		}
		return true;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.APPLE;
	}

	@Override
	public List<String> editorCurrentValue() {
		return CollectionUtils.asList(NumberUtils.round(goal.parseGeneric().orElse(1d), 0) + "x "
				+ types.parseGeneric().ifPresentMap(value -> StringUtils.toTextString("/", value)).orElse("(any)"));
	}

}
