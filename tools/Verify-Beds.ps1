param([string]$Jar="$PSScriptRoot/../build/libs/variantvanillablocks-2.1.jar")
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
Add-Type -AssemblyName System.Web.Extensions
$parser=New-Object System.Web.Script.Serialization.JavaScriptSerializer
$zip=[IO.Compression.ZipFile]::OpenRead((Resolve-Path $Jar))
$colors=@('white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black')
$woods=@('acacia','bamboo','birch','cherry','crimson','dark_oak','jungle','mangrove','spruce','warped')
function Json($path) {
    $entry=$zip.GetEntry($path);if(!$entry){throw "Missing bed resource $path"}
    $reader=New-Object IO.StreamReader($entry.Open());try{return $parser.DeserializeObject($reader.ReadToEnd())}finally{$reader.Dispose()}
}
try {
    $blockTag=Json 'data/minecraft/tags/block/beds.json'
    $itemTag=Json 'data/minecraft/tags/item/beds.json'
    $ownBlockTag=Json 'data/variantvanillablocks/tags/block/beds.json'
    $ownItemTag=Json 'data/variantvanillablocks/tags/item/beds.json'
    $language=Json 'assets/variantvanillablocks/lang/en_us.json'
    foreach($wood in $woods) {
        $group=Json "data/variantvanillablocks/tags/item/${wood}_beds.json"
        if($group.values.Count -ne 16){throw "Incomplete wood bed group $wood"}
        foreach($color in $colors) {
            $name="${wood}_${color}_bed";$id="variantvanillablocks:$name"
            foreach($tag in @($blockTag,$itemTag,$ownBlockTag,$ownItemTag,$group)){if($tag.values -notcontains $id){throw "Missing bed tag member $id"}}
            if(!$language.ContainsKey("block.variantvanillablocks.$name")){throw "Missing bed translation $name"}
            $state=Json "assets/variantvanillablocks/blockstates/$name.json"
            if($state.variants[''].model -ne "variantvanillablocks:block/$name"){throw "Invalid bed blockstate $name"}
            $block=Json "assets/variantvanillablocks/models/block/$name.json"
            if(($block.parent -and $block.parent -notin @('builtin/entity','minecraft:builtin/entity')) -or $block.textures.particle -ne "minecraft:block/${wood}_planks"){throw "Invalid bed block model $name"}
            $item=Json "assets/variantvanillablocks/models/item/$name.json"
            if($item.parent -ne 'minecraft:item/template_bed' -or $item.textures.particle -ne "minecraft:block/${color}_wool"){throw "Invalid bed item model $name"}
            if(!$zip.GetEntry("assets/variantvanillablocks/textures/entity/bed/${wood}_$color.png")){throw "Missing bed skin $name"}
            $loot=Json "data/variantvanillablocks/loot_table/blocks/$name.json"
            $drop=$loot.pools[0].entries[0]
            if($drop.name -ne $id -or $drop.conditions[0].properties.part -ne 'head'){throw "Bed loot must drop one matching item from the head: $name"}
            $craft=Json "data/variantvanillablocks/recipe/$name.json"
            if($craft.result.id -ne $id -or $craft.key.W.item -ne "minecraft:${color}_wool" -or $craft.key.P.item -ne "minecraft:${wood}_planks"){throw "Invalid bed ingredients $name"}
            $dye=Json "data/variantvanillablocks/recipe/${name}_from_dye.json"
            if($dye.result.id -ne $id -or $dye.ingredients[0].Count -ne 15 -or $dye.ingredients[1].item -ne "minecraft:${color}_dye"){throw "Invalid bed dye recipe $name"}
            foreach($input in $dye.ingredients[0]){if($input.item -notlike "variantvanillablocks:${wood}_*_bed" -or $input.item -eq $id){throw "Dyeing changes wood or wastes dye: $name"}}
            foreach($suffix in @('','_from_dye')) {
                $unlock=Json "data/variantvanillablocks/advancement/recipes/decorations/$name$suffix.json"
                if($unlock.rewards.recipes -notcontains "$id$suffix"){throw "Missing bed recipe reward $name$suffix"}
            }
        }
    }
    foreach($color in $colors) {
        $convert=Json "data/variantvanillablocks/recipe/${color}_bed.json"
        if($convert.result.id -ne "minecraft:${color}_bed" -or $convert.ingredients[0].Count -ne 10){throw "Conversion loses wool color $color"}
        foreach($ingredient in $convert.ingredients[0]){if($ingredient.item -notlike "variantvanillablocks:*_${color}_bed"){throw "Conversion mixes colors: $color"}}
        $null=Json "data/variantvanillablocks/advancement/recipes/decorations/${color}_bed.json"
        if($zip.GetEntry("assets/variantvanillablocks/blockstates/oak_${color}_bed.json")){throw 'Oak must remain a vanilla bed'}
        foreach($tag in @($ownBlockTag,$ownItemTag)){if($tag.values -notcontains "minecraft:${color}_bed"){throw 'Missing vanilla oak bed in combined group'}}
    }
    if(@($zip.Entries | Where-Object {$_.FullName -match 'GameTests.class$'}).Count){throw 'Test classes leaked into release jar'}
    Write-Output 'Verified 160 beds: models, skins, all bed tags, head-only loot, translations, 336 recipes/advancements, dye color/wood preservation and vanilla oak beds.'
}finally{$zip.Dispose()}
