import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.event.ActionEvent;
import java.util.ArrayList;

/**
 * WelcomeTab for users
 *  Slides with a short tutorial about the features of the program
 * @author Aaman Ali, Kasthury Aruleesan
 * @version 21/03/25
 */

public class WelcomeTab {

    //Main pane for tab
    private final BorderPane root = new BorderPane();
    //Slides for tutorial about each features
    private final BorderPane welcomeSlide = new BorderPane();
    private final BorderPane mapSlide = new BorderPane();
    private final BorderPane statsSlide = new BorderPane();
    private final BorderPane highestValueSlide = new BorderPane();
    private final BorderPane PollutionForecastSlide = new BorderPane();
    //Collection of all slides
    private final ArrayList<Pane> slides = new ArrayList<>();
    //Buttons for advancing tutorial slides
    private final Button right = new Button(">");
    private final Button left = new Button("<");

    private int currentSlide = 0;

    private final String welcomeText = """
                London Air pollution Tracker\s
                 This application can be used to track both historical and current air pollution data in london.\s
                 Click the buttons on the slide to advance the tutorial.
                
                """;

    private final String maptext = """
                 In the Map Tab there are two ways to visualize the air pollution on the map.\s
                 1) Using Historical Data    2) Getting a live report\s
                \s
                 You can toggle whether live data is being used by clicking the "Get real time data" button\s
                \s
                 1) To get historical data, select both a pollutant and year from the drop down menu\s
                 2) To get a live report, click the real time data button and select the pollutant\s
                \s
                 At the top is a key displaying all the pollution levels and their respective colours.\s
                 Users can also filter out regions of a certain pollution level. Select which option you wish to see,\s
                 then click "Confirm Selection".\s
                 \s
                 Click on the map to view the data at that point.               \s
                \s
                """;

    private final String statsText = """
                In the Statistics Tab, you can view the stats of the air pollution tracker.\s
               \s
                You can choose from the following:\s
                1) Which pollutant types you would like to view.\s
                2) The range of years you would like to view.\s
               \s
                To choose the pollutants, select the check boxes according the types you need.\s
                Move the slider to adjust the range of years you would like to view.\s
               \s
                To view the exact value of each datapoint, hover over the plotted values.\s
               \s
                To remove any pollutants, simply unselect the pollutants from the selection panel.\s
               \s
               """;

    private final String hihgestValueText = """
                In the Bar Tab, you can view the highest recorded values of the pollutants.\s
               \s
                You can choose from the following:\s
                 1) Which pollutant types you would like to view.\s
                    - Do this by selecting the checkboxes within the selection panel.\s
                    - You can select multiple pollutants at any given time.\s
                 2) The range of years you would like to view.\s
                    - You can do this by moving the slider points to your desired range.\s
               \s
                In order to view the all the data for each bar, look at the table below the graph.\s
               \s
                To remove any pollutants, simply unselect the pollutants from the selection panel.\s
               \s
               """;

    private String pollutionForecastText = """
                In Forecast Tab, you can view a forecast of how these pollutants may look like in future years.\s
               \s
                You can select which pollutant types you would like to view.\s
                    - Do this by selecting the checkboxes within the selection panel.\s
                    - You can select multiple pollutants at any given time.\s
                \s
                To remove any pollutants, simply unselect the pollutants from the selection panel.\s
               """;

    /**
     * Constructor for welcome tab
     */
    public WelcomeTab() {
        setContent();
        root.setCenter(slides.get(currentSlide));
    }

    /**
     * Return the main pane
     * @return The root pane of the tab
     */
    public BorderPane getRoot() {
        return root;
    }

    /**
     * Sets the content for the tab
     */
    private void setContent()
    {
        //Place the buttons on screen
        BorderPane leftBox = new BorderPane();
        BorderPane rightBox = new BorderPane();
        //Slide traversal buttons
        root.setLeft(leftBox);
        root.setRight(rightBox);
        leftBox.setCenter(left);
        rightBox.setCenter(right);
        left.setMinSize(75,50);
        right.setMinSize(75,50);
        leftBox.getStyleClass().add("advancementButton");
        rightBox.getStyleClass().add("advancementButton");


        left.setDisable(true);
        right.setOnAction(this::nextSlide);
        left.setOnAction(this::previousSlide);

        createSlide(welcomeSlide,welcomeText);
        createSlide(mapSlide,maptext);
        createSlide(statsSlide,statsText);
        createSlide(highestValueSlide,hihgestValueText);
        createSlide(PollutionForecastSlide, pollutionForecastText);
    }

    /**
     * Create a slide for the welcome tab
     * @param slide The slide the content should be added too
     * @param text The tutorial text for the slide
     */
    private void createSlide(BorderPane slide, String text)
    {
        Label label = new Label(text);
        label.setWrapText(true);
        slide.setCenter(label);
        BorderPane.setAlignment(label, Pos.CENTER);
        slides.add(slide);
    }

    /**
     * Advance to the next slide, disable next button if the end is reached
     * @param event Action Event
     */
    private void nextSlide(ActionEvent event)
    {
        currentSlide++;
        if (currentSlide == slides.size() - 1)
        {
            right.setDisable(true);
        }
        root.setCenter(slides.get(currentSlide));
        if (left.isDisable())
        {
            left.setDisable(false);
        }
    }

    /**
     * Go back to the previous slides, disables back button if at the start
     * @param event Action Event
     */
    private void previousSlide(ActionEvent event)
    {
        currentSlide--;
        if (currentSlide == 0)
        {
            left.setDisable(true);
        }
        root.setCenter(slides.get(currentSlide));
        if(right.isDisable())
        {
            right.setDisable(false);
        }
    }
}
