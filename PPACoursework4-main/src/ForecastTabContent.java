import javafx.geometry.Insets;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * The ForecastTabContent class is responsible for creating and managing the user interface
 * for the pollution forecast tab. It provides interactive checkboxes to select pollutants
 * (NO2, PM2.5, PM10) and displays regression lines showing the predicted pollution levels for
 * the years 2024 to 2030. The data is provided by the PollutionForecast class, which performs
 * the necessary calculations based on historical data.
 *
 * @author Parlin Kaur
 * @version 1.0
 */
public class ForecastTabContent {
    private final BorderPane root = new BorderPane(); // Main layout container for the tab
    private final CheckBox no2CheckBox = new CheckBox("NO2"); // Checkbox for selecting NO2 pollutant
    private final CheckBox pm25CheckBox = new CheckBox("PM2.5"); // Checkbox for selecting PM2.5 pollutant
    private final CheckBox pm10CheckBox = new CheckBox("PM10"); // Checkbox for selecting PM10 pollutant
    private final LineChart<Number, Number> pollutionChart; // Line chart to display the pollution data
    private final XYChart.Series<Number, Number> no2Series = new XYChart.Series<>(); // Data series for NO2 pollutant
    private final XYChart.Series<Number, Number> pm25Series = new XYChart.Series<>(); // Data series for PM2.5 pollutant
    private final XYChart.Series<Number, Number> pm10Series = new XYChart.Series<>(); // Data series for PM10 pollutant
    private final PollutionForecast pollutionForecast = new PollutionForecast(new DataProcessor()); // PollutionForecast instance for predictions

    /**
     * Constructor - Initialises the ForecastTabContent, sets up the layout and controls
     * for the user interface, and prepares the chart for displaying predicted pollution data.
     */
    public ForecastTabContent() {
        VBox controls = new VBox(10); // VBox to hold the pollutant checkboxes
        controls.setPadding(new Insets(10)); // Set padding around the controls

        // Set up checkboxes for pollutants (initially unchecked)
        no2CheckBox.setSelected(false);
        pm25CheckBox.setSelected(false);
        pm10CheckBox.setSelected(false);

        // Action listeners for checkboxes to update the chart when selected/deselected
        no2CheckBox.setOnAction(e -> updateChart());
        pm25CheckBox.setOnAction(e -> updateChart());
        pm10CheckBox.setOnAction(e -> updateChart());

        // Add the checkboxes to the controls VBox
        controls.getChildren().addAll(no2CheckBox, pm25CheckBox, pm10CheckBox);

        // Set up the line chart with year (2024-2030) on the x-axis and predicted pollution level on the y-axis
        NumberAxis xAxis = new NumberAxis(2024, 2030, 1);
        xAxis.setLabel("Year");

        // Remove commas from year labels by setting a custom tick label formatter
        xAxis.setTickLabelFormatter(new StringConverter<Number>() {
            @Override
            public String toString(Number number) {
                // Return the year as a string without commas
                return String.format("%d", number.intValue());
            }

            @Override
            public Number fromString(String string) {
                // In this case, we don't need to handle this method
                return Integer.parseInt(string);
            }
        });

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Predicted Pollution Level (µg/m³)");

        pollutionChart = new LineChart<>(xAxis, yAxis);
        pollutionChart.setTitle("Pollution Level Forecast (2024-2030)"); // Set chart title
        pollutionChart.setCreateSymbols(true); // Enable symbols (dots) on the chart lines
        pollutionChart.setLegendVisible(true); // Show legend for pollutants
        pollutionChart.setAnimated(false); // Disable animation for better performance

        // Set names for the series (to be displayed in the legend)
        no2Series.setName("NO2");
        pm25Series.setName("PM2.5");
        pm10Series.setName("PM10");

        // Apply dotted line styles to the series
        applyDottedStyle(no2Series, "-fx-stroke-dash-array: 5 5;");
        applyDottedStyle(pm25Series, "-fx-stroke-dash-array: 5 5;");
        applyDottedStyle(pm10Series, "-fx-stroke-dash-array: 5 5;");

        // Add controls and chart to the root layout
        root.setLeft(controls);
        root.setCenter(pollutionChart);
    }

    /**
     * Returns the root layout (BorderPane) of the tab, which contains the controls and chart.
     *
     * @return the root BorderPane layout
     */
    public BorderPane getRoot() {
        return root;
    }

    /**
     * Updates the line chart based on the selected pollutants.
     * If a pollutant is selected, it adds the corresponding data series to the chart.
     */
    private void updateChart() {
        pollutionChart.getData().clear(); // Clear existing chart data

        // Add NO2 series if checkbox is selected
        if (no2CheckBox.isSelected()) {
            no2Series.getData().clear();
            for (int year = 2024; year <= 2030; year++) {
                double predictedValue = pollutionForecast.predictFuturePollution("NO2", year); // Predict pollution level for each year
                no2Series.getData().add(new XYChart.Data<>(year, predictedValue)); // Add data to the series
            }
            pollutionChart.getData().add(no2Series); // Add the series to the chart
        }

        // Add PM2.5 series if checkbox is selected
        if (pm25CheckBox.isSelected()) {
            pm25Series.getData().clear();
            for (int year = 2024; year <= 2030; year++) {
                double predictedValue = pollutionForecast.predictFuturePollution("pm2.5", year); // Predict pollution level for each year
                pm25Series.getData().add(new XYChart.Data<>(year, predictedValue)); // Add data to the series
            }
            pollutionChart.getData().add(pm25Series); // Add the series to the chart
        }

        // Add PM10 series if checkbox is selected
        if (pm10CheckBox.isSelected()) {
            pm10Series.getData().clear();
            for (int year = 2024; year <= 2030; year++) {
                double predictedValue = pollutionForecast.predictFuturePollution("pm10", year); // Predict pollution level for each year
                pm10Series.getData().add(new XYChart.Data<>(year, predictedValue)); // Add data to the series
            }
            pollutionChart.getData().add(pm10Series); // Add the series to the chart
        }
    }

    /**
     * Applies a dotted line style to the given data series for a better
     * visualisation of the pollution prediction regression line.
     *
     * @param series -> the XYChart.Series to apply the style to
     * @param style -> the CSS style string for the dotted line
     */
    private void applyDottedStyle(XYChart.Series<Number, Number> series, String style) {
        series.nodeProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                newValue.setStyle(style); // Apply the dotted line style to the series
            }
        });
    }
}
