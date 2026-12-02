package com.pvpsalt.client.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/** Background downloads for the soundboard: songs from a direct link, and synced lyrics from LRCLIB. */
public final class Downloader {
    private static volatile String status = "";

    private Downloader() {}

    public static String status() { return status; }

    private static HttpClient client() {
        return HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(15)).build();
    }

    /** Downloads a direct .mp3 / .wav link into the music folder. */
    public static void download(String url) {
        final String u = url.trim();
        if (!(u.startsWith("http://") || u.startsWith("https://"))) { status = "Paste a direct link (https://...mp3 or .wav)"; return; }
        String low = u.toLowerCase();
        if (low.contains("youtube.com") || low.contains("youtu.be")) {
            status = "YouTube links are not supported - use a direct .mp3/.wav link";
            return;
        }
        status = "Downloading...";
        Thread t = new Thread(() -> {
            try {
                URI uri = URI.create(u);
                String path = uri.getPath() == null ? "" : uri.getPath();
                String name = URLDecoder.decode(path.substring(path.lastIndexOf('/') + 1), StandardCharsets.UTF_8)
                    .replaceAll("[^A-Za-z0-9 ._()-]", "_");
                String ln = name.toLowerCase();
                if (!(ln.endsWith(".mp3") || ln.endsWith(".wav"))) { status = "The link must end with .mp3 or .wav"; return; }
                Files.createDirectories(MusicPlayer.dir());
                Path dst = MusicPlayer.dir().resolve(name);
                HttpRequest req = HttpRequest.newBuilder(uri).header("User-Agent", "PvpSaltClient").GET().build();
                HttpResponse<Path> resp = client().send(req, HttpResponse.BodyHandlers.ofFile(dst));
                if (resp.statusCode() / 100 != 2) {
                    Files.deleteIfExists(dst);
                    status = "Download failed (HTTP " + resp.statusCode() + ")";
                    return;
                }
                MusicPlayer.refresh();
                status = "Downloaded " + name;
            } catch (Exception e) {
                status = "Download failed: " + e.getMessage();
            }
        }, "PvpSalt-Download");
        t.setDaemon(true);
        t.start();
    }

    /** Looks up synced lyrics (LRC) for the song title on lrclib.net and saves them next to the song. */
    public static void fetchLyrics(Path song, String title) {
        status = "Searching lyrics...";
        Thread t = new Thread(() -> {
            try {
                String q = URLEncoder.encode(title, StandardCharsets.UTF_8);
                HttpRequest req = HttpRequest.newBuilder(URI.create("https://lrclib.net/api/search?q=" + q))
                    .header("User-Agent", "PvpSaltClient").GET().build();
                String body = client().send(req, HttpResponse.BodyHandlers.ofString()).body();
                JsonArray arr = JsonParser.parseString(body).getAsJsonArray();
                for (JsonElement e : arr) {
                    JsonObject o = e.getAsJsonObject();
                    if (!o.has("syncedLyrics") || o.get("syncedLyrics").isJsonNull()) continue;
                    String lrc = o.get("syncedLyrics").getAsString();
                    if (lrc.isBlank()) continue;
                    String n = song.getFileName().toString();
                    int dot = n.lastIndexOf('.');
                    Files.writeString(song.resolveSibling((dot > 0 ? n.substring(0, dot) : n) + ".lrc"), lrc, StandardCharsets.UTF_8);
                    MusicPlayer.reloadLyrics();
                    status = "Lyrics saved for " + title;
                    return;
                }
                status = "No synced lyrics found for \"" + title + "\"";
            } catch (Exception e) {
                status = "Lyrics lookup failed: " + e.getMessage();
            }
        }, "PvpSalt-Lyrics");
        t.setDaemon(true);
        t.start();
    }

    /** Downloads a direct .png skin link into config/pvpsaltclient/skins. */
    public static void downloadSkin(String url) {
        final String u = url.trim();
        if (!(u.startsWith("http://") || u.startsWith("https://"))) { status = "Paste a direct link to a skin .png"; return; }
        status = "Downloading skin...";
        Thread t = new Thread(() -> {
            try {
                URI uri = URI.create(u);
                String path = uri.getPath() == null ? "" : uri.getPath();
                String name = URLDecoder.decode(path.substring(path.lastIndexOf('/') + 1), StandardCharsets.UTF_8)
                    .replaceAll("[^A-Za-z0-9 ._()-]", "_");
                if (name.isBlank() || name.equals("_")) name = "skin-" + (System.currentTimeMillis() % 100000);
                if (!name.toLowerCase().endsWith(".png")) name += ".png";
                Files.createDirectories(SkinStore.dir());
                Path dst = SkinStore.dir().resolve(name);
                HttpRequest req = HttpRequest.newBuilder(uri).header("User-Agent", "PvpSaltClient").GET().build();
                HttpResponse<Path> resp = client().send(req, HttpResponse.BodyHandlers.ofFile(dst));
                if (resp.statusCode() / 100 != 2) {
                    Files.deleteIfExists(dst);
                    status = "Download failed (HTTP " + resp.statusCode() + ")";
                    return;
                }
                status = "Skin saved: " + name;
            } catch (Exception e) {
                status = "Download failed: " + e.getMessage();
            }
        }, "PvpSalt-Skin");
        t.setDaemon(true);
        t.start();
    }
}
