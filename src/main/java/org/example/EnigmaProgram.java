package org.example;

public class EnigmaProgram
{

    private final EnigmaMachine machine;
    private final String initialPositions;

    public EnigmaProgram()
    {
        this.initialPositions = "AAA";
        this.machine = EnigmaMachine.create(
                "I", "II", "III",
                "B",
                "AV BS CG DL FU HZ IN KM OW RX",
                initialPositions
        );
    }

    public String encrypt(String plainText)
    {
        machine.setPositions(initialPositions);
        return machine.process(plainText);
    }

    public String decrypt(String cipherText)
    {
        machine.setPositions(initialPositions);
        return machine.process(cipherText);
    }
}
