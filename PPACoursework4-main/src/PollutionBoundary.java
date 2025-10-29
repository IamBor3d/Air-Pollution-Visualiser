/**
 * Constants to store limits of "safety" for each pollutant
 * @author Nikhil Kumar, Aaman Ali, Kasthury Aruleesan
 * @version 17/03/2025
 */
public enum PollutionBoundary
{
    NO2("NO2", 20.0,30.0),
    PM25("PM2.5", 12.0,12.5),
    PM10("PM10", 17.5,19.0);

    PollutionBoundary(String pollutant, double medLvl, double highLvl)
    {
        this.pollutant = pollutant;
        this.medLvl = medLvl;
        this.highLvl = highLvl;
    }
    private final String pollutant;
    private final double medLvl;
    private final double highLvl;

    public String Pollutant() { return pollutant; }
    public double MedLvl() { return medLvl; }
    public double HighLvl() { return highLvl; }
}
