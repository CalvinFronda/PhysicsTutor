/**
 * Lead Author(s):
 * 
 * @author Calvin Fronda;
 * 
 *
 *         References:
 *         Morelli, R., & Walde, R. (2016).
 *         Java, Java, Java: Object-Oriented Problem Solving
 *         https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
 *
 *         Version: 2026-11-07
 */
package physicstutor.ui;

import physicstutor.simulation.*;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.List;
import physicstutor.ui.theme.Theme;

/**
 * Purpose: The reponsibility of MainWindow is ...
 *
 * MainWindow is-a JFrame
 * MainWindow is the GUI for the application
 */
public class MainWindow extends JFrame
{
	
	private final List<LearningMode> modes = new ArrayList<>();
	private final List<SimulationScenario> scenarios = new ArrayList<>();
	private SimulationScenario active;
	private LearningMode currentMode;
	
	private final CardLayout cards = new CardLayout();
	private HeaderBar header;
	private final JPanel content = new JPanel(cards);
	
	public MainWindow()
	{
		super("Physics Tutor");
		
		// scenarios
		scenarios.add(new InclinedPlane());
		scenarios.add(new CircularMotion());
		scenarios.add(new ProjectileMotion());
		
		// modes
		AnalyzeMode analyze = new AnalyzeMode();
		PracticeMode practice = new PracticeMode();
		modes.add(new ExploreMode());
		modes.add(analyze);
		modes.add(practice);
		
		// "Show in Analyze": the window connects the two modes, so neither needs to know the other
		practice.onShowInAnalyze((questionScenario, label) ->
		{
			analyze.showPinned(questionScenario, label);
			showMode(analyze);
		});

		
		List<String> names = new ArrayList<>();
		for (LearningMode m : modes)
		{
			names.add(m.getName());
			
			content.add(m.getPanel(), m.getName());
		}
		
		content.setBackground(Theme.PAGE);
		header = new HeaderBar(names, scenarios);
		header.onModeSelected(i -> showMode(modes.get(i)));
		header.onScenarioSelected(this::setScenario);
		
		setLayout(new BorderLayout());
		add(header, BorderLayout.NORTH);
		add(content, BorderLayout.CENTER);
		
		// if mode or scenarios are empty, set them to the first one
		if (!scenarios.isEmpty())
		{
			setScenario(scenarios.get(0));
		}
		if (!modes.isEmpty())
		{
			showMode(modes.get(0));
		}
		
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(1000, 650);
		setLocationRelativeTo(null);
		
	}
	
	public void setScenario(SimulationScenario s)
	{
		if (s == null || s == active) return;
		active = s;
		active.reset();
		for (LearningMode m : modes)
		{
			m.setScenario(s);
		}
	}
	
	public void showMode(LearningMode m)
	{
		if (m == currentMode) return;
		if (currentMode != null) currentMode.deactivate();
		currentMode = m;
		cards.show(content, m.getName());
		header.selectMode(modes.indexOf(m)); // keep the header in step if
												// called from code
		currentMode.activate();
		
	}
	
}
