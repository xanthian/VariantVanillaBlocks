param([string]$Output="$PSScriptRoot/../build/texture-audit")
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.IO.Compression.FileSystem
$outputPath=[IO.Path]::GetFullPath($Output)
[IO.Directory]::CreateDirectory($outputPath) | Out-Null
$root=(Resolve-Path "$PSScriptRoot/../src/main/generated/assets/variantvanillablocks/textures").Path
$mc=[IO.Compression.ZipFile]::OpenRead("$env:USERPROFILE/.gradle/caches/fabric-loom/1.21.1/minecraft-client.jar")
$cache=@{}
function NativeImage($path) {
    if($cache.ContainsKey($path)){return $cache[$path]}
    $entry=$mc.GetEntry("assets/minecraft/textures/$path")
    if(!$entry){throw "Missing vanilla image: $path"}
    $stream=$entry.Open()
    try {$raw=[Drawing.Bitmap]::FromStream($stream);$image=[Drawing.Bitmap]$raw.Clone();$raw.Dispose()}finally{$stream.Dispose()}
    $cache[$path]=$image
    return $image
}
$font=[Drawing.Font]::new('Segoe UI',9)
try {
    $names=@(Get-ChildItem (Join-Path $root 'block') -File -Filter 'warped_*.png' | ForEach-Object {$_.BaseName.Substring(7)}) + @('grindstone_leg')
    $groups=$names | Group-Object { if($_ -match '^(chiseled_bookshelf|cartography_table|crafting_table|fletching_table|smithing_table|jukebox|note_block|barrel|beehive|bookshelf|composter|crafter|grindstone|lectern|loom|piston|smoker)'){ $Matches[1] }else{throw "Unknown texture family: $_"} }
    $groups+=@([PSCustomObject]@{Name='chests';Group=@('normal','normal_left','normal_right')},
            [PSCustomObject]@{Name='beds';Group=@('white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black')})
    $links=@()
    foreach($group in $groups) {
        $names=@($group.Group | Sort-Object)
        $labels=if($group.Name -eq 'note_block'){@('Vanilla','Dark Oak','Crimson','Mangrove','Birch','Cherry')}else{@('Vanilla','Warped','Birch','Bamboo')}
        $sheet=[Drawing.Bitmap]::new((190+$labels.Count*132),32+$names.Count*152)
        $g=[Drawing.Graphics]::FromImage($sheet)
        try {
            $g.Clear([Drawing.Color]::FromArgb(30,30,30))
            $g.InterpolationMode=[Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
            $g.PixelOffsetMode=[Drawing.Drawing2D.PixelOffsetMode]::Half
            for($col=0;$col -lt $labels.Count;$col++){$g.DrawString($labels[$col],$font,[Drawing.Brushes]::White,190+$col*132,8)}
            for($row=0;$row -lt $names.Count;$row++) {
                $name=$names[$row]
                $y=32+$row*152
                $g.DrawString($name.Replace('_',"`n"),$font,[Drawing.Brushes]::White,8,$y)
                $source=if($group.Name -eq 'chests'){"entity/chest/$name.png"}elseif($group.Name -eq 'beds'){"entity/bed/$name.png"}elseif($name -eq 'grindstone_leg'){'block/dark_oak_log.png'}else{"block/$name.png"}
                $native=NativeImage $source
                for($col=0;$col -lt $labels.Count;$col++) {
                    $image=$native
                    $owned=$false
                    if($col -gt 0) {
                        $wood=$labels[$col].ToLowerInvariant().Replace(' ','_')
                        $relative=if($group.Name -eq 'chests'){"entity/chest/${wood}_$($name.Replace('normal','chest')).png"}elseif($group.Name -eq 'beds'){"entity/bed/${wood}_$name.png"}else{"block/${wood}_$name.png"}
                        $file=Join-Path $root $relative
                        if($name -eq 'grindstone_leg') {
                            $leg=switch($wood){'warped'{'warped_stem'} 'bamboo'{'bamboo_block'} default {"${wood}_log"}}
                            $image=NativeImage "block/$leg.png"
                        } elseif(Test-Path -LiteralPath $file){$image=[Drawing.Bitmap]::FromFile($file);$owned=$true}
                    }
                    $size=if($group.Name -in @('chests','beds')){$image.Width}else{16}
                    $g.DrawImage($image,[Drawing.Rectangle]::new(190+$col*132,$y,128,128),0,0,$size,$size,[Drawing.GraphicsUnit]::Pixel)
                    if($owned){$image.Dispose()}
                }
            }
            $fileName=$group.Name+'.png'
            $sheet.Save((Join-Path $outputPath $fileName))
            $encoded=[Convert]::ToBase64String([IO.File]::ReadAllBytes((Join-Path $outputPath $fileName)))
            $links+='<h2>'+$group.Name+'</h2><img src="data:image/png;base64,'+$encoded+'" alt="'+$group.Name+' vanilla and variant comparison">'
        } finally {$g.Dispose();$sheet.Dispose()}
    }
    $html='<!doctype html><meta charset="utf-8"><title>VVB texture comparison</title><style>body{background:#181818;color:#eee;font:16px sans-serif;margin:24px}img{max-width:100%;image-rendering:pixelated}h2{margin-top:40px}</style><h1>Vanilla and VVB texture comparison</h1><p>Native texture, warped, birch and bamboo. The birch fletching table is vanilla. Animated textures show their first frame; pixel checks cover every frame.</p>'+($links -join "`n")
    [IO.File]::WriteAllText((Join-Path $outputPath 'index.html'),$html)
    Write-Output "Created $($groups.Count) comparison sheets and index.html in $outputPath"
} finally {foreach($image in $cache.Values){$image.Dispose()};$mc.Dispose();$font.Dispose()}
