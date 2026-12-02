param([string]$Jar="$PSScriptRoot/../build/libs/variantvanillablocks-2.1.jar")
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
Add-Type -AssemblyName System.Web.Extensions
$parser=New-Object System.Web.Script.Serialization.JavaScriptSerializer
$vanilla=[IO.Compression.ZipFile]::OpenRead("$env:USERPROFILE/.gradle/caches/fabric-loom/1.21.1/minecraft-client.jar")
$mod=[IO.Compression.ZipFile]::OpenRead((Resolve-Path $Jar))
function AddTags($archive,$registry,$tags) {
    foreach($entry in $archive.Entries) {
        if($entry.FullName -notmatch "^data/([^/]+)/tags/$registry/(.+)\.json$"){continue}
        $id="$($Matches[1]):$($Matches[2])"
        $reader=New-Object IO.StreamReader($entry.Open())
        try {$data=$parser.DeserializeObject($reader.ReadToEnd())}finally{$reader.Dispose()}
        $values=@($data.values | ForEach-Object {if($_ -is [string]){$_}else{$_.id}})
        if($data.replace -or !$tags.ContainsKey($id)){$tags[$id]=$values}else{$tags[$id]=@($tags[$id])+$values}
    }
}
function Memberships($tags,$target) {
    $members=New-Object 'Collections.Generic.HashSet[string]'
    do {
        $added=$false
        foreach($id in $tags.Keys) {
            foreach($value in $tags[$id]) {
                if($value -eq $target -or ($value.StartsWith('#') -and $members.Contains($value.Substring(1)))) {
                    if($members.Add($id)){$added=$true}
                }
            }
        }
    }while($added)
    return @($members)
}
$checks=0
try {
    foreach($registry in @('block','item')) {
        $base=@{}; AddTags $vanilla $registry $base
        $combined=@{}; AddTags $vanilla $registry $combined; AddTags $mod $registry $combined
        $kinds=@('barrel','beehive','bookshelf','cartography_table','chest','chiseled_bookshelf','composter','crafting_table','fletching_table','grindstone','lectern','loom','crafter','piston','smithing_table','smoker','sticky_piston','note_block','jukebox','piston_head')
        $kinds+=@('white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black') | ForEach-Object {"${_}_bed"}
        foreach($kind in $kinds) {
            $expected=@(Memberships $base "minecraft:$kind")
            $miningPattern='^minecraft:(mineable/|needs_(stone|iron|diamond)_tool$|incorrect_for_.*_tool$)'
            $expectedMining=@($expected | Where-Object {$_ -match $miningPattern} | Sort-Object)
            if($registry -eq 'block') {
                $nativeMining=@((Memberships $combined "minecraft:$kind") | Where-Object {$_ -match $miningPattern} | Sort-Object)
                if(($expectedMining -join '|') -ne ($nativeMining -join '|')){throw "Mod changes vanilla mining tags for $kind"}
            }
            Write-Output "$registry $kind : $(@($expected | Sort-Object) -join ', ')"
            foreach($wood in @('oak','spruce','birch','jungle','acacia','dark_oak','mangrove','cherry','bamboo','crimson','warped')) {
                if(!$mod.GetEntry("assets/variantvanillablocks/blockstates/${wood}_$kind.json")){continue}
                $actual=@(Memberships $combined "variantvanillablocks:${wood}_$kind")
                if($registry -eq 'block') {
                    $actualMining=@($actual | Where-Object {$_ -match $miningPattern} | Sort-Object)
                    if(($expectedMining -join '|') -ne ($actualMining -join '|')){throw "Incorrect mining/tool-tier tags for ${wood}_$kind"}
                }
                foreach($tag in $expected) {
                    if($actual -notcontains $tag){throw "Missing $registry tag $tag for ${wood}_$kind"}
                    $checks++
                }
            }
        }
    }
    Write-Output "Passed $checks vanilla tag membership checks, including nested tags."
} finally {$mod.Dispose(); $vanilla.Dispose()}
