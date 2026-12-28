# AGENTS.md — Files Master

Har AI agent ke liye. Kuch bhi karne se pehle poora padho.

## Session start (har baar)
1. Ye file.
2. `docs/PROGRESS.md`: kahan tak hua, agla step kya.
3. Sirf wahi doc/skill padho jo current task ko chahiye (neeche table). Poora project mat padho.

## Limit khatam / context bhool jaane se bachav
- Task shuru karne se PEHLE `PROGRESS.md` mein task aur chhote steps likho.
- Har step ke baad turant update karo. Kaam ke end tak mat ruko.
- User "continue" bole to PROGRESS se wahin se uthao. Dobara se shuru mat karo, pehle adhoori file check karo.
- Ek time par ek hi task. Har step ke baad project compile hone layak rahe.

## Project
- Android file manager + FTP client + FTP server
- Java 8 (Kotlin nahi), Views + XML, Material 3
- Package `com.mt.filesmaster`, single module `app`
- minSdk 26, compileSdk/targetSdk 36
- IDE: CodeAssist. Build `app/module.toml` se hota hai, Gradle files mat banao

## Rules
1. Guess mat karo. Requirement ya API par doubt ho to poochho.
2. Pehle socho: kya iski zaroorat hai? Jo maanga nahi wo mat banao.
3. Likhne se pehle search karo (`search_text`, `find_symbol`): pehle se hai to reuse.
4. Kam aur saaf code. 2 line ka kaam 10 line mein nahi. Ek use ke liye abstraction nahi (StorageProvider jaisi tay ki hui cheezein chhodkar).
5. Jo file badalni hai sirf wahi hissa badlo. Poori file rewrite nahi.
6. Koi hardcoded string, color, dimen nahi: `strings.xml`, theme attr, `dimens.xml`.
7. Nayi library se pehle poochho.
8. Main thread par file/network kaam nahi. AsyncTask nahi.
9. User ki UI customizations mat hatao.
10. Bina tool se check kiye "ho gaya / chal raha hai" mat bolo.
11. Future ke liye raste khule rakho: nayi theme, provider, viewer, archive format jodne par purana code na badle. Par jo feature maanga nahi uska code mat likho.
12. UI har screen size, orientation aur Android 8+ par sahi ho; kuch bhi kate-chhate nahi.
13. Git: har poore, build hone wale change ko commit aur push karo (user ki permission hai). Force push nahi; secrets/keystore/build output commit nahi.
14. Har change par version badhao (neeche dekho).

## Version
`app/module.toml`: `versionCode` +1 har change par. `versionName` X.Y.Z: fix = Z, naya feature/phase = Y, bada badlav = X.
`docs/CHANGELOG.md` mein ek line usi commit mein.

## Output style (har baar same)
Hinglish, chhota:
- **Kiya:** ...
- **Check:** diagnostics/build ka result
- **Agla:** ...
Code chat mein dobara paste mat karo jab file mein likh diya ho.

## Done ka matlab
Edit → `get_diagnostics` → build → version + `CHANGELOG.md` → `PROGRESS.md` (naya faisla ho to `DECISIONS.md`) → commit + push.

## Kya kahan hai
| Kaam | Padho |
|---|---|
| Feature kya hona chahiye | docs/PRODUCT.md |
| Code kahan aur kaise | docs/ARCHITECTURE.md |
| Phases | docs/ROADMAP.md |
| UI, theme, TV, landscape | docs/UI.md |
| Naya feature/screen | docs/skills/add-feature.md |
| Storage, server, copy/move | docs/skills/storage-and-transfer.md |
| Viewers, streaming | docs/skills/streaming.md |
| Error / crash | docs/skills/fix-error.md |
