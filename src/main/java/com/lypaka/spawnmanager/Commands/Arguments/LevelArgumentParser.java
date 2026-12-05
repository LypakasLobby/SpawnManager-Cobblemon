package com.lypaka.spawnmanager.Commands.Arguments;

import java.util.ArrayList;
import java.util.List;

public class LevelArgumentParser {

    public static List<Integer> parse (String input) {

        List<Integer> levels = new ArrayList<>();
        for (String part : input.split(",", -1)) {

            if (part.contains("-")) {

                String[] range = part.split("-", -1);
                if (range.length != 2) {

                    throw new IllegalArgumentException("Invalid level range: " + part);

                }
                int min = Integer.parseInt(range[0]);
                int max = Integer.parseInt(range[1]);
                validate(min);
                validate(max);
                if (min > max) {

                    throw new IllegalArgumentException("Invalid level range: " + part);

                }
                for (int level = min; level <= max; level++) {

                    levels.add(level);

                }

            } else {

                int level = Integer.parseInt(part);
                validate(level);
                levels.add(level);

            }

        }
        return levels;

    }

    private static void validate (int level) {

        if (level < 1) {

            throw new IllegalArgumentException("Pokemon levels must be at least 1!");

        }

    }

}
