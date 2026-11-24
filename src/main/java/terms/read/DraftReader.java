package terms.read;

import static java.nio.file.LinkOption.NOFOLLOW_LINKS;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Reads one agreement: the .md and .txt files of one folder (any capitals), in name order, as strict UTF-8. A
 * symbolic link is never followed, so no file from outside the folder is read through one.
 */
public final class DraftReader {

    /** The largest draft file read, 2 MB. A larger one is a read error, so one file cannot exhaust memory. */
    private static final long MAX_BYTES = 2L * 1024 * 1024;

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

    /**
     * The draft file names in plain string order, so the order is the same on every operating system. Each entry
     * is looked at without following links: a draft name that is a symbolic link, or a file over 2 MB, is a read
     * error rather than a silent skip.
     */
    private static List<String> draftNames(Path folder) {
        List<String> names = new ArrayList<>();
        try (Stream<Path> listing = Files.list(folder)) {
            for (Path path : listing.toList()) {
                String name = path.getFileName().toString();
                String lower = name.toLowerCase(Locale.ROOT);
                boolean draft = lower.endsWith(".md") || lower.endsWith(".txt");
                BasicFileAttributes entry = Files.readAttributes(path, BasicFileAttributes.class, NOFOLLOW_LINKS);
                if (draft && entry.isSymbolicLink()) {
                    throw new DraftReadException(slashes(path) + " is a symbolic link; only plain files are read");
                } else if (draft && entry.isRegularFile() && entry.size() > MAX_BYTES) {
                    throw new DraftReadException(slashes(path) + " is over 2 MB, the largest draft file read");
                } else if (draft && entry.isRegularFile()) {
                    names.add(name);
                }
            }
        } catch (IOException e) {
            throw new DraftReadException("cannot list " + slashes(folder));
        }
        Collections.sort(names);
        return names;
    }

    /**
     * The file's text, opened without following links. A new decoder reports bad bytes instead of replacing them,
     * so a non-UTF-8 file fails.
     */
    private static String decode(Path file) {
        try (InputStream in = Files.newInputStream(file, NOFOLLOW_LINKS)) {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(in.readAllBytes())).toString();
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
