Set-Location $PSScriptRoot

New-Item -ItemType Directory -Force build | Out-Null
Get-ChildItem build -Filter *.class -File -ErrorAction SilentlyContinue |
    Remove-Item -Force

javac -d build (Get-ChildItem src -Filter *.java).FullName
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$validTests = @(
    "valid_story",
    "test_precedence",
    "test_scopes",
    "shadow_bare",
    "test_runtime"
)

$invalidTests = @(
    "err_lexical",
    "err_bad_int",
    "err_syntax",
    "err_recovery",
    "err_elseif",
    "err_nested_scene",
    "err_block_semi",
    "err_late_global",
    "err_braces",
    "empty",
    "err_semantic",
    "err_scope",
    "err_names",
    "err_collision",
    "err_overflow",
    "err_division",
    "err_repeat",
    "err_suggest",
    "err_missing_at",
    "err_unclosed_scene",
    "err_missing_brace"
)

# Runs one program, saves all of its output and returns the exit code and output lines.
function Invoke-Test($name) {
    $lines = @(& java -cp build Main --tokens --ast --symbols --annotated --ir "tests/$name.cs" 2>&1 | ForEach-Object { "$_" })
    $code = $LASTEXITCODE
    [System.IO.File]::WriteAllLines("$PSScriptRoot/test-results/$name.txt", [string[]]$lines)
    return @{ Code = $code; Lines = $lines }
}

$failed = 0
foreach ($name in $validTests) {
    $run = Invoke-Test $name
    if ($run.Code -ne 0) {
        Write-Host "FAIL: valid test $name" -ForegroundColor Red
        $failed++
    } else {
        Write-Host "PASS: valid test $name" -ForegroundColor Green
    }
}

# An invalid test passes only if it is rejected with exactly the expected diagnostics,
# so a crash does not count as a pass.
foreach ($name in $invalidTests) {
    $run = Invoke-Test $name
    $actual = @($run.Lines | Where-Object { $_ -match '^\[\w+ ERROR\]' }) -join "`n"
    $expected = @(Get-Content "tests/expected/$name.txt") -join "`n"
    if ($run.Code -eq 1 -and $actual -ceq $expected) {
        Write-Host "PASS: invalid test $name rejected with the expected errors" -ForegroundColor Green
    } else {
        Write-Host "FAIL: invalid test $name (exit code $($run.Code))" -ForegroundColor Red
        $failed++
    }
}

if ($failed -ne 0) { exit 1 }

$summary = @(
    "ChristScript Compiler Test Summary",
    "Valid tests: $($validTests.Count)",
    "Invalid tests: $($invalidTests.Count)",
    "Result: PASS"
)
[System.IO.File]::WriteAllLines("$PSScriptRoot/test-results/summary.txt", [string[]]$summary)
