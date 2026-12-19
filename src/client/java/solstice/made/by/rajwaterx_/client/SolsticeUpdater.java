package solstice.made.by.rajwaterx_.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

public class SolsticeUpdater {
    public static final String CURRENT_VERSION = "v25.0";
    private static final String REPO_API = "https://github.com";

    public static volatile boolean updateAvailable = false;
    public static volatile boolean isDownloading = false;
    public static volatile boolean updateInstalled = false;
    public static volatile String latestTag = "";
    public static volatile String downloadUrl = "";
    public static volatile String statusText = "v25.0 • Check Update";

    private static File getTagFile() {
        File dir = new File(Minecraft.getInstance().gameDirectory, "solstice");
        dir.mkdirs();
        return new File(dir, "installed_release_tag.txt");
    }

    private static String getSavedTag() {
        try {
            File f = getTagFile();
            if (f.exists()) return Files.readString(f.toPath()).trim();
        } catch (Exception ignored) {}
        return "";
    }

    public static void checkForUpdatesAsync() {
        statusText = "Checking GitHub...";
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(REPO_API).openConnection();
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "Solstice-Client-Updater");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                int code = conn.getResponseCode();
                if (code != 200) {
                    statusText = "Check Err (" + code + ")";
                    return;
                }

                JsonObject json = JsonParser.parseReader(new InputStreamReader(conn.getInputStream())).getAsJsonObject();
                String tag = json.has("tag_name") ? json.get("tag_name").getAsString() : "";
                JsonArray assets = json.getAsJsonArray("assets");
                String jarUrl = "";
                if (assets != null) {
                    for (JsonElement el : assets) {
                        JsonObject a = el.getAsJsonObject();
                        String name = a.get("name").getAsString();
                        if (name.endsWith(".jar") && !name.contains("-sources")) {
                            jarUrl = a.get("browser_download_url").getAsString();
                            break;
                        }
                    }
                }
                String saved = getSavedTag();
                if (saved.isEmpty() && !tag.isEmpty()) {
                    try { Files.writeString(getTagFile().toPath(), tag); } catch (Exception ignored) {}
                    saved = tag;
                }
                if (!tag.isEmpty() && !tag.equalsIgnoreCase(saved) && !jarUrl.isEmpty()) {
                    latestTag = tag;
                    downloadUrl = jarUrl;
                    updateAvailable = true;
                    statusText = "Update " + tag + " Available!";
                } else {
                    updateAvailable = false;
                    statusText = "v25.0 • Up to Date";
                }
            } catch (Exception e) {
                statusText = "Offline (Tap to Retry)";
            }
        }, "Solstice-Update-Checker").start();
    }

    private static File resolveActualModJar() {
        try {
            var modOpt = FabricLoader.getInstance().getModContainer("solstice-client");
            if (modOpt.isPresent()) {
                for (Path p : modOpt.get().getOrigin().getPaths()) {
                    File f = p.toFile();
                    if (f.isFile() && f.getName().endsWith(".jar")) return f;
                }
            }
        } catch (Exception ignored) {}
        File mcDir = Minecraft.getInstance().gameDirectory;
        File verDir = new File(mcDir, "versions");
        if (verDir.isDirectory()) {
            File[] vers = verDir.listFiles();
            if (vers != null) {
                for (File v : vers) {
                    File candidate = new File(v, "mods/solstice-client-1.0.0.jar");
                    if (candidate.exists()) return candidate;
                }
            }
        }
        return new File(mcDir, "mods/solstice-client-1.0.0.jar");
    }

    public static void downloadAndInstallAsync() {
        if (isDownloading) return;
        if (!updateAvailable || downloadUrl.isEmpty()) {
            checkForUpdatesAsync();
            return;
        }
        isDownloading = true;
        statusText = "Downloading " + latestTag + "...";
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(downloadUrl).openConnection();
                conn.setRequestProperty("User-Agent", "Solstice-Client-Updater");
                conn.setInstanceFollowRedirects(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(20000);

                File targetJar = resolveActualModJar();
                targetJar.getParentFile().mkdirs();
                File tempJar = new File(targetJar.getParentFile(), "solstice-client-update.tmp");

                try (InputStream in = conn.getInputStream(); FileOutputStream out = new FileOutputStream(tempJar)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                }

                if (targetJar.exists()) targetJar.delete();
                if (tempJar.renameTo(targetJar)) {
                    try { Files.writeString(getTagFile().toPath(), latestTag); } catch (Exception ignored) {}
                    updateInstalled = true;
                    updateAvailable = false;
                    statusText = "Updated! Restart MC";
                } else {
                    targetJar.deleteOnExit();
                    updateInstalled = true;
                    statusText = "Staged! Restart MC";
                }
            } catch (Exception e) {
                statusText = "Download Failed";
            } finally {
                isDownloading = false;
            }
        }, "Solstice-Update-Downloader").start();
    }
}
