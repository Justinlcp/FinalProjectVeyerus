/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.reeves.finalprojectveyerus;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;

public class MainController {

    @FXML private Label statusLabel;
    @FXML private Label populationLabel;
    @FXML private Label foodLabel;
    @FXML private Label avgSpeedLabel;
    @FXML private Label generationLabel;
    @FXML private Label avgEfficiencyLabel;
    @FXML private Label avgSizeLabel;

    @FXML private Slider speedSlider;
    @FXML private Slider foodSlider;
    @FXML private Label speedValueLabel;
    @FXML private Label foodValueLabel;
    @FXML private Slider populationSlider;
    @FXML private Label populationValueLabel;
    
    @FXML private Label inspectorLabel;
    @FXML private Pane arenaPane;
    @FXML private HBox legendBox;
    

    @FXML private Button startButton;
    @FXML private Button pauseButton;
    @FXML private Button resetButton;

    @FXML private LineChart<Number, Number> populationChart;
    @FXML private LineChart<Number, Number> geneChart;

    private final XYChart.Series<Number, Number> populationSeries = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> speedSeries = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> efficiencySeries = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> sizeSeries = new XYChart.Series<>();

    private static final double ARENA_W = 600;
    private static final double ARENA_H = 400;
    
    private static final int MAX_POINTS = 300;
    private static final int GENE_SAMPLE_EVERY = 5;

    private final SimulationView view = new SimulationView();
    private SimulationEngine engine;
    private AnimationTimer timer;
    private ControlPanelView controls;
    private Organism selected;
    private boolean running = false;

    @FXML
    public void initialize() {
        controls = new ControlPanelView(foodSlider, populationSlider, speedSlider);

        resetButton.setOnAction(e -> onReset());
        startButton.setOnAction(e -> onStart());
        pauseButton.setOnAction(e -> onPause());

        speedValueLabel.textProperty().bind(speedSlider.valueProperty().asString("%.0f"));
        foodValueLabel.textProperty().bind(foodSlider.valueProperty().asString("%.0f"));
        populationValueLabel.textProperty().bind(populationSlider.valueProperty().asString("%.0f"));

        controls.onFoodChanged(chance -> {
            if (engine != null) engine.setFoodRespawnChance(chance);
        });

        populationSeries.setName("Population");
        populationChart.getData().add(populationSeries);
        speedSeries.setName("Speed");
        efficiencySeries.setName("Efficiency");
        sizeSeries.setName("Size");
        geneChart.getData().addAll(speedSeries, efficiencySeries, sizeSeries);

        buildLegend();

        timer = new AnimationTimer() {
            private long last = 0;

            @Override
            public void handle(long now) {
                double ticksPerSecond = Math.max(1, controls.getSpeed() * 6);
                if (now - last >= 1_000_000_000L / ticksPerSecond) {
                    last = now;
                    try {
                        step();
                    } catch (RuntimeException ex) {
                        stopRunning("Stopped because of an error");
                        showError("The simulation stopped because of an error: " + ex.getMessage());
                    }
                }
            }
        };

        onReset();
    }

    private void step() {
        engine.tick();
        Environment env = engine.getEnvironment();
        int tick = engine.getTickCount();

        populationSeries.getData().add(new XYChart.Data<>(tick, env.getOrganisms().size()));
        trim(populationSeries);

        if (tick % GENE_SAMPLE_EVERY == 0 && !engine.isExtinct()) {
            speedSeries.getData().add(new XYChart.Data<>(tick, env.averageSpeed()));
            efficiencySeries.getData().add(new XYChart.Data<>(tick, env.averageFoodEfficiency()));
            sizeSeries.getData().add(new XYChart.Data<>(tick, env.averageSize()));
            trim(speedSeries);
            trim(efficiencySeries);
            trim(sizeSeries);
        }

        refresh();

        if (engine.isExtinct()) {
            stopRunning("Colony extinct - press Reset");
        }
    }

