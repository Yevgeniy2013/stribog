package org.stribog.tokenizer.pretokenizer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DefaultPreTokenizer implements PreTokenizer {

    private static final Pattern PATTERN = Pattern.compile(
            "\\s+|[\\p{L}\\p{M}]+|[\\p{N}]+|[^\\s\\p{L}\\p{M}\\p{N}]+"
    );

    @Override
    public List<String> split(String text) {
        List<String> result = new ArrayList<>();

        Matcher matcher = PATTERN.matcher(text);

        while (matcher.find()) {
            result.add(matcher.group());
        }

        return result;
    }
}