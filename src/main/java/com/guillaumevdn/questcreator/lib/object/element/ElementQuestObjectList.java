package com.guillaumevdn.questcreator.lib.object.element;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.guillaumevdn.gcore.TextEditorGeneric;
import com.guillaumevdn.gcore.WorkerGCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.configuration.file.node.SectionNode;
import com.guillaumevdn.gcore.lib.configuration.file.node.SectionNode.SectionNodeType;
import com.guillaumevdn.gcore.lib.element.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.element.editor.EnumSelectorGUI;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.NodeType;
import com.guillaumevdn.gcore.lib.element.struct.map.AbstractMapElement;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.object.Optional;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.serialization.SerializerQC;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestObjectList extends AbstractMapElement<String, QuestObjectNode> {

	private final boolean allowCompactNestedWrite; // for instance, rewards objects, don't care about their IDs

	public ElementQuestObjectList(boolean allowCompactNestedWrite, Element parent, String id, Need need, Text editorDescription) {
		super(String.class, parent, id, need, editorDescription);
		this.allowCompactNestedWrite = allowCompactNestedWrite;
	}

	// ----- get
	@Override
	public final int size() {
		return super.size();
	}

	@Override
	public final boolean isEmpty() {
		return super.isEmpty();
	}

	public Optional<ElementQuestObject> getActualElementValue(String key) {
		return getElement(key).ifPresentMap(node -> node.getActualValue());
	}

	// ----- add/remove
	public QuestObjectNode add(String key, String globalId, ElementGoto localGoto) {
		return super.add(key, new QuestObjectNode(key, globalId, localGoto));
	}

	public QuestObjectNode add(String key, ElementQuestObject value) {
		return super.add(key, new QuestObjectNode(key, value));
	}

	// ----- loading and saving
	@Override
	protected final void clearBeforeRead() {
		clear();
	}

	@Override
	protected void doRead() throws Throwable {
		String path = getConfigurationPath();
		for (String elementId : getSuperElement().getConfiguration().readKeysForSection(path)) {
			// global element
			String globalElementId = null;
			String localGotoValue = null;
			if (!getSuperElement().getConfiguration().isConfigurationSection(path + "." + elementId)) {
				String value = getSuperElement().getConfiguration().readString(path + "." + elementId, "");
				if (value.startsWith("global@")) {
					globalElementId = value.substring("global@".length());
					int index = globalElementId.indexOf(' ');
					if (index != -1) {
						String remaining = globalElementId.substring(index + 1);
						if (remaining.trim().startsWith("goto: ")) {
							globalElementId = globalElementId.substring(0, index);
							localGotoValue = remaining.trim().substring("goto: ".length());
						}
					}
				}
			}
			// add
			if (globalElementId != null) {
				ElementGoto localGoto = new ElementGoto(this /* need a parent for the super element */, "goto", Need.optional(), null);
				if (localGotoValue != null) {
					localGoto.setValue(CollectionUtils.asList(localGotoValue));
				}
				add(elementId, globalElementId, localGoto);
			} else {
				createAndAddLocalElement(elementId).getActualValue().read();
			}
		}
	}

	@Override
	protected void doWrite() throws Throwable {
		final boolean existed = readContains(); // getSuperElement().getConfiguration().getBackingYML().getSectionNode(getConfigurationPath()) != null; // do
												// not override existing section types ; make it a compact nested map only if it wasn't written before

		getSuperElement().getConfiguration().write(getConfigurationPath(), null);
		if (!isEmpty()) {
			SectionNode node = null;
			if (!existed && allowCompactNestedWrite) {
				node = getSuperElement().getConfiguration().getBackingYML().mkdirs(getConfigurationPath(), SectionNodeType.COMPACT_NESTED_MAP);
				node.setSingleValue("_____TO_BE_REMOVED_____", "value", null); // when we call element.write() below, it sets the path to null ; thus, it clears
																				// the parent section, anihilating our hopes that it'll be a compact nested map
			}
			for (QuestObjectNode element : values()) {
				element.getActualValue().write();
				if (element.getType().equals(NodeType.GLOBAL)) {
					Goto localGoto = element.getLocalGoto().parseGeneric().orNull();
					if (element.getLocalGoto().getRawValue() != null) {
						getSuperElement().getConfiguration().write(getConfigurationPath() + "." + element.getKey(),
								"global@" + element.getGlobalId() + " goto: " + SerializerQC.GOTO.serialize(localGoto));
					} else {
						getSuperElement().getConfiguration().write(getConfigurationPath() + "." + element.getKey(), "global@" + element.getGlobalId());
					}
				}
			}
			if (node != null) {
				node.removeConfigNode("_____TO_BE_REMOVED_____");
			}
		}
	}

	protected final QuestObjectNode createAndAddLocalElement(String elementId) {
		return add(elementId, createLocalElement(elementId));
	}

	protected ElementQuestObject createLocalElement(String elementId) {
		return new ElementQuestObject(this, elementId, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.HOPPER;
	}

	@Override
	public List<String> editorCurrentValue() {
		if (isEmpty()) {
			return null;
		}
		return values().stream()
				.map(object -> TextEditorGeneric.elementListElement
						.replace("{element}", () -> object.getId() + " : " + object.getActualValue().getType().getId()).parseLine())
				.collect(Collectors.toList());
	}

	@Override
	public EditorGUI editorGUI(ClickCall fromCall) {
		EditorGUI editor = new EditorGUI(this, fromCall) {

			@Override
			protected boolean doFill() {
				// values
				int slot = -1;
				for (QuestObjectNode node : values()) {
					AbstractElementQuestObject element = node.getActualValue();
					// build icon
					ItemStack icon = element.editorIcon();
					ItemMeta meta = icon.getItemMeta();
					List<String> lore = meta.hasLore() ? meta.getLore() : new ArrayList<>();
					lore.add("§r");
					lore.addAll(TextEditorGeneric.controlDelete.parseLines());
					if (node.getType().equals(NodeType.GLOBAL)) {
						Goto localGoto = node.getLocalGoto().parseGeneric().orNull();
						lore.addAll(TextEditorQC.elementGlobalObject.replace("{goto}", () -> localGoto == null ? "/" : SerializerQC.GOTO.serialize(localGoto))
								.parseLines());
					}
					meta.setLore(lore);
					icon.setItemMeta(meta);
					// set item
					setRegularItem(new GUIItem("element_" + element.getId(), ++slot, icon, call -> {
						// control + drop : delete
						if (call.getType().equals(ClickType.CONTROL_DROP)) {
							remove(node);
							getSuperElement().onEditorChange(ElementQuestObjectList.this);
							refill();
						}
						// right-click : edit local goto
						else if (call.getType().equals(ClickType.SHIFT_RIGHT)) {
							if (node.getType().equals(NodeType.GLOBAL)) {
								WorkerGCore.inst().awaitChatWithSuggestedValue(call.getClicker(), TextEditorGeneric.messageElementBasicEditSuggestCurrent,
										node.getLocalGoto().getRawValueLine(0), value -> {
											if (StringUtils.hasPlaceholders(value)) {
												node.getLocalGoto().setValue(CollectionUtils.asList(value));
												call.getGUI().setRegularItem(buildEditorItem(call.getPageIndex(), call.getSlot()));
												getSuperElement().onEditorChange(ElementQuestObjectList.this);
											} else {
												Goto parsed = SerializerQC.GOTO.deserialize(value);
												if (parsed != null) {
													node.getLocalGoto().setValue(CollectionUtils.asList(value));
													call.getGUI().setRegularItem(buildEditorItem(call.getPageIndex(), call.getSlot()));
													getSuperElement().onEditorChange(ElementQuestObjectList.this);
												}
												call.reopenGUI();
											}
										}, () -> call.reopenGUI());
							}
						}
						// other
						else {
							element.onEditorClick(call);
						}
					}));
				}
				// create items
				setPersistentItem(new GUIItem("new_global_element", 51,
						ItemUtils.createItem(CommonMats.BLAZE_ROD, TextEditorGeneric.controlAddGlobalElementName.parseLine(), null), call -> {
							// left-click : create
							if (call.getType().equals(ClickType.LEFT)) {
								LinkedHashMap<String, Mat> remaining = new LinkedHashMap<>();
								ConfigQC.globalQuestObjects.getIcons().entrySet().stream().sorted((a, b) -> a.getValue().compareTo(b.getValue()))
										.forEach(entry -> {
											if (!keys().contains(entry.getKey())) {
												remaining.put(entry.getKey(), entry.getValue());
											}
										});
								EnumSelectorGUI.openSelector(call.getClicker(), false, getKeySerializer(), () -> remaining, key -> {
									add(key, key, new ElementGoto(ElementQuestObjectList.this /* need a parent for the super element */, "goto",
											Need.optional(), null));
									getSuperElement().onEditorChange(ElementQuestObjectList.this);
									// reopen GUI (that refreshes it since it's an editor GUI)
									call.reopenGUI();
								}, () -> call.reopenGUI());
							}
						}));
				setPersistentItem(new GUIItem("new_element", 50, ItemUtils.createItem(CommonMats.BLAZE_ROD, TextEditorGeneric.controlAddElementName.parseLine(),
						TextEditorGeneric.controlAddElementWithQuick.parseLines()), call -> {
							// left-click : quickly create with a generated id
							if (call.getType().equals(ClickType.LEFT)) {
								// generate numeric id
								int i = 0;
								String key;
								do {
									key = StringUtils.alphabeticCountFor(++i);
								} while (getElement(key).isPresent());
								// create element
								createAndAddLocalElement(key);
								getSuperElement().onEditorChange(ElementQuestObjectList.this);
								// reopen GUI (that refreshes it since it's an editor GUI)
								call.reopenGUI();
							}
							// right-click : manually enter id
							else if (call.getType().equals(ClickType.RIGHT)) {
								editorAskKeyAndCreateAndAddLocalElement(call, (elementId, element) -> {
									getSuperElement().onEditorChange(ElementQuestObjectList.this);
									// reopen GUI (that refreshes it since it's an editor GUI)
									call.reopenGUI();
								}, () -> call.reopenGUI());
							}
						}));
				// done
				return super.doFill();
			}

		};
		return editor;
	}

	protected void editorAskKeyAndCreateAndAddLocalElement(ClickCall call, BiConsumer<String, QuestObjectNode> onCreate, Runnable onCancel) {
		WorkerGCore.inst().awaitChat(call.getClicker(), TextEditorGeneric.messageElementCreateEnterId, raw -> {
			// invalid id, or already exists
			final String id = raw.toLowerCase().trim();
			if (!StringUtils.isAlphanumeric(id.replace("_", ""))) {
				TextEditorGeneric.messageElementCreateInvalidId.replace("{value}", () -> id).send(call.getClicker());
				onCancel.run();
			} else if (getElement(id).isPresent()) {
				TextEditorGeneric.messageElementCreateAlreadyExists.replace("{value}", () -> id).send(call.getClicker());
				onCancel.run();
			}
			// create element
			else {
				QuestObjectNode element = createAndAddLocalElement(id);
				onCreate.accept(element.getId(), element);
			}
		}, onCancel);

	}

}
