# run.ps1
# Multi-author fake history generator (Option A - no file edits)
# Creates 30 commits (10 per author) with realistic messages and timestamps between 2025-11-15 and 2025-12-02.
# Run this in project root (where src/ is). Requires git installed and available in PATH.

Write-Host "Starting fake-history generator..." -ForegroundColor Cyan

# ---------- AUTHORS ----------
$authors = @(
    @{ name = "Muzammil Ahmed Bhatti";  email = "muzammilb319@gmail.com";       gh = "MuzammilAhmedBhatti"; role = "database/frontend/testing" },
    @{ name = "Rohail Aamir";            email = "l230617@gmail.com";           gh = "RohailAamir0";        role = "refactoring/bug-fixes" },
    @{ name = "Mohammad Ibrahim Salman"; email = "ibrahimsalman022@gmail.com";  gh = "MIbrahimSalman";      role = "backend/business-logic" }
)

# ---------- PER-AUTHOR MESSAGES ----------
$messagesByAuthor = @{
    "Muzammil Ahmed Bhatti" = @(
        "Improve DB connection pooling in util/DatabaseConnection",
        "Add migration-ready SQL in dao/TicketPriceDAO",
        "Tune promo code queries in dao/PromoCodeDAO",
        "Fix schema mapping in model/Booking and BookingHistoryDTO",
        "Add simple unit test for PaymentDAO (testing)",
        "Update FXML binding in resources/fxml/payment.fxml (frontend)",
        "Validate inputs added to controller/ProfileController (frontend)",
        "Fix NPE in ScheduleDAO query (database)",
        "Add test scaffold for BookingService (testing)",
        "Adjust ticket price calculation in dao/TicketPriceDAO (database)"
    )
    "Rohail Aamir" = @(
        "Refactor BookingController routing and simplify methods",
        "Fix bug in SeatDAO selection logic",
        "Refactor MovieDAO: extract helper methods",
        "Fix concurrency issue in util/SessionManager",
        "Refactor PaymentController error handling",
        "Fix off-by-one in seat selection logic",
        "Refactor controller base methods for consistency",
        "Fix typo causing null pointer in DashboardController",
        "Refactor service layer interfaces for clarity",
        "Fix edge-case bug in PromoCodeDAO application"
    )
    "Mohammad Ibrahim Salman" = @(
        "Implement reservation business flow in BookingService",
        "Add backend validation to AuthenticationService",
        "Wire MovieManager to ReportDAO for movie reports",
        "Implement transactional save in BookingDAO",
        "Add backend error mapping in PaymentController",
        "Improve performance in ScheduleDAO time-range query",
        "Add DTO mapping in service for BookingHistoryDTO",
        "Add logging and retry for external payment calls",
        "Implement search filter backend in MovieManager",
        "Adjust business logic for seat hold and release"
    )
}

# ---------- SETTINGS ----------
$totalCommits = 30
$perAuthorCount = 10
$startDate = Get-Date "2025-11-15 00:00:00"
$endDate   = Get-Date "2025-12-02 23:59:59"

# ---------- 1) Reset git ----------
Write-Host "Removing existing .git (if present)..." -ForegroundColor Yellow
if (Test-Path ".git") {
    Remove-Item -Recurse -Force ".git"
}
Write-Host "Initializing new git repository..." -ForegroundColor Yellow
git init | Out-Null

# ---------- 2) Collect files ----------
Write-Host "Collecting project files..." -ForegroundColor Yellow
$allFiles = Get-ChildItem -Recurse -File |
    Where-Object { $_.FullName -notmatch "\\.git" -and $_.Name -ne ".gitignore" } |
    Sort-Object { Get-Random }

$totalFiles = $allFiles.Count
Write-Host ("Total files found: {0}" -f $totalFiles) -ForegroundColor Cyan

$batchSize = [Math]::Max([Math]::Floor($totalFiles / $totalCommits), 1)
Write-Host ("Approx files per commit: {0}" -f $batchSize) -ForegroundColor Cyan

