Set-Location $PSScriptRoot

New-Item -ItemType Directory -Force build | Out-Null
Get-ChildItem build -Filter *.class -File -ErrorAction SilentlyContinue |
    Remove-Item -Force

javac -d build src\*.java
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$validTests = @(
    "valid_story",
    "test_precedence",
    "test_scopes",
    "shadow_bare"
)

$invalidTests = @(
    "err_lexical",
    "err_syntax",
    "err_semantic",
    "err_overflow",
    "err_collision",
    "err_repeat",
    "err_division",
    "err_braces",
    "err_scope",
    "err_suggest",
    "empty"
)

$failed = 0
foreach ($name in $validTests) {
    $resultFile = Join-Path $PSScriptRoot "test-results\$name.txt"
    $stdoutFile = Join-Path $PSScriptRoot "test-results\$name.stdout.tmp"
    $stderrFile = Join-Path $PSScriptRoot "test-results\$name.stderr.tmp"
    $process = Start-Process -FilePath "java" -ArgumentList @(
        "-cp", "build", "Main", "tests\$name.cs"
    ) -RedirectStandardOutput $stdoutFile -RedirectStandardError $stderrFile `
      -NoNewWindow -Wait -PassThru
    $output = (Get-Content -Raw $stdoutFile) + (Get-Content -Raw $stderrFile)
    [System.IO.File]::WriteAllText($resultFile, $output,
        [System.Text.UTF8Encoding]::new($false))
    Remove-Item $stdoutFile, $stderrFile -Force
    if ($process.ExitCode -ne 0) {
        Write-Host "FAIL: valid test $name" -ForegroundColor Red
        $failed++
    } else {
        Write-Host "PASS: valid test $name" -ForegroundColor Green
    }
}

foreach ($name in $invalidTests) {
    $resultFile = Join-Path $PSScriptRoot "test-results\$name.txt"
    $stdoutFile = Join-Path $PSScriptRoot "test-results\$name.stdout.tmp"
    $stderrFile = Join-Path $PSScriptRoot "test-results\$name.stderr.tmp"
    $process = Start-Process -FilePath "java" -ArgumentList @(
        "-cp", "build", "Main", "tests\$name.cs"
    ) -RedirectStandardOutput $stdoutFile -RedirectStandardError $stderrFile `
      -NoNewWindow -Wait -PassThru
    $output = (Get-Content -Raw $stdoutFile) + (Get-Content -Raw $stderrFile)
    [System.IO.File]::WriteAllText($resultFile, $output,
        [System.Text.UTF8Encoding]::new($false))
    Remove-Item $stdoutFile, $stderrFile -Force
    if ($process.ExitCode -eq 0) {
        Write-Host "FAIL: invalid test $name was accepted" -ForegroundColor Red
        $failed++
    } else {
        Write-Host "PASS: invalid test $name rejected" -ForegroundColor Green
    }
}

if ($failed -ne 0) { exit 1 }

$summary = @(
    "ChristScript Compiler Test Summary",
    "Valid tests: $($validTests.Count)",
    "Invalid tests: $($invalidTests.Count)",
    "Result: PASS"
)
[System.IO.File]::WriteAllLines((Join-Path $PSScriptRoot "test-results\summary.txt"), $summary,
    [System.Text.UTF8Encoding]::new($false))
