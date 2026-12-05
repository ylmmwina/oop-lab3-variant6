# Creates a real Git history grouped by project components using your configured Git identity.
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (Test-Path '.git') { throw 'Git repository already exists. Nothing was changed.' }
if (-not (Get-Command git -ErrorAction SilentlyContinue)) { throw 'Install Git for Windows first.' }
$name = ([string](git config user.name)).Trim()
$email = ([string](git config user.email)).Trim()
if (-not $name -or -not $email) {
    throw 'Set your Git identity first: git config --global user.name "Your Name" and git config --global user.email "your@email.com"'
}
& git init -b main
if ($LASTEXITCODE -ne 0) { throw 'Could not initialize Git repository.' }
function Add-Commit($message, [string[]]$paths) {
    foreach ($path in $paths) {
        & git add -- $path
        if ($LASTEXITCODE -ne 0) { throw "Cannot stage changes: $message ($path)" }
    }
    & git commit -m $message
    if ($LASTEXITCODE -ne 0) { throw "Could not commit: $message" }
}
$buildPaths = @('.gitignore', 'settings.gradle', 'build.gradle', 'gradle.properties',
    'app/build.gradle', 'app/src/main/AndroidManifest.xml', 'gradle/wrapper/gradle-wrapper.properties',
    'gradlew', 'gradlew.bat', 'prepare-windows.bat', 'prepare-windows.ps1')
if (Test-Path 'gradle/wrapper/gradle-wrapper.jar') { $buildPaths += 'gradle/wrapper/gradle-wrapper.jar' }
Add-Commit 'chore: configure Android Java project and Gradle' $buildPaths
Add-Commit 'feat: implement unique Sudoku generator and game logic' @('app/src/main/java/com/example/sudokulab3/model')
Add-Commit 'feat: build interactive Sudoku screen and controls' @(
    'app/src/main/java/com/example/sudokulab3/MainActivity.java',
    'app/src/main/java/com/example/sudokulab3/ui',
    'app/src/main/res/values', 'app/src/main/res/layout',
    'app/src/main/res/drawable', 'app/src/main/res/mipmap-anydpi-v26')
Add-Commit 'feat: add language switching and translations' @(
    'app/src/main/java/com/example/sudokulab3/util/LocaleHelper.java',
    'app/src/main/res/values-uk', 'app/src/main/res/values-sk', 'app/src/main/res/values-ru')
Add-Commit 'feat: add logging and persistent game state' @(
    'app/src/main/java/com/example/sudokulab3/util/AppLogger.java',
    'app/src/main/java/com/example/sudokulab3/util/GameStorage.java')
Add-Commit 'test: cover Sudoku generation validation and hints' @('app/src/test')
Add-Commit 'docs: add setup and GitHub instructions' @('README.md','prepare-git-windows.ps1','prepare-git-windows.bat')
Write-Host 'Git history created with 7 logical commits.' -ForegroundColor Green
Write-Host 'Now create an empty repository on GitHub and run git remote add origin <URL>, then git push -u origin main.'
