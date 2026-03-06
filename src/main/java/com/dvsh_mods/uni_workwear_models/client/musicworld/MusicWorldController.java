package com.dvsh_mods.uni_workwear_models.client.musicworld;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import org.lwjgl.openal.AL10;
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

public final class MusicWorldController {
    private static final int SEARCH_RADIUS = 7;
    private static final int MAX_DANCING_BLOCKS = 24;

    private static final List<BlockPos> DANCING_BLOCKS = new ArrayList<>();

    private static boolean active;
    private static Path importedTrack;
    private static String status = "No track loaded";
    private static int particleTick;
    private static int refreshTick;
    private static float animationTime;
    private static int alSourceId = -1;
    private static int alBufferId = -1;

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
            if (client.player != null) {
                client.player.sendMessage(Text.literal("[MusicWorld] " + status), true);
            }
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
        particleTick = 0;
        refreshTick = 0;
        animationTime = 0.0f;
        DANCING_BLOCKS.clear();

        try {
            playImportedTrack();
            active = true;
            status = "Now playing: " + importedTrack.getFileName();
        } catch (IOException e) {
            active = false;
            status = "Playback failed: " + e.getMessage();
        }

        if (client.player != null) {
            client.player.sendMessage(Text.literal("[MusicWorld] " + status), true);
        }
        return status;
    }

    public static void stop() {
        active = false;
        particleTick = 0;
        refreshTick = 0;
        animationTime = 0.0f;
        DANCING_BLOCKS.clear();
        stopPlaybackOnly();
        status = importedTrack == null ? "Stopped" : "Stopped: " + importedTrack.getFileName();
    }

    public static void tick(MinecraftClient client) {
        if (!active) {
            return;
        }

        if (alSourceId != -1 && AL10.alGetSourcei(alSourceId, AL10.AL_SOURCE_STATE) == AL10.AL_STOPPED) {
            stop();
            if (client.player != null) {
                client.player.sendMessage(Text.literal("[MusicWorld] Playback finished."), true);
            }
            return;
        }

        if (client.world == null || client.player == null) {
            return;
        }

        animationTime += 0.17f;
        refreshTick++;
        if (refreshTick >= 12) {
            refreshTick = 0;
            rebuildDancingBlocks(client);
        }

        particleTick++;
        if (particleTick % 4 != 0) {
            return;
        }

        for (BlockPos pos : DANCING_BLOCKS) {
            BlockState state = client.world.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }

            double x = pos.getX() + 0.5;
            double y = pos.getY() + 1.05;
            double z = pos.getZ() + 0.5;
            double vx = (client.world.random.nextDouble() - 0.5) * 0.05;
            double vz = (client.world.random.nextDouble() - 0.5) * 0.05;
            double vy = 0.10 + client.world.random.nextDouble() * 0.07;

            client.world.addParticle(ParticleTypes.NOTE, x, y, z, 0.0, 0.06, 0.0);
            client.world.addParticle(new BlockStateParticleEffect(ParticleTypes.BLOCK, state), x, y, z, vx, vy, vz);
        }
    }

    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!active || client.world == null || client.player == null || context.matrixStack() == null
                || context.consumers() == null) {
            return;
        }

        MatrixStack matrices = context.matrixStack();
        Vec3d cameraPos = context.camera().getPos();

        matrices.push();
        matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        for (BlockPos pos : DANCING_BLOCKS) {
            BlockState state = client.world.getBlockState(pos);
            if (state.isAir() || state.getRenderType() == net.minecraft.block.BlockRenderType.INVISIBLE) {
                continue;
            }

            float phase = animationTime + (pos.getX() * 0.31f) + (pos.getZ() * 0.23f);
            float bounce = 0.18f + (float) Math.sin(phase) * 0.22f;
            float spin = (float) Math.sin(phase * 0.55f) * 7.5f;
            int light = WorldRenderer.getLightmapCoordinates(client.world, pos.up());

            matrices.push();
            matrices.translate(pos.getX() + 0.5, pos.getY() + bounce, pos.getZ() + 0.5);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin));
            matrices.translate(-0.5, 0.0, -0.5);
            client.getBlockRenderManager().renderBlockAsEntity(state, matrices, context.consumers(), light,
                    OverlayTexture.DEFAULT_UV);
            matrices.pop();
        }

        matrices.pop();
    }

    public static boolean isActive() {
        return active;
    }

    public static String getStatus() {
        return status;
    }

    public static String getTrackName() {
        return importedTrack == null ? "No track loaded" : importedTrack.getFileName().toString();
    }

    private static void rebuildDancingBlocks(MinecraftClient client) {
        DANCING_BLOCKS.clear();

        BlockPos base = client.player.getBlockPos();
        for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx++) {
            for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz++) {
                BlockPos pos = base.add(dx, -1, dz);
                BlockState state = client.world.getBlockState(pos);
                if (state.isAir() || state.hasBlockEntity() || state.getHardness(client.world, pos) < 0) {
                    continue;
                }
                if (!state.isOpaqueFullCube(client.world, pos)) {
                    continue;
                }
                DANCING_BLOCKS.add(pos.toImmutable());
                if (DANCING_BLOCKS.size() >= MAX_DANCING_BLOCKS) {
                    return;
                }
            }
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
        Path target;

        if (lowerCase.endsWith(".ogg")) {
            target = importDir.resolve("musicworld_import.ogg");
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return target;
        }

        if (lowerCase.endsWith(".wav")) {
            target = importDir.resolve("musicworld_import.wav");
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return target;
        }

        target = importDir.resolve("musicworld_import.ogg");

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
        try {
            alBufferId = AL10.alGenBuffers();
            AL10.alBufferData(alBufferId, decoded.format(), decoded.samples(), decoded.sampleRate());

            alSourceId = AL10.alGenSources();
            AL10.alSourcei(alSourceId, AL10.AL_BUFFER, alBufferId);
            AL10.alSourcef(alSourceId, AL10.AL_GAIN, 1.0f);
            AL10.alSourcef(alSourceId, AL10.AL_PITCH, 1.0f);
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

            return new DecodedAudio(encoded, samples, sampleRate.get(0), format);
        } catch (Throwable t) {
            MemoryUtil.memFree(encoded);
            throw t;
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
                nativeBuffer.put(pcmBytes).flip();
                ShortBuffer samples = nativeBuffer.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer();

                int channels = pcmFormat.getChannels();
                int format = switch (channels) {
                    case 1 -> AL10.AL_FORMAT_MONO16;
                    case 2 -> AL10.AL_FORMAT_STEREO16;
                    default -> throw new IOException("Unsupported channel count: " + channels);
                };

                return new DecodedAudio(nativeBuffer, samples, (int) pcmFormat.getSampleRate(), format);
            }
        } catch (UnsupportedAudioFileException e) {
            throw new IOException("Unsupported audio file: " + track.getFileName(), e);
        }
    }

    private record DecodedAudio(Buffer owner, ShortBuffer samples, int sampleRate, int format) {
    }
}
