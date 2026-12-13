/**
 * Lead Author(s):
 * 
 * @author calvinfronda
 *
 *         References:
 *         Morelli, R., & Walde, R. (2016).
 *         Java, Java, Java: Object-Oriented Problem Solving
 *         https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
 *
 *         <<Add more references here>>
 * 		
 *         Version: 2026-11-24
 */
package physicstutor.simulation;

import java.util.List;
import java.util.Random;

import physicstutor.learning.Question;
import physicstutor.physics.Force;
import physicstutor.physics.ForceType;
import physicstutor.physics.Particle;
import physicstutor.physics.Vector2D;

/**
 * Purpose: Projectile Motion scenario. Manages forces acting on an object
 * traveling on an x and y axis
 *
 * ProjectileMotion is-a SimulationScenario
 * 
 */
public class ProjectileMotion extends SimulationScenario
{
	// Knowns (adjustable)
	private final Variable mass = new Variable("Mass", "m", "kg", 0.5, 0.1, 5.0,
			true);
	private final Variable speed = new Variable("Launch speed", "v₀", "m/s",
			15.0, 5.0, 30.0, true);
	private final Variable angle = new Variable("Launch angle", "θ", "°", 45.0,
			5.0, 85.0, true);
	private final Variable height = new Variable("Launch height", "h", "m", 0.0,
			0.0, 20.0, true);
	private final Variable gravity = new Variable("Gravity", "g", "m/s²", 9.81,
			1.62, 24.79, true);
	
	// Unknowns (calculated)
	private final Variable range = new Variable("Range", "R", "m", 0, 0, 1e6,
			false);
	private final Variable maxHeight = new Variable("Maximum height", "H", "m",
			0, 0, 1e6, false);
	private final Variable flightTime = new Variable("Time of flight", "T", "s",
			0, 0, 1e6, false);
	
	private final Random random = new Random();
	private boolean landed = false;
	
	public ProjectileMotion()
	{
		super("Projectile Motion");
		variables.addAll(List.of(mass, speed, angle, height, gravity, range,
				maxHeight, flightTime));
		reset();
	}
	
	// ---------- Physics ----------
	
	private double theta()
	{
		return Math.toRadians(angle.getValue());
	}
	
	/** Horizontal velocity, constant for the whole flight: v₀ cos θ. */
	public double getHorizontalVelocity()
	{
		return speed.getValue() * Math.cos(theta());
	}
	
	/** Starting vertical velocity: v₀ sin θ. */
	public double getInitialVerticalVelocity()
	{
		return speed.getValue() * Math.sin(theta());
	}
	
	/** Time until y = 0: solves h + vy·t − ½g·t² = 0 for the positive t. */
	public double getFlightTime()
	{
		double vy = getInitialVerticalVelocity();
		double g = gravity.getValue();
		return (vy + Math.sqrt(vy * vy + 2 * g * height.getValue())) / g;
	}
	
	/** Highest point: h + vy² / 2g. */
	public double getMaxHeight()
	{
		double vy = getInitialVerticalVelocity();
		return height.getValue() + vy * vy / (2 * gravity.getValue());
	}
	
	/** Horizontal distance when it lands: vx · T. */
	public double getRange()
	{
		return getHorizontalVelocity() * getFlightTime();
	}
	
	/** Exact position at time t (used to draw the predicted path). */
	public Vector2D positionAt(double t)
	{
		double x = getHorizontalVelocity() * t;
		double y = height.getValue() + getInitialVerticalVelocity() * t
				- 0.5 * gravity.getValue() * t * t;
		return new Vector2D(x, y);
	}
	
	public double getLaunchHeight()
	{
		return height.getValue();
	}
	
	@Override
	public boolean hasLanded()
	{
		return landed;
	}
	
	private void recompute()
	{
		object.setMass(mass.getValue());
		range.setValue(getRange());
		maxHeight.setValue(getMaxHeight());
		flightTime.setValue(getFlightTime());
	}
	
	// ---------- SimulationScenario ----------
	
	@Override
	public List<Force> getForces()
	{
		double weight = mass.getValue() * gravity.getValue();
		return List.of(new Force("Weight (mg)", new Vector2D(0, -weight),
				ForceType.GRAVITY));
	}
	
	@Override
	public List<Equation> getEquations()
	{
		return List.of(
				new Equation("Horizontal velocity", "vₓ = v₀·cos θ",
						List.of(speed, angle), this::getHorizontalVelocity),
				new Equation("Time of flight",
						"T = (v₀ sin θ + √((v₀ sin θ)² + 2gh)) / g",
						List.of(speed, angle, height, gravity),
						this::getFlightTime),
				new Equation("Maximum height", "H = h + (v₀ sin θ)² / 2g",
						List.of(speed, angle, height, gravity),
						this::getMaxHeight),
				new Equation("Range", "R = vₓ·T", List.of(speed, angle),
						this::getRange));
	}
	
	@Override
	public void update(double dt)
	{
		if (landed)
		{
			return;
		}
		object.clearForces();
		for (Force f : getForces())
		{
			object.applyForce(f);
		}
		object.update(dt);
		
		// Stop on the ground instead of falling through it
		if (object.getPosition().getY() <= 0)
		{
			object.setPosition(new Vector2D(object.getPosition().getX(), 0));
			object.setVelocity(Vector2D.ZERO);
			landed = true;
		}
	}
	
	/**
	 * Back to the launch point with the launch velocity for the current knowns.
	 */
	@Override
	public void reset()
	{
		object = new Particle(mass.getValue(),
				new Vector2D(0, height.getValue()));
		object.setVelocity(new Vector2D(getHorizontalVelocity(),
				getInitialVerticalVelocity()));
		landed = false;
		recompute();
	}
	
	@Override
	protected SimulationScenario createFresh()
	{
		return new ProjectileMotion();
	}
	
	@Override
	public Question generateQuestion()
	{
		speed.randomize(random);
		angle.randomize(random);
		height.randomize(random);
		reset();
		
		String prompt = String.format(
				"A ball is launched at %.1f m/s, %.1f° above horizontal, from a height of %.1f m. "
						+ "Ignoring air resistance (g = %.2f m/s²), how far does it travel horizontally before landing?",
				speed.getValue(), angle.getValue(), height.getValue(),
				gravity.getValue());
		
		String solution = String.format(
				"vₓ = %.2f m/s, T = %.2f s, so R = vₓ·T = %.2f m",
				getHorizontalVelocity(), getFlightTime(), getRange());
		
		return new Question(prompt, getRange(), "m", 0.02, List.of(
				"Split the launch velocity into vₓ = v₀ cos θ and vᵧ = v₀ sin θ.",
				"Find the time of flight from the vertical motion: h + vᵧ·t − ½g·t² = 0.",
				"Horizontal speed never changes, so R = vₓ·T."), solution,
				getEquations().get(3));
	}
	
}
