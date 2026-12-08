package org.stribog.tokenizer.pretokenizer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * GPT-2 style segmentation: a single leading space is attached to the word, number
 * or punctuation run that follows it (" на", " 2024", " ..."), so ordinary spaces
 * cost no tokens of their own. Remaining whitespace (newlines, runs of spaces)
 * becomes its own segment. Every character of the input belongs to exactly one
 * segment, so concatenating the segments reproduces the text.
 */
public class SpacePrefixPreTokenizer implements PreTokenizer {

    private static final Pattern PATTERN = Pattern.compile(
            " ?[\\p{L}\\p{M}]+"
                    + "| ?\\p{N}+"
                    + "| ?[^\\s\\p{L}\\p{M}\\p{N}]+"
                    + "|\\s+(?!\\S)"
                    + "|\\s+"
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
