package chromiummod;

/** java.awt.geom.Point2D.Float, as much as Ponder's gradients need. */
public class Point2D {
	public static class Float extends Point2D {
		public final float x;
		public final float y;

		public Float(float x, float y) {
			this.x = x;
			this.y = y;
		}

		@Override
		public double getX() {
			return this.x;
		}

		@Override
		public double getY() {
			return this.y;
		}
	}

	public double getX() {
		return 0;
	}

	public double getY() {
		return 0;
	}
}
