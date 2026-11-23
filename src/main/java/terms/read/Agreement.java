package terms.read;

import java.util.List;

/** One agreement: the folder it was read from, with forward slashes, and its files in name order. */
public record Agreement(String name, List<SourceFile> files) {

    public Agreement {
        files = List.copyOf(files);
    }
}
