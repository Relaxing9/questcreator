package be.guillaumevdn.questcreator.module.object.type;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.api.QuestDivergeEvent;
import be.guillaumevdn.questcreator.data.QCUser;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.Divergence;
import be.guillaumevdn.questcreator.module.object.EventObject;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.questcreator.util.FollowedObjectData;
import be.guillaumevdn.questcreator.util.QuestHistoryElement;
import be.guillaumevdn.questcreator.util.parseable.container.CPConditions;
import be.guillaumevdn.questcreator.util.parseable.container.CPConditions.TakeContext;
import be.guillaumevdn.questcreator.util.parseable.list.LPDivergence;
import be.guillaumevdn.gcore.data.UserInfo;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.messenger.MessageSpecial;
import be.guillaumevdn.gcore.lib.messenger.MessageSpecial.JComp;
import be.guillaumevdn.gcore.lib.messenger.Replacer;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import be.guillaumevdn.gcore.lib.util.Utils;

// TODO : conditions from the choice should be taken (store if it was already taken (because there's repeat_delay))
public class ObjectDiverge extends EventObject<QuestDivergeEvent> {

	// base
	private PPInteger repeatDelay = addComponent(new PPInteger("repeat_delay", this, "30", 0, Integer.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_REPEATDELAYLORE.getLines()));
	private LPDivergence choices = addComponent(new LPDivergence("choices", this, true, 19, EditorGUI.ICON_CHOICE, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCESLORE.getLines()));

	public ObjectDiverge(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.DIVERGE, QuestDivergeEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getRepeatDelay() {
		return repeatDelay;
	}

	public Integer getRepeatDelay(Player parser) {
		return repeatDelay.getParsedValue(parser);
	}

	public LPDivergence getChoices() {
		return choices;
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, QuestDivergeEvent event, Player player) {
		if (quest.equals(event.getQuest()) && choices.getElements().containsKey(event.getChoice().getId())) {
			activeBranch.getActiveObject().setCustomGoto(event.getChoice().getGoto(quest.getLeader().toPlayer()));
			quest.getFollowedPath().add(new FollowedObjectData(activeBranch.getBranchId(), getId(), event.getChoice().getId()));
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		return CallResult.NONE;
	}

	public void sendChoices(Quest quest, BranchProgression activeBranch) {
		Player leader = quest.getLeader().toPlayer();
		if (leader != null) {
			List<Player> online = UserInfo.getOnlinePlayers(quest.getUsers());
			Replacer replacer = new Replacer(quest.getMessageReplacers(true, true));
			String cantChoose = QCLocale.MSG_QUESTCREATOR_ONLYLEADERDIVERGE.getLine("{quest}", quest.getModel().getName(leader));
			boolean takeConditions = !activeBranch.getActiveObject().isConditionsTaken();
			if (takeConditions) {
				activeBranch.getActiveObject().setConditionsTaken(true);
			}
			for (Divergence divergence : choices.getElements().values()) {
				// conditions check
				CPConditions conditions = divergence.getConditions();
				if (!conditions.isValid(quest, false)) {
					continue;
				}
				// take conditions
				if (takeConditions) {
					conditions.take(quest, TakeContext.AFTER_COMPLETION);
				}
				// check for this quest path
				boolean redo = false;
				for (FollowedObjectData data : quest.getFollowedPath()) {
					if (data.getBranchId().equalsIgnoreCase(activeBranch.getBranchId()) && data.getObjectId().equalsIgnoreCase(getId()) && (divergence.getId().equals(data.getAdditionalValue()))) {
						redo = true;
						break;
					}
				}
				// check for previous quest history
				for (QuestHistoryElement history : QCUser.get(leader).getQuestHistory(quest.getModel().getId())) {
					if (history.containsFollowedPath(activeBranch.getBranchId(), getId(), divergence.getId())) {
						redo = true;
						break;
					}
				}
				// send text
				String text = Utils.fillPlaceholderAPI(leader, replacer.apply(redo ? divergence.getRedoText(leader) : divergence.getText(leader)));
				for (Player pl : online) {
					String hover = pl.equals(leader) ? text : cantChoose;
					String command = pl.equals(leader) ? "/questcreator system -a:diverge -p:" + pl.getName() + " -q:" + quest.getModel().getId() + " -b:" + activeBranch.getBranchId() + " -o:" + getId() + " -d:" + divergence.getId() : null;
					for (String part : Utils.separateSentence("§7" + QCLocale.MSG_QUESTCREATOR_DIVERGECHOICEPREFIX.getLine() + text, 65, "   ")) {
						sendClickable(pl, part, hover, command);
					}
				}
			}
			lastSendChoice.put(quest, System.currentTimeMillis());
		}
	}

	private void sendClickable(Player player, String text, String hover, String command) {
		MessageSpecial special = new MessageSpecial();
		JComp comp = special.newJComp(text);
		comp.addHoverText(hover);
		if (command != null) {
			comp.addCommandExecutor(command);
		}
		comp.build(special);
		special.send(player);
	}

	private transient Map<Quest, Long> lastSendChoice = new HashMap<Quest, Long>();

	public long getLastSendChoice(Quest quest) {
		return lastSendChoice.containsKey(quest) ? lastSendChoice.get(quest) : 0L;
	}

}
