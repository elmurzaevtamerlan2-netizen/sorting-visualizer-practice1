package ru.sorting;

final class DemoInput {
    private DemoInput() {}

    static String[] withDefault(String[] args) {
        if (args.length == 0) {
            return new String[]{"quick", "3", "-1", "3", "0"};
        }
        return args;
    }
}
