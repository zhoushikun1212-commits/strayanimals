package com.naiwa.strayanimals;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.naiwa.strayanimals.model.AdoptionApplication;
import com.naiwa.strayanimals.model.Animal;
import com.naiwa.strayanimals.model.HousingType;
import com.naiwa.strayanimals.model.User;
import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;
import org.hibernate.Version;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/**
 * Compares the ORM with JDBC for the evaluation section of the report.
 * Every test is rolled back at the end, so the data in the database does not change.
 * JDBC is used only here. The application itself always uses the ORM.
 *
 * Run it with: ./mvnw test -Dtest=OrmEvaluationTest
 * The results are saved in target/orm-evaluation.txt.
 */
@SpringBootTest(properties = "spring.jpa.show-sql=false")
@Transactional
class OrmEvaluationTest {

    private static final int[] LIST_SIZES = {20, 100, 500};
    private static final int TREATMENTS_PER_ANIMAL = 3;
    private static final int WARM_UP_RUNS = 50;
    private static final int MEASURED_RUNS = 100;

    @Autowired
    private EntityManager em;

    @Autowired
    private JdbcTemplate jdbc;

    // ---------- Part 1: query performance, the N+1 problem ----------

    @Test
    void compareAnimalList() throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("MySQL " + jdbc.queryForObject("select version()", String.class)
                + ", Hibernate " + Version.getVersionString()
                + ", Java " + System.getProperty("java.version")
                + ", " + System.getProperty("os.name") + " " + System.getProperty("os.arch"));
        lines.add("Median of " + MEASURED_RUNS + " runs after " + WARM_UP_RUNS + " warm-up runs");
        lines.add(String.format("%-8s %-26s %8s %12s", "Animals", "Version", "Queries", "Median (ms)"));

        for (int size : LIST_SIZES) {
            long caseId = addAnimals(size);
            Map<String, IntSupplier> versions = new LinkedHashMap<>();
            versions.put("A  ORM, lazy loading", () -> loadLazy(caseId));
            versions.put("B  ORM, JOIN FETCH", () -> loadWithJoinFetch(caseId));
            versions.put("C  JDBC", () -> loadWithJdbc(caseId));

            // The three versions must read the same data, or the comparison is not fair.
            versions.values().forEach(version -> {
                em.clear();
                assertEquals(size * TREATMENTS_PER_ANIMAL, version.getAsInt());
            });

            Map<String, long[]> times = measure(versions);
            versions.forEach((name, version) -> {
                em.clear();
                long queries = countStatements("Com_select", version::getAsInt);
                lines.add(String.format("%-8d %-26s %8d %12.2f", size, name, queries, median(times.get(name))));
            });
        }

