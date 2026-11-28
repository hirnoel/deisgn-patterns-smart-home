package com.smarthome.sensors;

public class SmartSmokeDetector {
    private String location; 
    private boolean smoke_detected;

    public SmartSmokeDetector(String location){
        this.location = location;
        this.smoke_detected = false; 
    }

    public String getLocation(){return this.location;}

    public boolean getDetectorStatus(){return this.smoke_detected;}
    
    public void setDetectorStatus(boolean status){this.smoke_detected = status;}

    public void detectSmoke(){
        if (!smoke_detected) {
            this.smoke_detected = true;
            System.out.println("\n[" + location + " Smoke detector] smoke detected!");
        }

    }
}
