package locatorAgent;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* POMGenerator Class
 * Purpose:
 * Automatically builds a Page Object Model (POM) .java file from locator
 * data - either straight from a List<LocatorInfo> (when run right after
 * LocatorGenerator) or from a previously saved locator-ranking.xlsx report.
 *
 * This replaces the manual step of copy/pasting the Excel rows into an
 * AI prompt: this class applies the same rules in code.
 *
 * Rules applied (same as the manual POM prompt):
 * - Elements with Score < 40 are skipped (too brittle) and listed in a
 *   comment at the bottom instead.
 * - Field names are inferred from ID > Name > Text > (aria-label /
 *   placeholder / class parsed out of the XPath) > a numbered fallback.
 * - Field suffix depends on tag: input/textarea -> Field, select ->
 *   Dropdown, button -> Button, a -> Link, anything else -> Element.
 * - One action method per element (enterX / clickX / selectX).
 *
 * Output:
 * A single .java file containing one Page Object class.
 */
public class POMGenerator {

    private static final int MIN_SCORE = 40;
    // Kept deliberately short: words like "in"/"on"/"to" are common
    // prepositions in general text, but they're also part of legitimate
    // button/link labels ("Sign In", "Log Out", "Add to cart"), so
    // stripping them there would mangle the generated name.
    private static final Set<String> STOPWORDS = Set.of(
            "a", "an", "the", "your", "this", "that"
    );
    private static final Pattern WORD_SPLIT = Pattern.compile("[^a-zA-Z0-9]+");

    // ---------------------------------------------------------------
    // Public entry points
    // ---------------------------------------------------------------

    /** Called directly after LocatorGenerator.generate() - no Excel round-trip needed. */
    public static void generate(List<LocatorInfo> locators, String className, String outputPath) throws Exception {
        List<Row6> rows = new ArrayList<>();
        for (LocatorInfo info : locators) {
            rows.add(new Row6(
                    info.getTagName(),
                    info.getText(),
                    info.getId(),
                    info.getName(),
                    info.getBestLocator(),
                    info.getScore()
            ));
        }
        generateFromRows(rows, className, outputPath);
    }

    /** Called with a previously saved locator-ranking.xlsx report. */
    public static void generateFromExcel(String excelPath, String className, String outputPath) throws Exception {
        List<Row6> rows = readExcel(excelPath);
        generateFromRows(rows, className, outputPath);
    }

    public static void main(String[] args) throws Exception {
        String excelPath;
        String className;
        String outputPath;

        if (args.length >= 3) {
            excelPath = args[0];
            className = args[1];
            outputPath = args[2];
        } else {
            try (Scanner sc = new Scanner(System.in)) {
                System.out.println("Path to locator-ranking.xlsx:");
                excelPath = sc.nextLine().trim();

                System.out.println("Class name for the page (e.g. LoginPage):");
                className = sc.nextLine().trim();

                System.out.println("Output .java file path (blank = src/main/java/pages/<ClassName>.java):");
                String out = sc.nextLine().trim();
                if (out.isEmpty()) {
                    java.io.File pagesDir = new java.io.File("src/main/java/pages");
                    if (!pagesDir.exists()) pagesDir.mkdirs();
                    outputPath = new java.io.File(pagesDir, className + ".java").getPath();
                } else {
                    outputPath = out;
                }
            }
        }

        generateFromExcel(excelPath, className, outputPath);
        System.out.println("POM generated: " + outputPath);
    }

    // ---------------------------------------------------------------
    // Core generation logic
    // ---------------------------------------------------------------

