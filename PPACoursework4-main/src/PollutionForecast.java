import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The PollutionForecast class is responsible for predicting future pollution levels
 * based on historical data. It uses linear regression to calculate the prediction coefficients
 * for different pollutants (NO2, PM2.5, PM10) and allows the prediction of pollution levels
 * for future years.
 *
 * @author Parlin Kaur
 * @version 1.0
 */
public class PollutionForecast {
    private final DataProcessor dataProcessor; // DataProcessor instance for retrieving historical data
    private final Map<String, Double[]> regressionCoefficients = new LinkedHashMap<>(); // Store regression coefficients for each pollutant

    /**
     * Constructor - initialises the PollutionForecast with a given DataProcessor instance.
     *
     * @param dataProcessor -> the DataProcessor instance used to fetch historical data for pollutants
     */
    public PollutionForecast(DataProcessor dataProcessor) {
        this.dataProcessor = dataProcessor;
    }

    /**
     * Retrieves the pre-calculated regression coefficients for a specific pollutant.
     * If the coefficients for the pollutant are not already stored, they are calculated
     * and stored for future use. Calculates the regression coefficients for the pollution
     * level forecast prediction system.
     *
     * @param pollutant -> pollutant type (NO2, PM2.5, PM10)
     * @return an array of coefficients where the first element is the slope (m) and the second element is the intercept (b)
     * @throws IllegalArgumentException if there is no historical data available for the given pollutant
     * @throws ArithmeticException if there is insufficient variation in the data to compute the regression
     */
    private Double[] getRegressionCoefficients(String pollutant) {
        if (regressionCoefficients.containsKey(pollutant)) {
            return regressionCoefficients.get(pollutant); // Return pre-calculated coefficients if available
        }
        else
        {
            // Fetch historical data for the pollutant
            LinkedHashMap<Integer, Double> historicalData = dataProcessor.getAvgData(pollutant, 2018, 2023);
            if (historicalData.isEmpty()) {
                throw new IllegalArgumentException("No historical data available.");
            }

            double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
            int n = historicalData.size();

            // Calculate the regression coefficients (slope m and intercept b)
            for (Map.Entry<Integer, Double> entry : historicalData.entrySet()) {
                int year = entry.getKey();
                double pollutionLevel = entry.getValue();

                sumX += year;
                sumY += pollutionLevel;
                sumXY += year * pollutionLevel;
                sumX2 += year * year;
            }

            double denominator = (n * sumX2 - sumX * sumX);
            if (denominator == 0) {
                throw new ArithmeticException("Insufficient variation in data.");
            }

            double m = (n * sumXY - sumX * sumY) / denominator; // Calculate slope (m)
            double b = (sumY - m * sumX) / n; // Calculate intercept (b)

            // Store the coefficients for the pollutant
            Double[] coefficients = { m, b };
            regressionCoefficients.put(pollutant, coefficients);

            return coefficients; // Return the calculated coefficients
        }
    }

    /**
     * Predicts the pollution level for a future year based on the linear regression model.
     * It uses the pre-calculated regression coefficients for the given pollutant to
     * compute the prediction.
     *
     * @param pollutant -> pollutant type (NO2, PM2.5, PM10)
     * @param futureYear -> the year for which the prediction is to be made
     * @return the predicted pollution level for the future year
     */
    public double predictFuturePollution(String pollutant, int futureYear) {
        // Retrieve the pre-calculated regression coefficients for the given pollutant
        Double[] coefficients = getRegressionCoefficients(pollutant);
        double m = coefficients[0]; // Slope of the regression line
        double b = coefficients[1]; // Intercept of the regression line
        return m * futureYear + b; // Apply the linear regression formula to predict the pollution level
    }
}
