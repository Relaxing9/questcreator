package be.pyrrh4.questcreator.model.object.type.player;

import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPMat;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.EventObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerBlockBreak extends EventObject<BlockBreakEvent> {

	// base
	private PPMat blockType = addComponent(new PPMat("block_type", this, null, false, 18, EditorGUI.ICON_BLOCK, PCLocale.GUI_GENERIC_EDITOR_BLOCKTYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPBoolean ignoreSilkTouch = addComponent(new PPBoolean("ignore_silk_touch", this, "false", false, 20, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESILKTOUCHLORE.getLines()));

	public ObjectPlayerBlockBreak(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_BLOCK_BREAK, BlockBreakEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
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

	public PPBoolean getIgnoreSilkTouch() {
		return ignoreSilkTouch;
	}

	public Boolean getIgnoreSilkTouch(Player parser) {
		return ignoreSilkTouch.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, BlockBreakEvent event, Player player) {
		Block block = event.getBlock();
		Player leader = quest.getLeader().getPlayer();
		Mat blockType = getBlockType(leader);
		if (getLocation().isValid(block.getLocation(), player, leader) && (blockType != null ? blockType.isMat(block) : true) && (getIgnoreSilkTouch(leader) ? !(player.getItemInHand() != null && player.getItemInHand().getEnchantments().containsKey(Enchantment.SILK_TOUCH)) : true)) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
