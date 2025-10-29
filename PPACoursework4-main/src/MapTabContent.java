import javafx.event.ActionEvent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import java.util.ArrayList;
/**
 * This map holds all the content of the Map tab
 * This is where the map will be displayed
 * and the population visualisation will take place
 * @author Aaman Ali
 * @version 18/03/2025
 */
public class MapTabContent {

    //JavaFx Controls
    private static final BorderPane root = new BorderPane();

    //MapTools
    private static final ComboBox<String> pollutantSelection = new ComboBox<>();
    private static final ComboBox<String> yearSelection = new ComboBox<>();

    //Filter Options
    private static final Label filter = new Label("Filter: ");
    private static final RadioButton highOption = new RadioButton("High");
    private static final RadioButton mediumOption = new RadioButton("Medium");
    private static final RadioButton lowOption = new RadioButton("Low");
    private static final ArrayList<PollutionLevel> activeFilters = new ArrayList<>();

    //Centre components
    private final static Canvas pollutionCanvas = new Canvas();
    private final static GraphicsContext gc = pollutionCanvas.getGraphicsContext2D();
    //Data Processor
    private final static DataProcessor dataProcessor = new DataProcessor();
    private boolean useAPI = false;

    private final Alert apiAlert = new Alert(Alert.AlertType.INFORMATION);
    private final HBox pollutionLevelKey = new HBox();

    public MapTabContent() 
    {
        setContent();
    }

    public BorderPane getRoot()
    {
        return root;
    }

    private void setContent()
    {
        //Pollution Level Key
        pollutionLevelKey.setId("key");
        setKeyLabel("LOW");
        setKeyLabel("MEDIUM");
        setKeyLabel("HIGH");
        setKeyLabel("UNDEFINED");
        root.setTop(pollutionLevelKey);

        //Left side toolbar
        VBox mapTools = new VBox();
        mapTools.setId("mapTools");
        root.setLeft(mapTools);

        //ToggleButton for real time data
        ToggleButton realTime = new ToggleButton("Get real time data");
        realTime.setMaxWidth(Double.MAX_VALUE);
        mapTools.getChildren().add(realTime);
        realTime.setOnAction(this:: setUseAPI);

        //Drop down menu for pollutant selection
        pollutantSelection.setPromptText("Select pollutant");
        pollutantSelection.getItems().addAll("NO2","pm2.5","pm10");
        mapTools.getChildren().add(pollutantSelection);

        //Drop down menu for year selection
        yearSelection.setPromptText("Select year");
        yearSelection.getItems().addAll("2018", "2019","2020","2021","2022","2023");
        mapTools.getChildren().add(yearSelection);

        //Confirmation button
        Button confirm = new Button("Confirm Selection");
        confirm.setOnAction(this::loadData);

        //Resize button
        pollutantSelection.setMaxWidth(Double.MAX_VALUE);
        yearSelection.setMaxWidth(Double.MAX_VALUE);
        confirm.setMaxWidth(Double.MAX_VALUE);

        //Filter Options, default to on
        highOption.setSelected(true);
        mediumOption.setSelected(true);
        lowOption.setSelected(true);

        //Set filters to active
        activeFilters.add(PollutionLevel.HIGH);
        activeFilters.add(PollutionLevel.MEDIUM);
        activeFilters.add(PollutionLevel.LOW);

        highOption.setOnAction(this::toggleHighFilter);
        mediumOption.setOnAction(this::toggleMediumFilter);
        lowOption.setOnAction(this::toggleLowFilter);

        //Add tools to map
        mapTools.getChildren().addAll(filter,highOption, mediumOption, lowOption, confirm);

        //Centre Map View
        ScrollPane mapView = new ScrollPane();
        StackPane mapLayers = new StackPane();
        mapView.setContent(mapLayers);
        root.setCenter(mapView);

        //Adding map to the view as canvas
        Image mapImage = new Image("London.png");
        Canvas mapCanvas = new Canvas(mapImage.getWidth(), mapImage.getHeight());
        mapCanvas.getGraphicsContext2D().drawImage(mapImage, 0, 0);

        //Adding Canvas
        pollutionCanvas.setHeight(mapImage.getHeight());
        pollutionCanvas.setWidth(mapImage.getWidth());

        // Add mouse click event handler to the map image
        pollutionCanvas.setOnMouseClicked(this::displayLocationInfo);
        mapLayers.getChildren().addAll(mapCanvas, pollutionCanvas);

    }

    /**
     * Load the correct csv from the choices of the user
     * @param event Action Event
     */
    private void loadData(ActionEvent event)
    {
        //Get User Selection
        String pollutantName = pollutantSelection.getValue();
        String year = yearSelection.getValue();

        //Correct error message if not using API
        if((pollutantName == null || year == null) && !useAPI)
        {
            System.out.println("Please complete selection");
            //Show error alert for an invalid selection
            invalidSelection();
            return;
        }
        //Correct error message if using API
        if (useAPI && pollutantName == null)
        {
            invalidSelection();
            return;
        }

        if(useAPI)
        {
            showAPIWaitMessage();
        }

        dataProcessor.loadData(pollutantName, year,useAPI);
        visualisePollutionLevel();
    }

