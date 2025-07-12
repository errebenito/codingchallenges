package com.github.errebenito.codingchallenges;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class CCWhich {
    private final List<String> commands = new ArrayList<>();

    void run(String[] args) {
        commands.addAll(Arrays.asList(args));
    }

    List<String> getCommands() {
        return new ArrayList<>(commands);
    }

    public static void main(String[] args) {
        CCWhich ccWhich = new CCWhich();
        ccWhich.run(args);
    }
}