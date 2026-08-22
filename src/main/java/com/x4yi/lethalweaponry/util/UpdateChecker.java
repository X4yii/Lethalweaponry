package com.x4yi.lethalweaponry.util;
import com.x4yi.lethalweaponry.LethalWeaponry;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.FileInputStream;
import com.x4yi.lethalweaponry.config.ConfigManager;
public class UpdateChecker {
    public static boolean updateAvailable = false;
    public static String latestVersion = LethalWeaponry.VERSION;
    public static String latestUrl = "https://github.com/X4yii/Lethalweaponry/releases";
    public static String latestType = "Release";
    public static class CachedRelease {
        public final String version;
        public String body;
        public final boolean isLocal;
        public final String downloadUrl;
        public CachedRelease(String version, String body, boolean isLocal, String downloadUrl) {
            this.version = version;
            this.body = body;
            this.isLocal = isLocal;
            this.downloadUrl = downloadUrl;
        }
    }
    public static final List<CachedRelease> cachedReleases = new ArrayList<>();
    public static boolean hasChecked = false;
    public static String checkStatus = "";
    public static boolean isChecking = false;
    public static int downloadedCount = 0;
    public static int totalToDownload = 0;
    public static String currentDownloadName = "";
    public static void loadLocalChangelog() {
        synchronized (cachedReleases) {
            cachedReleases.clear();
            try {
                String filename = "assets/lethalweaponry/changelogs/" + LethalWeaponry.VERSION + ".md";
                InputStream stream = UpdateChecker.class.getClassLoader().getResourceAsStream(filename);
                if (stream != null) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line).append("\n");
                    }
                    reader.close();
                    cachedReleases.add(new CachedRelease(LethalWeaponry.VERSION, sb.toString(), true, null));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                File configDir = ConfigManager.getConfigDir();
                if (configDir != null) {
                    File cacheDir = new File(configDir, "changelogs");
                    if (cacheDir.exists() && cacheDir.isDirectory()) {
                        File[] files = cacheDir.listFiles();
                        if (files != null) {
                            for (File f : files) {
                                if (f.isFile() && f.getName().startsWith("changelog-") && f.getName().endsWith(".md")) {
                                    String version = f.getName().substring("changelog-".length(), f.getName().length() - 3);
                                    boolean exists = false;
                                    for (CachedRelease r : cachedReleases) {
                                        if (r.version.equalsIgnoreCase(version)) {
                                            exists = true;
                                            break;
                                        }
                                    }
                                    if (!exists) {
                                        BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8));
                                        StringBuilder sb = new StringBuilder();
                                        String line;
                                        while ((line = reader.readLine()) != null) {
                                            sb.append(line).append("\n");
                                        }
                                        reader.close();
                                        cachedReleases.add(new CachedRelease(version, sb.toString(), true, null));
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                File devDir = new File("docs/changelogs");
                if (devDir.exists() && devDir.isDirectory()) {
                    File[] devFiles = devDir.listFiles();
                    if (devFiles != null) {
                        for (File f : devFiles) {
                            if (f.isFile() && f.getName().startsWith("changelog-") && f.getName().endsWith(".md")) {
                                String version = f.getName().substring("changelog-".length(), f.getName().length() - 3);
                                boolean exists = false;
                                for (CachedRelease r : cachedReleases) {
                                    if (r.version.equalsIgnoreCase(version)) {
                                        exists = true;
                                        break;
                                    }
                                }
                                if (!exists) {
                                    BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8));
                                    StringBuilder sb = new StringBuilder();
                                    String line;
                                    while ((line = reader.readLine()) != null) {
                                        sb.append(line).append("\n");
                                    }
                                    reader.close();
                                    cachedReleases.add(new CachedRelease(version, sb.toString(), true, null));
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            cachedReleases.sort((a, b) -> isNewer(a.version, b.version) ? -1 : (isNewer(b.version, a.version) ? 1 : 0));
        }
    }
    public static void check() {
        loadLocalChangelog();
        if (hasChecked || isChecking) return;
        isChecking = true;
        checkStatus = "Connecting...";
        totalToDownload = 0;
        downloadedCount = 0;
        currentDownloadName = "";
        new Thread(() -> {
            try {
                URL url = new URL("https://api.github.com/repos/X4yii/Lethalweaponry/contents/docs/changelogs");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "LethalWeaponryMod");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                if (conn.getResponseCode() == 200) {
                    InputStream in = conn.getInputStream();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();
                    JsonArray array = new JsonParser().parse(sb.toString()).getAsJsonArray();
                    List<CachedRelease> toDownload = new ArrayList<>();
                    synchronized (cachedReleases) {
                        for (JsonElement elem : array) {
                            JsonObject obj = elem.getAsJsonObject();
                            String name = obj.get("name").getAsString();
                            if (name.startsWith("changelog-") && name.endsWith(".md")) {
                                String tag = name.substring("changelog-".length(), name.length() - 3);
                                boolean alreadyCached = false;
                                for (CachedRelease r : cachedReleases) {
                                    if (r.version.equalsIgnoreCase(tag)) {
                                        alreadyCached = true;
                                        break;
                                    }
                                }
                                if (!alreadyCached) {
                                    String downloadUrl = obj.get("download_url").getAsString();
                                    CachedRelease newStub = new CachedRelease(tag, null, false, downloadUrl);
                                    toDownload.add(newStub);
                                    cachedReleases.add(newStub);
                                }
                            }
                        }
                        cachedReleases.sort((a, b) -> isNewer(a.version, b.version) ? -1 : (isNewer(b.version, a.version) ? 1 : 0));
                    }
                    String newest = LethalWeaponry.VERSION;
                    String newestUrl = latestUrl;
                    String newestType = "Release";
                    synchronized (cachedReleases) {
                        if (!cachedReleases.isEmpty()) {
                            CachedRelease latest = cachedReleases.get(0);
                            if (isNewer(latest.version, newest)) {
                                newest = latest.version;
                                newestUrl = "https://github.com/X4yii/Lethalweaponry/releases/tag/" + newest;
                                newestType = isBeta(newest) ? "Beta" : "Release";
                            }
                        }
                    }
                    if (!newest.equalsIgnoreCase(LethalWeaponry.VERSION)) {
                        latestVersion = newest;
                        latestUrl = newestUrl;
                        latestType = newestType;
                        updateAvailable = true;
                    }
                    totalToDownload = toDownload.size();
                    if (totalToDownload > 0) {
                        checkStatus = "Downloading...";
                        File configDir = ConfigManager.getConfigDir();
                        File cacheDir = null;
                        if (configDir != null) {
                            cacheDir = new File(configDir, "changelogs");
                            if (!cacheDir.exists()) cacheDir.mkdirs();
                        }
                        for (CachedRelease release : toDownload) {
                            if (release.downloadUrl != null) {
                                currentDownloadName = "changelog-" + release.version + ".md";
                                try {
                                    URL dl = new URL(release.downloadUrl);
                                    HttpURLConnection dlConn = (HttpURLConnection) dl.openConnection();
                                    dlConn.setRequestMethod("GET");
                                    dlConn.setRequestProperty("User-Agent", "LethalWeaponryMod");
                                    dlConn.setConnectTimeout(5000);
                                    dlConn.setReadTimeout(5000);
                                    if (dlConn.getResponseCode() == 200) {
                                        InputStream dlIn = dlConn.getInputStream();
                                        BufferedReader dlReader = new BufferedReader(new InputStreamReader(dlIn, StandardCharsets.UTF_8));
                                        StringBuilder dlSb = new StringBuilder();
                                        String dlLine;
                                        while ((dlLine = dlReader.readLine()) != null) {
                                            dlSb.append(dlLine).append("\n");
                                        }
                                        dlReader.close();
                                        String bodyText = dlSb.toString();
                                        release.body = bodyText;
                                        if (cacheDir != null && cacheDir.exists()) {
                                            File cachedFile = new File(cacheDir, currentDownloadName);
                                            try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(cachedFile), StandardCharsets.UTF_8)) {
                                                writer.write(bodyText);
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                downloadedCount++;
                            }
                        }
                    }
                    hasChecked = true;
                    checkStatus = "Synced!";
                } else {
                    checkStatus = "Sync Error (" + conn.getResponseCode() + ")";
                }
            } catch (Exception e) {
                e.printStackTrace();
                checkStatus = "Connection Failed";
            } finally {
                isChecking = false;
            }
        }).start();
    }
    public static boolean isBeta(String version) {
        String clean = version.toLowerCase().replaceAll("^r", "").trim();
        for (int i = 0; i < clean.length(); i++) {
            char c = clean.charAt(i);
            if (!Character.isDigit(c) && c != '.') {
                return true;
            }
        }
        return false;
    }
    public static boolean isNewer(String remote, String local) {
        if (remote == null || local == null) return false;
        if (remote.equalsIgnoreCase(local)) return false;
        String rClean = remote.toLowerCase().replaceAll("^r", "").trim();
        String lClean = local.toLowerCase().replaceAll("^r", "").trim();
        String rSem = rClean;
        String rSuff = "";
        for (int i = 0; i < rClean.length(); i++) {
            char c = rClean.charAt(i);
            if (!Character.isDigit(c) && c != '.') {
                rSem = rClean.substring(0, i);
                rSuff = rClean.substring(i);
                break;
            }
        }
        String lSem = lClean;
        String lSuff = "";
        for (int i = 0; i < lClean.length(); i++) {
            char c = lClean.charAt(i);
            if (!Character.isDigit(c) && c != '.') {
                lSem = lClean.substring(0, i);
                lSuff = lClean.substring(i);
                break;
            }
        }
        String[] rParts = rSem.split("\\.");
        String[] lParts = lSem.split("\\.");
        int maxLength = Math.max(rParts.length, lParts.length);
        for (int i = 0; i < maxLength; i++) {
            int rVal = i < rParts.length && !rParts[i].isEmpty() ? Integer.parseInt(rParts[i]) : 0;
            int lVal = i < lParts.length && !lParts[i].isEmpty() ? Integer.parseInt(lParts[i]) : 0;
            if (rVal > lVal) return true;
            if (rVal < lVal) return false;
        }
        boolean rIsBeta = !rSuff.isEmpty();
        boolean lIsBeta = !lSuff.isEmpty();
        if (!rIsBeta && lIsBeta) return true;
        if (rIsBeta && !lIsBeta) return false;
        if (rIsBeta && lIsBeta) {
            return rSuff.compareTo(lSuff) > 0;
        }
        return false;
    }
}