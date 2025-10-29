import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import javafx.scene.paint.Color;

/**
 * The DataProcessorTest tests the DataProcessor class for errors
 *
 * @author Kasthury Aruleesan
 * @version 1.0 (03/2025)
 */

public class DataProcessorTest
{

    private DataProcessor dataProcessor;

    @BeforeEach
    public void setUp()
    {
        dataProcessor = new DataProcessor();
    }

    @Test
    public void testGetDataSetInitiallyNull()
    {
        assertNull(dataProcessor.getDataSet(), "Expected dataset to be null initially");
    }

    @Test
    public void testLoadDataWithDataSetCSV()
    {
        dataProcessor.loadData("NO2", "2018", false);
        assertNotNull(dataProcessor.getDataSet(), "Expected dataset is not null");
    }

    @Test
    public void testLoadDataWithDataSetAPI()
    {
        dataProcessor.loadData("NO2", "2018", true);
        assertNotNull(dataProcessor.getDataSet(), "Expected dataset is not null");
    }

    @Test
    public void testGetPixelColor()
    {
        dataProcessor.loadData("NO2", "2018", false);
        Color color = dataProcessor.getPixelColor(10, 20);
        assertEquals(PollutionLevel.LOW.Color(), color, "Expected color from PollutionLevel enum");
    }


}

