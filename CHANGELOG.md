# Changelog

What each version of `ltr8-http-structuredfields` changed. Its `MAJOR.MINOR` is the project's, the same in every
port; its patch is this port's own.

## Unreleased

- The first implementation. `SfList`, `SfDictionary` and `SfItem` read a field by RFC 9651 §4.2, through `parse`,
  `tryParse`, `isValid` and a `StructuredFieldParser` built with `maxLength`, 32,768 code points unless set and at
  most 262,144, and `minLength`; a parser reads a `CharSequence`, a range of one, or a field's octets. Each value is an
  immutable record or class, judged as it is made, and written by its `toString()` as §4.1 serializes it. A text's
  refusal is a `StructuredFieldSyntaxException`, with one of 27 reasons and an index, or a
  `StructuredFieldConstraintException` of its length, under the sealed `StructuredFieldParserException`; a value's is
  a `StructuredFieldValueException`, with one of 8 reasons. None holds anything of the text.
- An Integer's and a Decimal's digits are read by ltr8-number's formats, a Date's seconds by ltr8-datetime's, a Byte
  Sequence's base64 by ltr8-bytes', and a Display String's UTF-8 by ltr8-unicode-units; a Decimal is rounded as it is
  made, by ltr8-number's writer, and holds the number it writes. A Date and a Byte Sequence are written by the same
  formats.
- A Byte Sequence of more than 134,217,728 octets, the most ltr8-bytes writes, is refused as it is made, with a
  `StructuredFieldValueException` of a new reason, `BYTE_SEQUENCE_SIZE` (ltr8-io/ltr8-http-structuredfields#9). It is
  a change against this library's `main`, which no release holds: `main` made and wrote such a value, and no released
  version ever made one. A Byte Sequence read from a field never reaches it. A `switch` over
  `StructuredFieldValueException.Reason` with no `default` must name it.
