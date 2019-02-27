package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerBucketFillEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.util.BucketType;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerBucketFill extends AbstractEventQuestObject<PlayerBucketFillEvent> {

	// base
	public ObjectPlayerBucketFill(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_BUCKET_FILL, PlayerBucketFillEvent.class);
		registerSetting(new SettingEnum<BucketType>("bucket_type", null, false, BucketType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_BUCKETTYPELORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerBucketFillEvent event, Player player) {
		BucketType blockType = BucketType.get(event.getBlockClicked());
		LocationSetting loc = getLoadSetting("location");
		BucketType bucketType = getSettingEnum("bucket_type", BucketType.class).getParsed(quest.getLeader().getPlayer());
		if (loc.isValid(player, player.getLocation()) && (bucketType == null ? true : bucketType.equals(blockType == null ? BucketType.MILK : blockType))) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
