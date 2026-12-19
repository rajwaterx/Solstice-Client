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
    public static final String CURRENT_VERSION = "v20.0";
    private static final String REPO_API = "https://github.com";

    public static volatile boolean updateAvailable = false;
    public static volatile boolean isDownloading = false;
    public static volatile boolean updateInstalled = false;
    public static volatile String latestTag = "";
    public static volatile long latestReleaseId = 0L;
    public static volatile String downloadUrl = "";
    public static volatile String statusText = "v20.0 • Check Update";

    private static File getVersionMarkerFile() {
        File dir = new File(Minecraft.getInstance().gameDirectory, "solstice");
        dir.mkdirs();
        return new File(dir, "installed_release_id.txt");
    }

    private static long getInstalledReleaseId() {
        try {
            File f = getVersionMarkerFile();
            if (f.exists()) return Long.parseLong(Files.readString(f.toPath()).trim());
        } catch (Exception ignored) {}
        return 0L;
    }

    public static void checkForUpdatesAsync() {
        statusText = "Checking...";
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(REPO_API).openConnection();
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "Solstice-Client-Updater");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                int code = conn.getResponseCode();
                if (code != 200) {
                    statusText = "API Status " + code;
                    return;
                }

                JsonObject json = JsonParser.parseReader(new InputStreamReader(conn.getInputStream())).getAsJsonObject();
                long relId = json.has("id") ? json.get("id").getAsLong() : 0L;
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
                long savedId = getInstalledReleaseId();
                if (savedId == 0L && relId > 0L) {
                    // Record current release ID on first boot so future releases trigger Update Ready!
                    try { Files.writeString(getVersionMarkerFile().toPath(), String.valueOf(relId)); } catch (Exception ignored) {}
                    savedId = relId;
                }
                if (relId > savedId && !jarUrl.isEmpty()) {
                    latestReleaseId = relId;
                    latestTag = tag;
                    downloadUrl = jarUrl;
                    updateAvailable = true;
                    statusText = "Update " + tag + " Ready!";
                } else {
                    updateAvailable = false;
                    statusText = "v20.0 • Up to Date";
                }
            } catch (Exception e) {
                statusText = "Offline";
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
        return new File(Minecraft.getInstance().gameDirectory, "mods/solstice-client-1.0.0.jar");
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
                    try { Files.writeString(getVersionMarkerFile().toPath(), String.valueOf(latestReleaseId)); } catch (Exception ignored) {}
                    updateInstalled = true;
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
