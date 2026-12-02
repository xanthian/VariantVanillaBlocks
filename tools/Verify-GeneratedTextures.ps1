param([string]$Jar="$PSScriptRoot/../build/libs/variantvanillablocks-2.1.jar", [switch]$NoteBlocksOnly, [switch]$JukeboxesOnly)
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.IO.Compression.FileSystem
$vanilla=[IO.Compression.ZipFile]::OpenRead("$env:USERPROFILE/.gradle/caches/fabric-loom/1.21.1/minecraft-client.jar")
$mod=[IO.Compression.ZipFile]::OpenRead((Resolve-Path $Jar))
$images=@{}; $palettes=@{}; $pngCount=0; $metadataCount=0; $protectedCount=0; $woodCount=0
$contrastReport=New-Object 'Collections.Generic.List[object]'
function Luminance($rgb) { return 0.2126*(($rgb -shr 16) -band 255)+0.7152*(($rgb -shr 8) -band 255)+0.0722*($rgb -band 255) }
function SourceImage($path) {
    if($images.ContainsKey($path)){return $images[$path]}
    $entry=$vanilla.GetEntry("assets/minecraft/textures/$path")
    if(!$entry){throw "Missing vanilla template $path"}
    $stream=$entry.Open()
    try {$raw=[Drawing.Bitmap]::FromStream($stream); $copy=[Drawing.Bitmap]$raw.Clone(); $raw.Dispose()}finally{$stream.Dispose()}
    $images[$path]=$copy; return $copy
}
function PlankPalette($wood) {
    if($palettes.ContainsKey($wood)){return ,$palettes[$wood]}
    $image=SourceImage "block/${wood}_planks.png"
    $set=New-Object 'Collections.Generic.HashSet[int]'
    for($y=0;$y -lt $image.Height;$y++){for($x=0;$x -lt $image.Width;$x++){[void]$set.Add($image.GetPixel($x,$y).ToArgb() -band 0xFFFFFF)}}
    $palettes[$wood]=$set; return ,$set
}
function Bytes($entry) {
    $memory=New-Object IO.MemoryStream; $stream=$entry.Open()
    try{$stream.CopyTo($memory); return ,$memory.ToArray()}finally{$stream.Dispose();$memory.Dispose()}
}
try {
    $root=(Resolve-Path "$PSScriptRoot/../src/main/generated/assets/variantvanillablocks/textures").Path
    foreach($file in Get-ChildItem -LiteralPath $root -Recurse -File -Filter '*.png') {
        if($NoteBlocksOnly -and $file.BaseName -notlike '*_note_block'){continue}
        if($JukeboxesOnly -and $file.BaseName -notlike '*_jukebox_*'){continue}
        if($file.FullName.Substring($root.Length+1).Replace('\','/').StartsWith('gui/')){continue} # Branding is checked separately.
        if($file.BaseName -notmatch '^(acacia|bamboo|birch|cherry|crimson|dark_oak|jungle|mangrove|oak|spruce|warped)_(.+)$'){throw "Unknown generated texture $file"}
        $wood=$Matches[1]; $name=$Matches[2]
        $plankGrain=$name -like 'crafting_table_*' -or ($wood -eq 'bamboo' -and $name -like 'piston_*')
        $relative=$file.FullName.Substring($root.Length+1).Replace('\','/')
        $isBed=$relative.StartsWith('entity/bed/')
        $source=if($isBed){"entity/bed/$name.png"}elseif($name -like 'chest*'){"entity/chest/$($name.Replace('chest','normal')).png"}else{"block/$name.png"}
        $original=SourceImage $source
        $palette=PlankPalette $wood
        $relative=$file.FullName.Substring($root.Length+1).Replace('\','/')
        $entry=$mod.GetEntry("assets/variantvanillablocks/textures/$relative")
        if(!$entry){throw "Texture missing from jar: $relative"}
        $stream=$entry.Open();$actual=[Drawing.Bitmap]::FromStream($stream)
        if($actual.Width -ne $original.Width -or $actual.Height -ne $original.Height){throw "Changed dimensions: $relative"}
        $carvingColors=New-Object 'Collections.Generic.HashSet[int]'
        $barrelColors=New-Object 'Collections.Generic.HashSet[int]'
        $shadeMap=@{}
        $darkNote=$false
        if($name -in @('note_block','jukebox_side')) {
            $darkNote=@($palette | Where-Object {(Luminance $_) -le (Luminance 0x5A3420)}).Count -gt 0
        }
        $closedBarrel=$null
        if($name -eq 'barrel_top_open') {
            $closedStream=$mod.GetEntry("assets/variantvanillablocks/textures/block/${wood}_barrel_top.png").Open()
            try {$raw=[Drawing.Bitmap]::FromStream($closedStream); $closedBarrel=[Drawing.Bitmap]$raw.Clone(); $raw.Dispose()}finally{$closedStream.Dispose()}
        }
        for($y=0;$y -lt $actual.Height;$y++){for($x=0;$x -lt $actual.Width;$x++){
            $before=$original.GetPixel($x,$y);$after=$actual.GetPixel($x,$y);$row=$y%16
            $rgb=$after.ToArgb() -band 0xFFFFFF
            if($before.A -ne $after.A){throw "Transparency changed: $relative at $x,$y"}
            if($after.ToArgb() -ne $before.ToArgb() -and !$palette.Contains($rgb)){throw "Invented color outside $wood plank palette: $relative at $x,$y"}
            $protected=($before.A -eq 0)
            # These palettes were checked against every vanilla face, not just one representative face.
            # Any pixel outside the timber mask must retain its exact vanilla value.
            $timber=$null
            $sourceRgb=$before.ToArgb() -band 0xFFFFFF
            $darkOakGrille=$name -in @('note_block','jukebox_side') -and $wood -eq 'dark_oak' -and $sourceRgb -in @(0x412818,0x5A3420)
            if($name -like 'beehive_*') {
                $timber=$sourceRgb -in @(0x967441,0x7E6237,0xAF8F55,0x67502C,0xC29D62,0x9F844D,0xB8945F,0x8A6938,0x987E47)
                if($name -eq 'beehive_front_honey' -and $before.ToArgb() -ne (SourceImage 'block/beehive_front.png').GetPixel($x,$row).ToArgb()){$timber=$false}
            }
            if($name -like 'cartography_table_*') {
                $reference=SourceImage 'block/cartography_table_side3.png'
                if(!$palettes.ContainsKey('cartography')) {
                    $set=New-Object 'Collections.Generic.HashSet[int]'
                    for($ry=0;$ry -lt 16;$ry++){for($rx=0;$rx -lt 16;$rx++){[void]$set.Add($reference.GetPixel($rx,$ry).ToArgb() -band 0xFFFFFF)}}
                    $palettes.cartography=$set
                }
                $timber=$palettes.cartography.Contains($sourceRgb)
            }
            if($name -like 'fletching_table_*') {$timber=$sourceRgb -in @(0xC8B77A,0xE4CD8E,0xA59467,0xD7C185,0xB8A875,0x9E8B61,0xAE9F76)}
            if($name -like 'loom_*') {$timber=$sourceRgb -in @(0x806337,0xC6A067,0xBC935A,0xCAA671,0xA48048,0x695433,0x524127,0x322718,0xB38C51)}
            if($name -like 'smoker_*') {
                $timber=$sourceRgb -in @(0x967441,0x7E6237,0xAF8F55,0x67502C,0xC29D62,0x9F844D,0xB8945F,0x513D24,0x3A2F1E,0x543F1E)
                if($name -eq 'smoker_front_on' -and $before.ToArgb() -ne (SourceImage 'block/smoker_front.png').GetPixel($x,$row).ToArgb()){$timber=$false}
            }
            if($name -like 'piston_*') {
                $timber=$sourceRgb -in @(0x967441,0x7E6237,0xAF8F55,0x67502C,0xC29D62,0x9F844D,0xB8945F)
                if($timber -and $wood -eq 'bamboo' -and $after.ToArgb() -ne (SourceImage 'block/bamboo_planks.png').GetPixel($x,$row).ToArgb()){throw "Bamboo piston does not use bamboo grain: $relative at $x,$y"}
            }
            if($name -in @('composter_bottom','grindstone_pivot')) {$timber=$before.A -ne 0}
            if($name -eq 'jukebox_top') {$timber=$before.A -ne 0 -and $sourceRgb -notin @(0x181514,0x292820,0x352F2B)}
            if($name -in @('note_block','jukebox_side')) {
                $timber=$before.A -ne 0 -and $sourceRgb -notin @(0x292820,0x412818,0x5A3420)
                if($darkOakGrille) {
                    $expected=if($sourceRgb -eq 0x412818){0x291A0C}else{0x3A2411}
                    if($rgb -ne $expected){throw "Dark oak grille has incorrect deep brown shade: $relative"}
                    $darkestTimber=@($palette | Sort-Object {Luminance $_} | Select-Object -Last 3)[0]
                    if((Luminance $rgb) -ge (Luminance $darkestTimber)){throw "Dark oak cross must be darker than all timber shades"}
                    $timber=$null # Checked separately from the shared protected grille and timber ramp.
                }
            }
            if($name -eq 'composter_top') {$timber=$x -lt 2 -or $x -gt 13 -or $row -lt 2 -or $row -gt 13}
            if($null -ne $timber) {
                if(!$timber){$protected=$true}
                elseif(!$palette.Contains($rgb)){throw "Missed timber color: $relative at $x,$y"}
            }
            if($name -like 'barrel_*') {
                $sourceRgb=$before.ToArgb() -band 0xFFFFFF
                $barrelDetail=$name -eq 'barrel_side' -and $sourceRgb -in @(0x28221C,0x453F3B,0x302C29)
                if($name -eq 'barrel_top') {$barrelDetail=$sourceRgb -in @(0x5B5B5B,0x7A7A7A)}
                if($name -eq 'barrel_top_open') {$barrelDetail=$before.ToArgb() -ne (SourceImage 'block/barrel_top.png').GetPixel($x,$y).ToArgb()}
                if($barrelDetail){$protected=$true}
                else {
                    if(!$palette.Contains($rgb)){throw "Barrel timber outside plank palette: $relative at $x,$y"}
                    [void]$barrelColors.Add($rgb)
                    if($closedBarrel -and $after.ToArgb() -ne $closedBarrel.GetPixel($x,$y).ToArgb()){throw "Opening barrel changes its rim color: $relative at $x,$y"}
                }
            }
            if($isBed) {
                $white=(SourceImage 'entity/bed/white.png').GetPixel($x,$y)
                $timber=$white.A -ne 0 -and ($white.ToArgb() -band 0xFFFFFF) -in @(0x67502C,0xAF8F55,0x7C623E,0x9F844D,0x9B7742,0x7E6237,0xB8945F,0x967441,0xBC9862,0xC29D62,0x695433,0xB38C51)
                if($timber){if(!$palette.Contains($rgb)){throw "Bed timber outside plank palette: $relative"}}
                else {$protected=$true}
            }
            if($name -in @('chiseled_bookshelf_empty','chiseled_bookshelf_occupied')) {
                if($x -ge 1 -and $x -le 14 -and (($row -ge 1 -and $row -le 6) -or ($row -ge 9 -and $row -le 14))){$protected=$true}
                elseif(!$palette.Contains($rgb)){throw "Bookshelf frame is not plank colored: $relative"}
            }
            if($name -eq 'bookshelf') {
                if($x -ge 1 -and $x -le 14 -and $row -notin @(0,7,8,15)){$protected=$true}
                elseif(!$palette.Contains($rgb)){throw "Bookshelf frame outside plank palette: $relative at $x,$y"}
            }
            if($name -like 'crafting_table_*') {
                $oak=(SourceImage 'block/oak_planks.png').GetPixel($x,$row)
                if($before.ToArgb() -eq $oak.ToArgb()) {
                    $plank=(SourceImage "block/${wood}_planks.png").GetPixel($x,$row)
                    if($after.ToArgb() -ne $plank.ToArgb()){throw "Crafting-table background differs from actual planks: $relative at $x,$y"}
                } else {$protected=$true} # Tools, frame and the top grid retain their vanilla pixels.
            }
            if($name -eq 'composter_side') {
                if($row -in @(4,8,12)){$protected=$true}
                elseif(!$palette.Contains($rgb)){throw "Composter slats outside plank palette: $relative at $x,$y"}
            }
            if($name -eq 'composter_top' -and $x -ge 2 -and $x -le 13 -and $row -ge 2 -and $row -le 13){$protected=$true}
            if($name -like 'lectern_*') {
                $carpet=$name -eq 'lectern_base' -and $x -ge 5 -and $x -le 10 -and $row -ge 12
                $books=$name -eq 'lectern_front' -and $x -ge 1 -and $x -le 6 -and $row -ge 7 -and $row -le 11
                if($carpet -or $books){$protected=$true}
                elseif(!$palette.Contains($rgb)){throw "Lectern timber outside plank palette: $relative at $x,$y"}
            }
            if($name -like 'smithing_table_*') {
                if(($before.ToArgb() -band 0xFFFFFF) -in @(0x2F1411,0x421C17,0x4A1F1A,0x52221D,0x5F2721)) {
                    if(!$palette.Contains($rgb)){throw "Smithing table has an unrecolored mangrove strip: $relative at $x,$y"}
                } else {$protected=$true} # Metal, tools and their handles stay vanilla.
            }
            if($name -like 'crafter*') {
                if(($before.ToArgb() -band 0xFFFFFF) -in @(0x3B2B12,0x503D1E,0x967441,0x7E6237,0xAF8F55,0x67502C,0xC29D62,0x9F844D,0xB8945F,0xD6AC6D)) {
                    if(!$palette.Contains($rgb)){throw "Crafter timber retains a vanilla oak shade: $relative at $x,$y"}
                } else {$protected=$true} # Actual hollow interior, metal and redstone.
            }
            if($name -like 'chest*') {
                if(($x -lt 8 -and $y -lt 8) -or $sourceRgb -eq 0){$protected=$true}
                elseif($before.A -ne 0 -and !$palette.Contains($rgb)){throw "Chest timber outside plank palette: $relative"}
            }
            if($before.A -ne 0 -and $name -in @('chiseled_bookshelf_side','chiseled_bookshelf_top','grindstone_pivot')) {
                if(!$palette.Contains($rgb)){throw "Wood pixel outside plank palette: $relative"}
                [void]$carvingColors.Add($rgb)
            }
            if($name -eq 'beehive_front_honey' -and $before.ToArgb() -ne (SourceImage 'block/beehive_front.png').GetPixel($x,$row).ToArgb()){$protected=$true}
            if($name -eq 'smoker_front_on' -and $before.ToArgb() -ne (SourceImage 'block/smoker_front.png').GetPixel($x,$row).ToArgb()){$protected=$true}
            if($protected){if($before.ToArgb() -ne $after.ToArgb()){throw "Protected detail changed: $relative at $x,$y"};$protectedCount++}
            elseif($palette.Contains($rgb)){
                $woodCount++
                if(!$plankGrain -and !$darkOakGrille) { # Grille has its own verified shadow ramp.
                    if($shadeMap.ContainsKey($sourceRgb) -and $shadeMap[$sourceRgb] -ne $rgb){throw "Inconsistent shading: $relative"}
                    $shadeMap[$sourceRgb]=$rgb
                }
            }
        }}
        if($name -in @('chiseled_bookshelf_side','chiseled_bookshelf_top') -and $carvingColors.Count -lt 4){throw "Carved shading was flattened: $relative"}
        if($name -like 'barrel_*') {
            $shades=@($palette | Sort-Object {0.2126*(($_ -shr 16) -band 255)+0.7152*(($_ -shr 8) -band 255)+0.0722*($_ -band 255)})
            if(!$barrelColors.Contains($shades[0]) -or !$barrelColors.Contains($shades[-1])){throw "Barrel grain contrast is compressed: $relative"}
        }
        if($closedBarrel){$closedBarrel.Dispose()}
        $sourceShades=@($shadeMap.Keys | Sort-Object {Luminance $_})
        $usedShades=@($shadeMap.Values | Sort-Object -Unique)
        if($name -in @('note_block','jukebox_side') -and $usedShades.Count -ne 3){throw "Music block lost timber shading levels: $relative"}
        if($darkNote) {
            $brightest=@($palette | Sort-Object {Luminance $_} | Select-Object -Last 3 | Sort-Object)
            if(($usedShades -join ',') -ne ($brightest -join ',')){throw "Dark note block does not use its brighter plank shades: $relative"}
        }
        $minimum=[Math]::Min(3,[Math]::Min($sourceShades.Count,$palette.Count))
        if($usedShades.Count -lt $minimum){throw "Wood shading was flattened: $relative"}
        $previous=-1.0
        foreach($shade in $sourceShades) {
            $current=Luminance $shadeMap[$shade]
            if($current -lt $previous){throw "Native shade order was inverted: $relative"}
            $previous=$current
        }
        $contrastReport.Add([PSCustomObject]@{texture=$relative;source_shades=$sourceShades.Count;variant_shades=$usedShades.Count;method=$(if($plankGrain){'exact plank pixels'}else{'ordered plank palette'})})
        $actual.Dispose();$stream.Dispose();$pngCount++
        $sha=[Security.Cryptography.SHA256]::Create()
        try {
            $diskHash=[Convert]::ToBase64String($sha.ComputeHash([IO.File]::ReadAllBytes($file.FullName)))
            $jarHash=[Convert]::ToBase64String($sha.ComputeHash((Bytes $entry)))
            if($diskHash -ne $jarHash){throw "Stale generated PNG in jar: $relative"}
            $metadata=$vanilla.GetEntry("assets/minecraft/textures/$source.mcmeta")
            if($metadata){
                $packed=$mod.GetEntry("assets/variantvanillablocks/textures/$relative.mcmeta")
                if(!$packed){throw "Missing animation metadata: $relative"}
                if([Convert]::ToBase64String($sha.ComputeHash((Bytes $metadata))) -ne [Convert]::ToBase64String($sha.ComputeHash((Bytes $packed)))){throw "Changed animation metadata: $relative"}
                $metadataCount++
            }
        }finally{$sha.Dispose()}
    }
    $expectedCount=if($NoteBlocksOnly){11}elseif($JukeboxesOnly){22}else{856}
    if($pngCount -ne $expectedCount){throw "Expected $expectedCount generated textures, found $pngCount"}
    $reportPath=Join-Path $PSScriptRoot '../build/texture-audit'
    [IO.Directory]::CreateDirectory($reportPath) | Out-Null
    $reportName=if($NoteBlocksOnly){'note-block-shading-checks.csv'}elseif($JukeboxesOnly){'jukebox-shading-checks.csv'}else{'shading-checks.csv'}
    $contrastReport | Export-Csv -LiteralPath (Join-Path $reportPath $reportName) -NoTypeInformation
    Write-Output "Verified $pngCount PNGs and $metadataCount animation files: exact plank colors, $protectedCount preserved detail pixels, $woodCount wood pixels, carved relief, alpha and jar contents."
}finally{foreach($bitmap in $images.Values){$bitmap.Dispose()};$mod.Dispose();$vanilla.Dispose()}
