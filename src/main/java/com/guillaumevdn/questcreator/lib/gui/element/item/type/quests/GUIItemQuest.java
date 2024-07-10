package com.guillaumevdn.questcreator.lib.gui.element.item.type.quests;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.sound.Sound;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.tuple.IntegerPair;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public class GUIItemQuest extends GUIItem {

	private ElementModel model;
	private QuestStatus status;

	public GUIItemQuest(ElementModel model, QuestStatus status, String id, ItemStack item) {
		super(id, item);
		this.model = model;
		this.status = status;
	}

	public GUIItemQuest(ElementModel model, QuestStatus status, String id, ItemStack item, Consumer<ClickCall> clickPerformer) {
		super(id, item, clickPerformer);
		this.model = model;
		this.status = status;
	}

	public GUIItemQuest(ElementModel model, QuestStatus status, String id, ItemStack item, Sound clickSound, Map<ClickType, Consumer<ClickCall>> overrideClicks,
			Consumer<ClickCall> clickPerformer) {
		super(id, item, clickSound, overrideClicks, clickPerformer);
		this.model = model;
		this.status = status;
	}

	public GUIItemQuest(ElementModel model, QuestStatus status, String id, List<IntegerPair> preferredLocations, ItemStack item) {
		super(id, preferredLocations, item);
		this.model = model;
		this.status = status;
	}

	public GUIItemQuest(ElementModel model, QuestStatus status, String id, List<IntegerPair> preferredLocations, ItemStack item,
			Consumer<ClickCall> clickPerformer) {
		super(id, preferredLocations, item, clickPerformer);
		this.model = model;
		this.status = status;
	}

	public GUIItemQuest(ElementModel model, QuestStatus status, String id, List<IntegerPair> preferredLocations, ItemStack item, Sound clickSound,
			Map<ClickType, Consumer<ClickCall>> overrideClicks, Consumer<ClickCall> clickPerformer) {
		super(id, preferredLocations, item, clickSound, overrideClicks, clickPerformer);
		this.model = model;
		this.status = status;
	}

	public ElementModel getModel() {
		return model;
	}

	public QuestStatus getStatus() {
		return status;
	}

}
