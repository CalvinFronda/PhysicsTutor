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
		
		return hints.size() - hintIndex;
		
	}
	
	public boolean hasMoreHints()
	{
		return getHintsLeft() > 0;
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
	
	/**
	 * 
	 * Purpose: Catches what user types into a number or explains why it's wrong
	 * 
	 * @param typed
	 * @return
	 * @throws InvalidAnswerException if empty, not a number, infinity or
	 *                                negative when it can't be
	 */
	public double parseAnswer(String typed) throws InvalidAnswerException
	{
		if (typed == null || typed.isBlank())
		{
			throw new InvalidAnswerException("Type an answer first.");
		}
		
		String text = typed.trim();
		if (!units.isEmpty() && text.endsWith(units))
		{
			
			text = text.substring(0, text.length() - units.length()).trim();
		}
		
		double value;
		try
		{
			value = Double.parseDouble(text);
		}
		catch (NumberFormatException e)
		{
			// Wrap Java's error in ours: a message for the student, the
			// original as the cause
			throw new InvalidAnswerException("\"" + typed.trim()
					+ "\" isn't a number. Try something like 3.2", e);
		}
		
		if (Double.isNaN(value) || Double.isInfinite(value))
		{
			throw new InvalidAnswerException(
					"That number is too large to check.");
		}
		if (value < 0 && answer >= 0)
		{
			throw new InvalidAnswerException(
					"This quantity can't be negative. Check your signs.");
		}
		return value;
	}
	
}
