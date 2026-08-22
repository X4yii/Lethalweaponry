package com.x4yi.lethalweaponry.client.shader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class ShaderHelper {
    public static int paperNoiseProgram = 0;
    private static boolean initialized = false;

    public static void init() {
        if (initialized) return;
        if (!OpenGlHelper.shadersSupported) return;

        try {
            int vertId = createShader(new ResourceLocation("lethalweaponry", "shaders/paper_noise.vert"), OpenGlHelper.GL_VERTEX_SHADER);
            int fragId = createShader(new ResourceLocation("lethalweaponry", "shaders/paper_noise.frag"), OpenGlHelper.GL_FRAGMENT_SHADER);

            paperNoiseProgram = OpenGlHelper.glCreateProgram();
            OpenGlHelper.glAttachShader(paperNoiseProgram, vertId);
            OpenGlHelper.glAttachShader(paperNoiseProgram, fragId);
            OpenGlHelper.glLinkProgram(paperNoiseProgram);

            if (OpenGlHelper.glGetProgrami(paperNoiseProgram, OpenGlHelper.GL_LINK_STATUS) == 0) {
                System.err.println("Error linking shader: " + OpenGlHelper.glGetProgramInfoLog(paperNoiseProgram, 1024));
                paperNoiseProgram = 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            paperNoiseProgram = 0;
        }

        initialized = true;
    }

    private static int createShader(ResourceLocation location, int shaderType) throws Exception {
        int shader = OpenGlHelper.glCreateShader(shaderType);
        if (shader == 0) return 0;
        InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(location).getInputStream();
        String source = IOUtils.toString(in, StandardCharsets.UTF_8);
        in.close();
        byte[] bytes = source.getBytes(StandardCharsets.UTF_8);
        java.nio.ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(bytes.length);
        buffer.put(bytes);
        buffer.flip();
        OpenGlHelper.glShaderSource(shader, buffer);
        OpenGlHelper.glCompileShader(shader);

        if (OpenGlHelper.glGetShaderi(shader, OpenGlHelper.GL_COMPILE_STATUS) == 0) {
            throw new Exception("Error compiling shader: " + location + " - " + OpenGlHelper.glGetShaderInfoLog(shader, 1024));
        }
        return shader;
    }

    public static void useShader(int program) {
        if (!OpenGlHelper.shadersSupported || program == 0) return;
        OpenGlHelper.glUseProgram(program);
    }

    public static void releaseShader() {
        if (!OpenGlHelper.shadersSupported) return;
        OpenGlHelper.glUseProgram(0);
    }
}
