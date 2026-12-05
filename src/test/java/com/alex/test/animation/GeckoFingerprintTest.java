package com.alex.test.animation;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The posing-code fingerprint: same code for the same instructions, whatever the debug info; a change shows. */
class GeckoFingerprintTest {

    /** A class "p/Sample" with "int f()" returning {@code answer}, with or without a line number, and a field "n". */
    private static byte[] sample(int answer, boolean lineNumbers, String fieldDesc) {
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
        writer.visit(Opcodes.V17, Opcodes.ACC_PUBLIC, "p/Sample", null, "java/lang/Object", null);
        writer.visitField(Opcodes.ACC_PRIVATE, "n", fieldDesc, null, null).visitEnd();
        MethodVisitor method = writer.visitMethod(Opcodes.ACC_PUBLIC, "f", "()I", null, null);
        method.visitCode();
        Label start = new Label();
        method.visitLabel(start);
        if (lineNumbers) method.visitLineNumber(42, start);
        method.visitLdcInsn(answer);
        method.visitInsn(Opcodes.IRETURN);
        if (lineNumbers) method.visitLocalVariable("this", "Lp/Sample;", null, start, start, 0);
        method.visitMaxs(0, 0);
        method.visitEnd();
        MethodVisitor lambda = writer.visitMethod(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC, "lambda$f$7", "()I", null, null);
        lambda.visitCode();
        lambda.visitLdcInsn(answer + 1);
        lambda.visitInsn(Opcodes.IRETURN);
        lambda.visitMaxs(0, 0);
        lambda.visitEnd();
        writer.visitEnd();
        return writer.toByteArray();
    }

    private static final GeckoFingerprint.Watch SAMPLE = new GeckoFingerprint.Watch("p.Sample", Set.of("f"));

    @Test
    void sameInstructionsGiveTheSameCodeWhateverTheDebugInfo() {
        Map<String, String> plain = GeckoFingerprint.of(sample(3, false, "I"), SAMPLE);
        Map<String, String> withLines = GeckoFingerprint.of(sample(3, true, "I"), SAMPLE);
        assertEquals(plain, withLines);
        assertEquals(Set.of("p.Sample#f()I", "p.Sample#lambda$f$#1()I", "p.Sample.n I"), plain.keySet());
        assertEquals("field", plain.get("p.Sample.n I"));
    }

    @Test
    void aChangedInstructionOrFieldChangesTheCode() {
        Map<String, String> three = GeckoFingerprint.of(sample(3, false, "I"), SAMPLE);
        Map<String, String> four = GeckoFingerprint.of(sample(4, false, "I"), SAMPLE);
        assertNotEquals(three.get("p.Sample#f()I"), four.get("p.Sample#f()I"));
        assertEquals(List.of("p.Sample#f()I (changed)", "p.Sample#lambda$f$#1()I (changed)"),
                GeckoFingerprint.differences(three, four));
        Map<String, String> longField = GeckoFingerprint.of(sample(3, false, "J"), SAMPLE);
        assertEquals(List.of("p.Sample.n I (missing)"), GeckoFingerprint.differences(three, longField));
    }

    @Test
    void membersOnlyTheLoadedClassHasAreNotDifferences() {
        Map<String, String> stored = new TreeMap<>(GeckoFingerprint.of(sample(3, false, "I"), SAMPLE));
        Map<String, String> loaded = new TreeMap<>(stored);
        loaded.put("p.Sample#g()V", "abcd");
        assertTrue(GeckoFingerprint.differences(stored, loaded).isEmpty());
        stored.put("p.Sample.gone", "field");
        assertEquals(List.of("p.Sample.gone (missing)"), GeckoFingerprint.differences(stored, loaded));
    }

    @Test
    void aMissingClassIsOneEntry() {
        Map<String, String> codes = GeckoFingerprint.all(name -> null);
        assertEquals(GeckoFingerprint.WATCHED.size(), codes.size());
        assertTrue(codes.values().stream().allMatch(GeckoFingerprint.MISSING::equals));
        assertTrue(GeckoFingerprint.differences(codes, Map.of()).isEmpty(), "missing on both sides is not a difference");
    }

    @Test
    void theStoredFileReadsBackWhatWasWritten() throws IOException {
        Map<String, String> codes = GeckoFingerprint.of(sample(3, false, "I"), SAMPLE);
        GeckoFingerprint.Stored stored = new GeckoFingerprint.Stored("4.8.4", codes);
        GeckoFingerprint.Stored back = GeckoFingerprint.parse(GeckoFingerprint.format(stored));
        assertEquals("4.8.4", back.version());
        assertEquals(codes, back.codes());
    }

    @Test
    void namesAreTakenApart() {
        assertEquals("process", GeckoFingerprint.baseName("lambda$process$4"));
        assertEquals("process", GeckoFingerprint.baseName("process"));
        assertEquals("lambda$process$", GeckoFingerprint.withoutLambdaNumber("lambda$process$12"));
        assertEquals("4.9.3", GeckoFingerprint.versionFromName("geckolib-neoforge-1.21.1-4.9.3.jar"));
        assertEquals("unknown", GeckoFingerprint.versionFromName("geckolib.jar"));
    }
}
