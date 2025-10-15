package tsp;

import java.util.List;

public class Evaluator {

    public Double evaluate(List<Integer> selected, Problem problem) {

        double rating = 0;
        for (int i = 0; i < selected.size(); i++) {
            Problem.City from = problem.getCities().get(selected.get(i));
            Problem.City to = problem.getCities().get(selected.get((i + 1) % selected.size()));
            rating = rating + from.distanceTo(to);
        }
        return rating;
    }
}
