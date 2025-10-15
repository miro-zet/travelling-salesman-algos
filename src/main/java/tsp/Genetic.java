package tsp;

import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.apache.commons.math3.util.Pair;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;

@RequiredArgsConstructor
public class Genetic implements TspSolver {

    private final int populationSize;
    private final double mutationProbability;
    private final SelectionType selectionType;
    private final CrossoverType crossoverType;
    private final double crossoverRate;
    private final Evaluator evaluator;
    private Problem problem;
    Member best;
    double bestFitness;
    Population population;
    static final int GENERATION_NUM = 200;

    void init(Problem problem) {
        this.problem = problem;
        this.population = new Population();
    }

    @Override
    public void solve(Problem problem) {

        init(problem);

        for (int i = 0; i < GENERATION_NUM; i++) {
            createNextGeneration();
            System.out.println("best: %s, eval: %s".formatted(best, bestFitness));
        }

    }

    void createNextGeneration() {
        population = population.crossover();
        best = population.getBest();
        bestFitness = evaluator.evaluate(best.genome, problem);
    }

    enum SelectionType {
        TOURNAMENT,
        WHEEL_OF_FORTUNE
    }

    enum CrossoverType {
        PARTIALLY_MAPPED,
        ORDERED
    }

    class Population {

        final int tournamentSize = 3;
        List<Member> members = new ArrayList<>();

        Population() {
            for (int i = 0; i < populationSize; i++) {
                members.add(new Member(problem.getCities().size()));
            }
        }

        Population crossover() {

            order();
            int toKeep = (int) Math.round(members.size() * (1 - crossoverRate));
            if ((members.size() - toKeep) % 2 == 1) {
                toKeep = toKeep - 1;               //to have event number of parents
            }
            Population newPopulation = new Population();
            newPopulation.members.clear();
            for (int i = 0; i < toKeep; i++) {
                newPopulation.members.add(members.get(i));
            }

            int parentNum = members.size() - toKeep;
            List<Pair<Member, Member>> parentPairs =
                switch (selectionType) {
                    case TOURNAMENT -> selectedByTournament(parentNum);
                    case WHEEL_OF_FORTUNE -> selectedByWheel();
                };

            for (Pair<Member, Member> parents : parentPairs) {
                newPopulation.members.addAll(parents.getFirst().crossover(parents.getSecond()));
            }
            return newPopulation;
        }

        List<Pair<Member, Member>> selectedByTournament(int parentNum) {

            List<Pair<Member, Member>> parentPairs = new ArrayList<>();
            for (int i = 0; i < parentNum; i = i + 2) {
                Member parent1 = selectByTournament(null);
                Member parent2 = selectByTournament(parent1);
                parentPairs.add(Pair.create(parent1, parent2));
            }
            return parentPairs;
        }

        Member selectByTournament(Member notThat) {
            int tried = 0;
            Random r = new Random();
            Member winner = null;
            double winnerScore = Double.MAX_VALUE;

            while (tried < tournamentSize) {
                Member m = members.get(r.nextInt(members.size()));
                if (m.equals(notThat)) {
                    continue;
                }

                double score = evaluator.evaluate(m.genome, problem);
                if (score < winnerScore) {
                    winner = m;
                    winnerScore = score;
                }
                tried++;
            }

            return winner;
        }

        List<Pair<Member, Member>> selectedByWheel() {
            return null;
        }

        void order() {
            Collections.sort(
                members,
                (m1, m2) -> evaluator.evaluate(m1.genome, problem).compareTo(evaluator.evaluate(m2.genome, problem))
            );
        }

        Member getBest() {
            order();
            return members.get(0);
        }

    }

    @EqualsAndHashCode
    @ToString
    class Member {

        final List<Integer> genome = new ArrayList<>();

        Member(int genomeSize) {
            Random random = new Random();
            for (int i = 1; i <= genomeSize; i++) {
                genome.add(random.nextInt(genome.size() + 1), i);
            }
        }

        void clean() {
            for (int i = 0; i < genome.size(); i++) {
                genome.set(i, 0);
            }
        }

        List<Member> crossover(Member other) {
            return switch (crossoverType) {
                case ORDERED -> orderedChildren(other);
                case PARTIALLY_MAPPED -> partiallyMappedChildren(other);
            };
        }

        List<Member> orderedChildren(Member other) {

            Random r = new Random();
            Member child1 = new Member(genome.size());
            Member child2 = new Member(genome.size());
            child2.clean();
            child1.clean();

            int point1 = r.nextInt(1, genome.size() / 2);
            int point2 = r.nextInt(genome.size() / 2, genome.size());

            for (int i = point1; i < point2; i++) {
                child1.genome.set(i, genome.get(i));
                child2.genome.set(i, other.genome.get(i));
            }

            Queue<Integer> child1Bag = new ArrayDeque<>(other.genome);
            Queue<Integer> child2Bag = new ArrayDeque<>(genome);

            for (int i = 0; i < genome.size(); i++) {
                fillFromBag(child1, i, child1Bag);
                fillFromBag(child2, i, child2Bag);
            }

            mutate(child1);
            mutate(child2);

            return List.of(child1, child2);
        }

        void mutate(Member child) {
            Random r = new Random();
            double p = r.nextDouble();

            if (p < mutationProbability) {
                child.mutate();
            }

        }

        void mutate() {
            Random r = new Random();
            int index1 = r.nextInt(genome.size());
            int index2 = r.nextInt(genome.size());

            int value1 = genome.get(index1);
            int value2 = genome.get(index2);

            genome.set(index1, value2);
            genome.set(index2, value1);
        }

        void fillFromBag(Member child, int index, Queue<Integer> bag) {
            if (child.genome.get(index) == 0) {
                boolean isSelected = false;
                while (!isSelected) {
                    int value = bag.poll();
                    if (!child.genome.contains(value)) {
                        child.genome.set(index, value);
                        isSelected = true;
                    }
                }
            }
        }

        List<Member> partiallyMappedChildren(Member other) {
            Random r = new Random();
            Member child1 = new Member(genome.size());
            Member child2 = new Member(genome.size());
            child2.clean();
            child1.clean();

            int point1 = r.nextInt(1, genome.size() / 2);
            int point2 = r.nextInt(genome.size() / 2, genome.size());

            Map<Integer, Integer> map1 = new HashMap<>();
            Map<Integer, Integer> map2 = new HashMap<>();
            for (int i = point1; i < point2; i++) {
                child1.genome.set(i, genome.get(i));
                child2.genome.set(i, other.genome.get(i));
                map1.put(genome.get(i), other.genome.get(i));
                map2.put(other.genome.get(i), genome.get(i));
            }

            for (int i = 0; i < genome.size(); i++) {
                fillFromMap(child1, other, i, map1);
                fillFromMap(child2, this, i, map2);
            }

            mutate(child1);
            mutate(child2);

            return List.of(child1, child2);
        }

        void fillFromMap(Member child, Member other, int index, Map<Integer, Integer> map) {
            if (child.genome.get(index) == 0) {
                int candidate = other.genome.get(index);
                if (!child.genome.contains(candidate)) {
                    child.genome.set(index, candidate);
                } else {
                    child.genome.set(index, map.get(candidate));
                }
            }
        }

    }
}
