package com.guillaumevdn.questcreator.command;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentPlayer;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentString;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorPerformglobalobject extends Subcommand {

	private ArgumentPlayer argumentTarget = addArgumentPlayer(NeedType.REQUIRED, false, null, TextGeneric.commandParameterUsageTarget, true);
	private ArgumentString argumentObject = addArgumentString(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageObject);

	public QuestcreatorPerformglobalobject() {
		super(false, PermissionQC.inst().questcreatorCommandPerformglobalobject, TextQC.commandDescriptionQuestcreatorPerformglobalobject,
				ConfigQC.commandsAliasesPerformglobalobject);
	}

	@Override
	public void perform(CommandCall call) {
		Player target = argumentTarget.get(call);
		ElementQuestObject object = ConfigQC.globalQuestObjects.getElement(argumentObject.get(call)).orNull();
		if (object == null) {
			TextQC.messageCommandQuestcreatorRunglobalobjectUnknown.replace("{object}", () -> argumentObject.get(call)).send(call.getSender());
			return;
		}
		object.attemptToPerformInstantEffects(CollectionUtils.asList(target), Replacer.justPlayer(target), null, null, null, null, null);
	}

}
