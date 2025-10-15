package tsp;

import lombok.Data;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Getter
public class Problem {

    private final int cityNumber;
    static int width = 1000;
    static int height = 500;
    private Map<Integer, City> cities = new HashMap<>();
    private double[][] distanceMatrix;

    Problem(int cityNumber) {
        this.cityNumber = cityNumber;
        this.distanceMatrix = new double[cityNumber + 1][cityNumber + 1];
        for (int i = 1; i <= cityNumber; i++) {
            cities.put(i, new City(i));
        }
        for (int i = 1; i <= cityNumber; i++) {
            for (int j = 1; j <= cityNumber; j++) {
                distanceMatrix[i][j] = cities.get(i).distanceTo(cities.get(j));
            }
        }
    }

    public City getRandomCity() {
        int randomCityNumber = new Random().nextInt(1, cityNumber + 1);
        return cities.get(randomCityNumber);
    }

    public String toString() {
        return cities.values().toString();
    }


    @Data
    static class City {
        private final int id;
        private final Position position;

        City(int id) {
            Random random = new Random();
            this.id = id;
            this.position = new Position(random.nextInt(width), random.nextInt(height));
        }

        double distanceTo(City city) {
            return position.distanceTo(city.position);
        }

        public String toString() {
            return String.valueOf(id);
        }
    }

    @Data
    static class Position {
        private final int x;
        private final int y;

        double distanceTo(Position position) {
            return Math.sqrt(Math.pow(x - position.x, 2) + Math.pow(y - position.y, 2));
        }
    }
}
