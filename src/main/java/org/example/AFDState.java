package org.example;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

class AFDState {
    List<State> states = new ArrayList<>();
    boolean isInitial;
    boolean isFinal;
    String name;

    public AFDState(List<State> states, boolean isInitial, boolean isFinal, String name) {
        this.states = new ArrayList<>(states);
        this.isInitial = isInitial;
        this.isFinal = isFinal;
        this.name = name;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        AFDState afdState = (AFDState) obj;
        return new HashSet<>(states).equals(new HashSet<>(afdState.states));
    }

    @Override
    public int hashCode() {
        return new HashSet<>(states).hashCode();
    }

    @Override
    public String toString() {
        return name;
    }
}
