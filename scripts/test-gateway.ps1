# Test des roles IndustryGuard via le gateway (DEV UNIQUEMENT).
# Prerequis : docker compose demarre (keycloak, gateway, equipment-service).
# Lancer :  powershell -ExecutionPolicy Bypass -File .\test-gateway.ps1

$ErrorActionPreference = "Stop"

$kc      = "http://localhost:8081/realms/industryguard-realm/protocol/openid-connect/token"
$base    = "http://localhost:9000/api/equipment"
$direct  = "http://localhost:8082/api/equipment"
$bodyFile = Join-Path $env:TEMP "igs-body.json"

$script:passed = 0
$script:failed = 0

function Get-Token($user, $pass) {
    $body = @{ grant_type = "password"; client_id = "industryguard-dev-cli"; username = $user; password = $pass }
    try {
        (Invoke-RestMethod -Method Post -Uri $kc -Body $body).access_token
    } catch {
        Write-Host "Impossible d'obtenir un token pour $user : $($_.Exception.Message)" -ForegroundColor Red
        Write-Host "Verifiez que Keycloak tourne (http://localhost:8081) et que le compte existe." -ForegroundColor Red
        exit 1
    }
}

# Retourne uniquement le code HTTP ("000" si la connexion est refusee)
function Code($method, $url, $token, $json) {
    $a = @("-s", "-o", "NUL", "-w", "%{http_code}", "-X", $method, $url)
    if ($token) { $a += @("-H", "Authorization: Bearer $token") }
    if ($json) {
        $json | Set-Content -Encoding ascii $bodyFile
        $a += @("-H", "Content-Type: application/json", "--data", "@$bodyFile")
    }
    & curl.exe @a
}

function Check($label, $expected, $actual) {
    $ok = @($expected) -contains $actual
    $wanted = (@($expected) -join " ou ")
    $line = "{0,-34} attendu {1,-7} obtenu {2,-4}" -f $label, $wanted, $actual
    if ($ok) {
        Write-Host "$line OK" -ForegroundColor Green
        $script:passed++
    } else {
        Write-Host "$line ECHEC" -ForegroundColor Red
        $script:failed++
    }
}

function Find-Id($code, $token) {
    $r = Invoke-RestMethod -Uri "${base}?q=$code" -Headers @{ Authorization = "Bearer $token" }
    if ($r.content.Count -gt 0) { return $r.content[0].id }
    return $null
}

Write-Host "Recuperation des tokens..." -ForegroundColor Cyan
$admin   = Get-Token "admin@igsmart.com"  'Admin123!'
$manager = Get-Token "marie@igsmart.com"  'Manager123!'
$tech    = Get-Token "thomas@igsmart.com" 'Tech123!'

# Nettoyage des restes d'un precedent lancement
foreach ($c in @("TEST-GW-001", "TEST-GW-002")) {
    $old = Find-Id $c $admin
    if ($old) { Code DELETE "$base/$old" $admin $null | Out-Null }
}

$new  = '{"code":"TEST-GW-001","name":"Machine de test"}'
$new2 = '{"code":"TEST-GW-002","name":"Machine de test 2"}'
$bad  = '{"code":"","name":""}'

Write-Host ""
Write-Host "--- Authentification ---" -ForegroundColor Cyan
Check "Sans token : liste"            401 (Code GET $base $null $null)

Write-Host "--- Technicien (lecture seule) ---" -ForegroundColor Cyan
Check "Technicien : liste"            200 (Code GET  $base $tech $null)
Check "Technicien : creer"            403 (Code POST $base $tech $new)

Write-Host "--- Manager ---" -ForegroundColor Cyan
Check "Manager : creer"               201 (Code POST $base $manager $new)
Check "Manager : creer (invalide)"    400 (Code POST $base $manager $bad)
$id = Find-Id "TEST-GW-001" $manager

if ($id) {
    Check "Technicien : modifier"     403 (Code PUT    "$base/$id" $tech $new)
    Check "Technicien : supprimer"    403 (Code DELETE "$base/$id" $tech $null)
    Check "Manager : modifier"        200 (Code PUT    "$base/$id" $manager $new)
    Check "Manager : supprimer"       @(200, 204) (Code DELETE "$base/$id" $manager $null)
} else {
    Write-Host "Equipement de test introuvable : tests modifier/supprimer ignores." -ForegroundColor Yellow
    $script:failed++
}

Write-Host "--- Admin ---" -ForegroundColor Cyan
Check "Admin : creer"                 201 (Code POST $base $admin $new2)
$id2 = Find-Id "TEST-GW-002" $admin
if ($id2) {
    Check "Admin : supprimer"         @(200, 204) (Code DELETE "$base/$id2" $admin $null)
} else {
    Write-Host "Equipement admin introuvable : test supprimer ignore." -ForegroundColor Yellow
    $script:failed++
}

Write-Host "--- Contournement du gateway ---" -ForegroundColor Cyan
Check "Port 8082 ferme (acces direct)" "000" (Code GET $direct $null $null)

if (Test-Path $bodyFile) { Remove-Item $bodyFile }

Write-Host ""
$total = $script:passed + $script:failed
if ($script:failed -eq 0) {
    Write-Host "Tous les tests sont reussis ($($script:passed)/$total)." -ForegroundColor Green
} else {
    Write-Host "$($script:failed) test(s) en echec sur $total." -ForegroundColor Red
    exit 1
}
