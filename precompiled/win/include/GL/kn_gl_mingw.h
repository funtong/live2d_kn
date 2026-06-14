#ifndef KN_GL_MINGW_H
#define KN_GL_MINGW_H

// Windows OpenGL declarations for Kotlin/Native cinterop (MinGW)
// On Windows, GL functions are provided by opengl32.dll and GLEW.
// This header provides type-safe declarations for cinterop.

#include <stddef.h>

// Windows type needed for wglGetProcAddress
typedef void* HGLRC;
typedef void* HDC;
typedef void* HMODULE;

// Basic types (matching Windows OpenGL)
typedef unsigned int GLenum;
typedef unsigned int GLbitfield;
typedef unsigned int GLuint;
typedef int GLint;
typedef int GLsizei;
typedef unsigned char GLboolean;
typedef signed char GLbyte;
typedef short GLshort;
typedef unsigned char GLubyte;
typedef unsigned short GLushort;
typedef float GLfloat;
typedef float GLclampf;
typedef double GLdouble;
typedef double GLclampd;
typedef void GLvoid;
typedef long GLintptr;
typedef long GLsizeiptr;
typedef char GLchar;
typedef unsigned short GLhalf;

// Boolean values
#define GL_FALSE 0
#define GL_TRUE 1

// Data types
#define GL_BYTE                           0x1400
#define GL_UNSIGNED_BYTE                  0x1401
#define GL_SHORT                          0x1402
#define GL_UNSIGNED_SHORT                 0x1403
#define GL_INT                            0x1404
#define GL_UNSIGNED_INT                   0x1405
#define GL_FLOAT                          0x1406
#define GL_DOUBLE                         0x140A
#define GL_HALF_FLOAT                     0x140B

// Primitives
#define GL_POINTS                         0x0000
#define GL_LINES                          0x0001
#define GL_LINE_LOOP                      0x0002
#define GL_LINE_STRIP                     0x0003
#define GL_TRIANGLES                      0x0004
#define GL_TRIANGLE_STRIP                 0x0005
#define GL_TRIANGLE_FAN                   0x0006

// Buffer objects
#define GL_ARRAY_BUFFER                   0x8892
#define GL_ELEMENT_ARRAY_BUFFER           0x8893
#define GL_STATIC_DRAW                    0x88E4
#define GL_DYNAMIC_DRAW                   0x88E8
#define GL_STREAM_DRAW                    0x88E0

// Texture
#define GL_TEXTURE_2D                     0x0DE1
#define GL_TEXTURE0                       0x84C0
#define GL_TEXTURE1                       0x84C1
#define GL_TEXTURE_MIN_FILTER             0x2801
#define GL_TEXTURE_MAG_FILTER             0x2800
#define GL_TEXTURE_WRAP_S                 0x2802
#define GL_TEXTURE_WRAP_T                 0x2803
#define GL_NEAREST                        0x2600
#define GL_LINEAR                         0x2601
#define GL_LINEAR_MIPMAP_LINEAR           0x2703
#define GL_CLAMP_TO_EDGE                  0x812F

// Pixel formats
#define GL_RGBA                           0x1908
#define GL_RGB                            0x1907
#define GL_ALPHA                          0x1906
#define GL_LUMINANCE                      0x1909
#define GL_LUMINANCE_ALPHA                0x190A

// Clearing
#define GL_COLOR_BUFFER_BIT               0x00004000
#define GL_DEPTH_BUFFER_BIT               0x00000100
#define GL_STENCIL_BUFFER_BIT             0x00000400

// Blending
#define GL_BLEND                          0x0BE2
#define GL_SRC_ALPHA                      0x0302
#define GL_ONE_MINUS_SRC_ALPHA            0x0303
#define GL_DST_ALPHA                      0x0304
#define GL_ONE_MINUS_DST_ALPHA            0x0305
#define GL_SRC_COLOR                      0x0300
#define GL_ONE_MINUS_SRC_COLOR            0x0301
#define GL_DST_COLOR                      0x0306
#define GL_ONE_MINUS_DST_COLOR            0x0307
#define GL_ZERO                           0
#define GL_ONE                            1

// Depth test
#define GL_DEPTH_TEST                     0x0B71
#define GL_LEQUAL                         0x0103
#define GL_LESS                           0x0201

// Scissor / Stencil
#define GL_SCISSOR_TEST                   0x0C11
#define GL_STENCIL_TEST                  0x0B90

