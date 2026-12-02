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
package physicstutor.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import physicstutor.learning.Question;
import physicstutor.learning.QuestionGenerator;
import physicstutor.simulation.SimulationScenario;
import physicstutor.simulation.Variable;

/**
 * Purpose: PracticeMode shows the user a question relating to the current
 * scenario
 *
 * PracticeMode is-a LearningMode
 */
public class PracticeMode implements LearningMode
{
	private static final Color CORRECT_BG = Color.LIGHT_GRAY;
	private static final Color CORRECT_FG = Color.GREEN;
	private static final Color WRONG_BG = Color.LIGHT_GRAY;
	private static final Color WRONG_FG = Color.RED;
	
	private SimulationScenario scenario;
	private final QuestionGenerator generator = new QuestionGenerator();
	private Question question;
	
	// Score for this session
	private int correct = 0;
	private int attempted = 0;
	private int streak = 0;
	private boolean graded = false; // only the first Check on a question counts
	
	// Question card
	private final JPanel root = new JPanel(new BorderLayout());
	private final JLabel header = new JLabel();
	private final JLabel prompt = new JLabel();
	private final JPanel givens = new JPanel(
			new FlowLayout(FlowLayout.LEFT, 6, 0));
	private final JTextField answerField = new JTextField(10);
	private final JLabel unitsLabel = new JLabel();
	private final JButton checkButton = new JButton("Check");
	private final JButton hintButton = new JButton();
	private final JPanel hintsPanel = new JPanel();
	private final JLabel feedback = new JLabel();
	private final JButton solutionButton = new JButton("Show worked solution");
	private final JLabel solution = new JLabel();
	
	// Sidebar
	private final JLabel scoreLabel = new JLabel();
	private final JLabel streakLabel = new JLabel();
	private final DefaultListModel<String> recentModel = new DefaultListModel<>();
	
	public PracticeMode()
	{
		buildUI();
	}
	
	// ---------- Layout ----------
	
	private void buildUI()
	{
		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
		
		header.setForeground(new Color(0x5B606A));
		header.setFont(header.getFont().deriveFont(Font.BOLD, 12f));
		prompt.setFont(prompt.getFont().deriveFont(Font.PLAIN, 17f));
		
		// Answer row: [ text field | units ] Check Hint
		JPanel answerRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		answerField.setFont(answerField.getFont().deriveFont(16f));
		answerRow.add(answerField);
		answerRow.add(unitsLabel);
		answerRow.add(checkButton);
		answerRow.add(hintButton);
		
		hintsPanel.setLayout(new BoxLayout(hintsPanel, BoxLayout.Y_AXIS));
		
		feedback.setOpaque(true);
		feedback.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
		feedback.setVisible(false);
		
		solution.setVisible(false);
		
		JButton nextButton = new JButton("Next question");
		JPanel nextRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		nextRow.add(nextButton);
		
		// Stack everything top to bottom, left-aligned
		for (JComponent c : new JComponent[] { header, prompt, givens,
				new JLabel("Your answer"), answerRow, hintsPanel, feedback,
				solutionButton, solution, nextRow })
		{
			c.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.add(c);
			card.add(Box.createVerticalStrut(12));
		}
		
		// Buttons
		checkButton.addActionListener(e -> checkAnswer());
		answerField.addActionListener(e -> checkAnswer());
		hintButton.addActionListener(e -> showHint());
		
		solutionButton.addActionListener(e -> toggleSolution());
		nextButton.addActionListener(e -> newQuestion());
		
		// Pin the card to the top so BoxLayout doesn't spread the rows apart
		JPanel top = new JPanel(new BorderLayout());
		top.add(card, BorderLayout.NORTH);
		root.add(new JScrollPane(top), BorderLayout.CENTER);
		root.add(buildSidebar(), BorderLayout.EAST);
	}
	
