import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import org.controlsfx.control.RangeSlider;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * StatsBarChart class for the viewing of highest pollution trends over time
 * This is where the BarChart tab GUI is created and managed
 * @author Nikhil Kumar
 * @version 23/03/2025
 */


public class StatsBarChart
{
    // The borderpane where the content will be held
    private BorderPane root;
    // The bar chart where the graph will be displayed
    private BarChart<String, Number> barChart;
    // The series which will hold bars for a respective pollutant
    private LinkedHashMap<String, XYChart.Series<String, Number>> pollutantSeries;
    // The data processor
    private final DataProcessor dataProcessor = new DataProcessor();
    // The range slider for the year selection
    private RangeSlider yearRangeSlider;
    private BooleanProperty anyPollutantsSelected = new SimpleBooleanProperty(false);
    private Label highestValuesText;

    /*
     * The constructor for StatsBarChart
     * */
    public StatsBarChart()
    {
        // Initialises border pane
        root = new BorderPane();

        // Initialises the text for the highest values
        highestValuesText = new Label("Highest Values: ");
        highestValuesText.setWrapText(true);

        // Initialises year range slider and how it should look
        yearRangeSlider = new RangeSlider(2018, 2023, 2018, 2023);
        yearRangeSlider.setShowTickMarks(true);
        yearRangeSlider.setShowTickLabels(true);
        yearRangeSlider.setBlockIncrement(1);

        makeBarChart();
        setContent();

    }

    /*
     * Makes the bar chart where the bars will be displayed
     * */
    private void makeBarChart()
    {
        pollutantSeries = new LinkedHashMap<>();

        // Creates x-axis for bar chart labelled "Year"
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Year");

        // Creates y-axis for line chart labelled "Highest Pollution Level"
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Highest Pollution Level");

        // Assigns the axis created above to a bar chart labelled "Highest Pollution Levels Over Time"
        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Highest Pollution Levels Over Time");
    }

    /*
     * Displays the bars for the selected pollutants
     * Non-selected pollutants will have their bars remain invisible until selected
     * */
    private void toggleSeries(String pollutant, boolean isSelected)
    {
        if (isSelected)
        {
            if (!pollutantSeries.containsKey(pollutant))
            {
                XYChart.Series<String, Number> series = createPollutionSeries(pollutant); // Create a series of bars for the pollutant
                pollutantSeries.put(pollutant, series);
                barChart.getData().add(series); // Plots bars on bar chart
            }
        }
        else
        {
            XYChart.Series<String, Number> series = pollutantSeries.remove(pollutant);
            if (series != null)
            {
                barChart.getData().remove(series); // Removes bars on line chart for unselected pollutant
            }
        }

        updateHighestValuesText();
        anyPollutantsSelected.set(!pollutantSeries.isEmpty()); // Sets whether anyPollutantsSelected to TRUE or FALSE
    }

    /*
     * Creates a series of bars for the selected pollutant
     * @param String pollutant, the name of the pollutant
     * @return XYChart.Series<String, Number> series, the collection of bars for the pollutant
     * */
    private XYChart.Series<String, Number> createPollutionSeries(String pollutant)
    {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(pollutant);

        int startYear = (int) yearRangeSlider.getLowValue();
        int endYear = (int) yearRangeSlider.getHighValue();

        LinkedHashMap<Integer, Object[]> highestPollutionByYear = dataProcessor.getHighestValues(pollutant, startYear, endYear);

        for (Map.Entry<Integer, Object[]> entry : highestPollutionByYear.entrySet())
        {
            String year = String.valueOf(entry.getKey());
            double pollution = (double) entry.getValue()[0];
            if (entry.getKey() >= startYear && entry.getKey() <= endYear)
            {
                XYChart.Data<String, Number> bar = new XYChart.Data<>(year, pollution); // Creates data point (year, highestPollutionValue)

                series.getData().add(bar); // Adds bar to the series of bars
            }
        }

        return series;
    }

    /*
     * Updates the bar chart when year range slider is changed
     * */
    private void updateBarChart()
    {
        barChart.getData().clear(); // Clear old data

        for (String pollutant : pollutantSeries.keySet())
        {
            XYChart.Series<String, Number> series = createPollutionSeries(pollutant);
            barChart.getData().add(series);
        }

        updateHighestValuesText();
    }

    /*
     * Returns the border pane
     * */
    public BorderPane getRoot()
    {
        return root;
    }

    /*
     * Updates the text displaying the highest values
     * */
    private void updateHighestValuesText()
    {
        StringBuilder text = new StringBuilder("Highest Values:\n");

        int startYear = (int) yearRangeSlider.getLowValue();
        int endYear = (int) yearRangeSlider.getHighValue();

        for (String pollutant : pollutantSeries.keySet())
        {
            LinkedHashMap<Integer, Object[]> highestPollutionByYear = dataProcessor.getHighestValues(pollutant, startYear, endYear);

            text.append(pollutant).append(":\n");
            for (Map.Entry<Integer, Object[]> entry : highestPollutionByYear.entrySet())
            {
                int year = entry.getKey();
                String easting = entry.getValue()[1].toString();
                String northing = entry.getValue()[2].toString();
                if (year >= startYear && year <= endYear)
                {
                    text.append(entry.getKey()).append(" -> ").append(entry.getValue()[0]).append(" µg/m³, ").append("(").append(easting).append(", ").append(northing).append(")\n");
                }
            }
            text.append("\n");
        }

        highestValuesText.setText(text.toString().trim());
    }
    
    private void setContent()
    {
        // Creates checkboxes for all pollutants
        CheckBox no2CheckBox = new CheckBox("NO2");
        CheckBox pm10CheckBox = new CheckBox("PM10");
        CheckBox pm25CheckBox = new CheckBox("PM2.5");

        // Defines the behaviour of what happens when each checkbox is ticked or not
        no2CheckBox.setOnAction(event -> toggleSeries("NO2", no2CheckBox.isSelected()));
        pm25CheckBox.setOnAction(event -> toggleSeries("PM2.5", pm25CheckBox.isSelected()));
        pm10CheckBox.setOnAction(event -> toggleSeries("PM10", pm10CheckBox.isSelected()));

        // Makes it so that slider is only visible when at least one checkbox is selected
        yearRangeSlider.visibleProperty().bind(anyPollutantsSelected);

        // Defines the behaviour of what happens when the thumbs of the slider are moved
        // Makes it so that the range of years on the bar chart is the same as the range of the slider changed by the user
        yearRangeSlider.lowValueProperty().addListener((obs, oldVal, newVal) -> updateBarChart());
        yearRangeSlider.highValueProperty().addListener((obs, oldVal, newVal) -> updateBarChart());

        // Adds all the controls for the user into a vbox
        VBox controls = new VBox(10, no2CheckBox, pm10CheckBox, pm25CheckBox, yearRangeSlider);
        controls.getStyleClass().add("controls");

        // Adds elements to their respective place in the border pane
        root.setLeft(controls);
        root.setCenter(barChart);
        root.setBottom(highestValuesText);
    }
}