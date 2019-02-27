package be.pyrrh4.questcreator.model.object.type;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.messenger.MessageSpecial;
import be.pyrrh4.pyrcore.lib.messenger.MessageSpecial.JComp;
import be.pyrrh4.pyrcore.lib.messenger.Replacer;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.api.QuestDivergeEvent;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.ConditionListSetting;
import be.pyrrh4.questcreator.loadable.setting.complex.DivergenceListSetting;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.Divergence;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import be.pyrrh4.questcreator.util.FollowedObjectData;
import be.pyrrh4.questcreator.util.QuestHistoryElement;

public class ObjectDiverge extends AbstractEventQuestObject<QuestDivergeEvent> {

	// base
	public ObjectDiverge(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.DIVERGE, QuestDivergeEvent.class, LocationSetting.Need.USELESS);
		registerSetting(new SettingInteger("repeat_delay", "30", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_REPEATDELAYLORE.getLines()));
		registerSetting(new DivergenceListSetting(this, "choices", true, EditorGUI.ICON_IMPORTANT, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCESLORE.getLines()));
	}

	// get
	public Integer getRepeatDelay(Player parsing) {
		return getSettingInteger("repeat_delay").getParsed(parsing);
	}

	public DivergenceListSetting getChoices() {
		return getLoadSetting("choices", DivergenceListSetting.class);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, QuestDivergeEvent event, Player player) {
		if (quest.equals(event.getQuest()) && getLoadSetting("choices", DivergenceListSetting.class).list().containsKey(event.getChoice().getId())) {
			activeBranch.getCurrentObjects().setCustomGoto(event.getChoice().getSettingGoto("goto").getParsed(quest.getLeader().getPlayer()));
			quest.getFollowedPath().add(new FollowedObjectData(activeBranch.getBranchId(), getId(), event.getChoice().getId()));
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		return CallResult.NONE;
	}

	public void sendChoices(Quest quest, BranchProgression activeBranch) {
		Player leader = quest.getLeader().getPlayer();
		if (leader != null) {
			List<Player> online = PCUser.getOnlinePlayers(quest.getUsers());
			Replacer replacer = new Replacer(quest.getMessageReplacers(true, true));
			String cantChoose = QCLocale.MSG_QUESTCREATOR_ONLYLEADERDIVERGE.getLine("{quest}", quest.getModel().getName(leader));
			for (Divergence divergence : getLoadSetting("choices", DivergenceListSetting.class).list().values()) {
				// conditions check
				ConditionListSetting conditions = divergence.getConditions();
				if (!conditions.list().isEmpty()) {
					List<Player> allPlayers = PCUser.getOnlinePlayers(quest.getUsers());
					int correct = 0;
					for (Condition condition : conditions.list().values()) {
						Boolean leaderOnly = condition.getCheckLeaderOnly(leader);
						if (leaderOnly == null) continue;
						if (leaderOnly ? condition.isValid(leader, leader) : condition.isValid(allPlayers, leader)) {
							correct++;
						}
					}
					ObjectConditions.Type conditionsType = divergence.getConditionsType(leader);
					if (conditionsType == null) continue;
					if (!((conditionsType.equals(ObjectConditions.Type.ALL_CORRECT) && correct == conditions.list().size())
							|| (conditionsType.equals(ObjectConditions.Type.SINGLE_CORRECT) && correct >= 1)
							|| (conditionsType.equals(ObjectConditions.Type.ALL_INCORRECT) && correct == 0)
							|| (conditionsType.equals(ObjectConditions.Type.SINGLE_INCORRECT) && correct < conditions.list().size()))) {
						continue;
					}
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
