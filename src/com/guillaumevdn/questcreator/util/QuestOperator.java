package com.guillaumevdn.questcreator.util;

import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataManager.Callback;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.quest.Quest;

public abstract class QuestOperator {

	// base
	private UserInfo info;
	private QCUser user = null;
	private List<Quest> quests = new ArrayList<Quest>();
	private boolean offline = false;

	public QuestOperator(UserInfo info) {
		this.info = info;
	}

	// methods
	public void operate() {
		// get quests
		user = QCUser.get(info);
		if (user != null) {// online
			quests.addAll(QuestCreator.inst().getData().getQuests().getElements(info));
			process();
		} else {// offline, load
			// load user
			QuestCreator.inst().getData().getUsers().loadUser(info, new Callback() {
				@Override
				public void callback() {
					// load quests
					QuestCreator.inst().getData().getQuests().pullAsync(Utils.asList(info), new Callback() {
						@Override
						public void callback() {
							quests.addAll(QuestCreator.inst().getData().getQuests().getElements(info));
							offline = true;
							process();
						}
					});
				}
			});
		}
	}

	private void process() {
		// process
		process(user, quests);
		// unload eventually
		if (offline) {
			QuestCreator.inst().getData().getQuests().unload(quests);
			QuestCreator.inst().getData().getUsers().unloadUser(info);
		}
	}

	// abstract methods
	protected abstract void process(QCUser user, List<Quest> quests);

}
