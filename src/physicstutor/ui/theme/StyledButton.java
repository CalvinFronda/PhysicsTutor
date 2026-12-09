/**
 * Lead Author(s):
 * 
 * @author calvinfronda;
 *
 *         References:
 *         Morelli, R., & Walde, R. (2016).
 *         Java, Java, Java: Object-Oriented Problem Solving
 *         https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
 *
 *         <<Add more references here>>
 * 		
 *         Version: 2026-12-08
 */
package physicstutor.ui.theme;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * Purpose: Custom button
 *
 * StyledButton IS-A JButton
 */
public class StyledButton extends JButton
{
	public enum Kind
	{
		PRIMARY, // blue, white text: Check, Play/Pause
		SECONDARY, // white with a gray outline: Reset, Step, Hint
		DARK // near-black, white text: Next question
	}
	
	private final Kind kind;
	
	public StyledButton(String text, Kind kind)
	{
		super(text);
		this.kind = kind;
		setContentAreaFilled(false);
		setBorderPainted(false);
		setFocusPainted(false);
		setOpaque(false);
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
		setFont(kind == Kind.SECONDARY ? Theme.sans(14.5f)
				: Theme.semibold(14.5f));
		setForeground(kind == Kind.SECONDARY ? Theme.TEXT : Color.WHITE);
	}
	
	/**
	 * All buttons are 44 px tall, like the mockups (a comfortable click
	 * target).
	 */
	@Override
	public Dimension getPreferredSize()
	{
		Dimension d = super.getPreferredSize();
		return new Dimension(d.width, 44);
	}
	
	/**
	 * Layouts like BoxLayout use the maximum size, so pin it to the preferred
	 * size.
	 */
	@Override
	public Dimension getMaximumSize()
	{
		return getPreferredSize();
	}
	
	@Override
	protected void paintComponent(Graphics g)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
		int arc = Theme.CONTROL_RADIUS * 2;
		int w = getWidth() - 1;
		int h = getHeight() - 1;
		
		Color fill = switch (kind)
		{
			case PRIMARY -> Theme.ACCENT;
			case SECONDARY -> Theme.SURFACE;
			case DARK -> Theme.TEXT;
		};
		if (!isEnabled())
		{
			fill = kind == Kind.SECONDARY ? Theme.PAGE : fill.brighter();
		}
		else if (getModel().isPressed())
		{
			fill = kind == Kind.SECONDARY ? Theme.DIVIDER : fill.darker();
		}
		else if (getModel().isRollover())
		{
			fill = kind == Kind.SECONDARY ? Theme.PAGE
					: blend(fill, Color.BLACK, 0.12);
		}
		
		g2.setColor(fill);
		g2.fillRoundRect(0, 0, w, h, arc, arc);
		if (kind == Kind.SECONDARY)
		{
			g2.setColor(Theme.CONTROL_BORDER);
			g2.drawRoundRect(0, 0, w, h, arc, arc);
		}
		g2.dispose();
		
		setForeground(!isEnabled() ? Theme.MUTED
				: kind == Kind.SECONDARY ? Theme.TEXT : Color.WHITE);
		super.paintComponent(g);
	}
	
	private static Color blend(Color a, Color b, double t)
	{
		return new Color((int) (a.getRed() * (1 - t) + b.getRed() * t),
				(int) (a.getGreen() * (1 - t) + b.getGreen() * t),
				(int) (a.getBlue() * (1 - t) + b.getBlue() * t));
	}
}
