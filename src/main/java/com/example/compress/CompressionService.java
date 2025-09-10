package com.example.compress;

import org.lz4.LZ4Factory;
import org.xerial.snappy.Snappy;
import com.github.luben.zstd.Zstd;
import org.brotli.dec.BrotliInputStream;
import org.brotli.enc.BrotliOutputStream;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;

public class CompressionService {

    private final byte[] payload;

    public CompressionService() {
        // generate 1MB sample payload (repeated pattern text)
        StringBuilder sb = new StringBuilder();
        while (sb.length() < 1024 * 1024) {
            sb.append("The quick brown fox jumps over the lazy dog. ");
        }
        this.payload = sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public Map<String, Object> runBenchmarks() {
        Map<String, Object> results = new LinkedHashMap<>();
        testAlgo("GZIP", this::gzipCompress, this::gzipDecompress, results);
        testAlgo("Snappy", Snappy::compress, Snappy::uncompress, results);
        testAlgo("LZ4", this::lz4Compress, this::lz4Decompress, results);
        testAlgo("Zstd", Zstd::compress, Zstd::decompress, results);
        testAlgo("Brotli", this::brotliCompress, this::brotliDecompress, results);
        return results;
    }

    private void testAlgo(String name, Compressor compressor, Decompressor decompressor, Map<String, Object> results) {
        try {
            long start = System.nanoTime();
            byte[] compressed = compressor.compress(payload);
            long mid = System.nanoTime();
            byte[] decompressed = decompressor.decompress(compressed);
            long end = System.nanoTime();
            double ratio = (double) compressed.length / payload.length;
            double compMs = (mid - start) / 1_000_000.0;
            double decompMs = (end - mid) / 1_000_000.0;

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("originalKB", payload.length / 1024);
            data.put("compressedKB", compressed.length / 1024);
            data.put("ratio", ratio);
            data.put("compressMs", compMs);
            data.put("decompressMs", decompMs);
            results.put(name, data);
        } catch (Exception e) {
            results.put(name, "Error: " + e.getMessage());
        }
    }

    // Implementations

    private byte[] gzipCompress(byte[] input) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(bos)) {
            gzip.write(input);
        }
        return bos.toByteArray();
    }

    private byte[] gzipDecompress(byte[] input) throws IOException {
        ByteArrayInputStream bis = new ByteArrayInputStream(input);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPInputStream gis = new GZIPInputStream(bis)) {
            gis.transferTo(bos);
        }
        return bos.toByteArray();
    }

    private byte[] lz4Compress(byte[] input) {
        var factory = LZ4Factory.fastestInstance();
        var compressor = factory.fastCompressor();
        int maxLen = compressor.maxCompressedLength(input.length);
        byte[] compressed = new byte[maxLen];
        int compressedLen = compressor.compress(input, 0, input.length, compressed, 0, maxLen);
        return Arrays.copyOf(compressed, compressedLen);
    }

    private byte[] lz4Decompress(byte[] input) {
        var factory = LZ4Factory.fastestInstance();
        var decompressor = factory.safeDecompressor();
        return decompressor.decompress(input, payload.length);
    }

    private byte[] brotliCompress(byte[] input) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (BrotliOutputStream brotli = new BrotliOutputStream(bos)) {
            brotli.write(input);
        }
        return bos.toByteArray();
    }

    private byte[] brotliDecompress(byte[] input) throws IOException {
        ByteArrayInputStream bis = new ByteArrayInputStream(input);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (BrotliInputStream brotli = new BrotliInputStream(bis)) {
            brotli.transferTo(bos);
        }
        return bos.toByteArray();
    }

    @FunctionalInterface
    interface Compressor {
        byte[] compress(byte[] input) throws Exception;
    }

    @FunctionalInterface
    interface Decompressor {
        byte[] decompress(byte[] input) throws Exception;
    }
}
