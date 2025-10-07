package org.example;

class AFDTransition {
    char symbol;
    AFDState from;
    AFDState to;

    public AFDTransition(AFDState from, char symbol, AFDState to) {
        this.from = from;
        this.symbol = symbol;
        this.to = to;
    }
}
