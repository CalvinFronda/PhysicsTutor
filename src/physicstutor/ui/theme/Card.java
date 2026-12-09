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
 *         Version: 2026-12-07
 */
package physicstutor.ui.theme;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Purpose: Card is a UI component used to display different components
 * using the same designs
 * Card IS-A JPanel
 */
public class Card extends JPanel
{
	private final Color fill;
	private final Color outline;
	private final int radius;
	
	/** A standard white card with the usual padding. */
	public Card(LayoutManager layout)
	{
		this(layout, Theme.SURFACE, Theme.BORDER, Theme.RADIUS, Theme.PAD);
	}
	
	/**
	 * A custom card: any fill, outline (null for none), corner radius and
	 * padding.
	 */
	
	/**
	 * 
	 * Purpose: A custom card: any fill, outline (null for none), corner radius and
	 * padding.
	 * @param LayoutManger layout 
	 * @param Color fill
	 * @param Color outline
	 * @param int radius
	 * @param int padding
	 */
	public Card(LayoutManager layout, Color fill, Color outline, int radius,
			int padding)
	{
		super(layout);
		this.fill = fill;
		this.outline = outline;
		this.radius = radius;
		setOpaque(false); // for painting our own rounded background
		setBorder(BorderFactory.createEmptyBorder(padding, padding, padding,
				padding));
	}
	
	/**
	 * 
	 * Purpose: A card with a small uppercase title (like "LIVE VALUES") above
	 * its
	 * content.
	 * 
	 * @param String     title
	 * @param JComponent body
	 * @return Card
	 */
	public static Card titled(String title, JComponent body)
	{
		Card card = new Card(new BorderLayout(0, 12));
		card.add(sectionTitle(title), BorderLayout.NORTH);
		card.add(body, BorderLayout.CENTER);
		return card;
	}
	
	/**
	 * 
	 * Purpose: The small, gray, uppercase heading used at the top of each card.
	 * 
	 * @param text
	 * @return
	 */
	public static JLabel sectionTitle(String text)
	{
		JLabel label = new JLabel(text.toUpperCase());
		label.setFont(Theme.semibold(12.5f));
		label.setForeground(Theme.MUTED);
		return label;
	}
	
	@Override
	protected void paintComponent(Graphics g)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
		int w = getWidth() - 1;
		int h = getHeight() - 1;
		if (fill != null)
		{
			g2.setColor(fill);
			g2.fillRoundRect(0, 0, w, h, radius * 2, radius * 2);
		}
		if (outline != null)
		{
			g2.setColor(outline);
			g2.drawRoundRect(0, 0, w, h, radius * 2, radius * 2);
		}
		g2.dispose();
		super.paintComponent(g);
	}
}
