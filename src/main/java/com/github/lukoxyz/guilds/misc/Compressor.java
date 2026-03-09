package com.github.lukoxyz.guilds.misc;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

public class Compressor {

    private final static int bufferAmount = 8;

    public static byte[] compress(String inputString) {

        byte[] bytes = inputString.getBytes(StandardCharsets.UTF_8);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream(bytes.length)) {

            byte[] buffer = new byte[bufferAmount];
            Deflater deflater = new Deflater();

            deflater.setLevel(Deflater.BEST_COMPRESSION);
            deflater.setInput(bytes);

            deflater.finish();

            while (!deflater.finished()) {

                int count = deflater.deflate(buffer);
                outputStream.write(buffer, 0, count);

            }

            return outputStream.toByteArray();

        }

        catch (Exception exception) { exception.printStackTrace(); }

        return null;
    }

    public static String decompress(byte[] compressedBytes) {

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[bufferAmount];
            Inflater inflater = new Inflater();

            inflater.setInput(compressedBytes);

            while (!inflater.finished()) {

                int count = inflater.inflate(buffer);
                outputStream.write(buffer, 0, count);

            }

            return new String(outputStream.toByteArray(), StandardCharsets.UTF_8);

        }

        catch (Exception exception) { exception.printStackTrace(); }

        return null;

    }

}
