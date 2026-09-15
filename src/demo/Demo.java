package demo;

import collection.HashCollection;
import collection.HashSet;
import collection.HashMultiSet;
import collection.MultiSet;
import collection.UniqueSet;

public class Demo {
    public static void main(String[] args) {
        UniqueSet<String> cities = new HashSet<>();

        cities.add("Москва");
        cities.add("Воронеж");
        cities.add("Москва");
        cities.add(null);

        System.out.println("HashSet: " + cities);
        System.out.println("size = " + cities.size());
        System.out.println("contains Воронеж = " + cities.contains("Воронеж"));
        System.out.println("contains null = " + cities.contains(null));

        cities.remove("Москва");
        System.out.println("after remove Москва: " + cities);

        for (String city : cities) {
            System.out.println("city: " + city);
        }

        MultiSet<String> fruits = new HashMultiSet<>();

        fruits.add("Яблоко", 3);
        fruits.add("Груша");
        fruits.add("Яблоко");

        System.out.println("HashMultiSet: " + fruits);
        System.out.println("size = " + fruits.size());
        System.out.println("uniqueSize = " + fruits.uniqueSize());
        System.out.println("countOf Яблоко = " + fruits.countOf("Яблоко"));

        fruits.remove("Яблоко");
        System.out.println("after remove one Яблоко: " + fruits);

        fruits.removeAll("Груша");
        System.out.println("after removeAll Груша: " + fruits);

        for (String fruit : fruits) {
            System.out.println("fruit: " + fruit);
        }

        printInfo(cities);
        printInfo(fruits);

        try {
            UniqueSet<String> invalid = new HashSet<>(-5);
            System.out.println(invalid);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка создания: " + e.getMessage());
        }

        try {
            HashMultiSet<String> invalidFruits = new HashMultiSet<>();
            invalidFruits.add("Апельсин", 0);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка количества: " + e.getMessage());
        }
    }

    private static void printInfo(HashCollection<?> collection) {
        System.out.println("class = " + collection.getClass().getSimpleName());
        System.out.println("content = " + collection);
        System.out.println("size = " + collection.size());
        System.out.println("isEmpty = " + collection.isEmpty());
    }
}