package tsp;

import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

@RequiredArgsConstructor
public class SimulatedAnnealing implements TspSolver {

    final Evaluator evaluator;
    double T_INIT = 50_000;
    double T = T_INIT;
    final int STEPS = 5_000;
    Random rand = new Random();
    double alpha = 0.97;
    List<Integer> path;
    double rating;
    Problem p;

    @Override
    public void solve(Problem p) {

        init(p);
        for (int i = 0; i < STEPS; i++) {
            step(p);
        }

    }

    void init(Problem p) {
        this.p = p;
        int cityNum = p.getCityNumber();
        path = IntStream.rangeClosed(1, cityNum).boxed()
            .toList();

    }

    void step(Problem p) {

        List<Integer> change = swapN(path, 3);
        rating = evaluator.evaluate(path, p);
        double changeRating = evaluator.evaluate(change, p);

        System.out.println("path: %s, dist: %s".formatted(path, rating));
        if (changeRating < rating) {
            path = change;
        } else {
            double prob = Math.exp(-1 * (changeRating - rating) / T);
            double x = rand.nextDouble();
            if (x < prob) {
                path = change;
            }
        }

        T = T * alpha;


    }

    List<Integer> change(List<Integer> path, double t) {
        if (t > 0.4 * T_INIT) {
            return swap(path);
        }
        return reverse2(path);
    }

    List<Integer> swapN(List<Integer> path, int N) {
        double min = Double.MAX_VALUE;
        List<Integer> change = null;
        for (int i = 0; i < N; i++) {
            var candidate = swap(path);
            var dist = evaluator.evaluate(candidate, p);
            if (dist < min) {
                min = dist;
                change = candidate;
            }
        }

        return change;
    }

    List<Integer> reverse2(List<Integer> path) {

        int index = rand.nextInt(path.size());
        int size = path.size();

        List<Integer> change = new ArrayList<>(path);

        change.set(index, path.get((index + 2) % size));
        change.set((index + 2) % size, path.get(index));

        return change;

    }

    List<Integer> swap(List<Integer> path) {
        int index1 = rand.nextInt(path.size());
        int index2 = rand.nextInt(path.size());

        List<Integer> change = new ArrayList<>(path);
        change.set(index1, path.get(index2));
        change.set(index2, path.get(index1));

        return change;


    }
}
