/**
 * Lead Author(s):
 * 
 * @author calvinfronda
 *
 *         References:
 *         Morelli, R., & Walde, R. (2016).
 *         Java, Java, Java: Object-Oriented Problem Solving
 *         https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
 *
 *         <<Add more references here>>
 * 		
 *         Version: 2026-11-25
 */
package physicstutor.learning;

import physicstutor.simulation.SimulationScenario;

/**
 * Purpose: Gives practice questions. Each scenario knows how to write its own
 * question (generateQuestion), so this class just asks the active scenario
 * for one and remembers it. Checking answers is managed in Question class.
 *
 */
public class QuestionGenerator
{
	private Question current;
	private SimulationScenario questionScenario;
	
	/**
	 * 
	 * Purpose: Ask the scenario for a new question with random values.
	 */
	public Question nextQuestion(SimulationScenario s)
	{
		questionScenario = s.copy();
		current = questionScenario.generateQuestion();
		return current;
	}
	
	public Question getCurrent()
	{
		return current;
	}
	
	/**
	 * Purpose: The copy holding this question's values: masses, angles, forces and so
	 * on.
	 */
	public SimulationScenario getQuestionScenario()
	{
		return questionScenario;
	}
}
