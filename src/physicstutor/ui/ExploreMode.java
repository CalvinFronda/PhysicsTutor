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
 *         Version: 2026-11-10
 */
package physicstutor.ui;

import physicstutor.simulation.CircularMotion;
import physicstutor.simulation.Equation;
import physicstutor.simulation.InclinedPlane;
import physicstutor.simulation.ProjectileMotion;
import physicstutor.simulation.SimulationPanel;
import physicstutor.simulation.SimulationScenario;
import physicstutor.simulation.Simulator;
import physicstutor.simulation.Variable;
import physicstutor.ui.theme.Card;
import physicstutor.ui.theme.Pill;
import physicstutor.ui.theme.StyledButton;
import physicstutor.ui.theme.Theme;
import physicstutor.ui.theme.FlatSlider;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.Timer;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import javax.swing.Box;

/**
 * Purpose: Shows the forces acting on an object depending on a scenario
 *
 * ExploreMode is-a LearningMode
 */
public class ExploreMode implements LearningMode
{
	
	/**
	 * Sliders only hold ints, so each slider runs 0..STEPS and is mapped onto
	 * [min, max].
	 */
	private static final int STEPS = 1000;
	private static final double DT = 1.0 / 60; // seconds per simulation step
	
	private SimulationScenario scenario;
	private final Simulator simulator = new Simulator(DT);
	private final SimulationPanel view = new SimulationPanel();
	
	/**
	 * Swing timer fires on the GUI thread ~60 times a second and drives the
	 * Simulator.
	 */
	private final Timer timer = new Timer(16, e -> simulator.tick());
	
	private final JPanel root = new JPanel(new BorderLayout(Theme.GAP + 8, 0));
	private final JPanel sliderList = new JPanel();
	private final JPanel valuesGrid = new JPanel(new GridLayout(0, 2, 16, 12));
	private final JPanel equationList = new JPanel();
	private final JLabel title = new JLabel();
	private final JLabel status = new JLabel();
	private final StyledButton playButton = new StyledButton("Play",
			StyledButton.Kind.PRIMARY);
	
	/** Each live value knows how to refresh its own label. */
	private final List<Runnable> liveUpdaters = new ArrayList<>();
	
	public ExploreMode()
	{
		simulator.addListener(view); // panel repaints each step
		simulator.addListener(time -> {
			// labels update each step
			
			refreshEquations();
			updatePlayButton();
			
		});
		buildUI();
	}
	
	private void buildUI()
	{
		root.setBackground(Theme.PAGE);
		root.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
		
		// Left column: Variables + Simulation controls
		sliderList.setLayout(new BoxLayout(sliderList, BoxLayout.Y_AXIS));
		sliderList.setOpaque(false);
		
		JPanel left = new JPanel();
		left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
		left.setOpaque(false);
		left.add(Card.titled("Variables", sliderList));
		left.add(Box.createVerticalStrut(Theme.GAP));
		left.add(Card.titled("Simulation", buildControls()));
		
		JPanel leftColumn = new JPanel(new BorderLayout());
		leftColumn.setOpaque(false);
		leftColumn.setPreferredSize(new Dimension(300, 0));
		leftColumn.add(left, BorderLayout.NORTH);
		
		// Right column: animation on top, values and equations below
		title.setFont(Theme.semibold(18f));
		status.setFont(Theme.sans(14f));
		status.setForeground(Theme.MUTED);
		JPanel titleRow = new JPanel(new BorderLayout());
		titleRow.setOpaque(false);
		titleRow.add(title, BorderLayout.WEST);
		titleRow.add(status, BorderLayout.EAST);
		
		JLabel caption = new JLabel(
				"Drag a slider to restart with new values.");
		caption.setFont(Theme.sans(13f));
		caption.setForeground(Theme.MUTED);
		
		Card simCard = new Card(new BorderLayout(0, 10));
		simCard.add(titleRow, BorderLayout.NORTH);
		simCard.add(view, BorderLayout.CENTER);
		simCard.add(caption, BorderLayout.SOUTH);
		
		valuesGrid.setOpaque(false);
		equationList.setLayout(new BoxLayout(equationList, BoxLayout.Y_AXIS));
		equationList.setOpaque(false);
		
		JPanel bottomRow = new JPanel(new GridLayout(1, 2, Theme.GAP, 0));
		bottomRow.setOpaque(false);
		bottomRow.add(Card.titled("Live values", valuesGrid));
		bottomRow.add(Card.titled("Equations", equationList));
		
		JPanel right = new JPanel(new BorderLayout(0, Theme.GAP));
		right.setOpaque(false);
		right.add(simCard, BorderLayout.CENTER);
		right.add(bottomRow, BorderLayout.SOUTH);
		
		root.add(leftColumn, BorderLayout.WEST);
		root.add(right, BorderLayout.CENTER);
	}
	
	/** Play/Pause and Reset side by side, Step underneath. */
	private JComponent buildControls()
	{
		StyledButton resetButton = new StyledButton("Reset",
				StyledButton.Kind.SECONDARY);
		StyledButton stepButton = new StyledButton(
				String.format("Step (Δt = %.3f s)", DT),
				StyledButton.Kind.SECONDARY);
		
		playButton.addActionListener(e -> {
			if (simulator.isRunning())
			{
				simulator.pause();
			}
			else
			{
				simulator.start();
			}
			updatePlayButton();
		});
		stepButton.addActionListener(e -> {
			simulator.pause();
			simulator.step();
			updatePlayButton();
		});
		resetButton.addActionListener(e -> {
			simulator.reset();
			updatePlayButton();
		});
		
		JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
		row.setOpaque(false);
		row.add(playButton);
		row.add(resetButton);
		
		JPanel controls = new JPanel(new GridLayout(2, 1, 0, 8));
		controls.setOpaque(false);
		controls.add(row);
		controls.add(stepButton);
		return controls;
	}
	
