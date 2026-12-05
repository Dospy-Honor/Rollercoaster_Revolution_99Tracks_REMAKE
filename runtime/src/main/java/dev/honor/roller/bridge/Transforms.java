package dev.honor.roller.bridge;

/** MIDP Sprite transforms, represented as Java2D-order affine coefficients. */
public final class Transforms {
    private Transforms() {}
    public static boolean swapsAxes(int transform) { return (transform & 4) != 0; }
    public static double[] matrix(int t, int w, int h) {
        switch (t) {
            case 0: return new double[]{1,0,0,1,0,0};
            case 1: return new double[]{1,0,0,-1,0,h};
            case 2: return new double[]{-1,0,0,1,w,0};
            case 3: return new double[]{-1,0,0,-1,w,h};
            case 4: return new double[]{0,1,1,0,0,0};
            case 5: return new double[]{0,1,-1,0,h,0};
            case 6: return new double[]{0,-1,1,0,0,w};
            case 7: return new double[]{0,-1,-1,0,h,w};
            default: throw new IllegalArgumentException("transform " + t);
        }
    }
}
