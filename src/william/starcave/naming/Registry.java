package william.starcave.naming;

import org.jetbrains.annotations.Contract;

import java.util.*;

/**
 * The abstract registry class that can be used to link instances of {@link Identifier}
 * to objects of type {@code T}.
 * <br>
 * Classes extending {@link Registry<T>} can be written simply as such:
 * <br>
 * {@snippet lang=java :
 *     public class StringRegistry extends Registry<String> {
 *         public StringRegistry() {
 *             super(256); // A max size of 256 with 256 identifiers to assign
 *         }
 *     }
 * }
 * <br>
 * After having created the class, you can then register and retrieve items from the registry with the methods provided.
 * <br>
 * {@snippet lang=java :
 *     StringRegistry stringRegistry = new StringRegistry();
 *
 *     stringRegistry.register(new Identifier("yee", "haw"), "Yee haw");
 *     stringRegistry.register(new Identifier("yee", "yee"), "Yee yee");
 *
 *     String result = stringRegistry.get(new Identifier("yee", "haw"));
 * }
 * @param <T>
 */
public abstract class Registry<T> {

    private final HashSet<Identifier> relevantIdentifiers;
    private final T[] entries;
    private final Identifier[] identifiers;
    private int nextId = 0;

    protected Registry(int maxSize) {
        relevantIdentifiers = new HashSet<>();
        //noinspection unchecked
        entries = (T[]) new Object[maxSize];
        identifiers = new Identifier[maxSize];
    }

    public T get(Identifier i) {
        if (!relevantIdentifiers.contains(i)) {
            throw new IllegalArgumentException("Illegal identifier");
        }
        T entry = entries[i.getId()];
        if (entry != null) {
            return entry;
        }
        throw new IllegalArgumentException("Illegal identifier");
    }

    @Contract(pure = true)
    public T getFromId(int i) {
        if (i > nextId || i < 0) {
            throw new ArrayIndexOutOfBoundsException();
        }
        T entry = entries[i];
        if (entry != null) {
            return entry;
        }
        throw new ArrayIndexOutOfBoundsException();
    }

    public Identifier getIdentifierFromId(int id) {
        return identifiers[id];
    }

    public synchronized void register(Identifier identifier, T entry) {
        if (nextId >= identifiers.length) {
            throw new ArrayIndexOutOfBoundsException("No more available spaces");
        }
        identifier.setId(nextId++);
        entries[identifier.getId()] = entry;
        relevantIdentifiers.add(identifier);
        identifiers[identifier.getId()] = identifier;
    }

    @Contract(pure = true)
    protected List<T> getEntryList() {
        return Arrays.asList(entries);
    }

    protected Set<Identifier> getRelevantIdentifiers() {
        return Collections.unmodifiableSet(relevantIdentifiers);
    }

    protected void clearRegistry() {
        Arrays.fill(identifiers, null);
        relevantIdentifiers.clear();
        Arrays.fill(entries, null);
        nextId = 0;
    }

}
