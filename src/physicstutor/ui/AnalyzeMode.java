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
 * 
 *         Version: 2026-11-07
 */
package physicstutor.ui;

import physicstutor.simulation.Equation;
import physicstutor.simulation.SimulationScenario;
import physicstutor.learning.FreeBodyDiagram;
import physicstutor.physics.Force;
import physicstutor.simulation.Variable;
import physicstutor.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import physicstutor.physics.Vector2D;
import physicstutor.ui.theme.AppColor;
import physicstutor.ui.theme.Card;
import java.util.function.Consumer;
import java.util.List;

/**
 * Purpose: Shows how an object move depending on the scenario
 *
 * AnalyzeMode is-a LearningMode
 */
public class AnalyzeMode implements LearningMode
{
	private SimulationScenario scenario;
	private FreeBodyDiagram diagram;
	private final FBDPanel view = new FBDPanel();
	
	private final JPanel root = new JPanel(new BorderLayout(Theme.GAP + 8, 0));
	private final JPanel forceTable = new JPanel(new GridBagLayout());
	private final JLabel forceNote = new JLabel();
	private final JPanel knownList = new JPanel();
	private final JPanel unknownList = new JPanel();
	private final JPanel equationList = new JPanel();
	
	// a practice question sent here from the "Show in Analyze" button.
	// Show this scenario instead of live one so students get real practice
	private SimulationScenario pinned;
	private final JPanel banner = new JPanel(new BorderLayout());
	private final JLabel bannerText = new JLabel();
	private JCheckBox netBox;
	
	public AnalyzeMode()
	{
		buildUI();
	}
	
