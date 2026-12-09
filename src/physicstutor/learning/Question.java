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
 *         Version: 2026-11-22
 */

package physicstutor.learning;

import java.util.List;

import physicstutor.simulation.Equation;

/**
 * Purpose: Question for practice mode. Manages state of a question.
 * 
 */
public class Question
{
	private final String prompt;
	private final double answer;
	private final String units;
	private final double tolerance; // % off an answer can be ~2%
	private final List<String> hints;
	private int hintIndex = 0;
	private final String solution;
	private final Equation equation;
	
	public Question(String prompt, double answer, String units,
			double tolerance, List<String> hints, String solution,
			Equation equation)
	{
		this.prompt = prompt;
		this.answer = answer;
		this.units = units;
		this.tolerance = tolerance;
		this.hints = List.copyOf(hints);
		this.solution = solution;
		this.equation = equation;
	}
	
	public boolean checkAnswer(double given)
	{
		// avoid dividing by zero
		if (answer == 0)
		{
			return Math.abs(given) < 1e-3;
		}
		return Math.abs(given - answer) / Math.abs(answer) <= tolerance;
	}
	
	public String nextHint()
	{
		return hasMoreHints() ? hints.get(hintIndex++) : "No more hints.";
	}
	
	public int getHintsLeft()
	{
		if (hasMoreHints())
		{
			return hints.size() - (hintIndex + 1);
		}
		return 0;
	}
	
	public boolean hasMoreHints()
	{
		return hintIndex + 1 < hints.size();
	}
	
	public String getPrompt()
	{
		return prompt;
	}
	
	public double getAnswer()
	{
		return answer;
	}
	
	public String getUnits()
	{
		return units;
	}
	
	public String getSolution()
	{
		return solution;
	}
	
	public Equation getEquation()
	{
		return equation;
	}
	
}
