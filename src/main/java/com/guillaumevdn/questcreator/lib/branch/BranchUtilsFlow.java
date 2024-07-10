package com.guillaumevdn.questcreator.lib.branch;

import java.util.List;

import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeDelegate;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.DivergenceState;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat.ElementDivergenceChat;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat.ElementDivergenceChatList;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat.TypeDivergeChat;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.gui.ElementDivergenceGUI;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.gui.ElementDivergenceGUIList;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.gui.TypeDivergeGUI;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.objects.ElementDivergenceObjects;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.objects.ElementDivergenceObjectsList;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.objects.TypeDivergeObjects;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestUtils;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlow;

/**
 * @author GuillaumeVDN
 */
public final class BranchUtilsFlow {

	public static void initializeBranchAndMaybeNotify(AbstractQuest quest, Branch branch, AbstractElementQuestObject mainObject) {
		ElementQuestObject regularMainObject = ObjectUtils.castOrNull(mainObject, ElementQuestObject.class);

		// change properties
		quest.setLastUpdate(System.currentTimeMillis());
		branch.setObjectId(mainObject.getId());
		branch.setHideChat(regularMainObject == null ? false : regularMainObject.getHideChat().parse(quest).orElse(false));
		branch.setWaitTicks(-1);
		branch.setTimeLimitTicks(-1);
		branch.getRandomPlayerCache().clear();
		branch.getDivergeChoices().clear();

		// update sync progress
		quest.updateNextProgressSync();

		// diverge
		// - don't refresh choices for chat/GUI here, it'll be done when sending choices
		// - do it only for diverge objects
		TypeDivergeObjects divergeObjects = ObjectUtils.castOrNull(mainObject.getType(), TypeDivergeObjects.class);
		if (divergeObjects != null) {
			for (ElementDivergenceObjects divergence : mainObject.getElementAs("choices", ElementDivergenceObjectsList.class).values()) {
				if (divergence.getConditions().match(quest, quest, false).isValid()) {
					branch.getDivergeChoices().put(divergence.getId(), DivergenceState.OBJECTS_AVAILABLE);
				}
			}
		}

		// get objects + check hide chat for delegates
		List<AbstractElementQuestObject> objects = branch.getObjects(quest);
		if (objects == null) {
			return; // might happen
		}

		// initialize progression for objects
		branch.getObjectProgression().clear();
		for (AbstractElementQuestObject object : objects) {
			branch.getObjectProgression().put(object.getId(), object.getType().buildGoals(object, quest));
		}

		// save checkpoint
		QuestUtils.saveCheckpoint(quest, branch, mainObject.getCheckpoint());

		// initialize time limit seconds
		Long timeLimitMillis = !mainObject.getTimeLimit().readContains() ? null : mainObject.getTimeLimit().getDuration().parse(quest).orNull();
		Integer timeLimitTicks = timeLimitMillis == null ? null : (int) (timeLimitMillis / 50L);
		if (timeLimitTicks != null && timeLimitTicks > 0) {
			branch.setTimeLimitTicks(timeLimitTicks);
			;
			LogUtils.log(LogType.BRANCH_SET_TIME_LIMIT, quest, timeLimitTicks);
		}

		// initialize wait ticks
		Long startDelayMillis = !mainObject.getStartDelay().readContains() ? null : mainObject.getStartDelay().parse(quest).orNull();
		Integer startDelayTicks = startDelayMillis == null ? null : (int) (startDelayMillis / 50L);
		if (startDelayTicks != null && startDelayTicks > 0) {
			branch.setWaitTicks(startDelayTicks);
			LogUtils.log(LogType.BRANCH_SET_START_DELAY, quest, startDelayTicks);
		}
		// notify start if no waiting time
		else {
			notifyStart(quest, branch);
		}
	}

	public static void refreshDivergeChatGUIChoices(AbstractQuest quest, Branch branch, AbstractElementQuestObject mainObject) {
		branch.getDivergeChoices().clear();
		TypeDivergeChat divergeChat = ObjectUtils.castOrNull(mainObject.getType(), TypeDivergeChat.class);
		if (divergeChat != null) {
			for (ElementDivergenceChat divergence : mainObject.getElementAs("choices", ElementDivergenceChatList.class).values()) {
				if (divergence.getConditions().match(quest, quest, false).isValid()) {
					int count = divergeChat.countCompletions(mainObject, divergence, branch, quest);
					if (count < divergence.getMaxCompletions().parse(quest).orElse(Integer.MAX_VALUE)) {
						branch.getDivergeChoices().put(divergence.getId(), count == 0 ? DivergenceState.CHAT_AVAILABLE : DivergenceState.CHAT_AVAILABLE_REDO);
						continue;
					}
				}
				if (divergence.getUnavailableText().parse(quest).isPresent()) {
					branch.getDivergeChoices().put(divergence.getId(), DivergenceState.CHAT_UNAVAILABLE);
				}
			}
		} else {
			TypeDivergeGUI divergeGUI = ObjectUtils.castOrNull(mainObject.getType(), TypeDivergeGUI.class);
			if (divergeGUI != null) {
				for (ElementDivergenceGUI divergence : mainObject.getElementAs("choices", ElementDivergenceGUIList.class).values()) {
					if (divergence.getConditions().match(quest, quest, false).isValid()) {
						int count = divergeGUI.countCompletions(mainObject, divergence, branch, (Quest) quest);
						if (count < divergence.getMaxCompletions().parse(quest).orElse(Integer.MAX_VALUE)) {
							branch.getDivergeChoices().put(divergence.getId(), count == 0 ? DivergenceState.GUI_AVAILABLE : DivergenceState.GUI_AVAILABLE_REDO);
							continue;
						}
					}
					if (divergence.getUnavailableItem().parse(quest).isPresent()) {
						branch.getDivergeChoices().put(divergence.getId(), DivergenceState.GUI_UNAVAILABLE);
					}
				}
			}
		}
	}

	public static void notifyStart(AbstractQuest quest, Branch branch) {
		AbstractElementQuestObject objectElement = branch.getObject(quest);
		notifyStartObject(quest, branch, objectElement);
		QuestObjectTypeDelegate delegate = ObjectUtils.castOrNull(objectElement.getType(), QuestObjectTypeDelegate.class);
		if (delegate != null) {
			delegate.parseDelegates((ElementQuestObject) objectElement, quest).forEach(delegateObject -> notifyStartObject(quest, branch, delegateObject));
		}
	}

	private static void notifyStartObject(AbstractQuest abstractQuest, Branch branch, AbstractElementQuestObject abstractObject) {
		// notify
		abstractObject.getStartNotify().sendAll(abstractQuest, branch, abstractObject, abstractQuest);

		// send diverge choices
		TypeDivergeChat divergeChat = ObjectUtils.castOrNull(abstractObject.getType(), TypeDivergeChat.class);
		if (divergeChat != null) {
			divergeChat.sendChoices(abstractQuest, branch, abstractObject, branch.getObjectProgression(abstractObject.getId()));
		}

		// regular quest
		Quest quest = ObjectUtils.castOrNull(abstractQuest, Quest.class);
		if (quest != null) {
			ElementQuestObject object = (ElementQuestObject) abstractObject;

			// open diverge GUI
			TypeDivergeGUI divergeGUI = ObjectUtils.castOrNull(object.getType(), TypeDivergeGUI.class);
			if (divergeGUI != null) {
				divergeGUI.openChoiceSelector(quest, branch, object);
			}

			// refresh GPS
			QuestUtilsFlow.updateGPSCompass(quest);
		}
	}

}
