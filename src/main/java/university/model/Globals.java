package main.java.university.model;

/**
 * Groups enum types used by the university application.
 *
 * <p>Nested enums are implicitly static and can be accessed without
 * creating a {@code Globals} object, for example
 * {@code Globals.Role.STUDENT}.</p>
 */
public final class Globals {
    /**
     * Prevents creating an instance of this enum container.
     */
    private Globals() {
    }

    /**
     * Defines the study options currently available in the application.
     *
     * <p>Each constant has a readable label for display. Use {@link #name()}
     * when the declared constant name is required.</p>
     */
    public enum StudyMode {

        /** Full-time study. */
        FULL_TIME("Full time"),

        /** Part-time study. */
        PART_TIME("Part time"),

        /** Study through a degree apprenticeship. */
        DEGREE_APPRENTICE("Degree apprentice");

        /** The readable label associated with this study option. */
        private final String label;

        /**
         * Creates a study-mode constant with its display label.
         *
         * @param label the readable text associated with the constant
         */
        StudyMode(String label) {
            this.label = label;
        }

        /**
         * Returns the readable label for this study option.
         *
         * @return the display label
         */
        @Override
        public String toString() {
            return label;
        }
    }

    /**
     * Defines the gender options currently available in the application.
     *
     * <p>Each constant has a readable display label. {@link #UNSPECIFIED}
     * indicates that gender information has not been supplied.</p>
     */
    public enum Gender {

        /** Female. */
        FEMALE("Female"),

        /** Male. */
        MALE("Male"),

        /** Gender information has not been supplied. */
        UNSPECIFIED("Not specified");

        /** The readable label associated with this gender option. */
        private final String label;

        /**
         * Creates a gender constant with its display label.
         *
         * @param label the readable text associated with the constant
         */
        Gender(String label) {
            this.label = label;
        }

        /**
         * Returns the readable label for this gender option.
         *
         * @return the display label
         */
        @Override
        public String toString() {
            return label;
        }
    }

    /**
     * Defines the available levels of study.
     */
    public enum StudyLevel {

        /** Undergraduate study. */
        UNDERGRADUATE,

        /** Postgraduate study. */
        POSTGRADUATE
    }

    /**
     * Defines lifecycle states for an enrolment.
     *
     * <p>This describes an enrolment rather than whether a user account
     * is active.</p>
     */
    public enum EnrolmentStatus {

        /** The enrolment is ongoing. */
        ACTIVE,

        /** The enrolled programme has been completed. */
        COMPLETED,

        /** The student has withdrawn from the enrolled programme. */
        WITHDRAWN
    }

    /**
     * Defines the user roles recognised by the application.
     *
     * <p>Application code uses the role when making permission decisions.
     * A role value does not enforce permissions by itself.</p>
     */
    public enum Role {

        /** A student account. */
        STUDENT,

        /** A staff account. */
        STAFF,

        /** An administrator account. */
        ADMIN
    }

    /**
     * Defines whether a user account is active.
     *
     * <p>This is separate from the lifecycle of a student's enrolment.</p>
     */
    public enum ActiveStatus {

        /** The account is active. */
        ACTIVE,

        /** The account is inactive. */
        INACTIVE
    }
}