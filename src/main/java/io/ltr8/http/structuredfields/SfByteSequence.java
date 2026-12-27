package io.ltr8.http.structuredfields;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * A Byte Sequence (RFC 9651 §3.3.5): any octets. The record holds its own copy and hands out copies, so that no caller
 * can change one: {@link #value()} is a new array on every call, and {@link #length()} and {@link #octetAt(int)} read
 * it without one. Two are equal where their octets are. {@code toString()} is §4.1.8's text: the octets in base64
 * (RFC 4648 §4), padded with {@code =} and with its pad bits zero, between two {@code :}, as ltr8-bytes writes it.
 * ltr8-bytes writes at most 134,217,728 octets, 128 MiB, so a Byte Sequence of more is refused as it is made.
 *
 * @param value the octets
 */
public record SfByteSequence(byte[] value) implements BareItem {

    /**
     * The Byte Sequence of a copy of {@code value}, which a caller may change after with no effect on it.
     *
     * @throws StructuredFieldValueException {@code BYTE_SEQUENCE_LENGTH}, if it holds more than 134,217,728 octets,
     *         which ltr8-bytes writes no text for
     * @throws NullPointerException if {@code value} is null
     */
    public SfByteSequence {
        // Judged before the copy, so that a refused value is not copied. A record has no other constructor, so every
        // Byte Sequence, read or made, passes here. A read never meets it: a field is at most 262,144 code points, so
        // its content between the colons is at most 262,142 characters of base64, which hold at most 196,606 octets.
        if (value.length > Imports.MOST_OCTETS) {
            throw new StructuredFieldValueException(StructuredFieldValueException.Reason.BYTE_SEQUENCE_LENGTH,
                    "a Byte Sequence holds at most " + Imports.MOST_OCTETS + " octets, the most ltr8-bytes writes, "
                            + "and this one holds more");
        }
        value = value.clone();
    }

    /** The octets, a new array on every call. */
    @Override
    public byte[] value() {
        return value.clone();
    }

    /** The number of octets. */
    public int length() {
        return value.length;
    }

    /**
     * The octet at {@code index}.
     *
     * @throws IndexOutOfBoundsException if {@code index} is not within the octets
     */
    public byte octetAt(int index) {
        return value[index];
    }

    /** Two Byte Sequences are equal where their octets are. */
    @Override
    public boolean equals(Object other) {
        return other instanceof SfByteSequence that && Arrays.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(value);
    }

    @Override
    public String toString() {
        // At most 178,956,974 characters, as a Byte Sequence holds at most MOST_OCTETS.
        byte[] text = new byte[(int) (2 + Imports.BASE64.encoding().textLength(value.length))];
        text[Imports.BASE64.write(text, 1, value, 0, value.length)] = ':';
        text[0] = ':';
        return new String(text, StandardCharsets.US_ASCII);
    }
}
