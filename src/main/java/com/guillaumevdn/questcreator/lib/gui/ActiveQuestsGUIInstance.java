package com.guillaumevdn.questcreator.lib.gui;

import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.gui.element.item.type.quests.TypeQuests;

/**
 * @author GuillaumeVDN
 */
public class ActiveQuestsGUIInstance extends ActiveExtraElementGUI {

	private UserQC user;

	public ActiveQuestsGUIInstance(UserQC user, Replacer replacer) {
		super(ConfigQC.guiActiveQuests, replacer);
		this.user = user;
	}

	@Override
	protected List<ItemHolder> buildDynamic() {
		List<ItemHolder> more = new ArrayList<>();

		user.getDisplaySortedCachedActiveQuests().forEach(quest -> {
			more.add(new ItemHolder("quest_" + quest.getModelId()) {

				@Override
				public ActiveItemHolder newActive(ActiveGUI instance) {
					return TypeQuests.newActiveFrom(instance, quest.getModel(), this);
				}

			});
		});

		return more;
	}

}
