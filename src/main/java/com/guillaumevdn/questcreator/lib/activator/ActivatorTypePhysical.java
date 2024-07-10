package com.guillaumevdn.questcreator.lib.activator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.editor.SlotPlacement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementParticleScript;
import com.guillaumevdn.gcore.lib.element.type.container.ElementRelativeLocation;
import com.guillaumevdn.gcore.lib.gui.ConfirmGUI;
import com.guillaumevdn.gcore.lib.gui.struct.ElementGUIType;
import com.guillaumevdn.gcore.lib.gui.struct.GUIType;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.particlescript.ParticleScript;
import com.guillaumevdn.gcore.lib.player.PhysicalClickType;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;
import com.guillaumevdn.questcreator.lib.activator.element.ElementQuestStatusParticleScriptCollection;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils;
import com.guillaumevdn.questcreator.lib.element.container.ActiveDialog;
import com.guillaumevdn.questcreator.lib.gui.element.ElementGUIQC;
import com.guillaumevdn.questcreator.lib.gui.element.ElementGUIQCReference;
import com.guillaumevdn.questcreator.lib.gui.element.item.type.quests.GUIItemQuest;
import com.guillaumevdn.questcreator.lib.gui.element.item.type.quests.TypeQuests;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsContext;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStop;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsPreconditions;
import com.guillaumevdn.questcreator.lib.quest.element.ElementQuestStatusList;

/**
 * @author GuillaumeVDN
 */
public abstract class ActivatorTypePhysical extends ActivatorType {

	public ActivatorTypePhysical(String id, Mat icon, boolean mustGetLocationsSync) {
		super(id, icon);
	}

	// ----- element
	@Override
	protected void doFillTypeSpecificElements(ElementActivator activator) {
		super.doFillTypeSpecificElements(activator);
		// interaction
		activator.addPhysicalClickTypeList("interaction_clicks", Need.optional(CollectionUtils.asList(PhysicalClickType.RIGHT_CLICK)),
				TextEditorQC.descriptionActivatorInteractionClicks);
		activator.addBoolean("sneak_click_cancel", Need.optional(false), TextEditorQC.descriptionActivatorSneakClickCancel);
		activator.addBoolean("send_errors_on_interact", Need.optional(true), TextEditorQC.descriptionActivatorSendErrorsOnInteract);
		// particles
		activator.add(new ElementQuestStatusParticleScriptCollection(activator, "particles", Need.optional(), TextEditorQC.descriptionActivatorParticles),
				SlotPlacement.START_ROW);
		activator.addRelativeLocation("particles_location", Need.optional(), TextEditorQC.descriptionActivatorParticlesLocation);
		// hologram
		if (QuestCreator.inst().getIntegration("HolographicDisplays").isActivated()) {
			activator.add(new com.guillaumevdn.questcreator.integration.holographicdisplays.element.ElementQuestStatusHologramCollection(activator, "holograms",
					Need.optional(), false, TextEditorQC.descriptionActivatorHolograms));
			activator.addRelativeLocation("hologram_location", Need.optional(), TextEditorQC.descriptionActivatorHologramLocation);
		}
		// gui
		activator.add(new ElementGUIQCReference(activator, "custom_gui", Need.optional(), TextEditorQC.descriptionActivatorCustomGui), SlotPlacement.START_ROW);
		activator.addString("gui_name", Need.optional(), TextEditorQC.descriptionActivatorGuiName);
		activator.add(new ElementGUIType(activator, "gui_type", Need.optional(), TextEditorQC.descriptionActivatorGuiType));
		activator.add(new ElementQuestStatusList(activator, "gui_show_status", Need.optional(CollectionUtils.asList(QuestStatus.values())),
				TextEditorQC.descriptionActivatorGuiShowStatus));
		activator.addInteger("required_gui_quests", Need.optional(1), TextEditorQC.descriptionActivatorRequiredGuiQuests);
	}