    private void trim(XYChart.Series<Number, Number> series) {
        if (series.getData().size() > MAX_POINTS) {
            series.getData().remove(0);
        }
    }

    private void onReset() {
        timer.stop();
        running = false;
        selected = null;
        populationSeries.getData().clear();
        speedSeries.getData().clear();
        efficiencySeries.getData().clear();
        sizeSeries.getData().clear();

        int population = Math.max(1, controls.getPopulationCount());
        int food = Math.max(0, controls.getFoodCount());

        Environment env = new Environment(ARENA_W, ARENA_H);
        for (int i = 0; i < population; i++) {
            Gene gene = new Gene(1 + Math.random() * 3, 0.5 + Math.random(), 1 + Math.random() * 3);
            env.addOrganism(new Organism(Math.random() * ARENA_W, Math.random() * ARENA_H, 50, gene));
        }
        for (int i = 0; i < food; i++) {
            env.addFood(new Food(Math.random() * ARENA_W, Math.random() * ARENA_H, 20));
        }

        engine = new SimulationEngine(env);
        engine.setFoodRespawnChance(controls.getFoodRespawnChance());

        statusLabel.setText("Ready");
        updateButtons();
        refresh();
    }

    private void onStart() {
        if (running) return;
        if (engine.isExtinct()) {
            statusLabel.setText("Colony extinct - press Reset");
            return;
        }
        running = true;
        timer.start();
        statusLabel.setText("Running");
        updateButtons();
    }

    private void onPause() {
        if (!running) return;
        stopRunning("Paused");
    }

    private void stopRunning(String status) {
        timer.stop();
        running = false;
        statusLabel.setText(status);
        updateButtons();
    }

    private void updateButtons() {
        startButton.setDisable(running);
        pauseButton.setDisable(!running);
    }

    private void select(Organism o) {
        selected = o;
        refresh();
    }

    private void refresh() {
        Environment env = engine.getEnvironment();
        view.render(arenaPane, env, selected, this::select);

        boolean empty = env.getOrganisms().isEmpty();
        populationLabel.setText("Population: " + env.getOrganisms().size());
        foodLabel.setText("Food: " + env.getFood().size());
        generationLabel.setText("Generation: " + engine.getGeneration());
        avgSpeedLabel.setText(empty ? "Avg speed: -" : String.format("Avg speed: %.2f", env.averageSpeed()));
        avgEfficiencyLabel.setText(empty ? "Avg efficiency: -" : String.format("Avg efficiency: %.2f", env.averageFoodEfficiency()));
        avgSizeLabel.setText(empty ? "Avg size: -" : String.format("Avg size: %.2f", env.averageSize()));

        updateInspector();
    }

    private void updateInspector() {
        if (selected == null) {
            inspectorLabel.setText("Pause, then click an organism to inspect it");
        } else if (!selected.isAlive()) {
            inspectorLabel.setText("Selected organism has died");
        } else {
            Gene g = selected.getGene();
            inspectorLabel.setText(String.format(
                "Selected: generation %d | energy %.0f | speed %.2f | efficiency %.2f | size %.2f",
                selected.getGeneration(), selected.getEnergy(),
                g.getSpeed(), g.getFoodEfficiency(), g.getSize()));
            
        }
        
    }

    private void buildLegend() {
        legendBox.getChildren().clear();
        for (int g = 0; g < SimulationView.GENERATION_COLORS.length; g++) {
            Circle dot = new Circle(6, SimulationView.colorForGeneration(g));
            HBox item = new HBox(5, dot, new Label("Gen " + g));
            item.setAlignment(Pos.CENTER_LEFT);
            legendBox.getChildren().add(item);
            
        }
        Label note = new Label("(colors repeat after Gen 5)");
        note.getStyleClass().add("hint");
        legendBox.getChildren().add(note);
    }
    

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
    
    
}
