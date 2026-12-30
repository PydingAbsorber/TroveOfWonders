package com.pyding.trove.shim;

import com.pyding.trove.mc.GlStateManager;
import com.pyding.trove.mc.PoseStack;
import com.pyding.trove.old.Gl;
import com.pyding.trove.shim.math.Matrix4f;
import com.pyding.trove.shim.math.Vector3f;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

public final class RenderSystem {
    private static final FloatBuffer BUFFER = BufferUtils.createFloatBuffer(16);
    private static final PoseStack MODEL_VIEW = new PoseStack();
    private static final int SMOOTH = 7425, FLAT = 7424;
    private static final Vector3f[] LIGHTS = {new Vector3f(), new Vector3f()};
    static final float[] COLOR = {1, 1, 1, 1};

    public static void levelLights() {
        lights(new Vector3f(0.2F, 1, -0.7F), new Vector3f(-0.2F, 1, 0.7F));
    }

    public static void guiLights() {
        Matrix4f turn = new Matrix4f().rotateY(-30 * Maths.DEG_TO_RAD).rotateX(165 * Maths.DEG_TO_RAD);
        lights(turn.transformDirection(0.2F, 1, -0.7F, new Vector3f()), turn.transformDirection(-0.2F, 1, 0.7F, new Vector3f()));
    }

    private static void lights(Vector3f first, Vector3f second) {
        LIGHTS[0].set(first).normalize();
        LIGHTS[1].set(second).normalize();
    }

    public static void setShaderLights(Vector3f first, Vector3f second) {
        lights(first, second);
    }

    public static float shade(float nx, float ny, float nz) {
        float light = 0.4F;
        for (Vector3f l : LIGHTS) light += 0.6F * Math.max(0, l.x * nx + l.y * ny + l.z * nz);
        return Math.min(1, light);
    }

    public static void glLighting() {
        Gl.lighting(true);
        for (int i = 0; i < 2; i++) {
            int light = GL11.GL_LIGHT0 + i;
            GL11.glLight(light, GL11.GL_POSITION, floats(LIGHTS[i].x, LIGHTS[i].y, LIGHTS[i].z, 0));
            GL11.glLight(light, GL11.GL_DIFFUSE, floats(0.6F, 0.6F, 0.6F, 1));
            GL11.glLight(light, GL11.GL_AMBIENT, floats(0, 0, 0, 1));
            GL11.glLight(light, GL11.GL_SPECULAR, floats(0, 0, 0, 1));
        }
        GL11.glShadeModel(FLAT);
        GL11.glLightModel(GL11.GL_LIGHT_MODEL_AMBIENT, floats(0.4F, 0.4F, 0.4F, 1));
    }

    private static FloatBuffer floats(float a, float b, float c, float d) {
        BUFFER.clear();
        BUFFER.put(a).put(b).put(c).put(d).flip();
        return BUFFER;
    }

    public static void enableBlend() {
        Gl.blend(true);
    }

    public static void defaultBlendFunc() {
        Gl.blendFunc(770, 771);
    }

    public static void blendFunc(GlStateManager.SourceFactor from, GlStateManager.DestFactor to) {
        Gl.blendFunc(from.id, to.id);
    }

    public static void enableDepthTest() {
        Gl.depth(true);
    }

    public static void disableDepthTest() {
        Gl.depth(false);
    }

    public static void depthMask(boolean write) {
        Gl.depthMask(write);
    }

    public static void enableCull() {
        Gl.cull(true);
    }

    public static void disableCull() {
        Gl.cull(false);
    }

    public static void enableScissor(int x, int y, int width, int height) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x, y, Math.max(0, width), Math.max(0, height));
    }

    public static void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    public static void clear(int mask, boolean checkError) {
        GL11.glClear(mask);
    }

    public static void setShaderColor(float r, float g, float b, float a) {
        COLOR[0] = r;
        COLOR[1] = g;
        COLOR[2] = b;
        COLOR[3] = a;
    }

    public static void setShaderTexture(int unit, ResourceLocation texture) {
        Gl.bind(texture);
    }

    public static void beginDraw(boolean textured) {
        Gl.alpha(false, 0.1F);
        Gl.lighting(false);
        GL11.glShadeModel(SMOOTH);
        Gl.texture(textured);
    }

    public static void endDraw() {
        GL11.glShadeModel(FLAT);
        Gl.texture(true);
        Gl.alpha(true, 0.1F);
        Gl.resetColor();
    }

    public static void beginScreen() {
        setShaderColor(1, 1, 1, 1);
        guiLights();
        Gl.lighting(false);
        Gl.depth(true);
        Gl.depthMask(true);
        Gl.resetColor();
    }

    public static void endScreen() {
        Gl.lighting(false);
        Gl.alpha(true, 0.1F);
        Gl.blend(false);
        Gl.depth(true);
        Gl.resetColor();
    }

    private static Matrix4f read(int matrix) {
        BUFFER.clear();
        GL11.glGetFloat(matrix, BUFFER);
        Matrix4f result = new Matrix4f();
        BUFFER.get(result.m);
        BUFFER.clear();
        return result;
    }

    static void multiply(Matrix4f matrix) {
        BUFFER.clear();
        BUFFER.put(matrix.m).flip();
        GL11.glMultMatrix(BUFFER);
    }

    public static Matrix4f getProjectionMatrix() {
        return read(GL11.GL_PROJECTION_MATRIX);
    }

    public static void setProjectionMatrix(Matrix4f matrix) {
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glLoadIdentity();
        multiply(matrix);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
    }

    public static PoseStack getModelViewStack() {
        MODEL_VIEW.last().pose().set(read(GL11.GL_MODELVIEW_MATRIX));
        return MODEL_VIEW;
    }

    public static void applyModelViewMatrix() {
        GL11.glLoadIdentity();
        multiply(MODEL_VIEW.last().pose());
    }

    private RenderSystem() {}
}
