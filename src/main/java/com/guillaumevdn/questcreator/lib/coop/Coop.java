package com.guillaumevdn.questcreator.lib.coop;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.string.placeholder.ReplacerData;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;

/**
 * @author GuillaumeVDN
 */
public class Coop implements Replacer {

	private UUID uuid = UUID.randomUUID();
	private Party party;
	private List<UUID> invited = new ArrayList<>();
	private ElementModel model;
	private QuestStartCause startCause;
	private CoopGUILeader guiLeader;
	private CoopGUICoop guiCoop;

	public Coop(Party party, ElementModel model, QuestStartCause startCause) {
		this.party = party;
		this.model = model;
		this.startCause = startCause;
		this.guiLeader = new CoopGUILeader(this);
		this.guiCoop = new CoopGUICoop(this);
	}

	// ----- get
	public UUID getId() {
		return uuid;
	}

	public Party getParty() {
		return party;
	}

	@Override
	public ReplacerData getReplacerData() {
		return party.getReplacerData().clone().with("{quest}", () -> model.getDisplayName().parseGeneric().orNull());
	}

	public List<UUID> getInvited() {
		return invited;
	}

	public ElementModel getModel() {
		return model;
	}

	public QuestStartCause getStartCause() {
		return startCause;
	}

	public CoopGUILeader getGuiLeader() {
		return guiLeader;
	}

	public CoopGUICoop getGuiCoop() {
		return guiCoop;
	}

	// ----- object
	@Override
	public int hashCode() {
		return Objects.hash(uuid);
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == this)
			return true;
		Coop other = ObjectUtils.castOrNull(obj, Coop.class);
		return other != null && other.uuid.equals(uuid);
	}

}
