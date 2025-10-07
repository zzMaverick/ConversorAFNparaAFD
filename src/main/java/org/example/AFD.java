package org.example;

import java.util.ArrayList;
import java.util.List;

class AFD {
    List<AFDState> states = new ArrayList<>();
    List<AFDTransition> transitions = new ArrayList<>();
    List<Character> alphabet = new ArrayList<>();
    AFDState deadState;
}
