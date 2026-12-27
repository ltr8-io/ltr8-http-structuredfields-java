package io.ltr8.http.structuredfields;

import io.ltr8.http.structuredfields.StructuredFieldSyntaxException.Reason;

/**
 * A step of §4.2 that failed, carried out of the nested reads to {@link StructuredFieldParser}, which catches it: it
 * never reaches a caller. An import's refusal is one too, of the reason and the index the suite's map gives, which the
 * reader catches where it handed the import the range, so that §4.2's first step is judged before it as before every
 * other. It has no stack trace, since none is read, and so costs no more than its two fields.
 */
final class Refused extends RuntimeException {

    final Reason reason;
    final int index;

    Refused(Reason reason, int index) {
        super(null, null, false, false);
        this.reason = reason;
        this.index = index;
    }
}
