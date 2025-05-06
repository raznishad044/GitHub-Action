# Ensure the SSLCerts directory exists
$certPath = "E:\DMS\backend\src\SSLCerts"
if (!(Test-Path $certPath)) {
    New-Item -ItemType Directory -Path $certPath -Force
}

# Move the keystore file
Move-Item "C:\Program Files\Java\jdk-17\keystore\keystore.p12" "$certPath\keystore.p12" -Force
