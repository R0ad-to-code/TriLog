package io.github.r0adtocode.trilog.session;

/** Thrown when no session has the requested id; the web layer turns it into a 404 (step 2.3). */
public class SessionNotFoundException extends RuntimeException {

    public SessionNotFoundException(Long id) {
        super("Training session " + id + " not found");
    }
}
