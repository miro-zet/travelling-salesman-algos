package tsp;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TspVizualizator extends Application {

    final int width = 1000;
    final int height = 700;
    final int cityNum = 11;
    List<Integer> prev = new ArrayList<>();
    Problem p;
    String algo;
    AntColony aco;
    SimulatedAnnealing annealing;
    Evaluator evaluator;
    Genetic gen;
    Timeline timeline;
    int steps;

    @Override
    public void start(Stage primaryStage) {

        Problem.width = width;
        Problem.height = height - 100;
        algo = "ACO";

        Canvas canvas = new Canvas(width, height);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        evaluator = new Evaluator();

        init(gc);
        initAlgos();

        ComboBox<String> combo = new ComboBox();
        combo.getItems().addAll(List.of("SA", "ACO", "G"));
        combo.setOnAction(event -> algo = combo.getValue());
        combo.setValue("ACO");

        TextField dist = new TextField();
        TextField stepNum = new TextField();
        Label stepNumLabel = new Label("step");
        Label distLabel = new Label("dist");

        Button start = new Button("start");
        start.setOnAction(event -> algo(gc, p, dist, stepNum));

        Button step = new Button("step");
        step.setOnAction(event -> step(gc, p, dist, stepNum));

        Button reset = new Button("reset");
        reset.setOnAction(event -> init(gc));

        Button stop = new Button("stop");
        stop.setOnAction(event -> stopVisualization());

        Button clear = new Button("clear");
        clear.setOnAction(event -> init(gc, p));

        HBox hBox = new HBox(10);
        hBox.getChildren().add(combo);
        hBox.getChildren().add(start);
        hBox.getChildren().add(step);
        hBox.getChildren().add(reset);
        hBox.getChildren().add(stop);
        hBox.getChildren().add(clear);
        hBox.getChildren().add(distLabel);
        hBox.getChildren().add(dist);
        hBox.getChildren().add(stepNumLabel);
        hBox.getChildren().add(stepNum);

        VBox root = new VBox();
        root.getChildren().add(canvas);
        root.getChildren().add(hBox);
        Scene scene = new Scene(root, width + 50, height + 100);

        primaryStage.setTitle("TSP Visualizer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    void algo(GraphicsContext gc, Problem p, TextField dist, TextField stepNum) {
        switch (algo) {
            case "SA" -> algo(gc, p, dist, stepNum, annealing.STEPS, 50);
            case "ACO" -> algo(gc, p, dist, stepNum, aco.ROUNDS, 200);
            case "G" -> algo(gc, p, dist, stepNum, gen.GENERATION_NUM, 200);
            default -> System.out.println("unsupported algorithm");
        }
    }


    void algo(GraphicsContext gc, Problem p, TextField dist, TextField stepNum, int totalSteps, int pause) {

        timeline = new Timeline(new KeyFrame(
            Duration.millis(pause),
            event -> step(gc, p, dist, stepNum)
        ));
        timeline.setCycleCount(totalSteps);
        timeline.play();

    }

    void step(GraphicsContext gc, Problem p, TextField dist, TextField stepNum) {

        steps++;
        stepNum.setText("" + steps);
        switch (algo) {
            case "ACO" -> stepAco(gc, p, dist);
            case "SA" -> stepAnnealing(gc, p, dist);
            case "G" -> stepGen(gc, p, dist);
            default -> System.out.println("unknown algo");
        }
    }

    void stepGen(GraphicsContext gc, Problem p, TextField dist) {
        gen.createNextGeneration();
        var best = gen.best;
        var population = gen.population;

        init(gc, p);
        drawPopulation(gc, p, population);
        drawBestMember(gc, p, best);
        dist.setText("" + evaluator.evaluate(best.genome, p));
    }

    void stepAco(GraphicsContext gc, Problem p, TextField dist) {

        aco.walk();
        var ants = aco.ants;
        Map<Set<Integer>, Integer> edgeNums = new HashMap<>();

        for (AntColony.Ant ant : ants) {
            var path = ant.getPath();
            for (int i = 0; i < path.size(); i++) {
                int from = path.get(i);
                int to = path.get((i + 1) % path.size());
                if (from == to) {
                    System.out.println("!!!!");
                }
                Set<Integer> edge = Set.of(from, to);
                edgeNums.put(edge, edgeNums.getOrDefault(edge, 0) + 1);
            }
        }

        drawEdges(gc, p, edgeNums);
        dist.setText(aco.mostUsedPath + "");

    }

    void stepAnnealing(GraphicsContext gc, Problem p, TextField dist) {
        annealing.step(p);
        var path = annealing.path;
        var d = annealing.rating;

        drawPath(gc, p, prev, Color.WHITE, 4);
        drawPath(gc, p, prev, Color.gray(0.5), 1);
        drawPath(gc, p, path, Color.BLACK, 3);
        dist.setText("%s".formatted(d));
        prev = path;
    }

    void initAlgos() {

        annealing = new SimulatedAnnealing(evaluator);
        annealing.init(p);

        aco = new AntColony(evaluator);
        aco.init(p);

        gen = new Genetic(
            100,
            0.05,
            Genetic.SelectionType.TOURNAMENT,
            Genetic.CrossoverType.ORDERED,
            0.85,
            evaluator
        );
        gen.init(p);
    }

    void init(GraphicsContext gc) {

        p = new Problem(cityNum);
        init(gc, p);

    }

    void init(GraphicsContext gc, Problem p) {
        gc.clearRect(0, 0, width, height);
        gc.setFill(Color.RED);

        for (Problem.City city : p.getCities().values()) {
            gc.fillOval(city.getPosition().getX() - 10, city.getPosition().getY() - 10, 20, 20);
        }
    }

    void stopVisualization() {
        timeline.stop();
        initAlgos();
        steps = 0;
    }

    void drawPopulation(GraphicsContext gc, Problem p, Genetic.Population population) {

        for (Genetic.Member member : population.members) {
            var genome = member.genome;
            drawPath(gc, p, genome, Color.gray(0.5), 1);
        }

    }

    void drawBestMember(GraphicsContext gc, Problem p, Genetic.Member best) {

        var genome = best.genome;
        drawPath(gc, p, genome, Color.BLACK, 5);

    }

    void drawEdges(GraphicsContext gc, Problem p, Map<Set<Integer>, Integer> edgeNums) {

        init(gc, p);
        for (Map.Entry<Set<Integer>, Integer> edge : edgeNums.entrySet()) {
            List<Integer> e = new ArrayList<>(edge.getKey());
            var from = p.getCities().get(e.get(0));
            var to = p.getCities().get(e.get(1));

            gc.setLineWidth(edge.getValue());
            gc.strokeLine(
                from.getPosition().getX(),
                from.getPosition().getY(),
                to.getPosition().getX(),
                to.getPosition().getY()
            );
        }

    }


    void drawPath(GraphicsContext gc, Problem p, List<Integer> path, Color color, int width) {

        gc.setStroke(color);
        gc.setLineWidth(width);

        for (int i = 0; i < path.size(); i++) {
            Problem.City from = p.getCities().get(path.get(i));
            Problem.City to = p.getCities().get((path.get((i + 1) % cityNum)));
            gc.strokeLine(
                from.getPosition().getX(),
                from.getPosition().getY(),
                to.getPosition().getX(),
                to.getPosition().getY()
            );
        }

    }

    public static void main(String[] args) {
        launch(args);
    }
}
