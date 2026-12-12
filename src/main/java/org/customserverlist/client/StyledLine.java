package org.customserverlist.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Keep indices aligned with EditBox UTF-16 offsets, without exposing control codes to the cursor.
final class StyledLine {
    private String text;
    private final List<String> styles = new ArrayList<>();
    private String pending;

    StyledLine(String source) {
        StringBuilder plain = new StringBuilder();
        String style = "";
        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            if (c == '§' && i + 1 < source.length()) {
                char code = Character.toLowerCase(source.charAt(i + 1));
                if ("0123456789abcdefklmnor".indexOf(code) >= 0) {
                    style = "0123456789abcdef".indexOf(code) >= 0 ? String.valueOf(code) : change(style, code, true);
                    i++;
                    continue;
                }
            }
            plain.append(c);
            styles.add(style);
        }
        text = plain.toString();
    }

    String text() { return text; }

    private static String change(String style, char code, boolean add) {
        if (code == 'r') return "";
        if ("klmno".indexOf(code) < 0) return code + style.replaceFirst("^[0-9a-f]", "");
        String rest = style.replace(String.valueOf(code), "");
        return add ? rest + code : rest;
    }

    String at(int cursor) {
        if (pending != null) return pending;
        return styles.isEmpty() ? "" : styles.get(Math.max(0, cursor - 1));
    }

    void apply(int start, int end, char code) {
        if (start == end) {
            String style = at(start);
            pending = change(style, code, style.indexOf(code) < 0);
            return;
        }
        pending = null;
        List<String> range = styles.subList(start, end);
        boolean add = range.stream().anyMatch(style -> style.indexOf(code) < 0);
        range.replaceAll(style -> change(style, code, add));
    }

    void update(String value, int cursor, int oldStart, int oldEnd) {
        if (value.equals(text)) {
            pending = null;
            return;
        }
        // The unchanged suffix starts at the new caret, even for forward deletion.
        int start = Math.min(cursor, oldStart);
        int end = text.length() - (value.length() - cursor);
        String style = pending != null || oldStart == oldEnd ? at(start) : styles.get(oldStart);
        styles.subList(start, end).clear();
        styles.addAll(start, Collections.nCopies(cursor - start, style));
        text = value;
        pending = null;
    }

    String encoded() { return encoded(0, text.length()); }

    String encoded(int start, int end) {
        StringBuilder result = new StringBuilder();
        String previous = "";
        for (int i = start; i < end; i++) {
            String style = styles.get(i);
            if (!style.equals(previous)) {
                if (style.isEmpty() || "klmno".indexOf(style.charAt(0)) >= 0) result.append("§r");
                for (int j = 0; j < style.length(); j++) result.append('§').append(style.charAt(j));
                previous = style;
            }
            result.append(text.charAt(i));
        }
        return result.toString();
    }
}
