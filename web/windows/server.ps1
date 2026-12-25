# Serve la cartella "gioco" solo a questo PC. La porta non cambia mai: i salvataggi sono legati all'indirizzo.
$address = "http://localhost:8137/"
$root = Join-Path $PSScriptRoot "gioco\"
$types = @{
    ".html" = "text/html; charset=utf-8"; ".js" = "text/javascript; charset=utf-8"; ".json" = "application/json"; ".txt" = "text/plain; charset=utf-8"
    ".wasm" = "application/wasm"; ".webp" = "image/webp"; ".wav" = "audio/wav"; ".ogg" = "audio/ogg"; ".ttf" = "font/ttf"
}

function Send-File($context) {
    $response = $context.Response
    try {
        $name = [Uri]::UnescapeDataString($context.Request.Url.AbsolutePath).TrimStart("/")
        if (-not $name) { $name = "index.html" }
        # Il percorso completo svela i ".." che uscirebbero dalla cartella del gioco.
        $file = [IO.Path]::GetFullPath((Join-Path $root $name))
        if (-not $context.Request.IsLocal) {
            # Nessun altro dispositivo della rete può leggere il gioco da qui.
            $response.StatusCode = 403
        } elseif ($file.StartsWith($root, "OrdinalIgnoreCase") -and [IO.File]::Exists($file)) {
            $type = $types[[IO.Path]::GetExtension($file).ToLower()]
            $response.ContentType = if ($type) { $type } else { "application/octet-stream" }
            $response.Headers.Add("Cache-Control", "no-cache")
            $bytes = [IO.File]::ReadAllBytes($file)
            $response.ContentLength64 = $bytes.Length
            if ($context.Request.HttpMethod -ne "HEAD") { $response.OutputStream.Write($bytes, 0, $bytes.Length) }
        } else {
            $response.StatusCode = 404
        }
        $response.Close()
    } catch {
        # Il browser può interrompere una richiesta: si passa alla prossima.
        $response.Abort()
    }
}

$version = (Get-Content (Join-Path $root "versione.txt") -Raw).Trim()

# La versione di Zero Agent che risponde già su questa porta. Le copie prima della rc12 non la dicono.
function Get-RunningVersion {
    try { return (Invoke-WebRequest ($address + "versione.txt") -UseBasicParsing -TimeoutSec 5).Content.Trim() } catch { return "" }
}

$listener = $null
while (-not $listener) {
    try {
        $candidate = New-Object Net.HttpListener
        $candidate.Prefixes.Add($address)
        $candidate.Start()
        $listener = $candidate
    } catch {
        if ((Get-RunningVersion) -eq $version) {
            Start-Process $address
            exit
        }
        Write-Host "Zero Agent $version non può partire: $address è già in uso."
        Write-Host "Chiudi la finestra nera della versione precedente."
        Read-Host "Poi premi Invio per riprovare"
    }
}

Start-Process $address
Write-Host "Zero Agent è aperto nel browser. Chiudi questa finestra quando hai finito."
while ($listener.IsListening) { Send-File $listener.GetContext() }