	private void buildUI()
	{
		root.setBackground(Theme.PAGE);
		root.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
		
		// Left: the diagram card with its two checkboxes (don't work yet)
		JLabel title = new JLabel("Free-body diagram");
		title.setFont(Theme.semibold(18f));
		JCheckBox labels = checkbox("Show labels", view::setShowLabels);
		JCheckBox net = checkbox("Show net force", view::setShowNet);
		netBox = net;
		JPanel toggles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
		toggles.setOpaque(false);
		toggles.add(labels);
		toggles.add(net);
		
		JPanel titleRow = new JPanel(new BorderLayout());
		titleRow.setOpaque(false);
		titleRow.add(title, BorderLayout.WEST);
		titleRow.add(toggles, BorderLayout.EAST);
		
		Card diagramCard = new Card(new BorderLayout(0, 10));
		diagramCard.add(titleRow, BorderLayout.NORTH);
		diagramCard.add(view, BorderLayout.CENTER);
		
		// Right: Forces, Variables, Equations
		forceTable.setOpaque(false);
		forceNote.setFont(Theme.sans(13f));
		
		forceNote.setForeground(Theme.MUTED);
		JPanel forces = new JPanel(new BorderLayout(0, 10));
		forces.setOpaque(false);
		forces.add(forceTable, BorderLayout.CENTER);
		forces.add(forceNote, BorderLayout.SOUTH);
		
		for (JPanel list : new JPanel[] { knownList, unknownList,
				equationList })
		{
			list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
			list.setOpaque(false);
		}
		
		JPanel variables = new JPanel(new GridLayout(1, 2, 12, 0));
		variables.setOpaque(false);
		variables.add(column("Known", knownList));
		variables.add(column("Unknown", unknownList));
		
		JPanel side = new JPanel();
		side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
		side.setOpaque(false);
		side.add(Card.titled("Forces", forces));
		side.add(Box.createVerticalStrut(Theme.GAP));
		side.add(Card.titled("Variables", variables));
		side.add(Box.createVerticalStrut(Theme.GAP));
		side.add(Card.titled("Equations that apply", equationList));
		
		WidthTrackingPanel sideColumn = new WidthTrackingPanel(
				new BorderLayout());
		sideColumn.setOpaque(false);
		// gap between cards and scrollbar
		sideColumn.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
		sideColumn.add(side, BorderLayout.NORTH);
		
		JScrollPane scrollPane = new JScrollPane(sideColumn);
		
		scrollPane.setPreferredSize(new Dimension(400, 0));
		scrollPane.setBorder(BorderFactory.createEmptyBorder());
		
		scrollPane.setOpaque(false);
		scrollPane.getViewport().setOpaque(false);
		
		scrollPane.setVerticalScrollBarPolicy(
				JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		scrollPane.setHorizontalScrollBarPolicy(
				JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);
		
		root.add(buildBanner(), BorderLayout.NORTH);
		root.add(diagramCard, BorderLayout.CENTER);
		root.add(scrollPane, BorderLayout.EAST);
		
	}
	
	private JPanel buildBanner()
	{
		
		bannerText.setFont(Theme.sans(14.5f));
		
		JButton back = new JButton("Back to live view");
		back.setContentAreaFilled(false);
		back.setBorderPainted(false);
		back.setFocusPainted(false);
		back.setBorder(BorderFactory.createEmptyBorder());
		back.setFont(Theme.semibold(14.5f));
		back.setForeground(Theme.ACCENT);
		back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		back.addActionListener(e -> unpin());
		
		Card strip = new Card(new BorderLayout(16, 0), Theme.HIGHLIGHT,
				AppColor.LightBlue, Theme.CONTROL_RADIUS, 12);
		strip.add(bannerText, BorderLayout.CENTER);
		strip.add(back, BorderLayout.EAST);
		
		banner.setOpaque(false);
		banner.setBorder(BorderFactory.createEmptyBorder(0, 0, Theme.GAP, 0));
		banner.add(strip, BorderLayout.CENTER);
		banner.setVisible(false);
		return banner;
	}
	
	private static JCheckBox checkbox(String text, Consumer<Boolean> onChange)
	{
		JCheckBox box = new JCheckBox(text, true);
		box.setOpaque(false);
		box.setFocusPainted(false);
		box.setFont(Theme.sans(14f));
		box.addItemListener(e -> onChange.accept(box.isSelected()));
		return box;
	}
	
	/** A small bold heading over a list, for Known / Unknown. */
	private static JPanel column(String heading, JPanel list)
	{
		JLabel h = new JLabel(heading);
		h.setFont(Theme.semibold(14f));
		JPanel p = new JPanel(new BorderLayout(0, 6));
		p.setOpaque(false);
		p.add(h, BorderLayout.NORTH);
		p.add(list, BorderLayout.CENTER);
		return p;
	}
	
	private SimulationScenario shown()
	{
		return pinned != null ? pinned : scenario;
	}
	
	/**
	 * 
	 * Purpose: rebuilds diagram if scenario is changed or if user wants to
	 * reset current scenario
	 */
	public void refresh()
	{
		
		SimulationScenario scenario = shown();
		if (scenario == null)
		{
			return;
		}
		diagram = new FreeBodyDiagram(scenario);
		view.setDiagram(diagram);
		
		// For a practice question, hide the net force: net ÷ mass would give
		// away the answer
		boolean question = pinned != null;
		banner.setVisible(question);
		netBox.setEnabled(!question);
		view.setShowNet(!question && netBox.isSelected());
		
		buildForceTable();
		
		knownList.removeAll();
		for (Variable v : scenario.getKnowns())
		{
			addMono(knownList, String.format("%s = %.2f %s", v.getSymbol(),
					v.getValue(), v.getUnits()).trim());
		}
		unknownList.removeAll();
		for (Variable v : scenario.getUnknowns())
		{
			addMono(unknownList,
					v.getSymbol() + " (" + v.getName().toLowerCase() + ")");
		}
		equationList.removeAll();
		List<Equation> equations = scenario.getEquations();
		for (int i = 0; i < equations.size(); i++)
		{
			addMono(equationList,
					(i + 1) + ".  " + equations.get(i).getFormula());
		}
		root.revalidate();
		root.repaint();
	}
	
	/**
	 * Force | |F| | ∥ | ⊥ for an incline (components along and away from the
	 * surface), or Force | |F| | Fx | Fy otherwise. The last row is the net
	 * force.
	 */
	private void buildForceTable()
	{
		forceTable.removeAll();
		boolean slope = diagram.hasSurface();
		String[] headers = slope
				? new String[] { "Force", "|F| (N)", "∥ (N)", "⊥ (N)" }
				: new String[] { "Force", "|F| (N)", "Fx (N)", "Fy (N)" };
		
		int row = 0;
		for (int col = 0; col < headers.length; col++)
		{
			JLabel h = cell(headers[col], col, Theme.sans(13.5f),
					
					Theme.MUTED, Theme.BORDER);
			addCell(h, row, col);
		}
		row++;
		
		for (Force f : diagram.getForces())
		{
			addForceRow(row++, f.getLabel(), f.getVector(),
					Theme.forceColor(f.getType()), slope, false);
		}
		addForceRow(row, "Net", diagram.getNetForce(), Theme.TEXT, slope, true);
		
		String note = slope
				? "∥ is positive down the incline; ⊥ is positive away from the surface."
				: "Fx is positive to the right; Fy is positive up.";
		forceNote.setText(wrapNote(note));
		forceNote.setFont(Theme.sans(10f));
		
	}
	
	private void addForceRow(int row, String name, Vector2D v, Color color,
			boolean slope, boolean last)
	{
		double a = slope ? diagram.alongSlope(v) : v.getX();
		double b = slope ? diagram.awayFromSurface(v) : v.getY();
		Color line = last ? null : Theme.DIVIDER;
		String[] values = { name, num(v.magnitude()), num(a), num(b) };
		for (int col = 0; col < values.length; col++)
		{
			Font font = Theme.semibold(14f);
			
			addCell(cell(values[col], col, font, col == 0 ? color : Theme.TEXT,
					line), row, col);
		}
	}
	
	/** One table cell: right-aligned numbers, a thin line under each row. */
	private static JLabel cell(String text, int col, Font font, Color color,
			Color underline)
	{
		JLabel l = new JLabel(text,
				col == 0 ? SwingConstants.LEFT : SwingConstants.RIGHT);
		l.setFont(font);
		l.setForeground(color);
		l.setBorder(BorderFactory.createCompoundBorder(
				underline == null ? BorderFactory.createEmptyBorder()
						: BorderFactory.createMatteBorder(0, 0, 1, 0,
								underline),
				BorderFactory.createEmptyBorder(8, col == 0 ? 0 : 8, 8, 0)));
		return l;
	}
	
	private void addCell(JLabel label, int row, int col)
	{
		GridBagConstraints c = new GridBagConstraints();
		c.gridx = col;
		c.gridy = row;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.weightx = col == 0 ? 1.4 : 1;
		forceTable.add(label, c);
	}
	
	private static void addMono(JPanel list, String text)
	{
		JLabel l = new JLabel(text);
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		l.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
		list.add(l);
	}
	
	private static String wrapNote(String text)
	{
		return "<html><div style='width:300px'>" + text + "</div></html>";
	}
	
	/** One decimal, with a real minus sign instead of a hyphen. */
	private static String num(double d)
	{
		if (Math.abs(d) < 0.05)
		{
			d = 0; // avoid showing "-0.0"
		}
		return String.format("%.1f", d).replace('-', '−');
	}
	
	@Override
	public JPanel getPanel()
	{
		return root;
	}
	
	@Override
	public String getName()
	{
		return "Analyze";
	}
	
	public void showPinned(SimulationScenario questionScenario, String label)
	{
		pinned = questionScenario;
		
		bannerText.setText("<html>Showing <b>" + label + "</b> from Practice. "
				+ "The net force is hidden so it doesn't give away the answer.</html>");
		refresh();
	}
	
	/** Go back to following the live scenario (Explore's sliders). */
	private void unpin()
	{
		pinned = null;
		refresh();
	}
	
	@Override
	public void setScenario(SimulationScenario scenario)
	{
		this.scenario = scenario;
		pinned = null;
		refresh();
	}
	
	@Override
	public void activate()
	{
		refresh();
	}
	
	@Override
	public void deactivate()
	{
		pinned = null;
	}
	
	/**
	 * 
	 * Purpose: WidthTrackingPanel matches the scroll pane's width so the
	 * content fits beside the scrollbar
	 *
	 * WidthTrackingPanel IS-A JPanel
	 * WidthTrackingPanel is Scrollable
	 */
	private static class WidthTrackingPanel extends JPanel implements Scrollable
	{
		WidthTrackingPanel(LayoutManager layout)
		{
			super(layout);
		}
		
		@Override
		public boolean getScrollableTracksViewportWidth()
		{
			return true; // shrink to the visible width instead of overflowing
		}
		
		@Override
		public boolean getScrollableTracksViewportHeight()
		{
			return false; // let it be taller than the view, so it can scroll
		}
		
		@Override
		public Dimension getPreferredScrollableViewportSize()
		{
			return getPreferredSize();
		}
		
		@Override
		public int getScrollableUnitIncrement(Rectangle visible,
				int orientation, int direction)
		{
			return 16;
		}
		
		@Override
		public int getScrollableBlockIncrement(Rectangle visible,
				int orientation, int direction)
		{
			return visible.height;
		}
	}
}
