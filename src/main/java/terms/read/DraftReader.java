package terms.read;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/** Reads one agreement: the .md and .txt files of one folder (any capitals), in name order, as strict UTF-8. */
public final class DraftReader {

    private DraftReader() {
    }

    /** Reads and normalises every draft file in the folder. A folder that cannot be read throws DraftReadException. */
    public static Agreement read(Path folder) {
        String shown = slashes(folder);
        if (!Files.isDirectory(folder)) {
            throw new DraftReadException("no such folder: " + shown);
        }
        List<SourceFile> files = new ArrayList<>();
        for (String name : draftNames(folder)) {
            SourceFile file = Normaliser.normalise(name, decode(folder.resolve(name)));
            if (file.coverPage() && files.stream().anyMatch(SourceFile::coverPage)) {
                throw new DraftReadException(shown + "/" + name
                        + " is a second cover page file; one cover page per agreement is supported");
            }
            files.add(file);
        }
        if (files.isEmpty()) {
            throw new DraftReadException("no .md or .txt file in " + shown);
        }
        return new Agreement(shown, files);
    }

    /** The draft file names in plain string order, so the order is the same on every operating system. */
    private static List<String> draftNames(Path folder) {
        List<String> names = new ArrayList<>();
        try (Stream<Path> listing = Files.list(folder)) {
            for (Path path : listing.toList()) {
                String name = path.getFileName().toString();
                String lower = name.toLowerCase(Locale.ROOT);
                if (Files.isRegularFile(path) && (lower.endsWith(".md") || lower.endsWith(".txt"))) {
                    names.add(name);
                }
            }
        } catch (IOException e) {
            throw new DraftReadException("cannot list " + slashes(folder));
        }
        Collections.sort(names);
        return names;
    }

    /** The file's text. A new decoder reports bad bytes instead of replacing them, so a non-UTF-8 file fails. */
    private static String decode(Path file) {
        try {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(Files.readAllBytes(file))).toString();
        } catch (CharacterCodingException e) {
            throw new DraftReadException(slashes(file) + " is not UTF-8 text");
        } catch (IOException e) {
            throw new DraftReadException("cannot read " + slashes(file));
        }
    }

    private static String slashes(Path path) {
        return path.toString().replace('\\', '/');
    }
}