// Framebuffer
#define GL_FRAMEBUFFER                    0x8D40
#define GL_RENDERBUFFER                   0x8D41
#define GL_COLOR_ATTACHMENT0              0x8CE0
#define GL_DEPTH_ATTACHMENT               0x8D00
#define GL_STENCIL_ATTACHMENT             0x8D20
#define GL_DEPTH_STENCIL_ATTACHMENT       0x821A
#define GL_FRAMEBUFFER_COMPLETE           0x8CD5
#define GL_DEPTH_COMPONENT16              0x81A5
#define GL_DEPTH24_STENCIL8               0x88F0
#define GL_RGBA8                          0x8058

// Shader
#define GL_VERTEX_SHADER                  0x8B31
#define GL_FRAGMENT_SHADER                0x8B30
#define GL_COMPILE_STATUS                 0x8B81
#define GL_LINK_STATUS                    0x8B82
#define GL_INFO_LOG_LENGTH                0x8B84
#define GL_ACTIVE_UNIFORMS               0x8B86
#define GL_ACTIVE_ATTRIBUTES              0x8B89

// String queries
#define GL_VERSION                        0x1F02
#define GL_RENDERER                       0x1F01
#define GL_VENDOR                         0x1F00
#define GL_EXTENSIONS                     0x1F03

// Errors
#define GL_NO_ERROR                       0

// Enable/Disable
#define GL_CULL_FACE                      0x0B44

// GLEW-specific
#define GLEW_OK 0

