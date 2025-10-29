import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Receive daily air quality information from external API
 * --API USED OpenWeatherMap--
 * <a href="https://openweathermap.org/api/air-pollution">...</a>
 * Once series of requests is fulfilled, cache must be cleared
 * @author Aaman Ali
 * @version 18/03/2025
 */
public class AirQualityAPIHandler {

    private String pollutant;
    private final String metric = "daily air quality";
    private final String units = "ug m-3";
    private DataSet dataSet;

    private static HashMap<String,String> pollutantDict = new HashMap<>(Map.of(
            "NO2","no2",
            "pm2.5","pm2_5",
            "pm10","pm10"));

    //Cache to save on api calls
    private HashMap<PositionReference,Double> cache;

    public AirQualityAPIHandler()
    {
        cache = new HashMap<>();
        dataSet = new DataSet(null,null,metric,units);

    }

    public void setPollutant(String targetPollutant)
    {
        pollutant = pollutantDict.get(targetPollutant);
        dataSet.setPollutant(targetPollutant);
    }

    /**
     * Being a request to the API
     * @param easting The easting of the desired location
     * @param northing The northing of the desired location
     */
    public void startRequest(int easting, int northing)
    {
        Double value = 0.0;

        PositionReference positionReference = new PositionReference(easting,northing);
        //Check if request is in cache
        if (cache.containsKey(positionReference))
        {
            value = cache.get(positionReference);
        }
        else
        {
            //Api required that location is in longitude and latitude
            double[] latlon = CoordinateConverter.convertToLonLaT(easting,northing);
            String JSONString = sendRequest(latlon[0],latlon[1]);
            value = parseData(JSONString);
            cache.put(positionReference, value);
        }
        DataPoint dp = new DataPoint(-1,easting,northing,value);
        dataSet.addData(dp);
    }

    /**
     * Send a request to the API with the right location specified
     * @param lat The latitude of the location
     * @param lon The longitude of the Location
     * @return The JSON String returned by the API
     */
    private String sendRequest(double lat, double lon)
    {
        String resource = "http://api.openweathermap.org/data/2.5/air_pollution?lat="+lat+"&lon="+lon+"&appid=47fc62f3d3cc1ada704eb1557a42dc60";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(resource)).build();

        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return response.body();

    }

    /**
     * Parse a JSON string into the correct data
     * @param response The JSON String
     * @return The value of the required pollutant
     */
    private Double parseData(String response) {
        if (response == null)
        {
            System.out.println("No data received");
            return null;
        }
        JSONObject obj = new JSONObject(response);
        System.out.println(obj.toString());
        JSONArray list = obj.getJSONArray("list");
        JSONObject components = list.getJSONObject(0);
        JSONObject pollutantValues = components.getJSONObject("components");
        return pollutantValues.getDouble(pollutant);
    }

    /**
     * Clears the cache at the end of a request
     * Should be called once the request is over
     */
    public void clearCache()
    {
        cache.clear();
    }

    public DataSet getDataSet()
    {
        return dataSet;
    }
}
