package tsp;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@RequiredArgsConstructor
public class AntColony implements TspSolver {

    private int cityNum;
    private final double alpha = 1;
    private final double beta = 3;
    private final int MIN_ANT_NUM = 15;
    private int ANT_NUM;
    final int ROUNDS = 30_000;
    private final double q0 = 0.98;
    private double Q;
    private final double evapRate = 0.5;
    private Problem problem;
    private final Evaluator evaluator;
    List<Ant> ants;
    double mostUsedPath = 0;

    private double[][] t;

    void init(Problem problem) {

        this.problem = problem;
        this.cityNum = problem.getCityNumber();

        t = new double[cityNum + 1][cityNum + 1];
        Q = 1;

        final double INIT_T = 1.0 / cityNum / 10;
        for (int i = 1; i <= cityNum; i++) {
            for (int j = 1; j <= cityNum; j++) {
                t[i][j] = INIT_T;
            }
        }

        ANT_NUM = Math.max(cityNum, MIN_ANT_NUM);
    }

    @Override
    public void solve(Problem p) {

        init(p);
        for (int i = 0; i < ROUNDS; i++) {
            walk();
        }

    }

    void walk() {

        ants = prepareAnts(ANT_NUM);
        for (Ant ant : ants) {
            ant.walk();
        }
        updateFeromones(ants);
        display(ants);

    }

    private List<Ant> prepareAnts(int antNum) {
        List<Ant> ants = new ArrayList<>();
        for (int i = 0; i < antNum; i++) {
            Ant ant = new Ant(i, problem.getRandomCity());
            ants.add(ant);
        }
        return ants;
    }

    private void display(List<Ant> ants) {
        Map<Double, Integer> pathF = new HashMap();
        for (Ant ant : ants) {
            double length = evaluator.evaluate(ant.path, problem);
            System.out.println("path: %s, d: %s".formatted(
                ant.path,
                length
            ));
            pathF.put(length, pathF.getOrDefault(length, 0) + 1);
        }
        System.out.println("-----");

        int usage = 0;
        for (Map.Entry<Double, Integer> entry : pathF.entrySet()) {

            double length = entry.getKey();
            int freq = entry.getValue();
            if (freq > usage) {
                usage = freq;
                mostUsedPath = length;
            }

        }

    }

    private void updateFeromones(List<Ant> ants) {

        Collections.sort(
            ants,
            (a1, a2) -> evaluator.evaluate(a1.path, problem).compareTo(evaluator.evaluate(a2.path, problem))
        );
        int elite = (int) 0.9 * ants.size();

        //add by ants
        int a = 0;
        for (Ant ant : ants) {
            ant.updateFeromoneOnPath();
            a++;
            if (a > elite) {
                break;
            }
        }

        //evaporate
        for (int i = 1; i <= cityNum; i++) {
            for (int j = 1; j <= cityNum; j++) {
                t[i][j] = (1 - evapRate) * t[i][j];
            }
        }

    }

    @ToString(onlyExplicitlyIncluded = true)
    @Getter
    class Ant {

        @ToString.Include
        private final int id;
        private Problem.City city;
        private final Random random = new Random();
        private List<Integer> path = new ArrayList<>();

        public Ant(int id, Problem.City city) {
            this.city = city;
            this.id = id;
        }

        void walk() {

            path.clear();
            while (path.size() < problem.getCities().size()) {
                path.add(city.getId());
                city = chooseCity(city);
            }
        }

        void updateFeromoneOnPath() {

            double dist = evaluator.evaluate(path, problem);
            for (int i = 0; i < path.size(); i++) {
                int from = path.get(i);
                int to = path.get((i + 1) % path.size());

                //both ways
                t[from][to] = t[from][to] + Q / dist;
                //t[to][from] = t[to][from] + Q / dist;
            }

        }

        Problem.City chooseCity(Problem.City from) {

            double random = new Random().nextDouble();
            if (random < q0) {
                return chooseCityBasedOnFeromone(from);
            } else {
                return chooseRandom();
            }

        }

        Problem.City chooseRandom() {
            List<Integer> all = new ArrayList<>(problem.getCities().values().stream()
                .map(c -> c.getId())
                .toList());
            all.removeAll(path);

            if (all.isEmpty()) {
                return null;
            }

            int index = random.nextInt(all.size());
            return problem.getCities().get(all.get(index));

        }

        Problem.City chooseCityBasedOnFeromone(Problem.City from) {

            Collection<Problem.City> cities = problem.getCities().values();
            double[] probs = new double[cities.size() + 1];
            double sum = 0;

            for (Problem.City to : cities) {

                if (path.contains(to.getId())) {
                    probs[to.getId()] = 0.0;
                    continue;
                }

                double dist = from.distanceTo(to);
                double feromone = t[from.getId()][to.getId()];
                //System.out.println("fero: %s, 1/dist: %s".formatted(feromone, 1.0 / dist));

                double prob = Math.pow(feromone, alpha) * Math.pow(1.0 / dist, beta);
                probs[to.getId()] = prob;
                sum += prob;
            }

            // norm
            for (int i = 0; i < probs.length; i++) {
                probs[i] = probs[i] / sum;
            }

            int i = selectIndex(probs);
            return problem.getCities().get(i);

        }

        private int selectIndex(double[] probabilities) {

            double rand = random.nextDouble();
            double cumulativeSum = 0.0;

            for (int i = 1; i < probabilities.length; i++) {
                cumulativeSum += probabilities[i];

                if (rand <= cumulativeSum) {
                    return i;
                }
            }

            return probabilities.length - 1;
        }

    }
}
