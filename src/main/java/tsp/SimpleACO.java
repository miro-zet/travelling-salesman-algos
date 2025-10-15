package tsp;

import lombok.ToString;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

public class SimpleACO implements TspSolver {

    private int cityNum;
    private final double alpha = 1;
    private final double beta = 2;
    private final int ROUNDS = 20_000;
    private final double q0 = 1;
    private double Q;
    private final double evapRate = 0.5;
    private final int antNumMin = 20;
    private int antNum;
    private Problem problem;
    private Evaluator evaluator;
    private double[][] t;
    private double[][] d;

    SimpleACO(Evaluator evaluator) {
        this.evaluator = evaluator;
    }

    void init(Problem problem) {

        this.problem = problem;
        cityNum = problem.getCityNumber();
        antNum = Math.max(cityNum, antNumMin);
        d = new double[cityNum][cityNum];
        t = new double[cityNum][cityNum];
        Q = 1;

        for (int i = 0; i < cityNum; i++) {
            for (int j = 0; j < cityNum; j++) {
                d[i][j] = problem.getCities().get(i + 1).distanceTo(problem.getCities().get(j + 1));
            }
        }

        for (int i = 0; i < cityNum; i++) {
            for (int j = 0; j < cityNum; j++) {
                t[i][j] = 1.0 / cityNum;
            }
        }

    }

    @Override
    public void solve(Problem p) {

        init(p);
        for (int i = 0; i < ROUNDS; i++) {
            var ants = setupAnts(antNum);
            walk(ants);
        }


    }

    void walk(List<Ant> ants) {

        for (Ant ant : ants) {
            ant.walk();
            ant.depositFeromone();
        }

        evaporateFeromone();
        print(ants);

    }

    void print(List<Ant> ants) {
        ants.forEach(a -> System.out.println("%s, d: %s)".formatted(
            a.path,
            a.dist()
        )));
        System.out.println("-----");
    }

    void evaporateFeromone() {
        for (int i = 0; i < cityNum; i++) {
            for (int j = 0; j < cityNum; j++) {
                t[i][j] = (1 - evapRate) * t[i][j];
            }
        }
    }

    List<Ant> setupAnts(int antNum) {

        Random random = new Random();
        List<Ant> ants = new ArrayList<>();
        for (int i = 0; i < antNum; i++) {
            Ant ant = new Ant();
            ant.node = random.nextInt(cityNum);
            ants.add(ant);
        }

        return ants;

    }

    @ToString(onlyExplicitlyIncluded = true)
    class Ant {

        Random random = new Random();
        List<Integer> path = new ArrayList<>();
        @ToString.Include
        int node;

        void walk() {

            while (path.size() < problem.getCities().size()) {
                path.add(node);
                node = chooseNode(node);
            }

        }

        int chooseNode(int from) {

            double prob = random.nextDouble();
            if (prob < q0) {
                return chooseCityBasedOnFeromone(from);
            } else {
                return chooseRandom();
            }

        }

        int chooseRandom() {
            List<Integer> all = IntStream.range(0, cityNum).boxed()
                .toList();
            all.removeAll(path);

            if (all.isEmpty()) {
                return -1;
            }

            int index = random.nextInt(all.size());
            return all.get(index);

        }

        int chooseCityBasedOnFeromone(int from) {

            double[] probs = new double[cityNum];
            double sum = 0;

            for (int to = 0; to < cityNum; to++) {
                if (to == from) {
                    probs[to] = 0.0;
                    continue;
                }

                if (path.contains(to)) {
                    probs[to] = 0.0;
                    continue;
                }

                double dist = d[from][to];
                double feromone = t[from][to];

                double prob = Math.pow(feromone, alpha) * Math.pow(1.0 / dist, beta);
                probs[to] = prob;
                sum += prob;
            }

            // norm
            for (int i = 0; i < probs.length; i++) {
                probs[i] = probs[i] / sum;
            }

            int i = selectIndex(probs);
            return i;

        }

        private int selectIndex(double[] probabilities) {

            double rand = random.nextDouble();
            double cumulativeSum = 0.0;

            for (int i = 0; i < probabilities.length; i++) {
                cumulativeSum += probabilities[i];

                if (rand <= cumulativeSum) {
                    return i;
                }
            }

            return probabilities.length - 1;
        }

        double dist() {
            double dist = 0.0;
            for (int i = 0; i < path.size(); i++) {
                double edge = d[path.get(i)][path.get((i + 1) % cityNum)];
                dist += edge;
            }
            return dist;
        }

        void depositFeromone() {

            double dist = dist();
            for (int i = 0; i < path.size(); i++) {
                int from = path.get(i);
                int to = path.get((i + 1) % cityNum);
                t[from][to] = t[from][to] + Q / dist;
            }
        }

    }
}
