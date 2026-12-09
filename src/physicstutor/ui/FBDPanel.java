/**
 * Lead Author(s):
 * 
 * @author calvinfronda; student ID
 *
 *         References:
 *         Morelli, R., & Walde, R. (2016).
 *         Java, Java, Java: Object-Oriented Problem Solving
 *         https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
 *
 *         Oracle
 *         AffineTransform
 *         https://docs.oracle.com/javase/8/docs/api/java/awt/geom/AffineTransform.html
 * 
 *         Version: 2026-11-10
 */
package physicstutor.ui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;


import physicstutor.learning.FreeBodyDiagram;
import physicstutor.physics.Force;
import physicstutor.physics.Vector2D;
import physicstutor.ui.theme.Theme;

/**
 * Purpose: The FBDPanel draws a FreeBodyDiagram: a box with one arrow pointing
 * to where the force is acting.
 * 
 * FBDPanel is-a JPanel
 */
public class FBDPanel extends JPanel
{
	private static final double HEAD_LENGTH = 12;
	private FreeBodyDiagram diagram;
	private boolean showLabels = true;
	private boolean showNet = true;
	
	public FBDPanel()
	{
		setPreferredSize(new Dimension(420, 420));
		setBackground(Color.WHITE);
	}
	
	public void setDiagram(FreeBodyDiagram diagram)
	{
		this.diagram = diagram;
		repaint();
	}
	
	public void setShowLabels(boolean show)
	{
		this.showLabels = show;
		repaint();
	}
	
	public void setShowNet(boolean show)
	{
		this.showNet = show;
		repaint();
	}
	
	@Override
	protected void paintComponent(Graphics g)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
				RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		
		g2.setColor(Theme.CANVAS);
		g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
		
		int cx = getWidth() / 2;
		int cy = getHeight() / 2 - 10;
		
		if (diagram == null || diagram.getForces().isEmpty())
		{
			g2.setColor(Theme.MUTED);
			g2.drawString("No forces to show", cx - 50, cy);
			g2.dispose();
			return;
		}
		
		// The longest arrow fills ~38% of the smaller panel dimension.
		double maxLen = Math.min(getWidth(), getHeight()) * 0.38;
		double pixelsPerNewton = maxLen
				/ Math.max(diagram.getMaxMagnitude(), 1e-9);
		
		drawObject(g2, cx, cy);
		
		g2.setFont(Theme.semibold(15f));
		for (Force f : diagram.getForces())
		{
			if (f.getMagnitude() < 1e-6)
			{
				continue;
			}
			Color color = Theme.forceColor(f.getType());
			Vector2D scaled = f.getVector().scale(pixelsPerNewton);
			drawArrow(g2, cx, cy, scaled, color, new BasicStroke(3.5f), 0);
			if (showLabels)
			{
				drawLabel(g2, cx, cy, scaled, String.format("%s = %.1f N",
						symbol(f.getLabel()), f.getMagnitude()), color);
			}
		}
		
		// Net force as a dashed gray arrow. With only one force, the net force
		// IS that force, so a second arrow would sit right on top of it.
		Vector2D net = diagram.getNetForce();
		if (showNet && diagram.getForces().size() > 1 && net.magnitude() > 1e-6)
		{
			Stroke dashed = new BasicStroke(2.5f, BasicStroke.CAP_BUTT,
					BasicStroke.JOIN_MITER, 10f, new float[] { 5f, 4f }, 0f);
			Vector2D scaled = net.scale(pixelsPerNewton);
			drawArrow(g2, cx, cy, scaled, Theme.NET_FORCE, dashed, 20);
			if (showLabels)
			{
				g2.setFont(Theme.sans(14f));
				drawLabel(g2, cx, cy, scaled,
						String.format("F net = %.1f N", net.magnitude()),
						Theme.NET_FORCE);
			}
		}
		
