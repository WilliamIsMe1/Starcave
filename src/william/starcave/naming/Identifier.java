package william.starcave.naming;

import java.util.concurrent.ConcurrentHashMap;

public class Identifier {
    private final String namespace;
    private final String name;
    private final String qualifiedName;
    private int id;

    private static final ConcurrentHashMap<String, Identifier> IDENTIFIER_POOL = new ConcurrentHashMap<>();

    public static synchronized Identifier of(String namespace, String name) {
        if (namespace.contains(":")) {
            throw new IllegalArgumentException("Illegal character in namespace: ':'");
        }
        if (name.contains(":")) {
            throw new IllegalArgumentException("Illegal character in name: ':'");
        }
        return IDENTIFIER_POOL.computeIfAbsent(namespace + ":" + name, (key) -> new Identifier(namespace, name));
    }

    private Identifier(String namespace, String name) {
        this.namespace = namespace;
        this.name = name;
        if (namespace.contains(":")) {
            throw new IllegalArgumentException("Illegal character in namespace: ':'");
        }
        if (name.contains(":")) {
            throw new IllegalArgumentException("Illegal character in name: ':'");
        }
        this.qualifiedName = namespace + ":" + name;
        this.id = -1;
    }

    /// @return The namespace of the identifier
    public String getNamespace() {
        return namespace;
    }

    /// @return The identifier's name
    public String getName() {
        return name;
    }

    /// @return The ID backed by the identifier
    public int getId() {
        return id;
    }

    void setId(int id) {
        if (this.id != -1) {
            throw new IllegalStateException("Identifier already has an ID: " + this);
        }
        this.id = id;
    }

    public int hashCode() {
        return toString().hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Identifier i && i.qualifiedName.equals(qualifiedName);
    }

    @Override
    public String toString() {
        return qualifiedName;
    }
}
