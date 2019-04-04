package com.guillaumevdn.questcreator.util;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataManager.Callback;

public abstract class UserOperator {

	// base
	private UserInfo info;
	private QCUser user = null;
	private boolean offline = false;

	public UserOperator(UserInfo info) {
		this.info = info;
	}

	// methods
	public void operate() {
		// get quests
		user = QCUser.get(info);
		if (user != null) {// online
			process();
		} else {// offline, load
			QuestCreator.inst().getData().getUsers().loadUser(info, new Callback() {
				@Override
				public void callback() {
					user = QCUser.get(info);
					offline = true;
					process();
				}
			});
		}
	}

	private void process() {
		// process
		process(user);
		// unload eventually
		if (offline) {
			QuestCreator.inst().getData().getUsers().unloadUser(info);
		}
	}

	// abstract methods
	protected abstract void process(QCUser user);

}
