package com.qhr.lyricnotebook.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.qhr.lyricnotebook.model.CorpusItem;
import com.qhr.lyricnotebook.model.LyricWork;
import com.qhr.lyricnotebook.model.Tag;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class LocalDataStore {
    public static final int SCHEMA_VERSION = 1;
    public static final int IMPORT_OK = 0;
    public static final int IMPORT_INVALID_JSON = 1;
    public static final int IMPORT_VERSION_UNSUPPORTED = 2;
    private static final String PREF_NAME = "lyric_notebook_local_store";
    private static final String KEY_INIT = "initialized";
    private static final String KEY_WORKS = "works";
    private static final String KEY_CORPUS = "corpus";
    private static final String KEY_TAGS = "tags";
    private static final String KEY_AUTO_SAVE = "auto_save";
    private static final String KEY_DARK_MODE = "dark_mode";

    private static LocalDataStore instance;
    private final SharedPreferences preferences;

    private LocalDataStore(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        ensureInitialized();
    }

    public static synchronized LocalDataStore getInstance(Context context) {
        if (instance == null) {
            instance = new LocalDataStore(context);
        }
        return instance;
    }

    public List<LyricWork> getWorks() {
        String raw = preferences.getString(KEY_WORKS, "[]");
        List<LyricWork> works = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                works.add(new LyricWork(
                        obj.getLong("id"),
                        obj.optLong("collectionId", 0L),
                        obj.optString("title", ""),
                        obj.isNull("templateId") ? null : obj.optLong("templateId"),
                        obj.optString("content", ""),
                        obj.optString("status", "draft"),
                        obj.optLong("createdAt", System.currentTimeMillis()),
                        obj.optLong("updatedAt", System.currentTimeMillis())
                ));
            }
        } catch (JSONException ignored) {
        }
        return works;
    }

    public void saveWorks(List<LyricWork> works) {
        JSONArray arr = new JSONArray();
        for (LyricWork work : works) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("id", work.getId());
                obj.put("collectionId", work.getCollectionId());
                if (work.getTemplateId() == null) {
                    obj.put("templateId", JSONObject.NULL);
                } else {
                    obj.put("templateId", work.getTemplateId());
                }
                obj.put("title", work.getTitle());
                obj.put("content", work.getContent());
                obj.put("status", work.getStatus());
                obj.put("createdAt", work.getCreatedAt());
                obj.put("updatedAt", work.getUpdatedAt());
                arr.put(obj);
            } catch (JSONException ignored) {
            }
        }
        preferences.edit().putString(KEY_WORKS, arr.toString()).apply();
    }

    public List<CorpusItem> getCorpusItems() {
        String raw = preferences.getString(KEY_CORPUS, "[]");
        List<CorpusItem> items = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                items.add(new CorpusItem(
                        obj.getLong("id"),
                        obj.optString("text", ""),
                        obj.optString("note", ""),
                        jsonToLongList(obj.optJSONArray("tagIds")),
                        jsonToLongList(obj.optJSONArray("linkedWorkIds")),
                        obj.optLong("createdAt", System.currentTimeMillis()),
                        obj.optLong("updatedAt", System.currentTimeMillis())
                ));
            }
        } catch (JSONException ignored) {
        }
        return items;
    }

    public void saveCorpusItems(List<CorpusItem> items) {
        JSONArray arr = new JSONArray();
        for (CorpusItem item : items) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("id", item.getId());
                obj.put("text", item.getText());
                obj.put("note", item.getNote());
                obj.put("tagIds", longListToJson(item.getTagIds()));
                obj.put("linkedWorkIds", longListToJson(item.getLinkedWorkIds()));
                obj.put("createdAt", item.getCreatedAt());
                obj.put("updatedAt", item.getUpdatedAt());
                arr.put(obj);
            } catch (JSONException ignored) {
            }
        }
        preferences.edit().putString(KEY_CORPUS, arr.toString()).apply();
    }

    public boolean isAutoSaveEnabled() {
        return preferences.getBoolean(KEY_AUTO_SAVE, true);
    }

    public void setAutoSaveEnabled(boolean enabled) {
        preferences.edit().putBoolean(KEY_AUTO_SAVE, enabled).apply();
    }

    public boolean isDarkModeEnabled() {
        return preferences.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkModeEnabled(boolean enabled) {
        preferences.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public List<Tag> getTags() {
        String raw = preferences.getString(KEY_TAGS, "[]");
        List<Tag> tags = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                tags.add(new Tag(
                        obj.getLong("id"),
                        obj.optString("name", ""),
                        obj.optString("color", "#666666")
                ));
            }
        } catch (JSONException ignored) {
        }
        return tags;
    }

    public void saveTags(List<Tag> tags) {
        JSONArray arr = new JSONArray();
        for (Tag tag : tags) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("id", tag.getId());
                obj.put("name", tag.getName());
                obj.put("color", tag.getColor());
                arr.put(obj);
            } catch (JSONException ignored) {
            }
        }
        preferences.edit().putString(KEY_TAGS, arr.toString()).apply();
    }

    public long nextTagId() {
        long max = 0L;
        for (Tag tag : getTags()) {
            if (tag.getId() > max) {
                max = tag.getId();
            }
        }
        return max + 1L;
    }

    public String exportJson() {
        JSONObject root = new JSONObject();
        try {
            root.put("schemaVersion", SCHEMA_VERSION);
            root.put("works", new JSONArray(preferences.getString(KEY_WORKS, "[]")));
            root.put("corpus", new JSONArray(preferences.getString(KEY_CORPUS, "[]")));
            root.put("tags", new JSONArray(preferences.getString(KEY_TAGS, "[]")));
            root.put("autoSave", isAutoSaveEnabled());
            root.put("darkMode", isDarkModeEnabled());
        } catch (JSONException ignored) {
        }
        return root.toString();
    }

    public int importJson(String json) {
        try {
            JSONObject root = new JSONObject(json);
            int schemaVersion = root.optInt("schemaVersion", 1);
            if (schemaVersion > SCHEMA_VERSION) {
                return IMPORT_VERSION_UNSUPPORTED;
            }
            JSONArray works = root.optJSONArray("works");
            JSONArray corpus = root.optJSONArray("corpus");
            JSONArray tags = root.optJSONArray("tags");
            SharedPreferences.Editor editor = preferences.edit();
            editor.putString(KEY_WORKS, works == null ? "[]" : works.toString());
            editor.putString(KEY_CORPUS, corpus == null ? "[]" : corpus.toString());
            editor.putString(KEY_TAGS, tags == null ? "[]" : tags.toString());
            editor.putBoolean(KEY_AUTO_SAVE, root.optBoolean("autoSave", true));
            editor.putBoolean(KEY_DARK_MODE, root.optBoolean("darkMode", false));
            editor.putBoolean(KEY_INIT, true);
            editor.apply();
            return IMPORT_OK;
        } catch (JSONException e) {
            return IMPORT_INVALID_JSON;
        }
    }

    private void ensureInitialized() {
        if (preferences.getBoolean(KEY_INIT, false)) {
            return;
        }
        long now = System.currentTimeMillis();
        List<LyricWork> works = new ArrayList<>();
        works.add(new LyricWork(
                now,
                1L,
                "水调歌头-中秋",
                null,
                "明月几时有，把酒问青天。不知天上宫阙，今夕是何年。",
                "editing",
                now,
                now
        ));
        saveWorks(works);

        List<Long> tagIds = new ArrayList<>();
        tagIds.add(3L);
        tagIds.add(2L);
        List<CorpusItem> corpus = new ArrayList<>();
        corpus.add(new CorpusItem(
                now + 1,
                "小楼一夜听春雨，深巷明朝卖杏花。",
                "可用于雨夜和离愁主题",
                tagIds,
                new ArrayList<>(),
                now,
                now
        ));
        saveCorpusItems(corpus);

        List<Tag> tags = new ArrayList<>();
        tags.add(new Tag(1L, "爱情", "#ff6b81"));
        tags.add(new Tag(2L, "自然", "#2ecc71"));
        tags.add(new Tag(3L, "夜景", "#3498db"));
        saveTags(tags);

        preferences.edit()
                .putBoolean(KEY_AUTO_SAVE, true)
                .putBoolean(KEY_DARK_MODE, false)
                .putBoolean(KEY_INIT, true)
                .apply();
    }

    private List<Long> jsonToLongList(JSONArray array) throws JSONException {
        List<Long> values = new ArrayList<>();
        if (array == null) {
            return values;
        }
        for (int i = 0; i < array.length(); i++) {
            values.add(array.getLong(i));
        }
        return values;
    }

    private JSONArray longListToJson(List<Long> values) {
        JSONArray arr = new JSONArray();
        if (values == null) {
            return arr;
        }
        for (Long value : values) {
            arr.put(value);
        }
        return arr;
    }
}
