package com.guillaumevdn.questcreator.lib.element.container;

import java.util.List;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDouble;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementItemCheck;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItem;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
import com.guillaumevdn.gcore.lib.element.type.list.ElementItemList;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemReference;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;

/**
 * @author GuillaumeVDN
 */
public class ElementItemObjective extends ContainerElement {

	private ElementItem item;
	private ElementItemList items;
	private ElementItemCheck check;
	private ElementDouble goal;
	private ElementBoolean take;
	private ElementDouble initialProgression;

	public ElementItemObjective(Element parent, String id, boolean allowInitialProgression, boolean allowMultipleItems, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
		item = addItem("item", Need.optional(), ElementItemMode.MATCH, TextEditorQC.descriptionObjectTypeGenericItemObjectiveItem);
		items = !allowMultipleItems ? null
				: addItemList("items", Need.optional(), ElementItemMode.MATCH, TextEditorQC.descriptionObjectTypeGenericItemObjectiveItems);
		check = addItemCheck("check", Need.optional(ItemCheck.ExactSame), TextEditorQC.descriptionObjectTypeGenericItemObjectiveCheck);
		goal = addDouble("goal", Need.optional(1d), 1d, Double.MAX_VALUE, TextEditorQC.descriptionObjectTypeGenericItemObjectiveGoal);
		take = addBoolean("take", Need.optional(false), TextEditorQC.descriptionObjectTypeGenericItemObjectiveTake);
		initialProgression = !allowInitialProgression ? null
				: addDouble("initial_progression", Need.optional(0d), TextEditorQC.descriptionQuestObjectInitialProgression);

	}

	// ----- get
	public ElementItem _getItem() {
		return item;
	}

	public ElementItemList _getItems() {
		return items;
	}

	public ElementItemCheck getCheck() {
		return check;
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

	// ----- match
	public boolean match(ItemStack playerItem, Replacer replacer) {
		final boolean containsItem = _getItem().readContains();
		final boolean containsItems = _getItems() != null && _getItems().readContains() && !_getItems().isEmpty();
		if (!containsItem && !containsItems) { // no configured items = allow any
			return true;
		}
		ItemCheck check = getCheck().parse(replacer).orElse(ItemCheck.ExactSame);
		if (containsItem /* important! since it's an ItemReference, it would be considered as empty and thus allow any item */ && ItemUtils.match(playerItem,
				ItemReference.of(_getItem(), replacer), check)) {
			return true;
		}
		if (containsItems && _getItems().values().stream().anyMatch(refIt -> ItemUtils.match(playerItem, ItemReference.of(refIt, replacer), check))) {
			return true;
		}
		return false;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return item.editorIconType();
	}

	@Override
	public List<String> editorCurrentValue() {
		return CollectionUtils.asList(NumberUtils.round(goal.parseGeneric().orElse(1d), 0) + "x "
				+ item.parseGeneric().ifPresentMap(it -> ItemUtils.describeSingleLine(it)).orElse("(any)"));
	}

}
