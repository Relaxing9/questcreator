package com.guillaumevdn.questcreator.command;

import org.bukkit.Bukkit;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentString;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.tuple.Quadruple;
import com.guillaumevdn.gcore.lib.wrapper.Wrapper;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypes;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat.ElementDivergenceChat;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat.ElementDivergenceChatList;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat.PlayerDivergeQuestChatEvent;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorDiverge extends Subcommand {

	private ArgumentString argumentId = addArgumentString(NeedType.REQUIRED, false, null, null);
	private ArgumentString argumentDivergence = addArgumentString(NeedType.REQUIRED, false, null, null);

	public QuestcreatorDiverge() {
		super(false, null, null, CollectionUtils.asList("div"));
	}

	@Override
	public void perform(CommandCall call) {
		String id = argumentId.get(call);
		String divergenceId = argumentDivergence.get(call);

		// find divergence
		Wrapper<Quadruple<String, AbstractQuest, Branch, AbstractElementQuestObject>> found = Wrapper.of(null);
		Wrapper<ObjectProgression> foundProg = Wrapper.of(null);
		QuestObjectTypes.inst().DIVERGE_CHAT.awaitingIds.iterate((prog, value, iter) -> {
			if (value.getA().equalsIgnoreCase(id)) {
				iter.remove();
				iter.stop();
				// use a wrapper to avoid deadlocks - awaitingIds is being written to when the event is called, however we're not out
				// the 'iterate' yet
				foundProg.set(prog);
				found.set(value);
			}
		});

		// found it
		Quadruple<String, AbstractQuest, Branch, AbstractElementQuestObject> value = found.get();
		if (value != null) {
			ElementDivergenceChatList choices = value.getD().getElementAs("choices");
			ElementDivergenceChat divergence = choices == null ? null : choices.getElement(divergenceId).orNull();
			if (divergence == null) {
				WorkerQC.inst().logSpam(value.getB(), null, call.getSenderPlayer(), () -> ">>>> confirmed diverge " + id + " but found invalid divergence");
				foundProg.get().getDefault().setA(1d);
			} else {
				WorkerQC.inst().logSpam(value.getB(), null, call.getSenderPlayer(), () -> ">>>> confirmed diverge " + id);
				Bukkit.getPluginManager()
						.callEvent(new PlayerDivergeQuestChatEvent(call.getSenderPlayer(), value.getB(), value.getC(), value.getD(), divergence));
			}
		}
	}

}
