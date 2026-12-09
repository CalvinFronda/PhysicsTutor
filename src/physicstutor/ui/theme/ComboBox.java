/**
 * Lead Author(s):
 * 
 * @author calvin fronda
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
package physicstutor.ui.theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.plaf.basic.BasicComboBoxUI;

/**
 * Purpose: Dropdown component
 *
 * ComboBox IS-A BasicComboBoxUI
 */
public class ComboBox extends BasicComboBoxUI
{
	private final Color fill;
	private final Color outline;
	private final Color text;
	
	public ComboBox()
	{
		this.fill = Theme.HEADER_RAISED;
		this.outline = Theme.HEADER_BORDER;
		this.text = Theme.HEADER_TEXT;
	}
	
	@Override
	public void installUI(JComponent c)
	{
		super.installUI(c);
		c.setOpaque(false);
		c.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 2));
		c.setForeground(text);
		c.setBackground(fill);
		c.setFont(Theme.sans(14.5f));
	}
	
	/** The arrow on the right: a plain chevron instead of a beveled button. */
	@Override
	protected JButton createArrowButton()
	{
		JButton b = new JButton()
		{
			@Override
			protected void paintComponent(Graphics g)
			{
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
						RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(text);
				g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND,
						BasicStroke.JOIN_ROUND));
				int cx = getWidth() / 2;
				int cy = getHeight() / 2;
				g2.drawPolyline(new int[] { cx - 5, cx, cx + 5 },
						new int[] { cy - 2, cy + 3, cy - 2 }, 3);
				g2.dispose();
			}
		};
		b.setContentAreaFilled(false);
		b.setBorderPainted(false);
		b.setFocusPainted(false);
		b.setOpaque(false);
		return b;
	}
	
	@Override
	public void paint(Graphics g, JComponent c)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(fill);
		g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 12, 12);
		g2.setColor(outline);
		g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 12, 12);
		g2.dispose();
		super.paint(g, c);
	}
	
	/**
	 * Don't paint the default square selection box behind the current value.
	 */
	@Override
	public void paintCurrentValueBackground(Graphics g, Rectangle bounds,
			boolean hasFocus)
	{
		// background is painted in paint()
	}
	
	@Override
	public void paintCurrentValue(Graphics g, Rectangle bounds,
			boolean hasFocus)
	{
		ListCellRenderer<Object> renderer = comboBox.getRenderer();
		Component c = renderer.getListCellRendererComponent(listBox,
				comboBox.getSelectedItem(), -1, false, false);
		c.setFont(comboBox.getFont());
		c.setForeground(text);
		if (c instanceof JComponent jc)
		{
			jc.setOpaque(false);
		}
		currentValuePane.paintComponent(g, c, comboBox, bounds.x, bounds.y,
				bounds.width, bounds.height, false);
	}
	
	/** Roomier rows in the drop-down list. */
	@Override
	protected ListCellRenderer<Object> createRenderer()
	{
		return new DefaultListCellRenderer()
		{
			@Override
			public Component getListCellRendererComponent(JList<?> list,
					Object value, int index, boolean selected, boolean focused)
			{
				super.getListCellRendererComponent(list, value, index, selected,
						focused);
				setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
				setFont(Theme.sans(14.5f));
				if (index >= 0)
				{
					setBackground(selected ? Theme.HIGHLIGHT : Theme.SURFACE);
					setForeground(Theme.TEXT);
				}
				return this;
			}
		};
	}
}
