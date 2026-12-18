package solstice.made.by.rajwaterx_.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class SolsticeConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static String activeProfile = "Default";

    private static File getFile() {
        File dir = new File(Minecraft.getInstance().gameDirectory, "solstice");
        dir.mkdirs();
        String safe = activeProfile.toLowerCase().replace(" ", "_");
        return new File(dir, "profile_" + safe + ".json");
    }

    public static void switchProfile(String name) {
        save();
        activeProfile = name;
        load();
    }

    public static void save() {
        try {
            JsonObject obj = new JsonObject();
            Class<?>[] targets = {SolsticeClientClient.class, PvpState.class};
            for (Class<?> cls : targets) for (Field f : cls.getDeclaredFields()) {
                int m = f.getModifiers();
                if (Modifier.isPublic(m) && Modifier.isStatic(m) && !Modifier.isFinal(m)) {
                    Object val = f.get(null);
                    if (val instanceof Boolean b) obj.addProperty(f.getName(), b);
                    else if (val instanceof Integer i) obj.addProperty(f.getName(), i);
                    else if (val instanceof Float fl) obj.addProperty(f.getName(), fl);
                    else if (val instanceof Double d) obj.addProperty(f.getName(), d);
                    else if (val instanceof String s) obj.addProperty(f.getName(), s);
                }
            }
            try (FileWriter w = new FileWriter(getFile())) {
                GSON.toJson(obj, w);
            }
        } catch (Exception ignored) {}
    }

    public static void load() {
        File file = getFile();
        if (!file.exists()) return;
        try (FileReader r = new FileReader(file)) {
            JsonObject obj = JsonParser.parseReader(r).getAsJsonObject();
            Class<?>[] targets = {SolsticeClientClient.class, PvpState.class};
            for (Class<?> cls : targets) for (Field f : cls.getDeclaredFields()) {
                int m = f.getModifiers();
                if (Modifier.isPublic(m) && Modifier.isStatic(m) && !Modifier.isFinal(m) && obj.has(f.getName())) {
                    Class<?> t = f.getType();
                    if (t == boolean.class) f.setBoolean(null, obj.get(f.getName()).getAsBoolean());
                    else if (t == int.class) f.setInt(null, obj.get(f.getName()).getAsInt());
                    else if (t == float.class) f.setFloat(null, obj.get(f.getName()).getAsFloat());
                    else if (t == double.class) f.setDouble(null, obj.get(f.getName()).getAsDouble());
                    else if (t == String.class) f.set(null, obj.get(f.getName()).getAsString());
                }
            }
        } catch (Exception ignored) {}
    }
}