	private JPanel buildSidebar()
	{
		JPanel stats = new JPanel(new GridLayout(2, 2, 12, 0));
		scoreLabel.setFont(scoreLabel.getFont().deriveFont(Font.BOLD, 26f));
		streakLabel.setFont(streakLabel.getFont().deriveFont(Font.BOLD, 26f));
		stats.add(scoreLabel);
		stats.add(streakLabel);
		stats.add(new JLabel("correct"));
		stats.add(new JLabel("in a row"));
		
		JPanel side = new JPanel(new BorderLayout());
		side.setPreferredSize(new Dimension(260, 0));
		side.add(section("This session", stats), BorderLayout.NORTH);
		side.add(
				section("Recent questions",
						new JScrollPane(new JList<>(recentModel))),
				BorderLayout.CENTER);
		updateScore();
		return side;
	}
	
	private static JPanel section(String title, JComponent body)
	{
		JPanel p = new JPanel(new BorderLayout(0, 8));
		p.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 16));
		JLabel label = new JLabel(title.toUpperCase());
		label.setForeground(new Color(0x5B606A));
		label.setFont(label.getFont().deriveFont(Font.BOLD, 12f));
		p.add(label, BorderLayout.NORTH);
		p.add(body, BorderLayout.CENTER);
		return p;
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
		
		header.setText("QUESTION " + generator.getCount() + "  ·  "
				+ scenario.getName().toUpperCase() + "  ·  "
				+ question.getEquation().getName().toUpperCase());
		prompt.setText(wrap(question.getPrompt()));
		unitsLabel.setText(question.getUnits());
		
		// The scenario randomized its knowns for this question, so show them
		givens.removeAll();
		for (Variable v : scenario.getKnowns())
		{
			JLabel chip = new JLabel(String.format("%s = %.2f %s",
					v.getSymbol(), v.getValue(), v.getUnits()));
			chip.setOpaque(true);
			chip.setBackground(new Color(0xF1F0EB));
			chip.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
			givens.add(chip);
		}
		
		answerField.setText("");
		hintsPanel.removeAll();
		feedback.setVisible(false);
		
		solution.setVisible(false);
		
		solutionButton.setText("Show worked solution");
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
			given = Double.parseDouble(answerField.getText().trim());
		}
		catch (NumberFormatException ex)
		{
			showFeedback("Enter a number, like 3.2", WRONG_BG, WRONG_FG);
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
			recentModel.add(0,
					(right ? "Correct" : "Missed") + "   "
							+ generator.getCount() + ". "
							+ question.getEquation().getName());
			updateScore();
		}
		
		if (right)
		{
			showFeedback(String.format(
					"Correct. The answer is %.2f %s (accepted within ±2%%).",
					question.getAnswer(), question.getUnits()), CORRECT_BG,
					CORRECT_FG);
		}
		else
		{
			showFeedback("Not quite. Try a hint, or check the worked solution.",
					WRONG_BG, WRONG_FG);
		}
	}
	
	private void showHint()
	{
		if (question == null || !question.hasMoreHints())
		{
			return;
		}
		int number = hintsPanel.getComponentCount() + 1;
		JLabel hint = new JLabel(
				wrap("<b>Hint " + number + ":</b> " + question.nextHint()));
		hint.setAlignmentX(Component.LEFT_ALIGNMENT);
		hintsPanel.add(hint);
		updateHintButton();
		root.revalidate();
	}
	
	private void toggleSolution()
	{
		boolean show = !solution.isVisible();
		solution.setVisible(show);
		if (question.hasMoreHints())
		{
			solution.setText(
					"Please use all hints before viewing the solution.");
		}
		else
		{
			solution.setText(wrap(question.getSolution()));
			solutionButton.setText(
					show ? "Hide worked solution" : "Show worked solution");
		}
		root.revalidate();
		
	}
	
	private void showFeedback(String text, Color bg, Color fg)
	{
		feedback.setText(wrap(text));
		feedback.setBackground(bg);
		feedback.setForeground(fg);
		feedback.setVisible(true);
		root.revalidate();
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
	private static String wrap(String text)
	{
		return "<html><div style='width:520px'>" + text + "</div></html>";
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
		newQuestion();
	}
	
	@Override
	public void activate()
	{
		if (question == null)
		{
			newQuestion();
		}
	}
	
	@Override
	public void deactivate()
	{
		// nothing running in this mode
	}
}
