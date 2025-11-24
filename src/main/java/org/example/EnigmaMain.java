package org.example;

public class EnigmaMain
{
    public static void main(String[] args)
    {
        EnigmaProgram core = new EnigmaProgram();

        String plain = "Enigma Demo";
        String cipher = core.encrypt(plain);
        System.out.println("Cipher: " + cipher);

        String decoded = core.decrypt(cipher);
        System.out.println("Decoded: " + decoded);
    }
}
