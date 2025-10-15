package tsp;

public class TspAlgos {

    public static void main(String[] args) {

        Problem p = new Problem(10);
        Evaluator evaluator = new Evaluator();

        long start = System.currentTimeMillis();
        BruteForce bruteForce = new BruteForce(evaluator);
        bruteForce.solve(p);
        long bf = System.currentTimeMillis();

        Genetic genetic = new Genetic(
            80,
            0.05,
            Genetic.SelectionType.TOURNAMENT,
            Genetic.CrossoverType.ORDERED,
            0.8,
            evaluator
        );
        genetic.solve(p);
        long gen = System.currentTimeMillis();

        AntColony antColony = new AntColony(evaluator);
        antColony.solve(p);

        SimpleACO simpleACO = new SimpleACO(evaluator);
        //simpleACO.solve(p);

        SimulatedAnnealing sa = new SimulatedAnnealing(evaluator);
        sa.solve(p);
        long simAn = System.currentTimeMillis();

        long end = System.currentTimeMillis();

        System.out.println("BF");
        System.out.println("path: %s, dist: %s, steps: %s, time: %s".formatted(
            bruteForce.getSolution(),
            bruteForce.getMin(),
            bruteForce.getSteps(),
            bf - start
        ));

        System.out.println("GEN");
        System.out.println("path: %s, dist: %s, time: %s".formatted(genetic.best, genetic.bestFitness, gen - bf));

        System.out.println("SA");
        System.out.println("path: %s, dist: %s, time: %s".formatted(sa.path, sa.rating, end - gen));

    }
}
