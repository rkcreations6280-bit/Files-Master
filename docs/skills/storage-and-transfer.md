# Skill: provider aur copy/move

- Operation FileNode + StorageProvider par likho, `File` par nahi
- Ek hi provider aur rename possible → move = rename; warna stream copy
- Stream karo, poori file memory mein nahi
- Temp naam par likho, poora hone par rename
- Move: copy → size verify → tab source delete
- Naam clash: Skip / Rename / Replace poochho
- Folder ko uske andar paste block karo
- Cancel/error par temp hatao; resume offset se
- Lamba kaam TransferService queue mein, progress notification
- FTP: ek connection par ek transfer; streaming/transfer ke liye alag connection
- Zip extract: entry path destination ke bahar na jaye
- Password log ya plain text mein save nahi
