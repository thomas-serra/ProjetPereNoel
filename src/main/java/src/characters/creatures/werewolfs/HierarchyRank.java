package src.characters.creatures.werewolfs;

/**
 * Les rangs d'un loup-garou dans sa meute, qui portent le nom des lettres de l'alphabet grec.
 * ALPHA est le rang le plus haut et OMEGA le plus bas.
 */
public enum HierarchyRank {
    /**
     * Rang ALPHA (α) : le rang le plus haut, celui du couple alpha.
     */
    ALPHA('α'),
    /**
     * Rang BETA (β).
     */
    BETA('β'),
    /**
     * Rang GAMMA (γ).
     */
    GAMMA('γ'),
    /**
     * Rang DELTA (δ).
     */
    DELTA ('δ'),
    /**
     * Rang EPSILON (ε).
     */
    EPSILON('ε'),
    /**
     * Rang ZETA (ζ).
     */
    ZETA('ζ'),
    /**
     * Rang ETA (η).
     */
    ETA('η'),
    /**
     * Rang THETA (θ).
     */
    THETA('θ'),
    /**
     * Rang IOTA (ι).
     */
    IOTA('ι'),
    /**
     * Rang KAPPA (κ).
     */
    KAPPA('κ'),
    /**
     * Rang LAMBDA (λ).
     */
    LAMBDA('λ'),
    /**
     * Rang MU (μ).
     */
    MU('μ'),
    /**
     * Rang NU (ν).
     */
    NU('ν'),
    /**
     * Rang XI (ξ).
     */
    XI('ξ'),
    /**
     * Rang OMICRON (ο).
     */
    OMICRON('ο'),
    /**
     * Rang PI (π).
     */
    PI('π'),
    /**
     * Rang RHO (ρ).
     */
    RHO('ρ'),
    /**
     * Rang SIGMA (σ).
     */
    SIGMA('σ'),
    /**
     * Rang TAU (τ).
     */
    TAU('τ'),
    /**
     * Rang UPSILON (υ).
     */
    UPSILON('υ'),
    /**
     * Rang PHI (φ).
     */
    PHI('φ'),
    /**
     * Rang CHI (χ).
     */
    CHI('χ'),
    /**
     * Rang PSI (ψ).
     */
    PSI('ψ'),
    /**
     * Rang OMEGA (ω) : le rang le plus bas.
     */
    OMEGA('ω');

    /**
     * Lettre grecque du rang.
     */
    private char value;

    /**
     * Crée un rang.
     *
     * @param value la lettre grecque du rang
     */
    HierarchyRank(char value) {
        this.value = value;
    }

    /**
     * Donne la lettre grecque du rang.
     *
     * @return la lettre grecque
     */
    public char getValue() {
        return value;
    }

    /**
     * Compare deux rangs.
     *
     * @param rank1 le premier rang
     * @param rank2 le second rang
     * @return vrai si le premier rang est plus haut dans la hiérarchie que le second
     */
    public static boolean compareHierarchy(HierarchyRank rank1, HierarchyRank rank2) {
        // renvoie vrai si rank1 est plus haut que rank2 dans la hiérarchie
        return rank1.ordinal() < rank2.ordinal();
    }
}
