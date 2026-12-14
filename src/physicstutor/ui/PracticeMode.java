/**
 * 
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
package physicstutor.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.function.BiConsumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JSeparator;

import physicstutor.learning.InvalidAnswerException;
import physicstutor.learning.Question;
import physicstutor.learning.QuestionGenerator;
import physicstutor.simulation.SimulationScenario;
import physicstutor.simulation.Variable;
import physicstutor.ui.theme.Theme;
import physicstutor.ui.theme.Card;
import physicstutor.ui.theme.Pill;
import physicstutor.ui.theme.StyledButton;

/**
 * Purpose: PracticeMode shows the user a question relating to the current
 * scenario
 *
 * PracticeMode is-a LearningMode
 */
public class PracticeMode implements LearningMode
{
	
	private static final int MAX_RECENT = 8;
	
	private SimulationScenario scenario;
	private final QuestionGenerator generator = new QuestionGenerator();
	private Question question;
	private boolean showing = false;
	private boolean isCorrect = false;
	
	// Score for this session
	private int correct = 0;
	private int attempted = 0;
	private int streak = 0;
	private boolean graded = false; // only the first Check on a question counts
	
	// "Show in Analyze": MainWindow decides what that means, so modes don't
	// know about each other
	private final StyledButton analyzeButton = new StyledButton(
			"Show in Analyze", StyledButton.Kind.SECONDARY);
	private BiConsumer<SimulationScenario, String> showInAnalyze = (s,
			label) -> {
	};
	
	// Question card
	private final JPanel root = new JPanel(new BorderLayout(Theme.GAP + 8, 0));
	private final JLabel header = new JLabel();
	private final JLabel prompt = new JLabel();
	private final JPanel givens = new JPanel();
	private final JTextField answerField = new JTextField();
	private final JLabel unitsLabel = new JLabel();
	private final StyledButton checkButton = new StyledButton("Check",
			StyledButton.Kind.PRIMARY);
	private final StyledButton hintButton = new StyledButton("Hint",
			StyledButton.Kind.SECONDARY);
	private final JPanel hintsPanel = new JPanel();
	private final Pill feedback = Pill.callout("", Theme.CORRECT_BG,
			Theme.CORRECT_BORDER, Theme.CORRECT_TEXT);
	private final JButton solutionButton = new JButton();
	private final JLabel solution = new JLabel();
	
	// Sidebar
	private final JLabel scoreLabel = new JLabel();
	private final JLabel streakLabel = new JLabel();
	private final JPanel recentList = new JPanel();
	
	public PracticeMode()
	{
		buildUI();
	}
	
	// ---------- Layout ----------
	
	private void buildUI()
	{
		root.setBackground(Theme.PAGE);
		root.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
		
		header.setFont(Theme.semibold(12.5f));
		header.setForeground(Theme.MUTED);
		prompt.setFont(Theme.medium(20f));
		givens.setOpaque(false);
		givens.setLayout(new BoxLayout(givens, BoxLayout.X_AXIS));
		
		JLabel answerLabel = new JLabel("Your answer");
		answerLabel.setFont(Theme.medium(15f));
		
		JPanel answerRow = new JPanel();
		answerRow.setLayout(new BoxLayout(answerRow, BoxLayout.X_AXIS));
		answerRow.setOpaque(false);
		answerRow.add(buildAnswerBox());
		answerRow.add(Box.createHorizontalStrut(10));
		answerRow.add(checkButton);
		answerRow.add(Box.createHorizontalStrut(10));
		answerRow.add(hintButton);
		answerRow.add(Box.createHorizontalGlue());
		answerRow.add(analyzeButton);
		answerRow.add(Box.createHorizontalGlue());
		
		hintsPanel.setLayout(new BoxLayout(hintsPanel, BoxLayout.Y_AXIS));
		hintsPanel.setOpaque(false);
		feedback.setVisible(false);
		
		// "Show worked solution" looks like a link, not a button
		solutionButton.setContentAreaFilled(false);
		solutionButton.setBorderPainted(false);
		solutionButton.setFocusPainted(false);
		solutionButton.setBorder(BorderFactory.createEmptyBorder());
		solutionButton.setFont(Theme.medium(15f));
		solutionButton.setForeground(Theme.TEXT);
		solutionButton
				.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		solution.setVisible(false);
		
		StyledButton nextButton = new StyledButton("Next question",
				StyledButton.Kind.DARK);
		JPanel nextRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		nextRow.setOpaque(false);
		nextRow.add(nextButton);
		
		JSeparator line = new JSeparator();
		line.setForeground(Theme.BORDER);
		
		// Stack everything top to bottom, left-aligned, with the mockup's
		// spacing
		Card card = new Card(null, Theme.SURFACE, Theme.BORDER, Theme.RADIUS,
				28);
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		Object[] rows = { header, 14, prompt, 18, givens, 22, answerLabel, 8,
				answerRow, 18, hintsPanel, feedback, 18, line, 12,
				solutionButton, 8, solution, 18, nextRow };
		for (Object r : rows)
		{
			if (r instanceof Integer gap)
			{
				card.add(Box.createVerticalStrut(gap));
			}
			else
			{
				JComponent c = (JComponent) r;
				c.setAlignmentX(Component.LEFT_ALIGNMENT);
				card.add(c);
			}
		}
		
		// Buttons
		checkButton.addActionListener(e -> checkAnswer());
		answerField.addActionListener(e -> checkAnswer()); // Enter key also
		analyzeButton.addActionListener(e -> {
			if (question != null)
			{
				showInAnalyze.accept(generator.getQuestionScenario(),
						"Question " + currentNumber());
			}
		}); // checks
		hintButton.addActionListener(e -> showHint());
		solutionButton.addActionListener(e -> toggleSolution());
		nextButton.addActionListener(e -> newQuestion());
		
		JPanel main = new JPanel(new BorderLayout()); // keeps the card at its
														// natural height
		main.setOpaque(false);
		main.add(card, BorderLayout.NORTH);
		
		root.add(main, BorderLayout.CENTER);
		root.add(buildSidebar(), BorderLayout.EAST);
	}
	
