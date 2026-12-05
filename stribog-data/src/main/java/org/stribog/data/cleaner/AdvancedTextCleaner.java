package org.stribog.data.cleaner;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.parser.Parser;
import org.jsoup.select.NodeTraversor;
import org.jsoup.select.NodeVisitor;

import java.text.Normalizer;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Pipeline: encoding repair -> HTML parse / entity decode -> Unicode normalize
 * -> invisible-char removal -> optional URL/email removal -> whitespace cleanup.
 */
public class AdvancedTextCleaner implements TextCleaner {

    private static final Pattern LOOKS_LIKE_HTML =
            Pattern.compile("</?[A-Za-z][^<>]*>|<!--|<!DOCTYPE", Pattern.CASE_INSENSITIVE);
    private static final Pattern HAS_ENTITY = Pattern.compile("&(#\\d+|#[xX][0-9A-Fa-f]+|[A-Za-z][A-Za-z0-9]*);");

    /** Control chars except \t \n; zero-width, bidi marks, soft hyphen, BOM, U+FFFD. */
    private static final Pattern INVISIBLE = Pattern.compile(
            "[\\p{Cc}&&[^\\t\\n\\r]]|[\\u00AD\\u200B-\\u200F\\u202A-\\u202E\\u2060-\\u2064\\u2066-\\u206F\\uFEFF\\uFFFD]");
    private static final Pattern UNICODE_SPACES = Pattern.compile("[\\p{Zs}\\t\\u2028\\u2029]+");
    private static final Pattern URL = Pattern.compile("(?i)\\b(?:https?://|www\\.)[^\\s<>\"']+");
    private static final Pattern EMAIL = Pattern.compile("(?i)\\b[\\w.+-]+@[\\w-]+(?:\\.[\\w-]+)+\\b");
    private static final Pattern SPACES_AROUND_NEWLINE = Pattern.compile(" *\\n *");
    private static final Pattern MANY_NEWLINES = Pattern.compile("\\n{3,}");

    private static final Set<String> BLOCK_TAGS = Set.of(
            "p", "div", "br", "li", "ul", "ol", "tr", "table", "section", "article",
            "header", "footer", "blockquote", "pre", "h1", "h2", "h3", "h4", "h5", "h6",
            "hr", "dt", "dd", "figcaption", "nav", "aside", "form");

    private final AdvancedCleaningConfig config;

    public AdvancedTextCleaner(AdvancedCleaningConfig config) {
        this.config = config;
    }

    @Override
    public String clean(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String s = text;

        if (config.repairEncoding()) {
            s = MojibakeRepair.repair(s);
        }

        if (config.parseHtml() && LOOKS_LIKE_HTML.matcher(s).find()) {
            s = htmlToText(s); // jsoup already decodes entities
        } else if (config.decodeEntities() && HAS_ENTITY.matcher(s).find()) {
            s = Parser.unescapeEntities(s, false);
        }

        if (config.unicodeForm() != null) {
            s = Normalizer.normalize(s, config.unicodeForm());
        }
        if (config.removeInvisibleChars()) {
            s = INVISIBLE.matcher(s).replaceAll("");
        }
        if (config.removeUrls()) {
            s = URL.matcher(s).replaceAll(" ");
        }
        if (config.removeEmails()) {
            s = EMAIL.matcher(s).replaceAll(" ");
        }
        if (config.normalizeWhitespace()) {
            s = normalizeWhitespace(s);
        }
        return s.strip();
    }

    @Override
    public boolean isValid(String text) {
        if (text == null) {
            return false;
        }
        if (config.removeEmptyDocuments() && text.isBlank()) {
            return false;
        }
        int length = text.codePointCount(0, text.length());
        if (length < config.minimumCharacters() || length > config.maximumCharacters()) {
            return false;
        }
        if (config.minimumLetterRatio() > 0) {
            long letters = text.codePoints().filter(Character::isLetter).count();
            long nonSpace = text.codePoints().filter(cp -> !Character.isWhitespace(cp)).count();
            if (nonSpace == 0 || (double) letters / nonSpace < config.minimumLetterRatio()) {
                return false;
            }
        }
        return true;
    }

    private static String htmlToText(String html) {
        Document doc = Jsoup.parse(html);
        doc.select("script, style, noscript, template, head, svg, iframe, object, embed").remove();
        StringBuilder sb = new StringBuilder(html.length() / 2);
        NodeTraversor.traverse(new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                if (node instanceof TextNode) {
                    sb.append(((TextNode) node).getWholeText());
                } else if (node instanceof Element && BLOCK_TAGS.contains(((Element) node).normalName())) {
                    sb.append('\n');
                }
            }

            @Override
            public void tail(Node node, int depth) {
                if (node instanceof Element) {
                    String name = ((Element) node).normalName();
                    if (BLOCK_TAGS.contains(name)) {
                        // paragraph-level elements get a blank line, others a line break
                        sb.append(name.equals("p") || name.startsWith("h") && name.length() == 2 ? "\n\n" : "\n");
                    } else if (name.equals("td") || name.equals("th")) {
                        sb.append(' ');
                    }
                }
            }
        }, doc.body());
        return sb.toString();
    }

    private String normalizeWhitespace(String s) {
        s = s.replace("\r\n", "\n").replace('\r', '\n');
        s = UNICODE_SPACES.matcher(s).replaceAll(" ");
        if (config.preserveParagraphs()) {
            s = SPACES_AROUND_NEWLINE.matcher(s).replaceAll("\n");
            s = MANY_NEWLINES.matcher(s).replaceAll("\n\n");
        } else {
            s = s.replace('\n', ' ');
            s = UNICODE_SPACES.matcher(s).replaceAll(" ");
        }
        return s;
    }
}
