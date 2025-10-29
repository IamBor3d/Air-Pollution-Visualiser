import uk.me.jstott.jcoord.LatLng;
import uk.me.jstott.jcoord.OSRef;

/**
 * Converts easting and northing to longitude and latitude
 * @author Aaman Ali
 * @version 18/03/2025
 */
public class CoordinateConverter {

    /**
     * Convert a given easting and northing
     * to longitude and latitude
     * @param easting The easting of the location
     * @param northing The northing of the location
     * @return An array holding both long and lat values
     */
    public static double[] convertToLonLaT(double easting, double northing) {
        OSRef osRef = new OSRef(easting,northing);
        LatLng latlon = osRef.toLatLng();
        return new double[]{latlon.getLatitude(), latlon.getLongitude()};

    }

}
