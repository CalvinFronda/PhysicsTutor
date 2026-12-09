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

import java.awt.Color;
import java.awt.Font;

import javax.swing.UIManager;

import physicstutor.physics.ForceType;

/**
 * Purpose: Theme manages the color and font the app uses
 *
 */
public class Theme
{
	private Theme()
	{
	}
	
	// ---------- Colors ----------
	
	public static final Color PAGE = AppColor.OffWhite; // off-white for app
															// background
	public static final Color SURFACE = Color.WHITE; // cards
	public static final Color CANVAS = Color.WHITE; // drawing areas
	public static final Color BORDER = AppColor.LightGray; // card outlines
	public static final Color DIVIDER = Color.GRAY; // table rows
	public static final Color CONTROL_BORDER = Color.GRAY;
	public static final Color INPUT_BORDER = Color.GRAY;
	
	public static final Color TEXT = Color.BLACK;
	public static final Color MUTED = AppColor.DarkGray; // labels, captions
	
	public static final Color ACCENT = AppColor.Blue; // primary buttons,
															// sliders
	public static final Color ACCENT_DARK = AppColor.DarkBlue;
	// highlighted equation
	public static final Color HIGHLIGHT = AppColor.LightPurple;
	// given-value chips, hints
	public static final Color CHIP = AppColor.LightWhite;
	
	public static final Color HEADER = Color.BLACK; // top bar
	public static final Color HEADER_RAISED = AppColor.DarkerGray;
	public static final Color HEADER_BORDER = AppColor.DarkGray;
	public static final Color HEADER_TEXT = AppColor.LightWhite;
	public static final Color HEADER_MUTED = AppColor.LightGray;
	
	public static final Color CORRECT_BG = AppColor.MintGreen;
	public static final Color CORRECT_BORDER = AppColor.DarkMintGreen;
	public static final Color CORRECT_TEXT = AppColor.DarkGreen;
	public static final Color CORRECT_LABEL = AppColor.LigherDarkGreen;
	public static final Color WRONG_BG = AppColor.LightestOrange;
	public static final Color WRONG_BORDER = AppColor.LightOrange;
	public static final Color WRONG_TEXT = AppColor.Maroon;
	
	public static final Color RAMP_FILL = AppColor.LighterGray;
	public static final Color RAMP_EDGE = AppColor.DarkGray;
	public static final Color GROUND = AppColor.DarkGray;
	public static final Color GUIDE = AppColor.LightGray; // dashed lines
	public static final Color NET_FORCE = AppColor.SlateGray;
	
	/**
	 * One color per kind of force, used by the diagram arrows AND the force
	 * table.
	 */
	public static Color forceColor(ForceType type)
	{
		return switch (type)
		{
			case GRAVITY -> AppColor.Blue; // blue
			case NORMAL -> AppColor.Orange; // orange
			case FRICTION -> AppColor.SlateGray; // slate
			case TENSION -> AppColor.Purple; // purple
			case APPLIED -> AppColor.Green; // green
		};
	}
	
	// ---------- Spacing ----------
	
	public static final int RADIUS = 10; // card corners
	public static final int CONTROL_RADIUS = 8;
	public static final int GAP = 16; // space between cards
	public static final int PAD = 20; // space inside cards
	
	// ---------- Fonts ----------
	
	private static final Font SANS = new Font(Font.SANS_SERIF, Font.PLAIN, 16);
	
	private static final Font SANS_MEDIUM = new Font(Font.SANS_SERIF, Font.BOLD,
			16);
	private static final Font SANS_SEMIBOLD = new Font(Font.SANS_SERIF,
			Font.BOLD, 16);
	
	public static Font sans(float size)
	{
		return SANS.deriveFont(size);
	}
	
	public static Font medium(float size)
	{
		return SANS_MEDIUM.deriveFont(size);
	}
	
	public static Font semibold(float size)
	{
		return SANS_SEMIBOLD.deriveFont(size);
	}
	
	/**
	 * 
	 * Purpose: Gets called at startup, before building any windows.
	 * Uses the cross-platform look and feel so the app looks the same on any
	 * OS's, and sets the default font and background for plain Swing
	 * components.
	 * 
	 */
	public static void install()
	{
		try
		{
			UIManager.setLookAndFeel(
					UIManager.getCrossPlatformLookAndFeelClassName());
		}
		catch (Exception ignored)
		{
			// keep the default look and feel
		}
		
		Font body = sans(14f);
		for (String key : new String[] { "Label.font", "Button.font",
				"CheckBox.font", "ComboBox.font", "TextField.font",
				"Table.font", "TableHeader.font", "List.font", "ToolTip.font",
				"Slider.font" })
		{
			UIManager.put(key, body);
		}
		UIManager.put("Panel.background", PAGE);
		UIManager.put("Label.foreground", TEXT);
		UIManager.put("CheckBox.background", SURFACE);
		UIManager.put("Slider.background", SURFACE);
		UIManager.put("ScrollPane.background", PAGE);
		UIManager.put("Viewport.background", PAGE);
		UIManager.put("Button.focus", new Color(0, 0, 0, 0));
	}
	
	
	
}
