package com.guillaumevdn.questcreator.util;

import java.io.IOException;
import java.util.UUID;

import com.guillaumevdn.gcore.libs.com.google.gson.TypeAdapter;
import com.guillaumevdn.gcore.libs.com.google.gson.stream.JsonReader;
import com.guillaumevdn.gcore.libs.com.google.gson.stream.JsonToken;
import com.guillaumevdn.gcore.libs.com.google.gson.stream.JsonWriter;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;

public class AdapterObjectProgression extends TypeAdapter<ObjectProgression> {

	@Override
	public ObjectProgression read(JsonReader reader) throws IOException {
		if (reader.peek() == JsonToken.NULL) {
			reader.nextNull();
			return null;
		}
		String[] raw = reader.nextString().split(",");
		return new ObjectProgression(UUID.fromString(raw[0]), Double.parseDouble(raw[1]), Double.parseDouble(raw[2]));
	}

	@Override
	public void write(JsonWriter writer, ObjectProgression object) throws IOException {
		if (object == null) {
			writer.nullValue();
			return;
		}
		writer.value(object.getQuestUUID().toString() + "," + object.getCurrent() + "," + object.getGoal());
	}

}
