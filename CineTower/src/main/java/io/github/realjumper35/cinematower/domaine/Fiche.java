package io.github.realjumper35.cinematower.domaine;

public record Fiche(
        String identifiant,
        String titre,
        Version version,
        boolean ponctuelle
) {

    public Fiche {
        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException("Une fiche doit avoir un identifiant");
        }
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Une fiche doit avoir un titre");
        }
        if (version == null) {
            throw new IllegalArgumentException("Une fiche doit avoir une version");
        }
    }

    @Override
    public boolean equals(Object autre) {
        if (!(autre instanceof Fiche autreFiche)) {
            return false;
        }

        return this.identifiant.equals(autreFiche.identifiant);
    }

    @Override
    public int hashCode() {
        return identifiant.hashCode();
    }
}
