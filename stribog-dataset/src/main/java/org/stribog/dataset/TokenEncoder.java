
package org.stribog.dataset;

@FunctionalInterface
public interface TokenEncoder {

    int[] encode(String text);
}
