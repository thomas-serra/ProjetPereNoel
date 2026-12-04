package src.personnages.creatures.lycanthrope;

import src.personnages.creatures.Lycanthrope;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Random;
import java.util.Set;

public class Meute {
    private Set<Lycanthrope> lycanthropeSet = new HashSet<>();
    private String nomMeute;
    private CoupleAlpha coupleAlpha;
    private int nbLycanthropeOmega;
    private Random randomValueHierarchie = new Random();

    public Meute(String nomMeute,CoupleAlpha coupleAlpha) {
        this.nomMeute = nomMeute;
        this.coupleAlpha = coupleAlpha;
        ajouterCoupleAlphaMeute(coupleAlpha);
    }

    public Meute(String nomMeute,CoupleAlpha coupleAlpha,Set<Lycanthrope> lycanthropeSet) {
        this(nomMeute, coupleAlpha);
        for(Lycanthrope l : lycanthropeSet) ajouterLycanthrope(l);
    }

    public void ajouterLycanthrope(Lycanthrope lycanthrope) {

        if(lycanthropeSet.contains(lycanthrope)) return;

        if (nbLycanthropeOmega == 0 && !lycanthrope.equals(coupleAlpha.getMaleAlpha()) && !lycanthrope.equals(coupleAlpha.getFemelleAlpha())) {
            lycanthrope.setRangDomination(RangHierarchie.OMEGA);
            ++nbLycanthropeOmega;
        }
        else if (!lycanthrope.equals(coupleAlpha.getMaleAlpha()) && !lycanthrope.equals(coupleAlpha.getFemelleAlpha())){
            lycanthrope.setRangDomination(RangHierarchie.values()
                    [randomValueHierarchie.nextInt(1, RangHierarchie.values().length)]);
            if (lycanthrope.getRangDomination() == RangHierarchie.OMEGA) ++nbLycanthropeOmega;
        }
        if (lycanthrope.getMeute() != null) {
            Meute ancienneMeuteLycanthrope = lycanthrope.getMeute();
            ancienneMeuteLycanthrope.supprimerLycanthrope(lycanthrope);
            System.out.println("Le lycanthrope : " + lycanthrope.getNom() + " ne fait plus partie de " + ancienneMeuteLycanthrope.getNomMeute());
        }
        lycanthropeSet.add(lycanthrope);
        lycanthrope.setMeute(this);
    }

    private void ajouterCoupleAlphaMeute(CoupleAlpha coupleAlpha) {
        ajouterLycanthrope(coupleAlpha.getFemelleAlpha());
        ajouterLycanthrope(coupleAlpha.getMaleAlpha());
    }

    public void supprimerLycanthrope(Lycanthrope lycanthrope) {
        if (lycanthrope.getRangDomination() == RangHierarchie.OMEGA) {
            --nbLycanthropeOmega;
        }
        lycanthropeSet.remove(lycanthrope);
        lycanthrope.setMeute(null);
        checkNbOmega();
    }

    public void checkNbOmega() {
        if (nbLycanthropeOmega == 0 && lycanthropeSet.size() > 2) {
            Iterator<Lycanthrope> it = lycanthropeSet.iterator();
            Lycanthrope l = null;
            for(Lycanthrope tmp;it.hasNext();) {
                tmp = it.next();
                if (tmp.getRangDomination() == RangHierarchie.ALPHA) continue;
                if(l == null) l = tmp;
                else if ( !RangHierarchie.comparerHierarchie(tmp.getRangDomination(),l.getRangDomination())) l = tmp;
            }
            if(l != null) {
                l.setRangDomination(RangHierarchie.OMEGA);
                nbLycanthropeOmega += 1;
            }
        }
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

    public static class CoupleAlpha {
        private Lycanthrope maleAlpha;
        private Lycanthrope femelleAlpha;

        public CoupleAlpha(Lycanthrope maleAlpha, Lycanthrope femelleAlpha) {
            if (maleAlpha.getRangDomination() != RangHierarchie.ALPHA || (maleAlpha.getSexe() != 'M' || femelleAlpha.getSexe() != 'F'))
                throw new IllegalArgumentException("Le couple alpha ne peut avoir lieu");
            this.maleAlpha = maleAlpha;
            this.femelleAlpha = femelleAlpha;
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


