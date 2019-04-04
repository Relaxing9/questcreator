package be.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.enchantment.EnchantItemEvent;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.EventObject;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.container.CPItem;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;

public class ObjectPlayerItemEnchant extends EventObject<EnchantItemEvent> {

	// base
	private CPItem item = addComponent(new CPItem("item", this, false, 18, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerItemEnchant(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_ITEM_ENCHANT, EnchantItemEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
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
		Player leader = quest.getLeader().toPlayer();
		Integer itemAmount = item.getAmount(leader);
		progress.setGoal(itemAmount == null || itemAmount <= 1 ? getAmount(leader).doubleValue() : itemAmount.doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, EnchantItemEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		if (getLocation().isValid(event.getEnchantBlock() == null ? player.getLocation() : event.getEnchantBlock().getLocation(), player, leader) && item.isValid(event.getItem(), false, leader)) {
			progress.alterCurrent(event.getItem().getAmount());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
