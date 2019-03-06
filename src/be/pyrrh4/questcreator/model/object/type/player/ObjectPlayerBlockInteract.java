package be.pyrrh4.questcreator.model.object.type.player;

import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.list.LPItem;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPMat;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.EventObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerBlockInteract extends EventObject<PlayerInteractEvent> {

	// base
	private PPMat blockType = addComponent(new PPMat("block_type", this, null, false, 18, EditorGUI.ICON_BLOCK, PCLocale.GUI_GENERIC_EDITOR_BLOCKTYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private LPItem items = addComponent(new LPItem("items", this, true, 20, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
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
		progress.setGoal(getAmount(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerInteractEvent event, Player player) {
		if (event.getAction().toString().contains("CLICK_BLOCK")) {
			Block block = event.getClickedBlock();
			Player leader = quest.getLeader().getPlayer();
			Mat blockType = getBlockType(leader);
			ClickType clickType = getClickType(leader);
			if (getLocation().isValid(block.getLocation(), player, leader) && (blockType != null ? blockType.isMat(block) : true) && items.contains(player, leader) && (clickType == null ? true : clickType.toString().equals(event.getAction().toString().replace("_BLOCK", "")))) {
				progress.alterCurrent(1D);
				if (progress.isComplete()) {
					items.take(player, leader);// FIXME v5 : "take after completion"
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