// Core OpenGL 1.1 functions (provided by opengl32.dll)
__attribute__((dllimport)) void glClearColor(GLclampf red, GLclampf green, GLclampf blue, GLclampf alpha);
__attribute__((dllimport)) void glClear(GLbitfield mask);
__attribute__((dllimport)) void glViewport(GLint x, GLint y, GLsizei width, GLsizei height);
__attribute__((dllimport)) void glEnable(GLenum cap);
__attribute__((dllimport)) void glDisable(GLenum cap);
__attribute__((dllimport)) void glBlendFunc(GLenum sfactor, GLenum dfactor);
__attribute__((dllimport)) void glTexParameteri(GLenum target, GLenum pname, GLint param);
__attribute__((dllimport)) GLenum glGetError(void);
__attribute__((dllimport)) const GLubyte* glGetString(GLenum name);
__attribute__((dllimport)) void glGenTextures(GLsizei n, GLuint* textures);
__attribute__((dllimport)) void glDeleteTextures(GLsizei n, const GLuint* textures);
__attribute__((dllimport)) void glBindTexture(GLenum target, GLuint texture);
__attribute__((dllimport)) void glTexImage2D(GLenum target, GLint level, GLint internalformat, GLsizei width, GLsizei height, GLint border, GLenum format, GLenum type, const GLvoid* data);
__attribute__((dllimport)) void glTexSubImage2D(GLenum target, GLint level, GLint xoffset, GLint yoffset, GLsizei width, GLsizei height, GLenum format, GLenum type, const GLvoid* data);
__attribute__((dllimport)) void glActiveTexture(GLenum texture);
__attribute__((dllimport)) void glDrawElements(GLenum mode, GLsizei count, GLenum type, const GLvoid* indices);
__attribute__((dllimport)) void glDrawArrays(GLenum mode, GLint first, GLsizei count);
__attribute__((dllimport)) void glGenBuffers(GLsizei n, GLuint* buffers);
__attribute__((dllimport)) void glDeleteBuffers(GLsizei n, const GLuint* buffers);
__attribute__((dllimport)) void glBindBuffer(GLenum target, GLuint buffer);
__attribute__((dllimport)) void glBufferData(GLenum target, GLsizeiptr size, const GLvoid* data, GLenum usage);
__attribute__((dllimport)) void glBufferSubData(GLenum target, GLintptr offset, GLsizeiptr size, const GLvoid* data);
__attribute__((dllimport)) GLuint glCreateShader(GLenum type);
__attribute__((dllimport)) void glShaderSource(GLuint shader, GLsizei count, const GLchar* const* string, const GLint* length);
__attribute__((dllimport)) void glCompileShader(GLuint shader);
__attribute__((dllimport)) void glGetShaderiv(GLuint shader, GLenum pname, GLint* params);
__attribute__((dllimport)) void glGetShaderInfoLog(GLuint shader, GLsizei bufSize, GLsizei* length, GLchar* infoLog);
__attribute__((dllimport)) void glDeleteShader(GLuint shader);
__attribute__((dllimport)) GLuint glCreateProgram(void);
__attribute__((dllimport)) void glAttachShader(GLuint program, GLuint shader);
__attribute__((dllimport)) void glLinkProgram(GLuint program);
__attribute__((dllimport)) void glGetProgramiv(GLuint program, GLenum pname, GLint* params);
__attribute__((dllimport)) void glGetProgramInfoLog(GLuint program, GLsizei bufSize, GLsizei* length, GLchar* infoLog);
__attribute__((dllimport)) void glDeleteProgram(GLuint program);
__attribute__((dllimport)) void glUseProgram(GLuint program);
__attribute__((dllimport)) GLint glGetUniformLocation(GLuint program, const GLchar* name);
__attribute__((dllimport)) GLint glGetAttribLocation(GLuint program, const GLchar* name);
__attribute__((dllimport)) void glUniform1i(GLint location, GLint v0);
__attribute__((dllimport)) void glUniform1f(GLint location, GLfloat v0);
__attribute__((dllimport)) void glUniform2f(GLint location, GLfloat v0, GLfloat v1);
__attribute__((dllimport)) void glUniform3f(GLint location, GLfloat v0, GLfloat v1, GLfloat v2);
__attribute__((dllimport)) void glUniform4f(GLint location, GLfloat v0, GLfloat v1, GLfloat v2, GLfloat v3);
__attribute__((dllimport)) void glUniformMatrix4fv(GLint location, GLsizei count, GLboolean transpose, const GLfloat* value);
__attribute__((dllimport)) void glVertexAttribPointer(GLuint index, GLint size, GLenum type, GLboolean normalized, GLsizei stride, const GLvoid* pointer);
__attribute__((dllimport)) void glEnableVertexAttribArray(GLuint index);
__attribute__((dllimport)) void glDisableVertexAttribArray(GLuint index);
__attribute__((dllimport)) void glGenFramebuffers(GLsizei n, GLuint* framebuffers);
__attribute__((dllimport)) void glDeleteFramebuffers(GLsizei n, const GLuint* framebuffers);
__attribute__((dllimport)) void glBindFramebuffer(GLenum target, GLuint framebuffer);
__attribute__((dllimport)) void glFramebufferTexture2D(GLenum target, GLenum attachment, GLenum textarget, GLuint texture, GLint level);
__attribute__((dllimport)) void glFramebufferRenderbuffer(GLenum target, GLenum attachment, GLenum renderbuffertarget, GLuint renderbuffer);
__attribute__((dllimport)) GLenum glCheckFramebufferStatus(GLenum target);
__attribute__((dllimport)) void glGenRenderbuffers(GLsizei n, GLuint* renderbuffers);
__attribute__((dllimport)) void glDeleteRenderbuffers(GLsizei n, const GLuint* renderbuffers);
__attribute__((dllimport)) void glBindRenderbuffer(GLenum target, GLuint renderbuffer);
__attribute__((dllimport)) void glRenderbufferStorage(GLenum target, GLenum internalformat, GLsizei width, GLsizei height);
__attribute__((dllimport)) void glScissor(GLint x, GLint y, GLsizei width, GLsizei height);
__attribute__((dllimport)) void glClearDepth(GLclampd depth);
__attribute__((dllimport)) void glClearStencil(GLint s);
__attribute__((dllimport)) void glStencilFunc(GLenum func, GLint ref, GLuint mask);
__attribute__((dllimport)) void glStencilOp(GLenum sfail, GLenum dpfail, GLenum dppass);
__attribute__((dllimport)) void glColorMask(GLboolean red, GLboolean green, GLboolean blue, GLboolean alpha);
__attribute__((dllimport)) void glDepthMask(GLboolean flag);
__attribute__((dllimport)) void glStencilMask(GLuint mask);
__attribute__((dllimport)) void glPixelStorei(GLenum pname, GLint param);
__attribute__((dllimport)) void glGetIntegerv(GLenum pname, GLint* params);
__attribute__((dllimport)) void glReadPixels(GLint x, GLint y, GLsizei width, GLsizei height, GLenum format, GLenum type, GLvoid* data);
__attribute__((dllimport)) void glFinish(void);
__attribute__((dllimport)) void glFlush(void);
__attribute__((dllimport)) void glGenerateMipmap(GLenum target);

// GLEW functions (provided by static GLEW linked into live2d_wrapper)
GLenum glewInit(void);
const GLubyte* glewGetErrorString(GLenum error);
const GLubyte* glewGetString(GLenum name);

// wglGetProcAddress for GL extension loading
void* wglGetProcAddress(const char* name);

#endif // KN_GL_MINGW_H
