import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
/**
 * Main class for the Pollution viewer program
 * This is where the main application GUI is created
 * @author Aaman Ali, Nikhil Kumar, Parlin Kaur
 * @version 23/03/2025
 */


public class Main extends Application
{
    private final MapTabContent mapTabContent = new MapTabContent();
    private final WelcomeTab welcomeTab = new WelcomeTab();
    private final StatsLineChart statsLineChart = new StatsLineChart();
    private final StatsBarChart statsBarChart = new StatsBarChart();
    private final ForecastTabContent forecastTabContent = new ForecastTabContent();
    private MediaPlayer mediaPlayer;


    @Override
    public void start(Stage primaryStage) throws Exception {

        Pane root = new VBox();

        // Creates a mute button for music
        CheckBox muteCheckBox = new CheckBox("Mute Music");
        muteCheckBox.setOnAction(e -> mediaPlayer.setMute(muteCheckBox.isSelected()));

        HBox topBar = new HBox();
        topBar.getChildren().add(muteCheckBox);
        topBar.setSpacing(10);
        topBar.setAlignment(Pos.CENTER_RIGHT);
        root.getChildren().add(topBar);

        TabPane tabPane = new TabPane();
        root.getChildren().add(tabPane);

        Tab welcomeTab = new Tab("Welcome");
        Tab mapTab = new Tab("Map");
        Tab statsTab = new Tab("Average Pollution Over Time");
        Tab barTab = new Tab("Highest Pollution Values");
        Tab forecastTab = new Tab("Forecast");
        welcomeTab.setClosable(Boolean.FALSE);
        mapTab.setClosable(Boolean.FALSE);
        statsTab.setClosable(Boolean.FALSE);
        barTab.setClosable(Boolean.FALSE);
        forecastTab.setClosable(Boolean.FALSE);
        tabPane.getTabs().addAll(welcomeTab, mapTab, statsTab, barTab, forecastTab);

        //Map tab
        BorderPane mapPane = mapTabContent.getRoot();
        mapTab.setContent(mapPane);


        //Stats Tab
        BorderPane statsPane = statsLineChart.getRoot();
        statsTab.setContent(statsPane);


        //WelcomeTab
        BorderPane welcomePane = this.welcomeTab.getRoot();
        welcomeTab.setContent(welcomePane);

        //HighestValueTab
        BorderPane testPane = statsBarChart.getRoot();
        barTab.setContent(testPane);

        //ForecastTab
        BorderPane forecastPane = forecastTabContent.getRoot();
        forecastTab.setContent(forecastPane);

        // Creates music which plays on loop whilst program runs
        String musicFile = getClass().getResource("/CrabRaveTrimmed.mp3").toExternalForm();
        Media sound = new Media(musicFile);
        mediaPlayer = new MediaPlayer(sound);
        mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        mediaPlayer.play();

        //Creating a Scene by passing the group object, height and width
        Scene scene = new Scene(root, 1200,900);
        scene.getStylesheets().add("design.css");
        //Setting the title to Stage.
        primaryStage.setTitle("Air Pollution Viewer");
        //Adding the scene to Stage
        primaryStage.setScene(scene);
        //Displaying the contents of the stage
        primaryStage.show();
    }

    public static void main(String[] args){
        launch(args);
    }

}

