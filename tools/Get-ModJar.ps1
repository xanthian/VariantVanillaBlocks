$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot -Parent
$properties=@{}
foreach($line in Get-Content -LiteralPath (Join-Path $root 'gradle.properties')) {
    if($line -match '^\s*(archives_base_name|mod_version)\s*=\s*(.+?)\s*$') {
        $properties[$Matches[1]]=$Matches[2]
    }
}
if(!$properties.archives_base_name -or !$properties.mod_version) {
    throw 'Missing archive name or mod version in gradle.properties'
}
Join-Path $root "build/libs/$($properties.archives_base_name)-$($properties.mod_version).jar"
