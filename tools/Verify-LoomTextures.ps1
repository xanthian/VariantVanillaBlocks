param([string]$Jar="$PSScriptRoot/../build/libs/variantvanillablocks-2.1.jar")
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.IO.Compression.FileSystem
$vanilla=[IO.Compression.ZipFile]::OpenRead("$env:USERPROFILE/.gradle/caches/fabric-loom/1.21.1/minecraft-client.jar")
$mod=[IO.Compression.ZipFile]::OpenRead((Resolve-Path $Jar))
$threads=@('8F5647','6F4237','543229','844F42','846F64','A8958C','B5A49D','988176','D3C0B4','947C72')
$count=0
try {
    foreach($face in @('front','side','top','bottom')) {
        $stream=$vanilla.GetEntry("assets/minecraft/textures/block/loom_$face.png").Open()
        $source=[Drawing.Bitmap]::FromStream($stream)
        $hashes=New-Object 'Collections.Generic.HashSet[string]'
        foreach($wood in @('spruce','birch','jungle','acacia','dark_oak','mangrove','cherry','bamboo','crimson','warped')) {
            $relative="assets/variantvanillablocks/textures/block/${wood}_loom_$face.png"
            $path=Join-Path $PSScriptRoot "../src/main/generated/$relative"
            $bmp=New-Object Drawing.Bitmap (Resolve-Path $path).Path
            if($bmp.Width -ne $source.Width -or $bmp.Height -ne $source.Height){throw "Texture dimensions changed: $relative"}
            $changed=0
            for($y=0;$y -lt $source.Height;$y++){for($x=0;$x -lt $source.Width;$x++){
                $before=$source.GetPixel($x,$y); $after=$bmp.GetPixel($x,$y)
                $hex='{0:X2}{1:X2}{2:X2}' -f $before.R,$before.G,$before.B
                if($before.A -ne $after.A){throw "Transparency changed: $relative"}
                if($threads -contains $hex -and $before.ToArgb() -ne $after.ToArgb()){throw "Thread or red decoration changed: $relative at $x,$y"}
                if($before.ToArgb() -ne $after.ToArgb()){$changed++}
            }}
            $bmp.Dispose()
            if($changed -eq 0){throw "Unchanged loom texture: $relative"}
            $disk=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash
            if(!$hashes.Add($disk)){throw "Identical wood variants on $face"}
            $entry=$mod.GetEntry($relative); if(!$entry){throw "Missing packaged texture: $relative"}
            $sha=[Security.Cryptography.SHA256]::Create(); $packed=$entry.Open()
            try {$jarHash=([BitConverter]::ToString($sha.ComputeHash($packed))).Replace('-','')}finally{$packed.Dispose(); $sha.Dispose()}
            if($disk -ne $jarHash){throw "Stale packaged texture: $relative"}
            $count++
        }
        $source.Dispose(); $stream.Dispose()
    }
    Write-Output "Passed $count loom texture checks: distinct woods, preserved thread/red decoration pixels/transparency, and matching jar contents."
}finally{$mod.Dispose(); $vanilla.Dispose()}
