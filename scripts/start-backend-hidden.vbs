Option Explicit
Dim fso, shell, proj, javaExe, jar, logDir, q, beanCmd
Set fso = CreateObject("Scripting.FileSystemObject")
Set shell = CreateObject("WScript.Shell")
proj = fso.GetParentFolderName(fso.GetParentFolderName(WScript.ScriptFullName))
javaExe = "E:\java\bin\java.exe"
jar = proj & "\backend\target\study-room-security-1.0.0.jar"
logDir = proj & "\logs"
If Not fso.FolderExists(logDir) Then fso.CreateFolder(logDir)
shell.CurrentDirectory = proj
q = Chr(34)
beanCmd = q & javaExe & q & " -jar " & q & jar & q & " >> " & q & logDir & "\backend.log" & q & " 2>&1"
shell.Run "cmd /c " & q & beanCmd & q, 0, False
