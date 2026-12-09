package src.characters.creatures.werewolfs;

public enum HierarchyRank {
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

    HierarchyRank(char value) {
        this.value = value;
    }

    public char getValue() {
        return value;
    }

    public static boolean compareHierarchy(HierarchyRank rank1, HierarchyRank rank2) {
        // returns true if rank1 is higher in the hierarchy than rank2
        return rank1.ordinal() < rank2.ordinal();
    }
}
