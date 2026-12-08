param(
    [string]$Tag = "v1.0.0",
    [string]$BuildStamp = "",
    [switch]$SkipMavenBuild,
    [switch]$OfflineMaven
)

$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"

$repoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $repoRoot

try {
    $appVer = ($Tag -replace '^v', '')
    if ($appVer -notmatch '^\d+(\.\d+){0,2}$') {
        $appVer = "1.0.0"
    }

    $verParts = $appVer.Split('.')
    while ($verParts.Count -lt 4) {
        $verParts += "0"
    }
    $asmVer = ($verParts[0..3] -join '.')

    if ([string]::IsNullOrWhiteSpace($BuildStamp)) {
        $shortSha = "local"
        try {
            $shaOut = (& git rev-parse --short HEAD 2>$null)
            if ($LASTEXITCODE -eq 0 -and -not [string]::IsNullOrWhiteSpace($shaOut)) {
                $shortSha = $shaOut.Trim()
            }
        } catch { }
        $BuildStamp = "$Tag-$shortSha"
    }

    Write-Host "=== HUSTler Windows Release Builder ==="
    Write-Host "Tag: $Tag | AppVersion: $appVer | AssemblyVersion: $asmVer | BuildStamp: $BuildStamp"

    if (-not $SkipMavenBuild) {
        if (Test-Path "target") {
            Remove-Item -Recurse -Force "target"
        }
        $jfxCache = Join-Path $PWD "target/openjfx-cache"
        New-Item -ItemType Directory -Force -Path $jfxCache | Out-Null
        $mvnArgs = @("-B")
        if ($OfflineMaven) {
            $mvnArgs += "-o"
        }
        $mvnArgs += @("-DargLine=-Djavafx.cachedir=$jfxCache -Dprism.order=sw", "package")
        Write-Host "Running: .\mvnw.cmd $($mvnArgs -join ' ')"
        & .\mvnw.cmd @mvnArgs
        if ($LASTEXITCODE -ne 0) {
            throw "Maven test/package failed with exit code $LASTEXITCODE"
        }
    }

    $shadedJar = Get-ChildItem "target/*-shaded.jar" | Select-Object -First 1
    if (-not $shadedJar) {
        throw "Shaded JAR not found in target/"
    }

    foreach ($dir in @("target/jpackage-input", "target/dist", "target/release-assets")) {
        if (Test-Path $dir) {
            Remove-Item -Recurse -Force $dir
        }
        New-Item -ItemType Directory -Force -Path $dir | Out-Null
    }

    Copy-Item $shadedJar.FullName "target/jpackage-input/HUSTler.jar"

    $iconPath = "src/main/resources/images/icon/hustler_icon.ico"
    if (-not (Test-Path $iconPath)) {
        throw "Windows icon not found at $iconPath"
    }

    Write-Host "Running jpackage (slimmed Windows app-image)..."
    & jpackage `
        --type app-image `
        --name "HUSTler" `
        --app-version "$appVer" `
        --vendor "Nhom 10 - HUST" `
        --description "HUSTler: Hoc Ky Cuoi - Con Duong Bach Khoa" `
        --icon "$iconPath" `
        --input "target/jpackage-input" `
        --main-jar "HUSTler.jar" `
        --main-class "org.example.hustler.Main" `
        --add-modules "java.base,java.desktop,java.logging,java.xml,java.scripting,jdk.unsupported" `
        --jlink-options "--strip-debug --no-man-pages --no-header-files --compress=zip-6" `
        --java-options "-Xmx512m" `
        --dest "target/dist"

    if ($LASTEXITCODE -ne 0) {
        throw "jpackage failed with exit code $LASTEXITCODE"
    }

    $guideLines = @(
        '================================================================',
        '  HUSTler: HOC KY CUOI — CON DUONG BACH KHOA (Nhom 10 - HUST)',
        '================================================================',
        '',
        'CACH CHOI:',
        '- Giai nen toan bo thu muc nay ra may tinh.',
        '- Nhan dup vao file "HUSTler.exe" de vao game ngay (KHONG can cai Java!).',
        '',
        'PHIM DIEU KHIEN:',
        '- [A / D] hoac [Mui ten Trai / Phai] : Di chuyen',
        '- [W / Space / Mui ten Len]          : Nhay / Nhay kep (Double Jump)',
        '- [Mui ten Xuong]                    : Tut xuyen buc cao',
        '- [J]                                : Combo 3 don can chien / Da xoay tren khong',
        '- [K]                                : Chuong tam xa tu nham (Pi Projectile)',
        '- [L]                                : Luot nhanh Dash (bat tu i-frames)',
        '- [Giu S]                            : Bat Khien nang luong 360 do (Shield HP)',
        '- [U]                                : Bao Khi (lam cham dien rong)',
        '- [I]                                : Sieu Chuong (tieu hao 100% MP, gay choang Boss)',
        '- [E]                                : Noi chuyen NPC / Nhat Relic & Vat pham / Qua cong',
        '- [1 - 6]                            : Su dung / Trang bi vat pham trong Tui do 6 o',
        '- [ESC]                              : Tam dung / Doi do kho (De -> Ac Mong)',
        '',
        'Chuc ban chinh phuc thanh cong 5 nam Bach Khoa!'
    )
    $guidePath = Join-Path $PWD "target/dist/HUSTler/HUONG_DAN_CHOI.txt"
    [System.IO.File]::WriteAllLines($guidePath, $guideLines, [System.Text.Encoding]::UTF8)

    Add-Type -AssemblyName System.IO.Compression.FileSystem

    # 1. Portable ZIP (includes top-level HUSTler/ folder for clean extraction)
    $portableZip = Join-Path $PWD "target/release-assets/HUSTler-$Tag-Windows-Portable.zip"
    if (Test-Path $portableZip) { Remove-Item $portableZip -Force }
    [System.IO.Compression.ZipFile]::CreateFromDirectory(
        (Join-Path $PWD "target/dist"),
        $portableZip,
        [System.IO.Compression.CompressionLevel]::Optimal,
        $false
    )

    # 2. Inner payload ZIP for 1-click single-file EXE
    $payloadZip = Join-Path $PWD "target/payload.zip"
    if (Test-Path $payloadZip) { Remove-Item $payloadZip -Force }
    [System.IO.Compression.ZipFile]::CreateFromDirectory(
        (Join-Path $PWD "target/dist/HUSTler"),
        $payloadZip,
        [System.IO.Compression.CompressionLevel]::Optimal,
        $false
    )

    $launcherSrc = Get-Content -Raw -Encoding UTF8 "installer/HustlerLauncher.cs"
    $launcherSrc = $launcherSrc -replace 'app-v1\.0\.0', "app-$Tag"
    $launcherSrc = $launcherSrc -replace 'v1\.0\.0-local', $BuildStamp
    $launcherSrc = $launcherSrc -replace 'AssemblyVersion\("1\.0\.0\.0"\)', "AssemblyVersion(`"$asmVer`")"
    $launcherSrc = $launcherSrc -replace 'AssemblyFileVersion\("1\.0\.0\.0"\)', "AssemblyFileVersion(`"$asmVer`")"

    $tempCs = Join-Path $PWD "target/HustlerLauncher.gen.cs"
    [System.IO.File]::WriteAllText($tempCs, $launcherSrc, [System.Text.Encoding]::UTF8)

    $csc = "C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
    if (-not (Test-Path $csc)) {
        throw "C# compiler not found at $csc"
    }

    $outExe = Join-Path $PWD "target/release-assets/HUSTler.exe"
    Write-Host "Compiling 1-click HUSTler.exe via csc.exe..."
    & $csc /nologo /target:winexe /optimize+ /utf8output `
        "/win32icon:src\main\resources\images\icon\hustler_icon.ico" `
        "/resource:$payloadZip,HUSTLER_PAYLOAD" `
        /r:System.Windows.Forms.dll `
        /r:System.Drawing.dll `
        /r:System.IO.Compression.dll `
        /r:System.IO.Compression.FileSystem.dll `
        "/out:$outExe" `
        "$tempCs"

    if ($LASTEXITCODE -ne 0) {
        throw "csc.exe build failed with exit code $LASTEXITCODE"
    }

    Write-Host ""
    Write-Host "=== Release Assets Built Successfully ==="
    Get-ChildItem "target/release-assets" | Select-Object Name, @{Name='SizeMB';Expression={[math]::Round($_.Length / 1MB, 2)}} | Format-Table -AutoSize
}
finally {
    Pop-Location
}
