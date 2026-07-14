# Quiz dosyalarini telefonda okumak icin PDF'e cevirir.
# Kullanim: powershell -ExecutionPolicy Bypass -File make_pdf.ps1

$ErrorActionPreference = "Stop"

$here = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $here

function HtmlEncode([string]$s) {
    $s = $s -replace '&', '&amp;'
    $s = $s -replace '<', '&lt;'
    $s = $s -replace '>', '&gt;'
    return $s
}

# Basit Java syntax highlighter (regex tabanli)
function Highlight([string]$code) {
    $encoded = HtmlEncode $code

    # Once string literal'lari (cunku icinde keyword olabilir)
    $encoded = [regex]::Replace($encoded, '"([^"\\]|\\.)*"', '<span class="str">$0</span>')

    # Sonra single line comment'ler
    $encoded = [regex]::Replace($encoded, '(//[^\r\n]*)', '<span class="cmt">$1</span>')

    # Block comment'ler (multiline)
    $encoded = [regex]::Replace($encoded, '(?s)/\*.*?\*/', '<span class="cmt">$0</span>')

    # Keyword'ler
    $kw = 'class|public|private|protected|static|void|int|double|long|boolean|char|byte|short|float|String|new|return|if|else|for|while|do|switch|case|break|continue|null|true|false|this|super|extends|implements|import|package|throws|throw|try|catch|finally|interface|enum|abstract|final|instanceof'
    $encoded = [regex]::Replace($encoded, "\b($kw)\b", '<span class="kw">$1</span>')

    # Sayilar
    $encoded = [regex]::Replace($encoded, '\b(\d+(\.\d+)?)\b', '<span class="num">$1</span>')

    return $encoded
}

function FileSection([string]$path, [string]$title) {
    $code = Get-Content -Raw -Encoding UTF8 $path
    $hl = Highlight $code
    return @"
<section>
  <h1>$title</h1>
  <pre><code>$hl</code></pre>
</section>
"@
}

$q1 = FileSection "quiz.java"  "quiz.java"
$q2 = FileSection "quiz2.java" "quiz2.java"

$html = @"
<!DOCTYPE html>
<html lang="tr">
<head>
<meta charset="UTF-8">
<title>BBM204 Quiz Pratik</title>
<style>
  @page { size: A4; margin: 12mm 10mm; }
  body {
    font-family: 'Segoe UI', system-ui, sans-serif;
    color: #222;
    line-height: 1.45;
    font-size: 13px;
  }
  h1 {
    background: #1a3556;
    color: #fff;
    padding: 10px 14px;
    border-radius: 6px;
    margin: 0 0 8px 0;
    font-size: 18px;
    page-break-before: always;
  }
  section:first-of-type h1 { page-break-before: auto; }
  pre {
    background: #f6f6f0;
    border: 1px solid #d8d6c8;
    border-radius: 6px;
    padding: 10px 12px;
    font-family: 'Consolas', 'Cascadia Code', 'Courier New', monospace;
    font-size: 11.5px;
    line-height: 1.4;
    white-space: pre-wrap;
    word-wrap: break-word;
    overflow-wrap: break-word;
    page-break-inside: auto;
  }
  code .kw   { color: #0033b3; font-weight: 600; }
  code .str  { color: #067d17; }
  code .cmt  { color: #8a8a8a; font-style: italic; }
  code .num  { color: #b35900; }
</style>
</head>
<body>
$q1
$q2
</body>
</html>
"@

$htmlPath = Join-Path $here "_quiz_print.html"
$pdfPath  = Join-Path $here "BBM204_Quiz_Pratik.pdf"

Set-Content -Path $htmlPath -Value $html -Encoding UTF8

# Chrome ile headless PDF
$chrome = "C:\Program Files\Google\Chrome\Application\chrome.exe"
if (-not (Test-Path $chrome)) {
    $chrome = "C:\Program Files (x86)\Google\Chrome\Application\chrome.exe"
}
if (-not (Test-Path $chrome)) {
    throw "Chrome bulunamadi."
}

$fileUrl = "file:///" + ($htmlPath -replace '\\','/')

Write-Output "PDF olusturuluyor..."
& $chrome --headless --disable-gpu --no-pdf-header-footer "--print-to-pdf=$pdfPath" $fileUrl | Out-Null

if (Test-Path $pdfPath) {
    Write-Output "Hazir: $pdfPath"
} else {
    throw "PDF olusturulamadi."
}
