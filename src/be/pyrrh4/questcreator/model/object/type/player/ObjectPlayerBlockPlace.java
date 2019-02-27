package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockPlaceEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.BlockSetting;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerBlockPlace extends AbstractEventQuestObject<BlockPlaceEvent> {

	// base
	public ObjectPlayerBlockPlace(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_BLOCK_PLACE, BlockPlaceEvent.class);
		registerSetting(new BlockSetting(this, "block", true, EditorGUI.ICON_BLOCK, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_BLOCKLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		BlockSetting blockSetting = getLoadSetting("block");
		progress.setGoal(blockSetting.getAmount(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, BlockPlaceEvent event, Player player) {
		Block block = event.getBlock();
		BlockSetting blockSetting = getLoadSetting("block");
		LocationSetting loc = getLoadSetting("location");
		Player leader = quest.getLeader().getPlayer();
		if (loc.isValid(player, block.getLocation()) && blockSetting.isValid(block, leader)) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
