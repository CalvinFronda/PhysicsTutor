/**
* Lead Author(s):
* @author calvinfronda; student ID
* @author Full name; student ID
* <<Add additional lead authors here>>
*
* Other Contributors:
* Full name; student ID or contact information if not in class
* <<Add additional contributors (mentors, tutors, friends) here, with contact information>>
*
* References:
* Morelli, R., & Walde, R. (2016).
* Java, Java, Java: Object-Oriented Problem Solving
* https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
*
* <<Add more references here>>
*
* Version: 2026-12-12
*/
package physicstutor.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

/**
 * Purpose: The reponsibility of SimulatorTest is ...
 *
 * SimulatorTest is-a ...
 * SimulatorTest is ...
 */
public class SimulatorTest
{
	private static final double DT = 1.0 / 60;

	void tickOnlyMovesWhenRunning()
	{
		Simulator sim = new Simulator(DT);
		sim.setScenario(new InclinedPlane());

		sim.tick();                                  // paused: nothing happens
		assertEquals(0.0, sim.getTime(), 1e-9);

		sim.start();
		sim.tick();
		assertEquals(DT, sim.getTime(), 1e-9);
	}

	@Test
	void stopsByItselfWhenTheProjectileLands()
	{
		Simulator sim = new Simulator(DT);
		ProjectileMotion ball = new ProjectileMotion();
		sim.setScenario(ball);
		sim.start();
		for (int i = 0; i < 1000; i++)               // far longer than the 2.16 s flight
		{
			sim.tick();
		}
		assertFalse(sim.isRunning(), "paused after landing");
		assertEquals(ball.getFlightTime(), sim.getTime(), 0.05);   // clock stopped at landing
	}

	@Test
	void resetNotifiesListeners()
	{
		Simulator sim = new Simulator(DT);
		int[] calls = { 0 };
		sim.addListener(t -> calls[0]++);
		sim.setScenario(new InclinedPlane());       // setScenario resets
		sim.reset();
		assertEquals(2, calls[0]);                  // the panel was told both times
	}
}