	// ----- get
	private transient RWWeakHashMap<ElementActivator, RWHashMap<ElementRelativeLocation, Pair<Long, Map<Object, Location>>>> adaptedLocationsCache = new RWWeakHashMap<>(
			10, 1f);

	public final Map<Object, Location> getKeyedLocations(ElementActivator activator, Replacer replacer, ElementRelativeLocation adapter) {
		RWHashMap<ElementRelativeLocation, Pair<Long, Map<Object, Location>>> cache = adaptedLocationsCache.computeIfAbsent(activator,
				__ -> new RWHashMap<>(1, 1f));
		Pair<Long, Map<Object, Location>> cached = cache.get(adapter);
		if (cached == null || System.currentTimeMillis() - cached.getA() > ConfigQC.activatorsLocationsCacheRefreshMillis) {
			Map<Object, Location> locations = getKeyedLocations(activator, replacer); // adapt
			if (adapter != null) {
				Map<Object, Location> clone = new HashMap<>(); // clone, then adapt ; otherwise it might throw a concurrency error since something might be
																// iterating on it at any time and it's not a RW map
				clone.putAll(locations);
				locations = clone;
				for (Object key : CollectionUtils.asList(locations.keySet())) {
					Location adapted = locations.get(key);
					adapted = adapter.parse(replacer.cloneReplacer().with(adapted)).orNull();
					if (adapted != null) {
						locations.put(key, adapted);
					}
				}
			}
			cache.put(adapter, cached = Pair.of(System.currentTimeMillis(), locations));
		}
		return cached.getB();
	}

	public abstract Map<Object, Location> getKeyedLocations(ElementActivator activator, Replacer replacer);

	// ----- do
	public com.guillaumevdn.questcreator.integration.holographicdisplays.element.ElementHolographicDisplaysHologram getHologram(ActivatorStatus activatorStatus,
			ElementActivator activator, Replacer replacer) {
		com.guillaumevdn.questcreator.integration.holographicdisplays.element.ElementQuestStatusHologramCollection particles = activator
				.getElementAs("holograms");
		for (QuestStatus status : QuestStatus.values()) { // this is important here, keep the order ; first we should display available if there's something
															// available, then progress, etc
			if (activatorStatus.countStatus(status) != 0) {
				com.guillaumevdn.questcreator.integration.holographicdisplays.element.ElementHolographicDisplaysHologram elementHologram = particles
						.getValue(status).orNull();
				if (elementHologram != null) {
					return elementHologram;
				}
			}
		}
		return null;
	}

	public ParticleScript getParticleScript(ActivatorStatus activatorStatus, ElementActivator activator, Replacer replacer) {
		ElementQuestStatusParticleScriptCollection particles = activator.getElementAs("particles");
		for (QuestStatus status : QuestStatus.values()) { // this is important here, keep the order ; first we should display available if there's something
															// available, then progress, etc
			if (activatorStatus.countStatus(status) != 0) {
				ElementParticleScript elementParticle = particles.getValue(status).orNull();
				if (elementParticle != null) {
					ParticleScript script = elementParticle.parse(replacer).orNull();
					if (script != null) {
						return script;
					}
				}
			}
		}
		return null;
	}

	public RWWeakHashMap<Player, RWWeakHashMap<ElementActivator, ActiveDialog>> activeDialogs = new RWWeakHashMap<>(5, 1f);

