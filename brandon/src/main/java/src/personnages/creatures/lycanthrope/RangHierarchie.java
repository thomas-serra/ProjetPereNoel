package src.personnages.creatures.lycanthrope;

public enum RangHierarchie {
    ALPHA('α'),
    BETA('β'),
    GAMMA('γ'),
    DELTA ('δ'),
    EPSILON('ε'),
    ZETA('ζ'),
    ETA('η'),
    THETA('θ'),
    IOTA('ι'),
    KAPPA('κ'),
    LAMBDA('λ'),
    MU('μ'),
    NU('ν'),
    XI('ξ'),
    OMICRON('ο'),
    PI('π'),
    RHO('ρ'),
    SIGMA('σ'),
    TAU('τ'),
    UPSILON('υ'),
    PHI('φ'),
    CHI('χ'),
    PSI('ψ'),
    OMEGA('ω');
    private char value;

    RangHierarchie(char value) {
        this.value = value;
    }

    public char getValue() {
        return value;
    }

    public static boolean comparerHierarchie(RangHierarchie rang1,RangHierarchie rang2) {
        // renvoie vrai si rang 1 a une meilleur hierarchie que le rang 2
        return rang1.ordinal() < rang2.ordinal();
    }
}
