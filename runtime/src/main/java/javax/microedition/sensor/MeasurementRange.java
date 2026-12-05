package javax.microedition.sensor;
public final class MeasurementRange {
    private final double minimum,maximum;
    public MeasurementRange(double minimum,double maximum){this.minimum=minimum;this.maximum=maximum;}
    public double getSmallestValue(){return minimum;}
    public double getLargestValue(){return maximum;}
}