		// Caption
		g2.setFont(Theme.sans(13f));
		g2.setColor(Theme.MUTED);
		String caption = "Arrow length is proportional to magnitude."
				+ (diagram.hasSurface() ? " Dashed line = incline surface."
						: "");
		g2.drawString(caption, 16, getHeight() - 14);
		
		g2.dispose();
	}
	
	/** The object, plus the dashed surface line if it rests on one. */
	private void drawObject(Graphics2D g2, int cx, int cy)
	{
		Graphics2D o = (Graphics2D) g2.create();
		o.translate(cx, cy);
		int w = 36;
		int h = 22;
		if (diagram.hasSurface())
		{
			o.rotate(-diagram.getSurfaceAngle()); // screen y points down, so
													// negate to tilt up-right
			o.setColor(Theme.GUIDE);
			o.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT,
					BasicStroke.JOIN_MITER, 10f, new float[] { 6f, 6f }, 0f));
			int len = getWidth() + getHeight();
			o.drawLine(-len, h / 2, len, h / 2); // runs along the bottom of the
													// block
		}
		o.setStroke(new BasicStroke(1.5f));
		RoundRectangle2D box = new RoundRectangle2D.Double(-w / 2.0, -h / 2.0,
				w, h, 4, 4);
		o.setColor(Theme.RAMP_FILL);
		o.fill(box);
		o.setColor(Theme.TEXT);
		o.draw(box);
		o.dispose();
	}
	
	/**
	 * Draws an arrow from (cx, cy). Physics y points up, screen y points down,
	 * so y is flipped.
	 */
	private void drawArrow(Graphics2D g2, int cx, int cy, Vector2D v,
			Color color, Stroke stroke, double startGap)
	{
		double ex = cx + v.getX();
		double ey = cy - v.getY();
		double angle = Math.atan2(ey - cy, ex - cx);
		double length = Math.hypot(ex - cx, ey - cy);
		
		// Stop the line where the arrowhead begins so it doesn't poke through
		// the tip
		double sx = cx + Math.cos(angle) * startGap;
		double sy = cy + Math.sin(angle) * startGap;
		double lineEnd = Math.max(startGap, length - HEAD_LENGTH);
		double lx = cx + Math.cos(angle) * lineEnd;
		double ly = cy + Math.sin(angle) * lineEnd;
		
		g2.setColor(color);
		g2.setStroke(stroke);
		g2.draw(new Line2D.Double(sx, sy, lx, ly));
		
		Path2D head = new Path2D.Double();
		head.moveTo(0, 0);
		head.lineTo(-HEAD_LENGTH, -6);
		head.lineTo(-HEAD_LENGTH, 6);
		head.closePath();
		AffineTransform at = AffineTransform.getTranslateInstance(ex, ey);
		at.rotate(angle);
		g2.fill(at.createTransformedShape(head));
	}
	
	private void drawLabel(Graphics2D g2, int cx, int cy, Vector2D v,
			String text, Color color)
	{
		Vector2D dir = v.normalize();
		int tipX = (int) (cx + v.getX() + dir.getX() * 14);
		int tipY = (int) (cy - v.getY() - dir.getY() * 14);
		int w = g2.getFontMetrics().stringWidth(text);
		
		// Left-pointing arrows get right-aligned text, right-pointing get
		// left-aligned
		int x = dir.getX() < -0.3 ? tipX - w
				: dir.getX() > 0.3 ? tipX : tipX - w / 2;
		int y = tipY + 5 + (dir.getY() < -0.3 ? 10 : 0);
		x = Math.max(8, Math.min(x, getWidth() - w - 8));
		
		g2.setColor(color);
		g2.drawString(text, x, y);
	}
	
	private static String symbol(String label)
	{
		int open = label.indexOf('(');
		int close = label.indexOf(')', open + 1);
		return open >= 0 && close > open ? label.substring(open + 1, close)
				: label;
	}
	
}
