param(
    [string]$Jar="$PSScriptRoot/../build/libs/variantvanillablocks-2.1.jar",
    [string]$Baseline
)
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
Add-Type -AssemblyName System.Web.Extensions
$parser=New-Object System.Web.Script.Serialization.JavaScriptSerializer
$root=(Resolve-Path "$PSScriptRoot/..").Path
$generated=Join-Path $root 'src/main/generated'
$resources=Join-Path $root 'src/main/resources'
foreach($file in (Get-ChildItem $resources -Recurse -File)) {
    $relative=$file.FullName.Substring($resources.Length+1)
    if (Test-Path -LiteralPath (Join-Path $generated $relative)) { throw "Resource has both a manual and generated owner: $relative" }
    if ($relative -match '^assets\\[^\\]+\\(?:models|blockstates|atlases)\\.*\.json$') { throw "Manual model/state/atlas remains: $relative" }
}
function ReadZip($entry) {
    if (!$entry) { throw 'Missing model/atlas resource' }
    $reader=[IO.StreamReader]::new($entry.Open())
    try { return $parser.DeserializeObject($reader.ReadToEnd()) } finally { $reader.Dispose() }
}
function Canonical($value) {
    if ($value -is [Collections.IDictionary]) {
        return '{'+(@(foreach($key in ($value.Keys | Sort-Object)) {
            $child=if ($key -in @('multipart','AND','OR')) {
                $parts=@(foreach($part in $value[$key]) { Canonical $part })
                '['+(($parts | Sort-Object) -join ',')+']'
            } else { Canonical $value[$key] }
            $parser.Serialize($key)+':'+$child
        }) -join ',')+'}'
    }
    if ($value -is [Array]) { return '['+(@(foreach($child in $value) { Canonical $child }) -join ',')+']' }
    if ($value -is [string] -and $value.StartsWith('block/')) { $value='minecraft:'+$value }
    if ($value -is [ValueType] -and $value -isnot [bool]) { $value=[double]$value }
    return $parser.Serialize($value)
}
function GeneratedJson($path) {
    $file=Join-Path $generated $path
    if (!(Test-Path -LiteralPath $file)) { throw "Missing generated asset: $path" }
    return $parser.DeserializeObject([IO.File]::ReadAllText($file))
}
$vanilla=[IO.Compression.ZipFile]::OpenRead("$env:USERPROFILE/.gradle/caches/fabric-loom/1.21.1/minecraft-client.jar")
try {
    $woods=@('acacia','bamboo','birch','cherry','crimson','dark_oak','jungle','mangrove','spruce','warped')
    $checked=0
    foreach($wood in $woods) {
        $prefix="assets/variantvanillablocks/"
        $name="${wood}_chiseled_bookshelf"
        $paths=@('blockstates/chiseled_bookshelf.json','models/item/chiseled_bookshelf.json')
        $paths+=@($vanilla.Entries | Where-Object {$_.FullName -match '^assets/minecraft/models/block/chiseled_bookshelf(?:_.+)?\.json$'} | ForEach-Object {$_.FullName.Substring(17)})
        foreach($path in $paths) {
            $entry=$vanilla.GetEntry("assets/minecraft/$path")
            $reader=[IO.StreamReader]::new($entry.Open())
            try { $expected=$reader.ReadToEnd() } finally { $reader.Dispose() }
            $expected=$expected.Replace('minecraft:block/chiseled_bookshelf',"variantvanillablocks:block/$name").Replace('"block/chiseled_bookshelf',('"variantvanillablocks:block/'+$name))
            $target=$path.Replace('chiseled_bookshelf', $name)
            $actual=GeneratedJson ($prefix+$target)
            if ((Canonical $actual) -ne (Canonical ($parser.DeserializeObject($expected)))) { throw "Generated bookshelf differs from vanilla: $target" }
            $checked++
        }
        $state=GeneratedJson ($prefix+"blockstates/$name.json")
        if ($state.multipart.Count -ne 52) { throw "Expected all four facings and six occupied/empty slot pairs: $name" }
    }
    if ($checked -ne 160) { throw "Expected 160 bookshelf resources, got $checked" }
    foreach($wood in (@($woods | Where-Object { $_ -ne 'dark_oak' }) + @('oak'))) {
        $leg=switch($wood) { 'crimson' {'crimson_stem'} 'warped' {'warped_stem'} 'bamboo' {'bamboo_block'} default {"${wood}_log"} }
        $model=GeneratedJson "assets/variantvanillablocks/models/block/${wood}_grindstone.json"
        if($model.textures.leg -ne "minecraft:block/$leg" -or !$vanilla.GetEntry("assets/minecraft/textures/block/$leg.png")){throw "Grindstone uses the wrong log/stem: $wood"}
        foreach($face in @('round','side')) {
            if($model.textures[$face] -ne "minecraft:block/grindstone_$face"){throw "Grindstone wheel changed: $wood"}
        }
        if(Test-Path -LiteralPath (Join-Path $generated "assets/variantvanillablocks/textures/block/${wood}_grindstone_leg.png")){throw "Obsolete recolored log texture remains: $wood"}
    }
    foreach($kind in @('composter','grindstone','lectern')) {
        $expected=ReadZip ($vanilla.GetEntry("assets/minecraft/models/block/$kind.json"))
        [void]$expected.Remove('textures')
        $actual=GeneratedJson "assets/variantvanillablocks/models/block/variant$kind.json"
        if ((Canonical $actual) -ne (Canonical $expected)) { throw "Shared $kind geometry differs from vanilla" }
    }
    if ($Baseline) {
        $old=[IO.Compression.ZipFile]::OpenRead((Resolve-Path $Baseline))
        try {
            $count=0
            foreach($entry in $old.Entries) {
                if ($entry.FullName -notmatch '^assets/(minecraft/atlases/blocks|variantvanillablocks/(?:blockstates/[^/]*chiseled_bookshelf|models/(?:item/[^/]*chiseled_bookshelf|block/(?:[^/]*chiseled_bookshelf[^/]*|variant(?:chest|composter|grindstone|lectern)))))\.json$') { continue }
                if ((Canonical (ReadZip $entry)) -ne (Canonical (GeneratedJson $entry.FullName))) { throw "Migration changed existing resource: $($entry.FullName)" }
                $count++
            }
            if ($count -ne 165) { throw "Expected all 165 migrated assets in baseline, got $count" }
            Write-Output "All $count migrated JSON assets retain their previous geometry, UVs, rotations, conditions and atlas definition."
        } finally { $old.Dispose() }
    }
    if (Test-Path -LiteralPath $Jar) {
        $mod=[IO.Compression.ZipFile]::OpenRead((Resolve-Path $Jar))
        try {
            $files=Get-ChildItem (Join-Path $generated 'assets') -Recurse -File -Filter '*.json'
            foreach($file in $files) {
                $path=$file.FullName.Substring($generated.Length+1).Replace('\','/')
                $entry=$mod.GetEntry($path)
                if (!$entry -or (Canonical (ReadZip $entry)) -ne (Canonical ($parser.DeserializeObject([IO.File]::ReadAllText($file.FullName))))) { throw "Generated asset missing or stale in jar: $path" }
            }
            Write-Output "Verified $($files.Count) generated JSON assets in the jar, including all bookshelf slot states and shared model templates."
        } finally { $mod.Dispose() }
    }
} finally { $vanilla.Dispose() }
