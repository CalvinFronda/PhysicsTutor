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
 *         Version: 2026-12-08
 */
package physicstutor.ui.theme;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JLabel;

/**
 * Purpose: Pill is displays text in a styled container
 *
 * Pill IS-A JLabel
 * 
 */
public class Pill extends JLabel
{
	private Color fill;
	private Color outline;
	private final int radius;
	
	public Pill(String text, Color fill, Color outline, int radius, int padY,
			int padX)
	{
		super(text);
		this.fill = fill;
		this.outline = outline;
		this.radius = radius;
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder(padY, padX, padY, padX));
	}
	
	/** A small gray chip in monospace, e.g. "m = 5.0 kg". */
	public static Pill chip(String text)
	{
		Pill p = new Pill(text, Theme.CHIP, null, 6, 5, 10);
		p.setFont(Theme.sans(13.5f));
		return p;
	}
	
	/** A full-width message box, e.g. a hint or the answer feedback. */
	public static Pill callout(String text, Color fill, Color outline,
			Color textColor)
	{
		Pill p = new Pill(text, fill, outline, Theme.CONTROL_RADIUS, 12, 14);
		p.setForeground(textColor);
		p.setFont(Theme.sans(14f));
		return p;
	}
	
	/** Change the colors, e.g. to switch feedback between correct and wrong. */
	public void setColors(Color fill, Color outline, Color textColor)
	{
		this.fill = fill;
		this.outline = outline;
		setForeground(textColor);
		repaint();
	}
	
	@Override
	protected void paintComponent(Graphics g)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
		if (fill != null)
		{
			g2.setColor(fill);
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius * 2,
					radius * 2);
		}
		if (outline != null)
		{
			g2.setColor(outline);
			g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius * 2,
					radius * 2);
		}
		g2.dispose();
		super.paintComponent(g);
	}
}
