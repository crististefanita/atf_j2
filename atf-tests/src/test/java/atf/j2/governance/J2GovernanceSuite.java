package atf.j2.governance;
import atf.testkit.AtfIntegrationTest;
import org.junit.platform.suite.api.*;
@AtfIntegrationTest
@Suite
@SelectClasses({J2DeploymentGovernanceTest.class, J2OwnershipGovernanceTest.class,
        J2ConsumerSelectionGovernanceTest.class, J2DocumentationGovernanceTest.class,
        atf.api.tests.governance.documentation.structure.J2TestingStrategyGovernanceTest.class,
        atf.api.tests.governance.documentation.structure.J2DiagramContractTest.class, atf.libraries.governance.GovernanceLibraryAdoptionTest.class})
public class J2GovernanceSuite { }
