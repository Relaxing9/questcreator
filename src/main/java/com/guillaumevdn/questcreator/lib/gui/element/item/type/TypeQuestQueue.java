package com.guillaumevdn.questcreator.lib.gui.element.item.type;

import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.QuadriConsumer;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.gui.element.item.type.GUIItemType;
import com.guillaumevdn.gcore.lib.gui.element.item.type.IconNeed;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolderElementGUIItemCommon;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsCheckResult;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsContext;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsPreconditions;
import com.guillaumevdn.questcreator.lib.queue.QueuedQuest;

/**
 * @author GuillaumeVDN
 */
public class TypeQuestQueue extends GUIItemType {

	public TypeQuestQueue(String id) {
		super(id, IconNeed.USELESS, CommonMats.WOODEN_SWORD);
	}

	@Override
	public ActiveItemHolder newActive(ActiveGUI instance, ItemHolder holder, ElementGUIItem element) {
		return new ActiveItemHolderElementGUIItemCommon(instance, holder, element) {

			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {
				ItemStack icon = ConfigQC.queueItemNone;
				Set<String> placeholders;

				Replacer replacer = instance.getReplacer().cloneReplacer();
				Player player = replacer.getReplacerData().getPlayer();
				QueuedQuest quest = WorkerQC.inst().getQueuedQuest(player);
				Consumer<ClickCall> performer = null;

				if (quest != null) {
					// build replacer
					replacer.with("{quest}", () -> quest.getModel().getDisplayName().parse(replacer).orElse(quest.getModelId())).with("{players}",
							() -> StringUtils.toTextString(", ", quest.getParty().getAllPlayers().stream().map(Player::getName).collect(Collectors.toList())))
							.with("{position}", () -> WorkerQC.inst().getQueuedQuestPosition(quest))
							.with("{max}", () -> WorkerQC.inst().getQueuedQuestSize(quest.getModel().getId()));

					// can start quest
					PreconditionsCheckResult result = QuestUtilsPreconditions.check(PreconditionsContext.CHECK_IF_CAN_START_FROM_QUEUE, quest.getModel(),
							quest.getParty());
					if (result.getResult().equals(PreconditionsCheckResult.Result.VALID)) {
						icon = ConfigQC.queueItemActive;
					} else { // can't start quest, add extra error
						replacer.with("{error}", () -> StringUtils.splitLongText(result.buildErrors(), 50));
						icon = ConfigQC.queueItemActiveError;
					}

					// set performer to quit queue
					performer = call -> {
						if (call.getType().equals(ClickType.RIGHT) && WorkerQC.inst().dequeueQuest(quest) != -1) {
							TextQC.messageQueueLeave.replace("{quest}", () -> quest.getModel().getDisplayName().parse(quest).orNull()).send(quest.getParty());
						}
					};
				}

				placeholders = StringUtils.getPlaceholders(icon);
				icon = replacer.parse(icon);

				callback.accept(icon, placeholders, 20, performer);
			}

		};
	}

}
