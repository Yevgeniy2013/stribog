
package org.stribog.data.cleaner;

public interface TextCleaner {
    String clean(String text);
    boolean isValid(String text);
}