        lines.forEach(System.out::println);
        Files.write(Path.of("target", "orm-evaluation.txt"), lines);
    }

    /** Version A: one query for the list, then one more query for every animal. */
    private int loadLazy(long caseId) {
        List<Animal> animals = em.createQuery(
                        "select a from Animal a where a.rescueCase.id = :caseId order by a.id", Animal.class)
                .setParameter("caseId", caseId)
                .getResultList();
        return countTreatments(animals);
    }

    /** Version B: the treatment records come with the animals in the same query. */
    private int loadWithJoinFetch(long caseId) {
        List<Animal> animals = em.createQuery("""
                        select a from Animal a left join fetch a.treatments
                        where a.rescueCase.id = :caseId order by a.id
                        """, Animal.class)
                .setParameter("caseId", caseId)
                .getResultList();
        return countTreatments(animals);
    }

    private int countTreatments(List<Animal> animals) {
        return animals.stream().mapToInt(animal -> animal.getTreatments().size()).sum();
    }

    /** Version C: the same data with SQL. Every column has to be copied into an object by hand. */
    private int loadWithJdbc(long caseId) {
        Map<Long, AnimalRow> animals = new LinkedHashMap<>();
        jdbc.query("""
                select a.id, a.rescue_case_id, a.name, a.species, a.sex, a.birth_date, a.status,
                       a.description, a.photo_path, a.created_at,
                       t.id as record_id, t.treatment_id, t.treated_on, t.clinic, t.note
                from animals a left join animal_treatments t on t.animal_id = a.id
                where a.rescue_case_id = ? order by a.id
                """, rs -> {
            AnimalRow animal = animals.get(rs.getLong("id"));
            if (animal == null) {
                animal = new AnimalRow(rs.getLong("id"), rs.getLong("rescue_case_id"), rs.getString("name"),
                        rs.getString("species"), rs.getString("sex"), rs.getObject("birth_date"),
                        rs.getString("status"), rs.getString("description"), rs.getString("photo_path"),
                        rs.getObject("created_at"), new ArrayList<>());
                animals.put(animal.id(), animal);
            }
            if (rs.getObject("record_id") != null) {
                animal.treatments().add(new TreatmentRow(rs.getLong("record_id"), rs.getLong("treatment_id"),
                        rs.getObject("treated_on"), rs.getString("clinic"), rs.getString("note")));
            }
        }, caseId);
        return animals.values().stream().mapToInt(animal -> animal.treatments().size()).sum();
    }

    private record AnimalRow(Long id, Long caseId, String name, String species, String sex, Object birthDate,
                             String status, String description, String photoPath, Object createdAt,
                             List<TreatmentRow> treatments) {
    }

    private record TreatmentRow(Long id, Long treatmentId, Object treatedOn, String clinic, String note) {
    }

    // ---------- Part 2: the persistence lifecycle ----------

    /** Managed: the second find returns the same object from memory, without a query. */
    @Test
    void sameAnimalIsReadOnlyOnce() {
        long id = firstAnimalOf(addAnimals(1));
        long selects = countStatements("Com_select", () ->
                assertSame(em.find(Animal.class, id), em.find(Animal.class, id)));
        assertEquals(1, selects);
    }

    /** Managed: Hibernate notices the new value and writes it. No save method is called. */
    @Test
    void changeOfManagedAnimalIsSaved() {
        Animal animal = em.find(Animal.class, firstAnimalOf(addAnimals(1)));
        animal.setName("New name");
        assertEquals(1, countStatements("Com_update", em::flush));
    }

    /** Detached: Hibernate no longer follows the object, so the change is lost. */
    @Test
    void changeOfDetachedAnimalIsLost() {
        Animal animal = em.find(Animal.class, firstAnimalOf(addAnimals(1)));
        em.detach(animal);
        animal.setName("New name");
        assertEquals(0, countStatements("Com_update", em::flush));
    }

    /** Cascade: one approval also saves the three follow-ups. */
    @Test
    void approvalSavesThreeFollowUps() {
        User user = em.createQuery("select u from User u order by u.id", User.class).setMaxResults(1).getSingleResult();
        AdoptionApplication application = new AdoptionApplication();
        application.setAnimal(em.find(Animal.class, firstAnimalOf(addAnimals(1))));
        application.setApplicant(user);
        application.setHousingType(HousingType.HOUSE);
        application.setReason("Evaluation");
        application.setAgreedTerms(true);
        em.persist(application);

        application.approve(user, "Evaluation");
        assertEquals(3, countStatements("Com_insert", em::flush));
    }

    /**
     * Removed: the ORM sends five DELETE statements: one for each of the three treatment records,
     * one for the animal_traits rows and one for the animal.
     * With SQL one DELETE is enough, because the foreign keys have ON DELETE CASCADE.
     */
    @Test
    void removalNeedsFiveDeletes() {
        long ormAnimal = firstAnimalOf(addAnimals(1));
        long jdbcAnimal = firstAnimalOf(addAnimals(1));

        em.remove(em.find(Animal.class, ormAnimal));
        assertEquals(TREATMENTS_PER_ANIMAL + 2, countStatements("Com_delete", em::flush));
        assertEquals(1, countStatements("Com_delete", () ->
                jdbc.update("delete from animals where id = ?", jdbcAnimal)));
    }

    // ---------- Helpers ----------

    /** Adds one rescue case with this number of animals. Each animal gets three treatment records. */
    private long addAnimals(int count) {
        Long userId = jdbc.queryForObject("select min(id) from users", Long.class);
        jdbc.update("insert into rescue_cases (reporter_id, location, description) values (?, 'Evaluation', 'Evaluation')",
                userId);
        Long caseId = jdbc.queryForObject("select last_insert_id()", Long.class);
        for (int i = 1; i <= count; i++) {
            jdbc.update("insert into animals (rescue_case_id, name, species) values (?, ?, 'CAT')", caseId, "Animal " + i);
        }
        jdbc.update("""
                insert into animal_treatments (animal_id, treatment_id, treated_on, clinic)
                select a.id, t.id, current_date, 'Evaluation'
                from animals a cross join treatments t
                where a.rescue_case_id = ? and t.id <= ?
                """, caseId, TREATMENTS_PER_ANIMAL);
        return caseId;
    }

    private long firstAnimalOf(long caseId) {
        return jdbc.queryForObject("select min(id) from animals where rescue_case_id = ?", Long.class, caseId);
    }

    /** Runs A, B and C in turn, so that no version gets a better moment than the others. */
    private Map<String, long[]> measure(Map<String, IntSupplier> versions) {
        Map<String, long[]> times = new LinkedHashMap<>();
        versions.keySet().forEach(name -> times.put(name, new long[MEASURED_RUNS]));
        for (int run = -WARM_UP_RUNS; run < MEASURED_RUNS; run++) {
            for (var version : versions.entrySet()) {
                em.clear(); // Forget the loaded objects, so every run really reads the database.
                long start = System.nanoTime();
                version.getValue().getAsInt();
                long time = System.nanoTime() - start;
                if (run >= 0) {
                    times.get(version.getKey())[run] = time;
                }
            }
        }
        return times;
    }

    private double median(long[] nanoseconds) {
        long[] sorted = nanoseconds.clone();
        Arrays.sort(sorted);
        int middle = sorted.length / 2;
        return (sorted[middle - 1] + sorted[middle]) / 2.0 / 1_000_000;
    }

    /** MySQL counts the statements itself, so the ORM and JDBC are counted in the same way. */
    private long countStatements(String counter, Runnable work) {
        long before = readCounter(counter);
        work.run();
        return readCounter(counter) - before;
    }

    private long readCounter(String counter) {
        return jdbc.queryForObject("show session status where variable_name = ?",
                (rs, row) -> rs.getLong("Value"), counter);
    }
}
