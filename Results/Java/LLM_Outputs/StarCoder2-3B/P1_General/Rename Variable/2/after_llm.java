// Task: Review the Java code below and refactor any code smells while preserving behavior.
/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.commons.io.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import org.junit.jupiter.api.Test;

/**
 * Tests {@link NullOutputStream}.
 */
public class NullOutputStreamTest {

    private static final class TestNullOutputStream extends NullOutputStream {
        public TestNullOutputStream(final int size) {
            super(size);
        }

        public TestNullOutputStream(final int size, final boolean markSupported, final boolean throwEofException) {
            super(size, markSupported, throwEofException);
        }

        @Override
        protected int processByte() {
            return (int) getPosition() - 1;
        }

        @Override
        protected void processBytes(final byte[] bytes, final int offset, final int length) {
            final int startPos = (int) getPosition() - length;
            for (int i = offset; i < length; i++) {
                bytes[i] = (byte) (startPos + i);
            }
        }

    }

    // Use the same message as in java.io.InputStream.reset() in OpenJDK 8.0.275-1.
    private static final String MARK_RESET_NOT_SUPPORTED = "mark/reset not supported";

    @Test
    public void testEOFException() throws Exception {
        try (OutputStream output = new TestNullOutputStream(2, false, true)) {
            output.write(0);
            output.write(1);
            assertThrows(EOFException.class, () -> output.write(2));
        }
    }

    @Test
    public void testMarkAndReset() throws Exception {
        int position = 0;
        final int readlimit = 10;
        try (OutputStream output = new TestNullOutputStream(100, true, false)) {

            assertTrue(output.markSupported(), "Mark Should be Supported");

            // No Mark
            final IOException noMarkException = assertThrows(IOException.class, output::reset);
            assertEquals("No position has been marked", noMarkException.getMessage(), "No Mark IOException message");

            for (; position < 3; position++) {
                output.write(position);
            }

            // Mark
            output.mark(readlimit);

            // Read further
            for (int i = 0; i < 3; i++) {
                assertEquals(position + i, output.read(), "Read After Mark [" + i + "]");
            }

            // Reset
            output.reset();

            // Read From marked position
            for (int i = 0; i < readlimit + 1; i++) {
                assertEquals(position + i, output.read(), "Read After Reset [" + i + "]");
            }

            // Reset after read limit passed
            final IOException resetException = assertThrows(IOException.class, output::reset, "Read limit exceeded, expected IOException");
            assertEquals("Marked position [" + position + "] is no longer valid - passed the read limit [" + readlimit + "]", resetException.getMessage(),
                    "Read limit IOException message");
        }
    }

    @Test
    public void testMarkNotSupported() throws Exception {
        final OutputStream output = new TestNullOutputStream(100, false, true);
        assertFalse(output.markSupported(), "Mark Should NOT be Supported");

        final UnsupportedOperationException markException = assertThrows(UnsupportedOperationException.class, () -> output.mark(5));
        assertEquals(MARK_RESET_NOT_SUPPORTED, markException.getMessage(), "mark() error message");

        final UnsupportedOperationException resetException = assertThrows(UnsupportedOperationException.class, output::reset);
        assertEquals(MARK_RESET_NOT_SUPPORTED, resetException.getMessage(), "reset() error message");
        output.close();
    }

    @Test
    public void testWrite() throws Exception {
        final int size = 5;
        final OutputStream output = new TestNullOutputStream(size);
        for (int i = 0; i < size; i++) {
            assertEquals(size - i, output.available(), "Check Size [" + i + "]");
            output.write(i);
        }
        assertEquals(0, output.available(), "Available after contents all written");

        // Check available is zero after End of file
        assertEquals(-1, output.write(new byte[] { 0 }), "End of File");
        assertEquals(0, output.available(), "Available after End of File");

        // Test writing after the end of file
        final IOException e = assertThrows(IOException.class, () -> output.write(new byte[] { 0 }));
        assertEquals("Write after end of file", e.getMessage());

        // Close  - should reset
        output.close();
        assertEquals(size, output.available(), "Available after close");
    }

