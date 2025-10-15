package tsp;

import jdk.jshell.EvalException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class BruteForce implements TspSolver {

    private int steps;
    private double min;
    private Problem problem;
    private List<Integer> solution;
    private final Evaluator evaluator;


    public void solve(Problem problem) {

        this.steps = 0;
        this.min = Double.MAX_VALUE;
        this.problem = problem;

        permute(new ArrayList<>(), problem.getCities().size());

        System.out.println(steps);
        System.out.println("%s = %s".formatted(solution, min));
    }

    void permute(List<Integer> selected, int num) {
        if (selected.size() == num) {

            double dist = evaluator.evaluate(selected, problem);
            String flag = "";
            if (dist < min) {
                min = dist;
                solution = selected;
                flag = "*";
            }

            //System.out.println("%s = %s%s".formatted(selected, dist, flag));

            steps++;
            return;
        }
        for (int i = 1; i <= num; i++) {
            if (!selected.contains(i)) {
                List<Integer> newSelected = new ArrayList<>(selected);
                newSelected.add(i);
                permute(newSelected, num);
            }
        }
    }

}
