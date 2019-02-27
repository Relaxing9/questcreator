package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.BlockSetting;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerBlockBreak extends AbstractEventQuestObject<BlockBreakEvent> {

	// base
	public ObjectPlayerBlockBreak(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_BLOCK_BREAK, BlockBreakEvent.class);
		registerSetting(new BlockSetting(this, "block", true, EditorGUI.ICON_BLOCK, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_BLOCKLORE.getLines()));
		registerSetting(new SettingBoolean("ignore_silk_touch", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_IGNORESILKTOUCHLORE.getLines()));
	}

	// progress
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getLoadSetting("block", BlockSetting.class).getAmount(quest.getLeader().getPlayer()));
	}

	
	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, BlockBreakEvent event, Player player) {
		Block block = event.getBlock();
		LocationSetting loc = getLoadSetting("location");
		BlockSetting blockSetting = getLoadSetting("block");
		Player leader = quest.getLeader().getPlayer();
		if (loc.isValid(player, block.getLocation()) && blockSetting.isValid(block, leader) && (getSettingBoolean("ignore_silk_touch").getParsed(leader) ? !(player.getItemInHand() != null && player.getItemInHand().getEnchantments().containsKey(Enchantment.SILK_TOUCH)) : true)) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
