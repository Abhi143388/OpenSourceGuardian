
package OpenSourceGuardian.src.main;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TestFileAnalyzerTest {

    @Test
    void shouldDetectTestDirectory() {

        assertTrue(
                TestFileAnalyzer.isInsideTestDirectory(
                        "src/test/java/Example.java"
                )
        );
    }

    @Test
    void shouldDetectTestsDirectory() {

        assertTrue(
                TestFileAnalyzer.isInsideTestDirectory(
                        "project/tests/Example.java"
                )
        );
    }

    @Test
    void shouldNotDetectNormalSourceDirectoryAsTestDirectory() {

        assertFalse(
                TestFileAnalyzer.isInsideTestDirectory(
                        "src/main/java/TestFileAnalyzer.java"
                )
        );
    }

    @Test
    void shouldDetectTestClassName() {

        assertTrue(
                TestFileAnalyzer.hasTestClassName(
                        "src/main/java/RepositoryTest.java"
                )
        );
    }

    @Test
    void shouldDetectTestCaseClassName() {

        assertTrue(
                TestFileAnalyzer.hasTestClassName(
                        "src/main/java/RepositoryTestCase.java"
                )
        );
    }

    @Test
    void shouldNotDetectNormalClassName() {

        assertFalse(
                TestFileAnalyzer.hasTestClassName(
                        "src/main/java/RepositoryAnalyzer.java"
                )
        );
    }

    @Test
    void shouldFindTestDirectoryRoot() {

        assertEquals(
                "src/test",
                TestFileAnalyzer.findTestDirectoryRoot(
                        "src/test/java/Example.java"
                )
        );
    }

    @Test
    void shouldFindNestedTestDirectoryRoot() {

        assertEquals(
                "project/tests",
                TestFileAnalyzer.findTestDirectoryRoot(
                        "project/tests/java/Example.java"
                )
        );
    }

    @Test
    void shouldReturnNullWhenTestDirectoryIsMissing() {

        assertNull(
                TestFileAnalyzer.findTestDirectoryRoot(
                        "src/main/java/Example.java"
                )
        );
    }
}
