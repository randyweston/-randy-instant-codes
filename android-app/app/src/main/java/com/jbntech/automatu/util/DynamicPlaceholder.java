package com.jbntech.automatu.util;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes3.dex */
public class DynamicPlaceholder {
    public static boolean isValidExpression(String expression) {
        int i = 0;
        for (char c : expression.toCharArray()) {
            if (c == '[') {
                i++;
            } else if (c == ']') {
                i--;
            }
            if (i < 0) {
                return false;
            }
        }
        return i == 0;
    }

    public static boolean isValidExpressionTwo(String expression) {
        Matcher matcher = Pattern.compile("\\[([a-zA-Z_][a-zA-Z0-9_]*)]").matcher(expression);
        StringBuilder sb = new StringBuilder();
        int iEnd = 0;
        while (matcher.find()) {
            sb.append((CharSequence) expression, iEnd, matcher.end());
            iEnd = matcher.end();
        }
        String strReplaceAll = expression.replaceAll("\\[([a-zA-Z_][a-zA-Z0-9_]*)]", "");
        return !strReplaceAll.contains("[") && !strReplaceAll.contains("]");
    }

    public static HashMap<String, String> extractPlaceholders(String expression) {
        HashMap<String, String> map = new HashMap<>();
        Matcher matcher = Pattern.compile("\\[(.*?)]").matcher(expression);
        while (matcher.find()) {
            map.put(matcher.group(1), null);
        }
        return map;
    }

    public static String replacePlaceholders(String expression, HashMap<String, String> values) {
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (entry.getValue() == null) {
                throw new IllegalStateException("Value for placeholder [" + entry.getKey() + "] not set");
            }
            expression = expression.replace("[" + entry.getKey() + "]", entry.getValue());
        }
        return expression;
    }
}
