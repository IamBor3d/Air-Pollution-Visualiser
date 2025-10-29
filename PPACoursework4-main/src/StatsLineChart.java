import javafx.scene.chart.CategoryAxis;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import java.util.Map;
import java.util.LinkedHashMap;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import org.controlsfx.control.RangeSlider;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * StatsLineChart class for the viewing of average pollution trends over time
 * This is where the LineChart tab GUI is created and managed
 * @author Nikhil Kumar
 * @version 23/03/2025
 */


public class StatsLineChart
{
    // The borderpane where the content will be held
    private BorderPane root;
    // The line chart where the graph will be displayed
    private LineChart<String, Number> lineChart;
    // The series which will hold data points for a respective pollutant
    private LinkedHashMap<String, XYChart.Series<String, Number>> pollutantSeries;
    // The data processor
    private final DataProcessor dataProcessor = new DataProcessor();
    // The range slider for the year selection
    private RangeSlider yearRangeSlider;
    private BooleanProperty anyPollutantsSelected = new SimpleBooleanProperty(false);

    /*
    * The constructor for StatsLineChart
    * */
    public StatsLineChart()
    {
        // Initialises border pane
        root = new BorderPane();

        // Initialises year range slider and how it should look
        yearRangeSlider = new RangeSlider(2018, 2023, 2018, 2023);
        yearRangeSlider.setShowTickMarks(true);
        yearRangeSlider.setShowTickLabels(true);
        yearRangeSlider.setBlockIncrement(1);

        makeLineChart();
        setContent();
    }

    /*
    * Makes the line chart where the data points will be displayed
    * */
    private void makeLineChart()
    {
        pollutantSeries = new LinkedHashMap<>();

        // Creates x-axis for line chart labelled "Year"
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Year");

        // Creates y-axis for line chart labelled "Average Pollution Level"
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Average Pollution Level");

        // Assigns the axis created above to a line chart labelled "Pollution Levels Over Time"
        lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Pollution Levels Over Time");
    }

    /*
    * Displays the data points for the selected pollutants
    * Non-selected pollutants will have their data points remain invisible until selected
    * */
    private void toggleSeries(String pollutant, boolean isSelected)
    {
        if (isSelected)
        {
            if (!pollutantSeries.containsKey(pollutant))
            {
                XYChart.Series<String, Number> series = createPollutionSeries(pollutant); // Create a series of data points for the pollutant
                pollutantSeries.put(pollutant, series);
                lineChart.getData().add(series); // Plots data points on line chart
            }
        }
        else
        {
            XYChart.Series<String, Number> series = pollutantSeries.remove(pollutant);
            if (series != null)
            {
                lineChart.getData().remove(series); // Removes data points on line chart for unselected pollutant
            }
        }

        anyPollutantsSelected.set(!pollutantSeries.isEmpty()); // Sets whether anyPollutantsSelected to TRUE or FALSE
    }

    /*
    * Creates a series of data points for the selected pollutant
    * @param String pollutant, the name of the pollutant
    * @return XYChart.Series<String, Number> series, the collection of data points for the selected pollutant
    * */
    private XYChart.Series<String, Number> createPollutionSeries(String pollutant)
    {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(pollutant);

        int startYear = (int) yearRangeSlider.getLowValue();
        int endYear = (int) yearRangeSlider.getHighValue();

        LinkedHashMap<Integer, Double> avgPollutionByYear = dataProcessor.getAvgData(pollutant, startYear, endYear);

        for (Map.Entry<Integer, Double> entry : avgPollutionByYear.entrySet())
        {
            int year = entry.getKey();
            String yearStr = entry.getKey().toString();
            double pollution = entry.getValue();
            if ((year >= startYear || year <= endYear))
            {
                XYChart.Data<String, Number> dataPoint = new XYChart.Data<>(yearStr, pollution); // Creates data point (year, avgPollutionValue)
                styleAndSetDataPoint(dataPoint, pollution);

                series.getData().add(dataPoint); // Adds data point to the series of data points
            }
        }
        return series;
    }

    /*
    * Uses CSS styling to make the data point a black dot
    * Makes the dot change to show the pollution value when hovered over
    * */
    private void styleAndSetDataPoint(XYChart.Data<String, Number> dataPoint, double pollutionValue)
    {
        // Creates a stack pane to act as a container for the modified data point
        StackPane stack = new StackPane();
        stack.getStyleClass().add("data-point");

        // Creates a black filled circle to represent the location of each data point
        Circle circle = new Circle(4);
        circle.setStyle("-fx-fill: black;");

        // Creates a label to hold the pollution value
        Label label = new Label(String.format("%.1f µg/m³", pollutionValue));
        label.getStyleClass().add("data-label");
        label.setVisible(false);

        // Defines the behaviour of the label
        // Only visible when data point is hovered over
        stack.setOnMouseEntered(event -> label.setVisible(true));
        stack.setOnMouseExited(event -> label.setVisible(false));

        // Adds both the circle and label to the stack pane
        stack.getChildren().addAll(circle, label);

        // As soon as a node is assigned to a data point, its default styling, by JavaFx, is changed
        // Node becomes transparent to prevent interference with styling created above
        dataPoint.nodeProperty().addListener((obs, oldNode, newNode) ->
        {
            if (newNode != null)
            {
                newNode.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
            }
        });

        // Attaches the stack pane created to the data point
        dataPoint.setNode(stack);
    }

    /*
    * Returns the border pane
    * */
    public BorderPane getRoot()
    {
        return root;
    }

    /*
    * Updates the line chart when year range slider is changed
    * */
    private void updateLineChart()
    {
        lineChart.getData().clear(); // Clear old data

        for (String pollutant : pollutantSeries.keySet())
        {
            XYChart.Series<String, Number> series = createPollutionSeries(pollutant);
            lineChart.getData().add(series);
        }
    }

    /*
    * Displays the border pane which holds all the GUI
    * */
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
        // Makes it so that the range of years on the line chart is the same as the range of the slider changed by the user
        yearRangeSlider.lowValueProperty().addListener((obs, oldVal, newVal) -> updateLineChart());
        yearRangeSlider.highValueProperty().addListener((obs, oldVal, newVal) -> updateLineChart());

        // Adds all the controls for the user into a vbox
        VBox controls = new VBox(10, no2CheckBox, pm10CheckBox, pm25CheckBox, yearRangeSlider);
        controls.getStyleClass().add("controls");

        // Adds elements to their respective place in the border pane
        root.setLeft(controls);
        root.setCenter(lineChart);
    }
}