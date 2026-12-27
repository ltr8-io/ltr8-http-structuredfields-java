package io.ltr8.http.structuredfields;

import static io.ltr8.http.structuredfields.Rfc9651.charAt;
import static io.ltr8.http.structuredfields.Rfc9651.isDigit;

import io.ltr8.bytes.BytesConstraintException;
import io.ltr8.bytes.BytesFormat;
import io.ltr8.bytes.BytesSyntaxException;
import io.ltr8.datetime.DateTimeSyntaxException;
import io.ltr8.datetime.EpochSecondsConstraintException;
import io.ltr8.datetime.EpochSecondsFormat;
import io.ltr8.datetime.EpochSecondsTextException;
import io.ltr8.http.structuredfields.StructuredFieldSyntaxException.Reason;
import io.ltr8.number.DecimalFormat;
import io.ltr8.number.DecimalRounding;
import io.ltr8.number.DecimalWriter;
import io.ltr8.number.IntegerFormat;
import io.ltr8.number.NumberConstraintException;
import io.ltr8.number.NumberGrammar;
import io.ltr8.number.NumberLimitException;
import io.ltr8.number.NumberSyntaxException;
import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * The parts of RFC 9651 another ltr8 library reads and writes, each under the settings the hub's suite names (its
 * README, The imports), and the map from each one's refusal to this library's reason and index. A port in any
 * language hands each the same range under the same settings, so a setting changed here changes an answer the suite
 * asks for.
 *
 * <p>Every refusal of an import is answered as this library's own {@link Refused}, of the reason and the index the
 * suite's map gives, which the reader catches where it handed the range and judges as it judges every refusal; or as
 * a fault of this library where the settings make it impossible. No import's exception is made but one: ltr8-number's
 * {@link DecimalWriter} has no refusal of the caller's, and refuses a Decimal past twelve digits with its own
 * {@code NumberConstraintException}, which {@link SfDecimal} catches and answers as {@code DECIMAL_RANGE}, keeping no
 * cause. So nothing of an import's refusal, its message or its type, reaches a caller.
 */
final class Imports {

    /**
     * The most octets ltr8-bytes writes as text, the greatest {@code maxLength} its format takes, which it answers by no
     * accessor: so the most a Byte Sequence holds. {@code ImportsTest} holds that a format builds at it and not one past.
     */
    static final int MOST_OCTETS = 134_217_728;

    /** §4.2.4's Integer and Decimal: leading zeros read, no exponent, and the digits of §3.3.1 and §3.3.2. */
    static final NumberGrammar NUMBER = NumberGrammar.builder()
            .allowLeadingZeros(true)
            .refuseExponent(true)
            .maxIntegerDigits(15)
            .maxDecimalIntegerDigits(12)
            .maxFractionDigits(3)
            .build();

    /**
     * The value of a run {@link #NUMBER} scanned with no point, under the same settings, so that it refuses nothing the
     * scan ended after: 16 characters at most, within its length, and 15 digits, within a {@code long}.
     */
    static final IntegerFormat INTEGER = IntegerFormat.builder()
            .allowLeadingZeros(true)
            .maxIntegerDigits(15)
            .readRefusal(new IntegerFormat.ReadRefusal() {
                @Override
                public RuntimeException syntax(CharSequence text, int from, int to, IntegerFormat format,
                        NumberSyntaxException.Reason reason, int index) {
                    return unmapped("ltr8-number's integer " + reason);
                }

                @Override
                public RuntimeException length(CharSequence text, int from, int to, IntegerFormat format,
                        NumberConstraintException.Constraint constraint, long count, long bound) {
                    return unmapped("ltr8-number's integer " + constraint);
                }

                @Override
                public RuntimeException bound(CharSequence text, int from, int to, IntegerFormat format,
                        NumberConstraintException.Constraint constraint, BigInteger bound) {
                    return unmapped("ltr8-number's integer " + constraint);
                }

                @Override
                public RuntimeException limit(CharSequence text, int from, int to, IntegerFormat format,
                        NumberLimitException.Limit limit, long bound) {
                    return unmapped("ltr8-number's integer " + limit);
                }
            })
            .build();

