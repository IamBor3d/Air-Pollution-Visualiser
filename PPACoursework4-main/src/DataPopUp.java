import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

/**
 * The DataPopUp class is responsible for displaying informational pop-ups with data details.
 * It shows the pollution details for a selected grid and coordinate point.
 *
 * @author Parlin Kaur
 * @version 1.0
 */
public class DataPopUp {

    /**
     * Displays a pop-up alert with detailed information about the pollution data at specified coordinates.
     * The pop-up shows the coordinates, easting, northing, grid code, and the pollution value.
     *
     * @param x -> x-coordinate on the map (in pixel values)
     * @param y -> y-coordinate on the map (in pixel values)
     * @param easting -> easting value corresponding to the x-coordinate
     * @param northing -> northing value corresponding to the y-coordinate
     * @param gridCode -> the grid code associated with the coordinates
     * @param pollutionValue -> the pollution value at the specified coordinates
     */
    public static void showPopup(double x, double y, int easting, int northing, int gridCode, double pollutionValue) {
        // Format the message to display in the pop-up
        String message = String.format(
                "Coordinates: (%.2f, %.2f)\nEasting: %d\nNorthing: %d\nGrid Code: %s\nPollution Value: %.2f",
                x, y, easting, northing, gridCode, pollutionValue
        );

        // Create an alert of type INFORMATION
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Data Information"); // Set the title of the alert
        alert.setHeaderText("Data Details"); // Set the header of the alert
        alert.setContentText(message); // Set the content text of the alert

        // Show the alert and wait for user interaction
        alert.showAndWait();
    }

    /**
     * Fetches the data for the given coordinates (x, y) and displays a pop-up with the detailed information.
     * It uses the DataProcessor to retrieve the data point corresponding to the selected coordinates.
     *
     * @param dataProcessor -> the DataProcessor instance responsible for handling the pollution data
     * @param x -> x-coordinate on the map (in pixel values)
     * @param y -> y-coordinate on the map (in pixel values)
     */
    public static void popUpInformation(DataProcessor dataProcessor, double x, double y) {
        // Get the DataPoint for the given coordinates using DataProcessor
        DataPoint dataPoint = dataProcessor.processCoordinates(x, y);

        if (dataPoint != null) {
            // If data is available, show a pop-up with easting, northing, grid code, and pollution value
            DataPopUp.showPopup(x, y, dataPoint.x(), dataPoint.y(), dataPoint.gridCode(), dataPoint.value());
        }
        else
        {
            // If no data is available for the selected coordinates, print a message
            System.out.println("No data available for the selected coordinates.");
        }
    }
}
