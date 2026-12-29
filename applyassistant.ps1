$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
function Save($path, $text) { [IO.File]::WriteAllText((Join-Path $PSScriptRoot $path), $text) }
function Load($path) { [IO.File]::ReadAllText((Join-Path $PSScriptRoot $path)) }

# Tracing for the two existing services
foreach ($s in "auth-user-service\auth-user-service", "repair-service") {
    $pom = "backend\$s\pom.xml"
    $x = Load $pom
    if ($x -notmatch "starter-opentelemetry") {
        $dep = "<dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-opentelemetry</artifactId></dependency>`n"
        Save $pom $x.Insert($x.IndexOf("</dependencies>"), $dep)
    }
    $props = "backend\$s\src\main\resources\application.properties"
    $p = Load $props
    if ($p -notmatch "otlp") {
        Save $props ($p + "`nmanagement.tracing.sampling.probability=1.0`nmanagement.opentelemetry.tracing.export.otlp.endpoint=http://localhost:4318/v1/traces`n")
    }
}

# The assistant moves out of repair-service
$old = "backend\repair-service\src\main\java\com\mendly\repair_service\assistant"
if (Test-Path $old) { Remove-Item $old -Recurse }
$w = "frontend\src\components\Workspace.jsx"
Save $w ((Load $w) -replace '(?m)^.*(import Assistant |<Assistant />).*\r?\n', '')

$a = "frontend\src\App.jsx"
$x = Load $a
if ($x -notmatch "AssistantPage") {
    $x = $x.Replace('import Login from', "import AssistantPage from `"./pages/AssistantPage`";`nimport Login from")
    $route = "<Route element={<ProtectedRoute allowedRoles={[`"CUSTOMER`", `"TECHNICIAN`"]} />}>`n            <Route path=`"/assistant`" element={<AssistantPage />} />`n          </Route>`n          "
    $x = $x.Replace('<Route path="/" element', $route + '<Route path="/" element')
    Save $a $x
}

# The browser now talks only to the gateway
$envFile = "frontend\.env"
$lines = @(Get-Content $envFile | Where-Object { $_ -notmatch "^VITE_(REPAIR_)?API_URL=" })
$lines += "VITE_API_URL=http://localhost:8080", "VITE_REPAIR_API_URL=http://localhost:8080"
Save $envFile (($lines -join "`n") + "`n")

# Reuse the Maven wrapper for the new services
foreach ($s in "gateway", "ai-service") {
    Copy-Item "backend\repair-service\mvnw.cmd" "backend\$s\" -Force
    Copy-Item "backend\repair-service\.mvn" "backend\$s\" -Recurse -Force
}
Write-Host "Done. Review the changes with: git diff"
