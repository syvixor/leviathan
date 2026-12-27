package dev.syvixor.leviathan;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.event.ClickEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Checks GitHub for a newer Leviathan release once per launch.
 *
 * <p>Fetches {@code update.json} asynchronously, then shows a single chat
 * message on the first client tick where the local player exists.</p>
 */
public class UpdateChecker {
    private static final String UPDATE_URL =
            "https://raw.githubusercontent.com/syvixor/leviathan/main/update.json";
    private static final String DEFAULT_RELEASE_URL =
            "https://github.com/syvixor/leviathan/releases/latest";
    private static final int TIMEOUT_MS = 5000;

    private volatile String latestVersion;
    private volatile String releaseUrl;
    private volatile boolean checkComplete;
    private boolean notified;

    public void checkAsync() {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    fetchLatest();
                } catch (Exception ignored) {
                    // Silent by design: update checks must never affect gameplay.
                } finally {
                    checkComplete = true;
                }
            }
        }, "Leviathan-UpdateChecker");
        thread.setDaemon(true);
        thread.start();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || notified || !checkComplete) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) {
            return;
        }

        notified = true;

        if (latestVersion == null || !isNewer(latestVersion, Leviathan.VERSION)) {
            return;
        }

        String url = (releaseUrl == null || releaseUrl.isEmpty()) ? DEFAULT_RELEASE_URL : releaseUrl;
        IChatComponent message = new ChatComponentText(
                "\u00A7e[Leviathan] \u00A77New Version \u00A7f" + latestVersion + " "
        );
        ChatComponentText link = new ChatComponentText("\u00A7e[Download Latest]");
        ChatStyle style = new ChatStyle();
        style.setChatClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url));
        link.setChatStyle(style);
        message.appendSibling(link);
        mc.thePlayer.addChatMessage(message);
    }

    private void fetchLatest() throws Exception {
        HttpURLConnection connection = null;
        InputStream input = null;
        try {
            connection = (HttpURLConnection) new URL(UPDATE_URL).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("User-Agent", "Leviathan/" + Leviathan.VERSION);
            connection.setRequestProperty("Accept", "application/json");

            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                return;
            }

            input = connection.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
            StringBuilder body = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }

            JsonObject json = new JsonParser().parse(body.toString()).getAsJsonObject();
            if (json.has("latest") && !json.get("latest").isJsonNull()) {
                latestVersion = normalize(json.get("latest").getAsString());
            }
            if (json.has("releaseUrl") && !json.get("releaseUrl").isJsonNull()) {
                releaseUrl = json.get("releaseUrl").getAsString().trim();
            }
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (Exception ignored) {
                    // ignore
                }
            }
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    static boolean isNewer(String latest, String current) {
        int[] latestParts = parseVersion(latest);
        int[] currentParts = parseVersion(current);
        int length = Math.max(latestParts.length, currentParts.length);
        for (int i = 0; i < length; i++) {
            int l = i < latestParts.length ? latestParts[i] : 0;
            int c = i < currentParts.length ? currentParts[i] : 0;
            if (l > c) {
                return true;
            }
            if (l < c) {
                return false;
            }
        }
        return false;
    }

    private static int[] parseVersion(String version) {
        String normalized = normalize(version);
        if (normalized.isEmpty()) {
            return new int[] {0};
        }
        String[] parts = normalized.split("\\.");
        int[] numbers = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            numbers[i] = parsePart(parts[i]);
        }
        return numbers;
    }

    private static int parsePart(String part) {
        StringBuilder digits = new StringBuilder();
        for (int i = 0; i < part.length(); i++) {
            char c = part.charAt(i);
            if (Character.isDigit(c)) {
                digits.append(c);
            } else {
                // Stop at pre-release suffixes like "-beta"; keeps comparison simple.
                break;
            }
        }
        if (digits.length() == 0) {
            return 0;
        }
        try {
            return Integer.parseInt(digits.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String normalize(String version) {
        if (version == null) {
            return "";
        }
        String value = version.trim();
        if (value.startsWith("v") || value.startsWith("V")) {
            value = value.substring(1).trim();
        }
        return value;
    }
}
