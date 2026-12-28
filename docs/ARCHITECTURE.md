# Architecture

## Sabse zaroori niyam
UI, viewers aur transfer code ko kabhi pata nahi hona chahiye ki file local hai ya server par.
Sab kuch `StorageProvider` ke through. `java.io.File` / FTP library sirf provider ke andar.

## Core contract
- `FileNode`: providerId, path, name, isDir, size, modified
- `StorageProvider`: list, stat, openInput(node, offset), openOutput, mkdir, rename, delete (freeSpace/capabilities jab zarurat ho tab jodo)
- Implementations: `LocalProvider`, `SafProvider` (jahan seedha access na mile), `FtpProvider`
- Future: `DriveProvider` = nayi class + login screen + registry mein ek entry

## Packages (`com/mt/filesmaster/`)
    core/          FileNode, StorageProvider, ProviderRegistry, common utils
    provider/      local/  saf/  ftp/
    transfer/      TransferEngine, queue, TransferService
    server/        FtpServerService
    stream/        DataSource, ContentProvider
    feature/       home/ browser/ search/ viewer/ archive/ secure/ connections/ serverui/ settings/
    ui/            reusable views, dialogs, adapters
Folder tabhi banao jab pehli file aaye. `core` kisi feature ko import nahi karta.

## Connections (features alag-alag na rahein)
- Ek hi `browser` screen local, SD, USB aur FTP sab dikhati hai
- Clipboard FileNode rakhta hai, isliye paste kahin se kahin chalta hai
- Upload (FTP server se), transfer, delete ke baad "folder changed" event; browser refresh ho
- Home par storage aur saved servers ek hi list system se

## Android dhyan
- Android 11+: MANAGE_EXTERNAL_STORAGE. 8-10: runtime read/write permission; SD write ke liye SAF
- Android 13+: notification permission
- targetSdk 35+: `dataSync` foreground service par 24 ghante mein 6 ghante ki limit. Server ka service type banate waqt official docs se tay karo
- Local network permission ke naye rules (targetSdk 37) SDK badhate waqt check karo

## Libraries (candidates; jodne se pehle poochho)
Apache Commons Net (FTP client), Apache FtpServer (server), AndroidX Media3 (video/audio).
ZIP ke liye pehle `java.util.zip`.
