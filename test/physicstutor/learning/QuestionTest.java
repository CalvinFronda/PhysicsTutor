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
package physicstutor.learning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import physicstutor.simulation.InclinedPlane;
import physicstutor.simulation.ProjectileMotion;

/**
 * Purpose: QuestionTest
 *
 */
public class QuestionTest
{
	/** A question whose answer is 10 with a 2% tolerance and two hints. */
	private Question sample()
	{
		return new Question("What is 10?", 10.0, "m", 0.02,
				List.of("First hint", "Second hint"), "It's 10.", null);
	}
	
	/**
	 * Runs parseAnswer and returns the exception it throws, or fails if it
	 * doesn't throw.
	 */
	private InvalidAnswerException rejects(Question q, String typed)
	{
		try
		{
			q.parseAnswer(typed);
		}
		catch (InvalidAnswerException e)
		{
			return e;
		}
		throw new AssertionError("expected \"" + typed + "\" to be rejected");
	}
	
	@Test
	void acceptsAnswersWithinTwoPercent()
	{
		Question q = sample();
		assertTrue(q.checkAnswer(10.0), "exact answer");
		assertTrue(q.checkAnswer(10.15), "1.5% high");
		assertTrue(q.checkAnswer(9.85), "1.5% low");
	}
	
	@Test
	void rejectsAnswersOutsideTwoPercent()
	{
		Question q = sample();
		assertFalse(q.checkAnswer(10.3), "3% high");
		assertFalse(q.checkAnswer(9.7), "3% low");
	}
	
	@Test
	void zeroAnswerDoesNotDivideByZero()
	{
		Question q = new Question("?", 0.0, "m/s²", 0.02, List.of(), "", null);
		assertTrue(q.checkAnswer(0.0), "0 is correct");
		assertFalse(q.checkAnswer(0.5), "0.5 is wrong");
	}
	
	@Test
	void hintsCountDown()
	{
		Question q = sample();
		assertEquals(2, q.getHintsLeft());
		assertEquals("First hint", q.nextHint());
		assertEquals(1, q.getHintsLeft());
		assertEquals("Second hint", q.nextHint());
		assertEquals(0, q.getHintsLeft());
		assertFalse(q.hasMoreHints(), "no hints left");
	}
	
	@Test
	void rampQuestionAnswerMatchesTheFormula()
	{
		InclinedPlane ramp = new InclinedPlane();
		Question q = ramp.generateQuestion();
		// After generating, the scenario holds the question's random values
		assertEquals(ramp.getAcceleration(), q.getAnswer(), 1e-9);
	}
	
	@Test
	void projectileQuestionAnswerMatchesTheFormula()
	{
		ProjectileMotion ball = new ProjectileMotion();
		Question q = ball.generateQuestion();
		assertEquals(ball.getRange(), q.getAnswer(), 1e-9);
	}
	
	@Test
	void generatorRemembersTheCurrentQuestion()
	{
		QuestionGenerator gen = new QuestionGenerator();
		InclinedPlane ramp = new InclinedPlane();
		
		Question first = gen.nextQuestion(ramp);
		assertEquals(first, gen.getCurrent());
		
		Question second = gen.nextQuestion(ramp);
		assertEquals(second, gen.getCurrent());
	}
	
	@Test
	void generatorLeavesTheLiveScenarioAlone()
	{
		// Practice randomizes a copy, so Explore's values don't change
		QuestionGenerator gen = new QuestionGenerator();
		InclinedPlane live = new InclinedPlane();
		double massBefore = live.getObject().getMass();
		double angleBefore = live.getAngleRadians();
		
		for (int i = 0; i < 20; i++)
		{
			gen.nextQuestion(live);
		}
		
		assertEquals(massBefore, live.getObject().getMass(), 1e-12);
		assertEquals(angleBefore, live.getAngleRadians(), 1e-12);
		assertTrue(gen.getQuestionScenario() != live,
				"the question uses its own scenario");
	}
	
	@Test
	void answerMatchesTheQuestionsOwnScenario()
	{
		QuestionGenerator gen = new QuestionGenerator();
		Question q = gen.nextQuestion(new InclinedPlane());
		InclinedPlane copy = (InclinedPlane) gen.getQuestionScenario();
		assertEquals(copy.getAcceleration(), q.getAnswer(), 1e-9);
	}
	
	@Test
	void parsesPlainNumbersAndIgnoresUnits() throws InvalidAnswerException
	{
		Question q = sample(); // units "m"
		assertEquals(3.2, q.parseAnswer("3.2"), 1e-9);
		assertEquals(3.2, q.parseAnswer("  3.2  "), 1e-9);
		assertEquals(3.2, q.parseAnswer("3.2 m"), 1e-9);
		assertEquals(1500.0, q.parseAnswer("1.5e3"), 1e-9);
	}
	
	@Test
	void rejectsEmptyInput()
	{
		assertTrue(
				rejects(sample(), "").getMessage().contains("Type an answer"),
				"empty");
		rejects(sample(), "   ");
		rejects(sample(), null);
	}
	
	@Test
	void rejectsTextAndKeepsTheOriginalErrorAsTheCause()
	{
		InvalidAnswerException e = rejects(sample(), "three");
		assertTrue(e.getMessage().contains("isn't a number"),
				"friendly message");
		assertTrue(e.getCause() instanceof NumberFormatException,
				"chained cause");
	}
	
	@Test
	void rejectsHugeAndNegativeValues()
	{
		rejects(sample(), "1e999"); // infinity
		assertTrue(rejects(sample(), "-10").getMessage().contains("negative"),
				"negative magnitude");
	}
}