	public boolean onClick(ElementActivator activator, PhysicalClickType clickType, Player player) {
		UserQC user = UserQC.cachedOrNull(player);
		if (user == null) {
			return false;
		}
		// interaction clicks match
		Replacer replacer = Replacer.justPlayer(player);
		if (activator.parseElementAsList("interaction_clicks", PhysicalClickType.class, replacer).listContains(clickType)) {

			// quest dialog ? if there's one, avoid re-building the entire GUI just to send the next line
			ActiveDialog dialog = activeDialogs.computeIfAbsent(player, __ -> new RWWeakHashMap<>(5, 1f)).get(activator);
			if (dialog != null) {
				List<String> dialogMessages = dialog.getModel().getActivatorsDialog().parse(replacer).orNull();
				// update active dialog
				dialog.setLastClicked(System.currentTimeMillis());
				progressDialog(dialog, dialogMessages, activator, player);
				return true;
			}

			// sneak cancel ?
			if (player.isSneaking() && activator.parseElementAs("sneak_click_cancel", Boolean.class, replacer).orElse(false)) {
				Quest quest = user.findCachedActiveQuest(
						str -> str.filter(qu -> qu.getModel().getActivators().parse(replacer).orEmptyList().contains(activator)).findFirst().orElse(null));
				if (quest != null) {
					// stop
					if (quest.getLeader().equals(player.getUniqueId()) && PermissionQC.inst().questcreatorQuestStop.has(player)
							&& quest.getModel().getAllowLeaderStop().parse(quest).orElse(false)) {
						ConfirmGUI.performOrConfirm(QuestCreator.inst(), ConfigQC.guiConfirmStopQuest, player, TextQC.guiConfirmLoreStopQuest,
								Replacer.of("{quest}", () -> quest.getModel().getDisplayName().parse(quest)), () -> {
									QuestUtilsFlowStop.attemptStop(quest, QuestStopCause.GUI);
								}, null);
						return true;
					}
					// leave
					else if (!quest.getLeader().equals(player.getUniqueId()) && PermissionQC.inst().questcreatorQuestLeave.has(player)
							&& quest.getPlayers().size() > quest.getModel().getMinActivePlayers().parse(quest).orElse(quest.getPlayers().size())) {
						if (quest.getPlayers().size() > quest.getModel().getMinActivePlayers().parse(quest).orElse(quest.getPlayers().size())) { // just recheck
																																					// the
																																					// players
																																					// here
							ConfirmGUI.performOrConfirm(QuestCreator.inst(), ConfigQC.guiConfirmLeaveCoopQuest, player, TextQC.guiConfirmLoreLeaveCoopQuest,
									Replacer.of("{quest}", () -> quest.getModel().getDisplayName().parse(quest)), () -> {
										QuestUtilsFlowStop.attemptLeave(quest, player.getUniqueId());
									}, null);
							return true;
						}
					}
				}
				return false;
			}

			// count quests items
			int required = activator.parseElementAs("required_gui_quests", Integer.class, replacer).orElse(-1);
			int count = 0;

			// ... has custom GUI, build it anyways and count
			ActiveGUI guiInstance = null;
			ElementGUIQC gui = activator.parseElementAs("custom_gui", ElementGUIQC.class, replacer).orNull();
			if (gui != null) {
				guiInstance = gui.build(replacer);
				guiInstance.refill();
				count = guiInstance.getRegularItems().streamResultValues(str -> (int) str.filter(it -> it instanceof GUIItemQuest).count());
			}
			// ... no custom GUI, count manually (if needed)
			else if (required > 0) {
				count = activator.buildStatus(player).getModelsWithStatus(QuestStatus.AVAILABLE).size();
			}

			// ensure there are enough items
			if (required > 0) {

				// not enough items...
				if (count < required) {
					// ... but maybe start a quest if one is available
					ElementModel model = activator.findFirstModelWithStatus(player, QuestStatus.AVAILABLE);
					if (model != null) {
						List<String> dialogMessages = model.getActivatorsDialog().parse(replacer).orNull();
						if (dialogMessages != null) { // start dialog
							startDialog(activator, model, dialogMessages, player);
						} else { // start quest directly, no dialog
							ActivatorPhysicalStartConfirmGUI.startOrConfirm(model, activator, player);
						}
						return true;
					}
					// ... no quest is available, but maybe send errors if one is unavailable
					model = activator.findFirstModelWithStatus(player, QuestStatus.UNAVAILABLE);
					if (model != null && activator.directParseOrElse("send_errors_on_interact", replacer, true)) {
						QuestUtilsPreconditions.check(PreconditionsContext.CHECK_ACTIVATOR_STATUS, model, PartyUtils.getPartyOrSolo(player)).sendErrors(false);
						return true;
					}
					// ... nothing to say
					return false;
				}
			}

			// build manual GUI if needed, we actually need to open it
			if (guiInstance == null) {
				String name = activator.parseElementAs("gui_name", String.class, replacer).orElse(() -> TextQC.guiDefaultActivatorName.parseLine());
				GUIType type = activator.parseElementAs("gui_type", GUIType.class, replacer).orElse(GUIType.CHEST_6_ROW);
				List<QuestStatus> showStatus = activator.parseElementAsList("gui_show_status", QuestStatus.class, replacer).orEmptyList();
				guiInstance = new ActiveGUI(QuestCreator.inst(), "activator_" + activator.getId() + "_" + StringUtils.generateRandomAlphanumericString(5), name,
						type, replacer) {

					@Override
					public Collection<ItemHolder> getContents() {
						List<ItemHolder> items = new ArrayList<>();
						ActivatorStatus status = activator.buildStatus(player);
						status.getModels().forEach(pair -> {
							if (showStatus.isEmpty() || showStatus.contains(pair.getB())) { // add item only if status is allowed
								items.add(new ItemHolder("quest_" + pair.getA().getId()) {

									@Override
									public ActiveItemHolder newActive(ActiveGUI instance) {
										return TypeQuests.newActiveFrom(instance, pair.getA(), this, CollectionUtils.asList(QuestStatus.values()), true, true,
												ConfigQC.physicalActivatorGuiCloseStartQuest, ConfigQC.physicalActivatorGUIClickTypeInfo,
												ConfigQC.physicalActivatorGUIClickTypeStart, ConfigQC.physicalActivatorGUIClickTypeStartCoop,
												ConfigQC.physicalActivatorGUIClickTypeStop, ConfigQC.physicalActivatorGUIClickTypeLeave);
									}

								});
							}
						});
						return items;
					}

				};
			}

			// open GUI
			guiInstance.openFor(player, null);
			return true;
		}
		return false;
	}

