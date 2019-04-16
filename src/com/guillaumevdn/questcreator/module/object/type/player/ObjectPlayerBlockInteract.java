package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.quest.BranchProgression;
import com.guillaumevdn.questcreator.quest.ObjectProgression;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.list.LPItem;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPMat;

public class ObjectPlayerBlockInteract extends EventObject<PlayerInteractEvent> {

	// base
	private PPMat blockType = addComponent(new PPMat("block_type", this, null, false, 18, EditorGUI.ICON_BLOCK, GLocale.GUI_GENERIC_EDITOR_BLOCKTYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private LPItem items = addComponent(new LPItem("items", this, false, 20, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
	private PPEnum<ClickType> clickType = addComponent(new PPEnum<ClickType>("click_type", this, null, ClickType.class, "click type", false, 21, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CLICKTYPELORE.getLines()));

	public ObjectPlayerBlockInteract(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_BLOCK_INTERACT, PlayerInteractEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPMat getBlockType() {
		return blockType;
	}

	public Mat getBlockType(Player parser) {
		return blockType.getParsedValue(parser);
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

	public PPEnum<ClickType> getClickType() {
		return clickType;
	}

	public ClickType getClickType(Player parser) {
		return clickType.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerInteractEvent event, Player player) {
		if (event.getAction().toString().contains("CLICK_BLOCK")) {
			Block block = event.getClickedBlock();
			Player leader = quest.getLeader().toPlayer();
			Mat blockType = getBlockType(leader);
			ClickType clickType = getClickType(leader);
			if (getLocation().isValid(block.getLocation(), player, leader) && (blockType != null ? blockType.isMat(block) : true) && items.contains(player, leader) && (clickType == null ? true : clickType.toString().equals(event.getAction().toString().replace("_BLOCK", "")))) {
				progress.alterCurrent(1D);
				if (progress.isComplete()) {
					items.take(player, leader, true);
					return CallResult.COMPLETE;
				}
				return CallResult.PROGRESS;
			}
		}
		return CallResult.NONE;
	}

	// click type
	public static enum ClickType {
		RIGHT_CLICK,
		LEFT_CLICK;
	}

}
