package be.pyrrh4.questcreator.model.object.type.server;

import java.util.Map;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.pyrcore.lib.util.collection.SortedMap;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerFireworkSpawn extends AbstractTimerQuestObject {

	// static fields
	private static SortedMap<String, Color> COLORS = new SortedMap<String, Color>();

	static {
		Map<String, Color> map = Utils.asMap("AQUA", Color.AQUA, "BLACK", Color.BLACK, "BLUE", Color.BLUE, "FUCHSIA", Color.FUCHSIA, "GRAY", Color.GRAY, "GREEN", Color.GREEN,
				"LIME", Color.LIME, "MAROON", Color.MAROON, "NAVY", Color.NAVY, "OLIVE", Color.OLIVE, "ORANGE", Color.ORANGE, "PURPLE", Color.PURPLE, "RED", Color.RED, "SILVER", Color.SILVER,
				"TEAL", Color.TEAL, "WHITE", Color.WHITE, "YELLOW", Color.YELLOW);
		for (String key : map.keySet()) {
			COLORS.put(key, map.get(key));
		}
	}

	// base
	public ObjectServerFireworkSpawn(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_FIREWORK_SPAWN, LocationSetting.Need.REQUIRED);
		registerSetting(new SettingEnum<FireworkEffect.Type>("firework.type", FireworkEffect.Type.CREEPER.name(), false, FireworkEffect.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FIREWORKPOWERLORE.getLines()));
		registerSetting(new SettingString("firework.color", "AQUA", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_COLORLORE.getLines()));
		registerSetting(new SettingString("firework.fade_color", "BLUE", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FADECOLORLORE.getLines()));
		registerSetting(new SettingBoolean("firework.flicker", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FLICKERLORE.getLines()));
		registerSetting(new SettingBoolean("firework.trail", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TRAILLORE.getLines()));
		registerSetting(new SettingInteger("firework.power", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FIREWORKPOWERLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		LocationSetting loc = getLoadSetting("location");
		Player leader = quest.getLeader().getPlayer();
		FireworkEffect.Type fireworkType = getSettingEnum("firework.type", FireworkEffect.Type.class).getParsed(leader);
		Color color = COLORS.get(getSettingString("firework.color").getParsed(leader));
		Color fadeColor = COLORS.get(getSettingString("firework.fade_color").getParsed(leader));
		boolean flicker = getSettingBoolean("firework.flicker").getParsed(leader);
		boolean trail = getSettingBoolean("firework.trail").getParsed(leader);
		int power = getSettingInteger("firework.power").getParsed(leader);
		FireworkEffect effect = FireworkEffect.builder().with(fireworkType).withColor(color).withFade(fadeColor).flicker(flicker).trail(trail).build();
		Integer amount = getSettingInteger("amount").getParsed(leader);
		for (int i = 0; i < amount; i++) {
			Location location = loc.getLocationOrRandom(quest.getLeader().getPlayer(), PCUser.getOnlinePlayers(quest.getUsers()));
			Firework firework = (Firework) location.getWorld().spawnEntity(location, EntityType.FIREWORK);
			FireworkMeta meta = firework.getFireworkMeta();
			meta.addEffect(effect);
			meta.setPower(power);
			firework.setFireworkMeta(meta);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
