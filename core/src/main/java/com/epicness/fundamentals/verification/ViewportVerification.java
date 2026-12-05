package com.epicness.fundamentals.verification;

import static com.epicness.fundamentals.constants.SharedConstants.DEFAULT_VIEWPORT_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.BufferUtils;
import com.epicness.fundamentals.SharedScreen;
import com.epicness.fundamentals.ViewportSize;
import com.epicness.fundamentals.assets.SharedAssets;
import com.epicness.fundamentals.rendering.Renderer3D;
import com.epicness.fundamentals.stuff.SharedStuff;

import java.nio.IntBuffer;

public final class ViewportVerification {

    private ViewportVerification() {
    }

    /**
     * Call on the render thread at the start of create(), before configuring the game's graphics.
     */
    public static void verify() {
        verifyDimensions();
        IntBuffer state = BufferUtils.newIntBuffer(4);
        int unpackAlignment = readInt(GL20.GL_UNPACK_ALIGNMENT, state);
        Gdx.gl.glGetIntegerv(GL20.GL_VIEWPORT, state);
        state.clear();
        SharedAssets assets = new SharedAssets();
        try {
            assets.queueAssetLoading();
            assets.finishLoading();
            assets.initAssets();
            verifyRendering(assets);
        } finally {
            assets.dispose();
            Gdx.gl.glViewport(state.get(0), state.get(1), state.get(2), state.get(3));
            Gdx.gl.glPixelStorei(GL20.GL_UNPACK_ALIGNMENT, unpackAlignment);
        }
        Gdx.app.log("Verification", "Viewport verification passed");
    }

    private static int readInt(int parameter, IntBuffer buffer) {
        Gdx.gl.glGetIntegerv(parameter, buffer);
        buffer.clear();
        return buffer.get(0);
    }

    private static void verifyDimensions() {
        float[] invalidSizes = {0f, -1f, Float.NaN, Float.POSITIVE_INFINITY};
        for (int i = 0; i < invalidSizes.length; i++) {
            float invalid = invalidSizes[i];
            reject(invalid, 1f);
            reject(1f, invalid);
        }

        SharedScreen defaults = new SharedScreen(DEFAULT_VIEWPORT_SIZE);
        check(800f, defaults.getViewportSize().width);
        check(800f, defaults.getViewportSize().height);
        SharedScreen portrait = new SharedScreen(new ViewportSize(360f, 640f));
        check(180f, portrait.getStaticCamera().position.x);
        check(320f, portrait.getStaticCamera().position.y);
    }

    private static void verifyRendering(SharedAssets assets) {
        // SharedResources would install input and controller listeners on the running app.
        SharedScreen screen = new SharedScreen(new ViewportSize(1280f, 720f));
        SharedStuff stuff = new SharedStuff();
        stuff.setScreen(screen);
        stuff.setAssets(assets);
        stuff.initializeStuff();
        check(1280f, stuff.getFader().getWidth());
        check(720f, stuff.getFader().getHeight());

        class VerificationRenderer extends Renderer3D<SharedStuff> {
            @Override
            public void render() {
            }

            void release() {
                modelBatch.dispose();
                shapeDrawer.getRegion().getTexture().dispose();
                shapeRenderer.dispose();
                spriteBatch.dispose();
            }
        }
        VerificationRenderer renderer = new VerificationRenderer();
        try {
            verifyCameras(screen, renderer);
        } finally {
            renderer.release();
        }
    }

    private static void verifyCameras(SharedScreen screen, Renderer3D<SharedStuff> renderer) {
        check(640f, screen.getStaticCamera().position.x);
        check(360f, screen.getDynamicCamera().position.y);
        renderer.setScreen(screen);
        check(1280f, renderer.getViewport().getMinWorldWidth());
        check(720f, renderer.getViewport().getMinWorldHeight());
        check(0f, renderer.getViewport().getScreenWidth());
        check(0f, renderer.getViewport().getScreenHeight());
        renderer.useStaticCamera();
        renderer.resize(640, 360);
        check(1280f, renderer.getViewport().getWorldWidth());
        check(720f, screen.getStaticCamera().viewportHeight);
        renderer.resize(640, 640);
        check(1280f, screen.getStaticCamera().viewportHeight);
        check(720f, screen.getDynamicCamera().viewportHeight);
        renderer.useDynamicCamera();
        check(1280f, screen.getDynamicCamera().viewportHeight);
        renderer.useCamera(renderer.getPerspectiveCamera());
        check(1280f, renderer.getPerspectiveCamera().viewportHeight);
        check(720f, screen.getViewportSize().height);
        renderer.resize(1200, 540);
        check(1600f, renderer.getViewport().getWorldWidth());
        check(720f, renderer.getViewport().getWorldHeight());
        check(1280f, screen.getViewportSize().width);
    }

    private static void reject(float width, float height) {
        try {
            new ViewportSize(width, height);
            throw new AssertionError("Accepted invalid viewport size");
        } catch (IllegalArgumentException expected) {
            // Expected for either invalid dimension.
        }
    }

    private static void check(float expected, float actual) {
        if (!(Math.abs(expected - actual) < 0.001f)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }
}