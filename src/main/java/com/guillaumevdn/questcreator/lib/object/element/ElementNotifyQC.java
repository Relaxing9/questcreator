package com.guillaumevdn.questcreator.lib.object.element;

import java.util.Collection;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.container.ElementNotify;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class ElementNotifyQC extends ElementNotify {

	public ElementNotifyQC(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- methods
	public void sendAll(AbstractQuest quest, Branch branch, AbstractElementQuestObject object, Replacer replacer) {
		sendAll(getMatching(quest, branch, object), replacer);
	}

	public void sendMessage(AbstractQuest quest, Branch branch, AbstractElementQuestObject object, Replacer replacer) {
		sendMessage(getMatching(quest, branch, object), replacer);
	}

	public void sendActionbar(AbstractQuest quest, Branch branch, AbstractElementQuestObject object, Replacer replacer) {
		sendActionbar(getMatching(quest, branch, object), replacer, null);
	}

	public void sendActionbar(AbstractQuest quest, Branch branch, AbstractElementQuestObject object, Replacer replacer, Integer forceDurationTicks) {
		sendActionbar(getMatching(quest, branch, object), replacer, forceDurationTicks);
	}

	public void sendBossbar(AbstractQuest quest, Branch branch, AbstractElementQuestObject object, Replacer replacer, Double noAutoProgressForceProgress) {
		sendBossbar(getMatching(quest, branch, object), replacer, noAutoProgressForceProgress);
	}

	public void sendBossbar(AbstractQuest quest, Branch branch, AbstractElementQuestObject object, Replacer replacer, Long forceDurationMillis,
			Double noAutoProgressForceProgress) {
		sendBossbar(getMatching(quest, branch, object), replacer, forceDurationMillis, noAutoProgressForceProgress, null);
	}

	public void sendTitle(AbstractQuest quest, Branch branch, AbstractElementQuestObject object, Replacer replacer) {
		sendTitle(getMatching(quest, branch, object), replacer);
	}

	public void sendTitle(AbstractQuest quest, Branch branch, AbstractElementQuestObject object, Replacer replacer, Integer forceFadeInTicks,
			Integer forceDurationTicks, Integer forceFadeOutTicks) {
		sendTitle(getMatching(quest, branch, object), replacer, forceFadeInTicks, forceDurationTicks, forceFadeOutTicks);
	}

	public void playSound(AbstractQuest quest, Branch branch, AbstractElementQuestObject object, Replacer replacer) {
		playSound(getMatching(quest, branch, object), replacer);
	}

	private Collection<Player> getMatching(AbstractQuest quest, Branch branch, AbstractElementQuestObject object) {
		return object.getMatchingActorsOnline(quest, branch);
	}

}
