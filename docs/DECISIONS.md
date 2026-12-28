# Decisions

## Tay
- Java, XML Views, Material 3, single module
- Ek StorageProvider abstraction (androidx FileProvider se naam na takraye); cloud baad mein
- Nav: Home, Network, (+), File Sharing, Settings; 600dp+ width par side rail
- UI references `docs/ui-reference/` mein; idea ke liye, hoo-ba-hoo copy zaroori nahi
- Secure folder: PIN/password + biometric. Yaad rahe: app-private files uninstall par delete hoti hain
- FTP + FTPS pehle; SFTP baad mein
- Archive: zip + password zip; 7z, rar sirf extract
- Theme: abhi sirf Light aur Dark (dynamic color hatana). Aage aur themes jud sakein
- Shape: rounded corners wale square (circle/pill nahi)
- Personal use; Play Store par nahi
- Git + private GitHub repo

## Open (user se poochho)
- Reference images mein SMB, SFTP, WebDAV, Cloud bhi hain; abhi scope sirf FTP/FTPS