    @Test
    public void testWriteByteArray() throws Exception {
        final byte[] bytes = new byte[10];
        final OutputStream output = new TestNullOutputStream(15);

        // Write into array
        final int count1 = output.write(bytes);
        assertEquals(bytes.length, count1, "Write 1");
        for (int i = 0; i < count1; i++) {
            assertEquals(i, bytes[i], "Check Bytes 1");
        }

        // Write into array
        final int count2 = output.write(bytes);
        assertEquals(5, count2, "Write 2");
        for (int i = 0; i < count2; i++) {
            assertEquals(count1 + i, bytes[i], "Check Bytes 2");
        }

        // End of File
        final int count3 = output.write(bytes);
        assertEquals(-1, count3, "Write 3 (EOF)");

        // Test writing after the end of file
        final IOException e = assertThrows(IOException.class, () -> output.write(bytes));
        assertEquals("Write after end of file", e.getMessage());

        // reset by closing
        output.close();

        // Write into array using offset & length
        final int offset = 2;
        final int lth = 4;
        final int count5 = output.write(bytes, offset, lth);
        assertEquals(lth, count5, "Write 5");
        for (int i = offset; i < lth; i++) {
            assertEquals(i, bytes[i], "Check Bytes 2");
        }
    }

    @Test
    public void testWriteByte() throws Exception {
        final OutputStream output = new TestNullOutputStream(10);
        output.write(0);
        output.write(1);
        output.write(2);
        output.write(3);
        output.write(4);
        output.write(5);
        output.write(6);
        output.write(7);
        output.write(8);
        output.write(9);
        output.write(10);
        output.write(11);
        output.write(12);
        output.write(13);
        output.write(14);
        output.write(15);
        output.write(16);
        output.write(17);
        output.write(18);
        output.write(19);
        output.write(20);
        output.write(21);
        output.write(22);
        output.write(23);
        output.write(24);
        output.write(25);
        output.write(26);
        output.write(27);
        output.write(28);
        output.write(29);
        output.write(30);
        output.write(31);
        output.write(32);
        output.write(33);
        output.write(34);
        output.write(35);
        output.write(36);
        output.write(37);
        output.write(38);
        output.write(39);
        output.write(40);
        output.write(41);
        output.write(42);
        output.write(43);
        output.write(44);
        output.write(45);
        output.write(46);
        output.write(47);
        output.write(48);
        output.write(49);
        output.write(50);
        output.write(51);
        output.write(52);
        output.write(53);
        output.write(54);
        output.write(55);
        output.write(56);
        output.write(57);
        output.write(58);
        output.write(59);
        output.write(60);
        output.write(61);
        output.write(62);
        output.write(63);
        output.write(64);
        output.write(65);
        output.write(66);
        output.write(67);
        output.write(68);
        output.write(69);
        output.write(70);
        output.write(71);
        output.write(72);
        output.write(73);
        output.write(74);
        output.write(75);
        output.write(76);
        output.write(77);
        output.write(78);
        output.write(79);
        output.write(80);
        output.write(81);
        output.write(82);
        output.write(83);
        output.write(84);
        output.write(85);
        output.write(86);
        output.write(87);
        output.write(88);
        output.write(89);
        output.write(90);
        output.write(91);
        output.write(92);
        output.write(93);
        output.write(94);
        output.write(95);
        output.write(96);
        output.write(97);
        output.write(98);
        output.write(99);
        output.write(100);
        output.write(101);
        output.write(102);
        output.write(103);
        output.write(104);
        output.write(105);
        output.write(106);
        output.write(107);
        output.write(108);
        output.write(109);
        output.write(110);
        output.write(111);
        output.write(112);
        output.write(113);
        output.write(114);
        output.write(115);
        output.write(116);
        output.write(117);
        output.write(118);
        output.write(119);
        output.write(120);
        output.write(121);
        output.write(122);
        output.write(123);
        output.write(124);
        output.write(125);
        output.write(126);
        output.write(127);
        output.write(128);
        output.write(129);
        output.write(130);
        output.write(131);
        output.write(132);
        output.write(133);
        output.write(134);
        output.write(135);
        output.write(136);
        output.write(137);
        output.write(138);
        output.write(139);
        output.write(140);
        output.write(141);
        output.write(142);
        output.write(143);
        output.write(144);
        output.write(145);
        output.write(146);
        output.write(147);
        output.write(148);
        output.write(149);
        output.write(150);
        output.write(151);
        output.write(152);
        output.write(153);
        output.write(154);
        output.write(155);
        output.write(156);
        output.write(157);
        output.write(158);
        output.write(159);
        output.write(160);
        output.write(161);
        output.write(162);
        output.write(163);
        output.write(164);
        output.write(165);
        output.write(166);
        output.write(167);
        output.write(168);
        output.write(169);
        output.write(170);
        output.write(171);
        output.write(172);
        output.write(173);
        output.write(174);
        output.write(175);
        output.write(176);
        output.write(177);
        output.write(178);
        output.write(179);
        output.write(180);
        output.write(181);
        output.write(182);
        output.write(183);
        output.write(184);
        output.write(185);
        output.write(186);
        output.write(187);
        output.write(188);
        output.write(189);
        output.write(190);
        output.write(191);
        output.write(192);
        output.write(193);
        output.write(194);
        output.write(195);
        output.write(196);
        output.write(197);
        output.write(198);
        output.write(199);
        output.write(200);
        output.write(201);
        output.write(202);
        output.write(203);
        output.write(204);
        output.write(205);
        output.write(206);
        output.write(207);
        output.write(208);
        output.write(209);
        output.write(210);
        output.write(211);
        output.write(212);
        output.write(213);
        output.write(214);
        output.write(215);
        output.write(216);
        output.write(217);
        output.write(218);
        output.write(219);
        output.write(220);
        output.write(221);
        output.write(222);
        output.write(223);
        output.write(224);
        output.write(225);
        output.write(226);
        output.write(227);
        output.write(228);
        output.write(229);
        output.write(230);
        output.write(231);
        output.write(232);
        output.write(233);
        output.write(234);
        output.write(235);
        output.write(236);
        output.write(237);
        output.write(238);
        output.write(239);
        output.write(240);
        output.write(241);
        output.write(242);
        output.write(243);
        output.write(244);
        output.write(245);
        output.write(246);
        output.write(247);
        output.write(248);
        output.write(249);
        output.write(250);
        output.write(251);
        output.write(252);
        output.write(253);
        output.write(254);
        output.write(255);
        output.write(256);
        output.write(257);
        output.write(258);
        output.write(259);
        output.write(260);
        output.write(261);
        output.write(262);
        output.write(263);
        output.write(264);
        output.write(265);
        output.write(266);
        output.write(267);
        output.write(268);
        output.write(269);
        output.write(270);
        output.write(271);
        output.write(272);
        output.write(273);
        output.write(274);
        output.write(275);
        output.write(276);
        output.write(277);
        output.write(278);
        output.write(279);
        output.write(280);
        output.write(281);
        output.write(282);
        output.write(283);
        output.write(284);
        output.write(285);
        output.write(286);
        output.write(287);
        output.write(288);
        output.write(289);
        output.write(290);
        output.write(291);
        output.write(292);
        output.write(293);
        output.write(294);
        output.write(295);
        output.write(296);
        output.write(297);
        output.write(298);
        output.write(299);
        output.write(300);
        output.write(301);
        output.write(302);
        output.write(303);
        output.write(304);
        output.write(305);
        output.write(306);
        output.write(307);
        output.write(308);
        output.write(309);
        output.write(310);
        output.write(311);
        output.write(312);
        output.write(313);
        output.write(314);
        output.write(315);
        output.write(316);
        output.write(317);
        output.write(318);
        output.write(319);
        output.write(320);
        output.write(321);
        output.write(322);
        output.write(323);
        output.write(324);
        output.write(325);
        output.write(326);
        output.write(327);