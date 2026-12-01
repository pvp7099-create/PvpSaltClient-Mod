package com.pvpsalt.client.util;

import com.pvpsalt.client.PvpSaltClient;
import com.pvpsalt.client.module.MusicModule;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.JavaSoundAudioDevice;
import javazoom.jl.player.Player;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Plays .mp3 (JLayer) and .wav (javax.sound) files from config/pvpsaltclient/music (subfolders allowed).
 * A "song.lrc" next to "song.mp3" supplies timed lyrics.
 */
public final class MusicPlayer {
    private static final List<Path> SONGS = new ArrayList<>();
    private static final Set<String> FAVS = new HashSet<>();
    private static final Random RNG = new Random();
    private static final Pattern TAG = Pattern.compile("\\[(\\d+):(\\d+)(?:[.:](\\d+))?\\]");
    private static volatile int token;
    private static volatile boolean paused;
    private static volatile Path current;
    private static volatile long startMs, pausedAt, pausedTotal;
    private static volatile long[] lrcTimes = new long[0];
    private static volatile String[] lrcLines = new String[0];

    private MusicPlayer() {}

    public static Path dir() {
        return FabricLoader.getInstance().getConfigDir().resolve("pvpsaltclient").resolve("music");
    }

    private static Path favFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("pvpsaltclient").resolve("music-favorites.txt");
    }

    // ---- library ------------------------------------------------------------
    public static synchronized void refresh() {
        SONGS.clear();
        try {
            Files.createDirectories(dir());
            try (Stream<Path> s = Files.walk(dir(), 5)) {
                s.filter(Files::isRegularFile).filter(p -> {
                    String n = p.getFileName().toString().toLowerCase();
                    return n.endsWith(".mp3") || n.endsWith(".wav");
                }).sorted().forEach(SONGS::add);
            }
            FAVS.clear();
            if (Files.exists(favFile())) FAVS.addAll(Files.readAllLines(favFile(), StandardCharsets.UTF_8));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static synchronized List<Path> songs() { return new ArrayList<>(SONGS); }

    /** Path relative to the music folder, without extension, e.g. "chill/song". */
    public static String relName(Path p) {
        String n;
        try { n = dir().relativize(p).toString(); } catch (Exception e) { n = p.getFileName().toString(); }
        n = n.replace('\\', '/');
        int dot = n.lastIndexOf('.');
        return dot > 0 ? n.substring(0, dot) : n;
    }

    public static synchronized boolean isFav(Path p) { return FAVS.contains(relName(p)); }

    public static synchronized void toggleFav(Path p) {
        String k = relName(p);
        if (!FAVS.remove(k)) FAVS.add(k);
        try {
            Files.createDirectories(favFile().getParent());
            Files.write(favFile(), new ArrayList<>(FAVS), StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---- state --------------------------------------------------------------
    public static Path current() { return current; }
    public static boolean isPaused() { return paused; }

    public static String title() {
        Path c = current;
        if (c == null) return "";
        String n = c.getFileName().toString();
        int dot = n.lastIndexOf('.');
        return dot > 0 ? n.substring(0, dot) : n;
    }

    public static long elapsedMs() {
        if (current == null) return 0;
        long end = paused ? pausedAt : System.currentTimeMillis();
        return Math.max(0, end - startMs - pausedTotal);
    }

    /** Current lyric line from the .lrc file, or null when there is none. */
    public static String lyricLine() {
        long[] t = lrcTimes;
        String[] l = lrcLines;
        if (t.length == 0) return null;
        long now = elapsedMs();
        int idx = -1;
        for (int i = 0; i < t.length; i++) { if (t[i] <= now) idx = i; else break; }
        return idx < 0 ? null : l[idx];
    }

    public static void reloadLyrics() { Path c = current; if (c != null) loadLyrics(c); }

    private static void loadLyrics(Path song) {
        lrcTimes = new long[0];
        lrcLines = new String[0];
        try {
            String n = song.getFileName().toString();
            int dot = n.lastIndexOf('.');
            Path lrc = song.resolveSibling((dot > 0 ? n.substring(0, dot) : n) + ".lrc");
            if (!Files.exists(lrc)) return;
            List<long[]> tmpT = new ArrayList<>();
            List<String> tmpL = new ArrayList<>();
            for (String line : Files.readAllLines(lrc, StandardCharsets.UTF_8)) {
                Matcher m = TAG.matcher(line);
                List<Long> stamps = new ArrayList<>();
                int end = 0;
                while (m.find()) {
                    long ms = Long.parseLong(m.group(1)) * 60000L + Long.parseLong(m.group(2)) * 1000L;
                    if (m.group(3) != null) {
                        String f = (m.group(3) + "000").substring(0, 3);
                        ms += Long.parseLong(f);
                    }
                    stamps.add(ms);
                    end = m.end();
                }
                if (stamps.isEmpty()) continue;
                String text = line.substring(end).trim();
                for (long s : stamps) { tmpT.add(new long[] {s}); tmpL.add(text); }
            }
            Integer[] order = new Integer[tmpT.size()];
            for (int i = 0; i < order.length; i++) order[i] = i;
            java.util.Arrays.sort(order, (a, b) -> Long.compare(tmpT.get(a)[0], tmpT.get(b)[0]));
            long[] times = new long[order.length];
            String[] lines = new String[order.length];
            for (int i = 0; i < order.length; i++) { times[i] = tmpT.get(order[i])[0]; lines[i] = tmpL.get(order[i]); }
            lrcTimes = times;
            lrcLines = lines;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---- controls -----------------------------------------------------------
    public static synchronized void play(Path p) {
        final int my = ++token;
        current = p;
        paused = false;
        startMs = System.currentTimeMillis();
        pausedTotal = 0;
        loadLyrics(p);
        Thread t = new Thread(() -> run(p, my), "PvpSalt-Music");
        t.setDaemon(true);
        t.start();
    }

    public static synchronized void stop() {
        token++;
        current = null;
        paused = false;
        lrcTimes = new long[0];
        lrcLines = new String[0];
    }

    public static void togglePause() {
        if (current == null) return;
        if (paused) {
            pausedTotal += System.currentTimeMillis() - pausedAt;
            paused = false;
        } else {
            pausedAt = System.currentTimeMillis();
            paused = true;
        }
    }

    public static synchronized void next() {
        if (SONGS.isEmpty()) return;
        MusicModule m = PvpSaltClient.modules == null ? null : PvpSaltClient.modules.get(MusicModule.class);
        int i = SONGS.indexOf(current);
        int n = (m != null && m.shuffle()) ? RNG.nextInt(SONGS.size()) : (i + 1) % SONGS.size();
        play(SONGS.get(n));
    }

    private static float gainDb() {
        MusicModule m = PvpSaltClient.modules == null ? null : PvpSaltClient.modules.get(MusicModule.class);
        int v = m == null ? 50 : m.volume();
        return v <= 0 ? -80f : (float) (20.0 * Math.log10(v / 100.0));
    }

    private static void run(Path p, int my) {
        try {
            if (p.getFileName().toString().toLowerCase().endsWith(".mp3")) playMp3(p, my);
            else playWav(p, my);
        } catch (Throwable t) {
            t.printStackTrace();
        }
        if (my == token && current != null) {
            MusicModule m = PvpSaltClient.modules == null ? null : PvpSaltClient.modules.get(MusicModule.class);
            if (m != null && m.loop()) play(p); else next();
        }
    }

    /** Audio device that scales the samples by the current volume before playing them. */
    private static final class VolumeDevice extends JavaSoundAudioDevice {
        @Override
        public void write(short[] samples, int offs, int len) throws JavaLayerException {
            float g = (float) Math.pow(10.0, gainDb() / 20.0);
            if (g < 0.999f) {
                for (int i = offs; i < offs + len; i++) samples[i] = (short) (samples[i] * g);
            }
            super.write(samples, offs, len);
        }
    }

    private static void playMp3(Path p, int my) throws Exception {
        try (InputStream in = new BufferedInputStream(Files.newInputStream(p))) {
            Player pl = new Player(in, new VolumeDevice());
            while (my == token) {
                if (paused) { Thread.sleep(50); continue; }
                if (!pl.play(1)) break;
            }
            pl.close();
        }
    }

    private static void playWav(Path p, int my) throws Exception {
        try (AudioInputStream raw = AudioSystem.getAudioInputStream(p.toFile())) {
            AudioFormat base = raw.getFormat();
            AudioFormat dec = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, base.getSampleRate(), 16,
                base.getChannels(), base.getChannels() * 2, base.getSampleRate(), false);
            try (AudioInputStream ais = AudioSystem.getAudioInputStream(dec, raw)) {
                SourceDataLine line = AudioSystem.getSourceDataLine(dec);
                line.open(dec);
                line.start();
                FloatControl gain = line.isControlSupported(FloatControl.Type.MASTER_GAIN)
                    ? (FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN) : null;
                byte[] buf = new byte[4096];
                while (my == token) {
                    if (paused) { Thread.sleep(50); continue; }
                    int n = ais.read(buf, 0, buf.length);
                    if (n < 0) break;
                    if (gain != null) {
                        gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), gainDb())));
                    }
                    line.write(buf, 0, n);
                }
                if (my == token) line.drain(); else line.flush();
                line.stop();
                line.close();
            }
        }
    }
}
