package be.pyrrh4.questcreator.model.object.type.player;

import java.util.List;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerPickupItemEvent;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.container.CPItem;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.EventObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;


public class ObjectPlayerItemPickup extends EventObject<PlayerPickupItemEvent> {

	// base
	private CPItem item = addComponent(new CPItem("item", this, false, 18, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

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
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Integer itemAmount = item.getAmount(leader);
		progress.setGoal(itemAmount == null || itemAmount <= 1 ? getAmount(leader).doubleValue() : itemAmount.doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerPickupItemEvent event, Player player) {
		Item pickup = event.getItem();
		Player leader = quest.getLeader().getPlayer();
		if (getLocation().isValid(pickup.getLocation(), false, player, leader) && item.isValid(pickup.getItemStack(), false, leader)) {
			progress.alterCurrent(pickup.getItemStack().getAmount());
			if (item.getRemoveAfterAction(leader)) {
				event.setCancelled(true);
				pickup.remove();
			}
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
