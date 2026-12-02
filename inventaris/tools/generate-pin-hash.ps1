# Generate PBKDF2 hash compatible with PinHashUtil.java (Windows PowerShell 7+ / .NET).
$iterations = 210000
$saltBytes = New-Object byte[] 16
[System.Security.Cryptography.RandomNumberGenerator]::Fill($saltBytes)

$securePin = Read-Host 'Masukkan PIN pribadi (6-12 digit)' -AsSecureString
$secureConfirm = Read-Host 'Ulangi PIN' -AsSecureString

function Convert-SecureStringToPlainText([System.Security.SecureString]$value) {
    $ptr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($value)
    try { return [System.Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}

$pin = Convert-SecureStringToPlainText $securePin
$confirm = Convert-SecureStringToPlainText $secureConfirm
if ($pin -notmatch '^\d{6,12}$') { throw 'PIN harus 6 sampai 12 digit angka.' }
if ($pin -cne $confirm) { throw 'PIN tidak sama.' }

$derive = [System.Security.Cryptography.Rfc2898DeriveBytes]::new(
    $pin, $saltBytes, $iterations,
    [System.Security.Cryptography.HashAlgorithmName]::SHA256
)
try { $hashBytes = $derive.GetBytes(32) }
finally { $derive.Dispose() }

$encoded = 'pbkdf2${0}${1}${2}' -f $iterations,
    [Convert]::ToBase64String($saltBytes),
    [Convert]::ToBase64String($hashBytes)
Write-Host ''
Write-Host 'Hash PIN (salin ke application-local.properties):' -ForegroundColor Green
Write-Host $encoded
$pin = $null
$confirm = $null
$securePin.Dispose()
$secureConfirm.Dispose()
