package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerPickupItemEvent;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.container.CPItem;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;


public class ObjectPlayerItemPickup extends EventObject<PlayerPickupItemEvent> {

	// base
	private CPItem item = addComponent(new CPItem("item", this, false, SETTINGS_SLOT_START, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerItemPickup(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_ITEM_PICKUP, PlayerPickupItemEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPItem getItem() {
		return item;
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().toPlayer();
		Integer itemAmount = item.getAmount(leader);
		progress.setGoal(itemAmount == null || itemAmount <= 1 ? getAmount(leader).doubleValue() : itemAmount.doubleValue());
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, PlayerPickupItemEvent event, Player player) {
		Item pickup = event.getItem();
		Player leader = quest.getLeader().toPlayer();
		Bukkit.getLogger().info("expecting " + item.getType(leader) + ", this is " + Mat.fromItem(pickup.getItemStack()));
		if (getLocation().isValid(pickup.getLocation(), false, player, leader)
				&& item.isValid(pickup.getItemStack(), false, leader)) {
			// check progress conditions
			ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
			if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
				return BranchProgressAttemptResult.NONE;
			} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
				return BranchProgressAttemptResult.COMPLETE;
			}
			// progress conditions are valid, continue
			int remaining = (int) (progress.getGoal() - progress.getCurrent());
			progress.alterCurrent(pickup.getItemStack().getAmount());
			if (item.getRemoveAfterAction(leader)) {
				event.setCancelled(true);
				if (pickup.getItemStack().getAmount() > remaining) {
					pickup.getItemStack().setAmount(pickup.getItemStack().getAmount() - remaining);
				} else {
					pickup.remove();
				}
			}
			return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
		}
		return BranchProgressAttemptResult.NONE;
	}

}
