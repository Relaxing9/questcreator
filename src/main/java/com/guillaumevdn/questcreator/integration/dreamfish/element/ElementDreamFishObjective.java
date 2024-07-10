package com.guillaumevdn.questcreator.integration.dreamfish.element;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDouble;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;

/**
 * @author GuillaumeVDN
 */
public class ElementDreamFishObjective extends ContainerElement {

	private ElementStringList fishes = addStringList("fishes", Need.optional(), TextEditorQC.descriptionIntegrationDreamFishObjectiveFishes);
	private ElementDouble goal = addDouble("goal", Need.optional(1d), 1d, Double.MAX_VALUE, TextEditorQC.descriptionIntegrationDreamFishObjectiveGoal);
	private ElementBoolean take = addBoolean("take", Need.optional(false), TextEditorQC.descriptionIntegrationDreamFishObjectiveTake);
	private ElementDouble initialProgression;

	public ElementDreamFishObjective(Element parent, String id, boolean allowInitialProgression, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
		initialProgression = !allowInitialProgression ? null
				: addDouble("initial_progression", Need.optional(0d), TextEditorQC.descriptionQuestObjectInitialProgression);
	}

	// ----- get
	public ElementStringList getFishes() {
		return fishes;
	}

	public ElementDouble getGoal() {
		return goal;
	}

	public ElementDouble getInitialProgression() {
		return initialProgression;
	}

	public ElementBoolean getTake() {
		return take;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return fishes.editorIconType();
	}

	@Override
	public List<String> editorCurrentValue() {
		return CollectionUtils.asList(NumberUtils.round(goal.parseGeneric().orElse(1d), 0) + "x "
				+ fishes.parseGeneric().ifPresentMap(value -> StringUtils.toTextString("/", value)).orElse("(any)"));
	}

}