    /**
     * The value of a run {@link #NUMBER} scanned with a point, under the same settings, so that it refuses nothing the
     * scan ended after: 17 characters at most, within its length, and 15 digits, within decimal128's exponent.
     */
    static final DecimalFormat DECIMAL = DecimalFormat.builder()
            .allowLeadingZeros(true)
            // Held for the suite's "same settings": no read here meets an exponent, which the scan refuses first.
            .refuseExponent(true)
            .maxIntegerDigits(15)
            .maxDecimalIntegerDigits(12)
            .maxFractionDigits(3)
            .readRefusal(new DecimalFormat.ReadRefusal() {
                @Override
                public RuntimeException syntax(CharSequence text, int from, int to, DecimalFormat format,
                        NumberSyntaxException.Reason reason, int index) {
                    return unmapped("ltr8-number's decimal " + reason);
                }

                @Override
                public RuntimeException length(CharSequence text, int from, int to, DecimalFormat format,
                        NumberConstraintException.Constraint constraint, long count, long bound) {
                    return unmapped("ltr8-number's decimal " + constraint);
                }

                @Override
                public RuntimeException bound(CharSequence text, int from, int to, DecimalFormat format,
                        NumberConstraintException.Constraint constraint, BigDecimal bound) {
                    return unmapped("ltr8-number's decimal " + constraint);
                }

                @Override
                public RuntimeException limit(CharSequence text, int from, int to, DecimalFormat format,
                        NumberLimitException.Limit limit, long bound) {
                    return unmapped("ltr8-number's decimal " + limit);
                }
            })
            .build();

    /** §4.1.5's text of a Decimal: rounded to three places, half to even, and refused past twelve digits. */
    static final DecimalWriter DECIMAL_TEXT = DecimalWriter.builder()
            .maxFractionDigits(3)
            .minFractionDigits(1)
            .rounding(DecimalRounding.HALF_EVEN)
            .maxIntegerDigits(12)
            .build();

    /**
     * §4.2.9's seconds, after the {@code @}, and §4.1.10's text of them: the sign and no more than sixteen digits are
     * handed, so its bound on digits refuses the sixteenth and its own length, 17, never refuses what is handed. A
     * Date is judged as it is made, so no count written is past its bounds.
     */
    static final EpochSecondsFormat DATE = EpochSecondsFormat.builder()
            .allowLeadingZeros(true)
            .maxDigits(15)
            .min(-Rfc9651.MAX_INTEGER)
            .max(Rfc9651.MAX_INTEGER)
            .maxLength(17)
            .readRefusal(new EpochSecondsFormat.ReadRefusal() {
                /**
                 * {@code DIGIT} at {@code index}: no digit where one belongs, after the {@code @} or the {@code -}, or
                 * at the end of what was handed. With leading zeros allowed, a digit is refused only past the bound,
                 * and that refusal arrives at {@link #maxDigits}, so none arrives here.
                 */
                @Override
                public RuntimeException syntax(CharSequence text, int from, int to, EpochSecondsFormat format,
                        DateTimeSyntaxException.Reason reason, int index) {
                    if (reason != DateTimeSyntaxException.Reason.DIGIT) {
                        return unmapped("ltr8-datetime's " + reason);
                    }
                    return new Refused(Reason.NUMBER_DIGIT, index);
                }

                @Override
                public RuntimeException maxDigits(CharSequence text, int from, int to, EpochSecondsFormat format,
                        long bound, int index) {
                    return new Refused(Reason.INTEGER_DIGITS, index);
                }

                @Override
                public RuntimeException length(CharSequence text, int from, int to, EpochSecondsFormat format,
                        EpochSecondsConstraintException.Constraint constraint, long count, long bound) {
                    return unmapped("ltr8-datetime's " + constraint);
                }

                @Override
                public RuntimeException bound(CharSequence text, int from, int to, EpochSecondsFormat format,
                        EpochSecondsConstraintException.Constraint constraint, long bound) {
                    return unmapped("ltr8-datetime's " + constraint);
                }
            })
            .writeRefusal(new EpochSecondsFormat.WriteRefusal() {
                @Override
                public RuntimeException syntax(CharSequence text, EpochSecondsFormat format,
                        DateTimeSyntaxException.Reason reason, int index) {
                    return unmapped("ltr8-datetime's write " + reason);
                }

                @Override
                public RuntimeException maxDigits(CharSequence text, EpochSecondsFormat format, long bound,
                        int index) {
                    return unmapped("ltr8-datetime's write maxDigits");
                }

                @Override
                public RuntimeException length(EpochSecondsFormat format,
                        EpochSecondsConstraintException.Constraint constraint, long count, long bound) {
                    return unmapped("ltr8-datetime's write " + constraint);
                }

                @Override
                public RuntimeException bound(CharSequence text, EpochSecondsFormat format,
                        EpochSecondsConstraintException.Constraint constraint, long bound) {
                    return unmapped("ltr8-datetime's write " + constraint);
                }

                @Override
                public RuntimeException unwritable(EpochSecondsFormat format, EpochSecondsTextException.Reason reason) {
                    return unmapped("ltr8-datetime's write " + reason);
                }
            })
            .build();

