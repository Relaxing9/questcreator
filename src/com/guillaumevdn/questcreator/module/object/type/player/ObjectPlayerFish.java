package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.container.CPItem;
import com.guillaumevdn.gcore.lib.parseable.container.CPMob;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.util.ServerVersion;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectPlayerFish extends EventObject<PlayerFishEvent> {

	// base
	private CPMob mob = addComponent(new CPMob("mob", this, false, SETTINGS_SLOT_START, EditorGUI.ICON_MOB, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE.getLines()));
	private CPItem item = addComponent(new CPItem("item", this, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
	private PPEnum<CaughtTolerance> caughtTolerance = addComponent(new PPEnum<CaughtTolerance>("caught_tolerance", this, CaughtTolerance.FISH.name(), CaughtTolerance.class, "caught tolerance", false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CAUGHTTOLERANCELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 3, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerFish(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_FISH, PlayerFishEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPMob getMob() {
		return mob;
	}

	public CPItem getItem() {
		return item;
	}

	public PPEnum getCaughtTolerance() {
		return caughtTolerance;
	}

	public CaughtTolerance getCaughtTolerance(Player parser) {
		return caughtTolerance.getParsedValue(parser);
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
		double itemAmount = item.getAmount(leader);
		progress.setGoal(itemAmount > 1 ? itemAmount : getAmount(leader).doubleValue());
	}

	private List<Player> BITE = new ArrayList<Player>();

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, PlayerFishEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		PlayerFishEvent.State state = event.getState();
		CaughtTolerance caughtTolerance = getCaughtTolerance(leader);
		if (caughtTolerance == null) return BranchProgressAttemptResult.NONE;
		// caught an entity
		if (event.getState().equals(PlayerFishEvent.State.CAUGHT_ENTITY) && caughtTolerance.getAllowEntity()) {
			if (mob.isValid(event.getCaught(), leader)
					&& getLocation().isValid(event.getCaught().getLocation(), player, leader)) {
				// check progress conditions
				ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
				if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
					return BranchProgressAttemptResult.NONE;
				} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
					return BranchProgressAttemptResult.COMPLETE;
				}
				// progress conditions are valid, continue
				progress.alterCurrent(1D);
				return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
			}
		}
		// caught a fish
		else if (event.getState().equals(PlayerFishEvent.State.CAUGHT_FISH) && caughtTolerance.getAllowFish()) {
			// make sure the player was in BITE state (because he could just grab a random item on the ground, not in water, see #111)
			// also in 1.8 there's no BITE state so don't check it
			if (ServerVersion.CURRENT.isOrLess(ServerVersion.MC_1_8) ? true : BITE.contains(player)) {
				ItemStack stack = ((Item) event.getCaught()).getItemStack();
				if (item.isValid(stack, false, leader)
						&& getLocation().isValid(event.getCaught().getLocation(), player, leader)) {
					// check progress conditions
					ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
					if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
						return BranchProgressAttemptResult.NONE;
					} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
						return BranchProgressAttemptResult.COMPLETE;
					}
					// progress conditions are valid, continue
					progress.alterCurrent(stack.getAmount());
					return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
				}
			}
		}
		// update bite state
		if (ServerVersion.CURRENT.isAtLeast(ServerVersion.MC_1_9)) {
			if (state.equals(PlayerFishEvent.State.BITE)) {
				BITE.add(player);
			} else {
				BITE.remove(player);
			}
		}
		return BranchProgressAttemptResult.NONE;
	}

	// caught tolerance
	public static enum CaughtTolerance {

		// values
		FISH_AND_ENTITY(true, true),
		FISH(true, false),
		ENTITY(false, true);

		// base
		private boolean allowFish, allowEntity;

		private CaughtTolerance(boolean allowFish, boolean allowEntity) {
			this.allowFish = allowFish;
			this.allowEntity = allowEntity;
		}

		// get
		public boolean getAllowFish() {
			return allowFish;
		}

		public boolean getAllowEntity() {
			return allowEntity;
		}

	}

}
