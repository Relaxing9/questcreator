package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.npc.navigation.Point;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPMat;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.gcore.lib.util.StateSetting;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerBlockPlace extends TimerObject {

	// base
	private PPMat blockType = addComponent(new PPMat("block_type", this, null, false, SETTINGS_SLOT_START, EditorGUI.ICON_BLOCK, GLocale.GUI_GENERIC_EDITOR_BLOCKTYPELORE.getLines()));
	private PPInteger randomMaxAmount = addComponent(new PPInteger("random_max_amount", this, "-1", -1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RANDOMMAXAMOUNT.getLines()));
	private PPStringList blockStates = addComponent(new PPStringList("block_states", this, null, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_BLOCKSTATES.getLines()));

	public ObjectServerBlockPlace(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_BLOCK_PLACE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPMat getBlockType() {
		return blockType;
	}

	public Mat getBlockType(Player parser) {
		return blockType.getParsedValue(parser);
	}

	public PPInteger getRandomMaxAmount() {
		return randomMaxAmount;
	}

	public Integer getRandomMaxAmount(Player parser) {
		return randomMaxAmount.getParsedValue(parser);
	}

	public PPStringList getBlockStates() {
		return blockStates;
	}

	public List<String> getBlockStates(Player parser) {
		return blockStates.getParsedValue(parser);
	}

	public void setBlock(Block block, Mat type, List<StateSetting> states) {
		type.setBlock(block);
		StateSetting.setAll(states, block);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		// progress
		Player leader = quest.getLeader().toPlayer();
		Mat blockType = getBlockType(leader);
		List<StateSetting> states = StateSetting.decode(getBlockStates(leader));
		Integer randomMaxAmount = getRandomMaxAmount(leader);
		// base
		if (getLocation().isBase()) {
			setBlock(getLocation().getBase(leader).getBlock(), blockType, states);
		}
		// base with near
		else if (getLocation().isBaseWithNear()) {
			List<Block> blocks = Utils.getBlocksAround(getLocation().getBase(leader), getLocation().getNear(leader));
			// random amount
			if (randomMaxAmount > 0 && randomMaxAmount < blocks.size()) {
				for (int i = 0; i < randomMaxAmount; ++i) {
					setBlock(blocks.remove(Utils.random(blocks.size())), blockType, states);
				}
			}
			// all blocks
			else {
				for (Block block : blocks) {
					setBlock(block, blockType, states);
				}
			}
		}
		// base with bound
		else if (getLocation().isBaseWithBound()) {
			Block base = getLocation().getBase(leader).getBlock();
			Block bound = getLocation().getBound(leader).getBlock();
			int x1 = base.getX(), y1 = base.getY(), z1 = base.getZ();
			int x2 = bound.getX(), y2 = bound.getY(), z2 = bound.getZ();
			int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
			int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
			int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
			World world = base.getWorld();
			// random amount
			if (randomMaxAmount > 0 && randomMaxAmount < (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1)) {
				List<Point> done = new ArrayList<Point>();
				for (int i = 0; i < randomMaxAmount; ++i) {
					for (int tries = 0; tries < 100; ++tries) {
						Point point = new Point(Utils.random(minX, maxX), Utils.random(minY, maxY), Utils.random(minZ, maxZ));
						if (!done.contains(point)) {
							setBlock(point.toBlock(world), blockType, states);
							done.add(point);
							break;
						}
					}
				}
			}
			// all blocks
			else {
				for (int x = minX; x <= maxX; ++x) {
					for (int y = minY; y <= maxY; ++y) {
						for (int z = minZ; z <= maxZ; ++z) {
							setBlock(world.getBlockAt(x, y, z), blockType, states);
						}
					}
				}
			}
		}
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

}
