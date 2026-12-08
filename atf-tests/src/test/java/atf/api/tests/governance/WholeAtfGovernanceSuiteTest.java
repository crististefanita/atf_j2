package atf.api.tests.governance;
import atf.api.tests.governance.changes.TestChangeGovernanceTest;
import atf.api.tests.governance.changes.TestChangePolicyTest;
import atf.api.tests.governance.changes.GitTestChangesTest;
import atf.api.tests.governance.console.ConsoleDefaultsGovernanceTest;

import atf.testkit.AtfIntegrationTest;
import atf.j2.governance.J2SqlModuleGovernanceTest;
import atf.api.tests.governance.distribution.GovernanceDeploymentTest;
import atf.api.tests.governance.distribution.ReportingGovernanceSurfaceTest;
import atf.api.tests.governance.distribution.ReportingHarnessOwnershipTest;
import atf.api.tests.governance.documentation.DocumentationDiagramGovernanceTest;
import atf.api.tests.governance.documentation.DocumentationProseGovernanceTest;
import atf.api.tests.governance.documentation.structure.DocumentationReadmeStructureGovernanceTest;
import atf.api.tests.governance.documentation.DocumentationStyleGovernanceTest;
import atf.api.tests.governance.documentation.DocumentationTargetGovernanceTest;
import atf.api.tests.governance.documentation.links.DocumentationLinkGovernanceTest;
import atf.api.tests.governance.documentation.DocumentationAnchorGovernanceTest;
import atf.api.tests.governance.documentation.factual.DocumentedBuildContractTest;
import atf.api.tests.governance.documentation.DynamicPathDocumentationArchitectureTest;
import atf.api.tests.governance.consumers.ConsumerModuleArchitectureGovernanceTest;
import atf.api.tests.governance.layers.AtfTestLayerArchitectureTest;
import atf.api.tests.governance.layers.ConsumerSuiteCoverageGovernanceTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/** Explicit entry point for the governance checks that inspect the complete reactor. */
@AtfIntegrationTest
@Suite
@SelectClasses({
        atf.j2.governance.J2DeploymentGovernanceTest.class,
        atf.j2.governance.J2OwnershipGovernanceTest.class,
        atf.j2.governance.J2ConsumerSelectionGovernanceTest.class,
        atf.j2.governance.J2DocumentationGovernanceTest.class,
        J2SqlModuleGovernanceTest.class,
        atf.api.tests.governance.documentation.structure.J2TestingStrategyGovernanceTest.class,
        atf.api.tests.governance.documentation.structure.J2DiagramContractTest.class,
        atf.libraries.governance.GovernanceLibraryAdoptionTest.class,
        atf.api.tests.governance.documentation.language.DocumentationLanguageGovernanceTest.class,
        atf.api.tests.governance.distribution.core.CoreGovernanceSurfaceTest.class,
        GovernanceDeploymentTest.class,
        ReportingGovernanceSurfaceTest.class,
        ReportingHarnessOwnershipTest.class,
        TestChangeGovernanceTest.class,
        TestChangePolicyTest.class,
        GitTestChangesTest.class,
        ConsoleDefaultsGovernanceTest.class,
        ArchitectureModuleBoundaryTest.class,
        ArchitectureOwnershipBoundaryTest.class,
        AtfPackageCohesionGovernanceTest.class,
        AtfSourceReadabilityGovernanceTest.class,
        ConstantsOwnershipGovernanceTest.class,
        DynamicPathDocumentationArchitectureTest.class,
        DocumentationDiagramGovernanceTest.class,
        DocumentationProseGovernanceTest.class,
        DocumentationReadmeStructureGovernanceTest.class,
        DocumentationStyleGovernanceTest.class,
        DocumentationTargetGovernanceTest.class,
        DocumentationLinkGovernanceTest.class,
        DocumentationAnchorGovernanceTest.class,
        DocumentedBuildContractTest.class,
        ConsumerModuleArchitectureGovernanceTest.class,
        AtfTestLayerArchitectureTest.class,
        ConsumerSuiteCoverageGovernanceTest.class
})
public class WholeAtfGovernanceSuiteTest {
}
