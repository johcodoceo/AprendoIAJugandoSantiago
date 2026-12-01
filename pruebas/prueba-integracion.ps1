$ErrorActionPreference = 'Stop'
function Assert-Equal($actual,$expected,$label) { if ($actual -ne $expected) { throw "$label : esperado $expected, recibido $actual" }; Write-Host "OK $label" }
function New-Token {
    $bytes=New-Object byte[] 32; $rng=[System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    -join ($bytes | ForEach-Object { $_.ToString('x2') })
}
$root=Split-Path $PSScriptRoot -Parent
$photo=Join-Path $root 'android-app\QR_PRUEBA\QR_01_Plaza_de_Armas.png'
$header=@{ Authorization = 'Bearer ' + (New-Token) }
$other=@{ Authorization = 'Bearer ' + (New-Token) }
$gateway='http://127.0.0.1:8083'; $progress="$gateway/api/progreso"; $selfies="$gateway/api/selfies"
Assert-Equal (Invoke-RestMethod "$gateway/api/salud").estado 'ok' 'salud gateway'
foreach ($svc in 'retos','selfies','progreso') { Assert-Equal (Invoke-RestMethod "$gateway/api/salud/$svc").estado 'ok' "ruta Eureka $svc" }
$registered=Invoke-RestMethod 'http://127.0.0.1:8761/eureka/apps' -Headers @{Accept='application/json'}
$names=@($registered.applications.application | ForEach-Object {$_.name})
foreach ($name in 'APRENDO-IA-RETOS','APRENDO-IA-SELFIES','APRENDO-IA-PROGRESO','APRENDO-IA-GATEWAY') {
  if ($names -notcontains $name) { throw "No registrado: $name" }
}
$status=& curl.exe -sS -o NUL -w '%{http_code}' "$gateway/internal/qr/test/1"
Assert-Equal $status '404' 'ruta interna no expuesta'
$reto=$null
try {
  $reto=Invoke-RestMethod "$gateway/api/retos" -Method Post -ContentType 'application/json' -Body (@{titulo='Prueba Gateway';descripcion='CRUD via Eureka';lugar='Santiago';completado=$false} | ConvertTo-Json)
  Assert-Equal (Invoke-RestMethod "$gateway/api/retos/$($reto.id)").titulo 'Prueba Gateway' 'crear y consultar reto'
  $updated=Invoke-RestMethod "$gateway/api/retos/$($reto.id)" -Method Put -ContentType 'application/json' -Body (@{titulo='Prueba Gateway';descripcion='CRUD via Eureka';lugar='Santiago';completado=$true} | ConvertTo-Json)
  Assert-Equal $updated.completado $true 'actualizar reto'
} finally {
  if ($reto) { Invoke-RestMethod "$gateway/api/retos/$($reto.id)" -Method Delete | Out-Null }
}

$body=@{pointId=1;code='demo-santiago-ia-01'} | ConvertTo-Json
Invoke-RestMethod "$progress/qr" -Method Post -Headers $header -ContentType 'application/json' -Body $body
Invoke-RestMethod "$progress/video" -Method Post -Headers $header -ContentType 'application/json' -Body $body
function Upload-Photo($path) {
  $result=& curl.exe -f -sS -H "Authorization: $($header.Authorization)" -F 'pointId=1' -F "photo=@$path" $selfies
  if ($LASTEXITCODE -ne 0) { throw 'Carga fallida' }; $result | ConvertFrom-Json
}
$temp=Join-Path ([System.IO.Path]::GetTempPath()) ("aprendoia-test-" + [guid]::NewGuid().ToString())
New-Item -ItemType Directory $temp | Out-Null
$e=$null
try {
  $e=Upload-Photo $photo; Assert-Equal $e.awarded $true 'confirmacion de recompensa'
  $dup=Upload-Photo $photo; Assert-Equal $dup.id $e.id 'evidencia idempotente'
  $p=Invoke-RestMethod $progress -Headers $header
  Assert-Equal $p.score 110 '10 QR + 100 selfie'
  Assert-Equal $p.selfiesCompleted 1 'un solo premio'
  Assert-Equal $p.videosSeen 1 'video registrado'
  $download=Join-Path $temp 'descarga.jpg'
  Invoke-WebRequest "$selfies/$($e.id)/foto" -Headers $header -OutFile $download -UseBasicParsing
  if ((Get-Item $download).Length -le 0) { throw 'Descarga vacia' }
  Write-Host 'OK descarga JPEG autorizada'
  $status=& curl.exe -sS -o NUL -w '%{http_code}' -H "Authorization: $($other.Authorization)" "$selfies/$($e.id)/foto"
  Assert-Equal $status '404' 'aislamiento de otra credencial'
  $status=& curl.exe -sS -o NUL -w '%{http_code}' "$selfies/$($e.id)/foto"
  Assert-Equal $status '401' 'no acceso anonimo'
  $bad=Join-Path $temp 'fake.jpg'; Set-Content $bad 'no es una imagen'
  $status=& curl.exe -sS -o NUL -w '%{http_code}' -H "Authorization: $($header.Authorization)" -F 'pointId=1' -F "photo=@$bad" $selfies
  Assert-Equal $status '415' 'rechazo archivo invalido'
  Invoke-RestMethod "$selfies/$($e.id)" -Method Delete -Headers $header
  $status=& curl.exe -sS -o NUL -w '%{http_code}' -H "Authorization: $($header.Authorization)" "$selfies/$($e.id)/foto"
  Assert-Equal $status '404' 'foto eliminada'
  Assert-Equal (Invoke-RestMethod $progress -Headers $header).score 110 'historial permanece'
  Write-Host 'Prueba de integracion completada. Solo valida servidor (QR sintetico, sin rostro).'
} finally {
  if ($e) { try { Invoke-RestMethod "$selfies/$($e.id)" -Method Delete -Headers $header | Out-Null } catch {} }
  Remove-Item $temp -Recurse -Force
}
