package com.deadorbit.story;

import com.deadorbit.DeadOrbit;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Loads the (sealed) story content shipped in the jar: quests.json and dialogue.json. */
public final class StoryJson {
    public record Objective(String type, List<String> targets, int count) {}
    public record Reward(String item, int count) {}
    public record Quest(String id, int act, String title, String desc, Objective objective, String startNode, String endNode, List<Reward> rewards) {}
    public record Choice(String text, String next, List<String> effects, String require) {}
    public record Node(String id, String speaker, String text, List<String> effects, List<Choice> choices) {}

    private static List<Quest> quests;
    private static Map<String, Node> nodes;

    private static JsonObject read(String file) {
        var in = DeadOrbit.class.getResourceAsStream("/data/deadorbit/story/" + file);
        if (in == null) throw new IllegalStateException("missing story file " + file);
        return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static List<String> strings(JsonObject o, String key) {
        List<String> out = new ArrayList<>();
        if (o.has(key)) for (var e : o.getAsJsonArray(key)) out.add(e.getAsString());
        return out;
    }

    public static synchronized List<Quest> quests() {
        if (quests == null) {
            List<Quest> q = new ArrayList<>();
            for (var e : read("quests.json").getAsJsonArray("quests")) {
                JsonObject o = e.getAsJsonObject(), ob = o.getAsJsonObject("objective");
                List<Reward> rw = new ArrayList<>();
                if (o.has("rewards")) for (var r : o.getAsJsonArray("rewards"))
                    rw.add(new Reward(r.getAsJsonObject().get("item").getAsString(), r.getAsJsonObject().get("count").getAsInt()));
                q.add(new Quest(o.get("id").getAsString(), o.get("act").getAsInt(), o.get("title").getAsString(), o.get("desc").getAsString(),
                        new Objective(ob.get("type").getAsString(), strings(ob, "targets"), ob.has("count") ? ob.get("count").getAsInt() : 1),
                        o.has("start") ? o.get("start").getAsString() : null, o.has("end") ? o.get("end").getAsString() : null, rw));
            }
            quests = Collections.unmodifiableList(q);
        }
        return quests;
    }

    public static synchronized Map<String, Node> nodes() {
        if (nodes == null) {
            Map<String, Node> m = new HashMap<>();
            for (var e : read("dialogue.json").getAsJsonArray("nodes")) {
                JsonObject o = e.getAsJsonObject();
                List<Choice> cs = new ArrayList<>();
                if (o.has("choices")) for (var c : o.getAsJsonArray("choices")) {
                    JsonObject co = c.getAsJsonObject();
                    cs.add(new Choice(co.get("text").getAsString(), co.has("next") ? co.get("next").getAsString() : null, strings(co, "effects"),
                            co.has("require") ? co.get("require").getAsString() : null));
                }
                m.put(o.get("id").getAsString(), new Node(o.get("id").getAsString(), o.get("speaker").getAsString(), o.get("text").getAsString(), strings(o, "effects"), cs));
            }
            nodes = Collections.unmodifiableMap(m);
        }
        return nodes;
    }

    public static Quest quest(int i) { return i >= 0 && i < quests().size() ? quests().get(i) : null; }
    private StoryJson() {}
}
