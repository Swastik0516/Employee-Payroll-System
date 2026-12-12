package interfaces;

/**
 * Functional interface representing any entity with a unique string identifier.
 * Demonstrates:
 * - Module 1: Interfaces and Abstraction
 * - Module 7: Generics and Functional Interfaces
 */
@FunctionalInterface
public interface Identifiable {
    /**
     * Retrieves the unique identifier of the entity.
     * @return unique identifier string (e.g., EMP101)
     */
    String getId();
}
