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

    public boolean estDernierLycanthropeRangETSexe(Lycanthrope lycanthrope) {
        boolean estDernierRang = true;

        for (Lycanthrope l :lycanthropeSet) {
            if(l != lycanthrope && lycanthrope.getSexe() == l.getSexe() && lycanthrope.getRangDomination() == l.getRangDomination())
                return false;
        }
        return estDernierRang;
    }
    public CoupleAlpha getCoupleAlpha() {
        return coupleAlpha;
    }

    public void ajouterLycanthrope(Lycanthrope lycanthrope) {

        if(lycanthropeSet.contains(lycanthrope)) return;

        if (lycanthrope.getMeute() != null) {
            Meute ancienneMeuteLycanthrope = lycanthrope.getMeute();
            ancienneMeuteLycanthrope.supprimerLycanthrope(lycanthrope);
            System.out.println("Le lycanthrope : " + lycanthrope.getNom() + " ne fait plus partie de " + ancienneMeuteLycanthrope.getNomMeute());
        }

        lycanthropeSet.add(lycanthrope);
        lycanthrope.setMeute(this);

        if (lycanthrope.equals(coupleAlpha.getMaleAlpha()) || lycanthrope.equals(coupleAlpha.getFemelleAlpha()))
            return;

        if (nbLycanthropeOmega == 0 ) {
            passerOmega(lycanthrope);
        }
        else {
            RangHierarchie lycanthropeRandomRang = RangHierarchie.values()[randomValueHierarchie.nextInt(1, RangHierarchie.values().length)];
            if (lycanthropeRandomRang == RangHierarchie.OMEGA) passerOmega(lycanthrope);
            else lycanthrope.setRangDomination(lycanthropeRandomRang);
        }
        updateRelegations();

    }

    public float moyenneImpetuosite() {
        return moyenneImpetuosite(null);
    }

    public float moyenneImpetuosite(Lycanthrope lycanthropeExclu) {
        int cpt = 0 ;
        float moyenne = 0;

        for(Lycanthrope l : lycanthropeSet) {
            if(l == lycanthropeExclu) continue;
            ++cpt;
            moyenne += l.getFacteurImpetuosite();
        }
        if (cpt == 0) throw new RuntimeException();

        return moyenne/cpt;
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
    public void passerOmega(Lycanthrope lycanthrope) {
        ++nbLycanthropeOmega;
        lycanthrope.setRangDomination(RangHierarchie.OMEGA);
        lycanthrope.setFacteurImpetuosite(randomValueHierarchie.nextFloat()*moyenneImpetuosite(lycanthrope));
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
                passerOmega(l);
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

    public void updateRelegations() {
        boolean resteAReleguer = false;
        do {
            resteAReleguer = false;
            for (Lycanthrope l : lycanthropeSet) {
                if (l.estSousSeuilReleguation() && l.relegation())
                    resteAReleguer = true;
            }
        } while (resteAReleguer);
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


