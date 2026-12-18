package solstice.made.by.rajwaterx_.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class SolsticeUpdater {
    public static final String CURRENT_VERSION = "v8.0";
    private static final String REPO_API = "https://github.com";

    public static volatile boolean updateAvailable = false;
    public static volatile boolean isDownloading = false;
    public static volatile boolean updateInstalled = false;
    public static volatile String latestTag = "";
    public static volatile String downloadUrl = "";
    public static volatile String statusText = "";

    public static void checkForUpdatesAsync() {
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(REPO_API).openConnection();
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "Solstice-Client-Updater");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                if (conn.getResponseCode() != 200) return;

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
                if (!tag.isEmpty() && !tag.equalsIgnoreCase(CURRENT_VERSION) && !jarUrl.isEmpty()) {
                    latestTag = tag;
                    downloadUrl = jarUrl;
                    updateAvailable = true;
                    statusText = "Update " + tag + " Ready!";
                }
            } catch (Exception ignored) {}
        }, "Solstice-Update-Checker").start();
    }

    public static void downloadAndInstallAsync() {
        if (isDownloading || downloadUrl.isEmpty()) return;
        isDownloading = true;
        statusText = "Downloading " + latestTag + "...";
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(downloadUrl).openConnection();
                conn.setRequestProperty("User-Agent", "Solstice-Client-Updater");
                conn.setInstanceFollowRedirects(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);

                File modsDir = new File(Minecraft.getInstance().gameDirectory, "mods");
                modsDir.mkdirs();
                File tempJar = new File(modsDir, "solstice-client-update.tmp");
                File targetJar = new File(modsDir, "solstice-client-1.0.0.jar");

                try (InputStream in = conn.getInputStream(); FileOutputStream out = new FileOutputStream(tempJar)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                }

                // Replace old jar cleanly (works directly on Android/Linux; stages on Windows)
                if (targetJar.exists()) targetJar.delete();
                if (tempJar.renameTo(targetJar)) {
                    updateInstalled = true;
                    statusText = "Updated! Restart MC";
                } else {
                    targetJar.deleteOnExit();
                    statusText = "Staged! Restart MC";
                    updateInstalled = true;
                }
            } catch (Exception e) {
                statusText = "Update Failed";
            } finally {
                isDownloading = false;
            }
        }, "Solstice-Update-Downloader").start();
    }
}
