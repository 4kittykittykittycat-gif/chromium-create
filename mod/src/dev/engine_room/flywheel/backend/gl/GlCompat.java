package dev.engine_room.flywheel.backend.gl;

import dev.engine_room.flywheel.backend.glsl.GlslVersion;
import org.lwjgl.opengl.GLCapabilities;

/** What the graphics card can do, for the backends that are not in this build (see Backends): nothing. */
public final class GlCompat {
	public static final GLCapabilities CAPABILITIES = null;
	public static final String GL_VENDOR_STRING = "WebGL";
	public static final String GL_RENDERER_STRING = "WebGL";
	public static final String GL_VERSION_STRING = "WebGL 2";
	public static final String GL_SHADING_LANGUAGE_VERSION_STRING = "3.00 es";
	public static final Driver DRIVER = Driver.UNKNOWN;
	public static final int SUBGROUP_SIZE = 32;
	public static final boolean ALLOW_DSA = false;
	public static final GlslVersion MAX_GLSL_VERSION = GlslVersion.V150;
	public static final boolean SUPPORTS_DSA = false;
	public static final boolean SUPPORTS_INSTANCING = false;
	public static final boolean SUPPORTS_INDIRECT = false;

	public static void init() {
	}

	public static int getComputeGroupCount(int invocations) {
		return (invocations + SUBGROUP_SIZE - 1) / SUBGROUP_SIZE;
	}

	public static void safeShaderSource(int shader, CharSequence source) {
		throw new UnsupportedOperationException();
	}
}
