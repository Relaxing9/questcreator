package be.pyrrh4.questcreator.model.object.type.server;

import java.util.List;

import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPMat;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerBlockPlace extends TimerObject {

	// base
	private PPMat blockType = addComponent(new PPMat("block_type", this, null, false, 18, EditorGUI.ICON_BLOCK, PCLocale.GUI_GENERIC_EDITOR_BLOCKTYPELORE.getLines()));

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

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Mat blockType = getBlockType(leader);
		// base
		if (getLocation().isBase()) {
			blockType.setBlock(getLocation().getBase(leader).getBlock());
		}
		// base with near
		else if (getLocation().isBaseWithNear()) {
			for (Block block : Utils.getBlocksAround(getLocation().getBase(leader), getLocation().getNear(leader))) {
				blockType.setBlock(block);
			}
		}
		// base with bound
		else if (getLocation().isBaseWithBound()) {
			Block base = getLocation().getBase(leader).getBlock();
			Block bound = getLocation().getBound(leader).getBlock();
			double x1 = base.getX(), y1 = base.getY(), z1 = base.getZ();
			double x2 = bound.getX(), y2 = bound.getY(), z2 = bound.getZ();
			double minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
			double minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
			double minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
			World world = base.getWorld();
			for (int x = (int) minX; x <= (int) maxX; x++) {
				for (int y = (int) minY; y <= (int) maxY; y++) {
					for (int z = (int) minZ; z <= (int) maxZ; z++) {
						blockType.setBlock(world.getBlockAt(x, y, z));
					}
				}
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
