/**
 * Live2D C Wrapper
 *
 * Pure C API for the Live2D Cubism Framework.
 * Kotlin/Native calls these functions via cinterop.
 *
 * Based on monika's live2d_jni.cpp but without JNI dependency.
 */

#ifndef LIVE2D_WRAPPER_H
#define LIVE2D_WRAPPER_H

#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

/**
 * Texture info returned by live2d_load_png_texture.
 */
typedef struct {
    uint32_t textureId;   /* OpenGL texture ID */
    int      width;       /* Image width in pixels */
    int      height;      /* Image height in pixels */
} Live2DTextureInfo;

/* ================================================================
 *  Framework lifecycle
 * ================================================================ */

/**
 * Initialize Cubism Framework. Must be called first, on a thread with
 * an active OpenGL context.
 *
 * @param width   render target width
 * @param height  render target height
 */
void live2d_init(int width, int height);

/**
 * Dispose Cubism Framework. Call before exit.
 */
void live2d_dispose(void);

/* ================================================================
 *  Model operations
 * ================================================================ */

/**
 * Load a Live2D model.
 *
 * @param dir       directory containing the model files (with trailing '/')
 * @param jsonName  the model3.json filename (e.g. "Haru.model3.json")
 * @return opaque model pointer (int64), or 0 on failure
 */
int64_t live2d_load_model(const char* dir, const char* jsonName);

/**
 * Release a loaded model.
 *
 * @param modelPtr  opaque model pointer from live2d_load_model
 */
void live2d_dispose_model(int64_t modelPtr);

/**
 * Update model parameters (motions, physics, etc.).
 *
 * @param modelPtr   opaque model pointer
 * @param deltaTime  seconds since last frame
 */
void live2d_update_model(int64_t modelPtr, float deltaTime);

/**
 * Draw the model with given MVP matrix.
 *
 * @param modelPtr   opaque model pointer
 * @param mvpMatrix  4x4 column-major float array (16 elements)
 */
void live2d_draw_model(int64_t modelPtr, const float* mvpMatrix);

/**
 * Hit test against a named area.
 *
 * @param modelPtr     opaque model pointer
 * @param hitAreaName  name of hit area (e.g. "Head", "Body")
 * @param x            screen X coordinate
 * @param y            screen Y coordinate
 * @return 1 if hit, 0 otherwise
 */
int live2d_hit_test(int64_t modelPtr, const char* hitAreaName, float x, float y);

/**
 * Start a motion by group name and index.
 *
 * @param modelPtr  opaque model pointer
 * @param group     motion group name (e.g. "Idle", "TapBody")
 * @param no        motion index within group
 * @param priority  motion priority (0-3)
 */
void live2d_start_motion(int64_t modelPtr, const char* group, int no, int priority);

/**
 * Start a random motion from a group.
 *
 * @param modelPtr  opaque model pointer
 * @param group     motion group name
 * @param priority  motion priority (0-3)
 */
void live2d_start_random_motion(int64_t modelPtr, const char* group, int priority);

/**
 * Set an expression by ID.
 *
 * @param modelPtr     opaque model pointer
 * @param expressionId expression identifier
 */
void live2d_set_expression(int64_t modelPtr, const char* expressionId);

/**
 * Set a random expression.
 *
 * @param modelPtr  opaque model pointer
 */
void live2d_set_random_expression(int64_t modelPtr);

/**
 * Notify model of drag interaction.
 *
 * @param modelPtr  opaque model pointer
 * @param x         view X coordinate
 * @param y         view Y coordinate
 */
void live2d_on_drag(int64_t modelPtr, float x, float y);

/**
 * Handle render target size change.
 *
 * @param modelPtr  opaque model pointer
 * @param width     new width
 * @param height    new height
 */
void live2d_set_render_target_size(int64_t modelPtr, int width, int height);

/* ================================================================
 *  Offscreen management
 * ================================================================ */

/**
 * Begin offscreen frame processing.
 * Called once per frame before drawing models.
 */
void live2d_begin_frame(void);

/**
 * End offscreen frame processing.
 * Called once per frame after drawing models.
 */
void live2d_end_frame(void);

/**
 * Release stale render textures.
 */
void live2d_release_stale_render_textures(void);

/* ================================================================
 *  Model queries
 * ================================================================ */

/**
 * Get model canvas width.
 */
float live2d_get_canvas_width(int64_t modelPtr);

/**
 * Get model canvas height.
 */
float live2d_get_canvas_height(int64_t modelPtr);

/**
 * Get model opacity.
 */
float live2d_get_opacity(int64_t modelPtr);

/**
 * Get texture count from model setting.
 */
int live2d_get_texture_count(int64_t modelPtr);

/**
 * Get texture file name by index.
 * Returns a pointer to an internal buffer; caller must NOT free it.
 * The pointer is valid until the next call to this function or until
 * the model is disposed.
 *
 * @param modelPtr  opaque model pointer
 * @param index     texture index
 * @return texture file name string, or NULL on error
 */
