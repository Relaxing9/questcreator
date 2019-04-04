package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.quest.BranchProgression;
import com.guillaumevdn.questcreator.quest.ObjectProgression;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;

public class ObjectPlayerButtonClick extends EventObject<PlayerInteractEvent> {

	// base
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerButtonClick(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_BUTTON_CLICK, PlayerInteractEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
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
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerInteractEvent event, Player player) {
		if (event.getClickedBlock() != null && event.getAction().equals(Action.RIGHT_CLICK_BLOCK) ) {
			Player leader = quest.getLeader().toPlayer();
			Block block = event.getClickedBlock();
			if (block.getType().toString().contains("BUTTON") && getLocation().isValid(block.getLocation(), player, leader)) {
				progress.alterCurrent(1D);
				return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
			}
		}
		return CallResult.NONE;
	}

}
