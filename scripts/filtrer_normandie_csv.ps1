# Filtrer les CSV exportés pour ne garder que la Normandie (14, 27, 50, 61, 76).
# Usage :
#   pwsh scripts/filtrer_normandie_csv.ps1 -InputDir export_donnees -OutputDir export_donnees\filtre_normandie
param(
    [string]$InputDir = "export_donnees",
    [string]$OutputDir = "export_donnees\filtre_normandie"
)

$departements = @('14','27','50','61','76')

if (-not (Test-Path $OutputDir)) {
    New-Item -ItemType Directory -Path $OutputDir | Out-Null
}

function Get-CodePostal {
    param([string]$Adresse)
    $m = [regex]::Match($Adresse, '\b(\d{5})\b')
    if ($m.Success) { return $m.Groups[1].Value }
    return $null
}

# 1) Centres
$centresPath = Join-Path $InputDir "centres_formation.csv"
$centres = Import-Csv $centresPath
$centresKeep = @()
foreach ($c in $centres) {
    $cp = Get-CodePostal $c.adresse
    $dep = if ($cp) { $cp.Substring(0,2) } else { "" }
    if ($departements -contains $dep) {
        $centresKeep += $c
    }
}
$centresKeepPath = Join-Path $OutputDir "centres_formation_normandie.csv"
$centresKeep | Export-Csv $centresKeepPath -NoTypeInformation

# 2) Formations (filtrer sur centre_id conservé)
$centreIds = $centresKeep.id
$formationsPath = Join-Path $InputDir "formations.csv"
$formations = Import-Csv $formationsPath
$formationsKeep = $formations | Where-Object { $centreIds -contains $_.centre_id }
$formationsKeepPath = Join-Path $OutputDir "formations_normandie.csv"
$formationsKeep | Export-Csv $formationsKeepPath -NoTypeInformation

# 3) Aides mobilité : déjà ciblées Normandie, on recopie simplement
$aidesPath = Join-Path $InputDir "aides_mobilite.csv"
if (Test-Path $aidesPath) {
    $aides = Import-Csv $aidesPath
    $aidesPathOut = Join-Path $OutputDir "aides_mobilite_normandie.csv"
    $aides | Export-Csv $aidesPathOut -NoTypeInformation
}

Write-Host "Centres conservés : $($centresKeep.Count) / $($centres.Count)"
Write-Host "Formations conservées : $($formationsKeep.Count) / $($formations.Count)"
Write-Host "Exports écrits dans : $OutputDir"