const char* live2d_get_texture_filename(int64_t modelPtr, int index);

/**
 * Bind an OpenGL texture to the renderer at the given index.
 *
 * @param modelPtr   opaque model pointer
 * @param textureNo  texture slot number in the model
 * @param glTextureId OpenGL texture ID
 */
void live2d_bind_texture(int64_t modelPtr, int textureNo, uint32_t glTextureId);

/* ================================================================
 *  Texture loading (PNG via stb_image + OpenGL)
 * ================================================================ */

/**
 * Load a PNG file and create an OpenGL texture.
 *
 * @param filePath  path to the PNG file
 * @return texture info (textureId=0 on failure)
 */
Live2DTextureInfo live2d_load_png_texture(const char* filePath);

/**
 * Delete an OpenGL texture.
 *
 * @param textureId  OpenGL texture ID to delete
 */
void live2d_delete_texture(uint32_t textureId);

/* ================================================================
 *  File I/O helpers
 * ================================================================ */

/**
 * Load a file into a byte buffer.
 * Caller must call live2d_release_bytes() to free the buffer.
 *
 * @param path     file path
 * @param outSize  [out] file size in bytes
 * @return pointer to buffer, or NULL on failure
 */
unsigned char* live2d_load_file_as_bytes(const char* path, int* outSize);

/**
 * Release a buffer allocated by live2d_load_file_as_bytes.
 */
void live2d_release_bytes(unsigned char* data);

/* ================================================================
 *  Logging
 * ================================================================ */

/**
 * Set model width on the internal model matrix.
 * Equivalent to CubismModelMatrix::SetWidth().
 */
void live2d_set_model_width(int64_t modelPtr, float width);

/**
 * Set whether debug logging is enabled.
 */
void live2d_set_debug_log(int enabled);

/**
 * Log a message (for testing the C wrapper from Kotlin).
 */
void live2d_log(const char* message);

/* ================================================================
 *  OpenGL helper functions
 *  (moved here because macOS OpenGL headers are problematic
 *   with Kotlin/Native cinterop)
 * ================================================================ */

/**
 * Set up OpenGL state for Live2D rendering.
 * Call after making GL context current.
 */
void live2d_gl_setup(void);

/**
 * Clear the screen.
 */
void live2d_gl_clear(float r, float g, float b, float a);

/* ================================================================
 *  GLFW window management wrappers
 *  (to avoid GLFWwindow opaque type issues with cinterop)
 * ================================================================ */

void* live2d_glfw_create_window(int width, int height, const char* title);
void  live2d_glfw_destroy_window(void* window);
void  live2d_glfw_make_context_current(void* window);
int   live2d_glfw_window_should_close(void* window);
void  live2d_glfw_swap_buffers(void* window);
void  live2d_glfw_poll_events(void);
int   live2d_glfw_init(void);
void  live2d_glfw_terminate(void);
void  live2d_glfw_swap_interval(int interval);
void  live2d_glfw_get_window_size(void* window, int* w, int* h);
void  live2d_glfw_get_framebuffer_size(void* window, int* w, int* h);
void  live2d_glfw_set_mouse_button_callback(void* window, void (*callback)(void*, int, int, int));
void  live2d_glfw_set_cursor_pos_callback(void* window, void (*callback)(void*, double, double));

/* ================================================================
 *  Sprite rendering (UI: background, gear icon, power button)
 * ================================================================ */

/**
 * Compile and link the sprite shader from .vert/.frag files.
 * Returns the OpenGL program ID (0 on failure).
 * Caches result; safe to call multiple times.
 */
uint32_t live2d_sprite_shader_init(const char* vertPath, const char* fragPath);

/**
 * Render a textured sprite quad.
 *
 * @param textureId  OpenGL texture ID
 * @param x          center X in pixels
 * @param y          center Y in pixels
 * @param w          width in pixels
 * @param h          height in pixels
 * @param screenW   window width in pixels
 * @param screenH   window height in pixels
 * @param r,g,b,a   color multiplier (0.0-1.0)
 */
void live2d_sprite_render(uint32_t textureId,
                          float x, float y, float w, float h,
                          float screenW, float screenH,
                          float r, float g, float b, float a);

/**
 * Hit test against a sprite rect.
 *
 * @param pointX  click X in pixels (screen coords, Y-down)
 * @param pointY  click Y in pixels (screen coords, Y-down)
 * @param x       sprite center X in pixels
 * @param y       sprite center Y in pixels
 * @param w       sprite width in pixels
 * @param h       sprite height in pixels
 * @param screenH window height in pixels
 * @return 1 if hit, 0 otherwise
 */
int live2d_sprite_is_hit(float pointX, float pointY,
                          float x, float y, float w, float h,
                          float screenH);

#ifdef __cplusplus
}
#endif

#endif /* LIVE2D_WRAPPER_H */
