package com.guillaumevdn.questcreator.data;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.data.DataBoard;
import com.guillaumevdn.gcore.lib.data.mysql.Query;

public class _Pre5QuestBoard extends DataBoard<_Pre5Quest> {

	// fields
	public Map<UUID, _Pre5Quest> quests = new HashMap<UUID, _Pre5Quest>();

	/**
	 * Get an active quest by its UUID
	 * @param param the quest UUID
	 */
	@Override
	public _Pre5Quest getElement(Object param) {
		if (param instanceof UUID) {
			return quests.get((UUID) param);
		}
		throw new IllegalArgumentException("param type " + param.getClass() + " must be an UUID");
	}

	@Override
	public _Pre5DataManager getDataManager() {
		return _ArgImportPre5Quests.CURRENT_MANAGER;
	}

	@Override
	protected final File getJsonFile(_Pre5Quest element) {
		return new File(GCore.inst().getDataRootFolder() + "/questcreator_quests/" + element.uuid.toString() + ".json");
	}

	@Override
	protected final void jsonPull() {
		File root = new File(GCore.inst().getDataRootFolder() + "/questcreator_quests/");
		if (root.exists() && root.isDirectory()) {
			// iterate through files
			for (File questFile : root.listFiles()) {
				if (questFile.getName().endsWith(".json")) {
					// decode quest
					UUID uuid = UUID.fromString(questFile.getName().substring(0, questFile.getName().length() - 5));
					_Pre5Quest quest = new _Pre5Quest(uuid);
					quest.jsonPull();
					// add it
					quests.put(uuid, quest);
				}
			}
		}
	}

	@Override
	protected final void jsonDelete() {
		throw new UnsupportedOperationException();
	}

	// MySQL
	@Override
	protected final String getMySQLTable() {
		return "questcreator_quests";
	}

	@Override
	protected final Query getMySQLInitQuery() {
		return new Query("CREATE TABLE IF NOT EXISTS `" + getMySQLTable() + "`("
				+ "`id` CHAR(36) NOT NULL,"
				+ "`data` LONGTEXT NOT NULL,"
				+ "PRIMARY KEY(`id`)"
				+ ") ENGINE=`InnoDB` DEFAULT CHARSET=?;", "utf8");
	}

	@Override
	protected final void mysqlPull() throws SQLException {
		// iterate through rows
		ResultSet set = getDataManager().performMySQLGetQuery(new Query("SELECT * FROM `" + getMySQLTable() + "`;"));
		while (set.next()) {
			// decode quest
			UUID uuid = UUID.fromString(set.getString("id"));
			_Pre5Quest quest = new _Pre5Quest(uuid);
			quest.mysqlPull(set);
			// add
			quests.put(uuid, quest);
		}
	}

	@Override
	protected final void mysqlDelete() {
		throw new UnsupportedOperationException();
	}

}
