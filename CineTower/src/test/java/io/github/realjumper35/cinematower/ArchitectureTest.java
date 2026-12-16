package io.github.realjumper35.cinematower;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

/**
 * Règles d'architecture vérifiées à chaque {@code ./mvnw verify} (zone C).
 *
 * <p>Une règle écrite seulement dans un document finit par être enfreinte ; un
 * test qui casse le build ne peut pas l'être sans qu'on le voie. On appelle ce
 * genre de test une <em>fitness function</em>.
 */
class ArchitectureTest {

    private static final JavaClasses CLASSES_APPLICATION = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("io.github.realjumper35.cinematower");

    /**
     * Le domaine ne dépend que du JDK et de lui-même : ni Spring, ni Jackson,
     * ni Lombok, ni un adaptateur (D-002, cinematower.md étape 1.2).
     *
     * <p>Conséquence voulue : le domaine se teste sans démarrer Spring, sans
     * base et sans réseau, en quelques millisecondes.
     */
    @Test
    void le_domaine_ne_depend_que_du_jdk() {
        ArchRule regle = classes()
                .that().resideInAPackage("..domaine..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage("java..", "..domaine..")
                // Tant que le domaine est vide, la règle ne porte sur rien :
                // sans cette option, ArchUnit échoue sur une règle sans objet.
                .allowEmptyShould(true);

        regle.check(CLASSES_APPLICATION);
    }
}
