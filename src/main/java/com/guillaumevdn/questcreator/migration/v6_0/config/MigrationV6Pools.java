package com.guillaumevdn.questcreator.migration.v6_0.config;

import java.io.IOException;
import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.migration.Migration;
import com.guillaumevdn.gcore.migration.YMLMigrationReading;
import com.guillaumevdn.gcore.migration.YMLMigrationWriting;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6Pools {

	static void migratePool(Migration migration, YMLMigrationReading src, String o, YMLMigrationWriting target) throws IOException {
		// time frames
		for (String k : src.readKeysForSection(o + ".time_frames")) {
			migrateTimeFrame(src, o + ".time_frames." + k, target, "time_frames." + k);
		}
		// misc
		target.write("order", src.readString(o + ".start_type", null));
		target.write("amount", src.readString(o + ".active_amount", null));
		// quests
		boolean resetTokensOnProcess = src.readBoolean(o + ".reset_tokens_on_process", true);
		for (String k : src.readKeysForSection(o + ".quests")) {
			migrateQuest(src, o + ".quests." + k, target, "quests." + k, resetTokensOnProcess);
		}
		// done
		migration.countMod();
	}

	private static void migrateTimeFrame(YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		String type = src.readString(o + ".type", null);
		if (type != null) {
			if (type.equals("DAILY")) {
				target.write(n + ".type", "DAILY");
			}
			else if (type.equals("WEEKLY")) {
				target.write(n + ".type", "WEEKLY");
			}
			else if (type.equals("MONTHLY")) {
				target.write(n + ".type", "MONTHLY");
			}
			else if (type.equals("DAY_OF_WEEK")) {
				target.write(n + ".type", "WEEKLY");
				target.write(n + ".start.day_of_week", src.readString(o + ".start_day", null));
				target.write(n + ".start.hour", 0);
				target.write(n + ".start.minute", 0);
				target.write(n + ".end.day_of_week", src.readString(o + ".end_day", null));
				target.write(n + ".end.hour", 23);
				target.write(n + ".end.minute", 59);
			}
		}
	}

	private static void migrateQuest(YMLMigrationReading src, String o, YMLMigrationWriting target, String n, boolean resetTokensOnProcess) {
		target.write(n + ".pre_reset_tokens", resetTokensOnProcess);
		target.write(n + ".pre_stop", src.readString(o + ".force_stop", null));
		target.write(n + ".pre_reset_history", src.readString(o + ".force_reset", null));
		target.write(n + ".selected_stop", src.readString(o + ".stop", null));
		target.write(n + ".selected_reset_history", src.readString(o + ".reset", null));
		target.write(n + ".min_tokens", src.readString(o + ".tokens", null));
		target.write(n + ".max_tokens", src.readString(o + ".tokens", null));
		// refund_token_on_end_types
		List<QuestEndType> refundTokenOnEndTypes = CollectionUtils.asList(QuestEndType.COOP_LEAVE);
		if (src.readBoolean(o + ".refund_token_if_fail", true)) {
			refundTokenOnEndTypes.add(QuestEndType.FAIL);
		}
		if (src.readBoolean(o + ".refund_token_if_cancel", true)) {
			refundTokenOnEndTypes.add(QuestEndType.CANCEL);
		}
		if (src.readBoolean(o + ".refund_token_if_success", false)) {
			refundTokenOnEndTypes.add(QuestEndType.SUCCESS);
		}
		target.write(n + ".refund_token_on_end_types", refundTokenOnEndTypes);
	}

}