	/** One label + slider for each variable the student can change. */
	private void buildSliders()
	{
		sliderList.removeAll();
		boolean first = true;
		for (Variable v : scenario.getKnowns())
		{
			if (!first)
			{
				sliderList.add(Box.createVerticalStrut(14));
			}
			first = false;
			
			JLabel name = new JLabel(v.getName() + " (" + v.getSymbol() + ")");
			JLabel value = new JLabel(valueText(v));
			value.setFont(Theme.sans(14f));
			JPanel labelRow = new JPanel(new BorderLayout());
			labelRow.setOpaque(false);
			labelRow.add(name, BorderLayout.WEST);
			labelRow.add(value, BorderLayout.EAST);
			
			JSlider slider = new JSlider(0, STEPS, toSlider(v));
			slider.setUI(new FlatSlider(slider));
			slider.setOpaque(false);
			slider.addChangeListener(e -> {
				v.setValue(fromSlider(v, slider.getValue()));
				value.setText(valueText(v));
				simulator.reset(); // block back to the start with the new
									// values
				view.repaint(); // redraw right away, even while paused
				refreshEquations();
				updatePlayButton();
			});
			
			for (JComponent c : new JComponent[] { labelRow, slider })
			{
				c.setAlignmentX(Component.LEFT_ALIGNMENT);
				sliderList.add(c);
			}
		}
		sliderList.revalidate();
		sliderList.repaint();
	}
	
	/**
	 * Builds the live-value tiles once; refreshLive() just updates their text.
	 */
	private void buildLiveValues()
	{
		valuesGrid.removeAll();
		liveUpdaters.clear();
		addLiveValue("Time",
				() -> String.format("%.2f s", simulator.getTime()));
		addLiveValue("Speed", () -> String.format("%.2f m/s",
				scenario.getObject().getVelocity().magnitude()));
		for (Variable v : scenario.getUnknowns())
		{
			addLiveValue(v.getName(), () -> valueText(v));
		}
		refreshLive();
	}
	
	private void addLiveValue(String label, Supplier<String> text)
	{
		JLabel name = new JLabel(label);
		name.setFont(Theme.sans(13f));
		name.setForeground(Theme.MUTED);
		JLabel value = new JLabel();
		value.setFont(Theme.sans(18f));
		
		JPanel tile = new JPanel(new BorderLayout(0, 2));
		tile.setOpaque(false);
		tile.add(name, BorderLayout.NORTH);
		tile.add(value, BorderLayout.CENTER);
		valuesGrid.add(tile);
		liveUpdaters.add(() -> value.setText(text.get()));
	}
	
	private void refreshLive()
	{
		if (scenario == null)
		{
			return;
		}
		for (Runnable r : liveUpdaters)
		{
			r.run();
		}
		status.setText(String.format("t = %.2f s · %s", simulator.getTime(),
				simulator.isRunning() ? "running" : "paused"));
	}
	
	/** Equations with their current results; the first one is highlighted. */
	private void refreshEquations()
	{
		equationList.removeAll();
		boolean first = true;
		for (Equation e : scenario.getEquations())
		{
			String text = String.format("%s  = %.2f", e.getFormula(),
					e.evaluate());
			Pill row = new Pill(text, first ? Theme.HIGHLIGHT : null, null, 6,
					8, 10);
			row.setFont(Theme.sans(14.5f));
			row.setAlignmentX(Component.LEFT_ALIGNMENT);
			equationList.add(row);
			equationList.add(Box.createVerticalStrut(4));
			first = false;
		}
		equationList.revalidate();
		equationList.repaint();
	}
	
	/** A short description of what's on screen, for the card title. */
	private static String describe(SimulationScenario s)
	{
		if (s instanceof InclinedPlane)
		{
			return "Block on an inclined plane";
		}
		if (s instanceof ProjectileMotion)
		{
			return "Ball launched from a platform";
		}
		if (s instanceof CircularMotion)
		{
			return "Ball on a string in a horizontal circle";
		}
		return s.getName();
	}
	
	private void updatePlayButton()
	{
		playButton.setText(simulator.isRunning() ? "Pause" : "Play");
		refreshLive();
	}
	
	private static int toSlider(Variable v)
	{
		return (int) Math.round((v.getValue() - v.getMin())
				/ (v.getMax() - v.getMin()) * STEPS);
	}
	
	private static double fromSlider(Variable v, int pos)
	{
		return v.getMin() + (v.getMax() - v.getMin()) * pos / STEPS;
	}
	
	private static String valueText(Variable v)
	{
		return String.format("%.2f %s", v.getValue(), v.getUnits()).trim();
	}
	
	@Override
	public String getName()
	{
		return "Explore";
	}
	
	@Override
	public JPanel getPanel()
	{
		return root;
	}
	
	@Override
	public void setScenario(SimulationScenario scenario)
	{
		this.scenario = scenario;
		title.setText(describe(scenario));
		view.setScenario(scenario);
		buildSliders();
		simulator.setScenario(scenario);
		buildLiveValues();
		refreshEquations();
		updatePlayButton();
	}
	
	@Override
	public void activate()
	{
		if (scenario != null)
		{
			setScenario(scenario);
		}
		timer.start();
	}
	
	@Override
	public void deactivate()
	{
		
		simulator.pause();
		updatePlayButton();
		timer.stop();
	}
}
