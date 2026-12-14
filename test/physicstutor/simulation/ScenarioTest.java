/**
 * Lead Author(s):
 * 
 * @author calvinfronda; student ID
 * @author Full name; student ID
 *         <<Add additional lead authors here>>
 *		
 *         Other Contributors:
 *         Full name; student ID or contact information if not in class
 *         <<Add additional contributors (mentors, tutors, friends) here, with
 *         contact information>>
 *
 *         References:
 *         Morelli, R., & Walde, R. (2016).
 *         Java, Java, Java: Object-Oriented Problem Solving
 *         https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
 *
 *         <<Add more references here>>
 *		
 *         Version: 2026-12-12
 */
package physicstutor.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Purpose: ScenarioTest is
 *
 */
public class ScenarioTest
{
	private static void set(SimulationScenario s, String symbol, double value)
	{
		for (Variable v : s.getVariables())
		{
			if (v.getSymbol().equals(symbol))
			{
				v.setValue(value);
			}
		}
		s.reset();
	}
	
	private static double get(SimulationScenario s, String symbol)
	{
		for (Variable v : s.getVariables())
		{
			if (v.getSymbol().equals(symbol))
			{
				return v.getValue();
			}
		}
		throw new AssertionError("no " + symbol);
	}
	
	@Test
	void copyHasTheSameValuesAndKind()
	{
		InclinedPlane ramp = new InclinedPlane();
		set(ramp, "θ", 45.0);
		set(ramp, "m", 12.0);
		
		SimulationScenario c = ramp.copy();
		
		assertTrue(c instanceof InclinedPlane, "same kind of scenario");
		assertEquals(45.0, get(c, "θ"), 1e-9);
		assertEquals(12.0, get(c, "m"), 1e-9);
		// Unknowns are recalculated for the copied values: N = 12 × 9.81 × cos
		// 45° = 83.24 N
		assertEquals(83.24, get(c, "N"), 0.01);
	}
	
	@Test
	void changingTheCopyLeavesTheOriginalAlone()
	{
		ProjectileMotion original = new ProjectileMotion();
		SimulationScenario c = original.copy();
		
		set(c, "v₀", 28.0);
		c.update(0.5);
		
		assertEquals(15.0, get(original, "v₀"), 1e-9);
		assertEquals(0.0, original.getObject().getPosition().getX(), 1e-9); // didn't
																			// move
	}
	
	@Test
	void everyScenarioCanCopyItself()
	{
		for (SimulationScenario s : new SimulationScenario[] {
				new InclinedPlane(), new ProjectileMotion(),
				new CircularMotion() })
		{
			SimulationScenario c = s.copy();
			assertEquals(s.getClass(), c.getClass());
			assertEquals(s.getVariables().size(), c.getVariables().size());
			assertTrue(c.getObject() != s.getObject(),
					"separate moving object");
		}
	}
}
