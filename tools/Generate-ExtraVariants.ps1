# Legacy entry point. Texture generation now belongs to the Java datagen pipeline.
$ErrorActionPreference='Stop'
& "$PSScriptRoot/../gradlew.bat" runDatagen
if($LASTEXITCODE -ne 0){throw 'Texture/datagen generation failed'}
