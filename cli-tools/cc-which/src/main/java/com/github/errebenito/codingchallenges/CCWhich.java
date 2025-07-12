package com.github.errebenito.codingchallenges;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class CCWhich {
    private final List<String> commands = new ArrayList<>();
    private final String[] path = System.getenv("PATH").split(":");

    void run(String[] args) {
        commands.addAll(Arrays.asList(args));
    }

    List<String> getCommands() {
        return new ArrayList<>(commands);
    }

    String[] getPath() {
        return path;
    }

    public static void main(String[] args) {
        CCWhich ccWhich = new CCWhich();
        ccWhich.run(args);
    }
}