    private static void generateFromRows(List<Row6> rows, String className, String outputPath) throws Exception {

        className = sanitizeClassName(className);

        StringBuilder fields = new StringBuilder();
        StringBuilder methods = new StringBuilder();
        StringBuilder skipped = new StringBuilder();

        Set<String> usedNames = new LinkedHashSet<>();
        int fallbackCounter = 1;

        for (Row6 row : rows) {

            if (row.score < MIN_SCORE) {
                skipped.append("    // Skipped (score ").append(row.score)
                        .append(", too brittle): ").append(row.xpath).append("\n");
                continue;
            }

            String label = deriveLabel(row);
            if (label.isEmpty()) {
                label = "element" + fallbackCounter++;
            }

            String suffix = suffixForTag(row.tag);
            String fieldName = toFieldName(label, suffix);
            fieldName = dedupe(fieldName, usedNames);

            String describedAs = describeElement(row, label);

            fields.append("    // ").append(describedAs).append("\n");
            fields.append("    @FindBy(xpath = \"").append(escapeForJavaString(row.xpath)).append("\")\n");
            fields.append("    WebElement ").append(fieldName).append(";\n\n");

            methods.append(buildActionMethod(row.tag, fieldName, describedAs));
        }

        String content = buildClassFile(className, fields.toString(), methods.toString(), skipped.toString());

        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write(content);
        }
    }

    private static String buildClassFile(String className, String fields, String methods, String skipped) {
        StringBuilder sb = new StringBuilder();

        sb.append("package pages;\n\n");
        sb.append("import org.openqa.selenium.WebDriver;\n");
        sb.append("import org.openqa.selenium.WebElement;\n");
        sb.append("import org.openqa.selenium.support.FindBy;\n");
        sb.append("import org.openqa.selenium.support.PageFactory;\n");
        sb.append("import org.openqa.selenium.support.ui.Select;\n\n");

        sb.append("public class ").append(className).append(" {\n\n");
        sb.append(fields);
        sb.append("    public ").append(className).append("(WebDriver driver) {\n");
        sb.append("        PageFactory.initElements(driver, this);\n");
        sb.append("    }\n\n");
        sb.append(methods);

        if (!skipped.isEmpty()) {
            sb.append("    // Elements skipped by POMGenerator (low-confidence locators):\n");
            sb.append(skipped);
        }

        sb.append("}\n");
        return sb.toString();
    }

    private static String buildActionMethod(String tag, String fieldName, String describedAs) {
        String cap = capitalize(fieldName);
        StringBuilder m = new StringBuilder();

        if ("input".equalsIgnoreCase(tag) || "textarea".equalsIgnoreCase(tag)) {
            m.append("    /** Types the given value into ").append(describedAs).append(". */\n");
            m.append("    public void enter").append(cap).append("(String value) {\n");
            m.append("        ").append(fieldName).append(".sendKeys(value);\n");
            m.append("    }\n\n");
        } else if ("select".equalsIgnoreCase(tag)) {
            m.append("    /** Selects the given visible option from ").append(describedAs).append(". */\n");
            m.append("    public void select").append(cap).append("(String visibleText) {\n");
            m.append("        new Select(").append(fieldName).append(").selectByVisibleText(visibleText);\n");
            m.append("    }\n\n");
        } else {
            m.append("    /** Clicks ").append(describedAs).append(". */\n");
            m.append("    public void click").append(cap).append("() {\n");
            m.append("        ").append(fieldName).append(".click();\n");
            m.append("    }\n\n");
        }
        return m.toString();
    }

    // ---------------------------------------------------------------
    // Naming helpers
    // ---------------------------------------------------------------

    private static String deriveLabel(Row6 row) {
        if (row.id != null && !row.id.isBlank()) {
            return stripCommonPrefix(row.id);
        }
        if (row.name != null && !row.name.isBlank()) {
            return row.name;
        }
        if (row.text != null && !row.text.isBlank()) {
            return row.text;
        }
        // fall back to parsing the xpath itself for aria-label / placeholder / class / data-testid
        String fromXpath = extractFromXpath(row.xpath);
        if (fromXpath != null && !fromXpath.isBlank()) {
            return fromXpath;
        }
        return "";
    }

    private static String extractFromXpath(String xpath) {
        if (xpath == null) return null;

        Pattern[] patterns = new Pattern[] {
                Pattern.compile("@data-testid='([^']*)'"),
                Pattern.compile("@aria-label='([^']*)'"),
                Pattern.compile("@placeholder='([^']*)'"),
                Pattern.compile("contains\\(@class,\\s*'([^']*)'\\)")
        };
        for (Pattern p : patterns) {
            Matcher m = p.matcher(xpath);
            if (m.find()) {
                return m.group(1);
            }
        }
        return null;
    }

    private static String stripCommonPrefix(String id) {
        return id.replaceFirst("(?i)^(field|input|txt|btn|id|lbl)[-_]", "");
    }

    private static String suffixForTag(String tag) {
        if (tag == null) return "Element";
        switch (tag.toLowerCase(Locale.ROOT)) {
            case "input":
            case "textarea":
                return "Field";
            case "select":
                return "Dropdown";
            case "button":
                return "Button";
            case "a":
                return "Link";
            default:
                return "Element";
        }
    }

    /** Turns a raw label like "Create an account" into "createAccountLink". */
    private static String toFieldName(String label, String suffix) {
        String[] rawWords = WORD_SPLIT.split(label.trim());

        List<String> significant = new ArrayList<>();
        for (String w : rawWords) {
            if (w.isEmpty()) continue;
            if (w.chars().allMatch(Character::isDigit)) continue; // drop pure numbers
            if (STOPWORDS.contains(w.toLowerCase(Locale.ROOT))) continue;
            significant.add(w);
            if (significant.size() == 2) break; // cap at 2 significant words - keeps names short
        }

        if (significant.isEmpty()) {
            significant.add("element");
        }

        StringBuilder name = new StringBuilder();
        for (int i = 0; i < significant.size(); i++) {
            String w = significant.get(i).toLowerCase(Locale.ROOT);
            name.append(i == 0 ? w : capitalize(w));
        }
        name.append(suffix);
        return name.toString();
    }

    private static String dedupe(String name, Set<String> used) {
        String candidate = name;
        int i = 2;
        while (used.contains(candidate)) {
            candidate = name + i;
            i++;
        }
        used.add(candidate);
        return candidate;
    }

    private static String describeElement(Row6 row, String label) {
        return "\"" + label + "\" " + (row.tag == null ? "element" : row.tag.toLowerCase(Locale.ROOT));
    }

    private static String capitalize(String s) {
        if (s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static String escapeForJavaString(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String sanitizeClassName(String raw) {
        if (raw == null || raw.isBlank()) return "GeneratedPage";
        String cleaned = raw.replaceAll("[^a-zA-Z0-9 ]", " ");
        String[] words = cleaned.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (w.isEmpty()) continue;
            sb.append(capitalize(w.toLowerCase(Locale.ROOT)));
        }
        String name = sb.toString();
        if (name.isEmpty()) name = "GeneratedPage";
        if (!Character.isLetter(name.charAt(0))) name = "Page" + name;
        if (!name.endsWith("Page")) name = name + "Page";
        return name;
    }

    // ---------------------------------------------------------------
    // Excel reading
    // ---------------------------------------------------------------

    private static List<Row6> readExcel(String path) throws Exception {
        List<Row6> rows = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(new File(path));
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            for (int r = 1; r <= sheet.getLastRowNum(); r++) { // skip header row 0
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String tag = getString(row.getCell(0));
                String text = getString(row.getCell(1));
                String id = getString(row.getCell(2));
                String name = getString(row.getCell(3));
                String xpath = getString(row.getCell(4));
                int score = (int) getNumeric(row.getCell(5));

                rows.add(new Row6(tag, text, id, name, xpath, score));
            }
        }
        return rows;
    }

    private static String getString(Cell cell) {
        if (cell == null) return "";
        cell.setCellType(org.apache.poi.ss.usermodel.CellType.STRING);
        return cell.getStringCellValue();
    }

    private static double getNumeric(Cell cell) {
        if (cell == null) return 0;
        try {
            return cell.getNumericCellValue();
        } catch (Exception e) {
            return 0;
        }
    }

    // Simple holder mirroring the six Excel/LocatorInfo columns
    private static class Row6 {
        final String tag, text, id, name, xpath;
        final int score;

        Row6(String tag, String text, String id, String name, String xpath, int score) {
            this.tag = tag;
            this.text = text;
            this.id = id;
            this.name = name;
            this.xpath = xpath;
            this.score = score;
        }
    }
}
