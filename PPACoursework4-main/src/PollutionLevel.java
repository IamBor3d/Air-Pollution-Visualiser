import javafx.scene.paint.Color;
/**
 * Constants for the Pollution levels
 * Holds the colour and a string to display the level
 * Undefined - Grey, Either data is missing or it is excluded from the map through the filter
 * Low - Green, a safe level of pollution
 * Medium - Yellow, A cause for concern
 * High - Red, Dangerous levels of pollution specific areas should be targeted
 * @author Aaman Ali
 * @Version 14/03/2025
 */
public enum PollutionLevel
{
    UNDEFINED(Color.rgb(0,0,0,.15), "UNDEFINED"),
    LOW(Color.rgb(0, 255, 0,.33),"LOW"),
    MEDIUM(Color.rgb(255, 200, 0,.33),"MEDIUM"),
    HIGH(Color.rgb(255, 0, 0,.33),"HIGH");

    PollutionLevel(Color color,String level)
    {
        this.color = color;
        this.level = level;
    }
    private final Color color;
    private final String level;

    public Color Color () { return color; }
    public String toString () { return level; }
}
