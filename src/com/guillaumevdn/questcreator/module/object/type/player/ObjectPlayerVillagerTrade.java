package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.event.PlayerTradedVillagerEvent;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.container.CPItem;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.list.LPItem;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;

public class ObjectPlayerVillagerTrade extends EventObject<PlayerTradedVillagerEvent> {

	// base
	private LPItem givenItems = addComponent(new LPItem("given_items", this, false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VILLAGERGIVENITEMSLORE.getLines()));
	private LPItem receivedItems = addComponent(new LPItem("received_items", this, false, QObject.SETTINGS_SLOT_START_36 + 1, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VILLAGERRECEIVEDITEMSLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 2, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerVillagerTrade(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_VILLAGER_TRADE, PlayerTradedVillagerEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public LPItem getGivenItems() {
		return givenItems;
	}

	public LPItem getReceivedItems() {
		return receivedItems;
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerTradedVillagerEvent event, Player player) {
		// location
		Player leader = quest.getLeader().toPlayer();
		if (!getLocation().isValid(player, leader)) {
			return CallResult.NONE;
		}
		// check for given items
		List<ItemData> given = new ArrayList<ItemData>();
		for (CPItem it : givenItems.getElements().values()) {
			given.add(it.getParsedValue(leader));
		}
		if (!given.isEmpty()) {
			if (!containsAll(event.getGiven().values(), given)) {
				return CallResult.NONE;
			}
		}
		// check for received items
		List<ItemData> received = new ArrayList<ItemData>();
		for (CPItem it : receivedItems.getElements().values()) {
			received.add(it.getParsedValue(leader));
		}
		if (!received.isEmpty()) {
			if (!containsAll(event.getReceived().values(), received)) {
				return CallResult.NONE;
			}
		}
		// progress conditions
		if (!checkAndTakeProgressConditions(quest)) {
			return CallResult.NONE;
		}
		// progress
		progress.alterCurrent(1);
		return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
	}

	private boolean containsAll(Collection<ItemStack> list, Collection<ItemData> mustHave) {
		// check must have items
		for (ItemData must : mustHave) {
			int count = 0;
			for (ItemStack it : list) {
				if (must.isSimilar(it)) {
					count += it.getAmount();
				}
				if (count >= must.getAmount()) break;// stop checking if it's good
			}
			// doesn't have
			if (count < must.getAmount()) {
				return false;
			}
		}
		// seems good
		return true;
	}

}
