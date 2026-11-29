package com.connect.hashtag.service;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public final class Hashtags {

    private static final String TAG = "[\\p{L}\\p{N}_][\\p{L}\\p{M}\\p{N}_]*";
    private static final Pattern TAG_IN_POST = Pattern.compile("(?<![\\p{L}\\p{M}\\p{N}_#])#(" + TAG + ")");
    private static final Pattern TAG_IN_PATH = Pattern.compile(TAG);

    private Hashtags() {
    }

    public static Set<String> extract(String content) {
        Set<String> tags = new LinkedHashSet<>();
        var matches = TAG_IN_POST.matcher(content);
        while (matches.find()) {
            tags.add(matches.group(1).toLowerCase(Locale.ROOT));
        }
        return tags;
    }

    public static boolean isValid(String tag) {
        return tag.length() <= 560 && TAG_IN_PATH.matcher(tag).matches();
    }
}
