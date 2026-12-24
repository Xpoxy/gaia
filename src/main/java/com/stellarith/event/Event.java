package com.stellarith.event;

import com.stellarith.collections.List;
import com.stellarith.collections.Vec;
import java.util.function.Consumer;

public class Event<T> {
    private final List<Consumer<T>> listeners;

    public Event() {
        this.listeners = new Vec<>();
    }

    public void addListener(Consumer<T> listener) {
        this.listeners.push(listener);
    }

    public void clearListeners() {
        this.listeners.clear();
    }

    public void emit(T argument) {
        for (Consumer<T> listener : this.listeners) {
            listener.accept(argument);
        }
    }
}
