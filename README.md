# StudioCerita — Android 3D AI Prototype

The uploaded `proyek.zip` project has been unpacked into this repository as source files.

## Contents
- Android application shell using Java and WebView
- Three.js scene editor prototype in `app/src/main/assets/index.html`
- Basic object editing, keyframe controls, optional audio input, and MediaRecorder export

## Important limitations
This is a prototype, not a Blender-equivalent production application. The scene renderer depends on an external Three.js CDN and the AI feature calls an Anthropic API directly from the client. Do not use a personal API key in a production build; move AI requests behind a secure backend. Build and runtime behavior have not yet been validated on a device.
