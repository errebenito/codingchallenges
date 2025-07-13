package com.github.errebenito.codingchallenges;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CCWhich {
    private final List<String> commands = new ArrayList<>();
    private static final String PATH = System.getenv("PATH");
    private final String[] pathContents = PATH.split(File.pathSeparator);

    void run(String[] args) {
        commands.addAll(Arrays.asList(args));

        Map<String, Optional<String>> commandPaths = resolveCommands();

        commandPaths.forEach((command, path) -> {
            path.ifPresentOrElse(
                System.out::println,
                () -> System.err.println("ccwhich: no " + command + " in (" + PATH + ")")
            );
        });
    }

    private Map<String, Optional<String>> resolveCommands() {
        Map<String, Optional<String>> commandPaths = new LinkedHashMap<>();

        for (String command : commands) {
            commandPaths.put(command, findFirstMatch(command));
        }

        return commandPaths;
    }

    private Optional<String> findFirstMatch(String command) {
        return Arrays.stream(pathContents)
                .map(dir -> new File(dir, command))
                .filter(File::isFile)
                .filter(File::canExecute)
                .map(File::getAbsolutePath)
                .findFirst();
    }

    List<String> getCommands() {
        return new ArrayList<>(commands);
    }

    String[] getPathContents() {
        return pathContents;
    }

    public static void main(String[] args) {
        CCWhich ccWhich = new CCWhich();
        ccWhich.run(args);
    }
}