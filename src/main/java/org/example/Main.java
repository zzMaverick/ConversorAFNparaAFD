package org.example;

import java.util.*;

public class Main {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        AFN afn = new AFN();
        AFD afd = new AFD();

        System.out.println("CONVERSOR AFN para AFD\n");

        System.out.print("Quantidade de estados: ");
        int stateCount = scanner.nextInt();
        scanner.nextLine();

        int initialCount = 0;
        for (int i = 0; i < stateCount; i++) {
            System.out.print("Nome do estado " + (i + 1) + ": ");
            String name = scanner.nextLine();

            System.out.print("O estado " + name + " é inicial? (s/n): ");
            char response = scanner.nextLine().charAt(0);
            boolean isInitial = (response == 's' || response == 'S');

            if (isInitial) initialCount++;

            System.out.print("O estado " + name + " é final? (s/n): ");
            response = scanner.nextLine().charAt(0);
            boolean isFinal = (response == 's' || response == 'S');

            afn.states.add(new State(name, isInitial, isFinal));
        }

        if (initialCount != 1) {
            System.out.println("AFN deve ter exatamente um estado inicial!");
            return;
        }

        System.out.print("\nTamanho do alfabeto: ");
        int alphabetSize = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Digite os símbolos do alfabeto: ");
        String[] symbols = scanner.nextLine().split(" ");
        for (int i = 0; i < alphabetSize && i < symbols.length; i++) {
            afn.alphabet.add(symbols[i].charAt(0));
        }

        System.out.print("\nQuantidade de transições: ");
        int transitionCount = scanner.nextInt();
        scanner.nextLine();

        System.out.println("Digite as transições no formato: estado origem simbolo estado destino");
        System.out.println("Use 'E' para transições vazias");

        for (int i = 0; i < transitionCount; i++) {
            System.out.print("Transição " + (i + 1) + ": ");
            String[] parts = scanner.nextLine().split(" ");

            if (parts.length < 3) {
                System.out.println("Formato inválido! Transição ignorada.");
                i--;
                continue;
            }

            String fromName = parts[0];
            char symbol = parts[1].charAt(0);
            String toName = parts[2];

            State fromState = findState(afn.states, fromName);
            State toState = findState(afn.states, toName);

            if (fromState == null || toState == null) {
                System.out.println("Estado não encontrado! Transição ignorada.");
                i--;
                continue;
            }

            afn.transitions.add(new Transition(fromState, symbol, toState));
        }