    /**
     * Get the easting and northing of a point on the map when clicked
     * @param event Mouse event
     */
    private void displayLocationInfo(MouseEvent event)
    {
        double x = event.getX();
        double y = event.getY();
        DataPopUp.popUpInformation(dataProcessor, x, y);

    }

    /**
     * Show error message when pollutant and/or year
     * are invalid
     */
    private void invalidSelection()
    {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error - Invalid Selection");
        alert.setHeaderText(null);
        alert.setContentText(createSelectionErrorString());
        alert.showAndWait();
    }

    /**
     * Create error message string depending on
     * selected data option
     * @return The correct error message string
     */
    private String createSelectionErrorString()
    {
        if(useAPI)
        {
            return "Please select a valid pollutant";
        }
        else
        {
            return "Please select a valid pollutant and year";
        }
    }
    /**
     * Display the pollution level on the map
     */
    private void visualisePollutionLevel()
    {
        //Return if no data was loaded and display error message
        if (dataProcessor.getDataSet() == null)
        {
            dataLoadErrorMessage();
            return;
        }
        //Clear the canvas at that start
        gc.clearRect(0, 0, pollutionCanvas.getWidth(), pollutionCanvas.getHeight());
        //Iterate through all the pixels on the map
        for (int i = 0; i <= pollutionCanvas.getWidth(); i++)
        {
            for (int j = 0; j <= pollutionCanvas.getHeight(); j++)
            {
                Color color = dataProcessor.getPixelColor(i,j);
                //Draw colour if level is selected on the filter
                if (applyFilter(color)) {
                    gc.setFill(color);
                }
                else {
                    gc.setFill(PollutionLevel.UNDEFINED.Color());
                }
                gc.fillRect(i,j,1,1);
            }
        }
    }

    /**
     * Determine whether portion of map should be visualised
     * based on the selected filters
     * @param color The color of the section of map
     * @return true is it should be drawn
     */
    private boolean applyFilter(Color color)
    {
        for (PollutionLevel level : activeFilters)
        {
          if(color.equals(level.Color())) return true;
        }
        return false;
    }

    /**
     * Show high pollution areas
     * @param event Action Event
     */
    private void toggleHighFilter(ActionEvent event)
    {
        if(highOption.isSelected())
        {
            activeFilters.add(PollutionLevel.HIGH);
        }
        else
        {
            activeFilters.remove(PollutionLevel.HIGH);
        }
    }

    /**
     * Show all medium pollution areas
     * @param event Action Event
     */
    private void toggleMediumFilter(ActionEvent event)
    {
        if(mediumOption.isSelected())
        {
            activeFilters.add(PollutionLevel.MEDIUM);
        }
        else
        {
            activeFilters.remove(PollutionLevel.MEDIUM);
        }
    }

    /**
     * Show all low pollution areas
     * @param event Action Event
     */
    private void toggleLowFilter(ActionEvent event)
    {
        if(lowOption.isSelected())
        {
            activeFilters.add(PollutionLevel.LOW);
        }
        else
        {
            activeFilters.remove(PollutionLevel.LOW);
        }
    }

    /**
     * Determine whether API should be used
     * Disables year selection combo box
     * @param event Action Event
     */
    private void setUseAPI(ActionEvent event)
    {
        //Toggle useAPI
        useAPI = !useAPI;
        //Disable year selection as API always gets daily pollution info
        yearSelection.setDisable(useAPI);
    }

    /**
     * Alert to show that data is being loaded from API
     * Tells the user to wait
     */
    private void showAPIWaitMessage()
    {
        apiAlert.setTitle("API LOADING");
        apiAlert.setHeaderText("About to receive Daily Pollution data. Please wait...");
        apiAlert.setContentText("This should take 1-2 minutes, click OK to continue");
        apiAlert.showAndWait();
    }

    private void dataLoadErrorMessage()
    {
            Alert noData = new Alert(Alert.AlertType.ERROR);
            noData.setTitle("Error - Could not load data");
            noData.setHeaderText(null);
            noData.setContentText("There was an error loading the data.\nPlease verify contents of \"UKAirPollutionData\".");
            noData.showAndWait();
    }

    /**
     * Create a key for the pollution level
     * Displays the colour and level
     * @param text Level of pollution
     */
    private void setKeyLabel(String text)
    {
        Label keyLabel = new Label(" " + text);
        keyLabel.setGraphic(new ImageView(text+".png"));
        pollutionLevelKey.getChildren().add(keyLabel);
    }
}

