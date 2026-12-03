package org.trade.im;

import java.io.IOException;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

/** Convert browser recordings into an audio format accepted by chat/completions. */
final class AudioEncoding {
    private AudioEncoding() {}

    static byte[] mp3(ConversationService.Download recording) throws Exception {
        var dir = Files.createTempDirectory("im-voice-");
        var input = dir.resolve("input");
        var output = dir.resolve("voice.mp3");
        Process encoder = null;
        try {
            Files.write(input, recording.data());
            encoder =
                    new ProcessBuilder(
                                    "ffmpeg",
                                    "-nostdin",
                                    "-v",
                                    "error",
                                    "-protocol_whitelist",
                                    "file",
                                    "-format_whitelist",
                                    "matroska,webm,mov,ogg",
                                    "-i",
                                    input.toString(),
                                    "-map",
                                    "0:a:0",
                                    "-vn",
                                    "-map_metadata",
                                    "-1",
                                    "-ac",
                                    "1",
                                    "-ar",
                                    "16000",
                                    "-codec:a",
                                    "libmp3lame",
                                    "-b:a",
                                    "24k",
                                    "-fs",
                                    "10485761",
                                    output.toString())
                            .redirectError(ProcessBuilder.Redirect.DISCARD)
                            .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                            .start();
            if (!encoder.waitFor(20, TimeUnit.SECONDS)
                    || encoder.exitValue() != 0
                    || Files.size(output) == 0
                    || Files.size(output) >= 10 * 1024 * 1024)
                throw new IOException("Voice format conversion failed");
            return Files.readAllBytes(output);
        } finally {
            if (encoder != null && encoder.isAlive()) encoder.destroyForcibly();
            Files.deleteIfExists(output);
            Files.deleteIfExists(input);
            Files.deleteIfExists(dir);
        }
    }
}
