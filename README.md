# FinalProjectVeyerus Overview

Description:
VeyeRus is a JavaFX simulation of a colony of viruses. The aforementioned are programmed to move to the closest food source, reproduce after hitting a set goal, using energy doing so which runs the risk of death if said energy completely depletes. Plus, with each organism having proprietary speed, size, and food efficiency genes, analyzing how a colony change over time in different environmental conditions is made easy.

Required software:
 A JDK (Java 11 minimum, Java 21 recommended)
 Maven
 Various javafx-XXXXX-13.jar dependencies (base, graphics, controls, fxml) and javafx-graphics-13-win.jar 
 (also NetBeans to use the IDE)

 How to run:
 
 - opening and running
Download repo
Extract zip
Open "FinalProjectVeyerus" project in NetBeans
Run the project

- using the app
start/pause - starts and pauses the simulation
reset - creates a new simulation seed, a new colony and environment 
speed - controls how quickly the simulations ticks happen
food - controls food spawn chance, can be set to a specific amount
population - how many organisms created at the start
inspector - click on an organism to inspect its energy, genes and generation


 
Teamwork summary:
Justin - Gene, Organism, Food, Environment, MovementController, ReproductionManager, Simulation Engine
Reeves - Project Structure, App, MainController, SimulationView, ControlPanelView, FXML Layout, CSS
Both - Integration, testing, documentation, presentation preparation
