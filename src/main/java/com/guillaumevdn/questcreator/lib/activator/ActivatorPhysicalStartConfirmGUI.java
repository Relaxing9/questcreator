package com.guillaumevdn.questcreator.lib.activator;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.QuadriConsumer;
import com.guillaumevdn.gcore.lib.gui.element.ExtraElementGUIItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsContext;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStart;

/**
 * @author GuillaumeVDN
 */
public class ActivatorPhysicalStartConfirmGUI extends ActiveExtraElementGUI {

	public ActivatorPhysicalStartConfirmGUI(ElementModel model, ElementActivator activator, Player player) {
		super(ConfigQC.guiActivatorStartConfirm, Replacer.of(player));
		Party soloParty = new Party(player);

		addItem(new ExtraElementGUIItemHolder(ConfigGCore.guiConfirm.getItemConfirm()) {

			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {
				Set<String> placeholders = StringUtils.getPlaceholders(itemIcon);

				List<String> controls = new ArrayList<>();
				controls.addAll(TextQC.guiConfirmLoreStartQuestAfterActivatorDialog.replace(player)
						.replace("{quest}", () -> model.getDisplayName().parse(soloParty)).parseLines());
				placeholders.addAll(StringUtils.getPlaceholders(TextQC.guiConfirmLoreStartQuestAfterActivatorDialog.getCurrentLines()));

				if (QuestUtilsFlowStart.canStartSolo(player, model)) {
					controls.addAll(TextQC.guiQuestControlsStart.replace(player).parseLines());
					;
					placeholders.addAll(StringUtils.getPlaceholders(TextQC.guiQuestControlsStart.getCurrentLines()));
				}

				if (QuestUtilsFlowStart.canStartCoop(player, model)) {
					controls.addAll(TextQC.guiQuestControlsStartCoop.replace(player).parseLines());
					placeholders.addAll(StringUtils.getPlaceholders(TextQC.guiQuestControlsStartCoop.getCurrentLines()));
				}

				itemIcon = ItemUtils.addToLore(itemIcon.clone(), controls);

				callback.accept(itemIcon, placeholders, -1, call -> {
					if (call.getType().equals(ConfigQC.physicalActivatorGUIClickTypeStart)) {
						deactivate(true);
						attemptStartOrNotifyErrors(model, activator, soloParty, false);
					} else if (call.getType().equals(ConfigQC.physicalActivatorGUIClickTypeStartCoop)) {
						deactivate(true);
						attemptStartOrNotifyErrors(model, activator, PartyUtils.getPartyOrSolo(player), true);
					}
				});
			}

		});

		addItem(new ExtraElementGUIItemHolder(ConfigGCore.guiConfirm.getItemCancel()) {

			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {
				Set<String> placeholders = StringUtils.getPlaceholders(itemIcon);
				itemIcon = getReplacer().parse(itemIcon);

				callback.accept(itemIcon, placeholders, -1, call -> {
					deactivate(true); // this will trigger onDeactivate(), so cancel() too
				});
			}

		});
	}

	// ----- static
	public static void startOrConfirm(ElementModel model, ElementActivator activator, Player player) {
		Party soloParty = new Party(player);
		if (ConfigQC.guiConfirmStartQuestAfterActivatorDialog
				|| (model.getMaxPlayers().parse(soloParty).orElse(1) != 1 && model.getMinPlayers().parse(soloParty).orElse(1) == 1)) { // force GUI if it can be
																																		// either solo or coop
			new ActivatorPhysicalStartConfirmGUI(model, activator, player).openFor(player, null);
		} else {
			attemptStartOrNotifyErrors(model, activator, PartyUtils.getPartyOrSolo(player), model.getMaxPlayers().parse(soloParty).orElse(1) != 1);
		}
	}

	private static void attemptStartOrNotifyErrors(ElementModel model, ElementActivator activator, Party party, boolean coop) {
		((ActivatorTypePhysical) activator.getType()).activeDialogs.get(party.getLeader()).remove(activator);
		if (coop) {
			QuestUtilsFlowStart.attemptInitCoopOrNotifyErrors(model, party, QuestStartCause.ACTIVATOR_PHYSICAL);
		} else {
			QuestUtilsFlowStart.attemptStartOrNotifyErrors(model, party, PreconditionsContext.CHECK_IF_CAN_START_OR_QUEUE, QuestStartCause.ACTIVATOR_PHYSICAL);
		}
	}

}
