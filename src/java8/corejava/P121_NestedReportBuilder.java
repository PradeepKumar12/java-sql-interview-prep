package java8.corejava;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/*
 * Problem: Build detached immutable reports using nested builder types.
 * Approach: The outer builder owns state and a non-static SectionBuilder retains it.
 * Time: O(s + l) to snapshot s sections and l total lines.
 * Space: O(s + l) in the completed report snapshot.
 */
public class P121_NestedReportBuilder {
    public static final class Report {
        private final String name;
        private final List<Section> sections;

        private Report(String name, List<Section> sections) {
            this.name = name;
            this.sections = Collections.unmodifiableList(new ArrayList<Section>(sections));
        }

        public String getName() {
            return name;
        }

        public List<Section> getSections() {
            return sections;
        }
    }

    public static final class Section {
        private final String name;
        private final List<String> lines;

        private Section(String name, List<String> lines) {
            this.name = name;
            this.lines = Collections.unmodifiableList(new ArrayList<String>(lines));
        }

        public String getName() {
            return name;
        }

        public List<String> getLines() {
            return lines;
        }
    }

    private final String reportName;
    private final List<Section> completedSections =
            new ArrayList<Section>();
    private final Set<String> sectionNames = new HashSet<String>();
    private SectionBuilder openSection;
    private boolean sealed;

    public P121_NestedReportBuilder(String reportName) {
        this.reportName = requireText(reportName, "Report name");
    }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " must not be blank");
        }
        return value.trim();
    }

    public SectionBuilder section(String sectionName) {
        if (sealed) {
            throw new IllegalStateException("Report builder is sealed");
        }
        if (openSection != null) {
            throw new IllegalStateException("Close the open section before adding another");
        }
        String normalizedName = requireText(sectionName, "Section name");
        if (sectionNames.contains(normalizedName)) {
            throw new IllegalArgumentException("Duplicate section name: " + normalizedName);
        }
        openSection = new SectionBuilder(normalizedName);
        return openSection;
    }

    public Report build() {
        if (sealed) {
            throw new IllegalStateException("Report builder is already sealed");
        }
        if (openSection != null) {
            throw new IllegalStateException("An open section must be closed before build");
        }
        sealed = true;
        List<Section> snapshot = new ArrayList<Section>(completedSections.size());
        for (Section section : completedSections) {
            snapshot.add(new Section(section.name,
                    new ArrayList<String>(section.lines)));
        }
        return new Report(reportName, snapshot);
    }

    public final class SectionBuilder {
        private final String name;
        private final List<String> lines = new ArrayList<String>();
        private boolean closed;

        private SectionBuilder(String name) {
            this.name = name;
        }

        public SectionBuilder addLine(String line) {
            if (sealed) {
                throw new IllegalStateException("Owning report builder is sealed");
            }
            if (closed) {
                throw new IllegalStateException("Section builder is closed");
            }
            if (openSection != this) {
                throw new IllegalStateException("Section is no longer open");
            }
            lines.add(requireText(line, "Line"));
            return this;
        }

        public P121_NestedReportBuilder close() {
            if (sealed) {
                throw new IllegalStateException("Owning report builder is sealed");
            }
            if (closed) {
                throw new IllegalStateException("Section builder is already closed");
            }
            if (openSection != this) {
                throw new IllegalStateException("Section is no longer open");
            }
            closed = true;
            sectionNames.add(name);
            completedSections.add(new Section(name,
                    new ArrayList<String>(lines)));
            openSection = null;
            return P121_NestedReportBuilder.this;
        }
    }

    public static void main(String[] args) {
        P121_NestedReportBuilder builder =
                new P121_NestedReportBuilder("Weekly Operations");
        builder.section("Payments").addLine("Processed: 120").close();
        P121_NestedReportBuilder emptySection =
                new P121_NestedReportBuilder("Empty Report");
        emptySection.section("Notes").close();
        Report emptySectionReport = emptySection.build();
        Report report = builder.build();

        if (!"Weekly Operations".equals(report.getName())
                || report.getSections().size() != 1
                || !"Payments".equals(report.getSections().get(0).getName())
                || !"Processed: 120".equals(report.getSections().get(0).getLines().get(0))) {
            throw new AssertionError("Report snapshot did not preserve the built values");
        }
        if (emptySectionReport.getSections().get(0).getLines().size() != 0) {
            throw new AssertionError("An empty section must be allowed");
        }
        try {
            report.getSections().clear();
            throw new AssertionError("Report sections must be read-only");
        } catch (UnsupportedOperationException expected) {
            // Completed report is detached and immutable from caller mutation.
        }

        P121_NestedReportBuilder lifecycle =
                new P121_NestedReportBuilder("Lifecycle");
        SectionBuilder first = lifecycle.section("One");
        first.addLine("line");
        try {
            lifecycle.section("Two");
            throw new AssertionError("Second open section must be rejected");
        } catch (IllegalStateException expected) {
            // One section may be open at a time.
        }
        first.close();
        try {
            lifecycle.section("One");
            throw new AssertionError("Duplicate section name must be rejected");
        } catch (IllegalArgumentException expected) {
            // Section names remain unique across the builder lifecycle.
        }
        try {
            first.addLine("after close");
            throw new AssertionError("Closed section must reject mutations");
        } catch (IllegalStateException expected) {
            // Closed sections cannot mutate the owning completed section.
        }
        lifecycle.build();
        try {
            lifecycle.build();
            throw new AssertionError("Builder must reject reuse after sealing");
        } catch (IllegalStateException expected) {
            // build() seals the outer builder.
        }
        P121_NestedReportBuilder open = new P121_NestedReportBuilder("Open");
        open.section("X");
        try {
            open.build();
            throw new AssertionError("Building with an open section must be rejected");
        } catch (IllegalStateException expected) {
            // All sections must be closed before the report is built.
        }
        expectInvalidText(new Runnable() {
            public void run() { new P121_NestedReportBuilder(" "); }
        });
        expectInvalidText(new Runnable() {
            public void run() { new P121_NestedReportBuilder("X").section(null); }
        });
        expectInvalidText(new Runnable() {
            public void run() {
                new P121_NestedReportBuilder("X").section("S").addLine(" ");
            }
        });

        System.out.println("Report=" + report.getName()
                + ", section=" + report.getSections().get(0).getName()
                + ", line=" + report.getSections().get(0).getLines().get(0));
        System.out.println("Nested builders, lifecycle, duplicate/open checks, detached snapshots, and empty values passed");
    }

    private static void expectInvalidText(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected invalid report text");
        } catch (IllegalArgumentException expected) {
            // Name and line validation rejected blank input.
        }
    }
}
