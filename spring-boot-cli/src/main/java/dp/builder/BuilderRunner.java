package dp.builder;

import java.net.URI;

public class BuilderRunner {
    static void main (String[] args) throws Exception {
        var c = ComplexObject.builder("abc", new URI("https://abc")).priority(ComplexObject.Priority.CRITICAL).build();

    }
}
