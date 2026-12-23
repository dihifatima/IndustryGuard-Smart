# Test de bout en bout : equipement + capteur -> import CSV -> analyse IA -> filtre
# Tous les appels passent par la gateway (port 9000).
param(
    [string]$ClientId,
    [string]$Username,
    [string]$Password,
    [string]$Token,
    [ValidateSet('cnn1d','tcn')][string]$Model = 'tcn',
    [string]$Gateway = 'http://localhost:9000',
    [string]$Keycloak = 'http://localhost:8081'
)
$ErrorActionPreference = 'Stop'
$inv = [Globalization.CultureInfo]::InvariantCulture

if (-not $Token) {
    if (-not ($ClientId -and $Username -and $Password)) {
        throw 'Donnez -ClientId, -Username et -Password (ou -Token).'
    }
    $Token = (Invoke-RestMethod -Method Post `
        -Uri "$Keycloak/realms/industryguard-realm/protocol/openid-connect/token" `
        -Body @{ grant_type = 'password'; client_id = $ClientId; username = $Username; password = $Password }).access_token
}
$headers = @{ Authorization = "Bearer $Token" }
function Post-Json($url, $body) {
    Invoke-RestMethod -Method Post -Uri $url -Headers $headers -ContentType 'application/json' `
        -Body ($body | ConvertTo-Json -Depth 6)
}

# 1. Equipement avec son capteur (codes uniques a chaque execution)
$id = Get-Date -Format 'MMddHHmmss'
Write-Host '1. Creation de l equipement'
$eq = Post-Json "$Gateway/api/equipment" @{
    code = "EQ-$id"; name = "Moteur de test $id"; type = 'MOTOR'
    sensors = @(@{ code = "VIB-$id"; sensorType = 'VIBRATION'; samplingRateHz = 12000; unit = 'g'; active = $true })
}
$sensor = @($eq.sensors)[0]

# 2. et 3. Import puis analyse de chaque signal
$cases = @(
    @{ name = 'normal'; file = 'signal_normal.txt'; minutesAgo = 10; expected = $false },
    @{ name = 'defaut'; file = 'signal_defaut.txt'; minutesAgo = 5;  expected = $true }
)
foreach ($c in $cases) {
    $values = (Get-Content (Join-Path $PSScriptRoot $c.file) -Raw).Trim().Split(',')
    $start = (Get-Date).ToUniversalTime().AddMinutes(-$c.minutesAgo)
    $lines = New-Object System.Collections.Generic.List[string]
    $lines.Add("timestamp,$($sensor.code)")
    for ($i = 0; $i -lt $values.Count; $i++) {
        $t = $start.AddMilliseconds($i).ToString("yyyy-MM-ddTHH:mm:ss.fffZ", $inv)
        $lines.Add("$t,$($values[$i].Trim())")
    }
    $csv = Join-Path $PSScriptRoot "$($c.name).csv"
    [IO.File]::WriteAllLines($csv, $lines)

    Write-Host "2. Import de $($c.name).csv ($($values.Count) mesures)"
    $curl = if ($env:OS -eq 'Windows_NT') { 'curl.exe' } else { 'curl' }
    $raw = & $curl -sS --fail-with-body -X POST "$Gateway/api/telemetry/import" `
        -H "Authorization: Bearer $Token" -F "file=@$csv" -F "equipmentId=$($eq.id)"
    if ($LASTEXITCODE -ne 0) { throw "Import refuse : $raw" }
    $batchId = ($raw | ConvertFrom-Json).batchId

    $tries = 0
    do {
        Start-Sleep -Seconds 1
        $batch = Invoke-RestMethod -Uri "$Gateway/api/telemetry/batches/$batchId" -Headers $headers
        $tries++
    } while ($batch.status -eq 'IN_PROGRESS' -and $tries -lt 60)
    Write-Host "   statut=$($batch.status) lignes=$($batch.rowCount) rejetees=$($batch.rejectedRows)"
    if ($batch.status -notlike 'COMPLETED*') { throw "Import non termine : $($batch.errorMessage)" }

    Write-Host "3. Analyse avec $Model"
    $a = Post-Json "$Gateway/api/anomalies/analyze" @{
        equipmentId = $eq.id; equipmentCode = $eq.code; equipmentName = $eq.name
        sensorId = $sensor.id; sensorCode = $sensor.code
        dataset = 'cwru_p2'; model = $Model; batchId = $batchId
    }
    $ok = if ($a.anomaly -eq $c.expected) { 'OK' } else { 'INATTENDU' }
    Write-Host "   [$ok] anomaly=$($a.anomaly) type=$($a.anomalyType) severite=$($a.severity) score=$($a.combinedScore) (cnn=$($a.cnnPrediction), tcn=$($a.tcnPrediction))"
}

# 4. Filtres
Write-Host '4. Filtres'
foreach ($flag in 'true', 'false') {
    $page = Invoke-RestMethod -Uri "$Gateway/api/anomalies?equipmentId=$($eq.id)&anomaly=$flag" -Headers $headers
    Write-Host "   anomaly=$flag : $(@($page.content).Count) resultat(s)"
}
