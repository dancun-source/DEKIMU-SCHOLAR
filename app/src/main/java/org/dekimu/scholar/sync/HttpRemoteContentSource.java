package org.dekimu.scholar.sync;

import org.dekimu.scholar.models.ScholarshipItem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimal HTTPS JSON client for the DEKIMU content contract.
 *
 * GET {baseUrl}/scholarships returns either a JSON array or an object with an
 * "items" array. Fields map to ScholarshipItem; id and title are required.
 * No endpoint is invented: an empty build property keeps this source disabled.
 */
public final class HttpRemoteContentSource implements RemoteContentSource {

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 15_000;
    private static final int MAX_RESPONSE_CHARS = 2_000_000;

    private final String baseUrl;

    public HttpRemoteContentSource(String baseUrl) {
        this.baseUrl = baseUrl == null ? "" : baseUrl.trim().replaceAll("/+$", "");
    }

    @Override
    public boolean isConfigured() {
        // Production content must come over TLS. An empty or non-HTTPS value
        // leaves the app on its local snapshot instead of attempting cleartext.
        return baseUrl.length() > "https://".length()
                && baseUrl.regionMatches(true, 0, "https://", 0, "https://".length());
    }

    @Override
    public List<ScholarshipItem> fetchScholarships() throws IOException {
        if (!isConfigured()) {
            throw new IOException("DEKIMU API base URL is not configured");
        }

        HttpURLConnection connection = null;
        try {
            URL url = new URL(baseUrl + "/scholarships");
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setUseCaches(false);
            connection.setRequestProperty("Accept", "application/json");

            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                throw new IOException("Remote content returned HTTP " + status);
            }

            String body;
            try (InputStream input = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(input, StandardCharsets.UTF_8))) {
                StringBuilder builder = new StringBuilder();
                char[] buffer = new char[4096];
                int read;
                while ((read = reader.read(buffer)) != -1) {
                    builder.append(buffer, 0, read);
                    if (builder.length() > MAX_RESPONSE_CHARS) {
                        throw new IOException("Remote content response is too large");
                    }
                }
                body = builder.toString();
            }

            return parse(body);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private List<ScholarshipItem> parse(String body) throws IOException {
        try {
            JSONArray array = toArray(body);
            List<ScholarshipItem> items = new ArrayList<>();
            for (int index = 0; index < array.length(); index++) {
                JSONObject object = array.optJSONObject(index);
                if (object == null) {
                    continue;
                }
                String id = object.optString("id", "").trim();
                String title = object.optString("title", "").trim();
                if (id.isEmpty() || title.isEmpty()) {
                    continue;
                }
                ScholarshipItem item = new ScholarshipItem(
                        id,
                        title,
                        object.optString("institution", ""),
                        object.optString("degreeLevel", ""),
                        object.optString("deadline", ""),
                        object.optString("applyUrl", ""),
                        object.optString("description", ""),
                        object.optString("location", ""),
                        object.optBoolean("mastercardFoundation", false),
                        object.optString("category", ""),
                        object.optString("eligibility", ""),
                        object.optString("field", ""),
                        object.optString("funding", ""),
                        object.optString("opportunityType", "Scholarship"),
                        object.optString("tags", ""),
                        object.optString("addedAt", ""),
                        false,
                        object.optBoolean("featured", false),
                        object.optBoolean("published", true),
                        object.optBoolean("archived", false),
                        object.optBoolean("closedOverride", false)
                );
                items.add(item);
            }
            return items;
        } catch (JSONException exception) {
            throw new IOException("Remote content JSON is invalid", exception);
        }
    }

    private JSONArray toArray(String body) throws JSONException {
        String trimmed = body == null ? "" : body.trim();
        if (trimmed.startsWith("[")) {
            return new JSONArray(trimmed);
        }
        JSONObject wrapper = new JSONObject(trimmed);
        JSONArray items = wrapper.optJSONArray("items");
        if (items == null) {
            throw new JSONException("Missing items array");
        }
        return items;
    }
}
