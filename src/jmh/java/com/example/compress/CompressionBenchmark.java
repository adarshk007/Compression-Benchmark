package com.example.compress;

import org.openjdk.jmh.annotations.*;
import java.util.concurrent.TimeUnit;
import org.xerial.snappy.Snappy;
import org.lz4.LZ4Factory;
import com.github.luben.zstd.Zstd;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;
import org.brotli.dec.BrotliInputStream;
import org.brotli.enc.BrotliOutputStream;

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
public class CompressionBenchmark {

    private byte[] payload;

    @Setup
    public void setup() {
        StringBuilder sb = new StringBuilder();
        while (sb.length() < 1024 * 1024) {
            sb.append("The quick brown fox jumps over the lazy dog. ");
        }
        payload = sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Benchmark
    public byte[] gzip() throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(bos)) {
            gzip.write(payload);
        }
        return bos.toByteArray();
    }

    @Benchmark
    public byte[] snappy() throws Exception {
        return Snappy.compress(payload);
    }

    @Benchmark
    public byte[] lz4() {
        var factory = LZ4Factory.fastestInstance();
        var compressor = factory.fastCompressor();
        int maxLen = compressor.maxCompressedLength(payload.length);
        byte[] compressed = new byte[maxLen];
        int compressedLen = compressor.compress(payload, 0, payload.length, compressed, 0, maxLen);
        return Arrays.copyOf(compressed, compressedLen);
    }

    @Benchmark
    public byte[] zstd() {
        return Zstd.compress(payload);
    }

    @Benchmark
    public byte[] brotli() throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (BrotliOutputStream brotli = new BrotliOutputStream(bos)) {
            brotli.write(payload);
        }
        return bos.toByteArray();
    }
}
