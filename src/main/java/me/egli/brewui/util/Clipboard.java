package me.egli.brewui.util;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class Clipboard {
    private static Supplier<String> getter = () -> "";
    private static Consumer<String> setter = s -> {};

    public static void set(Supplier<String> get, Consumer<String> put) {
        getter = get;
        setter = put;
    }

    public static String get() {
        return getter.get();
    }

    public static void put(String text) {
        setter.accept(text);
    }
}