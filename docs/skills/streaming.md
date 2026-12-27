# Skill: viewers aur streaming

- Viewer ko FileNode milta hai, file path nahi
- Built-in video/audio: Media3 custom DataSource jo `openInput(node, offset)` use kare (seek = FTP REST)
- Doosri apps ke liye: ContentProvider + `StorageManager.openProxyFileDescriptor` (API 26+)
- Local HTTP proxy (127.0.0.1) sirf tab jab upar wale kaam na karein
- Image: screen size tak downsample; text: chunk mein padho
- Jis format ko random access chahiye (PDF, zip): cache mein download, progress dikhao, baad mein saaf karo