	public ActiveDialog startDialog(ElementActivator activator, ElementModel model, List<String> dialogMessages, Player player) {
		Replacer replacer = Replacer.justPlayer(player);
		// set active dialog
		Supplier<Location> locationSupplier = () -> {
			return getKeyedLocations(activator, replacer).values().stream().filter(loc -> loc.getWorld().equals(player.getWorld()))
					.sorted((a, b) -> Double.compare(a.distance(player.getLocation()), b.distance(player.getLocation()))).findFirst().orElse(null);
		};
		ActiveDialog dialog = new ActiveDialog(model, model.getActivatorsDialogResetDialog(), replacer, locationSupplier);
		activeDialogs.get(player).put(activator, dialog);
		// progress it
		progressDialog(dialog, dialogMessages, activator, player);
		return dialog;
	}

	private void progressDialog(ActiveDialog dialog, List<String> dialogMessages, ElementActivator activator, Player player) {
		// send next message if has
		if (dialog.getNonProgressionIndex() + 1 < dialogMessages.size()) {
			dialog.setNonProgressionIndex(dialog.getNonProgressionIndex() + 1);
			PlayerUtils.sendMessage(player, dialogMessages.get(dialog.getNonProgressionIndex()));
		}
		// no more messages, open start GUI (or directly starts eventually)
		if (dialog.getNonProgressionIndex() + 1 >= dialogMessages.size()) {
			ActivatorPhysicalStartConfirmGUI.startOrConfirm(dialog.getModel(), activator, player);
		}
	}

}
