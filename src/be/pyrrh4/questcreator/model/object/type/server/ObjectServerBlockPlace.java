package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.BlockSetting;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerBlockPlace extends AbstractTimerQuestObject {

	// base
	public ObjectServerBlockPlace(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_BLOCK_PLACE, LocationSetting.Need.REQUIRED);
		registerSetting(new BlockSetting(this, "block", true, EditorGUI.ICON_BLOCK, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_BLOCKLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		BlockSetting blockSetting = getLoadSetting("block");
		LocationSetting loc = getLoadSetting("location");
		// base
		Player leader = quest.getLeader().getPlayer();
		if (loc.isBase()) {
			blockSetting.set(loc.getBase(leader).getBlock(), leader);
		}
		// base with near
		else if (loc.isBaseWithNear()) {
			for (Block block : Utils.getBlocksAround(loc.getBase(leader), loc.getNear(leader))) {
				blockSetting.set(block, leader);
			}
		}
		// base with bound
		else if (loc.isBaseWithBound()) {
			Block base = loc.getBase(leader).getBlock();
			Block bound = loc.getBound(leader).getBlock();
			double x1 = base.getX(), y1 = base.getY(), z1 = base.getZ();
			double x2 = bound.getX(), y2 = bound.getY(), z2 = bound.getZ();
			double minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
			double minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
			double minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
			World world = base.getWorld();
			for (int x = (int) minX; x <= (int) maxX; x++) {
				for (int y = (int) minY; y <= (int) maxY; y++) {
					for (int z = (int) minZ; z <= (int) maxZ; z++) {
						blockSetting.set(world.getBlockAt(x, y, z), leader);
					}
				}
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
