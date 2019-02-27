package be.pyrrh4.questcreator.loadable.setting;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.PyrCore;
import be.pyrrh4.pyrcore.lib.loadable.AbstractUniqueSetting;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorCallback;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorItem;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.placeholder.PlaceholderParser;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.pyrcore.lib.util.input.ChatInput;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.model.util.Cooldown;

public class SettingCooldown extends AbstractUniqueSetting<Cooldown> {

	// base
	public SettingCooldown(String id, String def, boolean mandatory, List<String> description) {
		super(id, def, mandatory, "cooldown", description);
	}

	// methods
	@Override
	public Cooldown parse(String raw) {
		List<String> split = Utils.split(" ", raw, false);
		Cooldown.Type type = Utils.valueOfOrNull(Cooldown.Type.class, split.get(0));
		return type == null ? null : new Cooldown(type, split.size() == 2 ? split.get(1) : null);
	}

	@Override
	public void initializeEditorItem(final EditorGUI parent, final int slot, final EditorCallback onModif) {
		// sub
		parent.setRegularItem(new EditorItem(getId(), slot, Mat.BAKED_POTATO, getId(), fillEditorItemLore()) {
			@Override
			public void onClick(Player player, ClickType clickType, int pageIndex) {
				// init
				EditorGUI sub = new EditorGUI(parent, getId(), 9, 8) {
					private final EditorGUI subThis = this;
					@Override
					protected void fill() {
						// select
						setRegularItem(new EditorItem("type_select", 1, Mat.ENDER_CHEST, PCLocale.GUI_GENERIC_EDITORENUMTYPESELECT.getLine(), fillEditorItemLore(PCLocale.GUI_GENERIC_EDITORENUMSELECTLORE.getLines())) {
							@Override
							protected void onClick(Player player, ClickType clickType, int pageIndex) {
								// init
								EditorGUI subEnum = new EditorGUI(subThis, "Select type") {
									private EditorGUI subEnumThis = this;
									@Override
									protected void fill() {
										// values
										int valueSlot = -1;
										for (final Cooldown.Type value : Cooldown.Type.values()) {
											subEnumThis.setRegularItem(new EditorItem("value_" + value.name(), ++valueSlot, Mat.ENDER_CHEST, value.name(), null) {
												@Override
												protected void onClick(Player player, ClickType clickType, int pageIndex) {
													String setting = getValue() != null && getValue().contains(" ") ? getValue().split(" ")[1] : null;
													setValue(value.name() + (setting != null ? " " + setting : ""));
													onModif.callback();
													subThis.open(player);
												}
											});
										}
										// back
										subEnumThis.setPersistentItem(new EditorItem("back", 52, Mat.ARROW, PCLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
											@Override
											protected void onClick(Player player, ClickType clickType, int pageIndex) {
												subThis.open(player);
											}
										});
									}
								};
								// open sub
								subEnum.open(player);
							}
						});
						// raw
						setRegularItem(new EditorItem("type_raw", 2, Mat.COMMAND_BLOCK, PCLocale.GUI_GENERIC_EDITORTYPERAW.getLine(), fillEditorItemLore(PCLocale.GUI_GENERIC_EDITORRAWLORE.getLines("{placeholders}", PlaceholderParser.describeAll()))) {
							@Override
							protected void onClick(Player player, ClickType clickType, int pageIndex) {
								// chat
								player.closeInventory();
								PCLocale.MSG_GENERIC_CHATINPUT.send(player);
								PyrCore.inst().getChatInputs().put(player, new ChatInput() {
									@Override
									public void onChat(Player player, String value) {
										if (!value.replace(" ", "").equalsIgnoreCase("cancel")) {
											String setting = getValue() != null && getValue().contains(" ") ? getValue().split(" ")[1] : null;
											setValue(value + (setting != null ? " " + setting : ""));
											onModif.callback();
										}
										subThis.open(player);
									}
								});
							}
						});
						// setting
						setRegularItem(new EditorItem("setting", 4, Mat.COMMAND_BLOCK, QCLocale.GUI_QUESTCREATOR_EDITORCOOLDOWNSETTING.getLine(), fillEditorItemLore(PCLocale.GUI_GENERIC_EDITORRAWLORE.getLines("{placeholders}", PlaceholderParser.describeAll()))) {
							@Override
							protected void onClick(Player player, ClickType clickType, int pageIndex) {
								// chat
								player.closeInventory();
								PCLocale.MSG_GENERIC_CHATINPUT.send(player);
								PyrCore.inst().getChatInputs().put(player, new ChatInput() {
									@Override
									public void onChat(Player player, String value) {
										if (!value.replace(" ", "").equalsIgnoreCase("cancel")) {
											String type = getValue() != null && getValue().contains(" ") ? getValue().split(" ")[0] : getValue();
											setValue(type + " " + value);
											onModif.callback();
										}
										subThis.open(player);
									}
								});
							}
						});
						// delete
						setPersistentItem(new EditorItem("delete", 6, Mat.TNT_MINECART, PCLocale.GUI_GENERIC_EDITORITEMDELETESELF.getLine(), PCLocale.GUI_GENERIC_EDITORITEMDELETESELFLORE.getLines()) {
							@Override
							protected void onClick(Player player, ClickType clickType, int pageIndex) {
								setValue(null);
								onModif.callback();
								open(player);
							}
						});
						// back
						setPersistentItem(new EditorItem("back", 8, Mat.ARROW, PCLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
							@Override
							protected void onClick(Player player, ClickType clickType, int pageIndex) {
								parent.open(player);
							}
						});
					}
				};
				// open sub
				sub.open(player);
			}
		});
	}

}
