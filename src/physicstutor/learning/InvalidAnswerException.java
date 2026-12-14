/**
* Lead Author(s):
* @author calvinfronda; 
*
* References:
* Morelli, R., & Walde, R. (2016).
* Java, Java, Java: Object-Oriented Problem Solving
* https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
*
*
* Version: 2026-12-12
*/
package physicstutor.learning;

/**
 * Purpose: InvalidAnswerException is a custom input exception  
 *
 * InvalidAnswerException IS-A Exception
 */
public class InvalidAnswerException extends Exception
{
	public InvalidAnswerException(String message) {
		super(message);
	}
	
	public InvalidAnswerException(String message, Throwable cause) {
		super(message, cause);
	}
}
