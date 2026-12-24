import org.jetbrains.annotations.NotNull;

void main() throws IOException {
    indexDirectory("res/textures/");
    indexDirectory("res/shaders/");
}

void indexDirectory(String directory) throws IOException {
    List<String> names = new ArrayList<>();
    Path root = Paths.get(directory);
    Path exemptFile = root.resolve("exempt.txt");
    List<Path> exemptNames = Files.readAllLines(exemptFile).stream()
            .map(line -> root.resolve(line).normalize())
            .toList();
    Path indexFile = root.resolve("index.txt");
    Files.deleteIfExists(indexFile);
    Files.createFile(indexFile);
    Files.walkFileTree(root, new SimpleFileVisitor<>() {
        @Override
        public @NotNull FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attrs) throws IOException {
            Path relative = root.relativize(file).normalize();
            if (!Files.isSameFile(file, indexFile) && !Files.isSameFile(file, exemptFile) &&
                    exemptNames.stream().noneMatch(ex -> {
                        try {
                            return Files.isSameFile(ex, file);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    })) {
                names.add(relative.toString());
            }
            return FileVisitResult.CONTINUE;
        }
    });
    try (BufferedWriter bw = Files.newBufferedWriter(indexFile)) {
        for (String name : names) {
            bw.write(name);
            bw.write("\n");
        }
    }
}

