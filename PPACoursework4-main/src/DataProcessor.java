import javafx.scene.paint.Color;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * The DataProcessor class is responsible for loading the air pollution data.
 * It loads, processes, calculates and manages the pollution maps/graphs.
 *
 * @author Kasthury Aruleesan
 * @version 1.0 (03/2025)
 */
public class DataProcessor {
    private DataSet dataSet; // Store loaded dataSet with pollution data
    private String selectedPollutant;
    private String selectedYear;

    // Handles API requests for real time data
    private static final AirQualityAPIHandler API_HANDLER = new AirQualityAPIHandler();

    // Geographical/Canvas constants
    private static final int MIN_EASTING = 510394;
    private static final int MAX_EASTING = 553297;
    private static final int MIN_NORTHING = 168504;
    private static final int MAX_NORTHING = 193305;
    private static final int CANVAS_WIDTH = 1781;
    private static final int CANVAS_HEIGHT = 1100;
    private static final int EASTING_RANGE = MAX_EASTING - MIN_EASTING;
    private static final int NORTHING_RANGE = MAX_NORTHING - MIN_NORTHING;

    // Constants rounded due to format of csv files
    private static final int MIN_EASTING_ROUNDED = (MIN_EASTING + (1000 - (MIN_EASTING % 1000)) - 500);
    private static final int MAX_EASTING_ROUNDED = (MAX_EASTING + (1000 - (MAX_EASTING % 1000)) - 500);
    private static final int MIN_NORTHING_ROUNDED = (MIN_NORTHING + (1000 - (MIN_NORTHING % 1000)) - 500);
    private static final int MAX_NORTHING_ROUNDED = (MAX_NORTHING + (1000 - (MAX_NORTHING % 1000)) - 500);

    private final HashMap<PositionReference, Double> pollutionMap;

    /**
     * Constructor - initialises the pollution map (empty)
     */
    public DataProcessor()
    {
        pollutionMap = new HashMap<>();
    }

    /**
     * Returns the currently loaded dataset.
     *
     * @return The DataSet object containing the current dataset or null if no dataset is loaded.
     */
    public DataSet getDataSet()
    {
        return dataSet;
    }

    /**
     * Loads the air pollution data depending on the selected pollutant and year
     *
     * @param pollutant -> pollutant type (NO2, PM2.5, PM10)
     * @param year -> the selected year to load data
     * @param useAPI -> Boolean flag to indicate if data is to be loaded from CSV or API
     */
    public void loadData(String pollutant, String year, Boolean useAPI)
    {
        this.selectedPollutant = pollutant;
        this.selectedYear = year;

        if (useAPI)
        {
            loadFromAPI(selectedPollutant);
        }
        else
        {
            loadFromCSV(pollutant, year);
        }

        if (dataSet == null)
        {
            System.out.println("No data file provided");
        }
        else
        {
            setPollutionMap();
        }

    }

    /**
     * Creates the file path needed to load the CSV file with the chosen year and pollutant
     *
     * @param pollutant -> pollutant type (NO2, PM2.5, PM10)
     * @param year -> the selected year to load data
     * @return the filePath so the data cna be loaded correctly
     */
    private String createCSVPath(String pollutant, String year)
    {
        String filePath = "UKAirPollutionData/";
        filePath += pollutant;

        // file path does not contain "."
        String formattedPollutant = pollutant.replace(".", "").toLowerCase();
        filePath += "/map" + formattedPollutant + year;

        if (!formattedPollutant.equals("no2"))
        {
            filePath += "g";
        }
        return filePath + ".csv";
    }

    /**
     * Determines the colour of the pixel depending on the pollution level
     * @param x -> pixel value (x axis)
     * @param y -> pixel value (y axis)
     * @return the colour of the pixel to be displayed on the map
     */
    public Color getPixelColor(int x, int y)
    {
        int easting = calculateEasting(x);
        int northing = calculateNorthing(y);
        PositionReference positionReference = new PositionReference(easting, northing);
        Double value = pollutionMap.get(positionReference);

        String formattedPollutant = selectedPollutant.replace(".", "").toLowerCase();
        PollutionBoundary boundary = PollutionBoundary.valueOf(formattedPollutant.toUpperCase());

        if (value == null || value == -1.0)
        {
            return PollutionLevel.UNDEFINED.Color();
        }
        else if (value > boundary.HighLvl())
        {
            return PollutionLevel.HIGH.Color();
        }
        else if (value > boundary.MedLvl())
        {
            return PollutionLevel.MEDIUM.Color();
        }
        else
        {
            return PollutionLevel.LOW.Color();
        }
    }

    /**
     * Convert the selected pixel into easting and northing values according to the map
     *
     * @param x -> pixel value (x axis)
     * @param y -> pixel value (y axis)
     * @return all the data held for the calculated easting/northing value
     */
    public DataPoint processCoordinates(double x, double y)
    {
        int easting = calculateEasting((int) x);
        int northing = calculateNorthing((int) y);

        PositionReference positionReference = new PositionReference(easting, northing);
        Double value = pollutionMap.get(positionReference);

        if (value == null)
        {
            return null;
        }

        for (DataPoint dp : dataSet.getData())
        {
            if (dp.x() == easting && dp.y() == northing)
            {
                return dp;
            }
        }
        return null;
    }

    /**
     * Calculate the easting value of the specified x-coordinate pixel value
     *
     * @param x -> pixel value (x axis)
     * @return the rounded Easting value in the same format as the data held in the CSV file
     */
    private int calculateEasting(int x)
    {
        double easting = ((x * ((EASTING_RANGE) / CANVAS_WIDTH)) + MIN_EASTING);

        // Round to nearest integer ending in 500
        int roundedEasting = (int) Math.round(easting);
        if ((roundedEasting % 1000) != 500)
        {
            roundedEasting += (1000 - (roundedEasting % 1000)) - 500;
        }

        // remove possibility of over-estimating
        if (roundedEasting > MAX_EASTING)
        {
            roundedEasting = MAX_EASTING_ROUNDED;
        }
        return roundedEasting;
    }