	/**
	 * The text box with its units in a gray box on the right, like "[ 3.2 |
	 * m/s² ]".
	 */
	private JComponent buildAnswerBox()
	{
		answerField.setFont(Theme.sans(17f));
		answerField.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
		answerField.setOpaque(false);
		answerField.setPreferredSize(new Dimension(150, 44));
		
		unitsLabel.setFont(Theme.sans(15f));
		unitsLabel.setForeground(Theme.MUTED);
		unitsLabel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.BORDER),
				BorderFactory.createEmptyBorder(0, 12, 0, 12)));
		
		Card box = new Card(new BorderLayout(), Theme.SURFACE,
				Theme.INPUT_BORDER, Theme.CONTROL_RADIUS, 1)
		{
			@Override
			public Dimension getMaximumSize()
			{
				return getPreferredSize(); // don't stretch across the row
			}
		};
		box.add(answerField, BorderLayout.CENTER);
		box.add(unitsLabel, BorderLayout.EAST);
		return box;
	}
	
	private JPanel buildSidebar()
	{
		scoreLabel.setFont(Theme.semibold(30f));
		streakLabel.setFont(Theme.semibold(30f));
		JPanel stats = new JPanel(new GridLayout(2, 2, 12, 0));
		stats.setOpaque(false);
		stats.add(scoreLabel);
		stats.add(streakLabel);
		stats.add(muted("correct"));
		stats.add(muted("in a row"));
		updateScore();
		
		recentList.setLayout(new BoxLayout(recentList, BoxLayout.Y_AXIS));
		recentList.setOpaque(false);
		recentList.add(muted("Answer a question to see it here."));
		
		JPanel side = new JPanel();
		side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
		side.setOpaque(false);
		side.add(Card.titled("This session", stats));
		side.add(Box.createVerticalStrut(Theme.GAP));
		side.add(Card.titled("Recent questions", recentList));
		
		JPanel column = new JPanel(new BorderLayout());
		column.setOpaque(false);
		column.setPreferredSize(new Dimension(300, 0));
		column.add(side, BorderLayout.NORTH);
		return column;
	}
	
	private static JLabel muted(String text)
	{
		JLabel l = new JLabel(text);
		l.setFont(Theme.sans(13f));
		l.setForeground(Theme.MUTED);
		return l;
	}
	
	// ---------- Behavior ----------
	
	/** Ask the scenario for a fresh question and reset the card. */
	private void newQuestion()
	{
		if (scenario == null)
		{
			return;
		}
		question = generator.nextQuestion(scenario);
		graded = false;
		isCorrect = false;
		header.setText(
				("Question " + (attempted + 1) + "  ·  " + scenario.getName()
						+ "  ·  " + question.getEquation().getName())
								.toUpperCase());
		prompt.setText(wrap(question.getPrompt(), 640));
		unitsLabel.setText(question.getUnits());
		
		// The scenario randomized its knowns for this question, so show them as
		// chips
		givens.removeAll();
		for (Variable v : generator.getQuestionScenario().getKnowns())
		{
			String text = String.format("%s = %.2f %s", v.getSymbol(),
					v.getValue(), v.getUnits()).trim();
			Pill chip = Pill.chip(text);
			chip.setFont(Theme.sans(13.5f));
			givens.add(chip);
			givens.add(Box.createHorizontalStrut(8));
		}
		
		answerField.setText("");
		hintsPanel.removeAll();
		feedback.setVisible(false);
		solution.setText(wrap(question.getSolution(), 640));
		solution.setFont(Theme.sans(14f));
		solution.setVisible(false);
		solutionButton.setText("▸  Show worked solution");
		updateHintButton();
		
		root.revalidate();
		root.repaint();
		answerField.requestFocusInWindow();
	}
	
	private void checkAnswer()
	{
		if (question == null)
		{
			return;
		}
		
		double given;
		try
		{
			given = question.parseAnswer(answerField.getText().trim());
		}
		catch (InvalidAnswerException ex)
		{
			showFeedback("<b>Can't check that yet.</b> " + ex.getMessage(),
					false);
			answerField.requestFocusInWindow();
			return;
		}
		
		boolean right = question.checkAnswer(given);
		
		// Score only the first attempt, so retrying doesn't inflate the score
		if (!graded)
		{
			graded = true;
			attempted++;
			if (right)
			{
				
				correct++;
				streak++;
			}
			else
			{
				streak = 0;
			}
			addRecent(attempted + ". " + question.getEquation().getName(),
					right);
			updateScore();
		}
		
		if (right)
		{
			
			showFeedback(String.format(
					"<b>Correct.</b> %.2f %s (accepted within ±2%%).",
					question.getAnswer(), question.getUnits()), true);
			isCorrect = true;
		}
		else
		{
			showFeedback("<b>Not quite.</b> Try a hint!", false);
		}
	}
	
	private void showHint()
	{
		if (question == null || !question.hasMoreHints())
		{
			return;
		}
		int number = hintsPanel.getComponentCount() / 2 + 1;
		Pill hint = Pill.callout(
				wrap("<b>Hint " + number + ":</b> " + question.nextHint(), 600),
				Theme.PAGE, null, Theme.TEXT);
		hint.setAlignmentX(Component.LEFT_ALIGNMENT);
		hintsPanel.add(hint);
		hintsPanel.add(Box.createVerticalStrut(10));
		updateHintButton();
		root.revalidate();
		root.repaint();
	}
	
	private void toggleSolution()
	{
		if (question == null)
		{
			return;
		}
		
		// Hiding is always allowed
		if (solution.isVisible())
		{
			solution.setVisible(false);
			solutionButton.setText("▸  Show worked solution");
			root.revalidate();
			return;
		}
		
		// Showing: only after a correct answer, or once every hint has been
		// used
		if (!isCorrect && question.hasMoreHints())
		{
			
			showFeedback(wrap(
					"<b>Try the hints first.</b> The worked solution unlocks after you've used all "
							+ question.getHintsLeft()
							+ " remaining hint(s), or answered correctly.",
					420), false);
			return;
		}
		
		solution.setVisible(true);
		solutionButton.setText("▾  Hide worked solution");
		root.revalidate();
		
	}
	
	private void showFeedback(String html, boolean right)
	{
		feedback.setText(wrap(html, 600));
		if (right)
		{
			feedback.setColors(Theme.CORRECT_BG, Theme.CORRECT_BORDER,
					Theme.CORRECT_TEXT);
		}
		else
		{
			feedback.setColors(Theme.WRONG_BG, Theme.WRONG_BORDER,
					Theme.WRONG_TEXT);
		}
		feedback.setVisible(true);
		root.revalidate();
	}
	
	private void addRecent(String name, boolean right)
	{
		if (attempted == 1)
		{
			// remove the "Answer a question" placeholder
			recentList.removeAll();
		}
		JLabel label = new JLabel(name);
		label.setFont(Theme.sans(14f));
		JLabel result = new JLabel(right ? "Correct" : "Missed");
		result.setFont(Theme.semibold(14f));
		result.setForeground(right ? Theme.CORRECT_LABEL : Theme.WRONG_TEXT);
		
		JPanel row = new JPanel(new BorderLayout(8, 0));
		row.setOpaque(false);
		row.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
		row.add(label, BorderLayout.CENTER);
		row.add(result, BorderLayout.EAST);
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
		
		recentList.add(row, 0);
		while (recentList.getComponentCount() > MAX_RECENT)
		{
			recentList.remove(recentList.getComponentCount() - 1);
		}
		recentList.revalidate();
	}
	
	private void updateHintButton()
	{
		int left = question == null ? 0 : question.getHintsLeft();
		hintButton.setText("Hint (" + left + " left)");
		hintButton.setEnabled(left > 0);
	}
	
	private void updateScore()
	{
		scoreLabel.setText(correct + " / " + attempted);
		streakLabel.setText(String.valueOf(streak));
	}
	
	/**
	 * JLabels don't wrap text on their own; HTML with a width makes them wrap.
	 */
	private static String wrap(String text, int width)
	{
		return "<html><div style='width:" + width + "px'>" + text
				+ "</div></html>";
	}
	
	// ---------- LearningMode ----------
	
	@Override
	public String getName()
	{
		return "Practice";
	}
	
	@Override
	public JPanel getPanel()
	{
		return root;
	}
	
	/** A new scenario means a new question about it. The score carries over. */
	@Override
	public void setScenario(SimulationScenario scenario)
	{
		this.scenario = scenario;
		question = null;
		if (showing)
		{
			newQuestion();
		}
		
	}
	
	@Override
	public void activate()
	{
		showing = true;
		if (question == null)
		{
			newQuestion();
		}
	}
	
	/**
	 * MainWindow fills this in: what to do when "Show in Analyze" is clicked.
	 */
	public void onShowInAnalyze(BiConsumer<SimulationScenario, String> listener)
	{
		this.showInAnalyze = listener;
	}
	
	/**
	 * The number shown in the header: answered questions + 1, or this one's
	 * number once answered.
	 */
	private int currentNumber()
	{
		return graded ? attempted : attempted + 1;
	}
	
	@Override
	public void deactivate()
	{
		showing = false;
	}
}
