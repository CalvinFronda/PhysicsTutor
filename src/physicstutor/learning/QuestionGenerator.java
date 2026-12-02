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
	private int count = 0;
	
	/** 
	/*
	 * Purpose: Ask the scenario for a new question with random values.
	 */
	public Question nextQuestion(SimulationScenario s)
	{
		current = s.generateQuestion();
		count++;
		return current;
	}
	
	public Question getCurrent()
	{
		return current;
	}
	
	/**
	 * Purpose: gets how many questions have been asked during this session
	 * 
	 */
	public int getCount()
	{
		return count;
	}
}
