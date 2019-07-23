package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDeathEvent;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.list.LPItem;
import com.guillaumevdn.gcore.lib.parseable.list.LPMob;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPText;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;

// TODO : add setting must kill by projectile (and check last damage to entities with projectiles)
public class ObjectPlayerMobKill extends EventObject<EntityDeathEvent> {

	// base
	private LPMob mob = addComponent(new LPMob("mobs", this, false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_MOB, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 1, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private LPItem items = addComponent(new LPItem("items", this, false, QObject.SETTINGS_SLOT_START_36 + 2, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
	private PPInteger itemsNeeded = addComponent(new PPInteger("items_needed", this, "100", 1, Integer.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 3, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSNEEDEDLORE.getLines()));
	private PPText itemErrorMessage = addComponent(new PPText("items_error_message", this, Utils.emptyList(), false, QObject.SETTINGS_SLOT_START_36 + 4, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ITEMERRORMESSAGELORE.getLines()));

	public ObjectPlayerMobKill(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_MOB_KILL, EntityDeathEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public LPMob getMob() {
		return mob;
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	public LPItem getItems() {
		return items;
	}

	public PPInteger getItemsNeeded() {
		return itemsNeeded;
	}

	public Integer getItemsNeeded(Player parser) {
		return itemsNeeded.getParsedValue(parser);
	}

	public PPText getItemErrorMessage() {
		return itemErrorMessage;
	}

	public Text getItemErrorMessage(Player parser) {
		return itemErrorMessage.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, EntityDeathEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		if (getLocation().isValid(event.getEntity().getLocation(), player, leader)
				&& mob.isValid(event.getEntity(), leader)) {
			// hasn't the items
			int itemsNeeded = getItemsNeeded(leader);
			if (!items.contains(player, leader, itemsNeeded)) {
				Text message = getItemErrorMessage(leader);
				if (message != null) message.send(player);
				return CallResult.NONE;
			}
			// progress conditions
			if (!checkAndTakeProgressConditions(quest)) {
				return CallResult.NONE;
			}
			// take items and progress
			progress.alterCurrent(1D);
			items.take(player, leader, false, itemsNeeded);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
