package org.example;

class Transition {
    char symbol;
    State from;
    State to;

    public Transition(State from, char symbol, State to) {
        this.from = from;
        this.symbol = symbol;
        this.to = to;
    }
}