    /**
     * §4.2.7's base64, of the content between the colons once its alphabet is judged: padding may be missing, as
     * §4.2.7 advises ("parsers SHOULD NOT fail when "=" padding is not present"). Its bound on octets, 16 MiB, is
     * never met: the longest text read, 262,144 characters, holds fewer than 196,608 octets.
     */
    static final BytesFormat BYTE_SEQUENCE = BytesFormat.builder()
            .allowMissingPadding(true)
            .readRefusal(new BytesFormat.ReadRefusal() {
                /**
                 * {@code LENGTH}, of no index, at the content's first character, a fault of the whole content;
                 * {@code PADDING} and {@code TRAILING} at the character refused. The alphabet is judged before, so
                 * {@code CHARACTER} is never met.
                 */
                @Override
                public RuntimeException syntax(CharSequence text, int from, int to, BytesFormat format,
                        BytesSyntaxException.Reason reason, int index) {
                    return switch (reason) {
                        case LENGTH -> new Refused(Reason.BYTE_SEQUENCE_LENGTH, from);
                        case PADDING, TRAILING -> new Refused(Reason.BYTE_SEQUENCE_PADDING, index);
                        default -> unmapped("ltr8-bytes' " + reason);
                    };
                }

                @Override
                public RuntimeException length(CharSequence text, int from, int to, BytesFormat format,
                        BytesConstraintException.Constraint constraint, long count, long bound) {
                    return unmapped("ltr8-bytes' " + constraint);
                }
            })
            .build();

    /**
     * §4.1.8's base64 of a Byte Sequence's octets, padded and with its pad bits zero, as {@link #BYTE_SEQUENCE} reads
     * it back. ltr8-bytes bounds a write as it bounds a read, so this is set to its ceiling, {@link #MOST_OCTETS}, and
     * a Byte Sequence of more is refused as it is made: no write refuses.
     */
    static final BytesFormat BASE64 = BytesFormat.builder()
            .maxLength(MOST_OCTETS)
            .writeRefusal(new BytesFormat.WriteRefusal() {
                @Override
                public RuntimeException syntax(CharSequence text, BytesFormat format,
                        BytesSyntaxException.Reason reason, int index) {
                    return unmapped("ltr8-bytes' write " + reason);
                }

                @Override
                public RuntimeException length(BytesFormat format, BytesConstraintException.Constraint constraint,
                        long count, long bound) {
                    // SfByteSequence refuses more than MOST_OCTETS as it is made, so no value written reaches it.
                    return unmapped("ltr8-bytes' write " + constraint);
                }
            })
            .build();

    private Imports() {
    }

    /**
     * The reason and the index of a {@link #NUMBER} scan of the number at {@code start} refused at {@code index},
     * {@code CHARACTER} where it is before {@code end} and {@code END} at it: the first row of the suite's map that
     * holds, by the character before the index and the one at it.
     *
     * <p>The scan refuses at the number's start a special value its grammar does not read, {@code -.inf} or
     * {@code -.infinity}, and nothing else there, since a number begins with {@code -} or a digit. §4.2.4 refuses the
     * {@code .} after the {@code -}, as the scan refuses {@code -.5}: {@code NUMBER_DIGIT} one past the start, the
     * map's first row, and the answer its second gives at that index.
     */
    static Refused numberRefused(CharSequence text, int start, int index, int end) {
        if (index == start) {
            return new Refused(Reason.NUMBER_DIGIT, start + 1);
        }
        char before = charAt(text, index - 1);
        if (before == '-') {
            return new Refused(Reason.NUMBER_DIGIT, index);
        }
        if (before == '.') {
            return new Refused(Reason.DECIMAL_NO_FRACTION, index);
        }
        if (index < end) {
            char at = charAt(text, index);
            if (at == '.') {
                return new Refused(Reason.DECIMAL_INTEGER_DIGITS, index);
            }
            if (isDigit(at)) {
                // A digit is refused fifteen past an Integer's start or four past a Decimal's point, which is at
                // least one past its start, so index - 4 is within the number.
                return new Refused(charAt(text, index - 4) == '.' ? Reason.DECIMAL_FRACTION_DIGITS
                        : Reason.INTEGER_DIGITS, index);
            }
        }
        // A number begins with '-' or a digit and is read with no exponent, so no other refusal is met.
        throw unmapped("a scan of ltr8-number");
    }

    /**
     * The fault of a refusal of an import that the settings make impossible: a fault of this library, which no text
     * should reach. It names the refusal's kind and nothing of the text.
     */
    private static IllegalStateException unmapped(String refusal) {
        return new IllegalStateException(refusal + " refusal has no reason of RFC 9651 mapped to it");
    }
}
