$ErrorActionPreference = 'Stop'

$certDirectory = Join-Path $PSScriptRoot '..\.certs'
$certDirectory = [System.IO.Path]::GetFullPath($certDirectory)
New-Item -ItemType Directory -Force -Path $certDirectory | Out-Null

$certificate = New-SelfSignedCertificate `
    -Subject 'CN=localhost' `
    -DnsName 'localhost' `
    -CertStoreLocation 'Cert:\CurrentUser\My' `
    -KeyAlgorithm RSA `
    -KeyLength 2048 `
    -KeyExportPolicy Exportable `
    -HashAlgorithm SHA256 `
    -NotAfter (Get-Date).AddYears(2) `
    -FriendlyName 'AI Study Assistant local HTTPS'

$pfxPassword = ConvertTo-SecureString -String 'local-dev-only' -AsPlainText -Force
$pfxPath = Join-Path $certDirectory 'localhost.pfx'
$cerPath = Join-Path $certDirectory 'localhost.cer'

Export-PfxCertificate -Cert $certificate -FilePath $pfxPath -Password $pfxPassword -Force | Out-Null
Export-Certificate -Cert $certificate -FilePath $cerPath -Type CERT -Force | Out-Null

Write-Host 'Local HTTPS certificate created for https://localhost:5173.'
Write-Host "Certificate: $cerPath"
Write-Host 'To remove the browser certificate warning, import the .cer into Current User > Trusted Root Certification Authorities.'
