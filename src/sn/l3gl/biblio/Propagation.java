package sn.l3gl.biblio;

import sn.l3gl.biblio.exception.DonneeInvalideException;

public class Propagation {
    static int c(int x) {
        if (x < 0) {
            throw new DonneeInvalideException("x négatif");
        }
        return 10 / x;
    }

    static int b(int x) {
        try {
            return c(x);
        } finally {
            System.out.println("finally de b");
        }
    }

    static void a(int x) {
        try {
            System.out.println("résultat = " + b(x));
        } catch (DonneeInvalideException e) {
            System.out.println("a capture : " + e.getMessage());
        }
        System.out.println("fin de a(" + x + ")");
    }

    public static void main(String[] args) {
        a(5);
        a(-1);
        a(0);
        System.out.println("fin du main");
    }
}
