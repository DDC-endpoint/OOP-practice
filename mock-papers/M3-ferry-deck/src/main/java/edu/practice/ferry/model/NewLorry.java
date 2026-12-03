package edu.practice.ferry.model;

/** Request body of POST /vehicles/lorry. A plain class: Jackson uses the no-arg constructor and the setters. */
public class NewLorry {
    private long id;
    private int lengthCm;
    private int weightKg;
    private int axles;
    private boolean hazardousLoad;

    public NewLorry() { }

    public NewLorry(long id, int lengthCm, int weightKg, int axles, boolean hazardousLoad) {
        this.id = id;
        this.lengthCm = lengthCm;
        this.weightKg = weightKg;
        this.axles = axles;
        this.hazardousLoad = hazardousLoad;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public int getLengthCm() { return lengthCm; }
    public void setLengthCm(int lengthCm) { this.lengthCm = lengthCm; }
    public int getWeightKg() { return weightKg; }
    public void setWeightKg(int weightKg) { this.weightKg = weightKg; }
    public int getAxles() { return axles; }
    public void setAxles(int axles) { this.axles = axles; }
    public boolean isHazardousLoad() { return hazardousLoad; }
    public void setHazardousLoad(boolean hazardousLoad) { this.hazardousLoad = hazardousLoad; }
}
