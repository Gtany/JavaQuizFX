package com.mycompany.javaquizfx;

import java.time.LocalDate;

public class Score implements Comparable<Score> {
    private String name;
    private double percent;
    private LocalDate date;
    
public Score(String name, double percent) {
    this.name = name;
    this.percent = percent;
    this.date = LocalDate.now();
}
public Score(String name, double percent, LocalDate date) {
    this.name = name;
    this.percent = percent;
    this.date = date;
}
    
public String getName(){ return name; }
public void setName(String name){ this.name = name; }
public double getPercent() { return percent; }
public void setPercent(double percent){ this.percent = percent; }
public LocalDate getDate(){ return date; }
public void setDate(LocalDate date){ this.date = date; }
    
public String toFileString() { return name + "|" + percent + "|" + date; }
    
public static Score fromFileString(String line) {
    String[] parts = line.split("\\|");
        if (parts.length == 3) {
               
        return new Score( 
            parts[0].trim(),
            Double.parseDouble(parts[1].trim()),
            LocalDate.parse(parts[2].trim()));
        }
        return null;
    }
    @Override
    public int compareTo(Score other) {
        return Double.compare(other.getPercent(), this.getPercent()); // este metodo compra other con this de mayor a menor
    }  
}
    
    

