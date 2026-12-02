param([string]$Jar = (& "$PSScriptRoot/Get-ModJar.ps1"))
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
Add-Type -AssemblyName System.Web.Extensions
$parser=New-Object System.Web.Script.Serialization.JavaScriptSerializer
$zip=[IO.Compression.ZipFile]::OpenRead((Resolve-Path $Jar))
$mc=[IO.Compression.ZipFile]::OpenRead("$env:USERPROFILE/.gradle/caches/fabric-loom/1.21.1/minecraft-client.jar")
function ReadZip($entry) { $r=New-Object IO.StreamReader($entry.Open()); try {$r.ReadToEnd()} finally {$r.Dispose()} }
$count=0
$translations=$parser.DeserializeObject((ReadZip $zip.GetEntry('assets/variantvanillablocks/lang/en_us.json')))
$translatedTags=0
foreach ($entry in $zip.Entries) {
    if ($entry.FullName -match '^data/variantvanillablocks/tags/item/(.+)\.json$') {
        $key='tag.item.variantvanillablocks.'+$Matches[1].Replace('/','.')
        if (!$translations.ContainsKey($key)) { throw "Untranslated item tag: $key" }
        $translatedTags++
    }
    if ($entry.FullName -match '^data/c/tags/(block|item)/(workbench|wooden_barrels|wooden_chests)\.json$') {
        throw "Legacy convention tag packaged: $($entry.FullName)"
    }
}
Write-Output "Verified translations for all $translatedTags VVB item tags and removal of legacy convention tags."
if (@($zip.Entries | Group-Object FullName | Where-Object Count -gt 1).Count) { throw 'Duplicate jar resource paths' }
if (@($zip.Entries | Where-Object {$_.FullName -like '.cache/*'}).Count) { throw 'Datagen cache was packaged in the mod jar' }
if (@($zip.Entries | Where-Object {$_.FullName -match '^assets/minecraft/textures/(block|entity|item)/.*\.png$'}).Count) { throw 'Mod overrides a vanilla gameplay texture' }
$atlas=$parser.DeserializeObject((ReadZip $zip.GetEntry('assets/minecraft/atlases/blocks.json')))
if ($atlas.sources.Count -ne 11) { throw 'Expected only eleven VVB chest item sprites in the block atlas' }
$seenSprites=@{}
foreach ($source in $atlas.sources) {
    if ($source.type -ne 'minecraft:single' -or $source.resource -notmatch '^variantvanillablocks:entity/chest/([a-z_]+_chest)$') { throw 'Chest item atlas imports unrelated textures' }
    $chestName=$Matches[1]
    if ($source.sprite -ne "variantvanillablocks:chest/$chestName" -or $seenSprites.ContainsKey($source.sprite)) { throw 'Incorrect or duplicate chest item sprite' }
    $seenSprites[$source.sprite]=$true
    if (!$zip.GetEntry("assets/variantvanillablocks/textures/entity/chest/$chestName.png")) { throw 'Missing chest item atlas texture' }
}
foreach($entry in $zip.Entries | Where-Object {$_.FullName.EndsWith('.json')}) { $null=$parser.DeserializeObject((ReadZip $entry)); $count++ }
foreach($wood in @('spruce','birch','jungle','acacia','dark_oak','mangrove','cherry','bamboo','crimson','warped')) {
    $head=$zip.GetEntry("assets/variantvanillablocks/blockstates/${wood}_piston_head.json")
    if(!$head){throw "Missing $wood head blockstates"}
    $states=$parser.DeserializeObject((ReadZip $head)).variants
    if($states.Count -ne 24){throw "Incomplete piston head orientations for $wood"}
    foreach($state in $states.Values){if($state.model -notlike "variantvanillablocks:block/${wood}_piston_head*"){throw "Wrong wood on $wood head"}}
    if($zip.GetEntry("assets/variantvanillablocks/models/item/${wood}_piston_head.json")){throw 'Internal piston head has an item model'}
    foreach($kind in @('loom','crafter','piston','sticky_piston')) {
        $category=if($kind -eq 'loom'){'decorations'}else{'redstone'}
        $advancement="data/variantvanillablocks/advancement/recipes/$category/${wood}_$kind.json"
        $unlock=$zip.GetEntry($advancement)
        if(!$unlock) { throw "Missing recipe advancement $advancement" }
        $unlockJson=$parser.DeserializeObject((ReadZip $unlock))
        if($unlockJson.rewards.recipes -notcontains "variantvanillablocks:${wood}_$kind") { throw "Incorrect unlock reward: $advancement" }
        foreach($registry in @('block','item')) {
            $tag="data/variantvanillablocks/tags/$registry/${kind}s.json"
            $tagEntry=$zip.GetEntry($tag)
            if(!$tagEntry) { throw "Missing tag $tag" }
            $tagJson=$parser.DeserializeObject((ReadZip $tagEntry))
            if($tagJson.values -notcontains "variantvanillablocks:${wood}_$kind" -or $tagJson.values -notcontains "minecraft:$kind") { throw "Incomplete tag $tag" }
        }
        foreach($path in @("assets/variantvanillablocks/blockstates/${wood}_$kind.json", "assets/variantvanillablocks/models/item/${wood}_$kind.json", "data/variantvanillablocks/recipe/${wood}_$kind.json", "data/variantvanillablocks/loot_table/blocks/${wood}_$kind.json")) {
            if(!$zip.GetEntry($path)) { throw "Missing $path" }
        }
    }
}
foreach($entry in $zip.Entries | Where-Object {$_.FullName -like 'assets/variantvanillablocks/models/*'}) {
    foreach($match in [regex]::Matches((ReadZip $entry),'"(?:variantvanillablocks|minecraft):block/[^" ]+"')) {
        $id=$match.Value.Trim('"').Split(':'); $path="assets/$($id[0])/textures/$($id[1]).png"
        $model="assets/$($id[0])/models/$($id[1]).json"
        if(!$zip.GetEntry($path) -and !$zip.GetEntry($model) -and !$mc.GetEntry($path) -and !$mc.GetEntry($model)) { throw "Unresolved $($match.Value) in $($entry.FullName)" }
    }
}
# Generated block artwork may replace hand-authored PNGs. Branding stays in resources.
foreach ($tab in @('blocks', 'beds')) {
    $texture="textures/gui/container/creative_inventory/tab_variantvanilla$tab.png"
    if (!$zip.GetEntry("assets/variantvanillablocks/$texture")) { throw "Missing creative tab artwork: $tab" }
    if ($zip.GetEntry("assets/minecraft/$texture")) { throw "Creative tab artwork remains in the minecraft namespace: $tab" }
}
$retiredTextures=@('blackstone_grindstone_round','blackstone_grindstone_side','smithing_table_top')
$assets=git ls-files --cached --others --exclude-standard '*.png'
foreach($file in $assets) {
    if($file -notmatch '^src/main/(resources|generated)/(.+)$') {continue}
    $relative=$Matches[2]
    # Resolve tracked branding paths during a namespace move before the rename is committed.
    if (!(Test-Path -LiteralPath $file) -and $relative -match '^assets/minecraft/(textures/gui/container/creative_inventory/tab_variantvanilla(?:blocks|beds)\.png)$') {
        $relative="assets/variantvanillablocks/$($Matches[1])"
    }
    $retired=$retiredTextures | Where-Object { $relative -eq "assets/variantvanillablocks/textures/block/$_.png" }
    if($retired -and !(Test-Path -LiteralPath $file)) {
        if($zip.GetEntry($relative)){throw "Unused legacy texture is still packaged: $relative"}
        foreach($json in $zip.Entries | Where-Object {$_.FullName.EndsWith('.json')}) {
            if((ReadZip $json).Contains("variantvanillablocks:block/$retired")){throw "Removed texture is still referenced: $relative"}
        }
        continue
    }
    if($relative -like 'assets/minecraft/textures/block/*' -and !(Test-Path -LiteralPath $file)) {
        if(!$mc.GetEntry($relative) -or $zip.GetEntry($relative)){throw "Vanilla texture override was not removed: $relative"}
        continue
    }
    $disk=$file
    if(!(Test-Path -LiteralPath $disk)){$disk=Join-Path "$PSScriptRoot/../src/main/resources" $relative}
    if(!(Test-Path -LiteralPath $disk)){$disk=Join-Path "$PSScriptRoot/../src/main/generated" $relative}
    if(!(Test-Path -LiteralPath $disk)){throw "Missing replacement for $file"}
    $entry=$zip.GetEntry($relative); if(!$entry) {throw "Missing packaged asset $file"}
    $memory=New-Object IO.MemoryStream; $stream=$entry.Open(); $stream.CopyTo($memory); $stream.Dispose()
    $hash=[Security.Cryptography.SHA256]::Create()
    $packed=[Convert]::ToBase64String($hash.ComputeHash($memory.ToArray()))
    $original=[Convert]::ToBase64String($hash.ComputeHash([IO.File]::ReadAllBytes((Resolve-Path $disk))))
    $memory.Dispose(); $hash.Dispose()
    if($packed -ne $original) {throw "Asset changed in jar: $file"}
}
$zip.Dispose(); $mc.Dispose()
Write-Output "Validated $count JSON files, block resource sets, recipe advancements, tags, model references, generated artwork and original branding assets."