    /**
     * Calculate the northing value of the specified x-coordinate pixel value
     *
     * @param y -> pixel value (y axis)
     * @return the rounded Northing value in the same format as the data held in the CSV file
     */
    private int calculateNorthing(int y)
    {
        double northing = (((CANVAS_HEIGHT - y) * ((NORTHING_RANGE) / CANVAS_HEIGHT)) + MIN_NORTHING);

        // Round to nearest integer ending in 500
        int roundedNorthing = (int) Math.round(northing);
        if ((roundedNorthing % 1000) != 500)
        {
            roundedNorthing += (1000 - (roundedNorthing % 1000)) - 500;
        }

        // remove possibility of over-estimating
        if (roundedNorthing > MAX_NORTHING)
        {
            roundedNorthing = MAX_NORTHING_ROUNDED;
        }
        return roundedNorthing;
    }

    /**
     * Use data points from the dataset to populate the map
     */
    private void setPollutionMap() {
        for (DataPoint dp : dataSet.getData()) {
            PositionReference ref = new PositionReference(dp.x(), dp.y());
            pollutionMap.put(ref, dp.value());
        }
    }

    /**
     * Calculate the average pollution for each year for the given pollutant depending on the selected range of years
     *
     * @param pollutant -> the pollutant type that needs to be analysed
     * @param startYear -> the year the averages need to be calculated from
     * @param endYear -> the final year to be calculated
     * @return the years (key) and averages (value) as a LinkedHashMap
     */
    public LinkedHashMap<Integer, Double> getAvgData(String pollutant, int startYear, int endYear)
    {
        LinkedHashMap<Integer, Double> averages = new LinkedHashMap<>();

        for (int year = startYear; year <= endYear; year++)
        {
            // load the necessary data for each year
            loadData(pollutant, String.valueOf(year), false );

            if (dataSet == null)
            {
                System.out.println("No data available for year: " + year);
                continue;
            }

            // Filter the data -> only data from London should be calculated
            double sum = 0;
            int count = 0;
            for (DataPoint dp : dataSet.getData())
            {
                if (dp.x() >= MIN_EASTING_ROUNDED && dp.x() <= MAX_EASTING_ROUNDED
                        && dp.y() >= MIN_NORTHING_ROUNDED && dp.y() <= MAX_NORTHING_ROUNDED)
                {
                    sum += dp.value();
                    count++;
                }
            }

            // Calculate the average depending on the data collected
            if (count > 0)
            {
                double average = sum / count;
                averages.put(year, average);
            }
        }

        return averages;
    }

    /**
     * Calculates the highest recorded pollution value for the chosen pollutant for each year within the given range
     *
     * @param pollutant -> the pollutant type that needs to be analysed
     * @param startYear -> the year the averages need to be calculated from
     * @param endYear -> the final year to be calculated
     * @return a LinkedHashMap containing the years (key) and an array (value) with the
     *         highest recorded value and the corresponding easting and northing points
     */
    public LinkedHashMap<Integer, Object[] > getHighestValues(String pollutant, int startYear, int endYear)
    {
        // use Object[] as it can hold multiple data types in the array
        LinkedHashMap<Integer, Object[]> highestValues = new LinkedHashMap<>();

        for (int year = startYear; year <= endYear; year++)
        {
            // load the necessary data for each year
            loadData(pollutant, String.valueOf(year), false );

            if (dataSet == null)
            {
                System.out.println("No data available for year: " + year);
                continue;
            }

            // Filter the data -> only data from London should be calculated
            double highestRecordedValue = 0;
            int easting = 0;
            int northing = 0;
            for (DataPoint dp : dataSet.getData()) {
                if (dp.x() >= MIN_EASTING_ROUNDED && dp.x() <= MAX_EASTING_ROUNDED
                        && dp.y() >= MIN_NORTHING_ROUNDED && dp.y() <= MAX_NORTHING_ROUNDED
                        && dp.value() > highestRecordedValue) {
                    highestRecordedValue = dp.value();
                    easting = dp.x();
                    northing = dp.y();
                }
            }
            highestValues.put(year, new Object[] {highestRecordedValue, easting, northing});
        }
        return highestValues;
    }

    /**
     * Loads the pollution data from the CSV file for the chosen pollutant and year
     *
     * @param pollutant -> the pollutant type that needs to be loaded
     * @param year -> the chosen year that needs to be loaded
     */
    private void loadFromCSV (String pollutant, String year)
    {
        String csvPath = createCSVPath(pollutant, year);
        DataLoader loader = new DataLoader();
        dataSet = loader.loadDataFile(csvPath);
    }

    /**
     * Loads the pollution data using an external API for the chosen pollutant
     * Creates a data request for every pixel in the map
     *
     * @param selectedPollutant -> specifies the pollutant type data needs to be fetched for
     */
    private void loadFromAPI(String selectedPollutant)
    {
        API_HANDLER.setPollutant(selectedPollutant);
        for ( int x = 0; x < CANVAS_WIDTH; x++ )
        {
            for(int y = 0; y < CANVAS_HEIGHT; y++ )
            {
                int easting = calculateEasting(x);
                int northing = calculateNorthing(y);
                API_HANDLER.startRequest(easting, northing);
            }
        }
        API_HANDLER.clearCache();
        dataSet = API_HANDLER.getDataSet();
    }
}