#ifndef MyAppVersion
  #define MyAppVersion "1.0.1"
#endif
#ifndef MyOutputName
  #define MyOutputName "HUSTler-Setup-v1.0.1"
#endif

[Setup]
AppId={{8E9F4A12-4B7C-4D9E-A123-7F8B9C0D1E2F}
AppName=HUSTler: Hoc Ky Cuoi
AppVersion={#MyAppVersion}
AppVerName=HUSTler: Hoc Ky Cuoi v{#MyAppVersion}
AppPublisher=Nhom 10 - Dai hoc Bach Khoa Ha Noi
DefaultDirName={localappdata}\Programs\HUSTler
DefaultGroupName=HUSTler
DisableProgramGroupPage=yes
PrivilegesRequired=lowest
OutputDir=..\target\release-assets
OutputBaseFilename={#MyOutputName}
SetupIconFile=..\src\main\resources\images\icon\hustler_icon.ico
UninstallDisplayIcon={app}\HUSTler.exe
Compression=lzma2/max
SolidCompression=yes
WizardStyle=modern

[Languages]
Name: "english"; MessagesFile: "compiler:Default.isl"

[Tasks]
Name: "desktopicon"; Description: "Create a &Desktop shortcut for HUSTler"; GroupDescription: "Shortcuts:"

[Files]
Source: "..\target\dist\HUSTler\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{autoprograms}\HUSTler"; Filename: "{app}\HUSTler.exe"; WorkingDir: "{app}"
Name: "{autodesktop}\HUSTler"; Filename: "{app}\HUSTler.exe"; WorkingDir: "{app}"; Tasks: desktopicon

[Run]
Filename: "{app}\HUSTler.exe"; Description: "Launch HUSTler: Hoc Ky Cuoi now"; Flags: nowait postinstall skipifsilent
