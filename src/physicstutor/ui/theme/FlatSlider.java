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
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

import javax.swing.JComponent;
import javax.swing.JSlider;
import javax.swing.plaf.basic.BasicSliderUI;

/**
 * Purpose: FlatSlider is a customer slider component
 *
 * FlatSlider IS-A BasicSliderUI
 */
public class FlatSlider extends BasicSliderUI
{
	private static final int TRACK = 6;
	private static final int KNOB = 18;
	
	public FlatSlider(JSlider slider)
	{
		super(slider);
	}
	
	@Override
	protected Dimension getThumbSize()
	{
		return new Dimension(KNOB, KNOB);
	}
	
	@Override
	public void paint(Graphics g, JComponent c)
	{
		((Graphics2D) g).setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
		super.paint(g, c);
	}
	
	@Override
	public void paintTrack(Graphics g)
	{
		Graphics2D g2 = (Graphics2D) g;
		Rectangle t = trackRect;
		int y = t.y + t.height / 2 - TRACK / 2;
		
		g2.setColor(AppColor.LighterGray);
		g2.fillRoundRect(t.x, y, t.width, TRACK, TRACK, TRACK);
		
		// Filled part, from the left end to the knob
		int knobCenter = thumbRect.x + thumbRect.width / 2;
		g2.setColor(slider.isEnabled() ? Theme.ACCENT : Theme.CONTROL_BORDER);
		g2.fillRoundRect(t.x, y, Math.max(0, knobCenter - t.x), TRACK, TRACK,
				TRACK);
	}
	
	@Override
	public void paintThumb(Graphics g)
	{
		Graphics2D g2 = (Graphics2D) g;
		Rectangle r = thumbRect;
		int size = KNOB;
		int x = r.x + (r.width - size) / 2;
		int y = r.y + (r.height - size) / 2;
		g2.setColor(slider.isEnabled() ? Theme.ACCENT : Theme.CONTROL_BORDER);
		g2.fillOval(x, y, size, size);
		g2.setColor(Color.WHITE);
		g2.fillOval(x + 5, y + 5, size - 10, size - 10);
	}
	
	@Override
	public void paintFocus(Graphics g)
	{
		// no dotted focus box
	}
}
