package dev.wildcatter.tailings.mc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** The build compiles the line folder it was asked for (-Pmc, or 26.3 by default; settings.gradle). */
class McLineTest {
	@Test
	void theLineFolderMatchesTheBuild() {
		assertEquals(System.getProperty("tailings.mcLine"), McLine.LINE);
	}
}
