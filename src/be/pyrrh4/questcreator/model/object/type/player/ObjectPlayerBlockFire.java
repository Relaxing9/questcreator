package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.event.PlayerFireBlockEvent;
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

public class ObjectPlayerBlockFire extends AbstractEventQuestObject<PlayerFireBlockEvent> {

	// base
	public ObjectPlayerBlockFire(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_BLOCK_FIRE, PlayerFireBlockEvent.class);
		registerSetting(new BlockSetting(this, "block", true, EditorGUI.ICON_BLOCK, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_BLOCKLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getLoadSetting("block", BlockSetting.class).getAmount(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerFireBlockEvent event, Player player) {
		Block block = event.getBlock();
		LocationSetting loc = getLoadSetting("location");
		BlockSetting blockSetting = getLoadSetting("block");
		if (loc.isValid(player, block.getLocation()) && blockSetting.isValid(block, quest.getLeader().getPlayer())) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
