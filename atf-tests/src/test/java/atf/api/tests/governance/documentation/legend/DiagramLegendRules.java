package atf.api.tests.governance.documentation.legend;

import atf.api.tests.governance.documentation.DocumentationGovernanceSupport;
import java.nio.file.Path;
import java.util.List;

/** Native compatibility adapter for the shared composite-legend contract. */
public final class DiagramLegendRules {
    public static List<DocumentationGovernanceSupport.Violation> validate(List<String> lines, Path root, Path file) {
        return DocumentationGovernanceSupport.localViolations(
                atf.governance.documentation.diagram.DocumentationCompositeLegendRules.validate(lines, root, file));
    }

    public static boolean isLegendSummary(List<String> lines, int start, int end) {
        return atf.governance.documentation.diagram.DocumentationCompositeLegendRules.isLegendSummary(lines, start, end);
    }

    private DiagramLegendRules() { }
}
