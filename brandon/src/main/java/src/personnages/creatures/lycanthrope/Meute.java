package src.personnages.creatures.lycanthrope;

import src.personnages.creatures.Lycanthrope;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class Meute {
    private Set<Lycanthrope> lycanthropeSet = new HashSet<>();
    private String nomMeute;
    private CoupleAlpha coupleAlpha;
    private int nbLycanthropeOmega;


    public Meute(String nomMeute,CoupleAlpha coupleAlpha) {
        this.nomMeute = nomMeute;
        this.coupleAlpha = coupleAlpha;
    }

    public Meute(String nomMeute,CoupleAlpha coupleAlpha,Set<Lycanthrope> lycanthropeSet) {
        this.nomMeute = nomMeute;
        this.lycanthropeSet = lycanthropeSet;
        this.coupleAlpha = coupleAlpha;
        ajouterCoupleAlphaMeute(coupleAlpha);
    }

    public void UpdateNbOmega() {
        this.nbLycanthropeOmega = 0;
        for (Lycanthrope l : lycanthropeSet) {
            if(l.getRangDomination() == RangHierarchie.OMEGA.getValue()) {
                this.nbLycanthropeOmega +=1;
            }
        }
    }

    public void ajouterLycanthrope(Lycanthrope lycanthrope) {
        lycanthropeSet.add(lycanthrope);
    }

    private void ajouterCoupleAlphaMeute(CoupleAlpha coupleAlpha) {
        ajouterLycanthrope(coupleAlpha.getFemelleAlpha());
        ajouterLycanthrope(coupleAlpha.getMaleAlpha());
    }

    public void supprimerLycanthrope(Lycanthrope lycanthrope) {
        lycanthropeSet.remove(lycanthrope);
        lycanthrope.setMeute(null);
    }

    public String getNomMeute() {

        return nomMeute;
    }

    public void afficherCaracteristiquesLycanthropes() {
       for(Lycanthrope l : lycanthropeSet) {
           System.out.println(l.toString());
       }
    }

    public Set<Lycanthrope> getLycanthropeSet() {
        return lycanthropeSet;
    }

    public void setLycanthropeSet(Set<Lycanthrope> lycanthropeSet) {
        this.lycanthropeSet = lycanthropeSet;
    }
    public Lycanthrope choisirNouvelleLycanthropeAlpha() {
        Iterator<Lycanthrope> lycanthropeIterator = lycanthropeSet.iterator();
        Lycanthrope nouvelleFemelleAlpha = null;
        for(Lycanthrope tmp;lycanthropeIterator.hasNext();) {
            tmp = lycanthropeIterator.next();
            if (tmp.getSexe() != 'F') continue;
            if(nouvelleFemelleAlpha != null) {
                nouvelleFemelleAlpha = nouvelleFemelleAlpha.getFacteurImpetuosite() < tmp.getFacteurImpetuosite()
                        ? tmp : nouvelleFemelleAlpha;
            }
            else nouvelleFemelleAlpha = tmp;
        }
        if (nouvelleFemelleAlpha == null)
            throw new IllegalArgumentException("Il n'y a plus de femelles");
        return nouvelleFemelleAlpha;
    }
    @Override
    public String toString() {
        return "Meute{" +
                "lycanthropeSet=" + lycanthropeSet +
                ", nomMeute='" + nomMeute + '\'' +
                '}';
    }

    private class CoupleAlpha {
        private Lycanthrope maleAlpha;
        private Lycanthrope femelleAlpha;

        public CoupleAlpha(Lycanthrope maleAlpha, Lycanthrope femelleAlpha) {
            if (maleAlpha.getRangDomination() != RangHierarchie.ALPHA.getValue())
                throw new IllegalArgumentException("Le couple alpha ne peut avoir lieu");
            this.maleAlpha = maleAlpha;
            this.femelleAlpha = choisirNouvelleLycanthropeAlpha();
        }

        public Lycanthrope getMaleAlpha() {
            return maleAlpha;
        }

        public Lycanthrope getFemelleAlpha() {
            return femelleAlpha;
        }

        @Override
        public String toString() {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("CoupleAlpha{");
            stringBuilder.append("maleAlpha=" + maleAlpha);
            stringBuilder.append(", femelleAlpha=" + femelleAlpha + '}');
            return stringBuilder.toString();
        }




        }
}


