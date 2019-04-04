package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.quest.BranchProgression;
import com.guillaumevdn.questcreator.quest.ObjectProgression;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.event.PlayerFireBlockEvent;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPMat;

public class ObjectPlayerBlockFire extends EventObject<PlayerFireBlockEvent> {

	// base
	private PPMat blockType = addComponent(new PPMat("block_type", this, null, false, 18, EditorGUI.ICON_BLOCK, GLocale.GUI_GENERIC_EDITOR_BLOCKTYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerBlockFire(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_BLOCK_FIRE, PlayerFireBlockEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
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

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerFireBlockEvent event, Player player) {
		Block block = event.getBlock();
		Player leader = quest.getLeader().toPlayer();
		Mat blockType = getBlockType(leader);
		if (getLocation().isValid(block.getLocation(), player, leader) && (blockType != null ? blockType.isMat(block) : true)) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
