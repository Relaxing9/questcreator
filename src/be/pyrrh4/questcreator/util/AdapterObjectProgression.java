package be.pyrrh4.questcreator.util;

import java.io.IOException;
import java.util.UUID;

import be.pyrrh4.pyrcore.libs.com.google.gson.TypeAdapter;
import be.pyrrh4.pyrcore.libs.com.google.gson.stream.JsonReader;
import be.pyrrh4.pyrcore.libs.com.google.gson.stream.JsonToken;
import be.pyrrh4.pyrcore.libs.com.google.gson.stream.JsonWriter;
import be.pyrrh4.questcreator.quest.ObjectProgression;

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
		writer.value(object.getQuest().getUniqueId() + "," + object.getCurrent() + "," + object.getGoal());
	}

}
