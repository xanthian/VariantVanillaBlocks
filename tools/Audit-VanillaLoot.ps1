param([string]$Jar="$PSScriptRoot/../build/libs/variantvanillablocks-2.1.jar")
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
Add-Type -AssemblyName System.Web.Extensions
$parser=New-Object System.Web.Script.Serialization.JavaScriptSerializer
function ReadJson($entry) {
    if (!$entry) { throw 'Missing loot table' }
    $reader=[IO.StreamReader]::new($entry.Open())
    try { return $parser.DeserializeObject($reader.ReadToEnd()) } finally { $reader.Dispose() }
}
function Canonical($value) {
    if ($value -is [Collections.IDictionary]) {
        $parts=@(foreach($key in ($value.Keys | Sort-Object)) { $parser.Serialize($key)+':'+(Canonical $value[$key]) })
        return '{'+($parts -join ',')+'}'
    }
    if ($value -is [Array]) { return '['+(@(foreach($child in $value) { Canonical $child }) -join ',')+']' }
    return $parser.Serialize($value)
}
$vanilla=[IO.Compression.ZipFile]::OpenRead("$env:USERPROFILE/.gradle/caches/fabric-loom/1.21.1/minecraft-client.jar")
$mod=[IO.Compression.ZipFile]::OpenRead((Resolve-Path $Jar))
$count=0
try {
    foreach($entry in $mod.Entries) {
        if ($entry.FullName -notmatch '^data/variantvanillablocks/loot_table/blocks/((?:dark_oak|oak|spruce|birch|jungle|acacia|mangrove|cherry|bamboo|crimson|warped)_(.+))\.json$') { continue }
        $name=$Matches[1]; $base=$Matches[2]
        $expected=ReadJson ($vanilla.GetEntry("data/minecraft/loot_table/blocks/$base.json"))
        [void]$expected.Remove('random_sequence')
        $actual=ReadJson $entry
        $normalized=(Canonical $actual).Replace("variantvanillablocks:$name", "minecraft:$base")
        if ($normalized -ne (Canonical $expected)) { throw "Loot differs from vanilla: $name (including Silk Touch, components and explosion rules)" }
        $count++
    }
    if ($count -ne 353) { throw "Expected 353 loot tables (193 furniture and 160 beds), got $count" }
    Write-Output "Verified $count vanilla loot tables: Silk Touch, counts, components, block-state conditions and explosion rules match."
} finally { $mod.Dispose(); $vanilla.Dispose() }
