package com.guillaumevdn.questcreator.lib.element.map;

import java.util.Map;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParseableMapElement;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsedCache;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItem;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
import com.guillaumevdn.gcore.lib.element.type.map.ElementEnumMap;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestStatusItemMap extends ElementEnumMap<QuestStatus, ElementItem> implements ParseableMapElement<QuestStatus, ItemStack, ElementItem> {

	public ElementQuestStatusItemMap(Element parent, String id, Need need, Text editorDescription) {
		super(QuestStatus.class, parent, id, need, editorDescription, map -> {
			for (QuestStatus state : QuestStatus.values()) {
				map.put(state, state.getIcon());
			}
		});
	}

	// ----- add
	@Override
	public ElementItem createElement(String elementId) {
		return new ElementItem(this, elementId, Need.optional(), ElementItemMode.BUILDABLE, null);
	}

	// ----- parsing
	private ParsedCache<Map<QuestStatus, ItemStack>> cache = new ParsedCache<>();

	@Override
	public ParsedCache<Map<QuestStatus, ItemStack>> getCache() {
		return hasParseableLocations() ? null : cache;
	}

	@Override
	public final void resetCache() {
		cache.clear();
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.APPLE;
	}

}