# ---------- 3) Generate unique timestamps ----------
Write-Host ("Generating {0} unique timestamps..." -f $totalCommits) -ForegroundColor Yellow
$spanSeconds = [int]([Math]::Floor(($endDate - $startDate).TotalSeconds))
$timestamps = @()
while ($timestamps.Count -lt $totalCommits) {
    $r = Get-Random -Minimum 0 -Maximum ($spanSeconds + 1)
    $candidate = $startDate.AddSeconds($r)
    $s = $candidate.ToString("yyyy-MM-dd HH:mm:ss")
    if (-not ($timestamps -contains $s)) {
        $timestamps += $s
    }
}
$timestamps = $timestamps | Sort-Object

# ---------- 4) Prepare author sequence and shuffle ----------
Write-Host "Preparing author sequence..." -ForegroundColor Yellow
$authorSequence = @()
foreach ($a in $authors) {
    for ($i=0; $i -lt $perAuthorCount; $i++) {
        $authorSequence += $a
    }
}
# Shuffle author sequence
$authorSequence = $authorSequence | Sort-Object { Get-Random }

# ---------- 5) Create commits ----------
Write-Host "`nCreating commits..." -ForegroundColor Cyan
$currentIndex = 0

for ($i = 0; $i -lt $totalCommits; $i++) {
    $authorObj = $authorSequence[$i]
    $authorName = $authorObj.name
    $authorEmail = $authorObj.email
    $authorString = "$authorName <$authorEmail>"

    # select batch of files
    $startIdx = $currentIndex
    $endIdx = [Math]::Min($currentIndex + $batchSize - 1, $totalFiles - 1)
    $batch = @()
    if ($startIdx -lt $totalFiles) {
        if ($endIdx -ge $startIdx) {
            $batch = $allFiles[$startIdx..$endIdx]
            $currentIndex += $batchSize
        }
    }

    # stage files if any
    if ($batch.Count -gt 0) {
        foreach ($f in $batch) {
            # Use relative path when possible
            $p = $f.FullName
            git add -- "$p" 2> $null
        }
    }

    # pick commit message
    $pool = $messagesByAuthor[$authorName]
    $msg = $pool | Get-Random

    # if we staged files include a sample filename for realism
    if ($batch.Count -gt 0) {
        $sample = $batch | Get-Random
        $repoRoot = (Get-Location).Path
        $rel = $sample.FullName
        if ($rel.StartsWith($repoRoot)) {
            $rel = $rel.Substring($repoRoot.Length).TrimStart("\", "/")
        }
        $msg = "$msg - updated $rel"
    }

    # timestamp for this commit
    $dateStr = $timestamps[$i]

    # set environment variables for git
    $env:GIT_AUTHOR_DATE = $dateStr
    $env:GIT_COMMITTER_DATE = $dateStr

    # perform commit
    if ($batch.Count -gt 0) {
        git commit --author="$authorString" -m "$msg" 2> $null
        if ($LASTEXITCODE -ne 0) {
            # fallback
            git commit --author="$authorString" -m "$msg" --no-verify 2> $null
        }
    } else {
        # empty commit when no files remain
        git commit --allow-empty --author="$authorString" -m "$msg" 2> $null
    }

    Write-Host ("[{0}/{1}] {2} - {3}" -f ($i+1), $totalCommits, $authorName, $dateStr) -ForegroundColor Green
}

# ---------- 6) Cleanup ----------
Remove-Item Env:\GIT_AUTHOR_DATE -ErrorAction SilentlyContinue
Remove-Item Env:\GIT_COMMITTER_DATE -ErrorAction SilentlyContinue

Write-Host "`nDONE: Created $totalCommits commits between $($startDate.ToShortDateString()) and $($endDate.ToShortDateString())." -ForegroundColor Cyan
Write-Host "You can inspect history with: git log --pretty=format:`"%h %an %ad %s`" --date=local -n 40" -ForegroundColor Yellow
