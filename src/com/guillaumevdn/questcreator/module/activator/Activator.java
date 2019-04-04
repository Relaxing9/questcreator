package com.guillaumevdn.questcreator.module.activator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.group.Group;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.model.RegModel;
import com.guillaumevdn.questcreator.quest.QuestManager.CheckResult;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.ListParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.data.CompactDataLink;
import com.guillaumevdn.gcore.lib.parseable.data.DataLink;
import com.guillaumevdn.gcore.lib.parseable.data.RegularDataLink;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorItem;
import com.guillaumevdn.gcore.lib.parseable.editor.ModifCallback;
import com.guillaumevdn.gcore.lib.util.Utils;

public abstract class Activator extends ContainerParseable {

	// base
	private ActivatorType type;

	public Activator(String id, ActivatorType type, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "quest activator", mandatory, editorSlot, editorIcon, editorDescription);
		this.type = type;
	}

	// get
	public ActivatorType getType() {
		return type;
	}

	public PlayerStatus getStatus(Player player, StartCause startCause) {
		List<Model> available = new ArrayList<Model>();
		List<Quest> progress = new ArrayList<Quest>();
		Map<Model, Long> cooldown = new HashMap<Model, Long>();
		List<Model> completed = new ArrayList<Model>();
		List<Model> unavailable = new ArrayList<Model>();
		QCUser user = QCUser.get(player);
		List<Quest> userQuests = QuestCreator.inst().getData().getQuests().getElements(user.getInfo());
		// check all registrations
		for (RegModel reg : QuestCreator.inst().getModuleManager().getModelRegistration().values()) {
			if (reg.getActivators(player).contains(this.getId())) {
				// get model and group
				Model model = QuestCreator.inst().getModuleManager().getModel(reg.getId());
				if (model == null) continue;
				String groupId = reg.getGroup(player);
				Group group = null;
				if (groupId != null) {
					group = QuestCreator.inst().getModuleManager().getGroup(groupId);
					if (group == null) {
						continue;
					}
				}
				// in progress
				Quest quest = QuestCreator.inst().getData().getQuests().getElement(user.getInfo(), model.getId());
				if (quest != null) {
					progress.add(quest);
				} else {
					// completed
					if (user.getQuestHistorySize(model.getId()) > model.getMaxCompletions(player)) {
						completed.add(model);
					}
					// cooldown
					else if (!user.isCooldownOver(model.getId())) {
						cooldown.put(model, user.getRemainingCooldown(model.getId()));
					} else {
						// unavailable (group)
						if (group != null) {
							List<String> groupQuests = group.getQuests(player);
							// max concurrent reached
							int curr = 0;
							for (Quest qu : userQuests) {
								if (groupQuests.contains(qu.getModel().getId())) {
									++curr;
								}
							}
							if (curr > group.getMaxConcurrent(player)) {
								unavailable.add(model);
								continue;
							}
							// previous quest not done
							if (group.getExecutionOrder(player)) {
								int index = groupQuests.indexOf(model.getId());
								if (index == -1 || (index > 0 && user.getQuestHistorySize(groupQuests.get(index - 1)) == 0)) {
									continue;
								}
							}
						}
						// unavailable (preconditions)
						CheckResult result = QuestCreator.inst().getQuestManager().checkPreconditions(model, player, startCause, null, false);
						if (!result.isValid()) {
							unavailable.add(model);
						}
						// available
						else {
							available.add(model);
						}
					}
				}
			}
		}
		// return
		return new PlayerStatus(available, progress, cooldown, completed, unavailable);
	}

	// save
	@Override
	public void save(DataLink data) {
		super.save(data);
		if (data instanceof CompactDataLink) {
			CompactDataLink compact = (CompactDataLink) data;
			compact.setRaw(type.getId() + " " + compact.getRaw());
		} else if (data instanceof RegularDataLink) {
			RegularDataLink regular = (RegularDataLink) data;
			regular.getConfig().set(regular.getPath() + ".type", type.getId());
		}
	}

	// editor
	@Override
	public List<String> describe(int depth) {
		List<String> desc = super.describe(depth);
		String spaces = Utils.copyString(" ", depth + 1);
		desc.add(1, spaces + " §6> type : §e" + type.getId());
		return desc;
	}

	@Override
	protected void fillEditor(final EditorGUI gui, Player player, final ModifCallback onModif) {
		// add type selector
		gui.setRegularItem(new EditorItem("activator_type", 0, Mat.ENDER_CHEST, "§6type", QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TYPELORE.getLines()) {
			@Override
			protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
				// create sub GUI
				String name = Utils.getNewInventoryName(gui.getName(), "type");
				EditorGUI sub = new EditorGUI(getLastData().getPlugin(), gui, name, 9, 7) {
					private EditorGUI subThis = this;
					@Override
					protected void fill() {
						// current
						EditorGUI.fillItemCurrent(subThis, player, "type", Utils.asList(type.getId()), null, "activator type", isMandatory(), getEditorIcon(), 0, onModif);
						// select
						setRegularItem(new EditorItem("control_item_select", 2, Mat.ENDER_CHEST, GLocale.GUI_GENERIC_EDITORENUMSELECT.getLine(), GLocale.GUI_GENERIC_EDITORENUMSELECTLORE.getLines()) {
							@Override
							protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
								// selection gui
								EditorGUI subSelection = new EditorGUI(getLastData().getPlugin(), gui, Utils.getNewInventoryName(gui.getName(), "Select"), 54, 44) {
									@Override
									protected void fill() {
										// add values
										for (final ActivatorType val : ActivatorType.values()) {
											final String valName = val.getId();
											setRegularItem(new EditorItem("value_" + valName, -1, Mat.ENDER_CHEST, "§6" + valName, null) {
												@Override
												protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
													Activator curr = Activator.this;
													final Activator result = val.createNew(curr.getId(), curr.getParent(), curr.getLastData().clone(), curr.isMandatory(), curr.getEditorSlot(), curr.getEditorIcon(), curr.getEditorDescription());
													// error loading
													if (result == null) {
														player.sendMessage("§cAn unknown error occured, check the console for more details.");
														gui.open(player);
													}
													// success
													else {
														// replace result
														if (Utils.instanceOf(Activator.this.getParent(), ContainerParseable.class)) {
															((ContainerParseable) Activator.this.getParent()).addComponent(result);
														} else if (Utils.instanceOf(Activator.this.getParent(), ListParseable.class)) {
															((ListParseable<Activator>) Activator.this.getParent()).addElement(result);
														}
														onModif.callback(subThis, player);
														// create result GUI
														String name = Utils.getNewInventoryName(gui.getName(), result.getId());
														EditorGUI comp = new EditorGUI(result.getLastData().getPlugin(), gui.getParent(), name, result.getEditorSize(), result.getEditorMaxRegularSlot()) {
															private EditorGUI compThis = this;
															@Override
															protected void fill() {
																result.fillEditor(compThis, player, onModif);
															}
														};
														// back item
														comp.setPersistentItem(new EditorItem("control_item_back", result.getEditorBackSlot(), Mat.ARROW, GLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
															@Override
															protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
																gui.getParent().open(player);
															}
														});
														// open it
														comp.open(player);
													}
												}
											});
										}
										// back item
										setPersistentItem(new EditorItem("control_item_back", 52, Mat.ARROW, GLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
											@Override
											protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
												gui.open(player);
											}
										});
									}
								};
								// open it
								subSelection.open(player);
							}
						});
						// back item
						setPersistentItem(new EditorItem("control_item_back", 8, Mat.ARROW, GLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
							@Override
							protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
								gui.open(player);
							}
						});
					}
				};
				// open it
				sub.open(player);
			}
		});
		// super
		super.fillEditor(gui, player, onModif);
	}

	// static methods
	/**
	 * Load an element from a configuration
	 * @return the loaded activator, or null if couldn't instantiate it for some reason
	 */
	// TODO : pour les trucs comme ça (qui se loadent de manière spéciale), faire genre une registration quelque part, pour les load en compact correctement (avec cette méthode)
	// (il faudra une interface ou qqch dans le genre)
	public static Activator load(String id, Parseable parent, DataLink data, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		// compact
		ActivatorType type = null;
		if (data instanceof CompactDataLink) {
			CompactDataLink compact = (CompactDataLink) data;
			// missing type setting
			if (!compact.getParameters().containsKey("type")) {
				data.log("missing mandatory primitive setting of type activator type");
				return null;
			}
			// invalid type
			type = ActivatorType.valueOf(compact.getParameters().get("type"));
			if (type == null) {
				data.log("invalid primitive setting of type activator type");
				return null;
			}
		} else if (data instanceof RegularDataLink) {
			RegularDataLink regular = (RegularDataLink) data;
			// missing type setting
			if (!regular.getConfig().contains(regular.getPath() + ".type")) {
				data.log("missing mandatory primitive setting of type activator type");
				return null;
			}
			// invalid type
			type = ActivatorType.valueOf(regular.getConfig().getString(regular.getPath() + ".type", ""));
			if (type == null) {
				data.log("invalid primitive setting of type activator type");
				return null;
			}
		} else {
			return null;
		}
		// create
		return type.createNew(id, parent, data, mandatory, editorSlot, editorIcon, editorDescription);
	}

}
