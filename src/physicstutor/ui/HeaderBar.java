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
 *         Version: 2026-12-07
 */
package physicstutor.ui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

import physicstutor.simulation.SimulationScenario;
import physicstutor.ui.theme.ComboBox;
import physicstutor.ui.theme.Theme;

/**
 * Purpose: HeaderBar is a UI component used for the header of the app
 *
 * HeaderBar IS-A JPanel
 */
public class HeaderBar extends JPanel
{
	private final List<JToggleButton> tabs = new ArrayList<>();
	private final JComboBox<SimulationScenario> picker;
	private IntConsumer modeListener = i -> {
	};
	private Consumer<SimulationScenario> scenarioListener = s -> {
	};
	
	public HeaderBar(List<String> modeNames, List<SimulationScenario> scenarios)
	{
		super(new BorderLayout(24, 0));
		setBackground(Theme.HEADER);
		setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
		
		// Left: title, then the mode switch
		JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		left.setOpaque(false);
		JLabel title = new JLabel("Physics Tutor");
		title.setFont(Theme.semibold(17f));
		title.setForeground(Theme.HEADER_TEXT);
		title.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 28));
		left.add(title);
		left.add(buildModeSwitch(modeNames));
		
		// Right: "Scenario" dropdown
		picker = new JComboBox<>(scenarios.toArray(new SimulationScenario[0]));
		picker.setUI(new ComboBox());
		picker.setPreferredSize(new Dimension(190, 40));
		picker.addActionListener(e -> scenarioListener
				.accept((SimulationScenario) picker.getSelectedItem()));
		
		JLabel pickerLabel = new JLabel("Scenario");
		pickerLabel.setFont(Theme.sans(13f));
		pickerLabel.setForeground(Theme.HEADER_MUTED);
		
		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		right.setOpaque(false);
		right.add(pickerLabel);
		right.add(picker);
		
		add(left, BorderLayout.WEST);
		add(right, BorderLayout.EAST);
	}
	
	/**
	 * 
	 * Purpose: Switch button
	 * 
	 * @param names
	 * @return
	 */
	private JComponent buildModeSwitch(List<String> names)
	{
		JPanel strip = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0))
		{
			@Override
			protected void paintComponent(Graphics g)
			{
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
						RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(Theme.HEADER_RAISED);
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
				g2.dispose();
			}
		};
		strip.setOpaque(false);
		strip.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 4));
		
		ButtonGroup group = new ButtonGroup();
		for (int i = 0; i < names.size(); i++)
		{
			int index = i;
			JToggleButton tab = new ModeTab(names.get(i));
			tab.addActionListener(e -> modeListener.accept(index));
			group.add(tab);
			tabs.add(tab);
			strip.add(tab);
		}
		if (!tabs.isEmpty())
		{
			tabs.get(0).setSelected(true);
		}
		return strip;
	}
	
	public void selectMode(int index)
	{
		tabs.get(index).setSelected(true);
	}
	
	public void onModeSelected(IntConsumer listener)
	{
		this.modeListener = listener;
	}
	
	public void onScenarioSelected(Consumer<SimulationScenario> listener)
	{
		this.scenarioListener = listener;
	}
	
	// ---------- Pieces ----------
	
	/**
	 * One segment of the mode switch: light and bold when selected, plain when
	 * not.
	 */
	private static class ModeTab extends JToggleButton
	{
		ModeTab(String text)
		{
			super(text);
			setContentAreaFilled(false);
			setBorderPainted(false);
			setFocusPainted(false);
			setOpaque(false);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
			addItemListener(e -> repaint());
		}
		
		@Override
		public Dimension getPreferredSize()
		{
			return new Dimension(super.getPreferredSize().width, 40);
		}
		
		@Override
		protected void paintComponent(Graphics g)
		{
			boolean on = isSelected();
			if (on)
			{
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
						RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(Theme.HEADER_TEXT);
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
				g2.dispose();
			}
			setFont(on ? Theme.semibold(14.5f) : Theme.medium(14.5f));
			setForeground(on ? Theme.TEXT : Theme.HEADER_MUTED);
			super.paintComponent(g);
		}
	}
	
}
