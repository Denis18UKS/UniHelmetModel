package com.dvsh_mods.uni_workwear_models.client.musicworld;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MusicWorldController {
    private static final int BLOCK_RADIUS = 5;
    private static final int MAX_BLOCKS_PER_BEAT = 12;
    private static final long BEAT_WINDOW_NANOS = 180_000_000L;
    private static final long BLOCK_COOLDOWN_TICKS = 14L;

    private static final Map<String, Integer> LAST_WORLD_BEAT = new ConcurrentHashMap<>();
    private static final Map<Integer, Integer> LAST_ENTITY_BEAT = new ConcurrentHashMap<>();
    private static final Map<Long, Long> BLOCK_COOLDOWNS = new ConcurrentHashMap<>();

    private static volatile boolean active;
    private static volatile Path importedTrack;
    private static volatile String status = "No track loaded";
    private static volatile long beatWindowDeadlineNanos;
    private static volatile int beatSerial;

    private static int alSourceId = -1;
    private static int alBufferId = -1;
    private static int[] beatSampleOffsets = new int[0];
    private static int nextBeatIndex;

    private MusicWorldController() {
    }

    public static String importFromPath(MinecraftClient client, String rawPath) {
        if (rawPath == null || rawPath.isBlank()) {
            status = "Path is empty";
            return status;
        }

        try {
            Path imported = importTrack(Path.of(rawPath.trim()).toAbsolutePath().normalize());
            importedTrack = imported;
            status = "Loaded: " + imported.getFileName();
            sendStatus(client, status);
            return start(client);
        } catch (IOException | InterruptedException e) {
            status = "Import failed: " + e.getMessage();
            return status;
        }
    }

    public static String start(MinecraftClient client) {
        if (importedTrack == null || !Files.exists(importedTrack)) {
            status = "Load a track first";
            return status;
        }

        stopPlaybackOnly();
        LAST_WORLD_BEAT.clear();
        LAST_ENTITY_BEAT.clear();
        BLOCK_COOLDOWNS.clear();
        beatSerial = 0;
        beatWindowDeadlineNanos = 0L;
        nextBeatIndex = 0;

        try {
            playImportedTrack();
            active = true;
            status = "Now playing: " + importedTrack.getFileName();
        } catch (IOException e) {
            active = false;
            status = "Playback failed: " + e.getMessage();
        }

        sendStatus(client, status);
        return status;
    }

    public static void stop() {
        active = false;
        beatWindowDeadlineNanos = 0L;
        beatSerial = 0;
        nextBeatIndex = 0;
        LAST_WORLD_BEAT.clear();
        LAST_ENTITY_BEAT.clear();
        BLOCK_COOLDOWNS.clear();
        stopPlaybackOnly();
        status = importedTrack == null ? "Stopped" : "Stopped: " + importedTrack.getFileName();
    }

    public static void tick(MinecraftClient client) {
        if (!active) {
            return;
        }

        if (alSourceId == -1) {
            stop();
            return;
        }

        int sourceState = AL10.alGetSourcei(alSourceId, AL10.AL_SOURCE_STATE);
        if (sourceState == AL10.AL_STOPPED) {
            stop();
            sendStatus(client, "Playback finished.");
            return;
        }

        advanceBeatWindow();
        spawnBeatParticles(client);
    }

    public static void tickServerWorld(ServerWorld world) {
        if (!active || !isBeatWindowActive()) {
            return;
        }

        String worldKey = world.getRegistryKey().getValue().toString();
        int lastBeat = LAST_WORLD_BEAT.getOrDefault(worldKey, -1);
        if (lastBeat == beatSerial) {
            return;
        }
        LAST_WORLD_BEAT.put(worldKey, beatSerial);

        for (PlayerEntity player : world.getPlayers()) {
            launchBlocksAround(world, player.getBlockPos(), world.getTime());
        }
    }

    public static boolean consumeMobBeat(LivingEntity entity) {
        if (!active || !isBeatWindowActive()) {
            return false;
        }

        int entityId = entity.getId();
        int lastBeat = LAST_ENTITY_BEAT.getOrDefault(entityId, -1);
        if (lastBeat == beatSerial) {
            return false;
        }

        LAST_ENTITY_BEAT.put(entityId, beatSerial);
        return true;
    }

    public static boolean isActive() {
        return active;
    }

    public static String getStatus() {
        return status;
    }

    private static void advanceBeatWindow() {
        if (beatSampleOffsets.length == 0 || alSourceId == -1) {
            return;
        }

        int sampleOffset = AL11.alGetSourcei(alSourceId, AL11.AL_SAMPLE_OFFSET);
        while (nextBeatIndex < beatSampleOffsets.length && sampleOffset >= beatSampleOffsets[nextBeatIndex]) {
            beatSerial++;
            beatWindowDeadlineNanos = System.nanoTime() + BEAT_WINDOW_NANOS;
            nextBeatIndex++;
        }
    }

    private static boolean isBeatWindowActive() {
        return active && System.nanoTime() <= beatWindowDeadlineNanos;
    }

    private static void launchBlocksAround(ServerWorld world, BlockPos center, long worldTime) {
        int launched = 0;
        int phase = beatSerial;

        for (int dx = -BLOCK_RADIUS; dx <= BLOCK_RADIUS && launched < MAX_BLOCKS_PER_BEAT; dx++) {
            for (int dz = -BLOCK_RADIUS; dz <= BLOCK_RADIUS && launched < MAX_BLOCKS_PER_BEAT; dz++) {
                if (((Math.abs(dx) + Math.abs(dz) + phase) & 1) != 0) {
                    continue;
                }

                BlockPos pos = center.add(dx, -1, dz);
                BlockState state = world.getBlockState(pos);
                if (!canLaunchBlock(world, pos, state, worldTime)) {
                    continue;
                }

                FallingBlockEntity block = FallingBlockEntity.spawnFromBlock(world, pos, state);
                if (block == null) {
                    continue;
                }

                block.dropItem = false;
                block.setHurtEntities(0.0F, 0);
                block.setVelocity(((dx % 3) - 1) * 0.03D, 0.42D + ((Math.abs(dx) + Math.abs(dz)) % 3) * 0.03D,
                        ((dz % 3) - 1) * 0.03D);
                block.velocityDirty = true;

                BLOCK_COOLDOWNS.put(blockKey(world, pos), worldTime + BLOCK_COOLDOWN_TICKS);
                world.spawnParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 2,
                        0.15, 0.0, 0.15, 0.01);
                launched++;
            }
        }
    }

    private static boolean canLaunchBlock(ServerWorld world, BlockPos pos, BlockState state, long worldTime) {
        if (state.isAir() || state.hasBlockEntity() || state.getHardness(world, pos) < 0.0F) {
            return false;
        }
        if (!state.isOpaqueFullCube(world, pos) || !world.getBlockState(pos.up()).isAir()) {
            return false;
        }

        Long cooldownUntil = BLOCK_COOLDOWNS.get(blockKey(world, pos));
        return cooldownUntil == null || worldTime >= cooldownUntil;
    }

    private static long blockKey(ServerWorld world, BlockPos pos) {
        long worldHash = world.getRegistryKey().getValue().hashCode();
        return (worldHash << 32) ^ pos.asLong();
    }

    private static void spawnBeatParticles(MinecraftClient client) {
        if (client.world == null || client.player == null || !isBeatWindowActive()) {
            return;
        }

        if ((client.player.age & 1) != 0) {
            return;
        }

        BlockPos center = client.player.getBlockPos();
        for (int i = 0; i < 6; i++) {
            int dx = client.world.random.nextBetween(-3, 3);
            int dz = client.world.random.nextBetween(-3, 3);
            client.world.addParticle(ParticleTypes.NOTE, center.getX() + dx + 0.5, center.getY() + 1.3,
                    center.getZ() + dz + 0.5, 0.0, 0.04, 0.0);
        }
    }

    private static Path importTrack(Path source) throws IOException, InterruptedException {
        Path importDir = Path.of("run", "musicworld").toAbsolutePath().normalize();
        Files.createDirectories(importDir);

        if (!Files.exists(source)) {
            throw new IOException("File not found: " + source);
        }
        if (Files.isDirectory(source)) {
            throw new IOException("Expected a file, got a folder: " + source);
        }
        if (source.getFileName() == null) {
            throw new IOException("Incomplete path: " + source);
        }

        String fileName = source.getFileName().toString();
        String lowerCase = fileName.toLowerCase(Locale.ROOT);

        if (lowerCase.endsWith(".ogg")) {
            Path target = importDir.resolve("musicworld_import.ogg");
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return target;
        }

        if (lowerCase.endsWith(".wav")) {
            Path target = importDir.resolve("musicworld_import.wav");
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return target;
        }

        Path target = importDir.resolve("musicworld_import.ogg");
        try {
            Process convert = new ProcessBuilder(List.of(
                    "ffmpeg",
                    "-y",
                    "-i",
                    source.toAbsolutePath().toString(),
                    "-vn",
                    "-c:a",
                    "libvorbis",
                    target.toAbsolutePath().toString())).start();

            int code = convert.waitFor();
            if (code != 0 || !Files.exists(target)) {
                throw new IOException("ffmpeg conversion failed");
            }
            return target;
        } catch (IOException e) {
            throw new IOException("Format " + fileName
                    + " requires ffmpeg. Use .ogg or .wav, or install ffmpeg and add it to PATH.");
        }
    }

    private static void stopPlaybackOnly() {
        if (alSourceId != -1) {
            AL10.alSourceStop(alSourceId);
            AL10.alDeleteSources(alSourceId);
            alSourceId = -1;
        }
        if (alBufferId != -1) {
            AL10.alDeleteBuffers(alBufferId);
            alBufferId = -1;
        }
    }

    private static void playImportedTrack() throws IOException {
        DecodedAudio decoded = decodeTrack(importedTrack);
        beatSampleOffsets = analyzeBeatOffsets(decoded.samples(), decoded.sampleRate(), decoded.channels());

        try {
            alBufferId = AL10.alGenBuffers();
            AL10.alBufferData(alBufferId, decoded.format(), decoded.samples(), decoded.sampleRate());

            alSourceId = AL10.alGenSources();
            AL10.alSourcei(alSourceId, AL10.AL_BUFFER, alBufferId);
            AL10.alSourcef(alSourceId, AL10.AL_GAIN, 1.0F);
            AL10.alSourcePlay(alSourceId);

            int error = AL10.alGetError();
            if (error != AL10.AL_NO_ERROR) {
                stopPlaybackOnly();
                throw new IOException("OpenAL error " + error);
            }
        } finally {
            MemoryUtil.memFree(decoded.owner());
        }
    }

    private static int[] analyzeBeatOffsets(ShortBuffer pcm, int sampleRate, int channels) {
        ShortBuffer buffer = pcm.duplicate();
        int frameCount = buffer.remaining() / channels;
        if (frameCount <= 0) {
            return new int[0];
        }

        int windowFrames = Math.max(1024, sampleRate / 22);
        int strideFrames = Math.max(512, sampleRate / 40);
        List<Float> energies = new ArrayList<>();
        List<Integer> positions = new ArrayList<>();

        for (int startFrame = 0; startFrame + windowFrames < frameCount; startFrame += strideFrames) {
            double sum = 0.0D;
            for (int frame = startFrame; frame < startFrame + windowFrames; frame++) {
                int base = frame * channels;
                int mixed = 0;
                for (int ch = 0; ch < channels; ch++) {
                    mixed += Math.abs(buffer.get(base + ch));
                }
                sum += mixed / (double) channels;
            }
            energies.add((float) (sum / windowFrames));
            positions.add(startFrame);
        }

        if (energies.isEmpty()) {
            return new int[0];
        }

        float average = 0.0F;
        for (float energy : energies) {
            average += energy;
        }
        average /= energies.size();

        List<Integer> beats = new ArrayList<>();
        int lastBeatFrame = Integer.MIN_VALUE / 2;
        int minGapFrames = sampleRate / 6;
        for (int i = 1; i < energies.size() - 1; i++) {
            float prev = energies.get(i - 1);
            float current = energies.get(i);
            float next = energies.get(i + 1);
            int frame = positions.get(i);

            if (current > average * 1.28F && current >= prev && current > next && frame - lastBeatFrame >= minGapFrames) {
                beats.add(frame);
                lastBeatFrame = frame;
            }
        }

        if (beats.isEmpty()) {
            for (int frame = 0; frame < frameCount; frame += sampleRate / 2) {
                beats.add(frame);
            }
        }

        int[] result = new int[beats.size()];
        for (int i = 0; i < beats.size(); i++) {
            result[i] = beats.get(i);
        }
        return result;
    }

    private static DecodedAudio decodeTrack(Path track) throws IOException {
        String lowerCase = track.getFileName().toString().toLowerCase(Locale.ROOT);
        if (lowerCase.endsWith(".ogg")) {
            return decodeOgg(track);
        }
        if (lowerCase.endsWith(".wav")) {
            return decodeWithJavaSound(track);
        }
        throw new IOException("Unsupported imported format: " + track.getFileName());
    }

    private static DecodedAudio decodeOgg(Path track) throws IOException {
        byte[] bytes = Files.readAllBytes(track);
        ByteBuffer encoded = MemoryUtil.memAlloc(bytes.length);
        encoded.put(bytes).flip();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer channels = stack.mallocInt(1);
            IntBuffer sampleRate = stack.mallocInt(1);
            ShortBuffer samples = STBVorbis.stb_vorbis_decode_memory(encoded, channels, sampleRate);
            if (samples == null) {
                throw new IOException("Cannot decode ogg track");
            }

            int channelCount = channels.get(0);
            int format = switch (channelCount) {
                case 1 -> AL10.AL_FORMAT_MONO16;
                case 2 -> AL10.AL_FORMAT_STEREO16;
                default -> throw new IOException("Unsupported channel count: " + channelCount);
            };

            ShortBuffer decodedCopy = samples.duplicate();
            ByteBuffer nativeBuffer = MemoryUtil.memAlloc(decodedCopy.remaining() * Short.BYTES).order(ByteOrder.nativeOrder());
            ShortBuffer ownedSamples = nativeBuffer.asShortBuffer();
            ownedSamples.put(decodedCopy);
            ownedSamples.flip();

            return new DecodedAudio(nativeBuffer, ownedSamples, sampleRate.get(0), format, channelCount);
        } finally {
            MemoryUtil.memFree(encoded);
        }
    }

    private static DecodedAudio decodeWithJavaSound(Path track) throws IOException {
        try (AudioInputStream sourceStream = AudioSystem.getAudioInputStream(track.toFile())) {
            AudioFormat sourceFormat = sourceStream.getFormat();
            AudioFormat pcmFormat = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    sourceFormat.getSampleRate(),
                    16,
                    sourceFormat.getChannels(),
                    sourceFormat.getChannels() * 2,
                    sourceFormat.getSampleRate(),
                    false);

            try (AudioInputStream pcmStream = AudioSystem.getAudioInputStream(pcmFormat, sourceStream)) {
                byte[] pcmBytes = pcmStream.readAllBytes();
                ByteBuffer nativeBuffer = MemoryUtil.memAlloc(pcmBytes.length);
                nativeBuffer.order(ByteOrder.LITTLE_ENDIAN).put(pcmBytes).flip();
                ShortBuffer samples = nativeBuffer.asShortBuffer();

                int channels = pcmFormat.getChannels();
                int format = switch (channels) {
                    case 1 -> AL10.AL_FORMAT_MONO16;
                    case 2 -> AL10.AL_FORMAT_STEREO16;
                    default -> throw new IOException("Unsupported channel count: " + channels);
                };

                return new DecodedAudio(nativeBuffer, samples, (int) pcmFormat.getSampleRate(), format, channels);
            }
        } catch (UnsupportedAudioFileException e) {
            throw new IOException("Unsupported audio file: " + track.getFileName(), e);
        }
    }

    private static void sendStatus(MinecraftClient client, String message) {
        if (client.player != null) {
            client.player.sendMessage(Text.literal("[MusicWorld] " + message), true);
        }
    }

    private record DecodedAudio(Buffer owner, ShortBuffer samples, int sampleRate, int format, int channels) {
    }
}
