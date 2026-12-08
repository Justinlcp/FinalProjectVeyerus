/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.reeves.finalprojectveyerus;


import java.util.function.Consumer;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class SimulationView {

    
    public static final Color[] GENERATION_COLORS = {
        
        Color.web("#1F7A7A"), // generation 0
        Color.web("#2E86C1"), // generation 1
        Color.web("#6C4AB6"), // generation 2
        Color.web("#B0286B"), // generation 3
        Color.web("#D64545"), // generation 4
        Color.web("#34495E")  // generation 5, then the colors repeat
            
           
    };
    

    public static Color colorForGeneration(int generation) {
        return GENERATION_COLORS[Math.floorMod(generation, GENERATION_COLORS.length)];
        
    }
    
    public void render(Pane arenaPane, Environment env) {
        
        render(arenaPane, env, null, null);
    }

    
    public void render(Pane arenaPane, Environment env, Organism selected, Consumer<Organism> onSelect) {
        
        arenaPane.getChildren().clear();

        for (Food f : env.getFood()) {
            Circle dot = new Circle(f.getX(), f.getY(), 3, Color.web("#E0A030"));
            arenaPane.getChildren().add(dot);
        }

        for (Organism o : env.getOrganisms()) {
            double radius = Math.max(4, 3 + o.getGene().getSize() * 1.5);
            
            Circle dot = new Circle(o.getX(), o.getY(), radius, colorForGeneration(o.getGeneration()));
            dot.setStroke(Color.WHITE);
            dot.setStrokeWidth(1);
            
            if (o == selected) {
                dot.setStroke(Color.BLACK);
                dot.setStrokeWidth(3);
            }
            
            if (onSelect != null) {
                dot.setOnMouseClicked(e -> onSelect.accept(o));
            }
            arenaPane.getChildren().add(dot);
        }
        
    }
    
    
}
