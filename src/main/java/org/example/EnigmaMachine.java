package org.example;

import java.util.*;

public class EnigmaMachine
{

    private final Rotor left;
    private final Rotor middle;
    private final Rotor right;
    private final Reflector reflector;
    private final Plugboard plugboard;

    private EnigmaMachine(Rotor left, Rotor middle, Rotor right,
                          Reflector reflector, Plugboard plugboard)
    {
        this.left = left;
        this.middle = middle;
        this.right = right;
        this.reflector = reflector;
        this.plugboard = plugboard;
    }

    public static EnigmaMachine create(String leftName,
                                       String middleName,
                                       String rightName,
                                       String reflectorName,
                                       String plugboardPairs,
                                       String startPositions)
    {

        Rotor left = Rotor.byName(leftName);
        Rotor middle = Rotor.byName(middleName);
        Rotor right = Rotor.byName(rightName);
        Reflector reflector = Reflector.byName(reflectorName);
        Plugboard plugboard = new Plugboard(plugboardPairs);

        EnigmaMachine machine = new EnigmaMachine(left, middle, right, reflector, plugboard);
        machine.setPositions(startPositions);
        return machine;
    }

    public void setPositions(String positions)
    {
        positions = positions.toUpperCase(Locale.ROOT);
        if (positions.length() != 3)
        {
            throw new IllegalArgumentException("Nem megfelelő pozíció, 3 betű legyen. pl: AAA");
        }
        left.setPosition(positions.charAt(0) - 'A');
        middle.setPosition(positions.charAt(1) - 'A');
        right.setPosition(positions.charAt(2) - 'A');
    }

    public String process(String text)
    {
        StringBuilder sb = new StringBuilder();
        for (char ch : text.toUpperCase(Locale.ROOT).toCharArray())
        {
            if (ch >= 'A' && ch <= 'Z')
            {
                sb.append(processChar(ch));
            }
            else
            {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    private char processChar(char ch)
    {
        stepRotors();

        int c = ch - 'A';

        // kapcsolótábla be
        c = plugboard.map(c);

        // rotorok előre
        c = right.forward(c);
        c = middle.forward(c);
        c = left.forward(c);

        // reflektor
        c = reflector.reflect(c);

        // rotorok vissza
        c = left.backward(c);
        c = middle.backward(c);
        c = right.backward(c);

        // kapcsolótábla ki
        c = plugboard.map(c);

        return (char) ('A' + c);
    }

    private void stepRotors()
    {
        boolean middleAtNotch = middle.atNotch();
        boolean rightAtNotch = right.atNotch();

        if (middleAtNotch)
        {
            middle.step();
            left.step();
        }
        else if (rightAtNotch)
        {
            middle.step();
        }

        right.step();
    }

    private static class Plugboard
    {
        private final int[] map = new int[26];

        public Plugboard(String pairs)
        {
            for (int i = 0; i < 26; i++)
            {
                map[i] = i;
            }

            if (pairs == null) return;
            pairs = pairs.trim();
            if (pairs.isEmpty()) return;

            String[] tokens = pairs.split("\\s+");
            for (String t : tokens)
            {
                if (t.length() != 2) continue;
                int a = Character.toUpperCase(t.charAt(0)) - 'A';
                int b = Character.toUpperCase(t.charAt(1)) - 'A';

                if (a < 0 || a >= 26 || b < 0 || b >= 26 || a == b) continue;

                int oldA = map[a];
                int oldB = map[b];

                map[a] = b;
                map[b] = a;

                if (oldA != a) map[oldA] = oldA;
                if (oldB != b) map[oldB] = oldB;
            }
        }

        public int map(int c)
        {
            return map[c];
        }
    }


    private static class Rotor
    {
        private final int[] fwd = new int[26];
        private final int[] rev = new int[26];
        private final Set<Integer> notches;
        private int position = 0; // 0..25
        private int ring = 0;     // 0..25

        private Rotor(String wiring, String notchLetters)
        {
            for (int i = 0; i < 26; i++)
            {
                fwd[i] = wiring.charAt(i) - 'A';
            }
            for (int i = 0; i < 26; i++)
            {
                rev[fwd[i]] = i;
            }
            Set<Integer> n = new HashSet<>();
            for (char ch : notchLetters.toCharArray()) {
                n.add(ch - 'A');
            }
            this.notches = Collections.unmodifiableSet(n);
        }

        public static Rotor byName(String name)
        {
            switch (name.toUpperCase(Locale.ROOT))
            {
                case "I":
                    return new Rotor("EKMFLGDQVZNTOWYHXUSPAIBRCJ", "Q");
                case "II":
                    return new Rotor("AJDKSIRUXBLHWTMCQGZNPYFVOE", "E");
                case "III":
                    return new Rotor("BDFHJLCPRTXVZNYEIWGAKMUSQO", "V");
                case "IV":
                    return new Rotor("ESOVPZJAYQUIRHXLNFTGKDCMWB", "J");
                case "V":
                    return new Rotor("VZBRGITYUPSDNHLXAWMJQOFECK", "Z");
                default:
                    throw new IllegalArgumentException("Ismeretlen rotor: " + name);
            }
        }

        public void setPosition(int pos)
        {
            this.position = mod26(pos);
        }

        public void setRing(int ring)
        {
            this.ring = mod26(ring);
        }

        public void step()
        {
            position = mod26(position + 1);
        }

        public boolean atNotch()
        {
            return notches.contains(position);
        }

        public int forward(int c)
        {
            int x = mod26(c + position - ring);
            int y = fwd[x];
            int z = mod26(y - position + ring);
            return z;
        }

        public int backward(int c)
        {
            int x = mod26(c + position - ring);
            int y = rev[x];
            int z = mod26(y - position + ring);
            return z;
        }

        private static int mod26(int x)
        {
            x %= 26;
            return x < 0 ? x + 26 : x;
        }
    }



    private static class Reflector
    {
        private final int[] map = new int[26];

        private Reflector(String wiring)
        {
            for (int i = 0; i < 26; i++)
            {
                map[i] = wiring.charAt(i) - 'A';
            }
        }

        public static Reflector byName(String name)
        {
            switch (name.toUpperCase(Locale.ROOT))
            {
                case "B":
                    return new Reflector("YRUHQSLDPXNGOKMIEBFZCWVJAT");
                case "C":
                    return new Reflector("FVPJIAOYEDRZXWGCTKUQSBNMHL");
                default:
                    throw new IllegalArgumentException("Ismeretlen reflektor: " + name);
            }
        }

        public int reflect(int c)
        {
            return map[c];
        }
    }
}