        printAFN(afn);
        convertAFNtoAFD(afn, afd);
        printAFD(afd);
    }

    private static State findState(List<State> states, String name) {
        for (State state : states) {
            if (state.name.equals(name)) {
                return state;
            }
        }
        return null;
    }

    private static AFDState findAFDState(List<AFDState> states, List<State> targetStates) {
        for (AFDState state : states) {
            if (areStateSetsEqual(state.states, targetStates)) {
                return state;
            }
        }
        return null;
    }

    private static void printAFN(AFN afn) {
        System.out.println("\nAFN");

        System.out.print("Estados: ");
        for (int i = 0; i < afn.states.size(); i++) {
            State state = afn.states.get(i);
            System.out.print(state.name);
            if (state.isInitial) System.out.print("(inicial)");
            if (state.isFinal) System.out.print("(final)");
            if (i < afn.states.size() - 1) System.out.print(", ");
        }

        System.out.print("\nAlfabeto: {");
        for (int i = 0; i < afn.alphabet.size(); i++) {
            System.out.print(afn.alphabet.get(i));
            if (i < afn.alphabet.size() - 1) System.out.print(", ");
        }
        System.out.println("}");

        System.out.println("Transições:");
        for (Transition transition : afn.transitions) {
            System.out.printf("  d(%s, %c) = %s\n",
                    transition.from.name, transition.symbol, transition.to.name);
        }
    }

    private static void printAFD(AFD afd) {
        System.out.println("AFD CONVERTIDO");

        System.out.println("QUINTUPLA DO AFD:");
        System.out.println("M = (Q, E, d, q0, F)\n");

        System.out.print("Q = {");
        for (int i = 0; i < afd.states.size(); i++) {
            AFDState state = afd.states.get(i);
            if (state.states.isEmpty()) {
                System.out.print(state.name);
            } else {
                System.out.print("{");
                for (int j = 0; j < state.states.size(); j++) {
                    System.out.print(state.states.get(j).name);
                    if (j < state.states.size() - 1) System.out.print(",");
                }
                System.out.print("}");
            }
            if (i < afd.states.size() - 1) System.out.print(", ");
        }
        System.out.println("}");

        System.out.print("E = {");
        for (int i = 0; i < afd.alphabet.size(); i++) {
            System.out.print(afd.alphabet.get(i));
            if (i < afd.alphabet.size() - 1) System.out.print(", ");
        }
        System.out.println("}");

        System.out.print("q0 = ");
        for (AFDState state : afd.states) {
            if (state.isInitial) {
                if (state.states.isEmpty()) {
                    System.out.print(state.name);
                } else {
                    System.out.print("{");
                    for (int j = 0; j < state.states.size(); j++) {
                        System.out.print(state.states.get(j).name);
                        if (j < state.states.size() - 1) System.out.print(",");
                    }
                    System.out.print("}");
                }
                break;
            }
        }
        System.out.println();

        System.out.print("F = {");
        boolean first = true;
        for (AFDState state : afd.states) {
            if (state.isFinal) {
                if (!first) System.out.print(", ");
                if (state.states.isEmpty()) {
                    System.out.print(state.name);
                } else {
                    System.out.print("{");
                    for (int j = 0; j < state.states.size(); j++) {
                        System.out.print(state.states.get(j).name);
                        if (j < state.states.size() - 1) System.out.print(",");
                    }
                    System.out.print("}");
                }
                first = false;
            }
        }
        System.out.println("}");

        System.out.println("\nFunção de Transição (d):");
        for (AFDState state : afd.states) {
            for (char symbol : afd.alphabet) {
                AFDState targetState = findTargetState(afd, state, symbol);
                if (targetState != null) {
                    System.out.print("  d(");
                    if (state.states.isEmpty()) {
                        System.out.print(state.name);
                    } else {
                        System.out.print("{");
                        for (int j = 0; j < state.states.size(); j++) {
                            System.out.print(state.states.get(j).name);
                            if (j < state.states.size() - 1) System.out.print(",");
                        }
                        System.out.print("}");
                    }
                    System.out.print(", " + symbol + ") = ");

                    if (targetState.states.isEmpty()) {
                        System.out.println(targetState.name);
                    } else {
                        System.out.print("{");
                        for (int j = 0; j < targetState.states.size(); j++) {
                            System.out.print(targetState.states.get(j).name);
                            if (j < targetState.states.size() - 1) System.out.print(",");
                        }
                        System.out.println("}");
                    }
                }
            }
        }

        System.out.println("Total de estados no AFD: " + afd.states.size());
    }

    private static AFDState findTargetState(AFD afd, AFDState fromState, char symbol) {
        for (AFDTransition transition : afd.transitions) {
            if (transition.from.equals(fromState) && transition.symbol == symbol) {
                return transition.to;
            }
        }
        return null;
    }

    private static void getEpsilonClosure(State state, AFN afn, List<State> closure) {
        Set<State> visited = new HashSet<>();
        Stack<State> stack = new Stack<>();

        stack.push(state);

        while (!stack.isEmpty()) {
            State currentState = stack.pop();

            if (!visited.contains(currentState)) {
                visited.add(currentState);
                closure.add(currentState);

                for (Transition transition : afn.transitions) {
                    if (transition.from.equals(currentState) &&
                            (transition.symbol == 'E' || transition.symbol == 'e')) {
                        if (!visited.contains(transition.to)) {
                            stack.push(transition.to);
                        }
                    }
                }
            }
        }
    }

    private static void getTransition(List<State> fromStates, char symbol, AFN afn, List<State> result) {
        Set<State> visited = new HashSet<>();

        for (State fromState : fromStates) {
            for (Transition transition : afn.transitions) {
                if (transition.from.equals(fromState) && transition.symbol == symbol) {
                    if (!visited.contains(transition.to)) {
                        visited.add(transition.to);
                        result.add(transition.to);
                    }
                }
            }
        }
    }

    private static boolean areStateSetsEqual(List<State> set1, List<State> set2) {
        if (set1.size() != set2.size()) return false;
        return new HashSet<>(set1).equals(new HashSet<>(set2));
    }

    private static String generateStateName(List<State> states) {
        if (states.isEmpty()) {
            return "DEAD";
        }
        Collections.sort(states, (s1, s2) -> s1.name.compareTo(s2.name));
        StringBuilder name = new StringBuilder();
        for (State state : states) {
            name.append(state.name);
        }
        return name.toString();
    }

    private static void convertAFNtoAFD(AFN afn, AFD afd) {
        for (char symbol : afn.alphabet) {
            if (symbol != 'E' && symbol != 'e') {
                afd.alphabet.add(symbol);
            }
        }

        State initialAFN = null;
        for (State state : afn.states) {
            if (state.isInitial) {
                initialAFN = state;
                break;
            }
        }

        if (initialAFN == null) {
            System.out.println("Nenhum estado inicial encontrado no AFN!");
            return;
        }

        List<State> epsilonClosure = new ArrayList<>();
        getEpsilonClosure(initialAFN, afn, epsilonClosure);

        String initialStateName = generateStateName(epsilonClosure);
        AFDState initialState = new AFDState(epsilonClosure, true, false, initialStateName);

        for (State state : epsilonClosure) {
            if (state.isFinal) {
                initialState.isFinal = true;
                break;
            }
        }
        afd.states.add(initialState);

        List<State> deadStatesList = new ArrayList<>();
        AFDState deadState = new AFDState(deadStatesList, false, false, "DEAD");
        afd.deadState = deadState;
        afd.states.add(deadState);

        Queue<AFDState> queue = new LinkedList<>();
        queue.add(initialState);

        while (!queue.isEmpty()) {
            AFDState current = queue.poll();

            for (char symbol : afd.alphabet) {
                List<State> transitionResult = new ArrayList<>();
                getTransition(current.states, symbol, afn, transitionResult);

                List<State> finalResult = new ArrayList<>();
                Set<State> visited = new HashSet<>();

                for (State state : transitionResult) {
                    List<State> tempClosure = new ArrayList<>();
                    getEpsilonClosure(state, afn, tempClosure);

                    for (State closureState : tempClosure) {
                        if (!visited.contains(closureState)) {
                            visited.add(closureState);
                            finalResult.add(closureState);
                        }
                    }
                }

                Collections.sort(finalResult, (s1, s2) -> s1.name.compareTo(s2.name));

                AFDState targetState;
                if (finalResult.isEmpty()) {
                    targetState = deadState;
                } else {
                    targetState = findAFDState(afd.states, finalResult);
                    if (targetState == null) {
                        String newStateName = generateStateName(finalResult);
                        targetState = new AFDState(finalResult, false, false, newStateName);

                        for (State state : finalResult) {
                            if (state.isFinal) {
                                targetState.isFinal = true;
                                break;
                            }
                        }

                        afd.states.add(targetState);
                        queue.add(targetState);
                    }
                }

                afd.transitions.add(new AFDTransition(current, symbol, targetState));
            }
        }

        for (char symbol : afd.alphabet) {
            afd.transitions.add(new AFDTransition(deadState, symbol, deadState));
        }

        generateMissingStates(afn, afd);
    }

    private static void generateMissingStates(AFN afn, AFD afd) {
        int totalPossibleStates = (int) Math.pow(2, afn.states.size());

        List<List<State>> allSubsets = new ArrayList<>();
        generateAllSubsets(afn.states, 0, new ArrayList<>(), allSubsets);

        for (List<State> subset : allSubsets) {
            Collections.sort(subset, (s1, s2) -> s1.name.compareTo(s2.name));
            String stateName = generateStateName(subset);

            boolean exists = false;
            for (AFDState existingState : afd.states) {
                if (existingState.name.equals(stateName)) {
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                AFDState newState = new AFDState(subset, false, false, stateName);

                for (State state : subset) {
                    if (state.isFinal) {
                        newState.isFinal = true;
                        break;
                    }
                }

                afd.states.add(newState);

                for (char symbol : afd.alphabet) {
                    afd.transitions.add(new AFDTransition(newState, symbol, afd.deadState));
                }
            }
        }
    }

    private static void generateAllSubsets(List<State> states, int index, List<State> current, List<List<State>> result) {
        if (index == states.size()) {
            result.add(new ArrayList<>(current));
            return;
        }

        generateAllSubsets(states, index + 1, current, result);

        current.add(states.get(index));
        generateAllSubsets(states, index + 1, current, result);
        current.remove(current.size() - 1);
    }
}