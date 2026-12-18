<#
.SYNOPSIS
Scénario de démonstration reproductible pour AffiliateLink (profil demo).

.DESCRIPTION
1. Vérifie les sondes Actuator (health, liveness, readiness).
2. Inscrit un Advertiser et un Publisher (via les endpoints publics JWT), ou se connecte
   avec des comptes existants si passés en paramètre.
3. Génère du trafic HTTP varié (200, 401, 404, clics d'affiliation /r/{code} si fourni).
4. Déclenche la requête lente simulée de 3 secondes (/api/demo/slow) avec JWT.
5. Affiche le traceId retourné pour retrouver le span de 3s dans Jaeger et corréler avec les logs JSON.
#>

param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$AffiliateCode = ""
)

$ErrorActionPreference = "Continue"
$suffix = [guid]::NewGuid().ToString().Substring(0, 8)
$advEmail = "demo-adv-$suffix@example.com"
$password = "DemoPass123!"

Write-Host "`n=== 1. Vérification des sondes Actuator ===" -ForegroundColor Cyan
$health = Invoke-RestMethod -Uri "$BaseUrl/actuator/health"
$liveness = Invoke-RestMethod -Uri "$BaseUrl/actuator/health/liveness"
$readiness = Invoke-RestMethod -Uri "$BaseUrl/actuator/health/readiness"
Write-Host "Health=$($health.status) | Liveness=$($liveness.status) | Readiness=$($readiness.status)"

Write-Host "`n=== 2. Inscription & Login JWT d'un Advertiser de démo ===" -ForegroundColor Cyan
$registerBody = @{
    email       = $advEmail
    password    = $password
    companyName = "Demo Corp $suffix"
    sector      = "Tech"
    website     = "https://demo.example.com"
} | ConvertTo-Json

$registerResp = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/auth/register/advertiser" `
    -ContentType "application/json" -Body $registerBody
Write-Host "Advertiser créé: id=$($registerResp.id), status=$($registerResp.status)"

# Pour pouvoir se connecter, un compte doit être ACTIVE en base :
# Si vous avez déjà un compte actif, utilisez-le, sinon activez-le via ADMIN ou SQL :
# UPDATE profiles SET status = 'ACTIVE' WHERE id = <id>;
$loginBody = @{
    email    = $advEmail
    password = $password
} | ConvertTo-Json

$token = $null
try {
    $loginResp = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/auth/login" `
        -ContentType "application/json" -Body $loginBody
    $token = $loginResp.accessToken
    Write-Host "Login JWT réussi (token non affiché par sécurité)." -ForegroundColor Green
} catch {
    Write-Host "Info : le nouveau compte est PENDING (login refusé tant qu'un ADMIN ne l'active pas)." -ForegroundColor Yellow
    Write-Host "Activez-le avec un ADMIN (/api/admin/profiles/$($registerResp.id)/status) pour tester /api/demo/slow." -ForegroundColor Yellow
}

Write-Host "`n=== 3. Génération de trafic HTTP (200 / 401 / 404) ===" -ForegroundColor Cyan
1..15 | ForEach-Object {
    # Requêtes publiques Actuator health/info (200)
    Invoke-RestMethod -Uri "$BaseUrl/actuator/info" | Out-Null

    # Requête non authentifiée sur route protégée (401 -> alimente le taux d'erreurs HTTP)
    try {
        Invoke-WebRequest -Uri "$BaseUrl/api/offres/999999" -ErrorAction Stop | Out-Null
    } catch { }

    if ($AffiliateCode -ne "") {
        # Clic d'affiliation réel -> incrémente affiliate_clicks_total !
        try {
            Invoke-WebRequest -Uri "$BaseUrl/r/$AffiliateCode" -MaximumRedirection 0 -ErrorAction SilentlyContinue | Out-Null
        } catch { }
    }
}
Write-Host "Trafic HTTP généré. Consultez Grafana (http://localhost:3000) dans 5-10 secondes."

if ($token) {
    $headers = @{ Authorization = "Bearer $token" }

    Write-Host "`n=== 4. Requête rapide de référence (/api/demo/fast) ===" -ForegroundColor Cyan
    $fast = Invoke-RestMethod -Uri "$BaseUrl/api/demo/fast" -Headers $headers
    Write-Host "Fast -> mode=$($fast.mode), delayMs=$($fast.delayMs), traceId=$($fast.traceId)"

    Write-Host "`n=== 5. Simulation requête lente de 3 secondes (/api/demo/slow) ===" -ForegroundColor Cyan
    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    $slow = Invoke-RestMethod -Uri "$BaseUrl/api/demo/slow" -Headers $headers
    $sw.Stop()
    Write-Host "Slow -> mode=$($slow.mode), delayMs=$($slow.delayMs), durée mesurée=$($sw.ElapsedMilliseconds) ms" -ForegroundColor Yellow
    Write-Host "TraceId à rechercher dans Jaeger (http://localhost:16686) et dans les logs JSON : $($slow.traceId)" -ForegroundColor Green
}
